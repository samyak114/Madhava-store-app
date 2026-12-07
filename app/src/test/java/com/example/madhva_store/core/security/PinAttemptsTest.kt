package com.example.madhva_store.core.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PinAttemptsTest {

    @Test
    fun freshProfileIsNotLockedAndHasFullAttempts() {
        val attempts = PinAttempts()
        assertFalse(attempts.isLocked)
        assertEquals(MAX_PIN_ATTEMPTS, attempts.attemptsLeft)
    }

    @Test
    fun fourWrongPinsDoNotLock() {
        var attempts = PinAttempts()
        repeat(4) { attempts = attempts.afterWrongPin() }
        assertFalse(attempts.isLocked)
        assertEquals(1, attempts.attemptsLeft)
    }

    @Test
    fun fifthWrongPinLocks() {
        var attempts = PinAttempts()
        repeat(5) { attempts = attempts.afterWrongPin() }
        assertTrue(attempts.isLocked)
        assertEquals(0, attempts.attemptsLeft)
    }

    @Test
    fun attemptsLeftCountsDownAfterWrongPins() {
        val afterThree = PinAttempts().afterWrongPin().afterWrongPin().afterWrongPin()
        assertEquals(2, afterThree.attemptsLeft)
    }

    @Test
    fun correctPinClearsCountWhenNotLocked() {
        val attempts = PinAttempts().afterWrongPin().afterWrongPin().afterCorrectPin()
        assertEquals(MAX_PIN_ATTEMPTS, attempts.attemptsLeft)
        assertFalse(attempts.isLocked)
    }

    @Test
    fun correctPinDoesNotUnlockLockedProfile() {
        var attempts = PinAttempts()
        repeat(5) { attempts = attempts.afterWrongPin() }
        val afterCorrect = attempts.afterCorrectPin()
        assertTrue(afterCorrect.isLocked)
    }

    @Test
    fun wrongPinsDoNotIncreaseCountOnceLocked() {
        var attempts = PinAttempts()
        repeat(5) { attempts = attempts.afterWrongPin() }
        assertEquals(5, attempts.afterWrongPin().failedCount)
    }

    @Test
    fun adminUnlockResetsLockedProfile() {
        var attempts = PinAttempts()
        repeat(5) { attempts = attempts.afterWrongPin() }
        val unlocked = attempts.unlockedByAdmin()
        assertFalse(unlocked.isLocked)
        assertEquals(MAX_PIN_ATTEMPTS, unlocked.attemptsLeft)
    }
}
