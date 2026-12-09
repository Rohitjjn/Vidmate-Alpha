package com.vidmatealpha.core.download

import java.io.File
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

/**
 * JSON-backed task persistence. Writes are atomic (temp file + rename) and the
 * whole task list is rewritten on every change, which is fine for the small
 * task counts this app handles.
 */
class FileDownloadStore(
    private val file: File,
    private val json: Json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    },
) : DownloadStore {

    private val mutex = Mutex()
    private val tasks = linkedMapOf<String, DownloadTask>()
    private var loaded = false

    override suspend fun load(): List<DownloadTask> = mutex.withLock {
        ensureLoadedLocked()
        tasks.values.toList()
    }

    override suspend fun save(task: DownloadTask) = mutex.withLock {
        ensureLoadedLocked()
        tasks[task.request.id] = task
        flushLocked()
    }

    override suspend fun delete(id: String) = mutex.withLock {
        ensureLoadedLocked()
        if (tasks.remove(id) != null) flushLocked()
    }

    private fun ensureLoadedLocked() {
        if (loaded) return
        loaded = true
        if (!file.exists()) return
        runCatching {
            json.decodeFromString(
                ListSerializer(DownloadTask.serializer()),
                file.readText(),
            )
        }.getOrNull()?.forEach { tasks[it.request.id] = it }
    }

    private fun flushLocked() {
        file.parentFile?.mkdirs()
        val payload = json.encodeToString(
            ListSerializer(DownloadTask.serializer()),
            tasks.values.toList(),
        )
        val temp = File(file.parentFile, "${file.name}.tmp")
        temp.writeText(payload)
        check(temp.renameTo(file)) { "Could not persist download tasks" }
    }
}
