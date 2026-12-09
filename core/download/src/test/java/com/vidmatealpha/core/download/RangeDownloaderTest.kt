package com.vidmatealpha.core.download

import java.io.File
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import okio.Buffer
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class RangeDownloaderTest {

    @get:Rule
    val temp = TemporaryFolder()

    private lateinit var server: MockWebServer
    private val payload = ByteArray(300_000) { (it % 251).toByte() }
    private val lastRangeHeader = AtomicReference<String?>(null)
    private val ignoreRange = AtomicReference(false)

    @Before
    fun setUp() {
        server = MockWebServer()
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                val range = request.getHeader("Range")
                lastRangeHeader.set(range)
                if (range == null || ignoreRange.get()) {
                    return MockResponse().setResponseCode(200).setBody(Buffer().write(payload))
                }
                val start = range.removePrefix("bytes=").substringBefore('-').toInt()
                val body = Buffer().write(payload, start, payload.size - start)
                return MockResponse()
                    .setResponseCode(206)
                    .setHeader("Content-Range", "bytes $start-${payload.lastIndex}/${payload.size}")
                    .setBody(body)
            }
        }
        server.start()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `downloads a fresh file and reports progress`() = runBlocking {
        val target = File(temp.root, "fresh.bin")
        var lastDownloaded = 0L
        var lastTotal: Long? = null

        val size = RangeDownloader().download(server.url("/file.bin").toString(), target) { downloaded, total ->
            lastDownloaded = downloaded
            lastTotal = total
        }

        assertArrayEquals(payload, target.readBytes())
        assertEquals(payload.size.toLong(), size)
        assertEquals(payload.size.toLong(), lastDownloaded)
        assertEquals(payload.size.toLong(), lastTotal)
    }

    @Test
    fun `resumes from existing bytes with a range request`() = runBlocking {
        val target = File(temp.root, "resume.bin")
        val already = 120_000
        target.writeBytes(payload.copyOfRange(0, already))

        val size = RangeDownloader().download(
            server.url("/file.bin").toString(),
            target,
        )

        assertEquals("bytes=$already-", lastRangeHeader.get())
        assertEquals(payload.size.toLong(), size)
        assertArrayEquals(payload, target.readBytes())
    }

    @Test
    fun `restarts when server ignores the range header`() = runBlocking {
        ignoreRange.set(true)
        val target = File(temp.root, "restart.bin")
        target.writeBytes(payload.copyOfRange(0, 50_000))

        val size = RangeDownloader().download(
            server.url("/file.bin").toString(),
            target,
        )

        assertEquals(payload.size.toLong(), size)
        assertArrayEquals(payload, target.readBytes())
    }

    @Test
    fun `fails on http error`() = runBlocking {
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse =
                MockResponse().setResponseCode(404)
        }

        val error = runCatching {
            RangeDownloader().download(
                server.url("/missing.bin").toString(),
                File(temp.root, "missing.bin"),
            )
        }.exceptionOrNull()

        assertNotNull(error)
        assertTrue(error is DownloadException)
    }
}
