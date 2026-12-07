package com.example.madhva_store.features.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.madhva_store.core.session.UserRole
import com.example.madhva_store.core.session.SessionManager
import com.example.madhva_store.data.repo.LoginResult
import com.example.madhva_store.data.repo.Staff
import com.example.madhva_store.data.repo.StaffRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val PIN_LENGTH = 6

data class LoginState(
    val tiles: List<Staff> = emptyList(),
    val admins: List<Staff> = emptyList(),
    val selected: Staff? = null,
    val pin: String = "",
    val message: String? = null,
    val busy: Boolean = false,
    val unlockTarget: Staff? = null,
    val unlockError: String? = null,
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val staff: StaffRepository,
    private val session: SessionManager,
) : ViewModel() {

    private val _state = MutableStateFlow(LoginState())
    val state: StateFlow<LoginState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            staff.observeStaff().collect { all ->
                _state.update { current ->
                    current.copy(
                        tiles = all.filter { it.isActive },
                        // Only unlocked admins can approve an unlock
                        admins = all.filter { it.isActive && it.role == UserRole.ADMIN && !it.isLocked },
                    )
                }
            }
        }
    }

    fun onTileTapped(member: Staff) {
        if (member.isLocked) {
            _state.update { it.copy(unlockTarget = member, unlockError = null) }
        } else {
            _state.update { it.copy(selected = member, pin = "", message = null) }
        }
    }

    fun onBack() {
        _state.update { it.copy(selected = null, pin = "", message = null) }
    }

    fun onDigit(digit: Char) {
        val current = _state.value
        val member = current.selected ?: return
        if (current.busy || current.pin.length >= PIN_LENGTH) return

        val entered = current.pin + digit
        _state.update { it.copy(pin = entered, message = null) }
        if (entered.length == PIN_LENGTH) submit(member, entered)
    }

    fun onBackspace() {
        _state.update { it.copy(pin = it.pin.dropLast(1), message = null) }
    }

    private fun submit(member: Staff, pin: String) {
        _state.update { it.copy(busy = true) }
        viewModelScope.launch {
            when (val result = staff.attemptLogin(member.id, pin)) {
                is LoginResult.Success -> {
                    session.signIn(result.staff)
                    _state.update { it.copy(selected = null, pin = "", busy = false) }
                }

                is LoginResult.WrongPin -> _state.update {
                    it.copy(
                        pin = "",
                        busy = false,
                        message = "Incorrect PIN. ${result.attemptsLeft} ${attempts(result.attemptsLeft)} left.",
                    )
                }

                LoginResult.Locked -> _state.update {
                    it.copy(
                        selected = null,
                        pin = "",
                        busy = false,
                        message = "${member.name} is locked. Ask an admin to unlock.",
                    )
                }

                LoginResult.NotAvailable -> _state.update {
                    it.copy(selected = null, pin = "", busy = false, message = "This profile is not available.")
                }
            }
        }
    }

    fun approveUnlock(admin: Staff, adminPin: String) {
        val target = _state.value.unlockTarget ?: return
        viewModelScope.launch {
            val unlocked = staff.unlock(admin.id, adminPin, target.id)
            if (unlocked) {
                _state.update { it.copy(unlockTarget = null, unlockError = null, message = "${target.name} is unlocked.") }
            } else {
                _state.update { it.copy(unlockError = "Incorrect PIN. Try again.") }
            }
        }
    }

    fun cancelUnlock() {
        _state.update { it.copy(unlockTarget = null, unlockError = null) }
    }

    private fun attempts(count: Int): String = if (count == 1) "attempt" else "attempts"
}
