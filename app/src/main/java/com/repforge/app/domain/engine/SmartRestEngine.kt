package com.repforge.app.domain.engine

data class SmartRestResult(
    val restSeconds: Int,
    val adjustmentDelta: Int, // -10, 0, or +15
    val note: String?
)

/**
 * Dynamically adjusts rest timer based on set completion & pacing.
 */
object SmartRestEngine {
    const val FREEZE_COST_XP = 500

    fun suggestRestSeconds(
        baseRestSeconds: Int,
        targetReps: Int,
        completedReps: Int,
        durationSeconds: Int
    ): SmartRestResult {
        val base = baseRestSeconds.coerceIn(15, 180)
        if (targetReps <= 0 || completedReps <= 0) {
            return SmartRestResult(base, 0, null)
        }
        val secPerRep = durationSeconds.toFloat() / completedReps.coerceAtLeast(1)
        return when {
            completedReps > targetReps && secPerRep <= 3.0f -> SmartRestResult(
                restSeconds = (base - 10).coerceAtLeast(15),
                adjustmentDelta = -10,
                note = "AUTO -10S (STRONG PACE)"
            )
            completedReps < targetReps || secPerRep >= 5.0f -> SmartRestResult(
                restSeconds = (base + 15).coerceAtMost(180),
                adjustmentDelta = 15,
                note = "AUTO +15S (EXTRA RECOVERY)"
            )
            else -> SmartRestResult(base, 0, null)
        }
    }
}
