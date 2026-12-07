# CLAUDE.md

## Project
Single-store Android POS and store management app for a women's boutique
(clothing, artificial jewellery, accessories). Staff and admin roles. Not GST-registered.

## Read first
- app/store_app_design.md is the source of truth for screens, rules, and acceptance criteria.
- app/store_app_handover.md has the phase 1 architecture overrides and open items.
- If the two conflict, the handover's Section 4 (phase 1 architecture) wins until the design document is updated.

## Stack
Kotlin, Jetpack Compose (Material 3), Navigation Compose, Hilt, Room, WorkManager,
CameraX with ML Kit barcode scanning, Vico for charts. Min SDK 26.
Check the current stable version of any library before adding it. Ask before adding a new dependency.

## Non-negotiable rules
- Money is stored as Long paise. Never use Float or Double for money.
- Every record has a device-generated UUID. Never use auto-increment IDs for business records.
- No GST, HSN, or tax fields anywhere. The store is not GST-registered.
- Never hard-delete business records. Use isActive or status fields.
- Every change goes through a repository and writes an outbox entry.
- Every change that matters writes an audit entry in the same Room transaction.
- The audit table has no update or delete methods.
- Staff screens never query profit, supplier, purchase, or expense data.
- Completed sales are never edited or undone. Corrections are voids (admin, reason, PIN).
- Room schema changes need a migration. Never use fallbackToDestructiveMigration.
- Never log PINs, PIN hashes, or full customer phone numbers.
- Keystore files, keystore passwords, and API keys never go into Git.

## Working style
- Work one phase at a time. Start each phase with a short plan, then wait for approval.
- Keep commits small. One logical change per commit, with a clear message.
- Write unit tests for money, discounts, split payments, change, returns, and exchange balances before the UI that uses them.
- Use the design document's screen names and numbers when referring to screens.
- When something in the design is unclear or impossible on Android, stop and ask. Do not guess.
- Do not change the package name or the signing configuration.

## Current phase
Phase 0: Foundation. Code written. Tablet and phone check pending.
Update this line when a phase is complete.

## Commands
- Build debug: ./gradlew assembleDebug
- Unit tests: ./gradlew testDebugUnitTest
- UI tests: ./gradlew connectedDebugAndroidTest
- Lint: ./gradlew lint
