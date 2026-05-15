# 🦺 Raksha-Kavach — Worker Safety Companion App

> An Android application designed to protect construction and industrial workers by promoting daily PPE compliance, safety awareness, near-miss incident reporting, and gamified safety learning.

---

## 📋 Table of Contents

- [Overview](#overview)
- [Problem Statement](#problem-statement)
- [Features](#features)
- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
- [Project Structure](#project-structure)
- [Installation & Setup](#installation--setup)
- [Running the App](#running-the-app)
- [Usage Guide](#usage-guide)
- [Database Schema](#database-schema)
- [Screens & Navigation](#screens--navigation)
- [Safety Score Algorithm](#safety-score-algorithm)
- [Future Improvements](#future-improvements)

---

## Overview

**Raksha-Kavach** (meaning *Shield of Protection* in Hindi) is a native Android application built with **Kotlin** and **Jetpack Compose** that serves as a daily safety companion for workers in high-risk environments such as construction sites, factories, and industrial facilities.

The app helps workers:
- Select their task for the day and receive a tailored **PPE checklist**
- Assess their **risk level** before starting work
- Log **near-miss incidents** with severity classification
- Take **safety knowledge quizzes** to build awareness
- Track their **safety score** and daily streak
- Receive **daily push notifications** reminding them to complete their safety checklist

---

## Problem Statement

Workplace injuries in construction and industrial sectors remain a leading cause of fatalities globally. Workers often skip Personal Protective Equipment (PPE) checks, fail to report near-miss incidents, and lack access to timely safety education. Raksha-Kavach bridges this gap by putting a safety management tool directly in workers' hands.

---

## Features

| Feature | Description |
|---|---|
| 🗂️ **Task-Based PPE Checklist** | Workers select their task (Welding, Height Work, Electrical Repair, etc.) and get a task-specific PPE checklist to verify before starting |
| ⚠️ **Risk Meter** | Visual arc/gauge showing risk level (Critical / High / Medium / Low) with color coding and injury warnings specific to the task |
| 🧑‍🎓 **Safety Quiz** | 5-question multiple-choice quiz with instant feedback, score tracking, and history stored in Room database |
| 📋 **Near-Miss Incident Log** | Workers can log near-miss incidents with task, location, date, hazard type, description, and severity rating |
| 🏆 **Safety Score Dashboard** | Composite safety score (0–100) calculated from PPE completion, quiz performance, and daily streak |
| 🔥 **Daily Streak Tracking** | Gamified streak system that rewards consistent daily checklist completion |
| 🔔 **Daily Push Notifications** | WorkManager-powered notification at 7:00 AM reminding workers to complete their safety checklist |
| 🧑 **Worker Profile / Settings** | Workers set their name, role, and shift time; settings persist via DataStore |
| 🌑 **Dark Theme UI** | Carefully designed dark navy and amber colour palette suited for outdoor/industrial environments |
| 💾 **Offline-First** | All data is stored locally using Room Database and DataStore — no internet connection required |

---

## Tech Stack

| Layer | Technology |
|---|---|
| **Language** | Kotlin 2.0.21 |
| **UI Framework** | Jetpack Compose (BOM 2025.01.01) + Material 3 |
| **Navigation** | Navigation Compose 2.8.5 |
| **Local Database** | Room 2.6.1 (with KSP annotation processing) |
| **Preferences Storage** | DataStore Preferences 1.1.2 |
| **Background Tasks** | WorkManager 2.10.0 |
| **Architecture Pattern** | MVVM (Model–View–ViewModel) |
| **Async/Reactive** | Kotlin Coroutines 1.10.1 + StateFlow / Flow |
| **Build System** | Gradle 8.7.3 with Kotlin DSL (`build.gradle.kts`) |
| **Min SDK** | API 24 (Android 7.0) |
| **Target SDK** | API 34 (Android 14) |
| **Compile SDK** | API 35 |

---

## Architecture

The app follows **MVVM (Model–View–ViewModel)** architecture with a clear separation of concerns:

```
UI Layer (Jetpack Compose Screens)
        │
        ▼
ViewModel Layer (StateFlow, business logic)
        │
        ▼
Data Layer
 ├── Room Database  (NearMissReport, QuizResult)
 ├── DataStore      (preferences, settings, score)
 └── SafetyData     (static task/PPE/quiz data)
```

- **Screens** are stateless Composables that observe `StateFlow` from their ViewModel.
- **ViewModels** expose UI state via `StateFlow` and call suspend functions on the data layer.
- **Room** handles all structured persistent data (incidents, quiz results).
- **DataStore** handles user preferences, safety score, streak, and PPE completion state.
- **WorkManager** schedules the daily 7 AM safety reminder notification independently of the app lifecycle.

---

## Project Structure

```
rk/
├── app/
│   ├── build.gradle.kts                    # App-level build config
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml
│           └── java/com/example/rk/
│               ├── MainActivity.kt          # Entry point; NavHost; notification scheduling
│               ├── data/
│               │   ├── datastore/
│               │   │   └── PreferencesManager.kt   # DataStore wrapper
│               │   └── db/
│               │       ├── NearMissDao.kt           # DAO for incidents
│               │       ├── NearMissReport.kt        # Room entity
│               │       ├── QuizResult.kt            # Room entity
│               │       ├── QuizResultDao.kt         # DAO for quiz results
│               │       └── RakshaKavachDatabase.kt  # Room database singleton
│               ├── navigation/
│               │   └── Screen.kt           # Sealed class of app routes
│               ├── ui/
│               │   ├── screens/
│               │   │   ├── AvatarViewScreen.kt      # Worker avatar display
│               │   │   ├── ChecklistScreen.kt       # PPE checklist per task
│               │   │   ├── DashboardScreen.kt       # Home / overview screen
│               │   │   ├── IncidentLogScreen.kt     # View all near-miss logs
│               │   │   ├── NewIncidentScreen.kt     # Log a new incident
│               │   │   ├── QuizScreen.kt            # Safety knowledge quiz
│               │   │   ├── RiskMeterScreen.kt       # Visual risk gauge
│               │   │   ├── SafetyScoreScreen.kt     # Performance analytics
│               │   │   ├── SettingsScreen.kt        # Worker profile settings
│               │   │   ├── SplashScreen.kt          # App launch screen
│               │   │   └── TaskSelectorScreen.kt    # Task selection
│               │   └── theme/
│               │       ├── Color.kt                 # Custom colour palette
│               │       ├── Theme.kt                 # Dark MaterialTheme
│               │       └── Type.kt                  # Typography
│               ├── util/
│               │   └── SafetyData.kt        # Task, PPE, risk, quiz static data
│               ├── viewmodel/
│               │   ├── ChecklistViewModel.kt
│               │   ├── DashboardViewModel.kt
│               │   ├── IncidentViewModel.kt
│               │   ├── QuizViewModel.kt
│               │   ├── SafetyScoreViewModel.kt
│               │   └── SettingsViewModel.kt
│               └── worker/
│                   └── SafetyReminderWorker.kt  # Daily notification worker
├── gradle/
│   ├── libs.versions.toml               # Centralised version catalog
│   └── wrapper/
│       └── gradle-wrapper.properties
├── build.gradle.kts                     # Project-level build config
├── settings.gradle.kts
└── gradle.properties
```

---

## Installation & Setup

### Prerequisites

- **Android Studio** Hedgehog (2023.1.1) or newer
- **JDK 17** (bundled with Android Studio)
- **Android SDK** with API Level 24–35 installed
- A physical Android device or emulator running Android 7.0 (API 24) or higher

### Steps

1. **Clone the repository**
   ```bash
   git clone https://github.com/<your-username>/rk.git
   cd rk
   ```

2. **Open in Android Studio**
   - Launch Android Studio
   - Select **File → Open** and navigate to the `rk/` folder
   - Wait for Gradle to sync (this downloads all dependencies automatically)

3. **Sync Gradle**
   ```bash
   ./gradlew build
   ```
   On Windows:
   ```bat
   gradlew.bat build
   ```

4. **Connect a device or start an emulator**
   - Enable **USB Debugging** on your Android device, or
   - Create an AVD (Android Virtual Device) via **Tools → Device Manager** in Android Studio

---

## Running the App

### Via Android Studio
- Click the **Run ▶** button (Shift + F10) with your device/emulator selected.

### Via Command Line
```bash
# Install and launch on a connected device
./gradlew installDebug
adb shell am start -n com.example.rk/.MainActivity
```

### Build a Debug APK
```bash
./gradlew assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk
```

> **Note:** The app requires the `POST_NOTIFICATIONS` permission (Android 13+). Accept the permission prompt on first launch to enable daily safety reminders.

---

## Usage Guide

### 1. First Launch
On first launch, the app seeds sample incident data (two near-miss reports and one quiz result) so the dashboard is populated immediately.

### 2. Dashboard
The home screen shows:
- Your **safety score** (arc gauge, 0–100)
- Current **daily streak** (days with completed checklist)
- **Selected task** for the day
- **PPE completion** progress
- Recent **incident summaries**

### 3. Task Selection → PPE Checklist
1. Tap your task from the Task Selector (Welding, Height Work, Electrical Repair, etc.)
2. Open the **Checklist** tab — items are pre-populated based on your task
3. Tick off each PPE item; the app saves your completion percentage and updates your safety score

### 4. Risk Meter
After selecting a task, navigate to **Risk Meter** to see:
- A colour-coded arc gauge (🔴 Critical → 🟢 Low)
- Specific injury warnings for the task
- Required PPE items listed at a glance

### 5. Safety Quiz
- Navigate to the **Quiz** tab
- Answer 5 safety knowledge questions
- See your score and feedback immediately
- Quiz history and averages are tracked in the Safety Score screen

### 6. Logging a Near-Miss Incident
1. Go to **Incident Log → + New Incident**
2. Fill in: Task, Location, Date, Hazard Type, Description, Severity
3. Submit — the report is saved locally and appears in the log

### 7. Settings
Set your **Worker Name**, **Role**, and **Shift Time** from the Settings screen. These are displayed on the dashboard.

---

## Database Schema

### `near_miss_reports`
| Column | Type | Description |
|---|---|---|
| `id` | INTEGER (PK, autoincrement) | Unique report ID |
| `task` | TEXT | Task being performed |
| `location` | TEXT | Site location |
| `date` | TEXT | Date of incident |
| `hazardType` | TEXT | Type of hazard |
| `description` | TEXT | Incident description |
| `severity` | TEXT | Critical / High / Medium / Low |
| `timestamp` | INTEGER | Unix timestamp for ordering |

### `quiz_results`
| Column | Type | Description |
|---|---|---|
| `id` | INTEGER (PK, autoincrement) | Unique result ID |
| `date` | TEXT | Date quiz was taken |
| `score` | INTEGER | Number of correct answers |
| `totalQuestions` | INTEGER | Total questions in quiz |
| `timestamp` | INTEGER | Unix timestamp for ordering |

---

## Screens & Navigation

```
Splash
  └── Dashboard (Bottom Nav: Home)
        ├── Task Selector → Checklist (Bottom Nav: Check)
        │     └── Risk Meter → Avatar View
        ├── Quiz (Bottom Nav: Quiz)
        │     └── Safety Score
        ├── Incident Log (Bottom Nav: Log)
        │     └── New Incident
        └── Settings
```

---

## Safety Score Algorithm

The composite **Safety Score (0–100)** is calculated as:

```
score = (ppeCompletion × 50) + (lastQuizPercent × 30) + min(streakDays × 2, 20)
```

| Component | Weight | Description |
|---|---|---|
| PPE Completion | 50% | Fraction of PPE items ticked off for today's task |
| Quiz Performance | 30% | Score on the most recent quiz (as a percentage) |
| Streak Bonus | up to 20 pts | 2 points per consecutive day, capped at 20 |

---

## Supported Tasks & Risk Levels

| Task | Risk Level | Key PPE |
|---|---|---|
| Welding | 🔴 Critical | Helmet, Face Shield, Gloves, Goggles, Apron |
| Height Work | 🔴 Critical | Helmet, Harness, Safety Boots, Gloves |
| Electrical Repair | 🔴 Critical | Insulated Gloves, Safety Boots, Goggles, Helmet |
| Digging Trench | 🟠 High | Helmet, Safety Boots, Gloves, Reflective Vest |
| Construction Mixing | 🟠 High | Mask/Respirator, Gloves, Safety Boots, Goggles |
| Machine Operation | 🟠 High | Helmet, Gloves, Safety Boots, Ear Protection |
| Factory Material Handling | 🟡 Medium | Gloves, Safety Boots, Helmet, Back Support Belt |
| Loading/Unloading | 🟡 Medium | Gloves, Safety Boots, Helmet, Reflective Vest |
| Others | 🟢 Low | Helmet, Gloves, Safety Boots |

---

## Future Improvements

- **Multi-language support** — Hindi and regional language UI for wider worker accessibility
- **Supervisor dashboard** — Web or admin panel for site managers to view team compliance metrics
- **Photo evidence** — Attach photos to near-miss reports
- **Cloud sync** — Optional backup of incident logs and quiz history to Firebase
- **Offline maps** — Tag incident locations using on-device GPS coordinates
- **Biometric login** — Fingerprint/face unlock for quick daily check-in
- **Animated avatar** — Avatar reflecting PPE items worn (helmet, vest, etc.) based on checklist status

---

## Build Configuration

| Property | Value |
|---|---|
| `applicationId` | `com.example.rk` |
| `minSdk` | 24 |
| `targetSdk` | 34 |
| `compileSdk` | 35 |
| `versionCode` | 1 |
| `versionName` | 1.0 |
| `kotlinJvmTarget` | 17 |

---

## Permissions

```xml
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
```

Used for the daily 7 AM safety reminder notification via WorkManager.

---

## License

This project is submitted as an academic project. All code is original and written specifically for this submission.
