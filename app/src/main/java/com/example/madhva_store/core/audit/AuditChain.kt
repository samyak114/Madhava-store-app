package com.example.madhva_store.core.audit

import java.security.MessageDigest

// Each audit entry stores a SHA-256 over the previous entry's hash and its own content.
// Changing or removing any entry breaks the chain, and the break shows up in verification.
object AuditChain {
    const val GENESIS_HASH = "GENESIS"

    private const val SEPARATOR = "\u001F"

    data class Link(
        val sequence: Long,
        val previousHash: String,
        val hash: String,
        val fields: List<String>,
    )

    fun hash(previousHash: String, fields: List<String>): String {
        val content = (listOf(previousHash) + fields).joinToString(SEPARATOR)
        return MessageDigest.getInstance("SHA-256")
            .digest(content.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
    }

    // True when sequences run 1..n with no gaps, each link points at the one before, and every hash recomputes
    fun isIntact(links: List<Link>): Boolean {
        var previous = GENESIS_HASH
        links.forEachIndexed { index, link ->
            if (link.sequence != index + 1L) return false
            if (link.previousHash != previous) return false
            if (hash(link.previousHash, link.fields) != link.hash) return false
            previous = link.hash
        }
        return true
    }
}
