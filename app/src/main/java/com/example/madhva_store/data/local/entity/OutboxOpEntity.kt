package com.example.madhva_store.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// Every write is queued here. Nothing sends it yet, so Firebase later replaces the sender only.
@Entity(tableName = "outbox_ops")
data class OutboxOpEntity(
    @PrimaryKey val id: String,
    val entityType: String,
    val entityId: String,
    val operation: String,
    val payload: String,
    val attempts: Int,
    val lastError: String?,
    val createdAt: Long,
)
