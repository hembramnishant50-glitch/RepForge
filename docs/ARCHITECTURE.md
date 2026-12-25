# RepForge — Architecture & AI Handover Guide (Pure Push-Up B&W Edition)

## Stack & Invariants
- **Package**: `com.repforge.app` (debug suffix `.debug`) | **Min SDK**: 26 | **Target/Compile SDK**: 36
- **UI**: Pure `#FFFFFF` background, `#000000` ink & borders, **`0.dp` sharp corners** (`SharpShapes` in `Theme.kt`)
- **Offline**: Zero `INTERNET` or `ACCESS_NETWORK_STATE` permission anywhere
- **Scope**: Strictly **1 exercise** (`ExerciseCatalog.standardPushUp`) — zero other moves

## Package Map
```text
app/src/main/java/com/repforge/app/
├── RepForgeApp.kt & MainActivity.kt
├── di/AppContainer.kt              # Manual DI: Database, UserPreferences, Repository, FeedbackHelper
├── domain/
│   ├── model/                      # Models.kt, ExerciseCatalog.kt (push-up only), ChallengeCatalog.kt
│   └── engine/                     # RepCounter.kt, PlanProgressionEngine.kt, StreakEngine.kt, XpEngine.kt, AnalyticsEngine.kt
├── data/
│   ├── local/                      # Entities.kt, Daos.kt, RepForgeDatabase.kt (Room v1)
│   ├── prefs/UserPreferences.kt    # DataStore + InProgressSession JSON restore
│   ├── backup/BackupManager.kt     # Gson RepForgeBackup encoder/decoder (schema v1)
│   └── repository/RepForgeRepository.kt
├── sensor/                         # ProximityRepSensor.kt, FeedbackHelper.kt
├── reminders/                      # NotificationHelper.kt, ReminderScheduler.kt, Receivers.kt
├── widget/RepForgeWidgetProvider.kt# Pure B&W sharp RemoteViews widget
└── ui/
    ├── theme/                      # Color.kt, Type.kt, Theme.kt (pure B&W, 0dp SharpShapes)
    ├── components/                 # CommonComponents.kt, Charts.kt, ExerciseGraphics.kt
    ├── state/RepForgeViewModel.kt  # Single AndroidViewModel -> MainUiState
    ├── navigation/RepForgeAppRoot.kt # MY PLAN | CHALLENGES | [+] | PRACTICE | PROFILE
    └── screens/                    # Splash, Onboarding, MyPlan, Challenges, Practice, Profile, Workout
```

## Key Extension Recipes
- **Tune adaptive path scaling**: `PlanProgressionEngine.kt` (`generatePlan`, `evaluateWorkout`, `adjustRemainingDays`) + `PlanProgressionEngineTest.kt`.
- **Add a badge**: `BadgeId` (`Models.kt`) + `XpEngine.evaluateUnlockedBadges()` + `XpAndBackupTest.kt`.
- **Add a journey milestone**: `ChallengeCatalog.journeyMilestones`.
- **Modify Path coach replies**: `MyPlanScreen.kt` (offline deterministic Q&A + `adjustPlanDifficulty()`).
- **Backup schema updates**: Bump `RepForgeBackup.CURRENT_SCHEMA_VERSION` in `BackupManager.kt`.
