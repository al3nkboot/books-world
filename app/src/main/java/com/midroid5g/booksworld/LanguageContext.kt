package com.midroid5g.booksworld

import android.content.Context
import android.content.res.Configuration
import androidx.core.content.edit
import com.midroid5g.booksworld.domain.AppLanguage
import java.util.Locale

/**
 * Applies the in-app language choice without AppCompat.
 *
 * The choice itself lives in settings (DataStore, and in backups), but
 * `attachBaseContext` runs before DataStore can be read, so
 * [com.midroid5g.booksworld.data.SettingsRepository.save] mirrors it into
 * SharedPreferences for a synchronous read here.
 */
object LanguageContext {

    private const val PREFS_NAME = "language_mirror"
    private const val KEY_LANGUAGE = "app_language"

    /** The process default before any override, restored for SYSTEM. */
    private var systemDefault: Locale? = null

    fun persist(context: Context, language: AppLanguage) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
            putString(KEY_LANGUAGE, language.name)
        }
    }

    fun current(context: Context): AppLanguage {
        val name = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LANGUAGE, null)
        return name?.let { runCatching { AppLanguage.valueOf(it) }.getOrNull() }
            ?: AppLanguage.SYSTEM
    }

    /** Returns [base] wrapped in the chosen language, or [base] for SYSTEM. */
    fun wrap(base: Context): Context {
        if (systemDefault == null) systemDefault = Locale.getDefault()
        val tag = current(base).tag
        if (tag == null) {
            systemDefault?.let { Locale.setDefault(it) }
            return base
        }
        val locale = Locale.forLanguageTag(tag)
        // Number and date formatting reads Locale.getDefault().
        Locale.setDefault(locale)
        val configuration = Configuration(base.resources.configuration)
        configuration.setLocale(locale)
        configuration.setLayoutDirection(locale)
        return base.createConfigurationContext(configuration)
    }
}
