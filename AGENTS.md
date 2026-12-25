# AGENTS.md — RepForge AI Assistant Quick Guide

**RepForge** is a **100% offline, push-up-challenge-only** Android app with a **brutalist Black & White, 0dp sharp-corner** UI (Kotlin, Jetpack Compose, Material 3, MVVM, Room, DataStore).

## Essential Commands
```bash
./gradlew testDebugUnitTest   # Run all 20 unit tests
./gradlew assembleDebug       # Build debug APK
./gradlew assembleRelease     # Build minified release APK
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Non-Negotiable Invariants
1. **100% Offline**: Never add `INTERNET`, `ACCESS_NETWORK_STATE`, ads, analytics, or network libs.
2. **Push-Ups Only**: `ExerciseCatalog.all` contains ONLY `standard_pushup`. Do not add unrelated exercises.
3. **Pure B&W Sharp UI**: `#FFFFFF` background, `#000000` ink/borders, `0.dp` corner radius on all cards, buttons, bars, inputs, and tiles.
4. **Exact Rep Counting**: 1 tap on the workout zone adds **exact +1 rep** via `RepCounter.tap()`.
5. **Rest Days & Freezes**: Preserve rest-day bridge logic and max-3 freeze token cap in `StreakEngine`.
6. **Zero Fake Data**: Every stat, chart, insight, and heatmap cell comes strictly from Room/DataStore.

## Key Files
- Screens: `MyPlanScreen.kt`, `ChallengesScreen.kt`, `PracticeScreen.kt`, `ProfileScreen.kt`, `WorkoutScreen.kt`, `OnboardingScreen.kt`, `SplashScreen.kt`
- Theme/Design: `ui/theme/{Color,Type,Theme}.kt`, `ui/components/{CommonComponents,Charts,ExerciseGraphics}.kt`
- Engines: `domain/engine/{RepCounter,PlanProgressionEngine,StreakEngine,XpEngine,AnalyticsEngine}.kt`
- More docs: [`docs/PLANNING.md`](docs/PLANNING.md), [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md), [`docs/MINDMAPS.md`](docs/MINDMAPS.md)
