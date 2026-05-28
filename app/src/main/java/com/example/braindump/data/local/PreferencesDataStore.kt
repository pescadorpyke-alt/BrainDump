package com.example.braindump.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "braindump_prefs")

@Singleton
class PreferencesDataStore @Inject constructor(
    @ApplicationContext private val context: Context,
    private val bootPrefs: BootPrefs
) {
    companion object {
        val SORT_BY_OLDEST = booleanPreferencesKey("sort_by_oldest")
        val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val APP_THEME      = stringPreferencesKey("app_theme")
        val FONT_SIZE      = stringPreferencesKey("font_size")
        val FONT_FAMILY    = stringPreferencesKey("font_family")
        val ACCENT_COLOR   = stringPreferencesKey("accent_color")
        val FOCUS_MODE     = booleanPreferencesKey("focus_mode")
        val APP_LANGUAGE   = stringPreferencesKey("app_language")   // "pt" | "en"
        val PANIC_ENABLED  = booleanPreferencesKey("panic_enabled")
        val PANIC_SHAKE    = booleanPreferencesKey("panic_shake")    // gatilho: shake
        val PANIC_ATTEMPTS = booleanPreferencesKey("panic_attempts") // gatilho: tentativas erradas
        val PANIC_WRONG_ATTEMPTS_LIMIT = stringPreferencesKey("panic_attempts_limit") // "3"|"5"|"10"
        val ONBOARDING_DONE    = booleanPreferencesKey("onboarding_done")
        val BACKUP_ENABLED     = booleanPreferencesKey("backup_enabled")
        val BACKUP_FOLDER_URI  = stringPreferencesKey("backup_folder_uri")
        val CAPTURE_SHAKE      = booleanPreferencesKey("capture_shake")
        val EDITOR_FONT_SIZE    = stringPreferencesKey("editor_font_size")    // "small"|"medium"|"large"|"xlarge"
        val EDITOR_LINE_SPACING = stringPreferencesKey("editor_line_spacing") // "compact"|"normal"|"relaxed"
        val APP_STYLE           = stringPreferencesKey("app_style")           // "default"|"cyberpunk"|...
    }

    val sortByOldest: Flow<Boolean> = context.dataStore.data.map { it[SORT_BY_OLDEST] ?: false }
    val hapticEnabled: Flow<Boolean> = context.dataStore.data.map { it[HAPTIC_ENABLED] ?: true }
    val appTheme: Flow<String>       = context.dataStore.data.map { it[APP_THEME]      ?: "dark" }
    val fontSize: Flow<String>       = context.dataStore.data.map { it[FONT_SIZE]      ?: "medium" }
    val fontFamily: Flow<String>     = context.dataStore.data.map { it[FONT_FAMILY]    ?: "default" }
    val accentColor: Flow<String>    = context.dataStore.data.map { it[ACCENT_COLOR]   ?: "#F0F0F0" }
    val focusMode: Flow<Boolean>     = context.dataStore.data.map { it[FOCUS_MODE]     ?: false }
    val appLanguage: Flow<String>    = context.dataStore.data.map { it[APP_LANGUAGE]   ?: "pt" }
    val panicEnabled: Flow<Boolean>  = context.dataStore.data.map { it[PANIC_ENABLED]  ?: false }
    val panicShake: Flow<Boolean>    = context.dataStore.data.map { it[PANIC_SHAKE]    ?: false }
    val panicAttempts: Flow<Boolean> = context.dataStore.data.map { it[PANIC_ATTEMPTS] ?: false }
    val panicAttemptsLimit: Flow<String> = context.dataStore.data.map { it[PANIC_WRONG_ATTEMPTS_LIMIT] ?: "5" }
    val onboardingDone: Flow<Boolean>  = context.dataStore.data.map { it[ONBOARDING_DONE]   ?: false }
    val backupEnabled:  Flow<Boolean>  = context.dataStore.data.map { it[BACKUP_ENABLED]    ?: false }
    val backupFolderUri: Flow<String?> = context.dataStore.data.map { it[BACKUP_FOLDER_URI] }
    val captureShake:    Flow<Boolean> = context.dataStore.data.map { it[CAPTURE_SHAKE]     ?: false }
    val editorFontSize:  Flow<String>  = context.dataStore.data.map { it[EDITOR_FONT_SIZE]  ?: "medium" }
    val editorLineSpacing: Flow<String> = context.dataStore.data.map { it[EDITOR_LINE_SPACING] ?: "normal" }
    val appStyle:        Flow<String>  = context.dataStore.data.map { it[APP_STYLE]          ?: "default" }

    suspend fun setSortByOldest(v: Boolean) = context.dataStore.edit { it[SORT_BY_OLDEST] = v }
    suspend fun setHapticEnabled(v: Boolean) = context.dataStore.edit { it[HAPTIC_ENABLED] = v }
    suspend fun setAppTheme(v: String)       = context.dataStore.edit { it[APP_THEME] = v }
    suspend fun setFontSize(v: String)       = context.dataStore.edit { it[FONT_SIZE] = v }
    suspend fun setFontFamily(v: String)     = context.dataStore.edit { it[FONT_FAMILY] = v }
    suspend fun setAccentColor(v: String)    = context.dataStore.edit { it[ACCENT_COLOR] = v }
    suspend fun setFocusMode(v: Boolean)     = context.dataStore.edit { it[FOCUS_MODE] = v }
    suspend fun setAppLanguage(v: String) {
        bootPrefs.appLanguage = v
        context.dataStore.edit { it[APP_LANGUAGE] = v }
    }
    suspend fun setPanicEnabled(v: Boolean) {
        bootPrefs.panicEnabled = v
        context.dataStore.edit { it[PANIC_ENABLED] = v }
    }
    suspend fun setPanicShake(v: Boolean) {
        bootPrefs.panicShake = v
        context.dataStore.edit { it[PANIC_SHAKE] = v }
    }
    suspend fun setPanicAttempts(v: Boolean) = context.dataStore.edit { it[PANIC_ATTEMPTS] = v }
    suspend fun setPanicAttemptsLimit(v: String) = context.dataStore.edit { it[PANIC_WRONG_ATTEMPTS_LIMIT] = v }
    suspend fun setOnboardingDone(v: Boolean)    = context.dataStore.edit { it[ONBOARDING_DONE] = v }
    suspend fun setBackupEnabled(v: Boolean)     = context.dataStore.edit { it[BACKUP_ENABLED] = v }
    suspend fun setBackupFolderUri(v: String?)   = context.dataStore.edit {
        if (v == null) it.remove(BACKUP_FOLDER_URI) else it[BACKUP_FOLDER_URI] = v
    }
    suspend fun setCaptureShake(v: Boolean) {
        bootPrefs.captureShake = v
        context.dataStore.edit { it[CAPTURE_SHAKE] = v }
    }
    suspend fun setEditorFontSize(v: String)     = context.dataStore.edit { it[EDITOR_FONT_SIZE] = v }
    suspend fun setEditorLineSpacing(v: String)  = context.dataStore.edit { it[EDITOR_LINE_SPACING] = v }
    suspend fun setAppStyle(v: String)           = context.dataStore.edit { it[APP_STYLE] = v }
}