# LocalBoost Enterprise Automation & CI/CD Guide

## 1. Repository & Pipeline Architecture

This repository wraps the existing **Android Kotlin/Jetpack Compose app** (`app/`) and **Next.js 14 Web app** (`localboost-next/`) with a 4-pillar automated test & quality pipeline in `.github/workflows/deploy.yml` without altering application business logic:

1. **Selenium Web Tests** (`tests/selenium/`) — `460+` unique E2E, DOM, validation, CSS token, responsive viewport, accessibility, and API contract tests via Headless Chrome (`pytest` + POM).
2. **Appium Mobile Tests** (`tests/appium/`) — `510` unique mobile test cases + Gradle native unit tests (`./gradlew testDebugUnitTest`) targeting Android Emulator (`UiAutomator2`).
3. **Load & Performance Testing** (`tests/load/`) — `360` unique web performance scenarios (`Locust` headless + `k6`, `Artillery`, `JMeter` templates) reporting per-endpoint RPS, Avg, Min, Max, P95, and P99 latencies.
4. **DAST & Backend Security Testing** (`tests/dast/`) — `420` unique SAST/DAST checks (OWASP ZAP Baseline, Gitleaks, Trivy, `firestore.rules` RBAC checks, XSS/SQLi/header/exposure probes, plus `Vulnerability Test Results/`).

After **all 4 parallel test jobs pass**, `bundle-reports` aggregates all Excel/HTML/JSON/Screenshot/Log artifacts into `reports/FINAL_TEST_SUMMARY.xlsx` and `reports/FINAL_TEST_SUMMARY.html`, and `deploy` publishes **ONLY the web application + live `/reports/` portal** to **GitHub Pages** (`https://niranjan9644.github.io/local-business-promotion-app/`).

---

## 2. Folder Structure

- `.github/workflows/deploy.yml` — Main CI/CD workflow (4 parallel test jobs -> `bundle-reports` -> `deploy`)
- `tests/common/` — Shared Excel/HTML/JSON/Markdown reporting engine (`report_builder.py`, `bundle_reports.py`, `export_test_case_catalogs.py`, `prepare_pages_bundle.py`)
- `tests/selenium/` — Web Page Object Model, WebDriver factory, `460` test cases, pytest runner
- `tests/appium/` — Android Page Object Model, Appium driver manager, `510` test cases, pytest runner
- `tests/load/` — `locustfile.py`, `k6-load-test.js`, `artillery-load-test.yml`, `jmeter-test-plan.jmx`, `360` SLA test cases
- `tests/dast/` — `inventory_and_sast.py`, `security_catalog.py`, `run_dast_suite.py`, `420` security test cases
- `test-cases/` — Pre-execution `.xlsx` & `.csv` catalogs for all 4 suites

---

## 3. Repository & GitHub Pages Configuration Guide

In GitHub Repository Settings (`https://github.com/niranjan9644/local-business-promotion-app/settings`):

1. **Pages**: Go to **Settings -> Pages -> Source** and select **GitHub Actions**.
2. **Branch Protection (Optional/Recommended)**: Trigger branch is `master` (also supports `main`).
3. **Actions Secrets** (**Settings -> Secrets and variables -> Actions**):
   - `NEXT_PUBLIC_FIREBASE_API_KEY`
   - `NEXT_PUBLIC_FIREBASE_AUTH_DOMAIN`
   - `NEXT_PUBLIC_FIREBASE_PROJECT_ID`
   - `NEXT_PUBLIC_FIREBASE_STORAGE_BUCKET`
   - `NEXT_PUBLIC_FIREBASE_MESSAGING_SENDER_ID`
   - `NEXT_PUBLIC_FIREBASE_APP_ID`
   - `NEXT_PUBLIC_MAPTILER_KEY`
   - `FIREBASE_SERVICE_ACCOUNT_KEY` *(optional JSON string for Admin SDK `/api/*` reads in CI; `/api/*` fails gracefully with 500 JSON if unset)*

---

## 4. Local Execution Guide

```powershell
# 1. Export all pre-execution catalogs to test-cases/
.\tests\.venv\Scripts\python.exe tests\common\export_test_case_catalogs.py

# 2. Start Next.js production web app on port 3000
cd localboost-next
npm run build
node node_modules\next\dist\bin\next start -p 3000

# 3. Run Selenium Web Suite (460 cases)
.\tests\.venv\Scripts\python.exe tests\selenium\run_selenium_suite.py

# 4. Run Load Testing Suite (360 cases)
$env:LOAD_USERS="100"; $env:LOAD_RUN_SECS="20"
.\tests\.venv\Scripts\python.exe tests\load\run_load_suite.py

# 5. Run DAST & SAST Security Suite (420 cases)
.\tests\.venv\Scripts\python.exe tests\dast\run_dast_suite.py

# 6. Run Android Unit Tests & Appium Suite (with Appium + emulator/device running)
.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon
.\tests\.venv\Scripts\python.exe tests\appium\runners\run_appium_suite.py
```

---

## 5. Troubleshooting

- **Security header failures in DAST**: Managed centrally via `headers()` in `localboost-next/next.config.mjs`. Rebuild before starting `next start`.
- **Android Emulator KVM failure in CI**: Handled in `appium-tests` via `99-kvm4all.rules` + `reactivecircus/android-emulator-runner@v2` API 34 x86_64.
- **Load test SLA timeouts**: Adjust `LOAD_USERS` / `LOAD_RUN_SECS` env vars or verify `npm run start` is running a production build rather than `next dev`.
- **GitHub Pages 404 on `/reports/`**: Ensure GitHub Pages source is set to **GitHub Actions** and push to `master` completes `deploy`.
