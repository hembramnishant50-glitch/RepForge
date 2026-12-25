package com.repforge.app.domain.engine

import com.repforge.app.domain.model.StreakResult
import java.time.LocalDate

/**
 * Pure streak engine with rest-day protection and limited streak freeze tokens.
 *
 * Rules:
 * - Scheduled rest days DO NOT break a streak (they act as transparent bridges).
 * - Completing at least one workout on a training day extends the streak by 1.
 * - Missing a training day consumes 1 freeze token (if available) to preserve the streak.
 * - If no freeze tokens remain on a missed training day, streak resets to 0 (or 1 if worked out today).
 * - Every 7 consecutive workout days earns +1 freeze token up to MAX_FREEZE_TOKENS (3).
 */
object StreakEngine {

    const val MAX_FREEZE_TOKENS = 3
    const val INITIAL_FREEZE_TOKENS = 1

    /**
     * Recomputes streak strictly from saved workout epoch days, scheduled training days-of-week,
     * and the current date.
     *
     * @param workoutEpochDays set of LocalDate.toEpochDay() where at least one session finished
     * @param todayEpochDay current LocalDate.toEpochDay()
     * @param trainingDaysOfWeek set of ISO day-of-week values (1=Mon .. 7=Sun)
     * @param startingFreezeTokens tokens available at the start of evaluation window
     */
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

        for (day in firstDay..todayEpochDay) {
            val workedOut = workoutEpochDays.contains(day)
            val isoDayOfWeek = LocalDate.ofEpochDay(day).dayOfWeek.value
            val isTrainingDay = trainingDaysOfWeek.contains(isoDayOfWeek)

            if (workedOut) {
                current += 1
                if (current > longest) longest = current
                // Award a freeze token every 7-day milestone (capped at MAX_FREEZE_TOKENS)
                val milestone = current / 7
                if (milestone > lastEarnedMilestone && freezesLeft < MAX_FREEZE_TOKENS) {
                    lastEarnedMilestone = milestone
                    freezesLeft = (freezesLeft + 1).coerceAtMost(MAX_FREEZE_TOKENS)
                    freezeEarned = true
                }
            } else if (day == todayEpochDay) {
                // Today is still in progress — never break the streak before the day ends.
                continue
            } else if (!isTrainingDay) {
                // Scheduled rest day — preserves streak without consuming a freeze token.
                continue
            } else if (current > 0) {
                // Missed training day in the past
                if (freezesLeft > 0) {
                    freezesLeft -= 1
                    freezesUsed += 1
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
            freezeEarned = freezeEarned
        )
    }
}
