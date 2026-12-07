package com.example.madhva_store.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// Single row. The fixed key means a second store row can never exist.
const val STORE_SETTINGS_ID = "store"

@Entity(tableName = "store_settings")
data class StoreSettingsEntity(
    @PrimaryKey val id: String,
    val name: String,
    val address: String,
    val phone: String,
    val paperWidthMm: Int,
    val discountStaffLimitPct: Int,
    val returnWindowDays: Int,
    val allowNegativeStock: Boolean,
    val receiptFooter: String,
    val createdAt: Long,
    val updatedAt: Long,
)
