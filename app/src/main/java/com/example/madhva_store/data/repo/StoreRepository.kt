package com.example.madhva_store.data.repo

import androidx.room.withTransaction
import com.example.madhva_store.core.audit.AuditAction
import com.example.madhva_store.core.security.PinHasher
import com.example.madhva_store.core.session.UserRole
import com.example.madhva_store.data.local.AppDatabase
import com.example.madhva_store.data.local.dao.ExpenseCategoryDao
import com.example.madhva_store.data.local.dao.OutboxOpDao
import com.example.madhva_store.data.local.dao.StaffUserDao
import com.example.madhva_store.data.local.dao.StoreSettingsDao
import com.example.madhva_store.data.local.entity.ExpenseCategoryEntity
import com.example.madhva_store.data.local.entity.STORE_SETTINGS_ID
import com.example.madhva_store.data.local.entity.StaffUserEntity
import com.example.madhva_store.data.local.entity.StoreSettingsEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StoreRepository @Inject constructor(
    private val database: AppDatabase,
    private val settingsDao: StoreSettingsDao,
    private val staffDao: StaffUserDao,
    private val categoryDao: ExpenseCategoryDao,
    private val outboxDao: OutboxOpDao,
    private val audit: AuditLog,
) {

    fun observeStore(): Flow<StoreInfo?> =
        settingsDao.observe().map { row -> row?.let { StoreInfo(it.name, it.address, it.phone) } }

    // Creates the store, the first admin, and the default expense categories in one transaction
    suspend fun completeSetup(draft: SetupDraft): Staff {
        require(draft.storeName.isNotBlank()) { "Store name is required" }
        require(draft.adminName.isNotBlank()) { "Admin name is required" }
        require(PinHasher.isValidPin(draft.adminPin)) { "PIN must be ${PinHasher.PIN_LENGTH} digits" }

        val stored = withContext(Dispatchers.Default) { PinHasher.hash(draft.adminPin) }
        val now = System.currentTimeMillis()
        val admin = StaffUserEntity(
            id = UUID.randomUUID().toString(),
            name = draft.adminName.trim(),
            phone = draft.adminPhone.trim(),
            role = UserRole.ADMIN.name,
            pinHash = stored.hashBase64,
            pinSalt = stored.saltBase64,
            pinIterations = stored.iterations,
            failedAttempts = 0,
            isLocked = false,
            isActive = true,
            createdAt = now,
            updatedAt = now,
            syncState = SYNC_PENDING,
        )
        val settings = StoreSettingsEntity(
            id = STORE_SETTINGS_ID,
            name = draft.storeName.trim(),
            address = draft.storeAddress.trim(),
            phone = draft.storePhone.trim(),
            paperWidthMm = draft.paperWidthMm,
            discountStaffLimitPct = DEFAULT_DISCOUNT_STAFF_LIMIT_PCT,
            returnWindowDays = DEFAULT_RETURN_WINDOW_DAYS,
            allowNegativeStock = false,
            receiptFooter = "",
            createdAt = now,
            updatedAt = now,
        )
        val categories = draft.expenseCategories
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .map { name ->
                ExpenseCategoryEntity(
                    id = UUID.randomUUID().toString(),
                    name = name,
                    isActive = true,
                    createdAt = now,
                    updatedAt = now,
                )
            }
        val actor = admin.actor()

        database.withTransaction {
            check(settingsDao.count() == 0) { "Store is already set up" }
            settingsDao.insert(settings)
            staffDao.insert(admin)
            categoryDao.insertAll(categories)

            outboxDao.insert(
                outboxOp(
                    entityType = "StoreSettings",
                    entityId = settings.id,
                    operation = "CREATE",
                    fields = mapOf("name" to settings.name, "address" to settings.address, "phone" to settings.phone),
                    now = now,
                ),
            )
            outboxDao.insert(
                outboxOp(
                    entityType = "StaffUser",
                    entityId = admin.id,
                    operation = "CREATE",
                    fields = mapOf("name" to admin.name, "role" to admin.role),
                    now = now,
                ),
            )
            categories.forEach { category ->
                outboxDao.insert(
                    outboxOp(
                        entityType = "ExpenseCategory",
                        entityId = category.id,
                        operation = "CREATE",
                        fields = mapOf("name" to category.name),
                        now = now,
                    ),
                )
            }

            audit.record(actor, AuditAction.STAFF_CREATED, "StaffUser", admin.id, "Admin account created")
            audit.record(actor, AuditAction.SETTING_CHANGED, "StoreSettings", settings.id, "Store set up")
            audit.record(
                actor,
                AuditAction.EXPENSE_CATEGORY_CHANGED,
                "ExpenseCategory",
                "default",
                "${categories.size} default expense categories added",
            )
        }
        return admin.toStaff()
    }

    private companion object {
        const val SYNC_PENDING = "PENDING"
        const val DEFAULT_DISCOUNT_STAFF_LIMIT_PCT = 30
        const val DEFAULT_RETURN_WINDOW_DAYS = 15
    }
}
