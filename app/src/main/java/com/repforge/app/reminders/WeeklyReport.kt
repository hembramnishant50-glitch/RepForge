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
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.Calendar

object WeeklyReportScheduler {
    private const val REQUEST_CODE = 7703
    const val NOTIFICATION_ID = 4205

    fun scheduleNextSunday(context: Context, enabled: Boolean) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pending = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            Intent(context, WeeklyReportReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (!enabled) {
            alarmManager.cancel(pending)
            return
        }
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 19)
            set(Calendar.MINUTE, 30)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            val daysUntilSunday = (Calendar.SUNDAY - get(Calendar.DAY_OF_WEEK) + 7) % 7
            add(Calendar.DAY_OF_YEAR, daysUntilSunday)
            if (timeInMillis <= System.currentTimeMillis() + 60_000L) {
                add(Calendar.DAY_OF_YEAR, 7)
            }
        }
        runCatching {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pending)
        }
    }

    suspend fun showWeeklyReport(context: Context) {
        NotificationHelper.ensureChannel(context)
        if (!NotificationHelper.hasNotificationPermission(context)) return

        val app = context.applicationContext as RepForgeApp
        val repo = app.container.repository
        val sessions = repo.sessionsFlow.firstOrNull() ?: emptyList()
        val records = repo.recordsFlow.firstOrNull() ?: emptyList()
        val today = LocalDate.now().toEpochDay()
        val thisWeek = sessions.filter { it.dateEpochDay in (today - 6L)..today }.sumOf { it.totalReps }
        val lastWeek = sessions.filter { it.dateEpochDay in (today - 13L)..(today - 7L) }.sumOf { it.totalReps }
        val bestSet = records.maxOfOrNull { it.bestSingleSet } ?: 0
        val delta = when {
            lastWeek == 0 && thisWeek > 0 -> "+100%"
            lastWeek > 0 -> {
                val pct = (((thisWeek - lastWeek) * 100f) / lastWeek).toInt()
                if (pct >= 0) "+$pct%" else "$pct%"
            }
            else -> "0%"
        }
        val openPending = PendingIntent.getActivity(
            context,
            4206,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notif = NotificationCompat.Builder(context, NotificationHelper.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_forge)
            .setContentTitle("Weekly Report • $thisWeek push-ups")
            .setContentText("$delta volume vs last week • Best set: $bestSet")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(openPending)
            .setAutoCancel(true)
            .build()
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIFICATION_ID, notif)
    }
}

class WeeklyReportReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                WeeklyReportScheduler.showWeeklyReport(context)
                WeeklyReportScheduler.scheduleNextSunday(context, true)
            } finally {
                pending.finish()
            }
        }
    }
}
