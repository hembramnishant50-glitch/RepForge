package com.repforge.app.domain.engine

import com.repforge.app.domain.model.ChartBarPoint
import com.repforge.app.domain.model.DayHeatmapCell
import com.repforge.app.domain.model.InsightCardData
import com.repforge.app.domain.model.ProgressSnapshot
import com.repforge.app.domain.model.TrendPoint
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

data class AnalyticsSessionRow(
    val id: Long,
    val finishedAtMillis: Long,
    val dateEpochDay: Long,
    val totalReps: Int,
    val durationSeconds: Int,
    val mode: String = ""
)

data class AnalyticsSetRow(
    val sessionId: Long,
    val dateEpochDay: Long,
    val completed: Int
)

/**
 * Pure push-up analytics engine computing stats, 12-week heatmap, progression bars, and insights
 * strictly from real saved sessions (zero fake data).
 */
object AnalyticsEngine {

    fun buildProgressSnapshot(
        sessions: List<AnalyticsSessionRow>,
        sets: List<AnalyticsSetRow>,
        today: LocalDate,
        currentStreak: Int,
        longestStreak: Int
    ): ProgressSnapshot {
        val todayEpoch = today.toEpochDay()
        val repsByDay = sessions.groupBy { it.dateEpochDay }
            .mapValues { entry -> entry.value.sumOf { it.totalReps } }

        val dailyBars = (6L downTo 0L).map { offset ->
            val d = today.minusDays(offset)
            val label = d.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(1).uppercase()
            ChartBarPoint(label = label, value = repsByDay[d.toEpochDay()] ?: 0)
        }

        val weeklyBars = (7L downTo 0L).map { weekOffset ->
            val weekEnd = today.minusDays(weekOffset * 7L)
            val weekStart = weekEnd.minusDays(6L)
            val vol = (weekStart.toEpochDay()..weekEnd.toEpochDay()).sumOf { repsByDay[it] ?: 0 }
            ChartBarPoint(label = "W${8 - weekOffset}", value = vol)
        }

        val monthlyBars = (6L downTo 0L).map { monthOffset ->
            val m = today.minusMonths(monthOffset)
            val vol = sessions.filter {
                val d = LocalDate.ofEpochDay(it.dateEpochDay)
                d.year == m.year && d.month == m.month
            }.sumOf { it.totalReps }
            val label = m.month.getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(3).uppercase()
            ChartBarPoint(label = label, value = vol)
        }

        val heatmapMax = ((todayEpoch - 83L)..todayEpoch).maxOfOrNull { repsByDay[it] ?: 0 } ?: 0
        val heatmap = (83L downTo 0L).map { offset ->
            val epoch = todayEpoch - offset
            val vol = repsByDay[epoch] ?: 0
            val level = when {
                vol <= 0 -> 0
                heatmapMax <= 0 -> 1
                vol >= heatmapMax * 0.75 -> 4
                vol >= heatmapMax * 0.50 -> 3
                vol >= heatmapMax * 0.25 -> 2
                else -> 1
            }
            DayHeatmapCell(epochDay = epoch, totalVolume = vol, level = level)
        }

        val pbTrend = sets.filter { it.completed > 0 }
            .groupBy { it.dateEpochDay }
            .toSortedMap()
            .map { (epoch, daySets) ->
                val d = LocalDate.ofEpochDay(epoch)
                TrendPoint(epoch, "${d.monthValue}/${d.dayOfMonth}", daySets.maxOf { it.completed })
            }.takeLast(12)

        val amrapTrend = sessions.filter { it.mode == "AMRAP" && it.totalReps > 0 }
            .groupBy { it.dateEpochDay }
            .toSortedMap()
            .map { (epoch, daySessions) ->
                val d = LocalDate.ofEpochDay(epoch)
                TrendPoint(epoch, "${d.monthValue}/${d.dayOfMonth}", daySessions.maxOf { it.totalReps })
            }.takeLast(12)

        val thisWeekReps = ((todayEpoch - 6L)..todayEpoch).sumOf { repsByDay[it] ?: 0 }
        val lastWeekReps = ((todayEpoch - 13L)..(todayEpoch - 7L)).sumOf { repsByDay[it] ?: 0 }
        val thisMonthReps = sessions.filter {
            val d = LocalDate.ofEpochDay(it.dateEpochDay)
            d.year == today.year && d.month == today.month
        }.sumOf { it.totalReps }

        val activeDaysLast30 = ((todayEpoch - 29L)..todayEpoch).count { (repsByDay[it] ?: 0) > 0 }
        val consistencyPct = ((activeDaysLast30 * 100f) / 30f).toInt().coerceIn(0, 100)
        val totalActiveDays = repsByDay.count { it.value > 0 }
        val totalReps = sessions.sumOf { it.totalReps }
        val avgPerActive = if (totalActiveDays > 0) totalReps / totalActiveDays else 0

        val bestDayEntry = repsByDay.maxByOrNull { it.value }

        val insights = buildList {
            if (sessions.isEmpty()) {
                add(InsightCardData("START", "Complete your first push-up set to unlock real insights and trends."))
            } else {
                val deltaMsg = if (lastWeekReps == 0 && thisWeekReps > 0) {
                    "You're up 100% from last week — keep the momentum going!"
                } else if (thisWeekReps >= lastWeekReps) {
                    val pct = if (lastWeekReps > 0) (((thisWeekReps - lastWeekReps) * 100f) / lastWeekReps).toInt() else 100
                    "You're up $pct% vs last week ($thisWeekReps vs $lastWeekReps reps)."
                } else {
                    "This week is at $thisWeekReps reps vs $lastWeekReps last week. One strong session closes the gap."
                }
                add(InsightCardData("UP", deltaMsg))
                add(
                    InsightCardData(
                        "TRY",
                        "You trained $consistencyPct% of days this month. Aim for consistent short sessions to build the habit."
                    )
                )
                if (bestDayEntry != null) {
                    val dow = LocalDate.ofEpochDay(bestDayEntry.key)
                        .dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())
                    add(
                        InsightCardData(
                            "NOTE",
                            "$dow is your strongest day so far with ${bestDayEntry.value} push-ups."
                        )
                    )
                }
            }
        }

        return ProgressSnapshot(
            dailyBars = dailyBars,
            weeklyBars = weeklyBars,
            monthlyBars = monthlyBars,
            heatmap = heatmap,
            pbTrend = pbTrend,
            amrapTrend = amrapTrend,
            insights = insights,
            totalReps = totalReps,
            totalWorkouts = sessions.size,
            totalDurationSeconds = sessions.sumOf { it.durationSeconds },
            thisWeekReps = thisWeekReps,
            lastWeekReps = lastWeekReps,
            thisMonthReps = thisMonthReps,
            consistencyPercent = consistencyPct,
            avgRepsPerActiveDay = avgPerActive,
            bestDayReps = bestDayEntry?.value ?: 0,
            bestDayEpoch = bestDayEntry?.key,
            currentStreak = currentStreak,
            longestStreak = longestStreak
        )
    }
}
