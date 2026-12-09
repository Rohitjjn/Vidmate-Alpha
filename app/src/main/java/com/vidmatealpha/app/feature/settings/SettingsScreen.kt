package com.vidmatealpha.app.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)

        PolicyCard(
            title = "No account, no ads",
            body = "VidMate Alpha has no login, no advertising SDKs and no behavioral tracking.",
        )
        PolicyCard(
            title = "Honest capability reporting",
            body = "Platform adapters only report what they can lawfully do. Restricted " +
                "streams are never scraped or bypassed.",
        )
        PolicyCard(
            title = "App-private storage",
            body = "Downloads and vault items stay in app-specific storage. The app does not " +
                "request shared-storage permissions.",
        )
        PolicyCard(
            title = "Version",
            body = "0.1.0 (early preview)",
        )
    }
}

@Composable
private fun PolicyCard(title: String, body: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
