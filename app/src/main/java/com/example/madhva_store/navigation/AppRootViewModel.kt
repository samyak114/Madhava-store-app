package com.example.madhva_store.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.madhva_store.core.session.SessionManager
import com.example.madhva_store.core.session.StaffSession
import com.example.madhva_store.data.repo.AuditLog
import com.example.madhva_store.data.repo.StoreRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface RootState {
    data object Loading : RootState
    data object NeedsSetup : RootState
    data object NeedsLogin : RootState
    data class SignedIn(val session: StaffSession, val storeName: String) : RootState
}

// Decides which top-level screen shows: setup, login, or the signed-in shell
@HiltViewModel
class AppRootViewModel @Inject constructor(
    store: StoreRepository,
    private val session: SessionManager,
    private val audit: AuditLog,
) : ViewModel() {

    val state: StateFlow<RootState> = combine(store.observeStore(), session.session) { info, current ->
        when {
            info == null -> RootState.NeedsSetup
            current == null -> RootState.NeedsLogin
            else -> RootState.SignedIn(current, info.name)
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, RootState.Loading)

    private val chainBroken = MutableStateFlow(false)
    val auditBroken: StateFlow<Boolean> = chainBroken.asStateFlow()

    init {
        viewModelScope.launch {
            chainBroken.value = !audit.verifyChain()
        }
    }

    fun touch() = session.touch()

    fun checkTimeout() {
        if (session.isTimedOut()) session.signOut()
    }

    fun switchUser() = session.signOut()
}
