package com.example.madhva_store.features.staff

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.madhva_store.core.security.PinHasher
import com.example.madhva_store.core.session.SessionManager
import com.example.madhva_store.core.session.UserRole
import com.example.madhva_store.data.repo.Actor
import com.example.madhva_store.data.repo.NewStaff
import com.example.madhva_store.data.repo.Staff
import com.example.madhva_store.data.repo.StaffRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class StaffForm(
    val name: String = "",
    val phone: String = "",
    val role: UserRole = UserRole.STAFF,
    val pin: String = "",
    val pinConfirm: String = "",
    val error: String? = null,
)

data class StaffListState(
    val staff: List<Staff> = emptyList(),
    val form: StaffForm? = null,
    val saving: Boolean = false,
)

@HiltViewModel
class StaffViewModel @Inject constructor(
    private val staffRepository: StaffRepository,
    private val session: SessionManager,
) : ViewModel() {

    private val _state = MutableStateFlow(StaffListState())
    val state: StateFlow<StaffListState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            staffRepository.observeStaff().collect { all ->
                _state.update { it.copy(staff = all) }
            }
        }
    }

    fun startAdding() {
        _state.update { it.copy(form = StaffForm()) }
    }

    fun cancelAdding() {
        _state.update { it.copy(form = null) }
    }

    fun edit(change: StaffForm.() -> StaffForm) {
        _state.update { current -> current.copy(form = current.form?.change()?.copy(error = null)) }
    }

    fun save() {
        val form = _state.value.form ?: return
        val signedIn = session.session.value
        if (signedIn == null || signedIn.role != UserRole.ADMIN) {
            setError("Only an admin can add staff.")
            return
        }
        val problem = when {
            form.name.isBlank() -> "Enter the name."
            !PinHasher.isValidPin(form.pin) -> "The PIN must be ${PinHasher.PIN_LENGTH} digits."
            form.pin != form.pinConfirm -> "The PINs do not match."
            else -> null
        }
        if (problem != null) {
            setError(problem)
            return
        }

        _state.update { it.copy(saving = true) }
        viewModelScope.launch {
            try {
                staffRepository.addStaff(
                    actor = Actor(signedIn.staffId, signedIn.name, signedIn.role),
                    draft = NewStaff(
                        name = form.name,
                        phone = form.phone,
                        role = form.role,
                        pin = form.pin,
                    ),
                )
                _state.update { it.copy(form = null, saving = false) }
            } catch (error: Exception) {
                _state.update { current ->
                    current.copy(
                        saving = false,
                        form = current.form?.copy(error = "Could not add staff. Try again."),
                    )
                }
            }
        }
    }

    private fun setError(message: String) {
        _state.update { it.copy(form = it.form?.copy(error = message)) }
    }
}
