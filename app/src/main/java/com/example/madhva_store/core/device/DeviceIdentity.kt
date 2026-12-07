package com.example.madhva_store.core.device

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

// Stable ID for this counter device. It is written into every audit entry.
@Singleton
class DeviceIdentity @Inject constructor(@ApplicationContext context: Context) {

    private val prefs = context.getSharedPreferences("device", Context.MODE_PRIVATE)

    fun id(): String =
        prefs.getString(KEY_DEVICE_ID, null) ?: UUID.randomUUID().toString().also { created ->
            prefs.edit().putString(KEY_DEVICE_ID, created).apply()
        }

    private companion object {
        const val KEY_DEVICE_ID = "device_id"
    }
}
