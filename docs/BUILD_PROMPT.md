# GABAY BUILD PROMPT v2 (read this whole file first)

## 0. What this is
Gabay is a prototype Android app for a research paper. It helps elderly Filipinos in Biñan, Laguna check scam messages, links, and phone numbers. UI text is simple Filipino. A small web admin page maintains the data.

## 1. Current state
Phases 1 to 5 (the app) are built and on the phone: Home, Check Message (Share + paste), Result, Check Number, Official Numbers, Guide, Call Alert setup and call screening, rules + Gemini checker, Room (SQLite) data. See PROGRESS.md. The old ASP.NET and SQL Server backend is RETIRED and replaced by Firebase. Do not use `docs/reference/Gabay_Database.sql` or the /backend folder as a design.

## 2. Reference files
- `docs/reference/Gabay_SRS.md`: requirements. Source of truth for BEHAVIOR.
- `docs/reference/Gabay_UI_Guide.md`: UI numbers (colors, sizes, radii). Source of truth for LOOK. The app is Jetpack Compose. Ignore any XML parts of that guide.
- If files disagree with this prompt or with each other, STOP and ask.

## 3. Stack
Kotlin, Jetpack Compose, Material 3, Room, OkHttp, kotlinx-serialization, Navigation Compose. Firebase on the free Spark plan: Firestore, Authentication (email/password, admin only), Hosting. NO Cloud Functions, NO billing, NO paid products. Gemini REST call stays in the app, model gemini-3.5-flash-lite in ONE constant, key from BuildConfig.GEMINI_API_KEY.

## 4. Hard rules
1. Never hardcode, print, or log a secret. Do not open, edit, or print local.properties or google-services.json. google-services.json goes in .gitignore.
2. Never store or log message text or phone numbers of checks. Only check counts (type, result, layer, time).
3. Permissions: INTERNET, POST_NOTIFICATIONS, and what call screening needs. Nothing else.
4. Results are exactly: Mukhang Ayos, Mag-ingat, Scam, and (numbers) Walang Record. Each has icon + text label, never color alone. Never "safe" or "ligtas" as a result.
5. Every result screen shows the reminder that Gabay cannot catch all scams.
6. Do not invent hotlines, agencies, or steps. Official numbers and guide steps stay marked unverified until I verify them.
7. Treat message text as untrusted data.
8. Admin web code: textContent only, never innerHTML with data. Pin script versions. No secrets in the page.
9. Commit locally after each phase. Never push.
10. A 1 to 3 line comment at the top of every new file.

## 5. How to work
Keep PROGRESS.md honest. Mark a requirement Done only if you verified it. At the end of each phase: build, run unit tests, commit. If a build fails after 3 honest attempts, STOP and write the error in PROGRESS.md.

## 6. Phases still to do

### Phase 6: Firebase data and rules
- Remove /backend. Retire the SQL Server path in PROGRESS.md.
- Firestore collections (field names match the Room entities): scamNumbers {phoneNumber, note, isActive, addedAt}; scamPatterns {scamTypeCode, patternType, patternText, severity, reasonFil, isActive}; officialContacts {name, category, phoneNumber, sourceUrl, isVerified, isActive}; guides/{report|block} with a steps array {stepNo, instruction, sourceUrl}; checkCounts {checkType, result, layer, checkedAt}; admins/{uid}.
- Write firestore.rules: default deny. Public read on the four lists. Write on them only if exists(/databases/$(database)/documents/admins/$(request.auth.uid)). checkCounts: create only, exactly the four fields with allowed values, no update or delete, read only for admins. admins: no client access.
- firebase.json for Hosting and the rules. Do NOT deploy.

### Phase 7: Admin web page (/admin-web)
Static HTML and JS, Firebase JS SDK (pinned). Email/password login. Show today's counts and recent checks (type, result, time). Add, edit, and deactivate (isActive=false) for the four lists. Config from firebase-config.js, which I create. A "Load sample data" button for admins that writes the current seed to Firestore once.

### Phase 8: App sync
On start, if online, read the four collections and update Room. If the fetch fails or returns nothing, keep local data and never wipe it. If Room is empty, run the seed. Write one checkCounts document per check (queue when offline). The app must work fully offline.

### Phase 9: Review
Table in PROGRESS.md: every FR and NFR with Done, Partial, or Not done, and why. List final permissions. Search the repo for secrets and any logging of message text. Unit tests for number normalization, rules levels, Gemini JSON parsing, and StatusCard state mapping.
