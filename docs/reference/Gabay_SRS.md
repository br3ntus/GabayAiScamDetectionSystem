**GABAY: SYSTEM REQUIREMENTS**

A Scam Detection and Alert System for Elderly Filipino Citizens in Biñan, Laguna

Requirements Gathering, Waterfall Model \| November 2026 \| Draft for group review

# **1. Purpose and Basis**

This document defines what Gabay must do. It is based on the Phase 1 assessment of 100 elderly respondents from Canlalay and San Francisco, Biñan City, and on the six proposed requirements in Table 4.8 of Chapter 4. Each requirement below is traced to a gap in Table 4.7, or marked as supporting when it does not come from a gap.

The 0.30 gap threshold was set by the researchers after the results were seen. The requirements are therefore proposals drawn from self-reported data. They do not show that the features will be useful or easy to use, which is the purpose of the Phase 2 evaluation.

# **2. System Overview**

Gabay checks messages and links by their content, checks calls by phone number, and gives plain next steps. Its one user type is the elderly smartphone user. A web dashboard lets an admin maintain the data. Scope limits from Chapter 1 apply: scams on a smartphone only, calls checked by number only, and no feature that notifies family or caregivers.

# **3. Requirements Traceability**

**Table 1. Proposed requirements and the gaps they address (item, mean, gap size)**

+------------------------------------------+---------------------------------------------------------------+-----------------------+
| **Proposed requirement (Table 4.8)**     | **Gaps addressed**                                            | **Requirement IDs**   |
+==========================================+===============================================================+=======================+
| 1\. Message and link checker             | D2 Knowing if a link is safe (4.14, 0.73)                     | FR-03 to FR-06        |
|                                          |                                                               |                       |
|                                          | D1 Knowing if a text or call is a scam (3.99, 0.58)           |                       |
|                                          |                                                               |                       |
|                                          | S1 Text with a link to click (3.76, 0.35)                     |                       |
+------------------------------------------+---------------------------------------------------------------+-----------------------+
| 2\. Number checker and verified contacts | P3 Calls the real bank using its official number (2.40, 1.01) | FR-07, FR-09 to FR-11 |
+------------------------------------------+---------------------------------------------------------------+-----------------------+
| 3\. Large, plain, high-contrast screens  | D3 Reading small letters on the phone (3.95, 0.54)            | NFR-01 to NFR-03      |
+------------------------------------------+---------------------------------------------------------------+-----------------------+
| 4\. Share-first input                    | K1 Copy and paste (2.93, 0.48)                                | FR-01, FR-02, C-04    |
|                                          |                                                               |                       |
|                                          | K3 Attach screenshot (3.05, 0.36)                             |                       |
|                                          |                                                               |                       |
|                                          | K2 Take a screenshot (3.06, 0.35)                             |                       |
+------------------------------------------+---------------------------------------------------------------+-----------------------+
| 5\. Report guide                         | D7 Finding where or how to report a scam (3.82, 0.41)         | FR-13, FR-14          |
+------------------------------------------+---------------------------------------------------------------+-----------------------+
| 6\. Block guide                          | P5 Blocks suspicious numbers (3.04, 0.37)                     | FR-15                 |
+------------------------------------------+---------------------------------------------------------------+-----------------------+

Installing or updating an app alone (D6, gap size 0.30) is not a requirement because an application cannot solve it. It is handled by researchers installing the prototype (NFR-08). FR-08 and FR-19 come from the Chapter 1 scope (calls checked by number, user notified), not from Table 4.8, and were added by the group\'s decision.

# **4. Functional Requirements**

Priority: Must means the requirement is needed to carry one of the six proposed requirements. Should means it supports them.

**Table 2. Functional requirements**

  ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------
  **ID**   **Requirement**                                                                                                                                                                                   **Source**                                   **Priority**
  -------- ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- -------------------------------------------- --------------
  FR-01    The user can send a message or link to Gabay from another app using the phone\'s Share function. This is the main input path.                                                                     Req 4 (K1, K2, K3)                           Must

  FR-02    The user can paste text into Gabay as a backup input path. Pasting is never the only way to check a message.                                                                                      Req 4; Ch. 4 Rec. 2                          Must

  FR-03    Gabay checks the content of a message or link against known scam patterns and shows one of three results: Mukhang Ayos, Mag-ingat, or Scam.                                                       Req 1 (D2, D1, S1)                           Must

  FR-04    Each result gives a reason in one or two plain Filipino sentences.                                                                                                                                Req 1 (D1)                                   Should

  FR-05    Every result shows a reminder that Gabay cannot catch all scams.                                                                                                                                  Ch. 1 limitation (known patterns)            Must

  FR-06    A Mag-ingat or Scam result links straight to the report guide and the block guide.                                                                                                                Req 1, 5, 6                                  Should

  FR-07    The user can type a phone number and Gabay matches it against a list of known scam numbers. If there is no match, Gabay says there is no record and that this does not mean the number is safe.   Req 2; Ch. 1 limitation (unlisted numbers)   Must

  FR-08    When an incoming call comes from a number on the scam list, Gabay shows a warning with Do Not Answer and Block options. Number match only, no call audio.                                         Ch. 1 scope; not in Table 4.8                Should

  FR-09    Gabay shows a list of official numbers of banks, e-wallets, and government agencies.                                                                                                              Req 2 (P3)                                   Must

  FR-10    Each official number has a one-tap Call button.                                                                                                                                                   Req 2 (P3)                                   Must

  FR-11    An admin can add, edit, and deactivate scam patterns, scam numbers, official numbers, and guide steps from a web dashboard. This data is kept in Firestore, with a copy in the app's local database, not written into the screens.      Supporting (build need)                      Should

  FR-12    The Home screen has five entries: check message or link, check number, official numbers, report guide, block guide.                                                                               Supporting (D8, below threshold)             Should

  FR-13    The report guide shows where and how to report a scam, one action per screen.                                                                                                                     Req 5 (D7)                                   Must

  FR-14    Report guide content comes only from official sources. No hotline or agency is added until its source is checked.                                                                                 Req 5; Ch. 4 note                            Must

  FR-15    The block guide shows step-by-step screens for blocking a number on the phone, one action per screen.                                                                                             Req 6 (P5)                                   Must

  FR-16    All screen text is in Filipino. Technical words are avoided.                                                                                                                                      Supporting (Form A was in Filipino; D4)      Should

  FR-17    The admin signs in with a username and password before using the dashboard. Elderly users have no login.                                                                                          Supporting (build need)                      Should

  FR-18    The dashboard shows counts of checks and results only. It never stores or shows message text.                                                                                                     Supporting; NFR-05                           Must

  FR-19    Gabay asks the user once, in plain steps, to allow call alerts. The rest of the app works without it.                                                                                             FR-08                                        Should
  ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

# **5. Non-Functional Requirements**

**Table 3. Non-functional requirements**

  -----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------
  **ID**   **Requirement**                                                                                                                                                                                                                **Source**                         **Priority**
  -------- ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ ---------------------------------- --------------
  NFR-01   Body text is 20 sp or larger and tap targets are 56 dp or larger. Text and background contrast is at least 4.5 to 1. These numbers are proposed, based on Gomez-Hernandez et al. (2023) advice for larger text and controls.   Req 3 (D3)                         Must

  NFR-02   Each screen has one main action. Any function can be reached within three taps from Home. Proposed target.                                                                                                                     Req 3; D8                          Should

  NFR-03   Color is never the only signal. Every result also has a text label and an icon.                                                                                                                                                Req 3                              Must

  NFR-04   Gabay never uses the word safe or ligtas for a result. It uses Mukhang Ayos with the limit reminder in FR-05.                                                                                                                  Ch. 1 limitation                   Must

  NFR-05   Gabay follows the Data Privacy Act (RA 10173). Elderly users have no sign-up or account, no names are collected, and submitted content is not kept after the check unless the group decides otherwise. See open item 1.        Ch. 1 limitation 5; Ch. 3 ethics   Must

  NFR-06   A result appears within 5 seconds. Proposed target.                                                                                                                                                                            Supporting                         Should

  NFR-07   The official numbers list and both guides open without internet.                                                                                                                                                               Supporting                         Should

  NFR-08   Gabay runs on a smartphone with internet access. Researchers install it for the evaluators.                                                                                                                                    Ch. 1 scope; Ch. 4 Rec. 3 (D6)     Must

  NFR-09   Each screen maps to one of the six requirements, so the Phase 2 report can state which screen carries each.                                                                                                                    Ch. 4 Rec. 1                       Must
  -----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------

# **6. Constraints and Out of Scope**

The following are fixed by Chapters 1 to 4 and are not requirements of this version:

-   C-01. Calls are checked by phone number only. Call audio is not analyzed.

-   C-02. No feature notifies family members or caregivers. The data did not call for one.

-   C-03. Gabay does not cover scams that happen entirely offline, and it does not support recovery after a fraud.

-   C-04. No step may require a screenshot or copy and paste as the only path.

-   C-05. Elderly users have no login or account. Table 4.8 has no requirement that needs to know who the user is. Only the admin has a login.

-   C-06. Gabay is evaluated for perceived usefulness and ease of use only. It does not claim to detect every scam or reduce scam losses.

# **7. Screen Map**

**Table 4. Planned screens (see the Gabay wireframe)**

  -------------------------------------------------------------------------------
  **Screen**                   **Proposed requirement**   **Requirement IDs**
  ---------------------------- -------------------------- -----------------------
  1\. Home                     Req 3 (supports all)       FR-12

  2\. Check Message            Req 1, Req 4               FR-01, FR-02, FR-03

  3\. Result                   Req 1                      FR-03 to FR-06

  4\. Check Number             Req 2                      FR-07

  5\. Official Numbers         Req 2                      FR-09, FR-10

  6\. Report and Block Guide   Req 5, Req 6               FR-13 to FR-15

  7\. Admin Login (web)        Supporting                 FR-17

  8\. Admin Dashboard (web)    Supporting                 FR-11, FR-18

  9\. Call Alert Setup         Ch. 1 scope                FR-19

  10\. Incoming Call Alert     Ch. 1 scope                FR-08
  -------------------------------------------------------------------------------

# **8. Open Items for Group Decision**

1.  Where the check runs. If messages are sent to an outside service, that has to be stated and handled under RA 10173. If the check runs on the phone, detection is simpler and more limited.

2.  Platform. A plain web page does not appear in the phone\'s Share menu. FR-01 needs a native Android app.

3.  Sources. Official numbers (FR-09) and the report and block steps (FR-14, FR-15) need checked official sources before they go into the app. The wireframe uses placeholders.

4.  Backend. Firebase (Spark plan: Firestore, Authentication, Hosting) replaces the earlier SQL Server and ASP.NET plan. The app reads the data lists from Firestore and keeps a local Room copy so it works offline. Firestore security rules, not the app, decide who can write. Confirm that the free-tier daily limits are enough for the evaluation.

5.  Call alert feasibility. FR-08 needs Android permissions and a call screening setup. Confirm on an Android 15 phone that the warning appears before promising it. Scammers can also fake caller numbers, so the list will miss some.

6.  Proposed numbers. The text size, tap size, three-tap rule, and 5-second response time are proposals and need group approval.
