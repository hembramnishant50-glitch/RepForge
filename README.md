<div align="center">

<a href="#application-preview">
  <img src="docs/assets/banner.svg" alt="RepForge — 100 Push-Ups Challenge Android App" width="100%" />
</a>

<br />

[![Release](https://img.shields.io/badge/RELEASE-v1.2.0_(1.9_MB)-000000?style=for-the-badge&logo=github&logoColor=white)](https://github.com/hembramnishant50-glitch/RepForge/releases/tag/v1.2.0)
[![Offline](https://img.shields.io/badge/OFFLINE-100%25_PRIVATE-000000?style=for-the-badge&logo=shieldsdotio&logoColor=white)](#privacy--offline-guarantee)
[![Widgets](https://img.shields.io/badge/WIDGETS-10_STYLES-000000?style=for-the-badge&logo=android&logoColor=white)](#home-screen-widgets)
[![Kotlin](https://img.shields.io/badge/KOTLIN-2.1.21-000000?style=for-the-badge&logo=kotlin&logoColor=white)](#tech-stack)
[![Tests](https://img.shields.io/badge/TESTS-32%2F32_PASSING-000000?style=for-the-badge&logo=junit5&logoColor=white)](#testing)
[![License: MIT](https://img.shields.io/badge/LICENSE-MIT-000000?style=for-the-badge&logo=opensourceinitiative&logoColor=white)](LICENSE)

<br />

**A brutalist, Neo-Swiss Black & White Android app built for one mission:**<br />
*Take your push-ups from your current max to 100 consecutive reps — 100% offline, zero ads, zero noise.*

<br />

<p>
  <a href="https://github.com/hembramnishant50-glitch/RepForge/releases/download/v1.2.0/RepForge-v1.2.0.apk"><strong>Download APK</strong></a> &nbsp;·&nbsp;
  <a href="#application-preview"><strong>Preview</strong></a> &nbsp;·&nbsp;
  <a href="#home-screen-widgets"><strong>Widgets (10)</strong></a> &nbsp;·&nbsp;
  <a href="#shareable-cards"><strong>Share Cards</strong></a> &nbsp;·&nbsp;
  <a href="#features"><strong>Features</strong></a> &nbsp;·&nbsp;
  <a href="#challenges"><strong>Challenges</strong></a> &nbsp;·&nbsp;
  <a href="#build--run"><strong>Build &amp; Run</strong></a>
</p>

<br />

| `100%` | `10` | `14` | `32 / 32` | `1.9 MB` |
| :---: | :---: | :---: | :---: | :---: |
| **Offline & Private** | **Home Widgets** | **Challenge Modes** | **Unit Tests Passing** | **R8 Release APK** |

</div>

---

## Application Preview

> [!NOTE]
> Every screenshot below was captured live on the **Pixel API 36 emulator (Android 16) in Airplane Mode** — check the airplane icon in the status bar.

### 01 · Forge — Training Plan, Recovery & Path Map

| Recovery & Form Card | Today's Sets & Mini Path | Complete Progression Chart | Full Winding Path Map |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/v2_01_forge_top.png" width="205" alt="Forge screen with Recovery Readiness, Form Library card, and Forge Plan" /> | <img src="docs/screenshots/v2_02_forge_today.png" width="205" alt="Forge Today Training card and mini path preview" /> | <img src="docs/screenshots/v2_07_full_path_chart.png" width="205" alt="Full path progression chart and achievements" /> | <img src="docs/screenshots/v2_08_full_path_map.png" width="205" alt="Full winding journey map grouped by phase" /> |
| `48h Load · Feel Check-In` | `Set Split · DO IT` | `Hatch Bars · ◆ Max Test` | `3 Phases · Tap to Start` |

### 02 · Form Library — Interactive Push-Up Blueprint

| Strict Form Blueprint | Fault vs. Strict Fix | 8 Push-Up Variations | Pre-Set Audit & Sensor |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/v2_03_form_strict.png" width="205" alt="Form Library Strict Form biomechanics blueprint" /> | <img src="docs/screenshots/v2_04_form_avoid.png" width="205" alt="Form Library Avoid faults and strict fix diagrams" /> | <img src="docs/screenshots/v2_05_form_variations.png" width="205" alt="Form Library 8 push-up variations guide" /> | <img src="docs/screenshots/v2_06_form_checklist.png" width="205" alt="Form Library 5-point checklist and proximity sensor diagram" /> |
| `Side / Top · 4 Phases` | `4 Common Breakdowns` | `Difficulty Pips · Practice` | `5-Point Audit · Diagram` |

### 03 · Arena & Active Workout

| Arena Hub | Modes & 30-Day Grid | Ink Fill Workout (1-Tap) |
| :---: | :---: | :---: |
| <img src="docs/screenshots/v2_09_arena_top.png" width="245" alt="Arena hub with 100-in-1-day split, daily challenge, and Weekend Boss" /> | <img src="docs/screenshots/v2_10_arena_modes.png" width="245" alt="Arena Deck, Pyramid, Weekly Route, Custom Templates, and 30-Day Challenge" /> | <img src="docs/screenshots/v2_11_workout_ink.png" width="245" alt="Active workout screen with rising ink fill progress curtain" /> |
| `Split · Daily · Boss` | `Templates · 30-Day Grid` | `Exact +1 · Ripple · BPM` |

### 04 · Progress, Personal Records Card & Athlete

| Volume Hero & Heatmap | Share Cards & Logbook | PR Share Card Preview | Athlete & Settings |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/v2_12_progress_top.png" width="205" alt="Progress screen with 7D/30D/90D/ALL hero banner, chart, and 12-week heatmap" /> | <img src="docs/screenshots/v2_13_progress_low.png" width="205" alt="Progress screen showing Personal Records Card, Monthly Boss Poster, Insights, and Logbook" /> | <img src="docs/screenshots/v2_14_pr_share_card.png" width="205" alt="Live Personal Records Share Card dialog" /> | <img src="docs/screenshots/v2_15_athlete.png" width="205" alt="Athlete profile screen with XP bar, stats strip, and settings" /> |
| `7D–ALL · Trends · Matrix` | `PR Card · Poster · Filter` | `All Real PRs · 1-Tap PNG` | `Level · Backup · 10 Widgets` |

---

## Home-Screen Widgets

RepForge ships with **10 borderless home-screen widgets** built around circular progress rings, circle day dots, rounded capsule bars, and clean typography — **zero inner squares** and **zero unsafe `<View>` tags** for full Android `RemoteViews` safety.

Open **`Athlete → Home screen widgets`** to preview every widget with your live push-up stats and pin any style with one tap (`requestPinAppWidget`).

| Gallery — Top Styles | Gallery — Quick Log & New Styles |
| :---: | :---: |
| <img src="docs/screenshots/v2_16_widgets_top.png" width="290" alt="RepForge Widgets Gallery showing Goal Ring, Minimal Dark, Weekly Pulse, and Today's Plan" /> | <img src="docs/screenshots/v2_17_widgets_new.png" width="290" alt="RepForge Widgets Gallery showing Quick Log, Best PR & Level, 30-Day Ring, and Recovery Readiness" /> |
| `Goal Ring · Dark · Weekly · Plan` | `Quick Log · Best PR · 30-Day · Recovery` |

| # | Widget | Size | Theme | What It Shows |
| :---: | :--- | :---: | :---: | :--- |
| 1 | **Goal Ring** | `2×2` | Light | Circular daily goal ring + floating circular `+` quick push-ups |
| 2 | **Minimal Dark** | `2×2` | Dark | High-contrast black streak counter + 7 circular day-activity dots |
| 3 | **Weekly Pulse** | `4×2` | Light | 7-day capsule bar chart + `STREAK • BEST • GOAL` footer |
| 4 | **Today's Plan** | `4×1` | Light | Circular `D#` progress ring + current set targets + `▶ START` pill |
| 5 | **Streak Hero** | `3×2` | Light | Big streak display + level badge + capsule goal bar + `+` button |
| 6 | **Compact Streak** | `2×1` | Light | Ultra-slim streak bar (`today/goal`) + circular `+` quick-start |
| 7 | **Quick Log (`+5 / +10`)** | `3×1` | Light | Logs **`+5`** or **`+10`** push-ups directly in the background |
| 8 | **Best PR & Level** *(New)* | `2×2` | Light | Personal best single-set PR, level/rank, and lifetime total reps |
| 9 | **30-Day Ring** *(New)* | `2×2` | Dark | High-contrast ring tracking `X / 30` challenge days completed |
| 10 | **Recovery Readiness** *(New)* | `4×1` | Light | Readiness ring (`0–100`), status, 48h rep load, and `GO` pill |

---

## Shareable Cards

Share your progress straight to friends using Android's native share sheet — rendered 100% locally via `Canvas → Bitmap → PNG` (`FileProvider`, zero network calls):

- **Personal Records Share Card (`1080×1560` PNG)** — Available from both **`PROGRESS`** and **`ATHLETE → Share personal records card`**. Displays your **Display Name**, **Level & Rank**, **Best Single Set PR**, **Lifetime Push-Ups**, **Current & Longest Streak**, **Best Day (reps + date)**, **Workouts & Consistency %**, **AMRAP 1m / 2m / 3m PRs**, **Best Deck Time**, **30-Day Challenge progress**, and **Badges Unlocked** — with a live in-app preview before sharing.
- **Monthly Boss Summary Poster (`1080×1350` PNG)** — Available from **`PROGRESS`**. Clean monochrome snapshot of your monthly volume, streak, best set, workouts, and rank.

---

## Navigation Layout

```text
┌────────────────────────────────────────────────────────────────────────────┐
│  [≡] FORGE  │  [🏆] ARENA  │   [ + ]   │  [◎] PROGRESS  │  [●] ATHLETE   │
└────────────────────────────────────────────────────────────────────────────┘
                                   ▲
                    Solid black sharp quick-start
                   (resumes saved session or starts)
```

---

## Features

| Area | Highlights |
| :--- | :--- |
| **Neo-Swiss Design System** | Pure `#FFFFFF` canvas, `#000000` ink, `2.dp` borders, hard `2.dp` offset shadows, `#F7F7F7` subtle fills, diagonal-hatch progress bars, and `0.dp` sharp corners inside the app. |
| **Push-Ups Only** | Zero clutter, zero unrelated exercises. `ExerciseCatalog.all` holds strictly `standard_pushup`, paired with an interactive educational **Form Library** (`STRICT`, `AVOID`, `VARIATIONS`, `CHECKLIST`). |
| **Adaptive Plan & Readiness** | Progressive **Road to 100** plan with rest days, biweekly Max Tests (**Days 14, 28, 42**), full-screen path chart/badges/map modal, and a **48h Recovery Readiness** card with check-in selector & muscle recovery estimate. |
| **Exact Rep Counting** | **`1 tap = +1 rep`** with Undo, one-shot `hasFinished` guard, `BackHandler` exit safety, Auto-Pause, Left-Handed layout, **Hold-to-Finish (`650ms`)**, **Rest Smart Auto-Adjust**, **Rest `LAST SET -1 / +1` edit**, calibrated **`TYPE_PROXIMITY`** sensor, **Tempo Pacer (`2s/1s`)**, **Audio Metronome (`40–100 BPM`)**, and **Offline TTS**. |
| **Builder & Form Tags** | **Custom Workout Builder** for reusable push-up templates, plus optional **Form Quality Tags** (`STRICT`, `CLEAN`, `GRIND`, `PARTIAL`) stored in history and CSV exports. |
| **Analytics & Logbook** | `7D / 30D / 90D / ALL` period hero banner, dual-mode **Volume / PR Curve** chart, **AMRAP PR curve**, tappable **12-Week Activity Matrix** (`[F]` freeze & `•` rest markers), horizontal **Lifetime Journey** milestones, and `ALL / PATH / QUICK` filterable expandable logbook with single-session delete. |
| **Gamification** | XP leveling (**ROOKIE → CENTURION → ASCENDANT → MYTHIC → IMMORTAL → APEX**), **24 earned badges** with 3D flip medals, and rest-day-protected streaks. |
| **Device Extras** | 12-hour **AM/PM** daily reminders, **Grease the Groove** micro-set pings (editable window + 1-tap `LOG +X`), **Weekly Sunday Report**, **10 borderless widgets**, **3 launcher shortcuts**, **JSON Backup Export/Import** with preview, **CSV Export**, and 14-day backup reminder. |

---

## Challenges

| Mode | How It Works |
| :--- | :--- |
| **100-in-1-Day Split** | Pick `50 / 100 / 150 / 200` and finish across micro-sets before midnight (live countdown ring) |
| **Daily Challenge** | 4 rotating formats (`Pyramid`, `Volume Sprint`, `Two-Set Burn`, `Steady Ladder`) with bonus XP |
| **Weekend Boss Gauntlet** | Unlocked **Saturday–Sunday only** for **`+200 XP`** and the **Weekend Boss** badge |
| **EMOM Timer** | Configurable `reps/min × rounds` with auto `60s` clock, chime, and TTS `"Go!"` |
| **AMRAP Countdown** | `1m / 2m / 3m` max-rep race with per-duration PRs and dedicated PR curve |
| **Death by Push-Ups** | Minute 1: `1`, Minute 2: `2`, Minute 3: `3`… survive until you miss the minute |
| **Bring Sally Up** | 3-minute offline tempo hold alternating **`DOWN • HOLD`** and **`UP • LOCKOUT`** cues |
| **Deck of Cards** | Shuffled `12`-card Quick or `52`-card Full deck (`2–14` reps, clean text-only — no suit symbols) |
| **Pyramid to Peak** | `1 → Peak → 1` ladder with auto-scaling `5s × reps` rest |
| **Weekly Volume Route** | Track total push-ups against a dynamic weekly volume goal |
| **30-Day Challenge** | Interactive 30-day grid scaling from your current max |
| **PR Ghost Mode** | Race your PB **or any saved past session** with live rep delta (`+2 AHEAD` / `-1 BEHIND`) |
| **Streak Revival** | Missed yesterday with `0` freezes? Hit a double-target comeback run to rescue your streak |
| **Seasonal 10K Club** | Long-horizon lifetime trackers for **`10K`**, **`25K`**, and **`100K`** push-ups |

---

## Privacy & Offline Guarantee

> [!IMPORTANT]
> RepForge contains **no `INTERNET` permission**, **no `ACCESS_NETWORK_STATE` permission**, **no accounts**, **no ads**, **no analytics**, and **no external servers**. Every rep, streak, chart, share card, and badge is calculated and stored locally on your device.

Verify directly from the merged release manifest:

```bash
grep -E "<uses-permission" \
  app/build/intermediates/merged_manifests/release/processReleaseManifest/AndroidManifest.xml
```

---

## Pure B&W Motion System

- **Rep Impact Ripple** — expanding circle radiating from your exact `(x, y)` tap point
- **Ink Fill Progress Curtain** — solid black fills upward `0% → 100%`, inverting text at the waterline
- **Breathing Pacer Circle** — pulsing concentric ring for Tempo, Sally Up, and Rest
- **Mechanical Digit Drum** — per-digit vertical split-flap roll on every rep
- **Screen-Edge Heartbeat Pulse** — frame pulse during the final 5s of AMRAP, EMOM, and Death by Push-Ups
- **Card Slide-Off Physics** — cleared Deck cards slide off cleanly as the next card scales up
- **Heatmap Wave Reveal** — left-to-right cascade on Progress
- **Badge Stamp Slam**, **Odometer Roll**, **XP Sweep + Level-Up Flip**, **Monochrome Particle Burst**, **3D Flip Badge Medals**, and **Live Mid-Workout Unlock Toast**

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language** | ![Kotlin](https://img.shields.io/badge/Kotlin_2.1.21-000000?style=flat-square&logo=kotlin&logoColor=white) |
| **UI & Motion** | ![Compose](https://img.shields.io/badge/Jetpack_Compose_BOM_2025.12-000000?style=flat-square&logo=jetpackcompose&logoColor=white) · Material 3 · Sharp `0.dp` `Shapes` + `SwissPanel` |
| **Architecture** | MVVM · Unidirectional `StateFlow` · Manual DI (`AppContainer`) |
| **Navigation** | Navigation Compose `2.9.6` |
| **Persistence** | ![Room](https://img.shields.io/badge/Room_2.7.2-000000?style=flat-square&logo=sqlite&logoColor=white) (schema `v2` + `MIGRATION_1_2`) · DataStore `1.1.7` |
| **Async** | Kotlin Coroutines & Flow `1.10.2` |
| **Backup & Share** | Gson `2.13.2` · CSV export · SAF · Offline PNG `FileProvider` share sheet |
| **Hardware & OS** | `Sensor.TYPE_PROXIMITY` · Offline `TextToSpeech` · `ToneGenerator` · `AlarmManager` · 10 `RemoteViews` AppWidgets · App Shortcuts |
| **Build & CI** | GitHub Actions (`android.yml`) · Gradle `8.13` · AGP `8.13.2` · KSP `2.1.21-2.0.2` · R8 (`1.9 MB` APK) · Min SDK `26` · Target SDK `36` |

---

## Project Structure

```text
RepForge/
├── .github/workflows/android.yml    # CI: unit tests, debug build & zero-INTERNET check
├── LICENSE                          # MIT License
├── TERMS.md                         # Terms and Conditions & fitness disclaimer
├── CONTRIBUTING.md                  # Fork, build, edit & PR guide
├── AGENTS.md                        # Quick-reference guide for AI agents & contributors
├── docs/
│   ├── PLANNING.md                  # Product spec & design decisions
│   ├── ARCHITECTURE.md              # Package map, data invariants & edit recipes
│   ├── MINDMAPS.md                  # Mermaid mindmaps, nav graph & state machines
│   ├── assets/banner.svg            # Monochrome hero banner
│   └── screenshots/                 # Live Pixel API 36 Airplane-Mode captures
└── app/
    ├── schemas/                     # Exported Room database schemas (v1, v2)
    └── src/
        ├── main/java/com/repforge/app/
        │   ├── di/                  # AppContainer (manual DI)
        │   ├── domain/              # Push-up catalog, models & pure Kotlin engines
        │   ├── data/                # Room v2, DataStore, JSON/CSV backup & repository
        │   ├── sensor/              # ProximityRepSensor, OfflineVoiceCoach & FeedbackHelper
        │   ├── reminders/           # Daily reminder, Grease the Groove & Weekly Report
        │   ├── share/               # RecordsPosterGenerator & MonthlyPosterGenerator (PNG)
        │   ├── widget/              # 10 borderless AppWidgetProviders + WidgetGraphicRenderer
        │   └── ui/
        │       ├── theme/           # Pure B&W tokens, typography & SharpShapes (0dp)
        │       ├── components/      # SwissPanel, SharpCard, HatchBar, PR Share Dialog, Charts & Motion
        │       ├── state/           # RepForgeViewModel & MainUiState
        │       ├── navigation/      # Bottom nav bar (FORGE | ARENA | [+] | PROGRESS | ATHLETE)
        │       └── screens/         # Splash, Onboarding, Forge, FormLibrary, FullPath, Arena, Progress, Athlete, Widgets, Workout
        └── test/java/com/repforge/app/
```

---

## Build & Run

```bash
# Run all unit tests (32/32)
./gradlew testDebugUnitTest

# Full Android Lint audit (0 errors)
./gradlew lintDebug

# Build debug APK
./gradlew assembleDebug

# Build R8-minified release APK (run sequentially after assembleDebug)
./gradlew assembleRelease

# Install onto a connected device or emulator
adb install -r app/build/outputs/apk/release/app-release.apk
```

---

## Testing

All core business engines and card formatters are pure, Android-free, and covered by unit tests:

| Test Suite | Tests | Coverage |
| :--- | :---: | :--- |
| `ChallengesAndRecoveryTest` | **8** | 48h Recovery Readiness, Pyramid symmetry, Deck builder, Sally Up timeline, Weekend Boss XP, ranks & badges, Streak Revival, Smart Rest |
| `PlanProgressionEngineTest` | **7** | Zero-rep beginner start, starting levels, biweekly max tests, progression, **15% easing after 2 misses**, recalibration, difficulty scaling |
| `StreakEngineTest` | **5** | Rest-day preservation, freeze spending & transparency sets, reset when empty, earning +1 freeze every 7 days (cap 3), today guard |
| `RepCounterTest` | **5** | Exact `1 tap = +1 rep`, undo floor at `0`, optional debounce, `ProximityRepDetector` dwell & cooldown |
| `XpAndBackupTest` | **5** | Push-up-only catalog invariant, XP curve/ranks/badges, JSON backup round-trip, partial JSON null-safety, summary & CSV export |
| `RecordsCardDataTest` | **2** | Deck time formatting (`—` vs `MM:SS`), Personal Records share caption omitting zero optional metrics |

---

## Documentation Hub

| Document | Best For |
| :--- | :--- |
| [![Terms](https://img.shields.io/badge/-TERMS.md-000000?style=flat-square&logo=readme&logoColor=white)](TERMS.md) | Terms and Conditions, privacy note & fitness disclaimer |
| [![Contributing](https://img.shields.io/badge/-CONTRIBUTING.md-000000?style=flat-square&logo=github&logoColor=white)](CONTRIBUTING.md) | Forking, editing, testing, and submitting PRs |
| [![Agents](https://img.shields.io/badge/-AGENTS.md-000000?style=flat-square&logo=markdown&logoColor=white)](AGENTS.md) | AI coding assistants editing or extending RepForge safely |
| [![Planning](https://img.shields.io/badge/-PLANNING.md-000000?style=flat-square&logo=notion&logoColor=white)](docs/PLANNING.md) | Product vision, screen spec, and design decisions |
| [![Architecture](https://img.shields.io/badge/-ARCHITECTURE.md-000000?style=flat-square&logo=diagramsdotnet&logoColor=white)](docs/ARCHITECTURE.md) | Package layout, state invariants, and edit recipes |
| [![Mindmaps](https://img.shields.io/badge/-MINDMAPS.md-000000?style=flat-square&logo=mermaid&logoColor=white)](docs/MINDMAPS.md) | Mermaid mindmaps, navigation graph, and state machines |

---

## License & Open Source

**RepForge is free for everyone and open source under the [MIT License](LICENSE).** See [TERMS.md](TERMS.md) for the Terms and Conditions and fitness disclaimer.

Zero cost, zero ads, zero tracking, zero locked features. Fork, edit, customize, and contribute via [CONTRIBUTING.md](CONTRIBUTING.md).

---

<div align="center">

**REPFORGE** · Built for consistency. Zero noise. 100% offline & open source.

</div>
