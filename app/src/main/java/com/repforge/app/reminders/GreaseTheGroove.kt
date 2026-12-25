package com.repforge.app.reminders

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.repforge.app.MainActivity
import com.repforge.app.R
import com.repforge.app.RepForgeApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

object GreaseTheGrooveScheduler {
    private const val REQUEST_CODE = 7702
    const val NOTIFICATION_ID = 4202
    const val EXTRA_REPS = "gtg_reps"

    fun scheduleNext(
        context: Context,
        enabled: Boolean,
        intervalHours: Int,
        startHour: Int,
        endHour: Int
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pending = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            Intent(context, GtgReminderReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (!enabled) {
            alarmManager.cancel(pending)
            return
        }

        val cal = Calendar.getInstance()
        val nowMillis = cal.timeInMillis
        val interval = intervalHours.coerceIn(1, 6)
        val start = startHour.coerceIn(5, 21)
        val end = endHour.coerceIn(start + 1, 23)

        // Advance to the next valid daytime slot inside [start..end]
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        when {
            hour < start -> {
                cal.set(Calendar.HOUR_OF_DAY, start)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
            }
            hour >= end -> {
                cal.add(Calendar.DAY_OF_YEAR, 1)
                cal.set(Calendar.HOUR_OF_DAY, start)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
            }
            else -> {
                cal.add(Calendar.HOUR_OF_DAY, interval)
                cal.set(Calendar.SECOND, 0)
                if (cal.get(Calendar.HOUR_OF_DAY) > end) {
                    cal.add(Calendar.DAY_OF_YEAR, 1)
                    cal.set(Calendar.HOUR_OF_DAY, start)
                    cal.set(Calendar.MINUTE, 0)
                }
            }
        }
        if (cal.timeInMillis <= nowMillis + 30_000L) {
            cal.timeInMillis = nowMillis + interval * 3_600_000L
        }

        runCatching {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pending)
        }
    }

    fun showGtgNotification(context: Context, reps: Int) {
        NotificationHelper.ensureChannel(context)
        if (!NotificationHelper.hasNotificationPermission(context)) return

        val openPending = PendingIntent.getActivity(
            context,
            4203,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val logIntent = Intent(context, GtgQuickLogReceiver::class.java).apply {
            putExtra(EXTRA_REPS, reps)
        }
        val logPending = PendingIntent.getBroadcast(
            context,
            4204,
            logIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(context, NotificationHelper.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_forge)
            .setContentTitle("Grease the Groove • $reps push-ups")
            .setContentText("Drop for one crisp sub-max set and tap LOG +$reps.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(openPending)
            .addAction(0, "LOG +$reps", logPending)
            .setAutoCancel(true)
            .build()

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIFICATION_ID, notif)
    }
}

class GtgReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as RepForgeApp
                val prefs = app.container.repository.getPrefsOnce()
                if (prefs.onboardingCompleted && prefs.gtgEnabled) {
                    GreaseTheGrooveScheduler.showGtgNotification(context, prefs.gtgRepsPerSet)
                    GreaseTheGrooveScheduler.scheduleNext(
                        context = context,
                        enabled = true,
                        intervalHours = prefs.gtgIntervalHours,
                        startHour = prefs.gtgStartHour,
                        endHour = prefs.gtgEndHour
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}

class GtgQuickLogReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val reps = intent.getIntExtra(GreaseTheGrooveScheduler.EXTRA_REPS, 8).coerceAtLeast(1)
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as RepForgeApp
                app.container.repository.logQuickMicroSet(reps, "GREASE THE GROOVE")
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                nm.cancel(GreaseTheGrooveScheduler.NOTIFICATION_ID)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
