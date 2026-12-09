package com.vidmatealpha.app.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector

enum class Destination(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Filled.Home),
    DOWNLOADS("Downloads", Icons.AutoMirrored.Filled.List),
    LIBRARY("Library", Icons.Filled.Star),
    VAULT("Vault", Icons.Filled.Lock),
    SETTINGS("Settings", Icons.Filled.Settings),
}
