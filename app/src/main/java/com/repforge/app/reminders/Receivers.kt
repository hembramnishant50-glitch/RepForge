package com.repforge.app.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.repforge.app.RepForgeApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as RepForgeApp
                val prefs = app.container.repository.getPrefsOnce()
                if (prefs.reminderEnabled && prefs.onboardingCompleted) {
                    NotificationHelper.showReminderNotification(context)
                    // Reschedule for tomorrow at the exact same local time
                    ReminderScheduler.scheduleDaily(
                        context = context,
                        enabled = true,
                        hour = prefs.reminderHour,
                        minute = prefs.reminderMinute
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED &&
            action != Intent.ACTION_TIME_CHANGED &&
            action != Intent.ACTION_TIMEZONE_CHANGED
        ) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as RepForgeApp
                val prefs = app.container.repository.getPrefsOnce()
                if (prefs.onboardingCompleted && prefs.reminderEnabled) {
                    ReminderScheduler.scheduleDaily(
                        context = context,
                        enabled = true,
                        hour = prefs.reminderHour,
                        minute = prefs.reminderMinute
                    )
                }
                if (prefs.onboardingCompleted && prefs.gtgEnabled) {
                    GreaseTheGrooveScheduler.scheduleNext(
                        context = context,
                        enabled = true,
                        intervalHours = prefs.gtgIntervalHours,
                        startHour = prefs.gtgStartHour,
                        endHour = prefs.gtgEndHour
                    )
                }
                if (prefs.onboardingCompleted && prefs.weeklyReportEnabled) {
                    WeeklyReportScheduler.scheduleNextSunday(context, true)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
