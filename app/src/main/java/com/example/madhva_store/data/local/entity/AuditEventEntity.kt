package com.example.madhva_store.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// Append-only. The hash chain links each row to the one before it (see core/audit/AuditChain.kt).
@Entity(
    tableName = "audit_events",
    indices = [Index(value = ["sequence"], unique = true)],
)
data class AuditEventEntity(
    @PrimaryKey val id: String,
    val sequence: Long,
    val occurredAt: Long,
    val actorId: String,
    val actorName: String,
    val actorRole: String,
    val deviceId: String,
    val action: String,
    val entityType: String,
    val entityId: String,
    val summary: String,
    val previousHash: String,
    val hash: String,
)
