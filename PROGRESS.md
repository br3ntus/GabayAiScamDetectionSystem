<!-- Tracks progress, completed tasks, and architectural decisions for the Gabay Android app prototype. -->
# Gabay Progress Log

## Root Cause Analysis: Duplicate & Seed Problems
- **Root Cause**: Previously, when `GabaySyncManager` fetched live data from Firestore, it inserted records as new rows without unique stable keys (`remoteId`), leading to duplicated/cloned database entries alongside legacy local seed rows. Additionally, `seedDatabaseIfEmpty` re-seeded whenever tables appeared empty (such as after cleaning or admin clearing), causing seed data to re-appear.
- **Fix Implemented**:
  1. **Stable Keys (`remoteId`)**: Added `remoteId` column (nullable with unique index) to `ScamNumberEntity`, `OfficialContactEntity`, and `ScamPatternEntity`, bumping DB version to **4** with `Migration(3, 4)`.
  2. **Firestore Mirroring**: Updated `GabaySyncManager` to fetch collections without `isActive` filter, upsert active docs keyed by `remoteId` (`REPLACE`), and delete local rows whose docs are inactive or no longer exist (completely purging legacy seed rows upon first successful mirror).
  3. **`hasSyncedOnce` Guard**: Stored a `hasSyncedOnce` flag in `SharedPreferences` after the first successful Firestore mirror so seeding never runs again even if tables become empty.
  4. **Admin Dashboard Refinement**: Removed "Load Sample Data" and seed code completely. Restricted permanent delete (`deleteDoc`) solely to scam numbers with exact confirmation wording; patterns, official contacts, and guides use `isActive` toggles (`I-deactivate` / `I-activate ulit`), status columns, and edit capabilities plus a new "Mga Hakbang" tab for guide step management.
  5. **Firestore Rules**: Updated `firestore.rules` to permit delete on `scamNumbers` for admins while setting `allow delete: if false;` for `scamPatterns`, `officialContacts`, and `guides`.

## Phase 1 to Phase 11: Gabay UI v2 & Firebase Sync - COMPLETED
- [x] Foundation, Room database, message/number checkers, call screening, UI v2 components, Firebase Firestore sync mirror, and Room v4 migration.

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
| FR-11 | Admin dashboard CRUD | Partial | Implemented in Firebase /admin-web (Scam numbers delete/edit/deactivate; Patterns/Contacts/Guides edit/deactivate); pending manual deployment and test verification |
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
| NFR-09| Room v4 schema export & migration | Done | Schema exported to schemas/ and migration 3->4 registered |

### Final Manifest Permissions
- `android.permission.INTERNET`
- `android.permission.POST_NOTIFICATIONS`
- `android.permission.BIND_SCREENING_SERVICE`
