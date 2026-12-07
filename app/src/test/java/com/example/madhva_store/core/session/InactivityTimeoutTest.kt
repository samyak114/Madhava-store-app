package com.example.madhva_store.core.session

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InactivityTimeoutTest {

    private val start = 1_000_000L

    @Test
    fun justUnderTenMinutesIsNotExpired() {
        assertFalse(isInactivityExpired(start, start + INACTIVITY_TIMEOUT_MILLIS - 1))
    }

    @Test
    fun exactlyTenMinutesIsExpired() {
        assertTrue(isInactivityExpired(start, start + INACTIVITY_TIMEOUT_MILLIS))
    }

    @Test
    fun recentActivityIsNotExpired() {
        assertFalse(isInactivityExpired(start, start + 5_000L))
    }

    @Test
    fun timeoutIsTenMinutes() {
        assertTrue(INACTIVITY_TIMEOUT_MILLIS == 600_000L)
    }
}
