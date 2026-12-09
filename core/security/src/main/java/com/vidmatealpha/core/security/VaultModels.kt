package com.vidmatealpha.core.security

import kotlinx.serialization.Serializable

@Serializable
data class VaultNoteSummary(
    val id: String,
    val title: String,
    val updatedAt: Long,
)

@Serializable
data class VaultIndex(
    val notes: List<VaultNoteSummary> = emptyList(),
)
