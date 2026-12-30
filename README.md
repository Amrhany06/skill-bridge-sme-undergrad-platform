# SBX: SkillsBridgeExchange

An Android prototype of a marketplace where university students find paid tasks and internships from companies, and companies post work and review applicants. Everything runs on the device: Jetpack Compose on top of a local Room database, with no backend.

<picture><source media="(prefers-color-scheme: dark)" srcset="docs/theme/cover-dark.png"><source media="(prefers-color-scheme: light)" srcset="docs/theme/cover-light.png"><img src="docs/theme/cover-dark.png" alt="Three SBX screens in phone frames: the sign-in screen with Student and Technology Co. tabs, the Learning Hub with career-track progress, and the company workspace with an empty task list" width="100%"></picture>

<p>
<picture><source media="(prefers-color-scheme: dark)" srcset="docs/theme/badge-kotlin-2-2-dark.svg"><source media="(prefers-color-scheme: light)" srcset="docs/theme/badge-kotlin-2-2-light.svg"><img src="docs/theme/badge-kotlin-2-2-dark.svg" alt="Kotlin 2.2"></picture>
<picture><source media="(prefers-color-scheme: dark)" srcset="docs/theme/badge-jetpack-compose-dark.svg"><source media="(prefers-color-scheme: light)" srcset="docs/theme/badge-jetpack-compose-light.svg"><img src="docs/theme/badge-jetpack-compose-dark.svg" alt="Jetpack Compose"></picture>
<picture><source media="(prefers-color-scheme: dark)" srcset="docs/theme/badge-room-sqlite-dark.svg"><source media="(prefers-color-scheme: light)" srcset="docs/theme/badge-room-sqlite-light.svg"><img src="docs/theme/badge-room-sqlite-dark.svg" alt="Room (SQLite)"></picture>
<picture><source media="(prefers-color-scheme: dark)" srcset="docs/theme/badge-android-min-sdk-24-dark.svg"><source media="(prefers-color-scheme: light)" srcset="docs/theme/badge-android-min-sdk-24-light.svg"><img src="docs/theme/badge-android-min-sdk-24-dark.svg" alt="Android, min SDK 24"></picture>
</p>

> **Status: prototype.** Sign-in takes an email only (the password field is not checked), all data lives in a local database seeded with sample tasks, and the "AI" features are rule-based text, not calls to a model. It is a UI and data-model exploration, not a production app.

## What it does

The app has two roles, picked on the sign-in screen.

**Students**
- Browse a task feed with search and filters (category, difficulty, remote only, opportunity type, skill, payment) or flip through it one card at a time in a swipe mode.
- See a match percentage on each task, computed from overlapping skills, verified badges and the task's difficulty against the student's level.
- Apply with a cover letter, then track the application and any scheduled interview.
- Take short skill quizzes (Python, Flutter, React, AI, Cybersecurity). A perfect score adds a verified badge and XP.
- Work through learning tracks, earn XP and levels, and see a sample campus leaderboard.
- Keep a profile, a portfolio of projects, a resume builder and a public portfolio page.
- Chat in message channels and with a "career mentor" that answers from keyword rules.

**Companies**
- Publish tasks with budget, deadline, skills, difficulty and remote flag.
- Review applicants, change application status and schedule interviews.
- Message students and leave reviews.

## How it works

A single activity hosts one Compose tree. One `ViewModel` holds the app state as `StateFlow`s and switches screens through a sealed `Screen` class, so there is no navigation library. A thin repository wraps one Room DAO.

```mermaid
flowchart LR
    subgraph UI["UI layer"]
        direction TB
        MA["MainActivity<br/>single activity"]
        SC["SbxScreens.kt<br/>Compose screens"]
    end
    subgraph STATE["State"]
        VM["SbxViewModel<br/>StateFlow + sealed Screen"]
    end
    subgraph DATA["Data layer"]
        direction TB
        RP["SbxRepository"]
        DB[("Room: sbx_database<br/>11 tables, one DAO")]
    end

    MA --> SC
    SC -- "user actions" --> VM
    VM -- "state" --> SC
    VM --> RP
    RP --> DB

    classDef core fill:#172419,stroke:#84B84C,color:#F2EAD3
    classDef accent fill:#84B84C,stroke:#F2EAD3,color:#1C2A18
    classDef ext fill:#F2EAD6,stroke:#8C6400,color:#1C2A18
    class SC,DB core
    class VM accent
    class MA,RP ext
    style UI fill:none,stroke:#A79F88,stroke-dasharray:4 3
    style STATE fill:none,stroke:#A79F88,stroke-dasharray:4 3
    style DATA fill:none,stroke:#A79F88,stroke-dasharray:4 3
```

The 11 tables are users, tasks, applications, messages, portfolio projects, interviews, learning tracks, reviews, achievements, resumes and admin reports. The schema is at version 3 and uses destructive migration, so an upgrade wipes local data.

Retrofit, OkHttp, Moshi and the Firebase BoM are declared in Gradle but not used by the code yet, and the `GEMINI_API_KEY` build field is read from `.env` but never called.

## Tech stack

| Area | Used |
|---|---|
| Language | Kotlin 2.2 |
| UI | Jetpack Compose, Material 3, Material Icons Extended |
| State | AndroidX ViewModel, Kotlin coroutines and `StateFlow` |
| Storage | Room 2.7 (KSP) |
| Build | Android Gradle Plugin 9.1, Gradle version catalog, target SDK 36, min SDK 24 |
| Tests | JUnit 4, Robolectric, Roborazzi (sample tests only) |

## Getting started

The repo does not include a Gradle wrapper, so you need Gradle 9.3.1 or newer on your path (Android Gradle Plugin 9.1 refuses older versions), JDK 17 or newer, and an Android SDK with platform 36.

```bash
# tell Gradle where the Android SDK is (or set ANDROID_HOME)
echo "sdk.dir=/path/to/Android/Sdk" > local.properties

# the debug build is signed with a keystore that is committed as base64
base64 -d debug.keystore.base64 > debug.keystore

gradle assembleDebug
# -> app/build/outputs/apk/debug/app-debug.apk
```

Opening the folder in Android Studio also works; it will offer to add a Gradle wrapper.

## Project structure

```
app/src/main/java/com/example/
├── MainActivity.kt             # builds the database, repository and ViewModel
├── data/
│   ├── database/               # Room entities, SbxDao, SbxDatabase
│   └── repository/             # SbxRepository
└── ui/
    ├── SbxViewModel.kt         # app state, navigation, seed data, rule-based "AI" replies
    ├── screens/SbxScreens.kt   # every screen
    ├── components/             # shared Compose components
    └── theme/                  # light and dark colour schemes, typography
app/src/test/                   # sample JUnit, Robolectric and Roborazzi tests
```

## Team

A side project by [Amr Hany](https://github.com/Amrhany06) and [Abdelrahman Atito](https://github.com/AbdelrahmanAtitoalt). The app was created with Google AI Studio's Android app builder.

## License

No license file yet, so all rights are reserved by default.

<a href="https://github.com/Amrhany06"><picture><source media="(prefers-color-scheme: dark)" srcset="docs/theme/footer-dark.svg"><source media="(prefers-color-scheme: light)" srcset="docs/theme/footer-light.svg"><img src="docs/theme/footer-dark.svg" alt="More projects by Amr Hany"></picture></a>
