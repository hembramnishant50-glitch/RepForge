package com.repforge.app

import com.repforge.app.data.backup.BackupSerializer
import com.repforge.app.data.backup.RepForgeBackup
import com.repforge.app.data.local.WorkoutSessionEntity
import com.repforge.app.data.prefs.UserPrefsData
import com.repforge.app.domain.engine.XpEngine
import com.repforge.app.domain.model.BadgeId
import com.repforge.app.domain.model.CompletedSetSnapshot
import com.repforge.app.domain.model.ExerciseCatalog
import com.repforge.app.domain.model.WorkoutMode
import com.repforge.app.ui.components.formatTime12Hour
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class XpAndBackupTest {

    @Test
    fun catalogContainsOnlyPushUp() {
        assertEquals(1, ExerciseCatalog.all.size)
        assertEquals(ExerciseCatalog.STANDARD_ID, ExerciseCatalog.all.single().id)
    }

    @Test
    fun xpCurveRanksAndBadgesWork() {
        assertEquals(1, XpEngine.levelFromXp(0))
        assertEquals("ROOKIE", XpEngine.rankTitle(1))
        assertEquals("CENTURION", XpEngine.rankTitle(10))

        val xp = XpEngine.calculateSessionXp(
            completedSets = listOf(CompletedSetSnapshot(0, ExerciseCatalog.STANDARD_ID, 15, 15, 40)),
            mode = WorkoutMode.DAILY_CHALLENGE,
            newRecordCount = 1
        )
        assertTrue(xp >= 100)

        val badges = XpEngine.evaluateUnlockedBadges(
            XpEngine.BadgeContext(
                totalWorkouts = 1,
                totalReps = 120,
                longestStreak = 7,
                maxPushUpsInSingleSession = 100,
                ghostWins = 1,
                maxTestsCompleted = 1,
                completed30DayChallenge = true
            )
        )
        assertTrue(badges.contains(BadgeId.FIRST_FORGE))
        assertTrue(badges.contains(BadgeId.REPS_50))
        assertTrue(badges.contains(BadgeId.REPS_100))
        assertTrue(badges.contains(BadgeId.STREAK_7))
        assertTrue(badges.contains(BadgeId.CENTURY_SET))
        assertTrue(badges.contains(BadgeId.DAY_30_FINISHER))
    }

    @Test
    fun twelveHourAmPmFormattingIsExact() {
        assertEquals("12:00 AM", formatTime12Hour(0, 0))
        assertEquals("9:05 AM", formatTime12Hour(9, 5))
        assertEquals("12:00 PM", formatTime12Hour(12, 0))
        assertEquals("7:00 PM", formatTime12Hour(19, 0))
        assertEquals("11:45 PM", formatTime12Hour(23, 45))
    }

    @Test
    fun backupSummaryAndCsvExportWork() {
        val session = WorkoutSessionEntity(
            id = 7,
            title = "DAY 1 TRAINING",
            mode = WorkoutMode.ROAD_TO_100.name,
            startedAtMillis = 1000L,
            finishedAtMillis = 2000L,
            dateEpochDay = 20000L,
            durationSeconds = 120,
            totalReps = 17,
            totalHoldSeconds = 0,
            xpEarned = 60
        )
        val sets = listOf(
            com.repforge.app.data.local.WorkoutSetEntity(1, 7, 20000L, ExerciseCatalog.STANDARD_ID, 0, 6, 6, 30),
            com.repforge.app.data.local.WorkoutSetEntity(2, 7, 20000L, ExerciseCatalog.STANDARD_ID, 1, 6, 6, 30),
            com.repforge.app.data.local.WorkoutSetEntity(3, 7, 20000L, ExerciseCatalog.STANDARD_ID, 2, 5, 5, 30)
        )
        val backup = RepForgeBackup(
            preferences = UserPrefsData(onboardingCompleted = true, totalXp = 300),
            sessions = listOf(session),
            sets = sets,
            personalRecords = emptyList(),
            roadPlanDays = emptyList(),
            challengeProgress = emptyList(),
            unlockedBadges = emptyList()
        )
        val summary = BackupSerializer.summarize(backup)
        assertEquals(1, summary.workoutsCount)
        assertEquals(17, summary.totalReps)
        assertEquals(2, summary.level)
        assertTrue(summary.formatLabel().contains("17 reps"))

        val csv = BackupSerializer.exportCsv(listOf(session), sets)
        assertTrue(csv.startsWith("date,title,mode,total_reps,duration_seconds,xp_earned,quality,set_splits"))
        assertTrue(csv.contains("\"6/6 / 6/6 / 5/5\""))
    }

    @Test
    fun backupRoundTripAndValidation() {
        val sample = RepForgeBackup(
            preferences = UserPrefsData(onboardingCompleted = true, displayName = "Nishant", maxPushUps = 25, totalXp = 700),
            sessions = listOf(
                WorkoutSessionEntity(
                    id = 1,
                    title = "DAY 1 TRAINING",
                    mode = WorkoutMode.ROAD_TO_100.name,
                    startedAtMillis = 1000L,
                    finishedAtMillis = 2000L,
                    dateEpochDay = 20000L,
                    durationSeconds = 300,
                    totalReps = 45,
                    totalHoldSeconds = 0,
                    xpEarned = 140
                )
            ),
            sets = emptyList(),
            personalRecords = emptyList(),
            roadPlanDays = emptyList(),
            challengeProgress = emptyList(),
            unlockedBadges = emptyList()
        )
        val json = BackupSerializer.encode(sample)
        val decoded = BackupSerializer.decode(json)
        assertTrue(decoded.isSuccess)
        assertEquals(45, decoded.getOrThrow().sessions.first().totalReps)
        assertEquals("Nishant", decoded.getOrThrow().preferences.displayName)
        assertTrue(BackupSerializer.decode("{\"app\":\"Other\"}").isFailure)
        assertTrue(BackupSerializer.decode("{\"app\":\"RepForge\",\"schemaVersion\":1}").isFailure)
        assertTrue(BackupSerializer.decode("").isFailure)
    }
}
