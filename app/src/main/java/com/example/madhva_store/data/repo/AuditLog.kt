package com.example.madhva_store.data.repo

import com.example.madhva_store.core.audit.AuditAction
import com.example.madhva_store.core.audit.AuditChain
import com.example.madhva_store.core.device.DeviceIdentity
import com.example.madhva_store.data.local.dao.AuditEventDao
import com.example.madhva_store.data.local.entity.AuditEventEntity
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuditLog @Inject constructor(
    private val dao: AuditEventDao,
    private val device: DeviceIdentity,
) {

    // Call inside the same transaction as the change it records, so a change never exists without its entry
    suspend fun record(
        actor: Actor,
        action: AuditAction,
        entityType: String,
        entityId: String,
        summary: String,
    ) {
        val latest = dao.latest()
        val draft = AuditEventEntity(
            id = UUID.randomUUID().toString(),
            sequence = (latest?.sequence ?: 0L) + 1,
            occurredAt = System.currentTimeMillis(),
            actorId = actor.id,
            actorName = actor.name,
            actorRole = actor.role.name,
            deviceId = device.id(),
            action = action.name,
            entityType = entityType,
            entityId = entityId,
            summary = summary,
            previousHash = latest?.hash ?: AuditChain.GENESIS_HASH,
            hash = "",
        )
        dao.insert(draft.copy(hash = AuditChain.hash(draft.previousHash, draft.chainFields())))
    }

    suspend fun verifyChain(): Boolean =
        AuditChain.isIntact(
            dao.all().map { event ->
                AuditChain.Link(
                    sequence = event.sequence,
                    previousHash = event.previousHash,
                    hash = event.hash,
                    fields = event.chainFields(),
                )
            },
        )

    // Everything except the hashes, in a fixed order. Changing this order breaks every existing entry.
    private fun AuditEventEntity.chainFields(): List<String> = listOf(
        sequence.toString(),
        occurredAt.toString(),
        actorId,
        actorName,
        actorRole,
        deviceId,
        action,
        entityType,
        entityId,
        summary,
    )
}
