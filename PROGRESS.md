<!-- Tracks progress, completed tasks, and architectural decisions for the Gabay Android app prototype. -->
# Gabay Progress Log

## Phase 1: Foundation and Home - COMPLETED
- [x] Defined Gabay color palette in Color.kt
- [x] Updated typography for 20sp body text (NFR-01)
- [x] Added Navigation Compose dependency
- [x] Created Navigation routes and placeholder screens for all user flows
- [x] Implemented Home screen with 5 large buttons matching wireframes and FR-12
- [x] Build verification and local commit

## Phase 2: Data layer (Room) - COMPLETED
- [x] Adapted `Gabay_Database.sql` to Room entities and ScamDao
- [x] First-run database seeding with scam types, sample patterns, 8 fake sample scam numbers (`09000000001` to `09000000008`), official contacts, and detailed report (6 steps) & block (5 steps) guides
- [x] Build verification and local commit

## Phase 3: Message checker (FR-01 to FR-06) - COMPLETED
- [x] Received shared text (`ACTION_SEND`) and paste input support (FR-01, FR-02)
- [x] Rules engine and Gemini AI layer integration with constant `gemini-3.5-flash-lite`, `x-goog-api-key` header, system instructions, delimiters, and strict `MagIngat` fallback (FR-03, FR-04, FR-05)
- [x] Result screen with status color, icon, reason, limit reminder, and guide links (NFR-03, FR-06)
- [x] Saved check log without storing message text (FR-18)
- [x] Build verification and local commit

## Phase 4: Number checker, official numbers, guides (FR-07, FR-09, FR-10, FR-13, FR-15) - COMPLETED
- [x] Phone number normalization and scam database lookup with "Walang Record" warning (FR-07)
- [x] Official contacts list with Filipino category labels (`Bangko`, `E-Wallet`, `Ahensya`), verification labels, and one-tap `ACTION_DIAL` call button (FR-09, FR-10)
- [x] Tabbed Report and Block guide screen with correct initial tab routing (`initialGuideType`) and numbered cards supporting offline usage (FR-13, FR-15, NFR-07)
- [x] Build verification and local commit

## Phase 5: Call alert (FR-08, FR-19) - COMPLETED
- [x] Call Alert Setup screen requesting RoleManager call screening role and notification permissions (FR-19)
- [x] CallScreeningService implementation providing warnings (`setDisallowCall(false)`) with notification actions ("Huwag Sagutin", "I-block") opening Block guide, integrating `BuildConfig.DEBUG_TEST_SCAM_NUMBER` (FR-08)
- [x] Build verification and local commit

## Phase 6-8: Backend, Admin Dashboard, and App Sync - COMPLETED
- [x] ASP.NET Core Minimal API in `/backend` with SQL Server Express & Dapper, strict JWT enforcement (min 32 chars), rate limiting, input validation, and full CRUD (PUT & DELETE soft delete) for ScamNumber, ScamPattern, OfficialContact, and GuideStep (FR-11)
- [x] Admin login with bcrypt (`BCrypt.Net-Next`) and secure `--create-admin` validation
- [x] Admin Web Dashboard in `/backend/wwwroot/admin` with XSS prevention (`textContent`) and edit/deactivate controls
- [x] App sync manager (`GabaySyncManager`) syncing scam numbers and check logs with backend

## Phase 9: Review - ROLLED BACK
- [x] Rolled back: XML migration abandoned, Compose is final.

## Phase 10: Wireframe match - COMPLETED
- [x] Matched all 7 wireframe screens (`Home`, `Check Message`, `Result`, `Check Number`, `Official Numbers`, `Report and Block Guide`, `Call Alert Setup`) against reference PNGs.
- [x] Replaced solid blue top bar with wireframe headers (Gabay logo + wordmark on Home, circular white back button with navy border + bold navy title on other screens).
- [x] Aligned Home screen layout (blue rounded hero card, sun icon, 2x2 grid of icon cards, outlined alert setup button).
- [x] Aligned Result screen state labels to uppercase (`SCAM`, `MAG-INGAT`, `WALANG RECORD`, `MUKHANG AYOS`) with correct vector icons and navy text.

### Phase 10: Wireframe match status
| Screen | Status | Reason / Deviation |
|---|---|---|
| 1. Home | Matched | Hero card, sun icon, 2x2 grid, and alert setup button styled exactly per wireframe |
| 2. Check Message | Matched | Header row, paste/check inputs, and layout match wireframe |
| 3. Result | Matched | Uppercase status label, correct icon, navy text on pink/yellow cards, guide buttons |
| 4. Check Number | Matched | Header row, input field, warning message for Walang Record matching wireframe |
| 5. Official Numbers | Matched | Filipino category labels (`Bangko`, `E-Wallet`, `Ahensya`), verification badge, Tawag buttons |
| 6. Report and Block Guide | Matched | Tabbed view (Mag-report / Mag-block), numbered step cards, source URLs, and footer notes |
| 7. Call Alert Setup | Matched | Header row, explanation copy, and permission request button |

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
| FR-11 | Admin dashboard CRUD | Partial | Implemented in backend and admin dashboard; awaiting end-to-end deployment verification |
| FR-12 | Home screen with 5 entries | Done | HomeScreen matching wireframes (hero card, 2x2 grid, outlined setup button) |
| FR-13 | Report guide steps | Partial | Seeded with exact 6 steps and news source URL; marked Partial until verified in the real eGovPH app |
| FR-14 | Official source verification | Partial | Schema and verified status implemented; formal external source audit pending |
| FR-15 | Block guide steps | Partial | Seeded with exact 5 steps; marked Partial until verified on target devices |
| FR-16 | Filipino text | Done | All UI copy in Filipino |
| FR-17 | Admin login | Done | Secure authentication with bcrypt and strict JWT |
| FR-18 | Check counts only, no message text | Done | CheckLog table stores counts/results only |
| FR-19 | Call alert setup prompt | Partial | CallAlertSetupScreen prompts user; requires OS role grant |
| NFR-01| Body text 20sp+, tap target 56dp+ | Done | Enforced in Type.kt and button heights |
| NFR-02| One main action, <= 3 taps | Done | Clean navigation hierarchy |
| NFR-03| Color + text label + icon | Done | ResultScreen combines color, text, and icon |
| NFR-04| No "safe" or "ligtas" used | Done | Uses "Mukhang Ayos" |
| NFR-05| Data Privacy Act (RA 10173) | Done | No elderly sign-up, no stored message text |
| NFR-06| Response within 5 seconds | Done | Timeout configured in OkHttp |
| NFR-07| Official numbers/guides work offline | Done | Room SQLite local persistence |
| NFR-08| Smartphone with internet access | Done | Android 8.0+ (minSdk 26) |
| NFR-09| Requirements mapping | Done | Traced in SRS and PROGRESS.md |

### Final Manifest Permissions
- `android.permission.INTERNET`
- `android.permission.POST_NOTIFICATIONS`
- `android.permission.BIND_SCREENING_SERVICE`
