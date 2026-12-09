package com.vidmatealpha.core.download

import com.vidmatealpha.core.common.util.FileNameSanitizer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.io.File

/**
 * In-process download queue. Persists task state through [DownloadStore] and
 * supports pause/resume/cancel, resumable transfers, and bounded concurrency.
 */
class DownloadEngine(
    private val store: DownloadStore,
    private val directory: File,
    private val downloader: RangeDownloader = RangeDownloader(),
    maxConcurrent: Int = 3,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
) {

    private val tasks = MutableStateFlow<Map<String, DownloadTask>>(emptyMap())
    private val semaphore = Semaphore(maxConcurrent.coerceAtLeast(1))
    private val jobs = linkedMapOf<String, Job>()
    private val jobsLock = Any()

    val state: StateFlow<List<DownloadTask>> = tasks
        .map { map -> map.values.sortedBy { it.createdAt } }
        .stateIn(scope, SharingStarted.Eagerly, emptyList())

    suspend fun restore() {
        val loaded = store.load()
        val interrupted = loaded.map { task ->
            when (task.status) {
                DownloadStatus.DOWNLOADING, DownloadStatus.QUEUED -> task.copy(status = DownloadStatus.PAUSED)
                else -> task
            }
        }
        tasks.update { current -> current + interrupted.associateBy { it.request.id } }
        interrupted.forEach { store.save(it) }
    }

    fun enqueue(request: DownloadRequest): String {
        val normalized = request.copy(fileName = FileNameSanitizer.sanitize(request.fileName))
        tasks.update { current ->
            if (current.containsKey(normalized.id)) current
            else current + (normalized.id to DownloadTask(request = normalized))
        }
        scope.launch { persist(normalized.id) }
        launchTask(normalized.id)
        return normalized.id
    }

    fun pause(id: String) {
        synchronized(jobsLock) { jobs[id]?.cancel() }
        updateTask(id) { it.copy(status = DownloadStatus.PAUSED) }
        scope.launch { persist(id) }
    }

    fun resume(id: String) {
        val task = tasks.value[id] ?: return
        if (task.status == DownloadStatus.COMPLETED || task.status == DownloadStatus.CANCELED) return
        updateTask(id) { it.copy(status = DownloadStatus.QUEUED, error = null) }
        scope.launch { persist(id) }
        launchTask(id)
    }

    fun pauseAll() {
        tasks.value.keys.forEach(::pause)
    }

    fun resumeAll() {
        tasks.value.keys.forEach(::resume)
    }

    fun cancel(id: String) {
        synchronized(jobsLock) { jobs[id]?.cancel() }
        updateTask(id) { it.copy(status = DownloadStatus.CANCELED) }
        scope.launch {
            persist(id)
            partFile(id)?.delete()
        }
    }

    fun remove(id: String) {
        val part = partFile(id)
        val final = finalFile(id)
        synchronized(jobsLock) { jobs.remove(id)?.cancel() }
        tasks.update { it - id }
        scope.launch {
            store.delete(id)
            part?.delete()
            final?.delete()
        }
    }

    fun close() {
        scope.cancel()
    }

    private fun launchTask(id: String) {
        synchronized(jobsLock) {
            if (jobs[id]?.isActive == true) return
            val job = scope.launch { runTask(id) }
            jobs[id] = job
            job.invokeOnCompletion {
                synchronized(jobsLock) {
                    if (jobs[id] === job) jobs.remove(id)
                }
            }
        }
    }

    private suspend fun runTask(id: String) {
        semaphore.withPermit {
            val task = tasks.value[id] ?: return@withPermit
            if (task.status == DownloadStatus.CANCELED || task.status == DownloadStatus.COMPLETED) {
                return@withPermit
            }

            updateTask(id) { it.copy(status = DownloadStatus.DOWNLOADING, error = null) }
            val part = File(directory, task.request.fileName + PART_SUFFIX)
            val target = File(directory, task.request.fileName)

            try {
                val size = downloader.download(
                    url = task.request.url,
                    target = part,
                    headers = task.request.headers,
                ) { downloaded, total ->
                    updateTask(id) { current ->
                        current.copy(
                            downloadedBytes = downloaded,
                            totalBytes = total ?: current.totalBytes,
                        )
                    }
                }

                if (target.exists() && !target.delete()) {
                    throw DownloadException("Could not replace existing file")
                }
                if (!part.renameTo(target)) {
                    throw DownloadException("Could not finalize download")
                }

                updateTask(id) {
                    it.copy(
                        status = DownloadStatus.COMPLETED,
                        downloadedBytes = size,
                        totalBytes = size,
                        filePath = target.absolutePath,
                        error = null,
                    )
                }
                persist(id)
            } catch (cancelled: CancellationException) {
                if (tasks.value[id]?.status != DownloadStatus.CANCELED) {
                    updateTask(id) { it.copy(status = DownloadStatus.PAUSED) }
                    persistNonCancellable(id)
                }
                throw cancelled
            } catch (failure: Exception) {
                updateTask(id) { it.copy(status = DownloadStatus.FAILED, error = failure.message) }
                persistNonCancellable(id)
            }
        }
    }

    private fun updateTask(id: String, transform: (DownloadTask) -> DownloadTask) {
        tasks.update { current ->
            val task = current[id] ?: return@update current
            current + (id to transform(task))
        }
    }

    private suspend fun persist(id: String) {
        val task = tasks.value[id] ?: return
        store.save(task)
    }

    private suspend fun persistNonCancellable(id: String) {
        withContext(NonCancellable) { persist(id) }
    }

    private fun partFile(id: String): File? =
        tasks.value[id]?.let { File(directory, it.request.fileName + PART_SUFFIX) }

    private fun finalFile(id: String): File? =
        tasks.value[id]?.let { File(directory, it.request.fileName) }

    companion object {
        private const val PART_SUFFIX = ".part"
    }
}
