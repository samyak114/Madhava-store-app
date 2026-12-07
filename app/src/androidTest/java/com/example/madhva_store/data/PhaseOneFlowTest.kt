package com.example.madhva_store.data

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.madhva_store.core.device.DeviceIdentity
import com.example.madhva_store.core.session.UserRole
import com.example.madhva_store.data.local.AppDatabase
import com.example.madhva_store.data.repo.Actor
import com.example.madhva_store.data.repo.AuditLog
import com.example.madhva_store.data.repo.LoginResult
import com.example.madhva_store.data.repo.NewStaff
import com.example.madhva_store.data.repo.SetupDraft
import com.example.madhva_store.data.repo.StaffRepository
import com.example.madhva_store.data.repo.StoreRepository
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

// Runs the Phase 1 rules end to end against an in-memory Room database on the device
@RunWith(AndroidJUnit4::class)
class PhaseOneFlowTest {

    private lateinit var db: AppDatabase
    private lateinit var store: StoreRepository
    private lateinit var staff: StaffRepository
    private lateinit var audit: AuditLog

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        audit = AuditLog(db.auditEventDao(), DeviceIdentity(context))
        store = StoreRepository(
            database = db,
            settingsDao = db.storeSettingsDao(),
            staffDao = db.staffUserDao(),
            categoryDao = db.expenseCategoryDao(),
            outboxDao = db.outboxOpDao(),
            audit = audit,
        )
        staff = StaffRepository(
            database = db,
            staffDao = db.staffUserDao(),
            outboxDao = db.outboxOpDao(),
            audit = audit,
        )
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun completeSetup(adminPin: String = ADMIN_PIN): String = runBlocking {
        store.completeSetup(
            SetupDraft(
                storeName = "Madhva Boutique",
                storeAddress = "",
                storePhone = "",
                adminName = "Owner",
                adminPhone = "",
                adminPin = adminPin,
                paperWidthMm = 80,
                expenseCategories = listOf("Rent", "Salaries"),
            ),
        ).id
    }

    @Test
    fun setupCreatesAdminWithWorkingPin() = runBlocking {
        val adminId = completeSetup()
        assertTrue(staff.attemptLogin(adminId, ADMIN_PIN) is LoginResult.Success)
        assertTrue(audit.verifyChain())
    }

    @Test
    fun setupCannotRunTwice() {
        completeSetup()
        val second = runCatching {
            runBlocking {
                store.completeSetup(SetupDraft("Second", "", "", "Other", "", "222222", 58, emptyList()))
            }
        }
        assertTrue(second.isFailure)
    }

    @Test
    fun fiveWrongPinsLockTheProfileAndCorrectPinIsRefused() = runBlocking {
        val adminId = completeSetup()
        listOf(4, 3, 2, 1).forEach { left ->
            assertEquals(LoginResult.WrongPin(left), staff.attemptLogin(adminId, "000000"))
        }
        assertEquals(LoginResult.Locked, staff.attemptLogin(adminId, "000000"))
        assertEquals(LoginResult.Locked, staff.attemptLogin(adminId, ADMIN_PIN))
        assertTrue(audit.verifyChain())
    }

    @Test
    fun adminUnlocksLockedStaffOnlyWithCorrectAdminPin() = runBlocking {
        val adminId = completeSetup()
        val cashier = staff.addStaff(
            actor = Actor(adminId, "Owner", UserRole.ADMIN),
            draft = NewStaff("Priya", "", UserRole.STAFF, "222222"),
        )
        repeat(5) { staff.attemptLogin(cashier.id, "999999") }
        assertEquals(LoginResult.Locked, staff.attemptLogin(cashier.id, "222222"))

        assertFalse(staff.unlock(adminId, "000000", cashier.id))
        assertTrue(staff.unlock(adminId, ADMIN_PIN, cashier.id))
        assertTrue(staff.attemptLogin(cashier.id, "222222") is LoginResult.Success)
        assertTrue(audit.verifyChain())
    }

    @Test
    fun staffCannotApproveOrAddStaff() = runBlocking {
        val adminId = completeSetup()
        val cashier = staff.addStaff(
            actor = Actor(adminId, "Owner", UserRole.ADMIN),
            draft = NewStaff("Ravi", "", UserRole.STAFF, "333333"),
        )
        assertFalse(staff.approveWithAdminPin(cashier.id, "333333"))

        val refused = runCatching {
            staff.addStaff(
                actor = Actor(cashier.id, cashier.name, UserRole.STAFF),
                draft = NewStaff("Extra", "", UserRole.STAFF, "444444"),
            )
        }
        assertTrue(refused.isFailure)
    }

    private companion object {
        const val ADMIN_PIN = "111111"
    }
}
