package com.repforge.app

import com.repforge.app.domain.engine.PlanProgressionEngine
import com.repforge.app.domain.model.AdaptationOutcome
import com.repforge.app.domain.model.ExerciseCatalog
import com.repforge.app.domain.model.OnboardingAssessment
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlanProgressionEngineTest {

    @Test
    fun beginnerZeroGetsLevel1AndPushUpPlan() {
        val assessment = OnboardingAssessment(maxPushUps = 0, daysPerWeek = 3)
        assertEquals(1, PlanProgressionEngine.calculateStartingLevel(assessment))
        val plan = PlanProgressionEngine.generatePlan(0, 3)
        assertEquals(42, plan.size)
        val firstTraining = plan.first { !it.isRestDay }
        assertEquals(ExerciseCatalog.STANDARD_ID, firstTraining.primaryExerciseId)
        assertTrue(firstTraining.totalTarget > 0)
    }

    @Test
    fun advancedUserGetsHigherLevel() {
        val assessment = OnboardingAssessment(maxPushUps = 62, daysPerWeek = 5)
        assertEquals(6, PlanProgressionEngine.calculateStartingLevel(assessment))
    }

    @Test
    fun planSchedulesBiweeklyMaxTestsAndRestDays() {
        val plan = PlanProgressionEngine.generatePlan(maxPushUps = 15, daysPerWeek = 4)
        assertTrue(plan.first { it.dayNumber == 14 }.isMaxTest)
        assertTrue(plan.first { it.dayNumber == 28 }.isMaxTest)
        assertTrue(plan.first { it.dayNumber == 42 }.isMaxTest)
        assertTrue(plan.count { it.isRestDay } > 10)
    }

    @Test
    fun passingWorkoutAdvancesAndScalesUp() {
        val plan = PlanProgressionEngine.generatePlan(maxPushUps = 15, daysPerWeek = 4)
        val day1 = plan.first { !it.isRestDay }
        val result = PlanProgressionEngine.evaluateWorkout(
            days = plan,
            completedDayNumber = day1.dayNumber,
            achievedTotal = day1.totalTarget + 10,
            currentConsecutiveMisses = 1,
            currentScaleFactor = 1.0f,
            daysPerWeek = 4
        )
        assertEquals(AdaptationOutcome.PROGRESSED, result.outcome)
        assertEquals(0, result.consecutiveMissesAfter)
        assertTrue(result.scaleFactorAfter > 1.0f)
        assertTrue(result.updatedDay.isCompleted)
        assertTrue(result.nextDayNumber > day1.dayNumber)
    }

    @Test
    fun twoConsecutiveMissesEaseTargetsBy15Percent() {
        val plan = PlanProgressionEngine.generatePlan(maxPushUps = 20, daysPerWeek = 4)
        val day1 = plan.first { !it.isRestDay }
        val originalTotal = day1.totalTarget

        val miss1 = PlanProgressionEngine.evaluateWorkout(
            days = plan,
            completedDayNumber = day1.dayNumber,
            achievedTotal = 2,
            currentConsecutiveMisses = 0,
            currentScaleFactor = 1.0f,
            daysPerWeek = 4
        )
        assertEquals(AdaptationOutcome.MAINTAINED, miss1.outcome)
        assertEquals(1, miss1.consecutiveMissesAfter)

        val miss2 = PlanProgressionEngine.evaluateWorkout(
            days = miss1.updatedDays,
            completedDayNumber = day1.dayNumber,
            achievedTotal = 2,
            currentConsecutiveMisses = miss1.consecutiveMissesAfter,
            currentScaleFactor = miss1.scaleFactorAfter,
            daysPerWeek = 4
        )
        assertEquals(AdaptationOutcome.EASED, miss2.outcome)
        assertEquals(0, miss2.consecutiveMissesAfter)
        assertEquals(0.85f, miss2.scaleFactorAfter, 0.01f)
        assertTrue(miss2.updatedDay.totalTarget < originalTotal)
    }

    @Test
    fun maxTestRecalibratesRemainingDays() {
        val plan = PlanProgressionEngine.generatePlan(maxPushUps = 12, daysPerWeek = 4)
        val before = plan.first { it.dayNumber > 14 && !it.isRestDay }.totalTarget

        val result = PlanProgressionEngine.evaluateWorkout(
            days = plan,
            completedDayNumber = 14,
            achievedTotal = 35,
            currentConsecutiveMisses = 0,
            currentScaleFactor = 1.0f,
            daysPerWeek = 4
        )
        assertEquals(AdaptationOutcome.MAX_TEST_UPDATED, result.outcome)
        assertFalse(result.updatedDays.first { it.dayNumber == 15 }.isCompleted)
        val after = result.updatedDays.first { it.dayNumber > 14 && !it.isRestDay }.totalTarget
        assertTrue(after > before)
    }

    @Test
    fun coachAdjustmentScalesRemainingDays() {
        val plan = PlanProgressionEngine.generatePlan(maxPushUps = 20, daysPerWeek = 4)
        val day1 = plan.first { !it.isRestDay }
        val easier = PlanProgressionEngine.adjustRemainingDays(plan, day1.dayNumber, 0.85f)
        val harder = PlanProgressionEngine.adjustRemainingDays(plan, day1.dayNumber, 1.15f)
        assertTrue(easier.first { it.dayNumber == day1.dayNumber }.totalTarget < day1.totalTarget)
        assertTrue(harder.first { it.dayNumber == day1.dayNumber }.totalTarget > day1.totalTarget)
    }
}
