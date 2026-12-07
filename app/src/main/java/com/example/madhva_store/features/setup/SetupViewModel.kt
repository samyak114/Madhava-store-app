package com.example.madhva_store.features.setup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.madhva_store.core.security.PinHasher
import com.example.madhva_store.core.session.SessionManager
import com.example.madhva_store.data.repo.SetupDraft
import com.example.madhva_store.data.repo.StoreRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

val DEFAULT_EXPENSE_CATEGORIES = listOf(
    "Rent",
    "Electricity",
    "Salaries",
    "Packaging",
    "Transport",
    "Maintenance",
    "Miscellaneous",
)

const val SETUP_STEP_COUNT = 4

data class SetupState(
    val step: Int = 0,
    val storeName: String = "",
    val storeAddress: String = "",
    val storePhone: String = "",
    val adminName: String = "",
    val adminPhone: String = "",
    val adminPin: String = "",
    val adminPinConfirm: String = "",
    val paperWidthMm: Int = 80,
    val categories: List<String> = DEFAULT_EXPENSE_CATEGORIES,
    val newCategory: String = "",
    val error: String? = null,
    val saving: Boolean = false,
)

@HiltViewModel
class SetupViewModel @Inject constructor(
    private val store: StoreRepository,
    private val session: SessionManager,
) : ViewModel() {

    private val _state = MutableStateFlow(SetupState())
    val state: StateFlow<SetupState> = _state.asStateFlow()

    fun edit(change: SetupState.() -> SetupState) {
        _state.update { it.change().copy(error = null) }
    }

    fun back() {
        _state.update { it.copy(step = (it.step - 1).coerceAtLeast(0), error = null) }
    }

    fun next() {
        val current = _state.value
        val problem = validate(current)
        if (problem != null) {
            _state.update { it.copy(error = problem) }
            return
        }
        if (current.step == SETUP_STEP_COUNT - 1) {
            finish(current)
        } else {
            _state.update { it.copy(step = it.step + 1) }
        }
    }

    fun addCategory() {
        _state.update {
            val name = it.newCategory.trim()
            if (name.isEmpty() || it.categories.any { existing -> existing.equals(name, ignoreCase = true) }) {
                it.copy(newCategory = "")
            } else {
                it.copy(categories = it.categories + name, newCategory = "")
            }
        }
    }

    fun removeCategory(name: String) {
        _state.update { it.copy(categories = it.categories - name) }
    }

    private fun validate(s: SetupState): String? = when (s.step) {
        0 -> if (s.storeName.isBlank()) "Enter the store name." else null
        1 -> when {
            s.adminName.isBlank() -> "Enter the admin's name."
            !PinHasher.isValidPin(s.adminPin) -> "The PIN must be ${PinHasher.PIN_LENGTH} digits."
            s.adminPin != s.adminPinConfirm -> "The PINs do not match."
            else -> null
        }
        else -> null
    }

    private fun finish(s: SetupState) {
        _state.update { it.copy(saving = true, error = null) }
        viewModelScope.launch {
            try {
                val admin = store.completeSetup(
                    SetupDraft(
                        storeName = s.storeName,
                        storeAddress = s.storeAddress,
                        storePhone = s.storePhone,
                        adminName = s.adminName,
                        adminPhone = s.adminPhone,
                        adminPin = s.adminPin,
                        paperWidthMm = s.paperWidthMm,
                        expenseCategories = s.categories,
                    ),
                )
                session.signIn(admin)
            } catch (error: Exception) {
                _state.update { it.copy(saving = false, error = "Setup could not be saved. Try again.") }
            }
        }
    }
}
