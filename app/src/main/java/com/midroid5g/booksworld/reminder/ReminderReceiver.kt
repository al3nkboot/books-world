package com.midroid5g.booksworld.reminder

import android.Manifest
import android.app.Notification
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.midroid5g.booksworld.BooksWorldApp
import com.midroid5g.booksworld.LanguageContext
import com.midroid5g.booksworld.MainActivity
import com.midroid5g.booksworld.R
import com.midroid5g.booksworld.domain.ReminderDecider
import com.midroid5g.booksworld.domain.ReminderDecision
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * Smart daily reminder: silent when today's goal is already met, otherwise
 * shows the pages left and the book in progress, with a one-hour snooze.
 */
class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as? BooksWorldApp ?: return
        when (intent.action) {
            ReminderScheduler.ACTION_SNOOZE -> {
                NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
                app.reminders.snooze()
            }
            ReminderScheduler.ACTION_REMIND -> remindIfNeeded(context, app)
        }
    }

    private fun remindIfNeeded(context: Context, app: BooksWorldApp) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val pending = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                val settings = app.settings.flow.first()
                val dao = app.database.readingDao()
                val decision = ReminderDecider.decide(
                    reminderEnabled = settings.reminderEnabled,
                    targetPages = settings.targetPages,
                    pagesReadToday = dao.pagesReadOn(LocalDate.now().toEpochDay()),
                    currentBookTitle = dao.mostRecentUnfinishedBookTitle(),
                )
                if (decision is ReminderDecision.Notify) {
                    notify(context, decision)
                }
            } finally {
                pending.finish()
            }
        }
    }

    private fun notify(context: Context, decision: ReminderDecision.Notify) {
        // Checked again here: the permission may have been revoked while
        // the database was being read.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val strings = LanguageContext.wrap(context)
        val remaining = strings.resources.getQuantityString(
            R.plurals.reminder_remaining,
            decision.remainingPages,
            decision.remainingPages,
        )
        val text = decision.currentBookTitle?.let { title ->
            strings.getString(R.string.reminder_text_with_book, remaining, title)
        } ?: remaining

        val open = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val snooze = PendingIntent.getBroadcast(
            context,
            SNOOZE_ACTION_REQUEST_CODE,
            Intent(context, ReminderReceiver::class.java)
                .setAction(ReminderScheduler.ACTION_SNOOZE),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification: Notification =
            NotificationCompat.Builder(context, ReminderScheduler.CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(strings.getString(R.string.reminder_title))
                .setContentText(text)
                .setStyle(NotificationCompat.BigTextStyle().bigText(text))
                .setContentIntent(open)
                .addAction(0, strings.getString(R.string.reminder_snooze), snooze)
                .setAutoCancel(true)
                .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        }
    }

    private companion object {
        const val NOTIFICATION_ID = 2001
        const val SNOOZE_ACTION_REQUEST_CODE = 1003
    }
}
