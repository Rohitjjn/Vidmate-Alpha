package com.vidmatealpha.core.download

import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class FileDownloadStoreTest {

    @get:Rule
    val temp = TemporaryFolder()

    @Test
    fun `persists and reloads tasks across instances`() = runBlocking {
        val file = File(temp.root, "tasks.json")
        val task = DownloadTask(
            request = DownloadRequest("id-1", "https://example.test/a.mp4", "a.mp4"),
            status = DownloadStatus.PAUSED,
            downloadedBytes = 512,
            totalBytes = 4_096,
        )

        FileDownloadStore(file).apply {
            save(task)
        }

        val reloaded = FileDownloadStore(file).load()
        assertEquals(1, reloaded.size)
        assertEquals(task, reloaded.single())
    }

    @Test
    fun `ignores corrupt state file`() = runBlocking {
        val file = File(temp.root, "tasks.json").apply { writeText("{not json") }
        assertEquals(emptyList<DownloadTask>(), FileDownloadStore(file).load())
    }

    @Test
    fun `delete removes persisted task`() = runBlocking {
        val file = File(temp.root, "tasks.json")
        val store = FileDownloadStore(file)
        store.save(DownloadTask(DownloadRequest("id-2", "https://example.test/b.mp4", "b.mp4")))
        store.delete("id-2")

        assertEquals(emptyList<DownloadTask>(), FileDownloadStore(file).load())
    }
}
