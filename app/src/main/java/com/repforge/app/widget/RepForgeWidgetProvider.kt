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
                val views = buildRemoteViews(context)
                appWidgetIds.forEach { appWidgetManager.updateAppWidget(it, views) }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        fun refreshAll(context: Context) {
            CoroutineScope(Dispatchers.IO).launch {
                val manager = AppWidgetManager.getInstance(context)
                val ids = manager.getAppWidgetIds(
                    ComponentName(context, RepForgeWidgetProvider::class.java)
                )
                if (ids.isEmpty()) return@launch
                val views = buildRemoteViews(context)
                ids.forEach { manager.updateAppWidget(it, views) }
            }
        }

        private suspend fun buildRemoteViews(context: Context): RemoteViews {
            val app = context.applicationContext as RepForgeApp
            val repo = app.container.repository
            val prefs = repo.getPrefsOnce()
            val sessions = repo.sessionsFlow.first()
            val today = LocalDate.now().toEpochDay()

            val streak = StreakEngine.computeStreak(
                workoutEpochDays = sessions.map { it.dateEpochDay }.toSet(),
                todayEpochDay = today,
                trainingDaysOfWeek = PlanProgressionEngine.trainingDaySlots(prefs.daysPerWeek),
                startingFreezeTokens = prefs.freezeTokens
            ).currentStreak

            val todayReps = sessions.filter { it.dateEpochDay == today }.sumOf { it.totalReps }
            val goal = prefs.dailyRepGoal.coerceAtLeast(1)
            val pct = ((todayReps * 100f) / goal).toInt().coerceIn(0, 100)
            val level = XpEngine.levelFromXp(prefs.totalXp)

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            return RemoteViews(context.packageName, R.layout.widget_repforge).apply {
                setOnClickPendingIntent(R.id.widget_root, pendingIntent)
                setTextViewText(R.id.widget_streak, streak.toString())
                setTextViewText(R.id.widget_level, "LV $level")
                setProgressBar(R.id.widget_progress, 100, pct, false)
                setTextViewText(R.id.widget_today, "$todayReps / $goal REPS TODAY")
            }
        }
    }
}
