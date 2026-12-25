package com.repforge.app.domain.model

enum class ExerciseCategory(val label: String) {
    PUSH_UP("Push-Ups")
}

enum class MuscleGroup(val label: String) {
    CHEST("Chest"),
    TRICEPS("Triceps"),
    SHOULDERS("Shoulders"),
    CORE("Core")
}

enum class ExerciseMeasureType {
    REPS
}

enum class FitnessGoal(val label: String, val subtitle: String) {
    ROAD_TO_100("100 Push-Ups", "Build from your current max to 100 consecutive reps")
}

enum class FormQuality(val label: String) {
    STRICT("STRICT"),
    CLEAN("CLEAN"),
    GRIND("GRIND"),
    PARTIAL("PARTIAL")
}

enum class WorkoutMode {
    ROAD_TO_100,
    QUICK_PUSHUP,
    DAILY_CHALLENGE,
    WEEKLY_ROUTE,
    CHALLENGE_30_DAY,
    GHOST_MODE,
    MAX_TEST,
    EMOM,
    AMRAP,
    DEATH_BY_PUSHUPS,
    BRING_SALLY_UP,
    DECK_OF_CARDS,
    PYRAMID,
    WEEKEND_BOSS,
    STREAK_REVIVAL,
    CUSTOM_TEMPLATE
}

enum class AdaptationOutcome {
    PROGRESSED,
    EASED,
    MAINTAINED,
    MAX_TEST_UPDATED,
    NONE
}

enum class BadgeId(
    val title: String,
    val description: String,
    val requirementLabel: String
) {
    FIRST_FORGE("First Set", "Complete your first push-up session", "1 workout"),
    REPS_50("Warm Up", "Log 50 lifetime push-ups", "50 reps"),
    REPS_100("100 Club", "Log 100 lifetime push-ups", "100 reps"),
    REPS_500("Iron Chest", "Log 500 lifetime push-ups", "500 reps"),
    REPS_1000("1K Forged", "Log 1,000 lifetime push-ups", "1,000 reps"),
    REPS_5000("5K Legend", "Log 5,000 lifetime push-ups", "5,000 reps"),
    REPS_10000("10K Club", "Log 10,000 lifetime push-ups", "10,000 reps"),
    REPS_25000("25K Vanguard", "Log 25,000 lifetime push-ups", "25,000 reps"),
    REPS_100000("100K Immortal", "Log 100,000 lifetime push-ups", "100,000 reps"),
    STREAK_3("3-Day Spark", "Train 3 days in a row", "3-day streak"),
    STREAK_7("Week of Iron", "Reach a 7-day streak", "7-day streak"),
    STREAK_30("Unstoppable", "Reach a 30-day streak", "30-day streak"),
    CENTURY_SET("Century", "Hit 100 push-ups in one session", "100 in 1 session"),
    GHOST_HUNTER("Ghost Beater", "Beat your personal best in Ghost Mode", "Win Ghost Mode"),
    MAX_TEST_CHAMP("Max Tested", "Complete a biweekly max test", "1 max test"),
    DAY_30_FINISHER("30-Day Done", "Finish the 30-day push-up challenge", "30/30 days"),
    WEEKEND_WARRIOR("Weekend Boss", "Conquer the Weekend Boss Gauntlet", "Sat–Sun boss"),
    EMOM_FINISHER("Clockwork", "Complete an EMOM session", "1 EMOM workout"),
    AMRAP_BEAST("Beat the Clock", "Complete an AMRAP countdown", "1 AMRAP run"),
    DEATH_BY_5("Death Defier", "Survive Round 5+ in Death by Push-Ups", "Round 5+"),
    DECK_CLEAR("Deck Cleared", "Finish a Deck of Cards workout", "1 deck"),
    SALLY_SURVIVOR("Sally Survivor", "Finish Bring Sally Up tempo hold", "1 Sally run"),
    PYRAMID_CLIMBER("Apex Climber", "Finish a Pyramid to Peak workout", "1 pyramid"),
    REDEMPTION_HERO("Phoenix Streak", "Save your streak with a Redemption Set", "1 revival")
}

data class Exercise(
    val id: String,
    val name: String,
    val shortName: String,
    val category: ExerciseCategory = ExerciseCategory.PUSH_UP,
    val measureType: ExerciseMeasureType = ExerciseMeasureType.REPS,
    val difficulty: Int,
    val requiredLevel: Int = 1,
    val primaryMuscles: List<MuscleGroup>,
    val secondaryMuscles: List<MuscleGroup>,
    val description: String,
    val steps: List<String>,
    val commonMistakes: List<String>,
    val defaultSetTarget: Int,
    val defaultSets: Int,
    val defaultRestSeconds: Int,
    val xpPerUnit: Int
)

data class OnboardingAssessment(
    val maxPushUps: Int = 10,
    val daysPerWeek: Int = 4,
    val reminderEnabled: Boolean = true,
    val reminderHour: Int = 19,
    val reminderMinute: Int = 0
)

data class PlannedSet(
    val exerciseId: String = "standard_pushup",
    val target: Int,
    val restSeconds: Int
)

data class ActiveWorkoutPlan(
    val title: String,
    val subtitle: String,
    val mode: WorkoutMode,
    val planDayNumber: Int? = null,
    val challengeId: String? = null,
    val challengeDayNumber: Int? = null,
    val isMaxTest: Boolean = false,
    val ghostTargetReps: Int = 0,
    val ghostTargetSeconds: Int = 0,
    val intervalSeconds: Int = 60,     // EMOM / Death By minute length
    val countdownSeconds: Int = 0,     // AMRAP / Sally total duration
    val deckCardCount: Int = 0,        // Deck of Cards mode
    val sets: List<PlannedSet>
)

data class CompletedSetSnapshot(
    val setIndex: Int,
    val exerciseId: String = "standard_pushup",
    val target: Int,
    val completed: Int,
    val durationSeconds: Int
)

data class WorkoutSummary(
    val sessionId: Long,
    val title: String,
    val mode: WorkoutMode,
    val totalReps: Int,
    val durationSeconds: Int,
    val xpEarned: Int,
    val xpBefore: Int = 0,
    val xpAfter: Int = 0,
    val oldLevel: Int = 1,
    val newLevel: Int,
    val leveledUp: Boolean,
    val newRecords: List<String>,
    val newlyUnlockedBadges: List<BadgeId>,
    val streakAfter: Int,
    val isFirstSetToday: Boolean = false,
    val adaptationOutcome: AdaptationOutcome,
    val adaptationNote: String?,
    val ghostWon: Boolean? = null,
    val streakRevived: Boolean = false
)

data class InProgressSession(
    val planTitle: String,
    val planSubtitle: String,
    val mode: WorkoutMode,
    val planDayNumber: Int? = null,
    val challengeId: String? = null,
    val challengeDayNumber: Int? = null,
    val isMaxTest: Boolean = false,
    val ghostTargetReps: Int = 0,
    val ghostTargetSeconds: Int = 0,
    val intervalSeconds: Int = 60,
    val countdownSeconds: Int = 0,
    val deckCardCount: Int = 0,
    val sets: List<PlannedSet> = emptyList(),
    val currentSetIndex: Int = 0,
    val currentSetCount: Int = 0,
    val elapsedSeconds: Int = 0,
    val restRemainingSeconds: Int = 0,
    val isResting: Boolean = false,
    val isPaused: Boolean = false,
    val completedSets: List<CompletedSetSnapshot> = emptyList(),
    val startedAtMillis: Long = System.currentTimeMillis()
)

data class DailyChallengeSpec(
    val dateEpochDay: Long,
    val title: String,
    val description: String,
    val sets: List<PlannedSet>,
    val bonusXp: Int
) {
    val totalReps: Int get() = sets.sumOf { it.target }
}

data class WeeklyRouteSpec(
    val title: String,
    val description: String,
    val targetReps: Int,
    val achievedReps: Int
)

data class JourneyMilestone(
    val id: String,
    val label: String,
    val requiredReps: Int
)

data class RecoveryReadiness(
    val status: String,         // FRESH, MODERATE, RECOVERING
    val score: Int,             // 0..100
    val volumeLast48h: Int,
    val message: String
)

data class StreakRevivalState(
    val eligible: Boolean,
    val targetReps: Int,
    val previousStreak: Int,
    val missedEpochDay: Long
)

data class DayHeatmapCell(
    val epochDay: Long,
    val totalVolume: Int,
    val level: Int // 0..4
)

data class ChartBarPoint(
    val label: String,
    val value: Int
)

data class TrendPoint(
    val epochDay: Long,
    val label: String,
    val value: Int
)

data class InsightCardData(
    val tag: String, // UP, TRY, NOTE
    val message: String
)

data class ProgressSnapshot(
    val dailyBars: List<ChartBarPoint> = emptyList(),
    val weeklyBars: List<ChartBarPoint> = emptyList(),
    val monthlyBars: List<ChartBarPoint> = emptyList(),
    val heatmap: List<DayHeatmapCell> = emptyList(),
    val pbTrend: List<TrendPoint> = emptyList(),
    val amrapTrend: List<TrendPoint> = emptyList(),
    val insights: List<InsightCardData> = emptyList(),
    val totalReps: Int = 0,
    val totalWorkouts: Int = 0,
    val totalDurationSeconds: Int = 0,
    val thisWeekReps: Int = 0,
    val lastWeekReps: Int = 0,
    val thisMonthReps: Int = 0,
    val consistencyPercent: Int = 0,
    val avgRepsPerActiveDay: Int = 0,
    val bestDayReps: Int = 0,
    val bestDayEpoch: Long? = null,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0
)

data class StreakResult(
    val currentStreak: Int,
    val longestStreak: Int,
    val freezeTokensRemaining: Int,
    val freezesUsed: Int,
    val freezeEarned: Boolean,
    val freezeUsedEpochDays: Set<Long> = emptySet(),
    val restProtectedEpochDays: Set<Long> = emptySet()
)

data class DeckCard(
    val rankLabel: String,   // "2".."10","J","Q","K","A"
    val reps: Int            // 2..14
)
