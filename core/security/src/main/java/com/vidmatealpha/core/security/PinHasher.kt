package com.vidmatealpha.core.security

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class HashedPin(
    val salt: ByteArray,
    val hash: ByteArray,
    val iterations: Int,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is HashedPin) return false
        return iterations == other.iterations &&
            salt.contentEquals(other.salt) &&
            hash.contentEquals(other.hash)
    }

    override fun hashCode(): Int {
        var result = salt.contentHashCode()
        result = 31 * result + hash.contentHashCode()
        result = 31 * result + iterations
        return result
    }
}

/**
 * PBKDF2-HMAC-SHA256 PIN hashing. The PIN itself is never stored.
 */
object PinHasher {

    const val DEFAULT_ITERATIONS = 120_000
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_BYTES = 16

    fun newSalt(): ByteArray = ByteArray(SALT_BYTES).also { SecureRandom().nextBytes(it) } // NOSONAR - non-secret salt

    fun hash(
        pin: CharArray,
        salt: ByteArray = newSalt(),
        iterations: Int = DEFAULT_ITERATIONS,
    ): HashedPin {
        require(pin.isNotEmpty()) { "PIN must not be empty" }
        require(iterations > 0) { "Iterations must be positive" }

        val spec = PBEKeySpec(pin, salt, iterations, KEY_LENGTH_BITS)
        try {
            val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            val hash = factory.generateSecret(spec).encoded
            return HashedPin(salt = salt, hash = hash, iterations = iterations)
        } finally {
            spec.clearPassword()
            pin.fill('\u0000')
        }
    }

    fun verify(pin: CharArray, stored: HashedPin): Boolean {
        val candidate = try {
            hash(pin.copyOf(), stored.salt, stored.iterations)
        } finally {
            pin.fill('\u0000')
        }
        return MessageDigest.isEqual(candidate.hash, stored.hash)
    }
}
