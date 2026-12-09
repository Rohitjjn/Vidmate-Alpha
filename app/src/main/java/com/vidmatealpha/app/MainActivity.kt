package com.vidmatealpha.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.vidmatealpha.core.designsystem.VidMateAlphaTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as VidMateAlphaApp
        setContent {
            VidMateAlphaTheme {
                AppRoot(app)
            }
        }
    }
}
