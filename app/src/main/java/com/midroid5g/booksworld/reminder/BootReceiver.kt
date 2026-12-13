package com.midroid5g.booksworld.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.midroid5g.booksworld.BooksWorldApp
import com.midroid5g.booksworld.widget.ReadingWidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Reschedules the daily reminder after reboot, a timezone change, or the
 * clock being set, since all three invalidate the previously computed
 * trigger time.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in RESCHEDULE_ACTIONS) return
        val app = context.applicationContext as? BooksWorldApp ?: return
        val pending = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                val settings = app.settings.flow.first()
                ReadingWidgetUpdater.update(app)
                if (settings.reminderEnabled) {
                    app.reminders.schedule(settings.reminderHour, settings.reminderMinute)
                }
            } finally {
                pending.finish()
            }
        }
    }

    private companion object {
        val RESCHEDULE_ACTIONS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
        )
    }
}
