package com.example.madhva_store.data.repo

import com.example.madhva_store.core.security.StoredPin
import com.example.madhva_store.core.session.UserRole
import com.example.madhva_store.data.local.entity.StaffUserEntity

data class StoreInfo(
    val name: String,
    val address: String,
    val phone: String,
)

// The person performing a change. It is written into the audit log.
data class Actor(
    val id: String,
    val name: String,
    val role: UserRole,
)

data class Staff(
    val id: String,
    val name: String,
    val phone: String,
    val role: UserRole,
    val failedAttempts: Int,
    val isLocked: Boolean,
    val isActive: Boolean,
)

data class SetupDraft(
    val storeName: String,
    val storeAddress: String,
    val storePhone: String,
    val adminName: String,
    val adminPhone: String,
    val adminPin: String,
    val paperWidthMm: Int,
    val expenseCategories: List<String>,
)

data class NewStaff(
    val name: String,
    val phone: String,
    val role: UserRole,
    val pin: String,
)

sealed interface LoginResult {
    data class Success(val staff: Staff) : LoginResult
    data class WrongPin(val attemptsLeft: Int) : LoginResult
    data object Locked : LoginResult
    data object NotAvailable : LoginResult
}

fun StaffUserEntity.toStaff(): Staff = Staff(
    id = id,
    name = name,
    phone = phone,
    role = UserRole.valueOf(role),
    failedAttempts = failedAttempts,
    isLocked = isLocked,
    isActive = isActive,
)

fun StaffUserEntity.actor(): Actor = Actor(id = id, name = name, role = UserRole.valueOf(role))

fun StaffUserEntity.toStoredPin(): StoredPin = StoredPin(
    hashBase64 = pinHash,
    saltBase64 = pinSalt,
    iterations = pinIterations,
)
