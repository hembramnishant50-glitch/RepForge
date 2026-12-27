package com.repforge.app

import com.repforge.app.share.RecordsCardData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecordsCardDataTest {

    @Test
    fun deckTimeFormatsZeroAsDashAndValidAsMinutesSeconds() {
        val zero = sampleData(bestDeckSeconds = 0)
        assertEquals("—", zero.formatDeckTime())

        val valid = sampleData(bestDeckSeconds = 185)
        assertEquals("03:05", valid.formatDeckTime())
    }

    @Test
    fun shareCaptionIncludesAllRealRecordsAndSkipsZeroOptionalLines() {
        val empty = sampleData(
            bestDayReps = 0,
            bestAmrap60 = 0,
            bestAmrap120 = 0,
            bestAmrap180 = 0,
            bestDeckSeconds = 0
        )
        val emptyCaption = empty.formatShareCaption()
        assertTrue(emptyCaption.contains("Best Set: 42 reps"))
        assertTrue(emptyCaption.contains("Lifetime: 1250 reps"))
        assertTrue(emptyCaption.contains("Best Streak: 14d"))
        assertFalse(emptyCaption.contains("Best Day:"))
        assertFalse(emptyCaption.contains("AMRAP"))
        assertFalse(emptyCaption.contains("Best Deck:"))

        val full = sampleData(
            bestDayReps = 120,
            bestAmrap60 = 35,
            bestAmrap120 = 58,
            bestAmrap180 = 80,
            bestDeckSeconds = 420
        )
        val fullCaption = full.formatShareCaption()
        assertTrue(fullCaption.contains("Best Day: 120 reps (DEC 25)"))
        assertTrue(fullCaption.contains("AMRAP 1m/2m/3m: 35 / 58 / 80"))
        assertTrue(fullCaption.contains("Best Deck: 07:00"))
        assertTrue(fullCaption.contains("Badges 9/24"))
    }

    private fun sampleData(
        bestDayReps: Int = 100,
        bestAmrap60: Int = 30,
        bestAmrap120: Int = 50,
        bestAmrap180: Int = 70,
        bestDeckSeconds: Int = 300
    ) = RecordsCardData(
        displayName = "Nishant",
        level = 4,
        rankTitle = "IRON",
        dateLabel = "DEC 27, 2026",
        bestSingleSet = 42,
        lifetimeReps = 1250,
        currentStreak = 7,
        longestStreak = 14,
        bestDayReps = bestDayReps,
        bestDayDateLabel = "DEC 25",
        totalWorkouts = 22,
        consistencyPercent = 73,
        bestAmrap60 = bestAmrap60,
        bestAmrap120 = bestAmrap120,
        bestAmrap180 = bestAmrap180,
        bestDeckSeconds = bestDeckSeconds,
        completed30Days = 12,
        unlockedBadges = 9,
        totalBadges = 24
    )
}
