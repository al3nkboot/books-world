package com.midroid5g.booksworld.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.midroid5g.booksworld.BooksWorldApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val app = context.applicationContext as? BooksWorldApp ?: return
        val pending = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                val settings = app.settings.flow.first()
                if (settings.reminderEnabled) {
                    app.reminders.schedule(settings.reminderHour, settings.reminderMinute)
                }
            } finally {
                pending.finish()
            }
        }
    }
}
