package com.example.madhva_store.data.repo

import com.example.madhva_store.data.local.entity.OutboxOpEntity
import java.util.UUID

// Builds a queued write. Never put PIN hashes or salts in the payload.
fun outboxOp(
    entityType: String,
    entityId: String,
    operation: String,
    fields: Map<String, String>,
    now: Long,
): OutboxOpEntity = OutboxOpEntity(
    id = UUID.randomUUID().toString(),
    entityType = entityType,
    entityId = entityId,
    operation = operation,
    payload = fields.entries.joinToString(prefix = "{", postfix = "}") { (key, value) ->
        "\"${key}\":\"${value.escapeJson()}\""
    },
    attempts = 0,
    lastError = null,
    createdAt = now,
)

private fun String.escapeJson(): String = replace("\\", "\\\\").replace("\"", "\\\"")
