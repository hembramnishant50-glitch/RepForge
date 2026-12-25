package com.repforge.app

import com.repforge.app.domain.engine.AnalyticsSessionRow
import com.repforge.app.domain.engine.RecoveryEngine
import com.repforge.app.domain.engine.XpEngine
import com.repforge.app.domain.model.BadgeId
import com.repforge.app.domain.model.ChallengeCatalog
import com.repforge.app.domain.model.WorkoutMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class ChallengesAndRecoveryTest {

    @Test
    fun recoveryReadinessReflectsLast48Hours() {
        val today = LocalDate.of(2026, 12, 25).toEpochDay()
        val fresh = RecoveryEngine.computeReadiness(emptyList(), today, dailyGoal = 30)
        assertEquals("FRESH", fresh.status)
        assertEquals(100, fresh.score)

        val heavy = RecoveryEngine.computeReadiness(
            sessions = listOf(
                AnalyticsSessionRow(1, 0L, today - 1, 60, 120),
                AnalyticsSessionRow(2, 0L, today, 50, 100)
            ),
            todayEpochDay = today,
            dailyGoal = 30
        )
        assertEquals("RECOVERING", heavy.status)
        assertEquals(110, heavy.volumeLast48h)
    }

    @Test
    fun pyramidBuildsSymmetricSetsWithAutoRest() {
        val sets = ChallengeCatalog.buildPyramidSets(5)
        assertEquals(listOf(1, 2, 3, 4, 5, 4, 3, 2, 1), sets.map { it.target })
        assertEquals(25, sets.sumOf { it.target })
        assertEquals(25, sets[4].restSeconds) // 5 * 5s
    }

    @Test
    fun deckOfCardsBuildsBoundedUniqueDeck() {
        val deck12 = ChallengeCatalog.buildDeck(12, seed = 7L)
        val deck52 = ChallengeCatalog.buildDeck(52, seed = 7L)
        assertEquals(12, deck12.size)
        assertEquals(52, deck52.size)
        assertTrue(deck52.all { it.reps in 2..14 })
    }

    @Test
    fun sallyUpAlternatesDownHoldAndUpCue() {
        assertTrue(ChallengeCatalog.sallyUpCueIsDown(0))
        assertTrue(ChallengeCatalog.sallyUpCueIsDown(5))
        assertFalse(ChallengeCatalog.sallyUpCueIsDown(6))
        assertFalse(ChallengeCatalog.sallyUpCueIsDown(9))
    }

    @Test
    fun weekendCheckAndBossXp() {
        val sat = LocalDate.of(2026, 12, 26)
        assertEquals(DayOfWeek.SATURDAY, sat.dayOfWeek)
        assertTrue(ChallengeCatalog.isWeekend(sat))
        val fri = LocalDate.of(2026, 12, 25)
        assertFalse(ChallengeCatalog.isWeekend(fri))
        assertEquals(1, ChallengeCatalog.daysUntilWeekend(fri))

        val bossXp = XpEngine.calculateSessionXp(emptyList(), WorkoutMode.WEEKEND_BOSS, 0)
        assertEquals(200, bossXp)
    }

    @Test
    fun seasonalRanksAndMidWorkoutToastTrigger() {
        assertEquals("ASCENDANT", XpEngine.rankTitle(12))
        assertEquals("MYTHIC", XpEngine.rankTitle(15))
        assertEquals("IMMORTAL", XpEngine.rankTitle(20))
        assertEquals("APEX", XpEngine.rankTitle(25))

        val hit100 = XpEngine.checkMidWorkoutRepBadge(
            previousTotalReps = 99,
            projectedTotalReps = 100,
            projectedSessionReps = 10,
            alreadyUnlocked = emptySet()
        )
        assertEquals(BadgeId.REPS_100, hit100)

        val none = XpEngine.checkMidWorkoutRepBadge(
            previousTotalReps = 100,
            projectedTotalReps = 101,
            projectedSessionReps = 11,
            alreadyUnlocked = setOf(BadgeId.REPS_100)
        )
        assertNull(none)
    }

    @Test
    fun streakRevivalEligibleOnlyWhenYesterdayBrokeStreakWithZeroFreezes() {
        // Daily training (Mon-Sun) so yesterday counts as missed
        val allDays = (1..7).toSet()
        val today = LocalDate.of(2026, 12, 25).toEpochDay()
        // 3 consecutive days ending 3 days ago, then missed day-2 (used initial freeze=1), then missed yesterday (streak broke!)
        val workoutDays = setOf(today - 5, today - 4, today - 3)
        val rev = RecoveryEngine.checkRedemptionEligibility(
            workoutEpochDays = workoutDays,
            todayEpochDay = today,
            trainingDaysOfWeek = allDays,
            dailyGoal = 20,
            lastRevivalEpoch = -1L
        )
        assertNotNull(rev)
        assertEquals(40, rev!!.targetReps)
        assertEquals(3, rev.previousStreak)
    }

    @Test
    fun smartRestAutoAdjustsForFastAndSlowSets() {
        val fast = com.repforge.app.domain.engine.SmartRestEngine.suggestRestSeconds(
            baseRestSeconds = 45,
            targetReps = 10,
            completedReps = 14,
            durationSeconds = 28 // 2s/rep
        )
        assertEquals(35, fast.restSeconds)
        assertEquals(-10, fast.adjustmentDelta)

        val slow = com.repforge.app.domain.engine.SmartRestEngine.suggestRestSeconds(
            baseRestSeconds = 45,
            targetReps = 10,
            completedReps = 7,
            durationSeconds = 45
        )
        assertEquals(60, slow.restSeconds)
        assertEquals(15, slow.adjustmentDelta)

        val steady = com.repforge.app.domain.engine.SmartRestEngine.suggestRestSeconds(
            baseRestSeconds = 45,
            targetReps = 10,
            completedReps = 10,
            durationSeconds = 35
        )
        assertEquals(45, steady.restSeconds)
        assertEquals(0, steady.adjustmentDelta)
    }
}
