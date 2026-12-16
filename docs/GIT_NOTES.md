// Documentation outlining branch layout, gitignore protection rules, and publishing steps for GitHub Desktop.
# Git Notes & Repository Guidelines

## Branch Layout
- `master`: Stable baseline branch containing the finalized Jetpack Compose Gabay UI v2 implementation.
- `firebase-sync`: Active development branch where Firebase integration, Firestore sync, and web admin dashboard enhancements are implemented.

## What `.gitignore` Protects
The `.gitignore` configuration explicitly excludes sensitive and generated files from version control:
- Local environment & build properties (`local.properties`, `.env`, `.env.*`)
- Firebase credentials (`google-services.json`, service account JSONs, `admin-web/firebase-config.js`)
- Keystores & signing keys (`*.jks`, `*.keystore`, `*.pem`, `secrets/`)
- Build outputs & caches (`build/`, `.gradle/`, `.kotlin/`, `captures/`, `.firebase/`, log files)
- IDE per-user state files (`.idea/workspace.xml`, `.idea/caches/`, `.idea/libraries/`, `.idea/modules.xml`, `.idea/navEditor.xml`, `.idea/assetWizardSettings.xml`)

## 5 Manual Steps to Publish in GitHub Desktop
1. Open GitHub Desktop and verify you are on the correct branch (`firebase-sync`).
2. Review all staged and unstaged changes to ensure no sensitive files (`local.properties`, `google-services.json`, `firebase-config.js`) are included.
3. Enter a clear commit message summarizing the changes and click **Commit to firebase-sync**.
4. Click **Publish branch** (or **Push origin**) to push the branch to GitHub.
5. Open GitHub in your browser to create or update a Pull Request targeting `master`.
