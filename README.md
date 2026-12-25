<div align="center">

<a href="#application-preview">
  <img src="docs/assets/banner.svg" alt="RepForge — 100 Push-Ups Challenge Android App" width="100%" />
</a>

<br />

[![Offline](https://img.shields.io/badge/OFFLINE-100%25_PRIVATE-000000?style=for-the-badge&logo=shieldsdotio&logoColor=white)](#privacy--offline-guarantee)
[![Kotlin](https://img.shields.io/badge/KOTLIN-2.1.21-000000?style=for-the-badge&logo=kotlin&logoColor=white)](#tech-stack)
[![Jetpack Compose](https://img.shields.io/badge/COMPOSE-MATERIAL_3-000000?style=for-the-badge&logo=jetpackcompose&logoColor=white)](#tech-stack)
[![Android](https://img.shields.io/badge/ANDROID-API_26%E2%80%9336-000000?style=for-the-badge&logo=android&logoColor=white)](#tech-stack)
[![Tests](https://img.shields.io/badge/TESTS-20%2F20_PASSING-000000?style=for-the-badge&logo=junit5&logoColor=white)](#testing)

<br />

**A distraction-free, brutalist Black & White Android app built for one mission:**<br />
*Take your push-ups from your current max to 100 consecutive reps — completely offline.*

<p>
  <a href="#application-preview"><strong>Preview</strong></a> &nbsp;·&nbsp;
  <a href="#features"><strong>Features</strong></a> &nbsp;·&nbsp;
  <a href="#tech-stack"><strong>Tech Stack</strong></a> &nbsp;·&nbsp;
  <a href="#build--run"><strong>Build &amp; Run</strong></a> &nbsp;·&nbsp;
  <a href="#documentation-hub"><strong>Docs</strong></a> &nbsp;·&nbsp;
  <a href="#testing"><strong>Tests</strong></a>
</p>

</div>

---

## Application Preview

> [!NOTE]
> Every screenshot below was captured live on the **Pixel API 36 emulator running in Airplane Mode** (notice the airplane icon in the status bar).

### 01 · First-Launch Onboarding

| Splash Screen | Safety Notice | Max Push-Ups Setup | Generated Plan |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/bw_01_safety.png" width="205" alt="RepForge Splash Screen" /> | <img src="docs/screenshots/bw_01b_safety.png" width="205" alt="Safety Notice" /> | <img src="docs/screenshots/bw_02_baseline.png" width="205" alt="Max Push-Ups Baseline" /> | <img src="docs/screenshots/bw_03_preview.png" width="205" alt="Generated Plan Preview" /> |
| `Animated Push-Up Logo` | `Warm-Up & Stop Notice` | `0 or Guided Max Test` | `Week 1 & Adaptive Rules` |

### 02 · Plan, Path Map & Active Workout

| My Plan & Path | Today's Sets | Active Workout (1-Tap) | Session Summary |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/bw_04_myplan.png" width="205" alt="My Plan Path Map" /> | <img src="docs/screenshots/bw_05_myplan_today.png" width="205" alt="Today Training Card" /> | <img src="docs/screenshots/bw_06b_workout_3.png" width="205" alt="Active 1-Tap Workout" /> | <img src="docs/screenshots/bw_06c_summary.png" width="205" alt="Session Summary" /> |
| `Zig-Zag 42-Day Path` | `Set Boxes & DO IT` | `1 Tap = +1 Rep & Undo` | `XP, Streak & Badges` |

### 03 · Challenges, Analytics & Profile

| Challenges | Practice & Stats | 12-Week Heatmap | Profile & Settings |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/bw_07_challenges.png" width="205" alt="Challenges Screen" /> | <img src="docs/screenshots/bw_08_practice.png" width="205" alt="Practice Analytics" /> | <img src="docs/screenshots/bw_08b_practice_heatmap.png" width="205" alt="12-Week Heatmap" /> | <img src="docs/screenshots/bw_09_profile.png" width="205" alt="Profile & Settings" /> |
| `Daily, Route & 30-Day` | `Day / Week / Month / Year` | `Square Activity Grid` | `Rank, XP & JSON Backup` |

---

## Features

| Category | What's Inside |
| :--- | :--- |
| [![UI](https://img.shields.io/badge/-DESIGN_SYSTEM-000000?style=flat-square&logo=materialdesign&logoColor=white)](#application-preview) | Pure **#FFFFFF** background, **#000000** ink & crisp `1.2dp` borders, **`0.dp` sharp corners** across every card, button, bar, input, tile, and widget. |
| [![PushUp](https://img.shields.io/badge/-PUSH--UPS_ONLY-000000?style=flat-square&logo=checkmarx&logoColor=white)](#features) | Zero clutter, zero unrelated workouts. Built strictly around one movement: strict bodyweight push-ups, with an expandable form library & looping animation. |
| [![Plan](https://img.shields.io/badge/-ADAPTIVE_PATH-000000?style=flat-square&logo=roadmapdotsh&logoColor=white)](#features) | 42-day **100 Push-Ups** plan with dashed zig-zag path map, scheduled rest days, and biweekly Max Tests (**Days 14, 28, 42**). Harder on success, **−15% easier after two consecutive misses**. |
| [![Coach](https://img.shields.io/badge/-OFFLINE_COACH-000000?style=flat-square&logo=probot&logoColor=white)](#features) | Local **Path coach** right inside My Plan with live **`Easier` / `Rebalance` / `Harder`** difficulty scaling and instant offline tips. |
| [![Counter](https://img.shields.io/badge/-REP_COUNTING-000000?style=flat-square&logo=speedtest&logoColor=white)](#features) | Giant tap zone where **1 tap = exact +1 rep**, haptic pulse, offline `ToneGenerator` audio, instant **Undo**, optional debounced **`TYPE_PROXIMITY`** hands-free sensor, rest timer, pause, finish early, keep screen on, and **mid-workout session restore**. |
| [![Challenges](https://img.shields.io/badge/-CHALLENGES-000000?style=flat-square&logo=hackthebox&logoColor=white)](#features) | Deterministic Daily Push-Up Challenge, Weekly Volume Goal route, interactive 30-Day Push-Up grid, Beat-Your-Best **Ghost Mode**, and on-demand Max Test. |
| [![Analytics](https://img.shields.io/badge/-ANALYTICS-000000?style=flat-square&logo=chartdotjs&logoColor=white)](#features) | `Day / Week / Month / Year` tabs, date switcher strip, black Reps & Streak cards, 12-week square heatmap, flat black bar charts, `UP / TRY / NOTE` insights, Fitness Journey milestones, kcal estimate, and workout history. |
| [![Progress](https://img.shields.io/badge/-GAMIFICATION-000000?style=flat-square&logo=sparkles&logoColor=white)](#features) | XP progression with ranks (**ROOKIE → CENTURION**), **13 unlockable badges**, and streaks with rest-day protection + limited freeze tokens (max 3; earned every 7 consecutive training days). |
| [![Extras](https://img.shields.io/badge/-DEVICE_EXTRAS-000000?style=flat-square&logo=android&logoColor=white)](#features) | Local daily reminders (`AlarmManager` + `BootReceiver`), sharp B&W Home Screen streak widget (`RemoteViews`), and **JSON backup Export/Import** via Storage Access Framework. |

---

## Navigation Layout

```text
┌─────────────────────────────────────────────────────────────┐
│   [≡] MY PLAN   │   [🏆] CHALLENGES   │   [ + ]   │   [◎] PRACTICE   │   [●] PROFILE   │
└─────────────────────────────────────────────────────────────┘
                                        ▲
                         Solid black square quick-start
                        (resumes saved session or starts)
```

---

## Privacy & Offline Guarantee

> [!IMPORTANT]
> RepForge contains **no `INTERNET` permission**, **no `ACCESS_NETWORK_STATE` permission**, **no accounts**, **no ads**, **no analytics**, and **no external servers**. Every rep, streak, chart, and badge is calculated and stored locally on your device.

Verify directly from the merged manifest after building:

```bash
grep -i "internet\|network_state" \
  app/build/intermediates/merged_manifest/debug/processDebugMainManifest/AndroidManifest.xml
```

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language** | ![Kotlin](https://img.shields.io/badge/Kotlin_2.1.21-000000?style=flat-square&logo=kotlin&logoColor=white) |
| **UI & Motion** | ![Compose](https://img.shields.io/badge/Jetpack_Compose_BOM_2025.12-000000?style=flat-square&logo=jetpackcompose&logoColor=white) · Material 3 · Sharp `0.dp` `Shapes` |
| **Architecture** | MVVM · Unidirectional `StateFlow` · Manual DI (`AppContainer`) |
| **Navigation** | Navigation Compose `2.9.6` |
| **Persistence** | ![Room](https://img.shields.io/badge/Room_2.7.2-000000?style=flat-square&logo=sqlite&logoColor=white) (schema exported) · DataStore Preferences `1.1.7` |
| **Async** | Kotlin Coroutines & Flow `1.10.2` |
| **Backup** | Gson `2.13.2` + Android Storage Access Framework |
| **Hardware & OS** | `Sensor.TYPE_PROXIMITY` · `AlarmManager` · `RemoteViews` AppWidget · `ToneGenerator` |
| **Build** | Gradle `8.13` (Kotlin DSL) · AGP `8.13.2` · KSP `2.1.21-2.0.2` · Min SDK `26` · Target SDK `36` |

---

## Project Structure

```text
RepForge/
├── AGENTS.md                        # Quick-reference guide for AI agents & contributors
├── README.md                        # You are here
├── docs/
│   ├── PLANNING.md                  # Full product spec & autonomous design decisions
│   ├── ARCHITECTURE.md              # Package map, data invariants & edit recipes
│   ├── MINDMAPS.md                  # Mermaid mindmaps, nav graph & state machines
│   ├── assets/banner.svg            # Monochrome vector README hero banner
│   └── screenshots/                 # Live emulator captures (Airplane Mode)
├── gradle/libs.versions.toml        # Version catalog
└── app/
    ├── schemas/                     # Exported Room database schema (v1)
    └── src/
        ├── main/java/com/repforge/app/
        │   ├── di/                  # AppContainer (manual DI)
        │   ├── domain/
        │   │   ├── model/           # Pure models, push-up catalog & challenge generators
        │   │   └── engine/          # RepCounter, PlanProgression, Streak, XP & Analytics
        │   ├── data/
        │   │   ├── local/           # Room entities, DAOs & RepForgeDatabase
        │   │   ├── prefs/           # DataStore prefs + active session restore snapshot
        │   │   ├── backup/          # JSON BackupSerializer (schema v1)
        │   │   └── repository/      # Single source of truth (RepForgeRepository)
        │   ├── sensor/              # ProximityRepSensor & FeedbackHelper
        │   ├── reminders/           # NotificationHelper, ReminderScheduler & Receivers
        │   ├── widget/              # Sharp B&W RepForgeWidgetProvider
        │   └── ui/
        │       ├── theme/           # Pure B&W palette, typography & SharpShapes (0dp)
        │       ├── components/      # SharpCard, buttons, path tags, charts & push-up Canvas
        │       ├── state/           # RepForgeViewModel & MainUiState
        │       ├── navigation/      # Bottom nav bar & root state gate
        │       └── screens/         # Splash, Onboarding, MyPlan, Challenges, Practice, Profile, Workout
        └── test/java/com/repforge/app/
```

---

## Build & Run

### Option 1 · Android Studio
1. Open **Android Studio** → **Open** → select the `RepForge/` directory.
2. Wait for Gradle Sync (`compileSdk = 36`, `minSdk = 26`, JDK 17/21).
3. Select **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
4. Find the APK at `app/build/outputs/apk/debug/app-debug.apk`.

### Option 2 · Command Line
```bash
# Run all unit tests
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug

# Build minified release APK (R8 enabled)
./gradlew assembleRelease

# Install onto a connected device or emulator
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

---

## Testing

All core business engines are pure, Android-free, and covered by deterministic unit tests:

```bash
./gradlew testDebugUnitTest
```

| Test Suite | Tests | Coverage |
| :--- | :---: | :--- |
| `PlanProgressionEngineTest` | **7** | Zero-rep beginner start, starting levels, biweekly max tests, progression on success, **15% easing after 2 consecutive misses**, max test recalibration, offline coach scaling |
| `StreakEngineTest` | **5** | Rest-day preservation, freeze token spending, reset when empty, earning +1 freeze every 7 days (cap 3), today-in-progress guard |
| `RepCounterTest` | **5** | Exact `1 tap = +1 rep`, undo floor at `0`, optional debounce, `ProximityRepDetector` dwell & cooldown filtering |
| `XpAndBackupTest` | **3** | Push-up-only catalog invariant, XP curve/ranks/badges, JSON backup round-trip & invalid file rejection |

> [!TIP]
> Live emulator verification confirmed exact **`0 → +3 taps → 3 → Undo → 2`** counting in Airplane Mode, zero `AndroidRuntime` errors, and instant synchronization across Summary, Challenges, Practice heatmap, and Profile XP.

---

## Documentation Hub

| Document | Best For |
| :--- | :--- |
| [![Agents](https://img.shields.io/badge/-AGENTS.md-000000?style=flat-square&logo=markdown&logoColor=white)](AGENTS.md) | AI coding assistants editing or extending RepForge safely |
| [![Planning](https://img.shields.io/badge/-PLANNING.md-000000?style=flat-square&logo=notion&logoColor=white)](docs/PLANNING.md) | Product vision, screen spec, and autonomous design decisions |
| [![Architecture](https://img.shields.io/badge/-ARCHITECTURE.md-000000?style=flat-square&logo=diagramsdotnet&logoColor=white)](docs/ARCHITECTURE.md) | Package layout, state invariants, and common edit recipes |
| [![Mindmaps](https://img.shields.io/badge/-MINDMAPS.md-000000?style=flat-square&logo=mermaid&logoColor=white)](docs/MINDMAPS.md) | Mermaid mindmaps, navigation graph, and adaptive state machine |

<details>
<summary><b>Roadmap (Future Ideas)</b></summary>

- Offline `TextToSpeech` rep announcer
- Configurable proximity sensor dwell & cooldown slider
- CSV export alongside JSON backup
- Wear OS quick push-up counter tile

</details>

---

<div align="center">

**REPFORGE** · Built for consistency. Zero noise. 100% offline.

</div>
