package com.vidmatealpha.app.download

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.vidmatealpha.app.MainActivity
import com.vidmatealpha.app.VidMateAlphaApp
import com.vidmatealpha.core.download.DownloadStatus
import com.vidmatealpha.core.download.DownloadTask
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Keeps active transfers alive in the background and mirrors progress into a
 * low-importance notification. Stops itself once nothing is queued or running.
 */
class DownloadService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var job: Job? = null

    override fun onCreate() {
        super.onCreate()
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NOTIFICATION_ID, buildNotification(emptyList()))
        if (job == null) {
            val engine = (application as VidMateAlphaApp).downloadEngine
            job = scope.launch {
                engine.state.collectLatest { tasks ->
                    val active = tasks.filter { it.isActive() }
                    if (active.isEmpty()) {
                        stopSelf()
                        return@collectLatest
                    }
                    val manager = getSystemService(NotificationManager::class.java)
                    manager.notify(NOTIFICATION_ID, buildNotification(active))
                }
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        job?.cancel()
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun DownloadTask.isActive(): Boolean =
        status == DownloadStatus.QUEUED || status == DownloadStatus.DOWNLOADING

    private fun buildNotification(active: List<DownloadTask>): Notification {
        val title = when {
            active.isEmpty() -> "Preparing download"
            active.size == 1 -> active.single().request.fileName
            else -> "${active.size} downloads in progress"
        }

        val total = active.mapNotNull { it.totalBytes }
        val done = active.sumOf { it.downloadedBytes }
        val known = active.isNotEmpty() && total.size == active.size
        val text = if (known) {
            val percent = if (total.sum() > 0) (done * 100 / total.sum()).toInt() else 0
            "Downloading · $percent%"
        } else {
            "Downloading…"
        }

        val openApp = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(openApp)
            .setOnlyAlertOnce(true)
            .setOngoing(true)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)

        if (known && total.sum() > 0) {
            builder.setProgress(100, (done * 100 / total.sum()).toInt(), false)
        } else {
            builder.setProgress(0, 0, true)
        }

        return builder.build()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = getSystemService(NotificationManager::class.java)
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    "Downloads",
                    NotificationManager.IMPORTANCE_LOW,
                ).apply {
                    description = "Progress for active downloads"
                    setShowBadge(false)
                },
            )
        }
    }

    companion object {
        private const val CHANNEL_ID = "download_progress"
        private const val NOTIFICATION_ID = 1001

        fun start(context: Context) {
            ContextCompat.startForegroundService(
                context,
                Intent(context, DownloadService::class.java),
            )
        }
    }
}
