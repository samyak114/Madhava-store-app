# Session Handover: Madhvastore (Store App)

**Purpose:** lets a new Claude Code session pick up exactly where this one stopped.
**Read in this order:** this file, then `CLAUDE.md`, then `app/store_app_handover.md`, then `app/store_app_design.md`.
**Last updated:** 2026-12-01

---

## 1. Where we are

- **Phase 0 (Foundation):** built, tested on the emulator. Still needs the real counter-tablet check (handover requires it).
- **Phase 1 (Setup and login):** implemented and tested on the emulator, phone and tablet layouts. Unit tests and instrumented flow tests pass. Still needs the real counter-tablet check. The idle-timeout check is in section 4.
- **Nothing is committed.** All work is in the working tree (section 6).
- **Phase 2 has not started.** The handover says to plan a phase and get approval before coding it. Do not start Phase 2 without that.

---

## 2. What was built

### Phase 0 (Foundation)
- Min SDK 26. Dynamic colour off (fixed brand primary). Theme in `core/theme/`.
- Adaptive shell (`navigation/StoreApp.kt`): bottom bar on phone, left rail on tablet, 16dp or 24dp margins.
- Sync indicator (`core/components/SyncStatusIndicator.kt`), driven by real connectivity (`core/sync/ConnectivityStatus.kt`).
- Destinations and build phases (`navigation/Destination.kt`). Placeholder screens say "Built in phase N."

### Phase 1 (Setup and login)
| Area | Files |
|------|-------|
| Database (Room, schema v1, exported to `app/schemas/`) | `data/local/AppDatabase.kt`, `data/local/entity/*`, `data/local/dao/*` |
| Audit log (hash chain, append-only, no update/delete in DAO) | `core/audit/AuditChain.kt`, `core/audit/AuditAction.kt`, `data/repo/AuditLog.kt` |
| Outbox (every write queued, nothing sends yet) | `data/repo/Outbox.kt`, `OutboxOpEntity`, `OutboxOpDao` |
| Repositories (screens never touch DAOs) | `data/repo/StoreRepository.kt`, `data/repo/StaffRepository.kt`, `data/repo/Models.kt` |
| PIN hashing (PBKDF2-HMAC-SHA256, 100k iterations, 16-byte salt, constant-time compare) | `core/security/PinHasher.kt` |
| Lockout (5 wrong PINs; only admin unlocks; correct PIN can't unlock) | `core/security/PinAttempts.kt` |
| Session (in memory, cleared on restart) and 10-minute inactivity timeout | `core/session/SessionManager.kt`, `core/session/InactivityTimeout.kt`, `core/session/UserRole.kt` |
| Device ID (written into every audit entry) | `core/device/DeviceIdentity.kt` |
| Hilt wiring | `MadhvaStoreApp.kt`, `di/DatabaseModule.kt`, `MainActivity` (`@AndroidEntryPoint`) |
| App root (setup / login / shell, idle timer, startup audit check) | `navigation/AppRoot.kt`, `navigation/AppRootViewModel.kt` |
| First-time setup (4 steps) | `features/setup/SetupScreen.kt`, `SetupViewModel.kt` |
| Login: staff tiles, PIN keypad, locked-tile unlock | `features/login/LoginScreen.kt`, `LoginViewModel.kt` |
| Admin PIN approval dialog (reusable) | `core/components/AdminPinDialog.kt` |
| Keypad and PIN dots | `core/components/PinPad.kt` |
| Settings → Staff (list and add staff). Minimal, so Phase 1 acceptance can be met | `features/settings/SettingsScreen.kt`, `features/staff/StaffScreen.kt`, `StaffViewModel.kt` |
| Shell: store name, "Signed in: X", "Switch user", "More" for admin only | `navigation/StoreApp.kt` |

### Decisions I made in Phase 1 (the user delegated these)
- **Custom keypad** for login and admin approval (the design requires it). **Normal number fields** for setup and add-staff PIN entry, because they need two entries (PIN and confirm).
- **Wrong admin PINs** on approval count against that admin's attempts too. This stops the approval dialog being used to guess PINs.
- **Only unlocked admins** can approve an unlock. **Known gap:** if the only admin gets locked, nobody can unlock them. Needs a recovery decision (section 7).
- **Audit actions used:** STAFF_CREATED, LOGIN_FAILED, USER_LOCKED, USER_UNLOCKED, SETTING_CHANGED, EXPENSE_CATEGORY_CHANGED. Others from the design come with their phases.
- **Default expense categories:** Rent, Electricity, Salaries, Packaging, Transport, Maintenance, Miscellaneous. Editable in setup.
- **Default paper width:** 80mm (user picks 58 or 80 in setup).
- **Default store settings:** staff discount limit 30%, return window 15 days, negative stock off. Stored in the settings row.
- **Backups:** `android:allowBackup="false"` for the whole app. The handover forbids Auto Backup for the database.
- **Audit check on startup:** if the chain is broken, an admin sees a red banner.
- **Hilt, Room, KSP:** approved by the user.

---

## 3. Dependencies and versions (current)

| Item | Version | Why |
|------|---------|-----|
| Kotlin | **2.3.21** (was 2.2.10) | AGP 9 built-in Kotlin needs the KSP 2.3 line, which needs Kotlin 2.3 |
| KSP | **2.3.14** (was 2.2.10-2.0.2, which failed with AGP 9) | Room and Hilt annotation processing |
| AGP | 9.5.3 (unchanged) | |
| Room (runtime, ktx, compiler) | 2.8.5 | Local database |
| Hilt (android, android-compiler) | 2.60.1 | DI |
| hilt-navigation-compose | 1.4.0 | `hiltViewModel()` (now imported from `androidx.hilt.lifecycle.viewmodel.compose`) |
| navigation-compose | 2.10.2 | Shell routing (Phase 0) |
| material3-window-size-class, material-icons-core | BOM-managed | Phase 0 |

**Gotchas already hit (do not repeat):**
- Version catalog alias must not contain `class` (reserved). Use `androidx-compose-material3-window-size`.
- `calculateWindowSizeClass` needs `@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)`.
- `TopAppBar`, `ModalBottomSheet` need `@OptIn(ExperimentalMaterial3Api::class)`.
- `navController.graph.findStartDestination()` is not available in navigation-compose 2.10.2. Use `navController.graph.startDestinationId`.
- `Icons.Filled.List` is deprecated. Use `Icons.AutoMirrored.Filled.List`.
- With KSP 2.2.x and AGP 9, the build fails with "Using kotlin.sourceSets DSL ... not allowed with built-in Kotlin". Fixed by the Kotlin/KSP 2.3 upgrade.
- `awaitPointerEventScope` and `awaitPointerEvent` are members of the pointer input scope. Do not import them.
- Icons.Filled has no cloud icon in core. The cloud-off icon needs `material-icons-extended`, which is **not** added.

---

## 4. Verification done

| Check | Result |
|-------|--------|
| `./gradlew assembleDebug` | Passes |
| `./gradlew testDebugUnitTest` | Passes: 28 JVM tests (PIN hashing, lockout, timeout, audit chain) |
| `./gradlew lint` | Passes |
| `./gradlew connectedDebugAndroidTest` (emulator) | Passes: `PhaseOneFlowTest` (5 tests against in-memory Room: setup, setup-once, five wrong PINs lock, admin unlock with correct and wrong PIN, staff cannot approve or add staff) + template test |
| First-time setup on phone (emulator) | Passes: 4 steps, lands signed in as admin |
| Add staff (Settings → Staff) | Passes: list shows "Admin · Active" and "Staff · Active" |
| Wrong PIN count | Passes: "Incorrect PIN. 1 attempt left." after 4; 5th locks; tile shows "Ask admin to unlock" |
| Admin unlock | Passes: wrong admin PIN shows "Incorrect PIN. Try again."; correct PIN unlocks |
| Staff sign-in | Passes: staff shell has no "More" item |
| Tablet layout (1280×800) | Passes: rail on left; login tiles in a grid |
| Idle timeout (10 minutes) | Passes: after 10 minutes untouched, the app returned to the tile picker |

**Idle timeout:** the logic is unit tested (`InactivityTimeoutTest`). The on-device check (sign in, wait 10 minutes untouched) passed at 22:33 (emulator time): the app returned to the tile picker.

**Not yet verified:** real counter tablet. Small phone width. Rotation. The emulator never had a validated internet connection, so the "Synced" state (no indicator) was not seen. Only "Saved on device" was.

---

## 5. Environment and how to run things

- **OS:** Windows 11. Tool shell: Git Bash. PowerShell also available.
- **JDK:** OpenJDK 25 on PATH. Gradle wrapper 9.6.0.
- **SDK:** `C:\Users\SamyakChoudha\AppData\Local\Android\Sdk` (in `local.properties`).
- **AVD:** `Medium_Phone_API_37.0` (only AVD on this machine). **Not running after a session ends**, so start it again.
- **Start emulator (background):**
  ```
  "$LOCALAPPDATA/Android/Sdk/emulator/emulator.exe" -avd Medium_Phone_API_37.0 -no-snapshot-load -no-audio
  ```
  Then `adb wait-for-device` and wait for `sys.boot_completed=1`.
- **Build and install:** `./gradlew installDebug`
- **Run JVM tests:** `./gradlew testDebugUnitTest`
- **Run emulator tests:** `./gradlew connectedDebugAndroidTest` (needs a running emulator). Results: `app/build/outputs/androidTest-results/connected/debug/*.xml`
- **Git Bash gotcha:** prefix `adb shell` commands that use `/sdcard` with `export MSYS_NO_PATHCONV=1`.
- **Screenshot:** `adb exec-out screencap -p > <scratch>.png`, then open with the Read tool.
- **UI text dump:** `adb shell uiautomator dump /sdcard/ui.xml`, then `adb shell cat /sdcard/ui.xml`.
- **Tap by text:** find the node's `bounds` in the dump and tap its centre. Hide the keyboard (`KEYCODE_BACK`) before tapping buttons, or the keyboard covers them.
- **Long waits:** the harness blocks foreground `sleep` over a few minutes. Use a background tool call instead.
- **Reset emulator screen after a tablet test:** `adb shell wm size reset; adb shell wm density reset`.
- **Reset app data:** `adb shell pm clear com.example.madhva_store` (returns to first-time setup).

---

## 6. Git state (at time of writing)

Nothing has been committed. Branch `master`, one prior commit `e44262a Initial commit`.

Modified (tracked):
- `.idea/gradle.xml`, `.idea/misc.xml` (IDE files, leave alone)
- `CLAUDE.md` is new, see below
- `app/build.gradle.kts`, `app/src/main/AndroidManifest.xml`, `build.gradle.kts`, `gradle/libs.versions.toml`
- `app/src/main/java/com/example/madhva_store/MainActivity.kt`
- Deleted: `app/src/main/java/com/example/madhva_store/ui/theme/*.kt` (moved to `core/theme/`)

Staged: `app/store_app_design.md`

New (untracked, to commit):
- `CLAUDE.md`, `SESSION_HANDOVER.md`, `app/store_app_handover.md`
- `app/schemas/` (Room exported schema, generated on build; commit it)
- `app/src/main/java/com/example/madhva_store/` new folders: `core/` (audit, components, device, layout, security, session, sync, theme), `data/` (local, repo), `di/`, `features/` (login, setup, settings, staff, root placeholder), `navigation/`, `MadhvaStoreApp.kt`
- `app/src/test/.../core/` (audit, security, session tests)
- `app/src/androidTest/.../data/PhaseOneFlowTest.kt`

Do not commit: `.idea/.name`, `.idea/claudeCodeEditorTabs.xml`, `.idea/compiler.xml`, `.idea/deploymentTargetSelector.xml`.

**Commit rule:** only when the user asks. Keep commits small and one logical change each. Suggested split:
1. Build config, versions, Kotlin/KSP upgrade
2. Theme move and Phase 0 shell
3. Database and audit chain
4. Repositories and session
5. Setup, login, staff screens
6. Tests
7. Docs (CLAUDE.md, handovers)

---

## 7. Open decisions

1. **Phase 0 and 1 sign-off:** run the acceptance checks on the real counter tablet and a phone. Then update "Current phase" in `CLAUDE.md`.
2. **Only-admin lockout recovery:** if the only admin is locked, nobody can unlock. Options: a second admin, a recovery PIN, or a store-owner reset via the developer. The user must choose.
3. **Dependencies:** approve or reject `material-icons-extended` (for the cloud-off icon).
4. **Design open items** (handover Section 7, design Section 9): floor-staff phones or counter only (affects phase 1 design), cash variance threshold (proposed ₹100), denomination counter, receipt heading ("Bill" or "Cash Memo"), bill number format, printer models and paper width, staff language.
5. **Brand colour:** the template purple palette is still in `core/theme/Color.kt`. Replace it when the owner gives the brand primary.
6. **Commits:** whether to commit Phase 0 and 1 now (section 6 has a suggested split).

---

## 8. Next steps for the new session

1. Read `CLAUDE.md`, then both design docs.
2. Confirm the idle-timeout check (section 4), or repeat it on the emulator.
3. Ask the user about the open decisions in section 7, especially the only-admin lockout recovery.
4. If the user signs off Phase 1 on the tablet, update `CLAUDE.md` "Current phase" to Phase 2 and commit in small commits.
5. **Phase 2 (Catalog and lookup):** write a short plan and get approval first, per `CLAUDE.md`. It covers categories, products, variants, Code 128 barcodes, stock, the product editor (admin), read-only lookup (staff), and CameraX + ML Kit scanning. This needs new dependencies (CameraX, ML Kit barcode), so ask first. The handover says "do not add dependencies without asking".
6. Do not change the package name `com.example.madhva_store` or the signing configuration.
