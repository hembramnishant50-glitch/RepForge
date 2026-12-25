package com.repforge.app.domain.engine

import com.repforge.app.domain.model.BadgeId
import com.repforge.app.domain.model.CompletedSetSnapshot
import com.repforge.app.domain.model.ExerciseCatalog
import com.repforge.app.domain.model.WorkoutMode

object XpEngine {

    fun xpRequiredForLevel(level: Int): Int {
        if (level <= 1) return 0
        var total = 0
        for (lv in 2..level) {
            total += 150 + (lv - 1) * 100
        }
        return total
    }

    fun levelFromXp(totalXp: Int): Int {
        val safeXp = totalXp.coerceAtLeast(0)
        var lv = 1
        while (lv < 99 && safeXp >= xpRequiredForLevel(lv + 1)) lv += 1
        return lv
    }

    fun rankTitle(level: Int): String = when {
        level >= 25 -> "APEX"
        level >= 20 -> "IMMORTAL"
        level >= 15 -> "MYTHIC"
        level >= 12 -> "ASCENDANT"
        level >= 10 -> "CENTURION"
        level >= 7 -> "TITAN"
        level >= 5 -> "FORGER"
        level >= 4 -> "IRON"
        level >= 3 -> "STRIKER"
        level >= 2 -> "BUILDER"
        else -> "ROOKIE"
    }

    fun levelBandCurrent(totalXp: Int): Int {
        val lv = levelFromXp(totalXp)
        return (totalXp - xpRequiredForLevel(lv)).coerceAtLeast(0)
    }

    fun levelBandTotal(totalXp: Int): Int {
        val lv = levelFromXp(totalXp)
        return (xpRequiredForLevel(lv + 1) - xpRequiredForLevel(lv)).coerceAtLeast(1)
    }

    fun levelProgressFraction(totalXp: Int): Float =
        (levelBandCurrent(totalXp).toFloat() / levelBandTotal(totalXp).toFloat()).coerceIn(0f, 1f)

    fun xpToNextLevel(totalXp: Int): Int {
        val lv = levelFromXp(totalXp)
        return (xpRequiredForLevel(lv + 1) - totalXp).coerceAtLeast(0)
    }

    fun calculateSessionXp(
        completedSets: List<CompletedSetSnapshot>,
        mode: WorkoutMode,
        newRecordCount: Int,
        ghostWon: Boolean = false
    ): Int {
        var xp = 0
        for (set in completedSets) {
            val ex = ExerciseCatalog.getById(set.exerciseId)
            xp += set.completed * ex.xpPerUnit
            if (set.completed >= set.target && set.target > 0) xp += 6
        }
        xp += when (mode) {
            WorkoutMode.WEEKEND_BOSS -> 200
            WorkoutMode.GHOST_MODE -> if (ghostWon) 75 else 20
            WorkoutMode.WEEKLY_ROUTE -> 60
            WorkoutMode.DECK_OF_CARDS -> 70
            WorkoutMode.DEATH_BY_PUSHUPS -> 55
            WorkoutMode.BRING_SALLY_UP -> 65
            WorkoutMode.PYRAMID -> 50
            WorkoutMode.EMOM -> 50
            WorkoutMode.AMRAP -> 45
            WorkoutMode.DAILY_CHALLENGE -> 50
            WorkoutMode.MAX_TEST -> 45
            WorkoutMode.STREAK_REVIVAL -> 80
            WorkoutMode.CHALLENGE_30_DAY -> 35
            WorkoutMode.CUSTOM_TEMPLATE -> 25
            WorkoutMode.ROAD_TO_100 -> 25
            WorkoutMode.QUICK_PUSHUP -> 10
        }
        xp += newRecordCount * 20
        return xp.coerceAtLeast(5)
    }

    data class BadgeContext(
        val totalWorkouts: Int,
        val totalReps: Int,
        val longestStreak: Int,
        val maxPushUpsInSingleSession: Int,
        val ghostWins: Int,
        val maxTestsCompleted: Int,
        val completed30DayChallenge: Boolean,
        val weekendBossWins: Int = 0,
        val emomCompleted: Int = 0,
        val amrapCompleted: Int = 0,
        val maxDeathByRound: Int = 0,
        val deckClearedCount: Int = 0,
        val sallyCompletedCount: Int = 0,
        val pyramidCompletedCount: Int = 0,
        val redemptionsCompleted: Int = 0
    )

    fun evaluateUnlockedBadges(ctx: BadgeContext): Set<BadgeId> {
        val unlocked = mutableSetOf<BadgeId>()
        if (ctx.totalWorkouts >= 1) unlocked.add(BadgeId.FIRST_FORGE)
        if (ctx.totalReps >= 50) unlocked.add(BadgeId.REPS_50)
        if (ctx.totalReps >= 100) unlocked.add(BadgeId.REPS_100)
        if (ctx.totalReps >= 500) unlocked.add(BadgeId.REPS_500)
        if (ctx.totalReps >= 1000) unlocked.add(BadgeId.REPS_1000)
        if (ctx.totalReps >= 5000) unlocked.add(BadgeId.REPS_5000)
        if (ctx.totalReps >= 10000) unlocked.add(BadgeId.REPS_10000)
        if (ctx.totalReps >= 25000) unlocked.add(BadgeId.REPS_25000)
        if (ctx.totalReps >= 100000) unlocked.add(BadgeId.REPS_100000)
        if (ctx.longestStreak >= 3) unlocked.add(BadgeId.STREAK_3)
        if (ctx.longestStreak >= 7) unlocked.add(BadgeId.STREAK_7)
        if (ctx.longestStreak >= 30) unlocked.add(BadgeId.STREAK_30)
        if (ctx.maxPushUpsInSingleSession >= 100) unlocked.add(BadgeId.CENTURY_SET)
        if (ctx.ghostWins >= 1) unlocked.add(BadgeId.GHOST_HUNTER)
        if (ctx.maxTestsCompleted >= 1) unlocked.add(BadgeId.MAX_TEST_CHAMP)
        if (ctx.completed30DayChallenge) unlocked.add(BadgeId.DAY_30_FINISHER)
        if (ctx.weekendBossWins >= 1) unlocked.add(BadgeId.WEEKEND_WARRIOR)
        if (ctx.emomCompleted >= 1) unlocked.add(BadgeId.EMOM_FINISHER)
        if (ctx.amrapCompleted >= 1) unlocked.add(BadgeId.AMRAP_BEAST)
        if (ctx.maxDeathByRound >= 5) unlocked.add(BadgeId.DEATH_BY_5)
        if (ctx.deckClearedCount >= 1) unlocked.add(BadgeId.DECK_CLEAR)
        if (ctx.sallyCompletedCount >= 1) unlocked.add(BadgeId.SALLY_SURVIVOR)
        if (ctx.pyramidCompletedCount >= 1) unlocked.add(BadgeId.PYRAMID_CLIMBER)
        if (ctx.redemptionsCompleted >= 1) unlocked.add(BadgeId.REDEMPTION_HERO)
        return unlocked
    }

    /** Check which lifetime-rep badges would newly unlock on the exact tap reaching [projectedTotalReps]. */
    fun checkMidWorkoutRepBadge(
        previousTotalReps: Int,
        projectedTotalReps: Int,
        projectedSessionReps: Int,
        alreadyUnlocked: Set<BadgeId>
    ): BadgeId? {
        val repMilestones = listOf(
            50 to BadgeId.REPS_50,
            100 to BadgeId.REPS_100,
            500 to BadgeId.REPS_500,
            1000 to BadgeId.REPS_1000,
            5000 to BadgeId.REPS_5000,
            10000 to BadgeId.REPS_10000,
            25000 to BadgeId.REPS_25000,
            100000 to BadgeId.REPS_100000
        )
        for ((threshold, badge) in repMilestones) {
            if (!alreadyUnlocked.contains(badge) &&
                previousTotalReps < threshold && projectedTotalReps >= threshold
            ) return badge
        }
        if (!alreadyUnlocked.contains(BadgeId.CENTURY_SET) && projectedSessionReps == 100) {
            return BadgeId.CENTURY_SET
        }
        return null
    }
}
