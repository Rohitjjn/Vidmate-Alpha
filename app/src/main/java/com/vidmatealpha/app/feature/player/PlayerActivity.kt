package com.vidmatealpha.app.feature.player

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.vidmatealpha.core.designsystem.VidMateAlphaTheme
import java.io.File

class PlayerActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val path = intent.getStringExtra(EXTRA_PATH)
        val file = path?.let(::File)
        if (file == null || !file.exists()) {
            finish()
            return
        }

        setContent {
            VidMateAlphaTheme {
                val player = remember {
                    ExoPlayer.Builder(this).build().apply {
                        setMediaItem(MediaItem.fromUri(Uri.fromFile(file)))
                        prepare()
                        playWhenReady = true
                    }
                }

                DisposableEffect(Unit) {
                    onDispose { player.release() }
                }

                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { context ->
                        PlayerView(context).apply {
                            this.player = player
                        }
                    },
                )
            }
        }
    }

    companion object {
        private const val EXTRA_PATH = "path"

        fun intent(context: Context, path: String): Intent =
            Intent(context, PlayerActivity::class.java)
                .putExtra(EXTRA_PATH, path)
    }
}
