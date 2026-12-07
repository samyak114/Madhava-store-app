# Store App: Implementation Handover

**For:** the developer, and Claude CLI, working in the project repository
**Owner:** the store owner (owns the Google Play account, the GitHub repository, and the signing key)
**Source of truth for screens and rules:** `docs/store_app_design.md`
**This document covers:** how to start the build, what is locked, where phase 1 differs from the design, the build plan, and what is still open

---

## 1. How to Start

1. Create a private repository (for example `store-app`) and commit `docs/store_app_design.md` and this file under `docs/`.
2. Copy Section 9 (CLAUDE.md content) to the repository root as `CLAUDE.md`. Claude CLI reads this file at the start of every session.
3. Open a terminal in the repository root and run `claude`.
4. Start with Phase 0 (Section 6). Ask Claude to read `CLAUDE.md` and the design document, then to propose a plan for Phase 0 before writing code.
5. Review each phase against its acceptance criteria before moving on.

---

## 2. Project Summary

Android app for a single women's boutique selling clothing, artificial jewellery, and accessories.

- **Users:** staff (billing, returns, lookup, customers, cash closing) and admin (dashboard, reports, purchases, tags, expenses, settings, staff).
- **Devices:** one dedicated Android counter tablet in phase 1. Floor staff phones are unconfirmed (see Section 7).
- **Business:** single store, not GST-registered, GST-inclusive shelf prices, no HSN on bills.
- **Language:** English for phase 1.

---

## 3. Locked Decisions

| Area | Decision |
|------|----------|
| Platform | Native Android, Kotlin, Jetpack Compose, Material 3 |
| Minimum SDK | 26. Target SDK: latest stable |
| Money | Whole paise, stored as `Long`. Never floating point |
| Records | Device-generated UUID for every record. Server-style timestamps |
| Discounts | Staff up to 30%. Above 30% needs admin PIN |
| Returns | 15-day window (admin-editable). Late returns need admin PIN |
| Refunds | No value cap for staff. No large-refund checkbox |
| Voids | Admin only, with reason and admin PIN. Completed sales are never undone directly |
| Purchases | MRP is mandatory on every purchase line. Tags always print MRP |
| Tags | Code 128. Always print MRP. No toggle |
| Staff PIN | 6 digits for all users |
| Dashboard | Admin only |
| Cash closing | Store-wide, one per business day |
| Audit log | Kept. Append-only. Admin-visible only. Feeds dashboard and Activity tab |
| Stores | Single store only |
| GST and HSN | Not registered. No GST or HSN on bills, receipts, reports, or purchase tracking |
| Customer app | None. Store app only |
| Bill reading (OCR) for purchases | Postponed. Manual entry only for now |
| Scanner | Device camera (ML Kit) first. Hardware scanner can be added later |

---

## 4. Phase 1 Architecture (on-device, differs from the design document)

The design document (Section 10) describes a Firebase-backed system with server-enforced roles. **Phase 1 is device-only**, as agreed. These are the phase 1 rules. Where they conflict with the design document, follow this section until the design document is updated.

**Storage**
- Room is the only live database on the device. All reads and writes go to Room.
- Every write also goes into an `outbox` table, even though nothing sends it yet. This keeps the Firebase move to a swap, not a rewrite.
- Screens never touch Room or DAOs directly. All access goes through repositories.

**Backups**
- Nightly, at a time set in Settings (default 02:00), the app creates a consistent snapshot of the database.
- Each backup includes the database file and a JSON export of every table.
- The snapshot is encrypted with a key held in the Android Keystore, then uploaded to a Cloud Storage bucket in asia-south1 (Mumbai).
- Retention: the last 30 daily backups, plus one backup per month.
- If the device is offline, the upload is retried when connectivity returns.
- Alert the owner (in-app banner and notification) after three consecutive failed nights.
- Do not use Android Auto Backup for the database.
- A restore path must exist and be tested on a spare device before go-live.

**Roles (phase 1 limitation)**
- Roles are checked on the device only. This is accepted for trusted staff at one counter.
- The design document's server-enforced rules apply in phase 2 (Firebase).
- Do not store profit or supplier data in any way that staff can reach through the UI. Staff screens must not query those tables.

**Audit log (hash-chained)**
- Every audit entry stores a SHA-256 hash of its own content plus the hash of the previous entry.
- Entries are append-only at the DAO level. No update or delete methods exist for the audit table.
- A verification routine recomputes the chain. Run it on app start and during the nightly backup. A broken chain shows an admin alert.
- Audit entries are written in the same Room transaction as the change they describe.

**Dashboard**
- Built from a `daily_summary` table updated in the same transaction as each sale, return, void, or expense. Do not scan all bills on screen load.

**Bill numbers**
- In phase 1, a single device issues bill numbers from a local counter. Numbers are never reused, even after a void.
- Prefix and format are an open item (Section 7).

**Migrations**
- Use Room migrations from the first release. Never use destructive migrations once the app is installed at the store.

---

## 5. Technical Stack

Check the current stable version of each library before adding it. Do not pin versions from memory.

| Concern | Choice |
|---------|--------|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Navigation | Navigation Compose, single activity |
| Dependency injection | Hilt |
| Local database | Room, with the outbox and audit tables |
| Background work | WorkManager (nightly backup, retries) |
| Barcode scanning | CameraX with ML Kit barcode scanning |
| Receipt printing | One ESC/POS library, chosen after printer test |
| Tag printing | One label library supporting Code 128, chosen after printer test |
| PDF receipts | Android PDF document API |
| Charts | Vico |
| Backup upload (phase 1) | Google Cloud Storage client, asia-south1 bucket |
| Testing | JUnit for money and business rules. Compose UI tests for billing and returns |

**Do not add** dependencies without asking first. Keep the list short.

---

## 6. Build Plan and Acceptance Criteria

Full screen specifications are in `docs/store_app_design.md` (Section 5). Only the acceptance criteria are repeated here.

| Phase | Scope | Acceptance |
|-------|-------|-----------|
| 0. Foundation | Theme, navigation shell, adaptive layout (compact, medium, expanded), sync and backup status indicator | Runs on tablet and phone. Layout adapts. Status indicator shows states |
| 1. Setup and login | First-time setup (4 steps), staff tiles, 6-digit PIN with local salted hash (PBKDF2, 100,000+ iterations), lockout after 5 failures, admin unlock, 10-minute inactivity timeout, switch user | A new staff member can log in on tablet and phone. Five wrong PINs lock the profile. Only admin unlocks |
| 2. Catalog and lookup | Categories, products, variants, barcodes, stock, product editor, read-only lookup, camera scanning | A generated tag scans to the correct variant. Lookup shows all variants with stock and price. Staff cannot open the editor |
| 3. Billing | Counter, cart, 30% discount rule with PIN, hold and resume, split payments, cash change, completion with stock update | Unit tests pass for totals, discounts, split payments, change. A sale completes offline. Stock cannot go below zero unless allowed |
| 4. Receipts | Receipt model, thermal print, PDF, WhatsApp share intent. (SMS deferred to phase 2) | A bill with no phone prints. WhatsApp share works. A failed send does not block the sale |
| 5. Bills and voids | Bill list, bill detail, reprint, admin void with reason and PIN | Voided bills show a badge, restore stock, and write an audit entry. Staff cannot void |
| 6. Returns and exchanges | Find bill, return builder, exchange, balance sheet, late-return PIN, outcomes | Refund never exceeds sold quantity. Balance equals new items minus returned items. Stock moves correctly |
| 7. Customers and cash closing | Customer search, create, detail, edit. Store-wide cash closing with variance | Customer found by partial phone. Cash closing computes expected cash across all staff. Blocked while bills are unsynced (in phase 1, this check is against the outbox) |
| 8. Purchases and tags | Manual purchase entry, mandatory MRP, duplicate check, stock add, tag queue, tag print | A purchase line without MRP cannot be saved. Tags scan back to the right variant |
| 9. Finance and dashboard | Dashboard, reports tabs, expenses, categories, exports, Activity tab | Dashboard totals match bill lines. Every void, discount, and price change appears in Activity. Exports open in Excel |
| 10. Admin and backup | Staff management, settings, nightly encrypted backup, restore, backup status, hash-chain check | Deactivated staff cannot log in. Return window change applies to new returns only. Restore onto a spare device works |

**Bill reading (OCR) for purchases is not in any phase.** Add it later, after the technology is chosen.

---

## 7. Open Items (to resolve before the relevant phase)

| # | Item | Needed before | Owner |
|---|------|---------------|-------|
| 1 | Will floor staff use their own phones to sell, or only the counter device? This changes the phase 1 design | Phase 1 | Store owner |
| 2 | Cash variance threshold (default ₹100 proposed) | Phase 7 | Store owner |
| 3 | Denomination counter in cash closing: yes or no | Phase 7 | Store owner |
| 4 | Receipt heading for a non-registered business ("Bill" or "Cash Memo"), confirmed with accountant | Phase 4 | Store owner and accountant |
| 5 | Bill number format (plain sequence, or prefix such as year) | Phase 3 | Store owner |
| 6 | Confirm the business stays below the GST registration threshold | Before go-live | Accountant |
| 7 | Receipt printer model (paper width 58mm or 80mm) | Phase 4 | Developer, after testing |
| 8 | Label printer model with Code 128 support | Phase 8 | Developer, after testing |
| 9 | Choice of receipt printing library and label printing library | Phase 4 and 8 | Developer, after testing |
| 10 | Cloud Storage bucket for backups (Mumbai) and who owns the Google Cloud project | Phase 10 | Store owner |
| 11 | Staff language: English only, or a regional language option | Before go-live | Store owner |
| 12 | Phase 2 (Firebase) trigger: move when a second device is needed, remote owner view is needed, or restores happen more than once | Later | Store owner |

---

## 8. Setup Checklist (before first Claude CLI session)

- [ ] Android Studio: latest stable version (Narwhal Feature Drop line or newer). Installed and updated
- [ ] JDK and Android SDK installed through Android Studio
- [ ] Claude CLI installed and signed in
- [ ] Private Git repository created (owned by the store owner, developer added as collaborator)
- [ ] `docs/store_app_design.md` and `docs/store_app_handover.md` committed
- [ ] `CLAUDE.md` created at the repository root (Section 9)
- [ ] Project created from the Compose template, package name chosen and not changed later (for example `in.yourstore.pos`)
- [ ] Signing keystore created. Stored in a password manager and an offline copy. Excluded from Git
- [ ] Tablet set up for wireless debugging and USB debugging. Tested with a sample build
- [ ] Thermal printer and label printer tested with sample output
- [ ] Camera scanning tested on printed Code 128 sample tags under store lighting
- [ ] Google Play developer account created (owner's name). Not yet published
- [ ] Google Cloud project created in the owner's name, with a Mumbai (asia-south1) bucket and a monthly budget alert set

---

## 9. CLAUDE.md (copy to the repository root)

```markdown
# CLAUDE.md

## Project
Single-store Android POS and store management app for a women's boutique
(clothing, artificial jewellery, accessories). Staff and admin roles. Not GST-registered.

## Read first
- docs/store_app_design.md is the source of truth for screens, rules, and acceptance criteria.
- docs/store_app_handover.md has the phase 1 architecture overrides and open items.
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
Phase 0: Foundation.
Update this line when a phase is complete.

## Commands
- Build debug: ./gradlew assembleDebug
- Unit tests: ./gradlew testDebugUnitTest
- UI tests: ./gradlew connectedDebugAndroidTest
- Lint: ./gradlew lint
```

---

## 10. Definition of Done (for every phase)

- Acceptance criteria in Section 6 pass on the counter tablet, not only the emulator
- Unit tests pass for the phase's business rules
- No lint errors introduced
- No new dependencies without approval
- Room migrations in place for any schema change
- CLAUDE.md "Current phase" updated
- Changes committed and pushed to the repository

---

## 11. Next Steps

1. Answer open item 1 (floor staff phones). It decides whether the phase 1 design holds.
2. Complete the setup checklist in Section 8.
3. Start Claude CLI and begin Phase 0.
4. Update `docs/store_app_design.md` to match Section 4 of this document, so the design document stays the single source of truth. Ask me if you want that done.
