package com.example.madhva_store.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// Soft delete through isActive, so past reports keep their category names
@Entity(tableName = "expense_categories")
data class ExpenseCategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val isActive: Boolean,
    val createdAt: Long,
    val updatedAt: Long,
)
