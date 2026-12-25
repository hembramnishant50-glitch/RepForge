<div align="center">

# REPFORGE

**A Minimal, Brutalist Black & White 100 Push-Ups Challenge App for Android**

100% Offline · Pure Push-Ups Only · Sharp Zero-Radius Editorial UI

![Offline](https://img.shields.io/badge/OFFLINE-100%25%20NO%20INTERNET%20PERMISSION-000000?style=for-the-badge)
![Kotlin](https://img.shields.io/badge/KOTLIN-2.1.21-000000?style=for-the-badge)
![Compose](https://img.shields.io/badge/JETPACK%20COMPOSE-MATERIAL%203-000000?style=for-the-badge)
![Min SDK](https://img.shields.io/badge/MIN%20SDK-26-000000?style=for-the-badge)
![Target SDK](https://img.shields.io/badge/TARGET%20SDK-36-000000?style=for-the-badge)

</div>

---

## Application Preview

> All screenshots captured live on **Pixel API 36 Emulator in Airplane Mode**.

| Splash | Safety Notice | Max Push-Ups Setup | Plan Preview |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/bw_01_safety.png" width="210" alt="Splash"/> | <img src="docs/screenshots/bw_01b_safety.png" width="210" alt="Safety Notice"/> | <img src="docs/screenshots/bw_02_baseline.png" width="210" alt="Max Push-Ups"/> | <img src="docs/screenshots/bw_03_preview.png" width="210" alt="Plan Preview"/> |

| My Plan & Path Map | Today's Sets | Active Workout (1-Tap) | Session Summary |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/bw_04_myplan.png" width="210" alt="My Plan"/> | <img src="docs/screenshots/bw_05_myplan_today.png" width="210" alt="Today Card"/> | <img src="docs/screenshots/bw_06b_workout_3.png" width="210" alt="Workout"/> | <img src="docs/screenshots/bw_06c_summary.png" width="210" alt="Summary"/> |

| Challenges | Practice & Stats | 12-Week Heatmap | Profile & Settings |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/bw_07_challenges.png" width="210" alt="Challenges"/> | <img src="docs/screenshots/bw_08_practice.png" width="210" alt="Practice"/> | <img src="docs/screenshots/bw_08b_practice_heatmap.png" width="210" alt="Heatmap"/> | <img src="docs/screenshots/bw_09_profile.png" width="210" alt="Profile"/> |

---

## Highlights

- **Pure Push-Up Challenge Only**: Zero other exercises. One focused movement: strict bodyweight push-ups, from your current max to 100.
- **Brutalist Black & White UI**: `#FFFFFF` background, `#000000` ink & crisp `1.2dp` borders, **`0.dp` sharp corners everywhere**, bold uppercase condensed hierarchy, flat black bars, square heatmap cells, and bottom nav with a solid black square **`+`** quick-start button.
- **100% Offline & Private**: Zero `INTERNET` or `ACCESS_NETWORK_STATE` permission (verified in merged manifest). No accounts, ads, trackers, or fake social data.
- **Adaptive 42-Day Path**:
  - Dashed zig-zag `YOUR PATH` map with `TODAY` node and biweekly Max Tests (Days 14, 28, 42).
  - Scales harder on success, **eases 15% after 2 consecutive misses**.
  - Offline **Path coach** with live `Easier` / `Rebalance` / `Harder` adjustments.
- **Frictionless Counting**:
  - Giant sharp tap zone (**1 tap = exact +1 rep**), haptic + offline `ToneGenerator` sound, and instant **Undo**.
  - Optional hands-free **`TYPE_PROXIMITY`** sensor counting (`FAR → NEAR → FAR` debounced FSM) with tap fallback.
  - Rest timer (`+15 sec` / `Skip Rest`), pause, finish early, keep screen on, and **mid-workout session restore**.
- **Challenges & Stats**:
  - Daily Push-Up Challenge, Weekly Volume Route, 30-Day Push-Up Grid, Beat-Your-Best Ghost Mode, Max Test.
  - `Day / Week / Month / Year` stats, 12-week square heatmap, flat black progression bar chart, dynamic `UP / TRY / NOTE` insights, Fitness Journey milestones, kcal estimate, and workout history.
  - Streaks with rest-day protection & limited freeze tokens (max 3), XP ranks (`ROOKIE → CENTURION`), and 13 unlockable badges.
- **Extras**: Offline daily reminders (`AlarmManager` + `BootReceiver`), sharp B&W Home Screen streak widget, JSON backup Export/Import via Storage Access Framework.

---

## Documentation for Developers & AI Agents

| File | Description |
| :--- | :--- |
| [`AGENTS.md`](AGENTS.md) | Concise quick-reference guide, commands, and invariants |
| [`docs/PLANNING.md`](docs/PLANNING.md) | Full product spec and design decisions |
| [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) | Package map, Room/DataStore schema, state machines, edit recipes |
| [`docs/MINDMAPS.md`](docs/MINDMAPS.md) | Mermaid mindmaps & flow diagrams |

---

## Build & Test

### Android Studio
1. Open **Android Studio** → **Open** → select `RepForge/`.
2. Wait for Gradle Sync (`compileSdk = 36`, `minSdk = 26`).
3. Click **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

### Command Line
```bash
./gradlew testDebugUnitTest   # Run all 20 unit tests
./gradlew assembleDebug       # app/build/outputs/apk/debug/app-debug.apk
./gradlew assembleRelease     # R8-minified release APK
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### Verify Zero Network Permissions
```bash
grep -i "internet\|network_state" \
  app/build/intermediates/merged_manifest/debug/processDebugMainManifest/AndroidManifest.xml
```

### Unit Tests (`20/20 passing`)
- `PlanProgressionEngineTest` (7): zero-rep beginner, level mapping, biweekly max tests, progression, 2-miss 15% easing, max test recalibration, offline coach scaling.
- `StreakEngineTest` (5): rest-day preservation, freeze token consumption, reset on empty freezes, 7-day freeze earning cap, today-in-progress guard.
- `RepCounterTest` (5): exact `1 tap = 1 rep`, undo floor at 0, debounce, proximity FSM dwell & cooldown filtering.
- `XpAndBackupTest` (3): push-up-only catalog check, XP ranks & badge rules, JSON backup round-trip & validation.
