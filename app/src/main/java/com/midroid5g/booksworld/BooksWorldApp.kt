package com.midroid5g.booksworld

import android.app.Application
import android.content.Context
import com.midroid5g.booksworld.data.BackupRepository
import com.midroid5g.booksworld.data.BooksDatabase
import com.midroid5g.booksworld.data.CoverStore
import com.midroid5g.booksworld.data.SettingsRepository
import com.midroid5g.booksworld.reminder.ReminderScheduler

class BooksWorldApp : Application() {

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(LanguageContext.wrap(base))
    }

    val database: BooksDatabase by lazy { BooksDatabase.build(this) }
    val settings: SettingsRepository by lazy { SettingsRepository(this) }
    val covers: CoverStore by lazy { CoverStore(this) }
    val reminders: ReminderScheduler by lazy { ReminderScheduler(this) }
    val backup: BackupRepository by lazy {
        BackupRepository(this, database, covers, settings)
    }
}
