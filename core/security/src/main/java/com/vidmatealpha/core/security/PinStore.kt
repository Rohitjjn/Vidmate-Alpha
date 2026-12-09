package com.vidmatealpha.core.security

import android.content.Context
import android.util.Base64

/**
 * Stores only the PBKDF2 hash of the vault PIN. The PIN itself is never
 * persisted. Verification is constant-time inside [PinHasher].
 */
class PinStore(
    context: Context,
    preferencesName: String = "vault_pin",
) {

    private val prefs = context.getSharedPreferences(preferencesName, Context.MODE_PRIVATE)

    fun hasPin(): Boolean = prefs.contains(KEY_HASH)

    fun setPin(pin: CharArray) {
        val hashed = PinHasher.hash(pin)
        prefs.edit()
            .putString(KEY_SALT, Base64.encodeToString(hashed.salt, Base64.NO_WRAP))
            .putString(KEY_HASH, Base64.encodeToString(hashed.hash, Base64.NO_WRAP))
            .putInt(KEY_ITERATIONS, hashed.iterations)
            .apply()
    }

    fun verify(pin: CharArray): Boolean {
        val stored = storedHash() ?: return false
        return PinHasher.verify(pin, stored)
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    private fun storedHash(): HashedPin? {
        val salt = prefs.getString(KEY_SALT, null) ?: return null
        val hash = prefs.getString(KEY_HASH, null) ?: return null
        val iterations = prefs.getInt(KEY_ITERATIONS, PinHasher.DEFAULT_ITERATIONS)
        return HashedPin(
            salt = Base64.decode(salt, Base64.NO_WRAP),
            hash = Base64.decode(hash, Base64.NO_WRAP),
            iterations = iterations,
        )
    }

    private companion object {
        const val KEY_SALT = "pin_salt"
        const val KEY_HASH = "pin_hash"
        const val KEY_ITERATIONS = "pin_iterations"
    }
}
