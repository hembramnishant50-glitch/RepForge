<div align="center">

<a href="#application-preview">
  <img src="docs/assets/banner.svg" alt="RepForge — 100 Push-Ups Challenge Android App" width="100%" />
</a>

<br />

[![Release](https://img.shields.io/badge/RELEASE-v1.1.0_(1.8_MB)-000000?style=for-the-badge&logo=github&logoColor=white)](https://github.com/hembramnishant50-glitch/RepForge/releases/latest)
[![Offline](https://img.shields.io/badge/OFFLINE-100%25_PRIVATE-000000?style=for-the-badge&logo=shieldsdotio&logoColor=white)](#privacy--offline-guarantee)
[![Kotlin](https://img.shields.io/badge/KOTLIN-2.1.21-000000?style=for-the-badge&logo=kotlin&logoColor=white)](#tech-stack)
[![Jetpack Compose](https://img.shields.io/badge/COMPOSE-MATERIAL_3-000000?style=for-the-badge&logo=jetpackcompose&logoColor=white)](#tech-stack)
[![License: MIT](https://img.shields.io/badge/LICENSE-MIT_OPEN_SOURCE-000000?style=for-the-badge&logo=opensourceinitiative&logoColor=white)](LICENSE)
[![Tests](https://img.shields.io/badge/TESTS-30%2F30_PASSING-000000?style=for-the-badge&logo=junit5&logoColor=white)](#testing)

<br />

**A distraction-free, brutalist Black & White Android app built for one mission:**<br />
*Take your push-ups from your current max to 100 consecutive reps — completely offline.*

<p>
  <a href="https://github.com/hembramnishant50-glitch/RepForge/releases/latest"><strong>Download APK</strong></a> &nbsp;·&nbsp;
  <a href="#application-preview"><strong>Preview</strong></a> &nbsp;·&nbsp;
  <a href="#widgets"><strong>Widgets</strong></a> &nbsp;·&nbsp;
  <a href="#features"><strong>Features</strong></a> &nbsp;·&nbsp;
  <a href="#tech-stack"><strong>Tech Stack</strong></a> &nbsp;·&nbsp;
  <a href="#build--run"><strong>Build &amp; Run</strong></a> &nbsp;·&nbsp;
  <a href="#documentation-hub"><strong>Docs</strong></a>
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
| `Clean Push-Up Logo` | `Warm-Up & Stop Notice` | `0 or Guided Max Test` | `Week 1 & Adaptive Rules` |

### 02 · Plan, Path Map & Active Workout

| My Plan & Path | Today's Sets | Active Workout (1-Tap) | Rest & Quick Edit |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/bw_04_myplan.png" width="205" alt="My Plan Path Map" /> | <img src="docs/screenshots/bw_05_myplan_today.png" width="205" alt="Today Training Card" /> | <img src="docs/screenshots/bw_06b_workout_3.png" width="205" alt="Active 1-Tap Workout" /> | <img src="docs/screenshots/bw_06d_rest_edit.png" width="205" alt="Rest Screen Quick Edit" /> |
| `Zig-Zag 42-Day Path` | `Set Boxes & DO IT` | `1 Tap = +1 Rep & Undo` | `Last Set -1 / +1 Edit` |

### 03 · Challenges, Analytics, Calibration & Profile

| Challenges | Practice & Stats | 12-Week Heatmap | Sensor Calibration |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/bw_07_challenges.png" width="205" alt="Challenges Screen" /> | <img src="docs/screenshots/bw_08_practice.png" width="205" alt="Practice Analytics" /> | <img src="docs/screenshots/bw_08b_practice_heatmap.png" width="205" alt="12-Week Heatmap" /> | <img src="docs/screenshots/bw_09b_calibration.png" width="205" alt="Proximity Sensor Calibration" /> |
| `Daily, Route & 30-Day` | `PB Curve & Period Tabs` | `Freeze & Rest Markers` | `Cooldown & Dwell Sliders` |

---

## Widgets

RepForge ships with **7 borderless home-screen widgets** built around circular progress rings, circle day dots, rounded capsule bars, and clean typography — with **zero squares inside any widget** — plus a live in-app **Widgets** gallery (`Profile → Home screen widgets`) with one-tap **ADD** (`requestPinAppWidget`).

| Widgets Gallery (Top) | Widgets Gallery (Bottom) | Live on Home Screen |
| :---: | :---: | :---: |
| <img src="docs/screenshots/bw_10_widgets_top.png" width="245" alt="RepForge Widgets Gallery Top" /> | <img src="docs/screenshots/bw_11_widgets_bottom.png" width="245" alt="RepForge Widgets Gallery Bottom" /> | <img src="docs/screenshots/bw_12_home_widget.png" width="245" alt="RepForge Goal Ring Live Home Widget" /> |
| `Goal Ring · Dark · Weekly Pulse` | `Today's Plan · Hero · Compact` | `Live Goal Ring Widget` |

| Widget | Size | Theme | Action |
| :--- | :---: | :---: | :--- |
| **Goal Ring** | `2×2` | Light | Circular daily goal ring + floating circular `+` quick push-ups |
| **Minimal Dark** | `2×2` | Dark | Pure black streak display + 7 circular day-activity dots |
| **Weekly Pulse** | `4×2` | Light | 7-day rounded capsule bar chart + `STREAK • BEST • GOAL` footer |
| **Today's Plan** | `4×1` | Light | Circular `D1` progress ring + current sets + capsule `▶ START` |
| **Streak Hero** | `3×2` | Light | Clean typography streak + circular `+` + rounded capsule goal bar |
| **Compact Streak** | `2×1` | Light | Slim streak bar (`today/goal`) + circular `+` quick-start button |
| **Quick Log (+5/+10)** | `3×1` | Light | Logs `+5` or `+10` push-ups directly in the background without opening the app |

---

## Features

| Category | What's Inside |
| :--- | :--- |
| [![UI](https://img.shields.io/badge/-DESIGN_SYSTEM-000000?style=flat-square&logo=materialdesign&logoColor=white)](#application-preview) | Pure **#FFFFFF** background, **#000000** ink & crisp `1.2dp` borders, **`0.dp` sharp corners** inside the app, and **borderless circle/capsule widgets** on your home screen. Simple white-bg push-up launcher icon (no outer square). |
| [![PushUp](https://img.shields.io/badge/-PUSH--UPS_ONLY-000000?style=flat-square&logo=checkmarx&logoColor=white)](#features) | Zero clutter, zero unrelated workouts. Built strictly around one movement: strict bodyweight push-ups, with an expandable form library & looping animation. |
| [![Plan](https://img.shields.io/badge/-ADAPTIVE_PATH-000000?style=flat-square&logo=roadmapdotsh&logoColor=white)](#features) | 42-day **100 Push-Ups** plan with dashed zig-zag path map, scheduled rest days, and biweekly Max Tests (**Days 14, 28, 42**). Harder on success, **−15% easier after two consecutive misses**. |
| [![Coach](https://img.shields.io/badge/-OFFLINE_COACH-000000?style=flat-square&logo=probot&logoColor=white)](#features) | Local **Path coach** right inside My Plan with live **`Easier` / `Rebalance` / `Harder`** difficulty scaling, instant offline tips, and an offline **TextToSpeech voice coach** (`"One… Two…"`, `"3, 2, 1, Go!"`). |
| [![Counter](https://img.shields.io/badge/-REP_COUNTING-000000?style=flat-square&logo=speedtest&logoColor=white)](#features) | Giant tap zone where **1 tap = exact +1 rep**, haptic pulse, offline `ToneGenerator` audio, instant **Undo**, optional **`2s DOWN / 1s UP` tempo pacer**, Rest-screen **`LAST SET -1 / +1`** quick edit, calibrated **`TYPE_PROXIMITY`** hands-free sensor (`400ms–1000ms` cooldown, `60ms–300ms` dwell), pause, finish early, keep screen on, and **mid-workout session restore**. |
| [![Challenges](https://img.shields.io/badge/-CHALLENGES-000000?style=flat-square&logo=hackthebox&logoColor=white)](#features) | Deterministic Daily Push-Up Challenge, Weekly Volume Goal route, interactive 30-Day Push-Up grid, Beat-Your-Best **Ghost Mode**, and on-demand Max Test. |
| [![Analytics](https://img.shields.io/badge/-ANALYTICS-000000?style=flat-square&logo=chartdotjs&logoColor=white)](#features) | `Day / Week / Month / Year` tabs, **Personal Best curve** (`MonoTrendLine`), Sun–Sat aligned 12-week heatmap with **`[F]` freeze** and **`•` rest-day** markers (plus accessibility descriptions), bar charts, insights, and **expandable workout history** with per-set splits & single-session delete (recomputing XP, PRs, streaks & badges). |
| [![Progress](https://img.shields.io/badge/-GAMIFICATION-000000?style=flat-square&logo=sparkles&logoColor=white)](#features) | XP progression with ranks (**ROOKIE → CENTURION**), **13 unlockable badges**, and streaks with rest-day protection + limited freeze tokens (max 3; earned every 7 consecutive training days). |
| [![Extras](https://img.shields.io/badge/-DEVICE_EXTRAS-000000?style=flat-square&logo=android&logoColor=white)](#features) | 12-hour **AM/PM** local reminders (`AlarmManager` + `BootReceiver`), **6 borderless home-screen widgets**, **3 launcher app shortcuts** (`Quick Push-Ups`, `Today's Plan`, `Ghost Mode`), **JSON backup Export/Import with preview summary**, **CSV spreadsheet export**, 14-day backup reminder banner, and GitHub Issues bug-report links. |

---

## Navigation Layout

```text
┌────────────────────────────────────────────────────────────────────────────────┐
│  [≡] MY PLAN  │  [🏆] CHALLENGES  │  [ + ]  │  [◎] PRACTICE  │  [●] PROFILE  │
└────────────────────────────────────────────────────────────────────────────────┘
                                        ▲
                         Solid black square quick-start
                        (resumes saved session or starts)
```

---

## Privacy & Offline Guarantee

> [!IMPORTANT]
> RepForge contains **no `INTERNET` permission**, **no `ACCESS_NETWORK_STATE` permission**, **no accounts**, **no ads**, **no analytics**, and **no external servers**. Every rep, streak, chart, and badge is calculated and stored locally on your device.

Verify directly from the merged release manifest:

```bash
grep -E "<uses-permission" \
  app/build/intermediates/merged_manifests/release/processReleaseManifest/AndroidManifest.xml
```

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language** | ![Kotlin](https://img.shields.io/badge/Kotlin_2.1.21-000000?style=flat-square&logo=kotlin&logoColor=white) |
| **UI & Motion** | ![Compose](https://img.shields.io/badge/Jetpack_Compose_BOM_2025.12-000000?style=flat-square&logo=jetpackcompose&logoColor=white) · Material 3 · Sharp `0.dp` `Shapes` + `SharpToggle` |
| **Architecture** | MVVM · Unidirectional `StateFlow` · Manual DI (`AppContainer`) |
| **Navigation** | Navigation Compose `2.9.6` |
| **Persistence** | ![Room](https://img.shields.io/badge/Room_2.7.2-000000?style=flat-square&logo=sqlite&logoColor=white) (schema exported) · DataStore Preferences `1.1.7` |
| **Async** | Kotlin Coroutines & Flow `1.10.2` |
| **Backup** | Gson `2.13.2` + CSV export + Android Storage Access Framework |
| **Hardware & OS** | `Sensor.TYPE_PROXIMITY` · Offline `TextToSpeech` · `AlarmManager` · `RemoteViews` AppWidgets · App Shortcuts · `ToneGenerator` |
| **CI & Build** | GitHub Actions (`android.yml`) · Gradle `8.13` · AGP `8.13.2` · KSP `2.1.21-2.0.2` · R8 minification (`1.7 MB` APK) · Min SDK `26` · Target SDK `36` |

---

## Project Structure

```text
RepForge/
├── .github/workflows/android.yml    # CI: unit tests, debug build & zero-INTERNET check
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
        │   │   ├── backup/          # JSON BackupSerializer (schema v1) + CSV export
        │   │   └── repository/      # Single source of truth (RepForgeRepository)
        │   ├── sensor/              # ProximityRepSensor, OfflineVoiceCoach & FeedbackHelper
        │   ├── reminders/           # NotificationHelper, ReminderScheduler & Receivers
        │   ├── widget/              # 6 borderless AppWidgetProviders + WidgetGraphicRenderer
        │   └── ui/
        │       ├── theme/           # Pure B&W palette, typography & SharpShapes (0dp)
        │       ├── components/      # SharpCard, SharpToggle, charts & push-up Canvas
        │       ├── state/           # RepForgeViewModel & MainUiState
        │       ├── navigation/      # Bottom nav bar & root state gate
        │       └── screens/         # Splash, Onboarding, MyPlan, Challenges, Practice, Profile, Widgets, Workout
        └── test/java/com/repforge/app/
```

---

## Build & Run

### Download Release APK
Grab the latest **`1.7 MB`** R8-minified APK directly from [GitHub Releases](https://github.com/hembramnishant50-glitch/RepForge/releases/latest).

### Build in Android Studio
1. Open **Android Studio** → **Open** → select the `RepForge/` directory.
2. Wait for Gradle Sync (`compileSdk = 36`, `minSdk = 26`, JDK 17/21).
3. Select **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

### Build from Command Line
```bash
# Run all unit tests
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug

# Build minified release APK (R8 enabled; optional signing via keystore.properties or REPFORGE_KEYSTORE_* env vars)
./gradlew assembleRelease

# Install onto a connected device or emulator
adb install -r app/build/outputs/apk/release/app-release.apk
```

---

## Testing

All core business engines are pure, Android-free, and covered by deterministic unit tests — run automatically on every push via GitHub Actions:

```bash
./gradlew testDebugUnitTest
```

| Test Suite | Tests | Coverage |
| :--- | :---: | :--- |
| `PlanProgressionEngineTest` | **7** | Zero-rep beginner start, starting levels, biweekly max tests, progression on success, **15% easing after 2 consecutive misses**, max test recalibration, offline coach scaling |
| `StreakEngineTest` | **5** | Rest-day preservation, freeze token spending & transparency sets, reset when empty, earning +1 freeze every 7 days (cap 3), today-in-progress guard |
| `RepCounterTest` | **5** | Exact `1 tap = +1 rep`, undo floor at `0`, optional debounce, `ProximityRepDetector` dwell & cooldown filtering |
| `XpAndBackupTest` | **5** | Push-up-only catalog invariant, XP curve/ranks/badges, JSON backup round-trip, partial JSON null-safety, summary preview & CSV export |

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

- Wear OS quick push-up counter tile
- Custom workout sound packs (offline synthesized tones)
- Home-screen Ghost Mode challenge widget

</details>

---

## License & Open Source

**RepForge is completely free for everyone and fully open source under the [MIT License](LICENSE).**

- Zero cost, zero ads, zero tracking, zero locked features.
- Anyone is welcome to view, fork, edit, customize, share, or contribute via [CONTRIBUTING.md](CONTRIBUTING.md).

---

<div align="center">

**REPFORGE** · Built for consistency. Zero noise. 100% offline & open source.

</div>
