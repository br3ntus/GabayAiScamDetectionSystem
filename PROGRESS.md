<!-- Tracks progress, completed tasks, and architectural decisions for the Gabay Android app prototype. -->
# Gabay Progress Log

## Phase 1 to Phase 9 - COMPLETED / ROLLED BACK
- [x] Foundation, Room database, message/number checkers, call screening, backend, and XML interoperability prep (rolled back to Compose final).

## Phase 11: Gabay UI v2 Implementation - COMPLETED
- [x] Created shared design system components in `GabayComponents.kt` (`GabayButton`, `HeroCtaButton`, `GabayCard`, `ScreenHeader`, `StatusCard`, `NumberedStepRow`, `CategoryChip`).
- [x] Implemented exact UI v2 styling across all screens:
  - **Home**: `HomeScreen.kt` with logo + "Gabay" header, blue hero card (`RoundedCornerShape(28.dp)`) with sun mascot (`ic_sun`), `HeroCtaButton`, "Iba pang tulong" heading, 2x2 grid of 150dp white cards with 58dp solid circular icon badges, and outline settings button.
  - **Check Message**: `CheckMessageScreen.kt` with "I-check ang Mensahe" header, sharing guide steps `GabayCard`, paste text field (`24.sp`), and Paste / Check buttons.
  - **Check Number**: `CheckNumberScreen.kt` with "I-check ang Numero" header, "Isulat ang numero" label, phone input field, check button, `StatusCard` for Scam/WalangRecord, and official numbers link button.
  - **Result**: `ResultScreen.kt` with "Resulta" header, `StatusCard` with uppercase labels (`SCAM`, `MAG-INGAT`, `WALANG RECORD`, `MUKHANG AYOS`) and custom vector icons, muted reminder, yellow "Paano Mag-report" button, and outline "Paano Mag-block" button.
  - **Official Numbers**: `OfficialNumbersScreen.kt` with "Mga Opisyal na Numero" header, `GabayCard` per contact with Filipino `CategoryChip` (`Bangko`, `E-Wallet`, `Ahensya`), verification notes, and 104dp wide "Tawag" button with phone icon.
  - **Guide**: `GuideScreen.kt` with "Report at Block" header, weight(1f) toggle buttons ("Mag-report" / "Mag-block"), `NumberedStepRow`s, and plain muted footer note.
  - **Call Setup**: `CallAlertSetupScreen.kt` with "Babala sa Tawag" header, explanation card, "Paano i-on" steps card, "I-on ang Babala" button, "Mamaya na lang" button, and muted note.
- [x] Build verification, unit tests passed (`3 passed`), and local commit.

### Wireframe & UI v2 Match Verification Status
| Screen | Status | File and Lines | Applied Values & Specifications |
|---|---|---|---|
| 1. Shared Components | Matched | `GabayComponents.kt` (lines 1-285) | `GabayButton` (min 64dp, 20dp radius, 3dp border, 22sp bold), `HeroCtaButton` (72dp, 36dp radius, arrow icon), `GabayCard` (white bg, 3dp #C9D3EE stroke, 24dp radius, 18dp padding), `ScreenHeader` (56dp circle back button, 28sp bold navy title), `StatusCard` (56dp navy circle icon, uppercase labels, 20sp reason), `NumberedStepRow` (44dp yellow circle badge with number, 20sp text), `CategoryChip` (yellow bg, 2dp navy border, 12dp radius, 20sp bold). |
| 2. Home | Matched | `HomeScreen.kt` (lines 1-196) | Header logo (28dp) + "Gabay" (30sp bold), blue hero card (28dp radius, 32sp bold title, sun icon 76x71dp, `HeroCtaButton`), "Iba pang tulong" heading, 2x2 grid of 150dp cards with 58dp solid circles, and outline setting button. |
| 3. Check Message | Matched | `CheckMessageScreen.kt` (lines 1-118) | Header "I-check ang Mensahe", sharing `GabayCard` with 3 `NumberedStepRow`s, paste text field (24sp text), and Paste / Check buttons. |
| 4. Check Number | Matched | `CheckNumberScreen.kt` (lines 1-135) | Header "I-check ang Numero", "Isulat ang numero" label (22sp bold), phone input field, check button, `StatusCard`, and official numbers outline button. |
| 5. Result | Matched | `ResultScreen.kt` (lines 1-96) | Header "Resulta", `StatusCard` with uppercase status and vector icon, muted reminder (20sp), yellow report button, and outline block button. |
| 6. Official Numbers | Matched | `OfficialNumbersScreen.kt` (lines 1-140) | Header "Mga Opisyal na Numero", `GabayCard` per contact with Filipino `CategoryChip`, unverified text, and 104dp wide "Tawag" button with phone icon. |
| 7. Guide | Matched | `GuideScreen.kt` (lines 1-105) | Header "Report at Block", two weight(1f) toggle buttons ("Mag-report" / "Mag-block"), `NumberedStepRow`s, and plain muted footer text. |
| 8. Call Setup | Matched | `CallAlertSetupScreen.kt` (lines 1-145) | Header "Babala sa Tawag", explanation card, "Paano i-on" card, "I-on ang Babala" button, "Mamaya na lang" button, and muted footer note. |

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
