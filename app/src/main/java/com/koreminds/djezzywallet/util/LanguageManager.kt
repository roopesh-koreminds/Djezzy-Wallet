package com.koreminds.djezzywallet.util

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import java.util.Locale

/**
 * Manages language/locale switching for the app.
 * Uses AppCompatDelegate for per-app locale (Android 13+) with SharedPreferences fallback.
 */
object LanguageManager {

    private const val PREFS_NAME = "djezzy_prefs"
    private const val KEY_LANGUAGE = "selected_language"

    // Supported language codes
    const val LANG_ENGLISH = "en"
    const val LANG_FRENCH = "fr"
    const val LANG_ARABIC = "ar"

    val supportedLanguages = listOf(
        AppLanguage(LANG_ENGLISH, "English"),
        AppLanguage(LANG_FRENCH, "Français"),
        AppLanguage(LANG_ARABIC, "العربية")
    )

    data class AppLanguage(val code: String, val displayName: String)

    /** Persist and apply the selected language. Safe to call from any thread. */
    fun setLanguage(context: Context, languageCode: String) {
        // Persist the choice
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANGUAGE, languageCode)
            .apply()

        // Apply via AppCompatDelegate (works on API 24+; on API 33+ it is also OS-level)
        val localeList = LocaleListCompat.forLanguageTags(languageCode)
        AppCompatDelegate.setApplicationLocales(localeList)
    }

    /** Returns the currently saved language code, defaulting to English. */
    fun getSavedLanguage(context: Context): String {
        return context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LANGUAGE, LANG_ENGLISH) ?: LANG_ENGLISH
    }

    /** Apply the saved language. Call this early in Application.onCreate(). */
    fun applyOnStartup(context: Context) {
        val saved = getSavedLanguage(context)
        val localeList = LocaleListCompat.forLanguageTags(saved)
        AppCompatDelegate.setApplicationLocales(localeList)
    }

    /** Returns a display-friendly name for a given language code. */
    fun displayNameFor(code: String): String =
        supportedLanguages.firstOrNull { it.code == code }?.displayName
            ?: Locale(code).getDisplayLanguage(Locale(code))
}
