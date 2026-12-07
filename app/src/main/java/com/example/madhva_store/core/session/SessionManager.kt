package com.example.madhva_store.core.session

import com.example.madhva_store.data.repo.Staff
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class StaffSession(
    val staffId: String,
    val name: String,
    val role: UserRole,
)

// The signed-in person for this counter. Held in memory only, so a restart always shows the login.
@Singleton
class SessionManager @Inject constructor() {

    private val current = MutableStateFlow<StaffSession?>(null)
    val session: StateFlow<StaffSession?> = current.asStateFlow()

    private var lastActivityMillis = 0L

    fun signIn(staff: Staff) {
        current.value = StaffSession(staff.id, staff.name, staff.role)
        touch()
    }

    fun signOut() {
        current.value = null
    }

    // Called on every touch, so the inactivity timer restarts
    fun touch() {
        lastActivityMillis = System.currentTimeMillis()
    }

    fun isTimedOut(): Boolean =
        current.value != null && isInactivityExpired(lastActivityMillis, System.currentTimeMillis())
}
