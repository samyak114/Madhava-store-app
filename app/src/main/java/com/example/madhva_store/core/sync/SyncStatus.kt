package com.example.madhva_store.core.sync

sealed interface SyncStatus {
    data object Synced : SyncStatus
    data object Syncing : SyncStatus
    data object Offline : SyncStatus
    data class Error(val message: String) : SyncStatus
}
