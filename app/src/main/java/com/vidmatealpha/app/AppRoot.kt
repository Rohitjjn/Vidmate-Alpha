package com.vidmatealpha.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.collectAsState
import com.vidmatealpha.app.download.DownloadService
import com.vidmatealpha.app.feature.downloads.DownloadsScreen
import com.vidmatealpha.app.feature.player.PlayerActivity
import com.vidmatealpha.app.feature.home.HomeScreen
import com.vidmatealpha.app.feature.library.LibraryScreen
import com.vidmatealpha.app.feature.settings.SettingsScreen
import com.vidmatealpha.app.feature.vault.VaultScreen
import com.vidmatealpha.app.navigation.Destination
import com.vidmatealpha.core.download.DownloadRequest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppRoot(app: VidMateAlphaApp) {
    var current by rememberSaveable { mutableStateOf(Destination.HOME) }
    val context = LocalContext.current
    val engine = app.downloadEngine
    val tasks by engine.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("VIDMATE ALPHA") })
        },
        bottomBar = {
            NavigationBar {
                Destination.entries.forEach { destination ->
                    NavigationBarItem(
                        selected = current == destination,
                        onClick = { current = destination },
                        icon = { androidx.compose.material3.Icon(destination.icon, contentDescription = null) },
                        label = { Text(destination.label, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }
        },
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (current) {
                Destination.HOME -> HomeScreen(
                    resolver = app.platformResolver,
                    onDownload = { url, fileName ->
                        engine.enqueue(
                            DownloadRequest(
                                id = "dl-${System.currentTimeMillis()}",
                                url = url,
                                fileName = fileName,
                            ),
                        )
                        DownloadService.start(context)
                        current = Destination.DOWNLOADS
                    },
                )
                Destination.DOWNLOADS -> DownloadsScreen(
                    tasks = tasks,
                    onPause = engine::pause,
                    onResume = engine::resume,
                    onCancel = engine::cancel,
                    onRemove = engine::remove,
                    onPlay = { task ->
                        task.filePath?.let { context.startActivity(PlayerActivity.intent(context, it)) }
                    },
                )
                Destination.LIBRARY -> LibraryScreen()
                Destination.VAULT -> VaultScreen(
                    repository = app.vaultRepository,
                    pinStore = app.pinStore,
                )
                Destination.SETTINGS -> SettingsScreen()
            }
        }
    }
}
