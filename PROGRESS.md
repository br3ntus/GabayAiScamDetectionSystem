<!-- Tracks progress, completed tasks, and architectural decisions for the Gabay Android app prototype. -->
# Gabay Progress Log

## Branch Architecture & History Summary
- **`master`**: Holds the finalized Gabay UI v2 baseline and Jetpack Compose screen implementations.
- **`firebase-sync`**: Active development branch holding the Firebase Spark Plan migration (Firestore, Authentication, Hosting, offline-first sync manager, security rules, and web admin dashboard with collection-specific delete/deactivate rules and Room v3 `remoteId` migration).
- **Exact Commits**:
  - `0b97e3a`: Migrate backend from ASP.NET SQL Server to Firebase Spark Plan.
  - `0ec5017`: Merge origin/master into firebase-sync.
  - `7c4e348`: Restore admin-web/index.html dashboard.
  - `cfe82d7`: Add delete capability for scam numbers, patterns, and official contacts.
  - `47aa95c`: Remove Load Sample Data button and clarify call screening synchronization flow.
  - `06dd00a`: Add edit capability ("Baguhin") for scam numbers, patterns, and official contacts.

## Secrets Check Verification
- `git check-ignore -v local.properties`: Ignored via `.gitignore`.
- `git check-ignore -v app/google-services.json`: Ignored via `.gitignore`.
- `git check-ignore -v admin-web/firebase-config.js`: Ignored via `.gitignore`.
- `git ls-files`: Confirmed that `local.properties`, `app/google-services.json`, and `admin-web/firebase-config.js` are **NOT** tracked by git.

## Phase 1 to Phase 10: Gabay UI v2 - COMPLETED
- [x] Foundation, Room database, message/number checkers, call screening, XML prep & rollback, and wireframe matching with Gabay UI v2 components.

## Phase 11: UI v2 Bug Fixes - COMPLETED
- [x] StatusCard state normalization and unit tests in `GabayUnitTests.kt`.
- [x] Official Numbers Tawag button min width 132dp with no wrapping.
- [x] ScreenHeader 20dp horizontal padding.

## Phase 6 to Phase 8: Firebase Migration & Sync - COMPLETED
- [x] Retired ASP.NET Core & SQL Server backend (`/backend` deleted).
- [x] Configured Firebase Firestore and Google Services plugin in Android app.
- [x] Created `firestore.rules`: scamNumbers allows create, update, delete for admins; scamPatterns, officialContacts, and guides allow create and update (`delete: if false`).
- [x] Created static web admin dashboard in `/admin-web/index.html`:
  - Scam numbers: permanent delete (`deleteDoc`) with confirm message ("Burahin nang tuluyan ang 09XX...? Hindi na ito maibabalik."), Edit ("Baguhin"), and Deactivate/Activate.
  - Patterns & Official Contacts: No permanent delete. Deactivate/Activate toggle ("I-deactivate" / "I-activate ulit"), Active/Inactive status column, and Edit ("Baguhin").
- [x] Implemented offline-first Firestore sync in `GabaySyncManager` using Room v3 migration (`remoteId` stable key for upserting/replacing scam numbers without leaving orphans or clones).
- [x] Added unit tests for scam number deletion and text editing replacement in `GabayUnitTests.kt` (`5 passed`).

## Manual Steps Required by Developer
1. **Publish Firestore Security Rules**: Deploy `firestore.rules` to your Firebase project console.
2. **Deploy Admin Dashboard**: Deploy `/admin-web` via Firebase Hosting (`firebase deploy --only hosting`).
3. **Test Features**: Fully verify FR-11 (admin dashboard CRUD), FR-17 (admin login), and FR-18 (check counts only logging).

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
| FR-11 | Admin dashboard CRUD | Partial | Implemented in Firebase /admin-web (Scam numbers delete/edit/deactivate; Patterns/Contacts edit/deactivate); pending manual deployment and test verification |
| FR-12 | Home screen with 5 entries | Done | HomeScreen matching Gabay UI v2 spec (hero card, 2x2 grid, outlined setup button) |
| FR-13 | Report guide steps | Partial | Seeded with exact 6 steps and news source URL; marked Partial until verified in the real eGovPH app |
| FR-14 | Official source verification | Partial | Schema and verified status implemented; formal external source audit pending |
| FR-15 | Block guide steps | Partial | Seeded with exact 5 steps; marked Partial until verified on target devices |
| FR-16 | Filipino text | Done | All UI copy in Filipino |
| FR-17 | Admin login | Done | Firebase Auth integrated in web admin; pending end-to-end test verification |
| FR-18 | Check counts only, no message text | Done | CheckLog table and Firestore checkCounts store counts/results only; pending verification |
| FR-19 | Call alert setup prompt | Partial | CallAlertSetupScreen prompts user; requires OS role grant |
| NFR-01| Body text 20sp+, tap target 56dp+ | Done | Enforced across all components and buttons ($\ge 20\text{sp}$ body, $\ge 64\text{dp}$ buttons) |
| NFR-02| One main action, <= 3 taps | Done | Clean navigation hierarchy |
| NFR-03| Color + text label + icon | Done | ResultScreen and StatusCard combine color, text label, and vector icon |
| NFR-04| No "safe" or "ligtas" used | Done | Uses "Mukhang Ayos" |
| NFR-05| Data Privacy Act (RA 10173) | Done | No elderly sign-up, no stored message text |
| NFR-06| Response within 5 seconds | Done | Timeout configured in OkHttp |
| NFR-07| Official numbers/guides work offline | Done | Room SQLite local persistence |
| NFR-08| Smartphone with internet access | Done | Android 8.0+ (minSdk 26) |
| NFR-09| Regression / branch integration | Done | Merged UI v2 and Firebase sync into `firebase-sync` branch |

### Final Manifest Permissions
- `android.permission.INTERNET`
- `android.permission.POST_NOTIFICATIONS`
- `android.permission.BIND_SCREENING_SERVICE`
