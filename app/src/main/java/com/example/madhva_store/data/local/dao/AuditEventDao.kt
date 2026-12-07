package com.example.madhva_store.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.madhva_store.data.local.entity.AuditEventEntity

// Append-only by design: there is deliberately no update or delete method
@Dao
interface AuditEventDao {

    @Insert
    suspend fun insert(event: AuditEventEntity)

    @Query("SELECT * FROM audit_events ORDER BY sequence DESC LIMIT 1")
    suspend fun latest(): AuditEventEntity?

    @Query("SELECT * FROM audit_events ORDER BY sequence ASC")
    suspend fun all(): List<AuditEventEntity>
}
