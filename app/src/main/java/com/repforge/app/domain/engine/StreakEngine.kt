package com.repforge.app.domain.engine

import com.repforge.app.domain.model.StreakResult
import java.time.LocalDate

/**
 * Pure streak engine with rest-day protection, limited streak freeze tokens, and full transparency sets.
 */
object StreakEngine {

    const val MAX_FREEZE_TOKENS = 3
    const val INITIAL_FREEZE_TOKENS = 1

    fun computeStreak(
        workoutEpochDays: Set<Long>,
        todayEpochDay: Long,
        trainingDaysOfWeek: Set<Int>,
        startingFreezeTokens: Int = INITIAL_FREEZE_TOKENS
    ): StreakResult {
        if (workoutEpochDays.isEmpty()) {
            return StreakResult(
                currentStreak = 0,
                longestStreak = 0,
                freezeTokensRemaining = startingFreezeTokens.coerceIn(0, MAX_FREEZE_TOKENS),
                freezesUsed = 0,
                freezeEarned = false
            )
        }

        val sortedDays = workoutEpochDays.filter { it <= todayEpochDay }.sorted()
        if (sortedDays.isEmpty()) {
            return StreakResult(0, 0, startingFreezeTokens.coerceIn(0, MAX_FREEZE_TOKENS), 0, false)
        }

        val firstDay = sortedDays.first()
        var current = 0
        var longest = 0
        var freezesLeft = startingFreezeTokens.coerceIn(0, MAX_FREEZE_TOKENS)
        var freezesUsed = 0
        var freezeEarned = false
        var lastEarnedMilestone = 0
        val freezeDays = mutableSetOf<Long>()
        val restDays = mutableSetOf<Long>()

        for (day in firstDay..todayEpochDay) {
            val workedOut = workoutEpochDays.contains(day)
            val isoDayOfWeek = LocalDate.ofEpochDay(day).dayOfWeek.value
            val isTrainingDay = trainingDaysOfWeek.contains(isoDayOfWeek)

            if (workedOut) {
                current += 1
                if (current > longest) longest = current
                val milestone = current / 7
                if (milestone > lastEarnedMilestone && freezesLeft < MAX_FREEZE_TOKENS) {
                    lastEarnedMilestone = milestone
                    freezesLeft = (freezesLeft + 1).coerceAtMost(MAX_FREEZE_TOKENS)
                    freezeEarned = true
                }
            } else if (day == todayEpochDay) {
                continue
            } else if (!isTrainingDay) {
                if (current > 0) restDays.add(day)
                continue
            } else if (current > 0) {
                if (freezesLeft > 0) {
                    freezesLeft -= 1
                    freezesUsed += 1
                    freezeDays.add(day)
                } else {
                    current = 0
                    lastEarnedMilestone = 0
                }
            }
        }

        return StreakResult(
            currentStreak = current,
            longestStreak = longest,
            freezeTokensRemaining = freezesLeft,
            freezesUsed = freezesUsed,
            freezeEarned = freezeEarned,
            freezeUsedEpochDays = freezeDays,
            restProtectedEpochDays = restDays
        )
    }
}
