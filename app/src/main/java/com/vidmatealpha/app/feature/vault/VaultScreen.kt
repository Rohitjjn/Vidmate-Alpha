package com.vidmatealpha.app.feature.vault

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.vidmatealpha.core.security.PinStore
import com.vidmatealpha.core.security.VaultRepository
import java.util.UUID
import kotlinx.coroutines.launch

@Composable
fun VaultScreen(
    repository: VaultRepository,
    pinStore: PinStore,
) {
    var unlocked by remember { mutableStateOf(false) }
    var pin by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }
    var notes by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var newNote by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    suspend fun reload() {
        notes = repository.list().mapNotNull { id ->
            repository.read(id)?.toString(Charsets.UTF_8)?.let { id to it }
        }
    }

    LaunchedEffect(unlocked) {
        if (unlocked) reload()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Vault", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Notes are encrypted with an Android Keystore AES-GCM key. Only a PBKDF2 " +
                "hash of your PIN is stored.",
            style = MaterialTheme.typography.bodyMedium,
        )

        when {
            !pinStore.hasPin() -> Card {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Create a PIN", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = pin,
                        onValueChange = { pin = it.filter(Char::isDigit).take(8) },
                        label = { Text("4-8 digits") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        enabled = pin.length >= 4,
                        onClick = {
                            pinStore.setPin(pin.toCharArray())
                            pin = ""
                            unlocked = true
                        },
                    ) { Text("Create") }
                }
            }

            !unlocked -> Card {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter PIN", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = pin,
                        onValueChange = { pin = it.filter(Char::isDigit).take(8) },
                        label = { Text("PIN") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    pinError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    Button(
                        enabled = pin.isNotEmpty(),
                        onClick = {
                            if (pinStore.verify(pin.toCharArray())) {
                                pinError = null
                                pin = ""
                                unlocked = true
                            } else {
                                pinError = "Incorrect PIN"
                            }
                        },
                    ) { Text("Unlock") }
                }
            }

            else -> {
                Card {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("New private note", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = newNote,
                            onValueChange = { newNote = it },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                enabled = newNote.isNotBlank(),
                                onClick = {
                                    val text = newNote
                                    scope.launch {
                                        repository.store(
                                            "note_${UUID.randomUUID()}",
                                            text.toByteArray(Charsets.UTF_8),
                                        )
                                        newNote = ""
                                        reload()
                                    }
                                },
                            ) { Text("Save") }
                            TextButton(onClick = {
                                pinStore.clear()
                                unlocked = false
                                notes = emptyList()
                            }) { Text("Lock") }
                        }
                    }
                }

                if (notes.isEmpty()) {
                    Text("No vault items yet.", style = MaterialTheme.typography.bodyMedium)
                }

                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(notes, key = { it.first }) { (id, text) ->
                        Card {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(text, style = MaterialTheme.typography.bodyLarge)
                                TextButton(onClick = {
                                    scope.launch {
                                        repository.delete(id)
                                        reload()
                                    }
                                }) { Text("Delete") }
                            }
                        }
                    }
                }
            }
        }
    }
}
