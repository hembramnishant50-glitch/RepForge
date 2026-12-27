# AGENTS.md — RepForge AI Assistant Quick Guide

**RepForge** (`v1.2.0`, `versionCode = 7`) is a **100% offline, push-up-challenge-only, MIT-licensed open-source** Android app with a **Neo-Swiss brutalist Black & White, `0.dp` sharp-corner** UI (Kotlin `2.1.21`, Jetpack Compose, Material 3, MVVM, Room `v2`, DataStore).

## Essential Commands
```bash
./gradlew testDebugUnitTest   # Run all 32 unit tests (6 suites)
./gradlew lintDebug           # Full Android Lint audit (must stay 0 errors)
./gradlew assembleDebug       # Build debug APK (~22 MB)
./gradlew assembleRelease     # Build R8-minified release APK (~1.9 MB)
adb install -r app/build/outputs/apk/release/app-release.apk
```

> **Note:** Run `assembleDebug` and `assembleRelease` sequentially (not in the same Gradle invocation) to avoid a parallel KSP Room schema write race on `app/schemas/.../2.json`.

## Non-Negotiable Invariants
1. **100% Offline**: Never add `INTERNET`, `ACCESS_NETWORK_STATE`, ads, analytics, or network libs.
2. **Push-Ups Only**: `ExerciseCatalog.all` contains ONLY `standard_pushup`. Do not add unrelated exercises.
3. **Pure B&W Sharp UI**: `#FFFFFF` background, `#000000` ink/borders, `0.dp` corner radius inside the app (`SharpShapes`, `SharpToggle`). No rainbow confetti or card suit symbols (`♠ ♥ ♦ ♣`).
4. **Borderless Widgets & RemoteViews Safety**: Home-screen widgets (`widget/*`) use borderless `24dp` canvases, circles, rings, and rounded capsules — **zero inner squares**. Never use raw `<View>` tags inside `widget_*.xml` (use `<ImageView>` dividers so Android `RemoteViews` never throws `InflateException`).
5. **Simple Launcher Icon**: Centered black push-up figure on pure white background with no outer square.
6. **Exact Rep Counting**: 1 tap on the workout zone adds **exact +1 rep** via `RepCounter.tap()`. Keep `hasFinished` one-shot guard and `BackHandler` in `WorkoutScreen.kt`.
7. **Rest Days & Freeze Consistency**: Always replay full workout history with `(StreakEngine.INITIAL_FREEZE_TOKENS + prefs.bonusFreezeTokens).coerceAtMost(StreakEngine.MAX_FREEZE_TOKENS)` across repository, `deleteSession()`, `RecoveryEngine`, and `RepForgeWidgetProvider`.
8. **Zero Fake Data & Non-Destructive Room Migrations**: Every stat, chart, heatmap cell, and insight comes strictly from Room/DataStore. Always write explicit `Migration` objects when bumping `RepForgeDatabase` version (currently `v2` via `MIGRATION_1_2`).
9. **Earned Badges Only**: Gate completion badges on actual completion (e.g., `DECK_COMPLETE` requires clearing the full deck; `SALLY_SURVIVOR` requires `durationSeconds >= 170`).

## Key Files
- **Screens (`ui/screens/`):** `SplashScreen.kt`, `OnboardingScreen.kt`, `MyPlanScreen.kt` (FORGE: Recovery Readiness + muscle estimate, Form Library card, mini path, Today sets; no Path coach), `FormLibraryModal.kt` (4 tabs: Strict, Avoid, Variations, Checklist), `FullPathModal.kt` (4 tabs: All, Chart, Badges, Full Map), `ChallengesScreen.kt` (ARENA: Daily, Route, 30-Day, 100-Split, EMOM, AMRAP, Death By, Sally Up, Deck, Pyramid, Weekend Boss, Streak Revival, Custom Templates, Seasonal 10K Club, Ghost Mode), `PracticeScreen.kt` (PROGRESS: 7D–ALL hero, Volume/PR Curve, heatmap, PR Share Card, Monthly PNG share, filterable history w/ quality tags & PR/BOSS stamps), `ProfileScreen.kt` (ATHLETE: GTG, Metronome BPM, Warm-Up, Left-Handed, Hold-to-Finish, Weekly Report, PR Share Card shortcut, 3D Flip Badges, Sensor Calibration, Backup; no Freeze Shop), `WidgetsScreen.kt` (10 live previews), `WorkoutScreen.kt`
- **Theme & Components:** `ui/theme/{Color,Type,Theme}.kt`, `ui/components/{CommonComponents,Charts,ExerciseGraphics,MotionComponents,UnlockAnimations,RecordsShareCardDialog}.kt`
- **Engines (`domain/engine/`):** `RepCounter.kt`, `PlanProgressionEngine.kt`, `StreakEngine.kt`, `RecoveryEngine.kt`, `SmartRestEngine.kt`, `XpEngine.kt`, `AnalyticsEngine.kt`
- **Data (`data/`):** `local/{Entities,Daos,RepForgeDatabase}.kt` (schema `v2`), `prefs/UserPreferences.kt`, `backup/BackupManager.kt` (JSON schema `v2` + CSV w/ `quality`), `repository/RepForgeRepository.kt`
- **Sensors / Audio:** `sensor/{ProximityRepSensor,OfflineVoiceCoach,FeedbackHelper}.kt`
- **Reminders / Sharing:** `reminders/{NotificationHelper,ReminderScheduler,Receivers,GreaseTheGroove,WeeklyReport}.kt`, `share/{MonthlyPosterGenerator,RecordsPosterGenerator}.kt` (`FileProvider` + `res/xml/file_paths.xml`)
- **Widgets (`widget/`):** `RepForgeWidgetProvider.kt` (10 providers incl. background `+5/+10` `RepForgeQuickLogWidgetProvider` + `QuickLogWidgetReceiver`, `RepForgePrWidgetProvider`, `RepForgeChallenge30WidgetProvider`, `RepForgeRecoveryWidgetProvider`), `WidgetGraphicRenderer.kt`, `res/layout/widget_repforge*.xml`
- **CI / Open Source:** `.github/workflows/android.yml`, `LICENSE` (MIT), `CONTRIBUTING.md`, [`README.md`](README.md)
- **More Docs:** [`docs/PLANNING.md`](docs/PLANNING.md), [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md), [`docs/MINDMAPS.md`](docs/MINDMAPS.md)
