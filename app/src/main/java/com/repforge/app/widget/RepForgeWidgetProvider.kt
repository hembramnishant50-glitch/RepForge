package com.repforge.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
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

class RepForgeWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val views = buildFullViews(context)
                appWidgetIds.forEach { appWidgetManager.updateAppWidget(it, views) }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val EXTRA_LAUNCH_ACTION = "com.repforge.app.LAUNCH_ACTION"
        const val ACTION_QUICK_PUSHUP = "quick_pushup"
        const val ACTION_TODAYS_PLAN = "todays_plan"
        const val ACTION_GHOST_MODE = "ghost_mode"

        fun refreshAll(context: Context) {
            CoroutineScope(Dispatchers.IO).launch {
                val manager = AppWidgetManager.getInstance(context)
                val fullIds = manager.getAppWidgetIds(
                    ComponentName(context, RepForgeWidgetProvider::class.java)
                )
                if (fullIds.isNotEmpty()) {
                    val views = buildFullViews(context)
                    fullIds.forEach { manager.updateAppWidget(it, views) }
                }
                val compactIds = manager.getAppWidgetIds(
                    ComponentName(context, RepForgeCompactWidgetProvider::class.java)
                )
                if (compactIds.isNotEmpty()) {
                    val compactViews = buildCompactViews(context)
                    compactIds.forEach { manager.updateAppWidget(it, compactViews) }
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

        private suspend fun readWidgetStats(context: Context): Triple<Int, Int, Triple<Int, Int, Int>> {
            val app = context.applicationContext as RepForgeApp
            val repo = app.container.repository
            val prefs = repo.getPrefsOnce()
            val sessions = repo.sessionsFlow.first()
            val today = LocalDate.now().toEpochDay()
            val streak = StreakEngine.computeStreak(
                workoutEpochDays = sessions.map { it.dateEpochDay }.toSet(),
                todayEpochDay = today,
                trainingDaysOfWeek = PlanProgressionEngine.trainingDaySlots(prefs.daysPerWeek),
                startingFreezeTokens = StreakEngine.INITIAL_FREEZE_TOKENS
            ).currentStreak
            val todayReps = sessions.filter { it.dateEpochDay == today }.sumOf { it.totalReps }
            val goal = prefs.dailyRepGoal.coerceAtLeast(1)
            val pct = ((todayReps * 100f) / goal).toInt().coerceIn(0, 100)
            val level = XpEngine.levelFromXp(prefs.totalXp)
            return Triple(streak, level, Triple(todayReps, goal, pct))
        }

        suspend fun buildFullViews(context: Context): RemoteViews {
            val (streak, level, progress) = readWidgetStats(context)
            val (todayReps, goal, pct) = progress
            return RemoteViews(context.packageName, R.layout.widget_repforge).apply {
                setOnClickPendingIntent(R.id.widget_root, launchPendingIntent(context, 10, null))
                setOnClickPendingIntent(R.id.widget_quick_btn, launchPendingIntent(context, 11, ACTION_QUICK_PUSHUP))
                setTextViewText(R.id.widget_streak, streak.toString())
                setTextViewText(R.id.widget_level, "LV $level")
                setProgressBar(R.id.widget_progress, 100, pct, false)
                setTextViewText(R.id.widget_today, "$todayReps / $goal REPS TODAY")
            }
        }

        suspend fun buildCompactViews(context: Context): RemoteViews {
            val (streak, _, _) = readWidgetStats(context)
            return RemoteViews(context.packageName, R.layout.widget_repforge_compact).apply {
                setOnClickPendingIntent(R.id.widget_compact_root, launchPendingIntent(context, 20, null))
                setOnClickPendingIntent(R.id.widget_compact_quick_btn, launchPendingIntent(context, 21, ACTION_QUICK_PUSHUP))
                setTextViewText(R.id.widget_compact_streak, "${streak}D")
            }
        }
    }
}

class RepForgeCompactWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val views = RepForgeWidgetProvider.buildCompactViews(context)
                appWidgetIds.forEach { appWidgetManager.updateAppWidget(it, views) }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
