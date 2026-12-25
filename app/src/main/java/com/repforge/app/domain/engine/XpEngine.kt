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
        while (lv < 50 && safeXp >= xpRequiredForLevel(lv + 1)) lv += 1
        return lv
    }

    fun rankTitle(level: Int): String = when {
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
            WorkoutMode.DAILY_CHALLENGE -> 50
            WorkoutMode.WEEKLY_ROUTE -> 60
            WorkoutMode.MAX_TEST -> 45
            WorkoutMode.CHALLENGE_30_DAY -> 35
            WorkoutMode.GHOST_MODE -> if (ghostWon) 75 else 20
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
        val completed30DayChallenge: Boolean
    )

    fun evaluateUnlockedBadges(ctx: BadgeContext): Set<BadgeId> {
        val unlocked = mutableSetOf<BadgeId>()
        if (ctx.totalWorkouts >= 1) unlocked.add(BadgeId.FIRST_FORGE)
        if (ctx.totalReps >= 50) unlocked.add(BadgeId.REPS_50)
        if (ctx.totalReps >= 100) unlocked.add(BadgeId.REPS_100)
        if (ctx.totalReps >= 500) unlocked.add(BadgeId.REPS_500)
        if (ctx.totalReps >= 1000) unlocked.add(BadgeId.REPS_1000)
        if (ctx.totalReps >= 5000) unlocked.add(BadgeId.REPS_5000)
        if (ctx.longestStreak >= 3) unlocked.add(BadgeId.STREAK_3)
        if (ctx.longestStreak >= 7) unlocked.add(BadgeId.STREAK_7)
        if (ctx.longestStreak >= 30) unlocked.add(BadgeId.STREAK_30)
        if (ctx.maxPushUpsInSingleSession >= 100) unlocked.add(BadgeId.CENTURY_SET)
        if (ctx.ghostWins >= 1) unlocked.add(BadgeId.GHOST_HUNTER)
        if (ctx.maxTestsCompleted >= 1) unlocked.add(BadgeId.MAX_TEST_CHAMP)
        if (ctx.completed30DayChallenge) unlocked.add(BadgeId.DAY_30_FINISHER)
        return unlocked
    }
}
