package com.example.madhva_store.core.session

// Ten minutes of inactivity returns the counter to the staff tile picker (design Section 10.6)
const val INACTIVITY_TIMEOUT_MILLIS = 10 * 60 * 1000L

fun isInactivityExpired(
    lastActivityMillis: Long,
    nowMillis: Long,
    timeoutMillis: Long = INACTIVITY_TIMEOUT_MILLIS,
): Boolean = nowMillis - lastActivityMillis >= timeoutMillis
