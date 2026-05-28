package com.example.braindump.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.braindump.core.AppConstants
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Espelho síncrono de prefs lidas no startup (locale, panic, capture-shake).
 *
 * DataStore é assíncrono e ler no main thread via `runBlocking` causa jank/ANR
 * em cold start. Este mirror é escrito junto com a gravação no DataStore
 * (`PreferencesDataStore`) e lido sincronamente em `MainActivity.onCreate/onResume`.
 *
 * Não é fonte de verdade — apenas cache. Em caso de divergência, DataStore vence.
 */
@Singleton
class BootPrefs @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(AppConstants.BOOT_PREFS_NAME, Context.MODE_PRIVATE)

    var appLanguage: String
        get() = prefs.getString(KEY_LANG, "pt") ?: "pt"
        set(v) { prefs.edit().putString(KEY_LANG, v).apply() }

    var panicEnabled: Boolean
        get() = prefs.getBoolean(KEY_PANIC_ENABLED, false)
        set(v) { prefs.edit().putBoolean(KEY_PANIC_ENABLED, v).apply() }

    var panicShake: Boolean
        get() = prefs.getBoolean(KEY_PANIC_SHAKE, false)
        set(v) { prefs.edit().putBoolean(KEY_PANIC_SHAKE, v).apply() }

    var captureShake: Boolean
        get() = prefs.getBoolean(KEY_CAPTURE_SHAKE, false)
        set(v) { prefs.edit().putBoolean(KEY_CAPTURE_SHAKE, v).apply() }

    companion object {
        private const val KEY_LANG = "app_language"
        private const val KEY_PANIC_ENABLED = "panic_enabled"
        private const val KEY_PANIC_SHAKE = "panic_shake"
        private const val KEY_CAPTURE_SHAKE = "capture_shake"
    }
}
