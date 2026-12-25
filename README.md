<div align="center">

<a href="#application-preview">
  <img src="docs/assets/banner.svg" alt="RepForge — 100 Push-Ups Challenge Android App" width="100%" />
</a>

<br />

[![Release](https://img.shields.io/badge/RELEASE-v1.1.1_(1.8_MB)-000000?style=for-the-badge&logo=github&logoColor=white)](https://github.com/hembramnishant50-glitch/RepForge/releases/tag/v1.1.1)
[![Offline](https://img.shields.io/badge/OFFLINE-100%25_PRIVATE-000000?style=for-the-badge&logo=shieldsdotio&logoColor=white)](#privacy--offline-guarantee)
[![License: MIT](https://img.shields.io/badge/LICENSE-MIT_OPEN_SOURCE-000000?style=for-the-badge&logo=opensourceinitiative&logoColor=white)](LICENSE)
[![Kotlin](https://img.shields.io/badge/KOTLIN-2.1.21-000000?style=for-the-badge&logo=kotlin&logoColor=white)](#tech-stack)
[![Tests](https://img.shields.io/badge/TESTS-30%2F30_PASSING-000000?style=for-the-badge&logo=junit5&logoColor=white)](#testing)

<br />

**A completely free, open-source, brutalist Black & White Android app built for one mission:**<br />
*Take your push-ups from your current max to 100 consecutive reps — completely offline.*

<p>
  <a href="https://github.com/hembramnishant50-glitch/RepForge/releases/download/v1.1.1/RepForge-v1.1.1.apk"><strong>Download v1.1.1 APK</strong></a> &nbsp;·&nbsp;
  <a href="#application-preview"><strong>Preview</strong></a> &nbsp;·&nbsp;
  <a href="#widgets"><strong>Widgets</strong></a> &nbsp;·&nbsp;
  <a href="#features"><strong>Features</strong></a> &nbsp;·&nbsp;
  <a href="#challenges"><strong>Challenges</strong></a> &nbsp;·&nbsp;
  <a href="#animations"><strong>Animations</strong></a> &nbsp;·&nbsp;
  <a href="#build--run"><strong>Build &amp; Run</strong></a> &nbsp;·&nbsp;
  <a href="#license--open-source"><strong>Open Source</strong></a>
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

| My Plan & Readiness | Today's Sets | Ink Fill Workout (1-Tap) | Rest & Quick Edit |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/bw_04_myplan.png" width="205" alt="My Plan Path Map" /> | <img src="docs/screenshots/bw_05_myplan_today.png" width="205" alt="Today Training Card" /> | <img src="docs/screenshots/bw_06b_workout_3.png" width="205" alt="Active Ink Fill Workout" /> | <img src="docs/screenshots/bw_06d_rest_edit.png" width="205" alt="Rest Screen Quick Edit" /> |
| `Recovery & Animated Path` | `Set Boxes & DO IT` | `Ink Fill · Ripple · BPM` | `Last Set -1 / +1 Edit` |

### 03 · Challenges, Modes & Deck

| Challenges Hub | Timed & Arcade Modes | Deck of Cards (Clean Text) | Profile & Freeze Shop |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/bw_07_challenges.png" width="205" alt="Challenges Hub" /> | <img src="docs/screenshots/bw_07b_challenges_modes.png" width="205" alt="Timed and Arcade Modes" /> | <img src="docs/screenshots/bw_07c_deck.png" width="205" alt="Deck of Cards Mode" /> | <img src="docs/screenshots/bw_09_profile.png" width="205" alt="Profile and Settings" /> |
| `100-Split · Daily · Boss` | `EMOM · AMRAP · Sally · Pyramid` | `Text-Only · Zero Suit Logos` | `Aligned · Report · Shop` |

### 04 · Analytics & Calibration

| Practice & Stats | 12-Week Heatmap | Sensor Calibration | Session Summary |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/bw_08_practice.png" width="205" alt="Practice Analytics" /> | <img src="docs/screenshots/bw_08b_practice_heatmap.png" width="205" alt="12-Week Heatmap" /> | <img src="docs/screenshots/bw_09b_calibration.png" width="205" alt="Proximity Sensor Calibration" /> | <img src="docs/screenshots/bw_06c_summary.png" width="205" alt="Session Summary" /> |
| `PB & AMRAP Curves` | `Freeze & Rest Markers` | `Cooldown & Dwell Sliders` | `XP, Streak & Badges` |

---

## Widgets

RepForge ships with **7 borderless home-screen widgets** built around circular progress rings, circle day dots, rounded capsule bars, and clean typography — with **zero squares inside any widget** — plus a live in-app **Widgets** gallery (`Profile → Home screen widgets`) with one-tap **ADD** (`requestPinAppWidget`).

| Widgets Gallery (Top) | Widgets Gallery (Bottom) | Live on Home Screen |
| :---: | :---: | :---: |
| <img src="docs/screenshots/bw_10_widgets_top.png" width="245" alt="RepForge Widgets Gallery Top" /> | <img src="docs/screenshots/bw_11_widgets_bottom.png" width="245" alt="RepForge Widgets Gallery Bottom" /> | <img src="docs/screenshots/bw_12_home_widget.png" width="245" alt="RepForge Goal Ring Live Home Widget" /> |
| `Goal Ring · Dark · Weekly Pulse` | `Plan · Hero · Compact · +5/+10` | `Live Goal Ring Widget` |

| Widget | Size | Theme | Action |
| :--- | :---: | :---: | :--- |
| **Goal Ring** | `2×2` | Light | Circular daily goal ring + floating circular `+` quick push-ups |
| **Minimal Dark** | `2×2` | Dark | Pure black streak display + 7 circular day-activity dots |
| **Weekly Pulse** | `4×2` | Light | 7-day rounded capsule bar chart + `STREAK • BEST • GOAL` footer |
| **Today's Plan** | `4×1` | Light | Circular `D1` progress ring + current sets + capsule `▶ START` |
| **Streak Hero** | `3×2` | Light | Clean typography streak + circular `+` + rounded capsule goal bar |
| **Compact Streak** | `2×1` | Light | Slim streak bar (`today/goal`) + circular `+` quick-start button |
| **Quick Log (`+5 / +10`)** | `3×1` | Light | Logs `+5` or `+10` push-ups directly in the background without opening the app |

---

## Features

| Category | What's Inside |
| :--- | :--- |
| [![UI](https://img.shields.io/badge/-DESIGN_SYSTEM-000000?style=flat-square&logo=materialdesign&logoColor=white)](#application-preview) | Pure **#FFFFFF** background, **#000000** ink & crisp `1.2dp` borders, **`0.dp` sharp corners** inside the app, **borderless circle/capsule widgets**, zero card suit logos, and a clean white-bg push-up launcher icon. |
| [![PushUp](https://img.shields.io/badge/-PUSH--UPS_ONLY-000000?style=flat-square&logo=checkmarx&logoColor=white)](#features) | Zero clutter, zero unrelated exercises. Built strictly around bodyweight push-ups with an expandable form library, looping animation, and optional **60s pre-workout warm-up** (`Wrist Circles → Shoulder Rolls → Arm Swings`). |
| [![Plan](https://img.shields.io/badge/-ADAPTIVE_PATH-000000?style=flat-square&logo=roadmapdotsh&logoColor=white)](#features) | 42-day **100 Push-Ups** plan with animated zig-zag path map, scheduled rest days, biweekly Max Tests (**Days 14, 28, 42**), offline **Path coach** (`Easier / Rebalance / Harder`), and a **48h Recovery Readiness bar** (`FRESH / MODERATE / RECOVERING`). |
| [![Counter](https://img.shields.io/badge/-REP_COUNTING-000000?style=flat-square&logo=speedtest&logoColor=white)](#features) | Exact **`1 tap = +1 rep`** with Undo, **Auto-Pause / screen-off safety**, **Left-Handed layout**, **Hold-to-Finish guard (`650ms`)**, **Rest Smart Auto-Adjust** (`−10s` / `+15s`), Rest **`LAST SET -1 / +1`** edit, calibrated **`TYPE_PROXIMITY`** sensor (`400–1000ms` cooldown, `60–300ms` dwell), **Tempo Pacer (`2s / 1s`)**, **Audio Metronome (`40–100 BPM`)**, and **Offline TTS voice coach**. |
| [![Custom](https://img.shields.io/badge/-BUILDER_&_TAGS-000000?style=flat-square&logo=construct3&logoColor=white)](#features) | **Custom Workout Builder** to save/launch/delete reusable push-up templates, plus optional 1-tap **Form Quality Tags** (`STRICT`, `CLEAN`, `GRIND`, `PARTIAL`) stored in history and CSV exports. |
| [![Analytics](https://img.shields.io/badge/-ANALYTICS_&_SHARE-000000?style=flat-square&logo=chartdotjs&logoColor=white)](#features) | `Day / Week / Month / Year` tabs, **Personal Best curve**, **AMRAP PR curve**, Sun–Sat 12-week heatmap with **`[F]` freeze** & **`•` rest-day** markers, expandable workout history with per-set splits & single-session delete, and an offline **Monthly Boss Summary Poster (`1080×1350` PNG)**. |
| [![Progress](https://img.shields.io/badge/-GAMIFICATION-000000?style=flat-square&logo=sparkles&logoColor=white)](#features) | XP progression with ranks (**ROOKIE → CENTURION → ASCENDANT → MYTHIC → IMMORTAL → APEX**), **24 unlockable badges**, rest-day-protected streaks, and an earn-only **Streak Freeze Shop (`500 XP`, max `3/3`)**. |
| [![Extras](https://img.shields.io/badge/-DEVICE_EXTRAS-000000?style=flat-square&logo=android&logoColor=white)](#features) | 12-hour **AM/PM** daily reminders, **Grease the Groove** daytime pings (editable `Start / End` window + **1-tap `LOG +X` action**), **Weekly Sunday Report**, **7 borderless widgets**, **3 launcher shortcuts**, **JSON backup Export/Import with preview**, **CSV export**, 14-day backup reminder, and GitHub Issues bug-report links. |

---

## Challenges

| Mode | How It Works |
| :--- | :--- |
| **Daily Push-Up Challenge** | 4 rotating daily formats (`Pyramid`, `Volume Sprint`, `Two-Set Burn`, `Steady Ladder`) with bonus XP |
| **Weekly Volume Route** | Track total push-ups against a dynamic weekly volume goal |
| **30-Day Push-Up Challenge** | Interactive 30-day grid scaling from your current max |
| **100-in-1-Day Split** | Pick `50 / 100 / 150 / 200` and finish across micro-sets before midnight (live countdown ring) |
| **EMOM Timer** | Configurable `reps/min × rounds` with auto `60s` clock, chime, and TTS `"Go!"` |
| **AMRAP Countdown** | `1m / 2m / 3m` max-rep race with per-duration PRs and dedicated PR curve |
| **Death by Push-Ups** | Minute 1: `1`, Minute 2: `2`, Minute 3: `3`… survive until you miss the minute |
| **Bring Sally Up** | 3-minute offline tempo hold alternating **`DOWN • HOLD`** and **`UP • LOCKOUT`** cues |
| **Deck of Cards** | Shuffled `12`-card Quick or `52`-card Full deck (`2–14` reps, clean text-only typography — no suit symbols) |
| **Pyramid to Peak** | `1 → Peak → 1` ladder with auto-scaling `5s × reps` rest |
| **Weekend Boss Gauntlet** | Unlocked **Saturday–Sunday only** for **`+200 XP`** and the **Weekend Boss** badge |
| **PR Ghost Mode** | Race your PB **or any saved past session** with live rep delta (`+2 AHEAD` / `-1 BEHIND`) |
| **Streak Revival** | Missed yesterday with `0` freezes? Complete a double-target comeback workout to rescue your streak |
| **Seasonal 10K Club** | Long-horizon lifetime trackers for **`10K`**, **`25K`**, and **`100K`** push-ups |

---

## Animations

All motion is **pure Black & White** — zero rainbow confetti, zero clutter:

- **Rep Impact Ripple** — expanding hairline circle radiating from your exact `(x, y)` tap point
- **Ink Fill Progress Curtain** — solid black fills upward `0% → 100%`, smoothly inverting text color at the waterline
- **Breathing Pacer Circle** — expanding/contracting thin concentric circle for Tempo, Sally Up, and Rest
- **Mechanical Digit Drum** — per-digit vertical split-flap roll on every rep tap
- **Screen-Edge Heartbeat Pulse** — pulsing border frame during the last 5s of AMRAP, EMOM, and Death by Push-Ups
- **Path Node Unlock Sequence** — live `PathMeasure` dashed-line draw + active node spring pop
- **Card Slide-Off Physics** — cleared Deck cards slide off horizontally while the next card scales up
- **Heatmap Wave Reveal** — column-by-column left-to-right `480ms` cascade on Practice
- **Pulsing Milestone Stamps** — crisp `PR` / `BOSS` / `WIN` stamps on workout history rows
- **Full-Screen Badge Stamp Slam** — `2.2× → 1.0×` spring settle, shake, heavy haptic thud, and `120ms` black↔white flash
- **Circular Shockwave Pulse**, **Odometer Number Roll**, **XP Sweep + Level-Up Flip**, **Monochrome Particle Burst**, **Live Mid-Workout Toast Banner**, **3D Flip Badge Medals**, and **Streak Ignition Card**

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
> RepForge contains **no `INTERNET` permission**, **no `ACCESS_NETWORK_STATE` permission**, **no accounts**, **no ads**, **no analytics**, and **no external servers**. Every rep, streak, chart, poster, and badge is calculated and stored locally on your device.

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
| **Persistence** | ![Room](https://img.shields.io/badge/Room_2.7.2-000000?style=flat-square&logo=sqlite&logoColor=white) (schema `v2` + non-destructive `MIGRATION_1_2`) · DataStore `1.1.7` |
| **Async** | Kotlin Coroutines & Flow `1.10.2` |
| **Backup & Share** | Gson `2.13.2` · CSV export · SAF · Local PNG `FileProvider` share sheet |
| **Hardware & OS** | `Sensor.TYPE_PROXIMITY` · Offline `TextToSpeech` · `ToneGenerator` · `AlarmManager` · 7 `RemoteViews` AppWidgets · App Shortcuts |
| **CI & Build** | GitHub Actions (`android.yml`) · Gradle `8.13` · AGP `8.13.2` · KSP `2.1.21-2.0.2` · R8 (`1.8 MB` APK) · Min SDK `26` · Target SDK `36` |

---

## Project Structure

```text
RepForge/
├── .github/workflows/android.yml    # CI: unit tests, debug build & zero-INTERNET check
├── LICENSE                          # MIT License (100% free & open source)
├── CONTRIBUTING.md                  # Fork, build, edit & PR guide
├── AGENTS.md                        # Quick-reference guide for AI agents & contributors
├── README.md                        # You are here
├── docs/
│   ├── PLANNING.md                  # Product spec & autonomous design decisions
│   ├── ARCHITECTURE.md              # Package map, data invariants & edit recipes
│   ├── MINDMAPS.md                  # Mermaid mindmaps, nav graph & state machines
│   ├── assets/banner.svg            # Monochrome vector README hero banner
│   └── screenshots/                 # Live emulator captures (Airplane Mode)
├── gradle/libs.versions.toml        # Version catalog
└── app/
    ├── schemas/                     # Exported Room database schemas (v1, v2)
    └── src/
        ├── main/java/com/repforge/app/
        │   ├── di/                  # AppContainer (manual DI)
        │   ├── domain/
        │   │   ├── model/           # Models, push-up catalog & ChallengeCatalog
        │   │   └── engine/          # RepCounter, PlanProgression, Streak, Recovery, SmartRest, XP & Analytics
        │   ├── data/
        │   │   ├── local/           # Room entities, DAOs, database & MIGRATION_1_2
        │   │   ├── prefs/           # DataStore prefs + active session restore snapshot
        │   │   ├── backup/          # JSON BackupSerializer (schema v2) + CSV export
        │   │   └── repository/      # Single source of truth (RepForgeRepository)
        │   ├── sensor/              # ProximityRepSensor, OfflineVoiceCoach & FeedbackHelper
        │   ├── reminders/           # Daily reminder, Grease the Groove & Weekly Sunday Report
        │   ├── share/               # Offline MonthlyPosterGenerator (PNG)
        │   ├── widget/              # 7 borderless AppWidgetProviders + WidgetGraphicRenderer
        │   └── ui/
        │       ├── theme/           # Pure B&W palette, typography & SharpShapes (0dp)
        │       ├── components/      # SharpCard, SharpToggle, Charts, MotionComponents & UnlockAnimations
        │       ├── state/           # RepForgeViewModel & MainUiState
        │       ├── navigation/      # Bottom nav bar & root state gate
        │       └── screens/         # Splash, Onboarding, MyPlan, Challenges, Practice, Profile, Widgets, Workout
        └── test/java/com/repforge/app/
```

---

## Build & Run

### Download Release APK
Grab the latest **`1.8 MB`** R8-minified APK directly from [RepForge v1.1.1](https://github.com/hembramnishant50-glitch/RepForge/releases/tag/v1.1.1).

### Build in Android Studio
1. Open **Android Studio** → **Open** → select the `RepForge/` directory.
2. Wait for Gradle Sync (`compileSdk = 36`, `minSdk = 26`, JDK 17/21).
3. Select **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

### Build from Command Line
```bash
# Run unit tests (30/30)
./gradlew testDebugUnitTest

# Full Android Lint audit (0 errors)
./gradlew lintDebug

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
| `ChallengesAndRecoveryTest` | **8** | 48h Recovery Readiness, Pyramid symmetry, Deck builder, Sally Up timeline, Weekend Boss XP, seasonal ranks & mid-workout badge toast, Streak Revival eligibility, Smart Rest auto-adjust |
| `PlanProgressionEngineTest` | **7** | Zero-rep beginner start, starting levels, biweekly max tests, progression on success, **15% easing after 2 consecutive misses**, max test recalibration, offline coach scaling |
| `StreakEngineTest` | **5** | Rest-day preservation, freeze token spending & transparency sets, reset when empty, earning +1 freeze every 7 days (cap 3), today-in-progress guard |
| `RepCounterTest` | **5** | Exact `1 tap = +1 rep`, undo floor at `0`, optional debounce, `ProximityRepDetector` dwell & cooldown filtering |
| `XpAndBackupTest` | **5** | Push-up-only catalog invariant, XP curve/ranks/badges, JSON backup round-trip, partial JSON null-safety, summary preview & CSV export (with `quality`) |

---

## Documentation Hub

| Document | Best For |
| :--- | :--- |
| [![Contributing](https://img.shields.io/badge/-CONTRIBUTING.md-000000?style=flat-square&logo=github&logoColor=white)](CONTRIBUTING.md) | Forking, editing, testing, and submitting PRs |
| [![Agents](https://img.shields.io/badge/-AGENTS.md-000000?style=flat-square&logo=markdown&logoColor=white)](AGENTS.md) | AI coding assistants editing or extending RepForge safely |
| [![Planning](https://img.shields.io/badge/-PLANNING.md-000000?style=flat-square&logo=notion&logoColor=white)](docs/PLANNING.md) | Product vision, screen spec, and autonomous design decisions |
| [![Architecture](https://img.shields.io/badge/-ARCHITECTURE.md-000000?style=flat-square&logo=diagramsdotnet&logoColor=white)](docs/ARCHITECTURE.md) | Package layout, state invariants, and common edit recipes |
| [![Mindmaps](https://img.shields.io/badge/-MINDMAPS.md-000000?style=flat-square&logo=mermaid&logoColor=white)](docs/MINDMAPS.md) | Mermaid mindmaps, navigation graph, and adaptive state machine |

---

## License & Open Source

**RepForge is completely free for everyone and fully open source under the [MIT License](LICENSE).**

- Zero cost, zero ads, zero tracking, zero locked features.
- Anyone is welcome to view, fork, edit, customize, share, or contribute via [CONTRIBUTING.md](CONTRIBUTING.md).

---

<div align="center">

**REPFORGE** · Built for consistency. Zero noise. 100% offline & open source.

</div>
