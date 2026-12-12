package com.midroid5g.booksworld.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.midroid5g.booksworld.LanguageContext
import com.midroid5g.booksworld.domain.AppLanguage
import com.midroid5g.booksworld.domain.CalendarType
import com.midroid5g.booksworld.domain.LibrarySort
import com.midroid5g.booksworld.domain.Settings
import com.midroid5g.booksworld.domain.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val targetPages = intPreferencesKey("target_pages")
        val restDays = intPreferencesKey("rest_days")
        val theme = stringPreferencesKey("theme")
        val calendar = stringPreferencesKey("calendar")
        val reminderEnabled = booleanPreferencesKey("reminder_enabled")
        val reminderHour = intPreferencesKey("reminder_hour")
        val reminderMinute = intPreferencesKey("reminder_minute")
        val librarySort = stringPreferencesKey("library_sort")
        val language = stringPreferencesKey("language")
    }

    val flow: Flow<Settings> = context.settingsDataStore.data.map { prefs ->
        val defaults = Settings()
        Settings(
            targetPages = prefs[Keys.targetPages] ?: defaults.targetPages,
            restDaysPerMonth = prefs[Keys.restDays] ?: defaults.restDaysPerMonth,
            theme = prefs[Keys.theme]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: defaults.theme,
            calendar = prefs[Keys.calendar]?.let { runCatching { CalendarType.valueOf(it) }.getOrNull() }
                ?: defaults.calendar,
            reminderEnabled = prefs[Keys.reminderEnabled] ?: defaults.reminderEnabled,
            reminderHour = prefs[Keys.reminderHour] ?: defaults.reminderHour,
            reminderMinute = prefs[Keys.reminderMinute] ?: defaults.reminderMinute,
            librarySort = prefs[Keys.librarySort]
                ?.let { runCatching { LibrarySort.valueOf(it) }.getOrNull() }
                ?: defaults.librarySort,
            language = prefs[Keys.language]
                ?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() }
                ?: defaults.language,
        )
    }

    suspend fun save(settings: Settings) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.targetPages] = settings.targetPages
            prefs[Keys.restDays] = settings.restDaysPerMonth
            prefs[Keys.theme] = settings.theme.name
            prefs[Keys.calendar] = settings.calendar.name
            prefs[Keys.reminderEnabled] = settings.reminderEnabled
            prefs[Keys.reminderHour] = settings.reminderHour
            prefs[Keys.reminderMinute] = settings.reminderMinute
            prefs[Keys.librarySort] = settings.librarySort.name
            prefs[Keys.language] = settings.language.name
        }
        // attachBaseContext runs before DataStore can be read, so the
        // language is mirrored to SharedPreferences for a synchronous read.
        // Every write path (settings screen, backup restore) lands here.
        LanguageContext.persist(context, settings.language)
    }
}
