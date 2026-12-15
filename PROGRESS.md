<!-- Tracks progress, completed tasks, and architectural decisions for the Gabay Android app prototype. -->
# Gabay Progress Log

## Phase 1 to Phase 10 - COMPLETED
- [x] Foundation, Room database, message/number checkers, call screening, backend, XML prep & rollback, and wireframe matching.

## Phase 11: UI v2 Bug Fixes - COMPLETED
- [x] **StatusCard state normalization**: Updated `StatusCard` in `GabayComponents.kt` to normalize state keys (`.lowercase().replace(Regex("[\\s-]"), "")`) supporting variants like "WalangRecord", "WALANG RECORD", and "walang-record". Mapped unknown keys strictly to `MAG-INGAT` (yellow, `!` icon) rather than `MUKHANG AYOS`. Added unit tests for all 4 states plus unknown keys in `GabayUnitTests.kt`.
- [x] **Official Numbers Tawag button**: Updated `OfficialNumbersScreen.kt` with `defaultMinSize(minWidth = 132.dp)`, height `64.dp`, horizontal content padding, single-line non-wrapping text (`22.sp` Bold), and 24.dp call icon. Ensured the contact card's left column uses `weight(1f)` to prevent pushing the button out.
- [x] **ScreenHeader horizontal padding**: Updated `ScreenHeader` in `GabayComponents.kt` with `padding(horizontal = 20.dp)` so the 56dp back circle is fully visible with 20dp of space on the left across all 5 using screens.
- [x] Build verification, unit tests passed (`4 passed`), and local commit.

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
| FR-12 | Home screen with 5 entries | Done | HomeScreen matching Gabay UI v2 spec (hero card, 2x2 grid, outlined setup button) |
| FR-13 | Report guide steps | Partial | Seeded with exact 6 steps and news source URL; marked Partial until verified in the real eGovPH app |
| FR-14 | Official source verification | Partial | Schema and verified status implemented; formal external source audit pending |
| FR-15 | Block guide steps | Partial | Seeded with exact 5 steps; marked Partial until verified on target devices |
| FR-16 | Filipino text | Done | All UI copy in Filipino |
| FR-17 | Admin login | Done | Secure authentication with bcrypt and strict JWT |
| FR-18 | Check counts only, no message text | Done | CheckLog table stores counts/results only |
| FR-19 | Call alert setup prompt | Partial | CallAlertSetupScreen prompts user; requires OS role grant |
| NFR-01| Body text 20sp+, tap target 56dp+ | Done | Enforced across all components and buttons ($\ge 20\text{sp}$ body, $\ge 64\text{dp}$ buttons) |
| NFR-02| One main action, <= 3 taps | Done | Clean navigation hierarchy |
| NFR-03| Color + text label + icon | Done | ResultScreen and StatusCard combine color, text label, and vector icon |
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
