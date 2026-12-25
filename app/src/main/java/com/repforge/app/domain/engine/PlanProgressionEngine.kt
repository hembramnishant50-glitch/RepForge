package com.repforge.app.domain.engine

import com.repforge.app.domain.model.AdaptationOutcome
import com.repforge.app.domain.model.ExerciseCatalog
import com.repforge.app.domain.model.OnboardingAssessment
import com.repforge.app.domain.model.PlannedSet
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

data class RoadPlanDay(
    val dayNumber: Int,           // 1..42 (6 weeks)
    val weekNumber: Int,          // 1..6
    val dayInWeek: Int,           // 1..7
    val isRestDay: Boolean,
    val isMaxTest: Boolean,
    val primaryExerciseId: String,
    val targetSets: List<Int>,
    val restSeconds: Int,
    val title: String,
    val isCompleted: Boolean = false,
    val achievedTotal: Int = 0,
    val missedCount: Int = 0
) {
    val totalTarget: Int get() = targetSets.sum()

    fun toPlannedSets(): List<PlannedSet> = targetSets.map { target ->
        PlannedSet(
            exerciseId = primaryExerciseId,
            target = target,
            restSeconds = restSeconds
        )
    }
}

data class PlanEvaluationResult(
    val outcome: AdaptationOutcome,
    val updatedDay: RoadPlanDay,
    val nextDayNumber: Int,
    val consecutiveMissesAfter: Int,
    val scaleFactorAfter: Float,
    val updatedDays: List<RoadPlanDay>,
    val note: String
)

/**
 * Push-up-only adaptive 42-day "100 Push-Ups" progression engine.
 */
object PlanProgressionEngine {

    const val TOTAL_PLAN_DAYS = 42

    fun calculateStartingLevel(assessment: OnboardingAssessment): Int {
        val m = assessment.maxPushUps
        return when {
            m >= 60 -> 6
            m >= 45 -> 5
            m >= 30 -> 4
            m >= 18 -> 3
            m >= 8 -> 2
            else -> 1
        }
    }

    fun calculateDailyRepGoal(assessment: OnboardingAssessment): Int {
        val base = max(assessment.maxPushUps, 8)
        return (base * 2.5f).roundToInt().coerceIn(20, 200)
    }

    fun trainingDaySlots(daysPerWeek: Int): Set<Int> = when (daysPerWeek.coerceIn(2, 6)) {
        2 -> setOf(1, 4)
        3 -> setOf(1, 3, 5)
        4 -> setOf(1, 2, 4, 6)
        5 -> setOf(1, 2, 3, 5, 6)
        else -> setOf(1, 2, 3, 4, 5, 6)
    }

    fun generatePlan(
        maxPushUps: Int,
        daysPerWeek: Int,
        scaleFactor: Float = 1.0f
    ): List<RoadPlanDay> {
        val primaryEx = ExerciseCatalog.STANDARD_ID
        val effectiveMax = max(6, maxPushUps)
        val trainingSlots = trainingDaySlots(daysPerWeek)
        val clampedScale = scaleFactor.coerceIn(0.6f, 1.8f)

        val days = mutableListOf<RoadPlanDay>()
        for (dayNum in 1..TOTAL_PLAN_DAYS) {
            val week = ((dayNum - 1) / 7) + 1
            val dayInWeek = ((dayNum - 1) % 7) + 1
            val isMaxTest = dayNum == 14 || dayNum == 28 || dayNum == 42
            val isRestDay = !isMaxTest && !trainingSlots.contains(dayInWeek)

            if (isRestDay) {
                days.add(
                    RoadPlanDay(
                        dayNumber = dayNum,
                        weekNumber = week,
                        dayInWeek = dayInWeek,
                        isRestDay = true,
                        isMaxTest = false,
                        primaryExerciseId = primaryEx,
                        targetSets = emptyList(),
                        restSeconds = 0,
                        title = "Rest"
                    )
                )
            } else if (isMaxTest) {
                val goalHint = max(effectiveMax + week * 4, (effectiveMax * 1.15f).roundToInt())
                days.add(
                    RoadPlanDay(
                        dayNumber = dayNum,
                        weekNumber = week,
                        dayInWeek = dayInWeek,
                        isRestDay = false,
                        isMaxTest = true,
                        primaryExerciseId = ExerciseCatalog.STANDARD_ID,
                        targetSets = listOf(goalHint),
                        restSeconds = 120,
                        title = "Max Test"
                    )
                )
            } else {
                val weekMultiplier = 1f + (week - 1) * 0.16f
                val intraWeekBonus = (dayInWeek - 1) * 0.025f
                val perSetBase = max(
                    4,
                    (effectiveMax * 0.62f * (weekMultiplier + intraWeekBonus) * clampedScale).roundToInt()
                )
                val sets = buildPyramidSets(perSetBase, week)
                val rest = (75 - (week - 1) * 5).coerceIn(45, 75)
                days.add(
                    RoadPlanDay(
                        dayNumber = dayNum,
                        weekNumber = week,
                        dayInWeek = dayInWeek,
                        isRestDay = false,
                        isMaxTest = false,
                        primaryExerciseId = primaryEx,
                        targetSets = sets,
                        restSeconds = rest,
                        title = "Training"
                    )
                )
            }
        }
        return days
    }

    private fun buildPyramidSets(base: Int, week: Int): List<Int> {
        return if (week < 3) {
            listOf(
                max(3, (base * 1.05f).roundToInt()),
                max(3, (base * 1.05f).roundToInt()),
                max(3, (base * 0.90f).roundToInt())
            )
        } else {
            listOf(
                max(4, (base * 0.85f).roundToInt()),
                max(5, (base * 1.10f).roundToInt()),
                max(5, base),
                max(4, (base * 0.95f).roundToInt())
            )
        }
    }

    fun evaluateWorkout(
        days: List<RoadPlanDay>,
        completedDayNumber: Int,
        achievedTotal: Int,
        currentConsecutiveMisses: Int,
        currentScaleFactor: Float,
        daysPerWeek: Int
    ): PlanEvaluationResult {
        val idx = days.indexOfFirst { it.dayNumber == completedDayNumber }
        if (idx == -1) {
            return PlanEvaluationResult(
                outcome = AdaptationOutcome.NONE,
                updatedDay = RoadPlanDay(completedDayNumber, 1, 1, false, false, ExerciseCatalog.STANDARD_ID, emptyList(), 60, "Training"),
                nextDayNumber = completedDayNumber,
                consecutiveMissesAfter = currentConsecutiveMisses,
                scaleFactorAfter = currentScaleFactor,
                updatedDays = days,
                note = ""
            )
        }

        val day = days[idx]
        val mutable = days.toMutableList()

        if (day.isMaxTest) {
            val updatedDay = day.copy(isCompleted = true, achievedTotal = achievedTotal, missedCount = 0)
            mutable[idx] = updatedDay
            val freshPlan = generatePlan(max(achievedTotal, 1), daysPerWeek, 1.0f)
            for (i in mutable.indices) {
                if (mutable[i].dayNumber > completedDayNumber && !mutable[i].isCompleted) {
                    freshPlan.firstOrNull { it.dayNumber == mutable[i].dayNumber }?.let { mutable[i] = it }
                }
            }
            val nextDay = findNextActionableDay(mutable, completedDayNumber)
            return PlanEvaluationResult(
                outcome = AdaptationOutcome.MAX_TEST_UPDATED,
                updatedDay = updatedDay,
                nextDayNumber = nextDay,
                consecutiveMissesAfter = 0,
                scaleFactorAfter = 1.0f,
                updatedDays = mutable,
                note = "Max test: $achievedTotal reps. Remaining path recalibrated."
            )
        }

        val target = day.totalTarget
        val passed = target > 0 && achievedTotal >= ceil(target * 0.90).toInt()
        val crushed = target > 0 && achievedTotal >= ceil(target * 1.15).toInt()

        return if (passed) {
            val updatedDay = day.copy(isCompleted = true, achievedTotal = achievedTotal)
            mutable[idx] = updatedDay
            val bump = if (crushed) 1.06f else 1.02f
            val newScale = (currentScaleFactor + (if (crushed) 0.06f else 0.02f)).coerceAtMost(1.8f)
            for (i in mutable.indices) {
                val item = mutable[i]
                if (item.dayNumber > completedDayNumber && !item.isRestDay && !item.isMaxTest && !item.isCompleted) {
                    mutable[i] = item.copy(targetSets = item.targetSets.map { max(3, (it * bump).roundToInt()) })
                }
            }
            val nextDay = findNextActionableDay(mutable, completedDayNumber)
            PlanEvaluationResult(
                outcome = AdaptationOutcome.PROGRESSED,
                updatedDay = updatedDay,
                nextDayNumber = nextDay,
                consecutiveMissesAfter = 0,
                scaleFactorAfter = newScale,
                updatedDays = mutable,
                note = if (crushed) "Crushed $achievedTotal/$target. Next steps scaled up."
                else "Completed $achievedTotal/$target. Moving to Day $nextDay."
            )
        } else {
            val newMisses = currentConsecutiveMisses + 1
            val updatedDay = day.copy(
                isCompleted = false,
                achievedTotal = max(day.achievedTotal, achievedTotal),
                missedCount = day.missedCount + 1
            )
            mutable[idx] = updatedDay
            if (newMisses >= 2) {
                val easedScale = (currentScaleFactor * 0.85f).coerceAtLeast(0.6f)
                for (i in mutable.indices) {
                    val item = mutable[i]
                    if (item.dayNumber >= completedDayNumber && !item.isRestDay && !item.isMaxTest && !item.isCompleted) {
                        mutable[i] = item.copy(targetSets = item.targetSets.map { max(3, (it * 0.85f).roundToInt()) })
                    }
                }
                PlanEvaluationResult(
                    outcome = AdaptationOutcome.EASED,
                    updatedDay = mutable[idx],
                    nextDayNumber = completedDayNumber,
                    consecutiveMissesAfter = 0,
                    scaleFactorAfter = easedScale,
                    updatedDays = mutable,
                    note = "Two misses — upcoming sets eased by 15%."
                )
            } else {
                PlanEvaluationResult(
                    outcome = AdaptationOutcome.MAINTAINED,
                    updatedDay = updatedDay,
                    nextDayNumber = completedDayNumber,
                    consecutiveMissesAfter = newMisses,
                    scaleFactorAfter = currentScaleFactor,
                    updatedDays = mutable,
                    note = "Logged $achievedTotal/$target. Targets held steady."
                )
            }
        }
    }

    /**
     * Manual offline coach adjustment: multiplier = 0.85f (Easier), 1.0f (Rebalance), 1.12f (Harder).
     */
    fun adjustRemainingDays(
        days: List<RoadPlanDay>,
        currentDayNumber: Int,
        multiplier: Float
    ): List<RoadPlanDay> = days.map { d ->
        if (d.dayNumber >= currentDayNumber && !d.isRestDay && !d.isMaxTest && !d.isCompleted) {
            d.copy(targetSets = d.targetSets.map { max(3, (it * multiplier).roundToInt()) })
        } else d
    }

    private fun findNextActionableDay(days: List<RoadPlanDay>, afterDay: Int): Int =
        days.firstOrNull { it.dayNumber > afterDay && !it.isCompleted }?.dayNumber
            ?: minOf(afterDay + 1, TOTAL_PLAN_DAYS)
}
