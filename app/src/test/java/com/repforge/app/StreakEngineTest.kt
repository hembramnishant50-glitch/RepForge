package com.repforge.app

import com.repforge.app.domain.engine.StreakEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class StreakEngineTest {

    @Test
    fun restDaysDoNotBreakStreak() {
        // Train Mon(1), Wed(3), Fri(5) only
        val trainingSlots = setOf(1, 3, 5)
        val mon = LocalDate.of(2026, 12, 7) // Monday
        val wed = mon.plusDays(2)
        val fri = mon.plusDays(4)

        val result = StreakEngine.computeStreak(
            workoutEpochDays = setOf(mon.toEpochDay(), wed.toEpochDay(), fri.toEpochDay()),
            todayEpochDay = fri.toEpochDay(),
            trainingDaysOfWeek = trainingSlots,
            startingFreezeTokens = 1
        )
        assertEquals(3, result.currentStreak)
        assertEquals(0, result.freezesUsed)
        assertEquals(1, result.freezeTokensRemaining)
    }

    @Test
    fun missedTrainingDayConsumesFreezeTokenToPreserveStreak() {
        val trainingSlots = setOf(1, 2, 3, 4, 5, 6, 7) // every day
        val d1 = LocalDate.of(2026, 12, 1)
        val d2 = d1.plusDays(1)
        // d3 missed -> should spend 1 freeze token
        val d4 = d1.plusDays(3)

        val result = StreakEngine.computeStreak(
            workoutEpochDays = setOf(d1.toEpochDay(), d2.toEpochDay(), d4.toEpochDay()),
            todayEpochDay = d4.toEpochDay(),
            trainingDaysOfWeek = trainingSlots,
            startingFreezeTokens = 1
        )
        assertEquals(3, result.currentStreak)
        assertEquals(1, result.freezesUsed)
        assertEquals(0, result.freezeTokensRemaining)
        assertEquals(setOf(d1.plusDays(2).toEpochDay()), result.freezeUsedEpochDays)
    }

    @Test
    fun streakResetsWhenOutOfFreezeTokens() {
        val trainingSlots = setOf(1, 2, 3, 4, 5, 6, 7)
        val d1 = LocalDate.of(2026, 12, 1)
        val d2 = d1.plusDays(1)
        val d5 = d1.plusDays(4) // missed d3 and d4 with 0 freezes

        val result = StreakEngine.computeStreak(
            workoutEpochDays = setOf(d1.toEpochDay(), d2.toEpochDay(), d5.toEpochDay()),
            todayEpochDay = d5.toEpochDay(),
            trainingDaysOfWeek = trainingSlots,
            startingFreezeTokens = 0
        )
        assertEquals(1, result.currentStreak)
        assertEquals(2, result.longestStreak)
    }

    @Test
    fun sevenConsecutiveDaysEarnBonusFreezeTokenCappedAtMax() {
        val trainingSlots = setOf(1, 2, 3, 4, 5, 6, 7)
        val start = LocalDate.of(2026, 12, 1)
        val days = (0L..6L).map { start.plusDays(it).toEpochDay() }.toSet()

        val result = StreakEngine.computeStreak(
            workoutEpochDays = days,
            todayEpochDay = start.plusDays(6).toEpochDay(),
            trainingDaysOfWeek = trainingSlots,
            startingFreezeTokens = 1
        )
        assertEquals(7, result.currentStreak)
        assertTrue(result.freezeEarned)
        assertEquals(2, result.freezeTokensRemaining)
    }

    @Test
    fun todayInProgressDoesNotBreakYesterdayStreak() {
        val trainingSlots = setOf(1, 2, 3, 4, 5, 6, 7)
        val yesterday = LocalDate.of(2026, 12, 10)
        val today = yesterday.plusDays(1)

        val result = StreakEngine.computeStreak(
            workoutEpochDays = setOf(yesterday.minusDays(1).toEpochDay(), yesterday.toEpochDay()),
            todayEpochDay = today.toEpochDay(),
            trainingDaysOfWeek = trainingSlots,
            startingFreezeTokens = 1
        )
        assertEquals(2, result.currentStreak)
        assertEquals(0, result.freezesUsed)
    }
}
