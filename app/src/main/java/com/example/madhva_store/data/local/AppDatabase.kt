package com.example.madhva_store.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.madhva_store.data.local.dao.AuditEventDao
import com.example.madhva_store.data.local.dao.ExpenseCategoryDao
import com.example.madhva_store.data.local.dao.OutboxOpDao
import com.example.madhva_store.data.local.dao.StaffUserDao
import com.example.madhva_store.data.local.dao.StoreSettingsDao
import com.example.madhva_store.data.local.entity.AuditEventEntity
import com.example.madhva_store.data.local.entity.ExpenseCategoryEntity
import com.example.madhva_store.data.local.entity.OutboxOpEntity
import com.example.madhva_store.data.local.entity.StaffUserEntity
import com.example.madhva_store.data.local.entity.StoreSettingsEntity

// Version 1 is the first release. Every later change needs a Room migration. Never destructive.
@Database(
    entities = [
        StoreSettingsEntity::class,
        StaffUserEntity::class,
        ExpenseCategoryEntity::class,
        OutboxOpEntity::class,
        AuditEventEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun storeSettingsDao(): StoreSettingsDao
    abstract fun staffUserDao(): StaffUserDao
    abstract fun expenseCategoryDao(): ExpenseCategoryDao
    abstract fun outboxOpDao(): OutboxOpDao
    abstract fun auditEventDao(): AuditEventDao
}
