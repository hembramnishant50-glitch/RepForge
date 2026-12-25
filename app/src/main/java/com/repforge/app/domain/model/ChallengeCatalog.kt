package com.repforge.app.domain.model

import java.time.LocalDate
import kotlin.math.max

/**
 * Push-up challenge generators (100% offline, zero server dependency).
 */
object ChallengeCatalog {

    const val CHALLENGE_30_DAY_ID = "30d_pushup_challenge"

    val journeyMilestones: List<JourneyMilestone> = listOf(
        JourneyMilestone("base", "Home Base", 0),
        JourneyMilestone("park", "Park", 250),
        JourneyMilestone("beach", "Beach", 1000),
        JourneyMilestone("ridge", "Ridge", 2500),
        JourneyMilestone("summit", "Summit", 5000)
    )

    fun targetFor30Day(day: Int, maxPushUps: Int): Int {
        val clamped = day.coerceIn(1, 30)
        val base = max(10, (maxPushUps * 0.9f).toInt())
        val step = (clamped - 1) / 3
        return base + step * 3
    }

    fun dailyPushUpChallenge(date: LocalDate, maxPushUps: Int): DailyChallengeSpec {
        val seed = date.toEpochDay()
        val base = max(6, (maxPushUps * 0.6f).toInt())
        val variant = (((seed % 4) + 4) % 4).toInt()
        return when (variant) {
            0 -> DailyChallengeSpec(
                dateEpochDay = seed,
                title = "Pyramid Sets",
                description = "Three crisp push-up sets ramping up then down.",
                sets = listOf(
                    PlannedSet(ExerciseCatalog.STANDARD_ID, base, 45),
                    PlannedSet(ExerciseCatalog.STANDARD_ID, base + 4, 45),
                    PlannedSet(ExerciseCatalog.STANDARD_ID, base, 45)
                ),
                bonusXp = 50
            )
            1 -> DailyChallengeSpec(
                dateEpochDay = seed,
                title = "Volume Sprint",
                description = "Four short sets with quick 35s rest.",
                sets = listOf(
                    PlannedSet(ExerciseCatalog.STANDARD_ID, max(5, (base * 0.8f).toInt()), 35),
                    PlannedSet(ExerciseCatalog.STANDARD_ID, max(5, (base * 0.8f).toInt()), 35),
                    PlannedSet(ExerciseCatalog.STANDARD_ID, max(5, (base * 0.8f).toInt()), 35),
                    PlannedSet(ExerciseCatalog.STANDARD_ID, max(5, (base * 0.8f).toInt()), 35)
                ),
                bonusXp = 60
            )
            2 -> DailyChallengeSpec(
                dateEpochDay = seed,
                title = "Two-Set Burn",
                description = "Two focused high-effort push-up sets.",
                sets = listOf(
                    PlannedSet(ExerciseCatalog.STANDARD_ID, base + 3, 60),
                    PlannedSet(ExerciseCatalog.STANDARD_ID, base + 2, 60)
                ),
                bonusXp = 45
            )
            else -> DailyChallengeSpec(
                dateEpochDay = seed,
                title = "Steady Ladder",
                description = "Build cleanly across three ascending sets.",
                sets = listOf(
                    PlannedSet(ExerciseCatalog.STANDARD_ID, max(5, base - 2), 45),
                    PlannedSet(ExerciseCatalog.STANDARD_ID, base, 45),
                    PlannedSet(ExerciseCatalog.STANDARD_ID, base + 3, 50)
                ),
                bonusXp = 55
            )
        }
    }

    fun weeklyRouteSpec(maxPushUps: Int, thisWeekReps: Int): WeeklyRouteSpec {
        val target = max(100, (max(maxPushUps, 10) * 14))
        return WeeklyRouteSpec(
            title = "Weekly Volume Goal",
            description = "Complete $target push-ups this week to finish this route.",
            targetReps = target,
            achievedReps = thisWeekReps
        )
    }
}
