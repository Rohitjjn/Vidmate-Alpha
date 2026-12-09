package com.vidmatealpha.core.download

import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okio.Buffer
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DownloadEngineTest {

    @get:Rule
    val temp = TemporaryFolder()

    private lateinit var server: MockWebServer
    private val payload = ByteArray(128_000) { (it % 97).toByte() }

    @Before
    fun setUp() {
        server = MockWebServer()
        server.enqueue(MockResponse().setResponseCode(200).setBody(Buffer().write(payload)))
        server.start()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `enqueue downloads, finalizes, and persists completion`() = runBlocking {
        val store = InMemoryDownloadStore()
        val engine = DownloadEngine(store, temp.newFolder(), maxConcurrent = 2)
        try {
            val id = engine.enqueue(
                DownloadRequest(
                    id = "task-1",
                    url = server.url("/video.bin").toString(),
                    fileName = "video.bin",
                ),
            )

            val completed = withTimeout(TIMEOUT_MS) {
                engine.state.first { tasks ->
                    tasks.any { it.request.id == id && it.status == DownloadStatus.COMPLETED }
                }
            }.first { it.request.id == id }

            assertEquals(payload.size.toLong(), completed.totalBytes)
            assertNotNull(completed.filePath)
            assertArrayEquals(payload, File(completed.filePath!!).readBytes())

            val persisted = store.load().first { it.request.id == id }
            assertEquals(DownloadStatus.COMPLETED, persisted.status)
        } finally {
            engine.close()
        }
    }

    @Test
    fun `restore marks interrupted downloads as paused`() = runBlocking {
        val interrupted = DownloadTask(
            request = DownloadRequest("t2", "https://example.test/x", "x.bin"),
            status = DownloadStatus.DOWNLOADING,
            downloadedBytes = 1_024,
        )
        val store = InMemoryDownloadStore(listOf(interrupted))
        val engine = DownloadEngine(store, temp.newFolder())
        try {
            engine.restore()
            val restored = engine.state.first { it.isNotEmpty() }.first()
            assertEquals(DownloadStatus.PAUSED, restored.status)
            assertEquals(1_024L, restored.downloadedBytes)
        } finally {
            engine.close()
        }
    }

    private companion object {
        const val TIMEOUT_MS = 10_000L
    }
}
