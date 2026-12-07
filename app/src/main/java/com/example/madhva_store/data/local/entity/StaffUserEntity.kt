package com.example.madhva_store.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// Staff are deactivated, never deleted, so past bills keep their staff name
@Entity(tableName = "staff_users")
data class StaffUserEntity(
    @PrimaryKey val id: String,
    val name: String,
    val phone: String,
    val role: String,
    val pinHash: String,
    val pinSalt: String,
    val pinIterations: Int,
    val failedAttempts: Int,
    val isLocked: Boolean,
    val isActive: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
    val syncState: String,
)
