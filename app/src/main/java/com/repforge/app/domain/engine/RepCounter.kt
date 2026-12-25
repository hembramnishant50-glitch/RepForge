package com.repforge.app.domain.engine

/**
 * Pure rep counting engine guaranteeing strict invariants:
 * - One tap event increments count by EXACTLY 1.
 * - Optional debounce protects against accidental double-hardware triggers while allowing rapid human taps.
 * - Undo decrements by 1 and floors at 0.
 */
class RepCounter(
    initialCount: Int = 0,
    private val minTapIntervalMs: Long = 0L
) {
    var count: Int = initialCount.coerceAtLeast(0)
        private set

    private var lastTapTimestampMs: Long = Long.MIN_VALUE

    /**
     * Adds exactly 1 rep. Returns true if accepted, false if ignored by optional debounce.
     */
    fun tap(timestampMs: Long = System.currentTimeMillis()): Boolean {
        if (minTapIntervalMs > 0L && lastTapTimestampMs != Long.MIN_VALUE) {
            if (timestampMs - lastTapTimestampMs < minTapIntervalMs) {
                return false
            }
        }
        lastTapTimestampMs = timestampMs
        count += 1
        return true
    }

    /**
     * Undoes the last rep. Floors at 0. Returns true if count actually decreased.
     */
    fun undo(): Boolean {
        if (count <= 0) return false
        count -= 1
        return true
    }

    fun setCount(newCount: Int) {
        count = newCount.coerceAtLeast(0)
    }

    fun reset() {
        count = 0
        lastTapTimestampMs = Long.MIN_VALUE
    }
}

/**
 * Debounced finite-state machine for hands-free proximity sensor push-up counting.
 *
 * A single rep is counted ONLY when a full downward-and-upward cycle completes:
 *   FAR -> NEAR (chest lowers near sensor) -> FAR (chest presses back up)
 * guarded by:
 *   - minimum dwell in NEAR state (minNearDurationMs) to reject shadows/hand flicks
 *   - minimum cooldown between counted reps (cooldownMs) to prevent double counts
 */
class ProximityRepDetector(
    private val nearThresholdCm: Float = 3.0f,
    private val minNearDurationMs: Long = 120L,
    private val cooldownMs: Long = 550L
) {
    private enum class Phase { FAR, NEAR }

    private var phase: Phase = Phase.FAR
    private var nearEnteredAtMs: Long = 0L
    private var lastRepCountedAtMs: Long = Long.MIN_VALUE
    private var maxReportedRangeCm: Float = 5.0f

    fun configureSensorRange(maxRangeCm: Float) {
        if (maxRangeCm > 0f) {
            maxReportedRangeCm = maxRangeCm
        }
    }

    /**
     * Process a proximity sensor reading.
     * Returns true EXACTLY ONCE when a valid rep cycle finishes.
     */
    fun onReading(distanceCm: Float, timestampMs: Long): Boolean {
        val effectiveThreshold = minOf(nearThresholdCm, maxReportedRangeCm * 0.6f).coerceAtLeast(0.5f)
        val isNear = distanceCm < effectiveThreshold

        return when (phase) {
            Phase.FAR -> {
                if (isNear) {
                    phase = Phase.NEAR
                    nearEnteredAtMs = timestampMs
                }
                false
            }
            Phase.NEAR -> {
                if (!isNear) {
                    val dwellMs = timestampMs - nearEnteredAtMs
                    val sinceLastRep = if (lastRepCountedAtMs == Long.MIN_VALUE) Long.MAX_VALUE
                    else timestampMs - lastRepCountedAtMs
                    phase = Phase.FAR
                    if (dwellMs >= minNearDurationMs && sinceLastRep >= cooldownMs) {
                        lastRepCountedAtMs = timestampMs
                        true
                    } else {
                        false
                    }
                } else {
                    false
                }
            }
        }
    }

    fun isCurrentlyNear(): Boolean = phase == Phase.NEAR

    fun reset() {
        phase = Phase.FAR
        nearEnteredAtMs = 0L
        lastRepCountedAtMs = Long.MIN_VALUE
    }
}
