package com.example.madhva_store.core.audit

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuditChainTest {

    private fun chainOf(vararg summaries: String): List<AuditChain.Link> {
        var previous = AuditChain.GENESIS_HASH
        return summaries.mapIndexed { index, summary ->
            val fields = listOf((index + 1).toString(), "1000", "actor", "Priya", "STAFF", "device", "LOGIN_FAILED", "StaffUser", "id", summary)
            val hash = AuditChain.hash(previous, fields)
            AuditChain.Link(sequence = index + 1L, previousHash = previous, hash = hash, fields = fields).also {
                previous = hash
            }
        }
    }

    @Test
    fun hashIsDeterministic() {
        val fields = listOf("a", "b")
        assertEquals(AuditChain.hash("GENESIS", fields), AuditChain.hash("GENESIS", fields))
    }

    @Test
    fun hashChangesWhenPreviousHashChanges() {
        val fields = listOf("a", "b")
        assertFalse(AuditChain.hash("GENESIS", fields) == AuditChain.hash("OTHER", fields))
    }

    @Test
    fun intactChainVerifies() {
        assertTrue(AuditChain.isIntact(chainOf("one", "two", "three")))
    }

    @Test
    fun emptyChainVerifies() {
        assertTrue(AuditChain.isIntact(emptyList()))
    }

    @Test
    fun editedEntryBreaksChain() {
        val links = chainOf("one", "two", "three").toMutableList()
        val edited = links[1].fields.toMutableList().also { it[9] = "changed" }
        links[1] = links[1].copy(fields = edited)
        assertFalse(AuditChain.isIntact(links))
    }

    @Test
    fun removedEntryBreaksChain() {
        val links = chainOf("one", "two", "three")
        assertFalse(AuditChain.isIntact(listOf(links[0], links[2])))
    }

    @Test
    fun wrongPreviousLinkBreaksChain() {
        val links = chainOf("one", "two")
        assertFalse(AuditChain.isIntact(listOf(links[0], links[1].copy(previousHash = "forged"))))
    }
}
