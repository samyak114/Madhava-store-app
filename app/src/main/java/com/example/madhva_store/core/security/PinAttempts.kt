package com.example.madhva_store.core.security

const val MAX_PIN_ATTEMPTS = 5

// Five wrong PINs lock the profile. Only an admin can unlock it (design Section 5, Screen 1).
data class PinAttempts(val failedCount: Int = 0) {
    val isLocked: Boolean get() = failedCount >= MAX_PIN_ATTEMPTS
    val attemptsLeft: Int get() = (MAX_PIN_ATTEMPTS - failedCount).coerceAtLeast(0)

    fun afterWrongPin(): PinAttempts =
        if (isLocked) this else copy(failedCount = failedCount + 1)

    // A correct PIN clears the count, but never unlocks a locked profile
    fun afterCorrectPin(): PinAttempts =
        if (isLocked) this else PinAttempts()

    fun unlockedByAdmin(): PinAttempts = PinAttempts()
}
