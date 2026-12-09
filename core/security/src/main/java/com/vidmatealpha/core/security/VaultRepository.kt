package com.vidmatealpha.core.security

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

interface VaultRepository {
    suspend fun store(id: String, data: ByteArray)
    suspend fun read(id: String): ByteArray?
    suspend fun delete(id: String): Boolean
    suspend fun list(): List<String>
}

/**
 * Encrypted, app-private vault storage. Each entry is written atomically and
 * encrypted with [VaultCrypto] (Android Keystore AES-GCM).
 */
class FileVaultRepository(
    context: Context,
    private val crypto: VaultCrypto = VaultCrypto(),
    directory: File = File(context.filesDir, "vault"),
) : VaultRepository {

    private val root = directory.apply { mkdirs() }

    override suspend fun store(id: String, data: ByteArray) = withContext(Dispatchers.IO) {
        val target = fileFor(id)
        val temp = File(root, "${target.name}.tmp")
        val encrypted = crypto.encrypt(data)
        temp.writeBytes(encrypted)
        check(temp.renameTo(target)) { "Could not commit vault entry" }
    }

    override suspend fun read(id: String): ByteArray? = withContext(Dispatchers.IO) {
        val file = fileFor(id)
        if (!file.exists()) return@withContext null
        crypto.decrypt(file.readBytes())
    }

    override suspend fun delete(id: String): Boolean = withContext(Dispatchers.IO) {
        fileFor(id).delete()
    }

    override suspend fun list(): List<String> = withContext(Dispatchers.IO) {
        root.listFiles()
            ?.filter { it.isFile && it.name.endsWith(SUFFIX) }
            ?.map { it.name.removeSuffix(SUFFIX) }
            ?.sorted()
            ?: emptyList()
    }

    private fun fileFor(id: String): File {
        require(VALID_ID.matches(id)) { "Invalid vault id" }
        return File(root, id + SUFFIX)
    }

    companion object {
        private const val SUFFIX = ".enc"
        private val VALID_ID = Regex("[A-Za-z0-9_-]{1,128}")
    }
}
