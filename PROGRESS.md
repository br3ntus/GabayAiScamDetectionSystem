<!-- Tracks progress, completed tasks, and architectural decisions for the Gabay Android app prototype. -->
# Gabay Progress Log

## Root Cause Analysis: Room Database Crash
- **Issue**: `ScamNumberEntity` gained a `remoteId` column with a UNIQUE index, but `@Database` was still version 2 with `exportSchema = false` and no migration, causing Room database integrity checks to crash on user devices (`"Room cannot verify the data integrity"`). Furthermore, `remoteId` previously defaulted to `""`, causing the unique index to conflict on empty strings and silently drop 7 out of the 8 seeded numbers via `OnConflictStrategy.IGNORE`.
- **Fix Implemented**:
  1. Made `remoteId` nullable (`val remoteId: String? = null`) so multiple nulls are allowed by SQLite's unique index semantics.
  2. Bumped `@Database` version to 3 and added `Migration(2, 3)` (`ALTER TABLE ScamNumber ADD COLUMN remoteId TEXT`, `CREATE UNIQUE INDEX IF NOT EXISTS index_ScamNumber_remoteId ON ScamNumber(remoteId)`), registered with `.addMigrations()`.
  3. Set `exportSchema = true` and configured the `room.schemaLocation` KSP argument to `"$projectDir/schemas"`.
  4. Added comprehensive unit tests in `GabayUnitTests.kt` verifying sample seeding (`09000000001` to `09000000008`) and scam number management.
  5. Updated `GabaySyncManager` to assign `remoteId = doc.id` when syncing from Firestore, ensuring edits correctly replace rows instead of duplicating them.

## Phase 1 to Phase 11: Gabay UI v2 & Firebase Sync - COMPLETED
- [x] Foundation, Room database, message/number checkers, call screening, UI v2 components, Firebase Firestore sync, and Room v3 migration.

### Requirements Traceability Table
| ID | Requirement | Status | Reason / Implementation |
|---|---|---|---|
| FR-01 | Share intent (`ACTION_SEND`) | Done | Configured in AndroidManifest and MainActivity |
| FR-02 | Paste text input | Done | Provided in CheckMessageScreen |
| FR-03 | Message/link rules & AI check | Done | MessageCheckerEngine with rules and Gemini AI (`gemini-3.5-flash-lite`) |
| FR-04 | Reason in Filipino sentences | Done | Displayed on ResultScreen |
| FR-05 | Limitation reminder | Done | Shown on every ResultScreen |
| FR-06 | Links to report/block guides | Done | Buttons on ResultScreen for MagIngat / Scam |
| FR-07 | Phone number check & Walang Record | Done | CheckNumberScreen with normalization |
| FR-08 | Incoming scam call warning | Partial | CallScreeningServiceImpl warns on match; live telecom testing pending device evaluation |
| FR-09 | Official numbers list | Done | OfficialNumbersScreen querying database with Filipino categories |
| FR-10 | One-tap Call button | Done | ACTION_DIAL intent integration |
| FR-11 | Admin dashboard CRUD | Partial | Implemented in Firebase /admin-web; pending manual deployment and test verification |
| FR-12 | Home screen with 5 entries | Done | HomeScreen matching Gabay UI v2 spec |
| FR-13 | Report guide steps | Partial | Seeded with exact 6 steps and news source URL; marked Partial until verified in real app |
| FR-14 | Official source verification | Partial | Schema and verified status implemented; formal external source audit pending |
| FR-15 | Block guide steps | Partial | Seeded with exact 5 steps; marked Partial until verified on target devices |
| FR-16 | Filipino text | Done | All UI copy in Filipino |
| FR-17 | Admin login | Done | Firebase Auth integrated in web admin |
| FR-18 | Check counts only, no message text | Done | CheckLog table and Firestore checkCounts store counts/results only |
| FR-19 | Call alert setup prompt | Partial | CallAlertSetupScreen prompts user; requires OS role grant |
| NFR-01| Body text 20sp+, tap target 56dp+ | Done | Enforced across all components and buttons ($\ge 20\text{sp}$ body, $\ge 64\text{dp}$ buttons) |
| NFR-02| One main action, <= 3 taps | Done | Clean navigation hierarchy |
| NFR-03| Color + text label + icon | Done | ResultScreen and StatusCard combine color, text label, and vector icon |
| NFR-04| No "safe" or "ligtas" used | Done | Uses "Mukhang Ayos" |
| NFR-05| Data Privacy Act (RA 10173) | Done | No elderly sign-up, no stored message text |
| NFR-06| Response within 5 seconds | Done | Timeout configured in OkHttp |
| NFR-07| Official numbers/guides work offline | Done | Room SQLite local persistence |
| NFR-08| Smartphone with internet access | Done | Android 8.0+ (minSdk 26) |
| NFR-09| Room v3 schema export & migration | Done | Schema exported to schemas/ and migration 2->3 registered |

### Final Manifest Permissions
- `android.permission.INTERNET`
- `android.permission.POST_NOTIFICATIONS`
- `android.permission.BIND_SCREENING_SERVICE`
