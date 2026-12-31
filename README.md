# university-crm-android-app

## One-Click Download (Android Phone — No USB Required)

After GitHub Actions finishes building on `main`, tap this link directly on your Android phone to download and install the APK:

**[Download `university-crm-debug.apk`](https://github.com/Nikhil-5566/university-crm-android-app/releases/latest/download/university-crm-debug.apk)**

*(On first install, allow **Install unknown apps** for your browser when prompted.)*

---

# University CRM — Android App (Kotlin + Jetpack Compose)

Native Android mobile client for the **University Lead Management & Counselling CRM**, designed with a **strictly light-only** daylight SaaS aesthetic and **spring-physics motion** on every interactive control, card, sheet, tab, and screen transition.

## Highlights

- **Strictly Light Mode:** No dark mode or `DayNight` theming (`android:Theme.Material.Light.NoActionBar`, `SystemBarStyle.light(...)`, and light-only Compose color tokens).
- **Spring Physics Everywhere:** Reusable Compose `spring()` specs (`BouncySpring`, `SnappySpring`, `SmoothSpring`, `GentleSpring`) power buttons, cards, chips, bottom navigation indicator, modals, staggered list entrances, and screen transitions.
- **Role-Aware Auth & First-Time Device OTP:** Automatically detects `SUPER_ADMIN`, `MANAGER` (TL/Manager), or `COUNSELLOR` from credentials. Unrecognized or first-time devices require OTP verification before issuing a session.
- **Rule S1/S3 Zero Contact Exposure:** Separate typed DTOs ensure raw student phone numbers and emails do not exist on `Counsellor` or `TL/Manager` models.
- **Counsellor-First Bottom Navigation:** 5 primary tabs — **Home**, **Leads**, **Calls**, **Follow-ups**, and **More** (role-filtered hub launching every CRM module).

## Demo Credentials

By default, debug builds run with rich in-memory mock data (`USE_MOCK_BY_DEFAULT = true`) so every screen works immediately without external backend credentials.

| Role | Email | Password |
|---|---|---|
| **Super Admin** | `admin@university.edu` | `Admin@123` |
| **TL / Manager** | `manager@university.edu` | `Manager@123` |
| **Counsellor** | `counsellor@university.edu` | `Counsellor@123` |

- **Unrecognized / First-Time Device OTP Code:** `123456`
- Once verified with **Trust this device** enabled, the device ID is persisted in DataStore so future logins skip the OTP step (you can review or revoke trusted devices under **More → Security & Trusted Devices**).

## Tech Stack

- **Language & Build:** Kotlin 2.0.21, Gradle 8.10.2 (Kotlin DSL + Version Catalog), AGP 8.7.2, JDK 17
- **SDK Targets:** `minSdk = 26`, `compileSdk = 35`, `targetSdk = 35`
- **UI:** Jetpack Compose BOM 2024.12.01, Material 3, Material Icons Extended, Navigation Compose 2.8.5, Core Splashscreen 1.0.1
- **State & Async:** Lifecycle ViewModel/Runtime Compose 2.8.7, Kotlinx Coroutines 1.9.0
- **Data & Networking:** Retrofit 2.11.0, OkHttp 4.12.0, Kotlinx Serialization 1.7.3, DataStore Preferences 1.1.1
- **Testing:** JUnit 4.13.2, `kotlinx-coroutines-test` 1.9.0

## Opening in Android Studio

1. Open **Android Studio** (Ladybug / 2024.2 or newer recommended).
2. Choose **Open** and select this folder (`university-crm-mobile app`).
3. Allow Gradle Sync to download dependencies (`gradle-8.10.2-bin.zip` and SDK 35 components).
4. Select an Android Emulator or physical device (API 26+) and click **Run**.

## Building via CLI

```bash
# Run unit tests
gradle :app:testDebugUnitTest

# Build debug APK
gradle :app:assembleDebug
```

Output APK: `app/build/outputs/apk/debug/app-debug.apk`.

To generate the Gradle wrapper JAR locally (optional, since CI uses `gradle/actions/setup-gradle@v4`):

```bash
gradle wrapper --gradle-version 8.10.2
```

## Connecting to a Live Backend

In `app/build.gradle.kts`, adjust:
- `API_BASE_URL` (defaults to `http://10.0.2.2:8080/api/v1/` for Android Emulator pointing to host `localhost:8080`)
- `USE_MOCK_BY_DEFAULT` (`true` for debug demo mode, `false` for live release builds)

Cleartext HTTP is strictly restricted to local development hosts (`10.0.2.2`, `localhost`, `127.0.0.1`) in `res/xml/network_security_config.xml`.

## Continuous Integration

GitHub Actions workflow `.github/workflows/android.yml` automatically:
1. Sets up JDK 17 (Temurin) and Gradle 8.10.2.
2. Runs unit tests (`:app:testDebugUnitTest`).
3. Builds the debug APK (`:app:assembleDebug`).
4. Uploads `university-crm-debug-apk` as a downloadable build artifact.

## Project Layout

```text
app/src/main/java/com/university/crm/
├── CrmApplication.kt          # Initializes AppContainer
├── MainActivity.kt            # Strictly light edge-to-edge host + CrmNavHost
├── core/
│   ├── model/                 # Domain models, enums, Rule S1/S3 role DTOs
│   ├── network/               # Retrofit API service, ApiClient, AuthInterceptor
│   └── data/                  # AppContainer, SessionManager, CrmRepository + mock data
└── ui/
    ├── theme/                 # Light-only colors, typography, shapes, Motion.kt springs
    ├── components/            # Reusable spring-animated UI components
    ├── navigation/            # BottomNavDestination, Routes, CrmNavHost
    ├── auth/                  # Login, Device OTP, Force Password Change, Referral Join
    ├── dashboard/             # Role-aware Counsellor / Manager / Admin dashboard
    ├── leads/                 # Leads list, detail, quick ingest, bulk import, assigner, ledger, escalations
    ├── comms/                 # Calls, active call overlay, recordings, follow-ups, walk-ins, Meet, email, notifications
    ├── catalog/               # Academic catalog, course detail, EMI calculator, payments, applications, documents
    ├── analytics/             # Attendance & geofencing, analytics charts, benchmarks, exports
    └── admin/                 # More hub, audit logs, settings, orgs, integrations, telephony, users, security/devices
```
