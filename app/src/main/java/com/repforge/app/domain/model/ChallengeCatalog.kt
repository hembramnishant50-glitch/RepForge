package com.repforge.app.domain.model

import java.time.DayOfWeek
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
        JourneyMilestone("summit", "Summit", 5000),
        JourneyMilestone("club10k", "10K Club", 10000),
        JourneyMilestone("club25k", "25K Vanguard", 25000),
        JourneyMilestone("club100k", "100K Immortal", 100000)
    )

    val seasonalMilestones: List<Pair<String, Int>> = listOf(
        "10K CLUB" to 10_000,
        "25K VANGUARD" to 25_000,
        "100K IMMORTAL" to 100_000
    )

    fun isWeekend(date: LocalDate = LocalDate.now()): Boolean =
        date.dayOfWeek == DayOfWeek.SATURDAY || date.dayOfWeek == DayOfWeek.SUNDAY

    fun daysUntilWeekend(date: LocalDate = LocalDate.now()): Int = when (date.dayOfWeek) {
        DayOfWeek.SATURDAY, DayOfWeek.SUNDAY -> 0
        DayOfWeek.FRIDAY -> 1
        DayOfWeek.THURSDAY -> 2
        DayOfWeek.WEDNESDAY -> 3
        DayOfWeek.TUESDAY -> 4
        DayOfWeek.MONDAY -> 5
        else -> 1
    }

    fun targetFor30Day(day: Int, maxPushUps: Int): Int {
        val clamped = day.coerceIn(1, 30)
        val base = max(10, (maxPushUps * 0.9f).toInt())
        val step = (clamped - 1) / 3
        return base + step * 3
    }

    fun buildPyramidSets(peak: Int): List<PlannedSet> {
        val p = peak.coerceIn(3, 12)
        val up = (1..p).toList()
        val down = (p - 1 downTo 1).toList()
        return (up + down).map { reps ->
            PlannedSet(
                exerciseId = ExerciseCatalog.STANDARD_ID,
                target = reps,
                restSeconds = (reps * 5).coerceIn(10, 60)
            )
        }
    }

    fun buildWeekendBossPlan(maxPushUps: Int): ActiveWorkoutPlan {
        val base = max(10, maxPushUps)
        val sets = listOf(
            PlannedSet(ExerciseCatalog.STANDARD_ID, (base * 1.1f).toInt().coerceAtLeast(12), 60),
            PlannedSet(ExerciseCatalog.STANDARD_ID, (base * 1.25f).toInt().coerceAtLeast(15), 60),
            PlannedSet(ExerciseCatalog.STANDARD_ID, (base * 1.0f).toInt().coerceAtLeast(10), 45),
            PlannedSet(ExerciseCatalog.STANDARD_ID, (base * 1.35f).toInt().coerceAtLeast(18), 60)
        )
        return ActiveWorkoutPlan(
            title = "WEEKEND BOSS GAUNTLET",
            subtitle = "Saturday–Sunday exclusive • +200 XP bonus",
            mode = WorkoutMode.WEEKEND_BOSS,
            sets = sets
        )
    }

    fun buildDeck(cardCount: Int = 12, seed: Long = System.currentTimeMillis()): List<DeckCard> {
        val ranks = listOf(
            "2" to 2, "3" to 3, "4" to 4, "5" to 5, "6" to 6, "7" to 7, "8" to 8,
            "9" to 9, "10" to 10, "J" to 11, "Q" to 12, "K" to 13, "A" to 14
        )
        val full = List(4) { ranks }.flatten().map { (label, value) -> DeckCard(label, value) }
        val rng = kotlin.random.Random(seed)
        return full.shuffled(rng).take(cardCount.coerceIn(5, 52))
    }

    /**
     * Bring Sally Up cue timeline for 180 seconds (~3 minutes), alternating DOWN holds & UP reps.
     */
    fun sallyUpCueIsDown(elapsedSeconds: Int): Boolean {
        val cycle = elapsedSeconds % 10
        return cycle in 0..5 // 6s DOWN hold, 4s UP lockout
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
