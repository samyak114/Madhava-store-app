package com.example.madhva_store.core.security

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class StoredPin(
    val hashBase64: String,
    val saltBase64: String,
    val iterations: Int,
)

// PBKDF2 with a per-user random salt. Never store the PIN or a plain SHA-256 of it.
object PinHasher {
    const val ITERATIONS = 100_000
    const val PIN_LENGTH = 6

    private const val KEY_BITS = 256
    private const val SALT_BYTES = 16
    private const val ALGORITHM = "PBKDF2WithHmacSHA256"
    private val random = SecureRandom()

    fun isValidPin(pin: String): Boolean =
        pin.length == PIN_LENGTH && pin.all { it in '0'..'9' }

    fun hash(pin: String): StoredPin {
        require(isValidPin(pin)) { "PIN must be $PIN_LENGTH digits" }
        val salt = ByteArray(SALT_BYTES).also { random.nextBytes(it) }
        val key = derive(pin, salt, ITERATIONS)
        return StoredPin(
            hashBase64 = Base64.getEncoder().encodeToString(key),
            saltBase64 = Base64.getEncoder().encodeToString(salt),
            iterations = ITERATIONS,
        )
    }

    fun verify(pin: String, stored: StoredPin): Boolean {
        if (!isValidPin(pin)) return false
        val expected = Base64.getDecoder().decode(stored.hashBase64)
        val salt = Base64.getDecoder().decode(stored.saltBase64)
        val actual = derive(pin, salt, stored.iterations)
        // Constant-time comparison
        return MessageDigest.isEqual(expected, actual)
    }

    private fun derive(pin: String, salt: ByteArray, iterations: Int): ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), salt, iterations, KEY_BITS)
        try {
            return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }
}
