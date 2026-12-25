package com.repforge.app.domain.engine

import com.repforge.app.domain.model.RecoveryReadiness
import com.repforge.app.domain.model.StreakRevivalState
import java.time.LocalDate

/**
 * Pure local 48h fatigue & recovery readiness calculator + streak redemption eligibility.
 */
object RecoveryEngine {

    fun computeReadiness(
        sessions: List<AnalyticsSessionRow>,
        todayEpochDay: Long,
        dailyGoal: Int
    ): RecoveryReadiness {
        val last48hVolume = sessions
            .filter { it.dateEpochDay in (todayEpochDay - 1L)..todayEpochDay }
            .sumOf { it.totalReps }
        val threshold = (dailyGoal.coerceAtLeast(15)) * 2
        val loadRatio = last48hVolume.toFloat() / threshold.toFloat()
        val score = ((1f - (loadRatio * 0.55f)) * 100f).toInt().coerceIn(15, 100)
        return when {
            score >= 70 -> RecoveryReadiness(
                status = "FRESH",
                score = score,
                volumeLast48h = last48hVolume,
                message = "Low 48h fatigue ($last48hVolume reps). Great day to push a PR or max test."
            )
            score >= 42 -> RecoveryReadiness(
                status = "MODERATE",
                score = score,
                volumeLast48h = last48hVolume,
                message = "Solid load ($last48hVolume reps in 48h). Stick to clean, controlled form."
            )
            else -> RecoveryReadiness(
                status = "RECOVERING",
                score = score,
                volumeLast48h = last48hVolume,
                message = "Heavy 48h volume ($last48hVolume reps). Consider Grease the Groove or a rest day."
            )
        }
    }

    /**
     * Checks whether yesterday broke an active streak with 0 freezes remaining so the user can
     * complete a double-target redemption workout today to revive it.
     */
    fun checkRedemptionEligibility(
        workoutEpochDays: Set<Long>,
        todayEpochDay: Long,
        trainingDaysOfWeek: Set<Int>,
        dailyGoal: Int,
        lastRevivalEpoch: Long,
        bonusFreezeTokens: Int = 0
    ): StreakRevivalState? {
        val yesterday = todayEpochDay - 1L
        if (lastRevivalEpoch == todayEpochDay) return null
        if (workoutEpochDays.contains(todayEpochDay)) return null
        if (workoutEpochDays.contains(yesterday)) return null
        val yesterdayDow = LocalDate.ofEpochDay(yesterday).dayOfWeek.value
        if (!trainingDaysOfWeek.contains(yesterdayDow)) return null

        // Evaluate as of 'yesterday + 1' (= today) so yesterday itself is judged as a completed missed day,
        // and as of 'yesterday' so day-2 is judged as completed (avoiding StreakEngine's in-progress-today skip).
        val startingFreezes = (StreakEngine.INITIAL_FREEZE_TOKENS + bonusFreezeTokens)
            .coerceIn(0, StreakEngine.MAX_FREEZE_TOKENS)
        val resultBeforeYesterday = StreakEngine.computeStreak(
            workoutEpochDays = workoutEpochDays,
            todayEpochDay = yesterday,
            trainingDaysOfWeek = trainingDaysOfWeek,
            startingFreezeTokens = startingFreezes
        )
        val resultAfterYesterday = StreakEngine.computeStreak(
            workoutEpochDays = workoutEpochDays,
            todayEpochDay = todayEpochDay,
            trainingDaysOfWeek = trainingDaysOfWeek,
            startingFreezeTokens = startingFreezes
        )
        if (resultBeforeYesterday.currentStreak >= 2 && resultAfterYesterday.currentStreak == 0) {
            return StreakRevivalState(
                eligible = true,
                targetReps = (dailyGoal.coerceAtLeast(15) * 2),
                previousStreak = resultBeforeYesterday.currentStreak,
                missedEpochDay = yesterday
            )
        }
        return null
    }
}
