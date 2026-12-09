package com.vidmatealpha.app.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vidmatealpha.core.common.platform.DownloadCapability
import com.vidmatealpha.core.common.platform.LinkResolution
import com.vidmatealpha.core.common.platform.PlatformResolver
import com.vidmatealpha.core.common.util.FileNameSanitizer

@Composable
fun HomeScreen(
    resolver: PlatformResolver,
    onDownload: (url: String, fileName: String) -> Unit,
) {
    var url by remember { mutableStateOf("") }
    var resolution by remember { mutableStateOf<LinkResolution?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Paste a media link", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Direct media files download right away. Platform links show an honest " +
                "capability report; VidMate Alpha never scrapes restricted content.",
            style = MaterialTheme.typography.bodyMedium,
        )

        OutlinedTextField(
            value = url,
            onValueChange = { url = it },
            label = { Text("https://…") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        Button(
            onClick = { resolution = resolver.resolve(url) },
            enabled = url.isNotBlank(),
        ) {
            Text("Check link")
        }

        resolution?.let { result ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        result.platform?.displayName ?: "Direct link",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(result.capability.label, style = MaterialTheme.typography.titleSmall)
                    Text(result.message, style = MaterialTheme.typography.bodyMedium)

                    when (val capability = result.capability) {
                        is DownloadCapability.RequiresAuthorizedIntegration ->
                            Text(capability.reason, style = MaterialTheme.typography.bodySmall)
                        is DownloadCapability.Limited ->
                            Text(capability.reason, style = MaterialTheme.typography.bodySmall)
                        is DownloadCapability.Unsupported ->
                            Text(capability.reason, style = MaterialTheme.typography.bodySmall)
                        DownloadCapability.Available -> {
                            Button(
                                onClick = {
                                    onDownload(result.originalUrl, fileNameFor(result.originalUrl))
                                },
                            ) {
                                Text("Download file")
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun fileNameFor(url: String): String {
    val name = url.substringBefore('?').substringBefore('#').substringAfterLast('/')
    return FileNameSanitizer.sanitize(name, fallback = "download.bin")
}
