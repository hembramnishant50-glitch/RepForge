package com.repforge.app

import com.repforge.app.domain.engine.ProximityRepDetector
import com.repforge.app.domain.engine.RepCounter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RepCounterTest {

    @Test
    fun oneTapAddsExactlyOneRep() {
        val counter = RepCounter()
        assertEquals(0, counter.count)
        assertTrue(counter.tap(1000L))
        assertEquals(1, counter.count)
        assertTrue(counter.tap(1050L))
        assertEquals(2, counter.count)
        repeat(8) { counter.tap(2000L + it * 50L) }
        assertEquals(10, counter.count)
    }

    @Test
    fun undoDecrementsByOneAndFloorsAtZero() {
        val counter = RepCounter(initialCount = 2)
        assertTrue(counter.undo())
        assertEquals(1, counter.count)
        assertTrue(counter.undo())
        assertEquals(0, counter.count)
        assertFalse(counter.undo())
        assertEquals(0, counter.count)
    }

    @Test
    fun optionalDebounceIgnoresTooRapidDoubleTrigger() {
        val counter = RepCounter(minTapIntervalMs = 150L)
        assertTrue(counter.tap(1000L))
        assertFalse(counter.tap(1080L)) // too fast
        assertEquals(1, counter.count)
        assertTrue(counter.tap(1200L))
        assertEquals(2, counter.count)
    }

    @Test
    fun proximityDetectorCountsSingleFullCycle() {
        val detector = ProximityRepDetector(
            nearThresholdCm = 3f,
            minNearDurationMs = 100L,
            cooldownMs = 500L
        )
        detector.configureSensorRange(5f)

        assertFalse(detector.onReading(5f, 0L))    // FAR
        assertFalse(detector.onReading(0f, 100L))  // enter NEAR
        assertFalse(detector.onReading(0f, 250L))  // stay NEAR
        assertTrue(detector.onReading(5f, 350L))   // return FAR -> REP #1
        assertFalse(detector.onReading(5f, 500L))  // staying FAR -> no duplicate
    }

    @Test
    fun proximityDetectorRejectsQuickFlickAndCooldownDoubleCount() {
        val detector = ProximityRepDetector(
            nearThresholdCm = 3f,
            minNearDurationMs = 120L,
            cooldownMs = 600L
        )
        detector.configureSensorRange(5f)

        // Flick shorter than minNearDurationMs
        assertFalse(detector.onReading(0f, 100L))
        assertFalse(detector.onReading(5f, 150L)) // only 50ms dwell -> ignored

        // Valid rep
        assertFalse(detector.onReading(0f, 500L))
        assertTrue(detector.onReading(5f, 700L))

        // Too soon after previous rep (inside 600ms cooldown)
        assertFalse(detector.onReading(0f, 850L))
        assertFalse(detector.onReading(5f, 1050L)) // only 350ms since rep #1

        // Valid next rep after cooldown
        assertFalse(detector.onReading(0f, 1400L))
        assertTrue(detector.onReading(5f, 1600L))
    }
}
