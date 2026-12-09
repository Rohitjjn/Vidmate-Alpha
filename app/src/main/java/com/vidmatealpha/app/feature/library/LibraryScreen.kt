package com.vidmatealpha.app.feature.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun LibraryScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Library", style = MaterialTheme.typography.headlineMedium)
        Card {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("On-device media browsing", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Scanning and playback of your own local video and music is the next " +
                        "milestone. Download tasks saved on this device already appear under " +
                        "Downloads.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        Card {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Private library", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Vault items are encrypted with an Android Keystore key and stay in " +
                        "app-private storage. Open the Vault tab to manage them.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}
