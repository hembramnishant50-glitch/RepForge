package com.repforge.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.widget.RemoteViews
import com.repforge.app.MainActivity
import com.repforge.app.R
import com.repforge.app.RepForgeApp
import com.repforge.app.domain.engine.PlanProgressionEngine
import com.repforge.app.domain.engine.StreakEngine
import com.repforge.app.domain.engine.XpEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

data class WidgetStats(
    val streak: Int,
    val level: Int,
    val todayReps: Int,
    val goal: Int,
    val pct: Int,
    val bestSet: Int,
    val weekTotal: Int,
    val weekDays: List<WidgetGraphicRenderer.DayPoint>,
    val planDayNumber: Int,
    val planIsRest: Boolean,
    val planIsMaxTest: Boolean,
    val planSetsLabel: String,
    val planProgressFraction: Float
)

class RepForgeWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        updateAsync(context, appWidgetManager, appWidgetIds) { buildFullViews(context, it) }
    }

    companion object {
        const val EXTRA_LAUNCH_ACTION = "com.repforge.app.LAUNCH_ACTION"
        const val ACTION_QUICK_PUSHUP = "quick_pushup"
        const val ACTION_TODAYS_PLAN = "todays_plan"
        const val ACTION_GHOST_MODE = "ghost_mode"

        internal fun AppWidgetProvider.updateAsync(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray,
            builder: (WidgetStats) -> RemoteViews
        ) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val stats = readWidgetStats(context)
                    val views = builder(stats)
                    appWidgetIds.forEach { appWidgetManager.updateAppWidget(it, views) }
                } finally {
                    pendingResult.finish()
                }
            }
        }

        fun refreshAll(context: Context) {
            CoroutineScope(Dispatchers.IO).launch {
                val manager = AppWidgetManager.getInstance(context)
                val providers = listOf(
                    RepForgeWidgetProvider::class.java to { s: WidgetStats -> buildFullViews(context, s) },
                    RepForgeCompactWidgetProvider::class.java to { s: WidgetStats -> buildCompactViews(context, s) },
                    RepForgeRingWidgetProvider::class.java to { s: WidgetStats -> buildRingViews(context, s) },
                    RepForgeDarkStreakWidgetProvider::class.java to { s: WidgetStats -> buildDarkViews(context, s) },
                    RepForgeWeeklyWidgetProvider::class.java to { s: WidgetStats -> buildWeeklyViews(context, s) },
                    RepForgeTodayPlanWidgetProvider::class.java to { s: WidgetStats -> buildPlanViews(context, s) },
                    RepForgeQuickLogWidgetProvider::class.java to { s: WidgetStats -> buildQuickLogViews(context, s) }
                )
                val active = providers.mapNotNull { (cls, builder) ->
                    val ids = manager.getAppWidgetIds(ComponentName(context, cls))
                    if (ids.isEmpty()) null else ids to builder
                }
                if (active.isEmpty()) return@launch
                val stats = readWidgetStats(context)
                active.forEach { (ids, builder) ->
                    val views = builder(stats)
                    ids.forEach { manager.updateAppWidget(it, views) }
                }
            }
        }

        private fun launchPendingIntent(context: Context, requestCode: Int, action: String?): PendingIntent {
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                if (action != null) putExtra(EXTRA_LAUNCH_ACTION, action)
            }
            return PendingIntent.getActivity(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        suspend fun readWidgetStats(context: Context): WidgetStats {
            val app = context.applicationContext as RepForgeApp
            val repo = app.container.repository
            val prefs = repo.getPrefsOnce()
            val sessions = repo.sessionsFlow.first()
            val records = repo.recordsFlow.first()
            val planDays = repo.planDaysFlow.first()

            val today = LocalDate.now()
            val todayEpoch = today.toEpochDay()
            val repsByDay = sessions.groupBy { it.dateEpochDay }
                .mapValues { entry -> entry.value.sumOf { it.totalReps } }

            val streak = StreakEngine.computeStreak(
                workoutEpochDays = sessions.map { it.dateEpochDay }.toSet(),
                todayEpochDay = todayEpoch,
                trainingDaysOfWeek = PlanProgressionEngine.trainingDaySlots(prefs.daysPerWeek),
                startingFreezeTokens = (StreakEngine.INITIAL_FREEZE_TOKENS + prefs.bonusFreezeTokens)
                    .coerceAtMost(StreakEngine.MAX_FREEZE_TOKENS)
            ).currentStreak

            val todayReps = repsByDay[todayEpoch] ?: 0
            val goal = prefs.dailyRepGoal.coerceAtLeast(1)
            val pct = ((todayReps * 100f) / goal).toInt().coerceIn(0, 100)
            val level = XpEngine.levelFromXp(prefs.totalXp)
            val bestSet = records.maxOfOrNull { it.bestSingleSet } ?: prefs.maxPushUps

            val weekDays = (6L downTo 0L).map { offset ->
                val d = today.minusDays(offset)
                val label = d.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(1).uppercase()
                WidgetGraphicRenderer.DayPoint(
                    label = label,
                    reps = repsByDay[d.toEpochDay()] ?: 0,
                    isToday = offset == 0L
                )
            }
            val weekTotal = weekDays.sumOf { it.reps }

            val currentDay = planDays.firstOrNull { it.dayNumber == prefs.currentPlanDayNumber }
                ?: planDays.firstOrNull { !it.isCompleted }
                ?: planDays.lastOrNull()
            val actionable = planDays.filter { !it.isRestDay }
            val completedActionable = actionable.count { it.isCompleted }
            val planFrac = if (actionable.isEmpty()) 0f else completedActionable.toFloat() / actionable.size
            val setsLabel = when {
                currentDay == null -> "ROAD TO 100"
                currentDay.isRestDay -> "RECOVERY • LIGHT MOBILITY"
                currentDay.isMaxTest -> "MAX UNBROKEN SET TEST"
                else -> "SETS: ${currentDay.targetSets.joinToString(" • ")}"
            }

            return WidgetStats(
                streak = streak,
                level = level,
                todayReps = todayReps,
                goal = goal,
                pct = pct,
                bestSet = bestSet,
                weekTotal = weekTotal,
                weekDays = weekDays,
                planDayNumber = currentDay?.dayNumber ?: 1,
                planIsRest = currentDay?.isRestDay == true,
                planIsMaxTest = currentDay?.isMaxTest == true,
                planSetsLabel = setsLabel,
                planProgressFraction = planFrac.coerceIn(0f, 1f)
            )
        }

        fun buildFullViews(context: Context, stats: WidgetStats): RemoteViews {
            return RemoteViews(context.packageName, R.layout.widget_repforge).apply {
                setOnClickPendingIntent(R.id.widget_root, launchPendingIntent(context, 10, null))
                setOnClickPendingIntent(R.id.widget_quick_btn, launchPendingIntent(context, 11, ACTION_QUICK_PUSHUP))
                setTextViewText(R.id.widget_streak, stats.streak.toString())
                setTextViewText(R.id.widget_level, "LV ${stats.level}")
                setProgressBar(R.id.widget_progress, 100, stats.pct, false)
                setTextViewText(R.id.widget_today, "${stats.todayReps} / ${stats.goal} REPS TODAY")
                setTextViewText(R.id.widget_pct, "${stats.pct}%")
            }
        }

        fun buildCompactViews(context: Context, stats: WidgetStats): RemoteViews {
            return RemoteViews(context.packageName, R.layout.widget_repforge_compact).apply {
                setOnClickPendingIntent(R.id.widget_compact_root, launchPendingIntent(context, 20, null))
                setOnClickPendingIntent(R.id.widget_compact_quick_btn, launchPendingIntent(context, 21, ACTION_QUICK_PUSHUP))
                setTextViewText(R.id.widget_compact_streak, "${stats.streak}D")
                setTextViewText(R.id.widget_compact_sub, "STREAK • ${stats.todayReps}/${stats.goal}")
            }
        }

        fun buildRingViews(context: Context, stats: WidgetStats): RemoteViews {
            val ringBitmap = WidgetGraphicRenderer.renderProgressRing(
                context = context,
                progress = stats.pct / 100f,
                primaryColor = Color.BLACK,
                trackColor = Color.parseColor("#E6E6E6"),
                sizeDp = 104f,
                strokeDp = 7.5f
            )
            return RemoteViews(context.packageName, R.layout.widget_repforge_ring).apply {
                setOnClickPendingIntent(R.id.widget_ring_root, launchPendingIntent(context, 30, null))
                setOnClickPendingIntent(R.id.widget_ring_quick_btn, launchPendingIntent(context, 31, ACTION_QUICK_PUSHUP))
                setImageViewBitmap(R.id.widget_ring_image, ringBitmap)
                setTextViewText(R.id.widget_ring_reps, stats.todayReps.toString())
                setTextViewText(R.id.widget_ring_goal, "OF ${stats.goal}")
                setTextViewText(
                    R.id.widget_ring_caption,
                    if (stats.pct >= 100) "GOAL COMPLETE" else "TODAY'S GOAL"
                )
            }
        }

        fun buildDarkViews(context: Context, stats: WidgetStats): RemoteViews {
            val dotsBitmap = WidgetGraphicRenderer.renderWeekDots(
                context = context,
                days = stats.weekDays,
                isDark = true,
                widthDp = 148f,
                heightDp = 34f
            )
            return RemoteViews(context.packageName, R.layout.widget_repforge_dark).apply {
                setOnClickPendingIntent(R.id.widget_dark_root, launchPendingIntent(context, 40, ACTION_QUICK_PUSHUP))
                setTextViewText(R.id.widget_dark_streak, stats.streak.toString())
                setTextViewText(R.id.widget_dark_sub, if (stats.streak == 1) "DAY" else "DAYS")
                setImageViewBitmap(R.id.widget_dark_week_dots, dotsBitmap)
            }
        }

        fun buildWeeklyViews(context: Context, stats: WidgetStats): RemoteViews {
            val chartBitmap = WidgetGraphicRenderer.renderWeeklyCapsules(
                context = context,
                days = stats.weekDays,
                isDark = false,
                widthDp = 300f,
                heightDp = 64f
            )
            return RemoteViews(context.packageName, R.layout.widget_repforge_weekly).apply {
                setOnClickPendingIntent(R.id.widget_weekly_root, launchPendingIntent(context, 50, null))
                setOnClickPendingIntent(R.id.widget_weekly_quick_btn, launchPendingIntent(context, 51, ACTION_QUICK_PUSHUP))
                setTextViewText(R.id.widget_weekly_total, stats.weekTotal.toString())
                setImageViewBitmap(R.id.widget_weekly_chart, chartBitmap)
                setTextViewText(
                    R.id.widget_weekly_footer,
                    "STREAK ${stats.streak}D   •   BEST ${stats.bestSet}   •   GOAL ${stats.pct}%"
                )
            }
        }

        fun buildPlanViews(context: Context, stats: WidgetStats): RemoteViews {
            val ringBitmap = WidgetGraphicRenderer.renderProgressRing(
                context = context,
                progress = stats.planProgressFraction.coerceAtLeast(if (stats.pct > 0) stats.pct / 100f else 0f),
                primaryColor = Color.BLACK,
                trackColor = Color.parseColor("#E6E6E6"),
                sizeDp = 44f,
                strokeDp = 4f
            )
            val title = when {
                stats.planIsRest -> "DAY ${stats.planDayNumber} • REST DAY"
                stats.planIsMaxTest -> "DAY ${stats.planDayNumber} • MAX TEST"
                else -> "DAY ${stats.planDayNumber} • ROAD TO 100"
            }
            return RemoteViews(context.packageName, R.layout.widget_repforge_plan).apply {
                setOnClickPendingIntent(R.id.widget_plan_root, launchPendingIntent(context, 60, null))
                setOnClickPendingIntent(R.id.widget_plan_start_btn, launchPendingIntent(context, 61, ACTION_TODAYS_PLAN))
                setImageViewBitmap(R.id.widget_plan_ring, ringBitmap)
                setTextViewText(R.id.widget_plan_day_num, "D${stats.planDayNumber}")
                setTextViewText(R.id.widget_plan_title, title)
                setTextViewText(R.id.widget_plan_sets, stats.planSetsLabel)
            }
        }

        private fun quickLogPendingIntent(context: Context, requestCode: Int, reps: Int): PendingIntent {
            val intent = Intent(context, QuickLogWidgetReceiver::class.java).apply {
                putExtra("reps", reps)
            }
            return PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        fun buildQuickLogViews(context: Context, stats: WidgetStats): RemoteViews {
            return RemoteViews(context.packageName, R.layout.widget_repforge_quicklog).apply {
                setOnClickPendingIntent(R.id.widget_ql_root, launchPendingIntent(context, 70, null))
                setOnClickPendingIntent(R.id.widget_ql_plus5, quickLogPendingIntent(context, 71, 5))
                setOnClickPendingIntent(R.id.widget_ql_plus10, quickLogPendingIntent(context, 72, 10))
                setTextViewText(R.id.widget_ql_today, stats.todayReps.toString())
            }
        }
    }
}

class RepForgeQuickLogWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        with(RepForgeWidgetProvider) {
            updateAsync(context, appWidgetManager, appWidgetIds) { buildQuickLogViews(context, it) }
        }
    }
}

class QuickLogWidgetReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        val reps = intent.getIntExtra("reps", 5).coerceIn(1, 50)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as RepForgeApp
                app.container.repository.logQuickMicroSet(reps, "QUICK LOG (+$reps)")
                RepForgeWidgetProvider.refreshAll(context)
            } finally {
                pending.finish()
            }
        }
    }
}

class RepForgeCompactWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        with(RepForgeWidgetProvider) {
            updateAsync(context, appWidgetManager, appWidgetIds) { buildCompactViews(context, it) }
        }
    }
}

class RepForgeRingWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        with(RepForgeWidgetProvider) {
            updateAsync(context, appWidgetManager, appWidgetIds) { buildRingViews(context, it) }
        }
    }
}

class RepForgeDarkStreakWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        with(RepForgeWidgetProvider) {
            updateAsync(context, appWidgetManager, appWidgetIds) { buildDarkViews(context, it) }
        }
    }
}

class RepForgeWeeklyWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        with(RepForgeWidgetProvider) {
            updateAsync(context, appWidgetManager, appWidgetIds) { buildWeeklyViews(context, it) }
        }
    }
}

class RepForgeTodayPlanWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        with(RepForgeWidgetProvider) {
            updateAsync(context, appWidgetManager, appWidgetIds) { buildPlanViews(context, it) }
        }
    }
}
