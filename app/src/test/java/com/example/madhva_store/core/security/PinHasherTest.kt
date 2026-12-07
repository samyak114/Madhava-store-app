package com.example.madhva_store.core.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PinHasherTest {

    @Test
    fun correctPinVerifies() {
        val stored = PinHasher.hash("123456")
        assertTrue(PinHasher.verify("123456", stored))
    }

    @Test
    fun wrongPinDoesNotVerify() {
        val stored = PinHasher.hash("123456")
        assertFalse(PinHasher.verify("123457", stored))
    }

    @Test
    fun malformedPinNeverVerifies() {
        val stored = PinHasher.hash("123456")
        assertFalse(PinHasher.verify("12345", stored))
        assertFalse(PinHasher.verify("1234567", stored))
        assertFalse(PinHasher.verify("12345a", stored))
        assertFalse(PinHasher.verify("", stored))
    }

    @Test
    fun samePinGetsDifferentSaltAndHash() {
        val first = PinHasher.hash("000000")
        val second = PinHasher.hash("000000")
        assertNotEquals(first.saltBase64, second.saltBase64)
        assertNotEquals(first.hashBase64, second.hashBase64)
    }

    @Test
    fun hashUsesConfiguredIterations() {
        assertEquals(PinHasher.ITERATIONS, PinHasher.hash("654321").iterations)
    }

    @Test
    fun hashDoesNotContainThePin() {
        val stored = PinHasher.hash("482915")
        assertFalse(stored.hashBase64.contains("482915"))
        assertFalse(stored.saltBase64.contains("482915"))
    }

    @Test
    fun isValidPinAcceptsOnlySixDigits() {
        assertTrue(PinHasher.isValidPin("000000"))
        assertTrue(PinHasher.isValidPin("987654"))
        assertFalse(PinHasher.isValidPin("12345"))
        assertFalse(PinHasher.isValidPin("1234567"))
        assertFalse(PinHasher.isValidPin("12a456"))
        assertFalse(PinHasher.isValidPin("12 456"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun hashRejectsMalformedPin() {
        PinHasher.hash("12ab56")
    }
}
