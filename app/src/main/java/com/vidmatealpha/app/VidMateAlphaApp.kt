package com.vidmatealpha.app

import android.app.Application
import com.vidmatealpha.core.common.platform.PlatformResolver
import com.vidmatealpha.core.download.DownloadEngine
import com.vidmatealpha.core.download.FileDownloadStore
import com.vidmatealpha.core.security.FileVaultRepository
import com.vidmatealpha.core.security.PinStore
import com.vidmatealpha.core.security.VaultRepository
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class VidMateAlphaApp : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val platformResolver: PlatformResolver by lazy { PlatformResolver() }

    val downloadEngine: DownloadEngine by lazy {
        val dir = File(filesDir, "downloads")
        DownloadEngine(
            store = FileDownloadStore(File(dir, "tasks.json")),
            directory = dir,
        )
    }

    val vaultRepository: VaultRepository by lazy { FileVaultRepository(this) }

    val pinStore: PinStore by lazy { PinStore(this) }

    override fun onCreate() {
        super.onCreate()
        appScope.launch { downloadEngine.restore() }
    }
}
