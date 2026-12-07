package com.example.madhva_store.data.repo

import androidx.room.withTransaction
import com.example.madhva_store.core.audit.AuditAction
import com.example.madhva_store.core.security.MAX_PIN_ATTEMPTS
import com.example.madhva_store.core.security.PinAttempts
import com.example.madhva_store.core.security.PinHasher
import com.example.madhva_store.core.session.UserRole
import com.example.madhva_store.data.local.AppDatabase
import com.example.madhva_store.data.local.dao.OutboxOpDao
import com.example.madhva_store.data.local.dao.StaffUserDao
import com.example.madhva_store.data.local.entity.StaffUserEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StaffRepository @Inject constructor(
    private val database: AppDatabase,
    private val staffDao: StaffUserDao,
    private val outboxDao: OutboxOpDao,
    private val audit: AuditLog,
) {

    fun observeStaff(): Flow<List<Staff>> =
        staffDao.observeAll().map { rows -> rows.map { it.toStaff() } }

    suspend fun attemptLogin(staffId: String, pin: String): LoginResult =
        verifyPin(staffId, pin, failureSummary = "Wrong PIN at login")

    // Admin approvals (unlock now, discounts and voids later) count wrong PINs against the approving admin
    suspend fun approveWithAdminPin(adminId: String, pin: String): Boolean {
        val result = verifyPin(adminId, pin, failureSummary = "Wrong PIN on approval")
        return result is LoginResult.Success && result.staff.role == UserRole.ADMIN
    }

    suspend fun unlock(adminId: String, adminPin: String, staffId: String): Boolean {
        if (!approveWithAdminPin(adminId, adminPin)) return false
        return database.withTransaction {
            val admin = staffDao.findById(adminId) ?: return@withTransaction false
            val target = staffDao.findById(staffId) ?: return@withTransaction false
            if (!target.isLocked) return@withTransaction true

            val now = System.currentTimeMillis()
            staffDao.update(target.copy(isLocked = false, failedAttempts = 0, updatedAt = now))
            outboxDao.insert(
                outboxOp(
                    entityType = "StaffUser",
                    entityId = target.id,
                    operation = "UPDATE",
                    fields = mapOf("isLocked" to "false", "failedAttempts" to "0"),
                    now = now,
                ),
            )
            audit.record(admin.actor(), AuditAction.USER_UNLOCKED, "StaffUser", target.id, "Unlocked ${target.name}")
            true
        }
    }

    suspend fun addStaff(actor: Actor, draft: NewStaff): Staff {
        require(actor.role == UserRole.ADMIN) { "Only an admin can add staff" }
        require(draft.name.isNotBlank()) { "Name is required" }
        require(PinHasher.isValidPin(draft.pin)) { "PIN must be ${PinHasher.PIN_LENGTH} digits" }

        val stored = withContext(Dispatchers.Default) { PinHasher.hash(draft.pin) }
        val now = System.currentTimeMillis()
        val row = StaffUserEntity(
            id = UUID.randomUUID().toString(),
            name = draft.name.trim(),
            phone = draft.phone.trim(),
            role = draft.role.name,
            pinHash = stored.hashBase64,
            pinSalt = stored.saltBase64,
            pinIterations = stored.iterations,
            failedAttempts = 0,
            isLocked = false,
            isActive = true,
            createdAt = now,
            updatedAt = now,
            syncState = "PENDING",
        )
        database.withTransaction {
            staffDao.insert(row)
            outboxDao.insert(
                outboxOp(
                    entityType = "StaffUser",
                    entityId = row.id,
                    operation = "CREATE",
                    fields = mapOf("name" to row.name, "role" to row.role),
                    now = now,
                ),
            )
            audit.record(actor, AuditAction.STAFF_CREATED, "StaffUser", row.id, "Added ${row.role.lowercase()} ${row.name}")
        }
        return row.toStaff()
    }

    // The PIN is checked outside the transaction because PBKDF2 is slow. The state is re-read inside it.
    private suspend fun verifyPin(staffId: String, pin: String, failureSummary: String): LoginResult {
        val snapshot = staffDao.findById(staffId)
        if (snapshot == null || !snapshot.isActive) return LoginResult.NotAvailable
        if (snapshot.isLocked) return LoginResult.Locked

        val matches = withContext(Dispatchers.Default) { PinHasher.verify(pin, snapshot.toStoredPin()) }

        return database.withTransaction {
            val row = staffDao.findById(staffId) ?: return@withTransaction LoginResult.NotAvailable
            if (row.isLocked) return@withTransaction LoginResult.Locked
            val now = System.currentTimeMillis()

            if (matches) {
                if (row.failedAttempts != 0) {
                    staffDao.update(row.copy(failedAttempts = 0, updatedAt = now))
                    outboxDao.insert(
                        outboxOp("StaffUser", row.id, "UPDATE", mapOf("failedAttempts" to "0"), now),
                    )
                }
                return@withTransaction LoginResult.Success(row.toStaff())
            }

            val after = PinAttempts(row.failedAttempts).afterWrongPin()
            staffDao.update(row.copy(failedAttempts = after.failedCount, isLocked = after.isLocked, updatedAt = now))
            outboxDao.insert(
                outboxOp(
                    entityType = "StaffUser",
                    entityId = row.id,
                    operation = "UPDATE",
                    fields = mapOf("failedAttempts" to after.failedCount.toString(), "isLocked" to after.isLocked.toString()),
                    now = now,
                ),
            )
            audit.record(
                row.actor(),
                AuditAction.LOGIN_FAILED,
                "StaffUser",
                row.id,
                "$failureSummary (${after.failedCount} of $MAX_PIN_ATTEMPTS)",
            )
            if (after.isLocked) {
                audit.record(
                    row.actor(),
                    AuditAction.USER_LOCKED,
                    "StaffUser",
                    row.id,
                    "Locked after $MAX_PIN_ATTEMPTS wrong PINs",
                )
                LoginResult.Locked
            } else {
                LoginResult.WrongPin(after.attemptsLeft)
            }
        }
    }
}
