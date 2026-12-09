package com.vidmatealpha.core.download

import kotlinx.serialization.Serializable

@Serializable
enum class DownloadStatus {
    QUEUED,
    DOWNLOADING,
    PAUSED,
    COMPLETED,
    FAILED,
    CANCELED,
}

@Serializable
data class DownloadRequest(
    val id: String,
    val url: String,
    val fileName: String,
    val mimeType: String? = null,
    val headers: Map<String, String> = emptyMap(),
)

@Serializable
data class DownloadTask(
    val request: DownloadRequest,
    val status: DownloadStatus = DownloadStatus.QUEUED,
    val downloadedBytes: Long = 0,
    val totalBytes: Long? = null,
    val filePath: String? = null,
    val error: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
) {
    val progress: Float
        get() {
            val total = totalBytes ?: return 0f
            if (total <= 0) return 0f
            return (downloadedBytes.toDouble() / total).toFloat().coerceIn(0f, 1f)
        }
}
