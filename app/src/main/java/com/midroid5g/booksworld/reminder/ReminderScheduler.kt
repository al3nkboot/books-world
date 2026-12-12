package com.midroid5g.booksworld.reminder

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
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

    /**
     * One-shot reminder an hour from now. It deliberately uses a different
     * request code from the daily repeating alarm: reusing that
     * PendingIntent identity would replace the daily schedule. When it
     * fires it runs the same smart check, against that day's progress.
     */
    fun snooze() {
        ensureChannel()
        alarmManager.set(
            AlarmManager.RTC_WAKEUP,
            System.currentTimeMillis() + SNOOZE_MILLIS,
            snoozePendingIntent(),
        )
    }

    fun ensureChannel() {
        val manager = context.getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.reminder_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        )
        manager.createNotificationChannel(channel)
    }

    private fun snoozePendingIntent(): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).setAction(ACTION_REMIND)
        return PendingIntent.getBroadcast(
            context,
            SNOOZE_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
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
        const val ACTION_SNOOZE = "com.midroid5g.booksworld.SNOOZE_REMINDER"
        private const val REQUEST_CODE = 1001
        private const val SNOOZE_REQUEST_CODE = 1002
        private const val SNOOZE_MILLIS = 60L * 60L * 1000L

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
