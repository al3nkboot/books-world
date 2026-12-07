package com.midroid5g.booksworld.reminder

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.midroid5g.booksworld.R
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class ReminderScheduler(private val context: Context) {

    private val alarmManager: AlarmManager
        get() = context.getSystemService(AlarmManager::class.java)

    fun schedule(hour: Int, minute: Int) {
        ensureChannel()
        val trigger = nextTriggerMillis(LocalDateTime.now(), hour, minute)
        // Inexact on purpose: no restricted exact-alarm permission is requested.
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            trigger,
            AlarmManager.INTERVAL_DAY,
            pendingIntent(),
        )
    }

    fun cancel() {
        alarmManager.cancel(pendingIntent())
    }

    fun ensureChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.reminder_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        )
        manager.createNotificationChannel(channel)
    }

    private fun pendingIntent(): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).setAction(ACTION_REMIND)
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    companion object {
        const val CHANNEL_ID = "daily_reminder"
        const val ACTION_REMIND = "com.midroid5g.booksworld.REMIND"
        private const val REQUEST_CODE = 1001

        fun nextTriggerMillis(
            now: LocalDateTime,
            hour: Int,
            minute: Int,
            zone: ZoneId = ZoneId.systemDefault(),
        ): Long {
            val today = LocalDateTime.of(now.toLocalDate(), LocalTime.of(hour, minute))
            val next = if (today.isAfter(now)) today else today.plusDays(1)
            return ZonedDateTime.of(next, zone).toInstant().toEpochMilli()
        }
    }
}
