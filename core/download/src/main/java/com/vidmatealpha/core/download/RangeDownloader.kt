package com.vidmatealpha.core.download

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.RandomAccessFile
import kotlin.coroutines.coroutineContext

class DownloadException(message: String) : Exception(message)

/**
 * HTTP downloader with byte-range resume. Writes into [target] directly and
 * resumes from its current length on the next call. If the server ignores the
 * Range header (HTTP 200) the file is restarted so it is never corrupted.
 */
class RangeDownloader(
    private val client: OkHttpClient = OkHttpClient(),
    private val bufferSize: Int = DEFAULT_BUFFER_SIZE,
) {

    suspend fun download(
        url: String,
        target: File,
        headers: Map<String, String> = emptyMap(),
        onProgress: (downloaded: Long, total: Long?) -> Unit = { _, _ -> },
    ): Long = withContext(Dispatchers.IO) {
        target.parentFile?.mkdirs()
        var resumeFrom = if (target.exists()) target.length() else 0L

        val builder = Request.Builder().url(url).get()
        headers.forEach { (name, value) -> builder.header(name, value) }
        if (resumeFrom > 0) builder.header("Range", "bytes=$resumeFrom-")

        val call = client.newCall(builder.build())
        try {
            call.execute().use { response ->
                if (response.code == HTTP_RANGE_NOT_SATISFIABLE && resumeFrom > 0) {
                    val total = parseTotal(response.header("Content-Range"))
                    if (total != null && total == resumeFrom) return@withContext resumeFrom
                    throw DownloadException("Range not satisfiable (resume at $resumeFrom)")
                }
                if (!response.isSuccessful) {
                    throw DownloadException("HTTP ${response.code}")
                }
                val body = response.body ?: throw DownloadException("Empty response body")

                val restart = response.code != HTTP_PARTIAL_CONTENT
                if (restart) resumeFrom = 0L

                val total = if (response.code == HTTP_PARTIAL_CONTENT) {
                    parseTotal(response.header("Content-Range"))
                        ?: body.contentLength().takeIf { it >= 0 }?.plus(resumeFrom)
                } else {
                    body.contentLength().takeIf { it >= 0 }
                }

                RandomAccessFile(target, "rw").use { file ->
                    if (resumeFrom == 0L) file.setLength(0)
                    file.seek(resumeFrom)

                    var downloaded = resumeFrom
                    onProgress(downloaded, total)

                    val source = body.source()
                    val buffer = ByteArray(bufferSize)
                    while (true) {
                        coroutineContext.ensureActive()
                        val read = source.read(buffer)
                        if (read == -1) break
                        file.write(buffer, 0, read)
                        downloaded += read
                        onProgress(downloaded, total)
                    }
                    file.fd.sync()
                    downloaded
                }
            }
        } catch (cancelled: CancellationException) {
            call.cancel()
            throw cancelled
        }
    }

    private fun parseTotal(contentRange: String?): Long? =
        contentRange?.substringAfterLast('/')?.trim()?.toLongOrNull()

    companion object {
        private const val HTTP_PARTIAL_CONTENT = 206
        private const val HTTP_RANGE_NOT_SATISFIABLE = 416
    }
}
