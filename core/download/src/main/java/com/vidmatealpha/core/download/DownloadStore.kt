package com.vidmatealpha.core.download

interface DownloadStore {
    suspend fun load(): List<DownloadTask>
    suspend fun save(task: DownloadTask)
    suspend fun delete(id: String)
}

class InMemoryDownloadStore(initial: List<DownloadTask> = emptyList()) : DownloadStore {

    private val tasks = linkedMapOf<String, DownloadTask>()

    init {
        initial.forEach { tasks[it.request.id] = it }
    }

    override suspend fun load(): List<DownloadTask> = tasks.values.toList()

    override suspend fun save(task: DownloadTask) {
        tasks[task.request.id] = task
    }

    override suspend fun delete(id: String) {
        tasks.remove(id)
    }
}
