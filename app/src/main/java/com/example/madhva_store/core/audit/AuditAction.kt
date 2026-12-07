package com.example.madhva_store.core.audit

// Names come from the design (Section 10.4A). Only the actions Phase 1 writes are listed here.
enum class AuditAction {
    STAFF_CREATED,
    LOGIN_FAILED,
    USER_LOCKED,
    USER_UNLOCKED,
    SETTING_CHANGED,
    EXPENSE_CATEGORY_CHANGED,
}
