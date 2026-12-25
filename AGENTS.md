# AGENTS.md — RepForge AI Assistant Quick Guide

**RepForge** is a **100% offline, push-up-challenge-only** Android app with a **brutalist Black & White, 0dp sharp-corner** UI (Kotlin, Jetpack Compose, Material 3, MVVM, Room, DataStore).

## Essential Commands
```bash
./gradlew testDebugUnitTest   # Run all 22 unit tests
./gradlew assembleDebug       # Build debug APK (~20 MB)
./gradlew assembleRelease     # Build R8-minified release APK (~1.7 MB)
adb install -r app/build/outputs/apk/release/app-release.apk
```

## Non-Negotiable Invariants
1. **100% Offline**: Never add `INTERNET`, `ACCESS_NETWORK_STATE`, ads, analytics, or network libs.
2. **Push-Ups Only**: `ExerciseCatalog.all` contains ONLY `standard_pushup`. Do not add unrelated exercises.
3. **Pure B&W Sharp UI**: `#FFFFFF` background, `#000000` ink/borders, `0.dp` corner radius inside the app (`SharpShapes`, `SharpToggle`).
4. **Borderless Widgets (Zero Inner Squares)**: Home-screen widgets (`widget/*`) use borderless `24dp` canvases, circles, rings, and rounded capsules — never add square borders or boxed tiles inside widgets.
5. **Simple Launcher Icon**: Centered black push-up figure on pure white background with no outer square.
6. **Exact Rep Counting**: 1 tap on the workout zone adds **exact +1 rep** via `RepCounter.tap()`.
7. **Rest Days & Freezes**: Always replay full workout history with `StreakEngine.INITIAL_FREEZE_TOKENS` to avoid double-spending freeze tokens; keep max-3 token cap.
8. **Zero Fake Data**: Every stat, chart, insight, and heatmap cell comes strictly from Room/DataStore.

## Key Files
- Screens: `MyPlanScreen.kt`, `ChallengesScreen.kt`, `PracticeScreen.kt`, `ProfileScreen.kt`, `WidgetsScreen.kt`, `WorkoutScreen.kt`, `OnboardingScreen.kt`, `SplashScreen.kt`
- Theme/Design: `ui/theme/{Color,Type,Theme}.kt`, `ui/components/{CommonComponents,Charts,ExerciseGraphics}.kt`
- Engines: `domain/engine/{RepCounter,PlanProgressionEngine,StreakEngine,XpEngine,AnalyticsEngine}.kt`
- Sensors/Audio: `sensor/{ProximityRepSensor,OfflineVoiceCoach,FeedbackHelper}.kt`
- Widgets: `widget/{RepForgeWidgetProvider,WidgetGraphicRenderer}.kt` + `res/layout/widget_repforge*.xml` (6 providers: Goal Ring, Minimal Dark, Weekly Pulse, Today's Plan, Streak Hero, Compact Streak)
- Backup/CI: `data/backup/BackupManager.kt` (JSON + CSV), `.github/workflows/android.yml`
- More docs: [`docs/PLANNING.md`](docs/PLANNING.md), [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md), [`docs/MINDMAPS.md`](docs/MINDMAPS.md)
