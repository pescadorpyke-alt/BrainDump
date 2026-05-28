package com.example.braindump.ui.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.*
import com.example.braindump.core.AppConstants
import com.example.braindump.data.local.PreferencesDataStore
import com.example.braindump.data.repository.ExportImportRepository
import com.example.braindump.data.repository.ImportRepository
import com.example.braindump.domain.repository.NoteRepository
import com.example.braindump.data.worker.BackupScheduler
import com.example.braindump.data.worker.DriveBackupWorker
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val prefs:                  PreferencesDataStore,
    private val noteRepository:         NoteRepository,
    private val exportImportRepository: ExportImportRepository,
    private val importRepository:       ImportRepository,
    private val backupScheduler:        BackupScheduler
) : ViewModel() {

    val sortByOldest: StateFlow<Boolean> = prefs.sortByOldest
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val hapticEnabled: StateFlow<Boolean> = prefs.hapticEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)
    val appTheme: StateFlow<String> = prefs.appTheme
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "dark")
    val fontSize: StateFlow<String> = prefs.fontSize
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "medium")
    val fontFamily: StateFlow<String> = prefs.fontFamily
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "default")
    val accentColor: StateFlow<String> = prefs.accentColor
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "#F0F0F0")
    val appLanguage: StateFlow<String> = prefs.appLanguage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "pt")
    val panicEnabled: StateFlow<Boolean> = prefs.panicEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val captureShake: StateFlow<Boolean> = prefs.captureShake
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val focusModeEnabled: StateFlow<Boolean> = prefs.focusMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val appStyle: StateFlow<String> = prefs.appStyle
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "default")

    // ── Backup automático (Pro) ───────────────────────────────────────────────
    val backupEnabled: StateFlow<Boolean> = prefs.backupEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val backupFolderUri: StateFlow<String?> = prefs.backupFolderUri
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // ── Messages ──────────────────────────────────────────────────────────────
    private val _exportImportMessage = MutableStateFlow<String?>(null)
    val exportImportMessage: StateFlow<String?> = _exportImportMessage

    private val _importResult = MutableStateFlow<String?>(null)
    val importResult: StateFlow<String?> = _importResult

    // ── Behavior ──────────────────────────────────────────────────────────────
    fun toggleSort()         = viewModelScope.launch { prefs.setSortByOldest(!sortByOldest.value) }
    fun toggleHaptic()       = viewModelScope.launch { prefs.setHapticEnabled(!hapticEnabled.value) }
    fun toggleCaptureShake() = viewModelScope.launch { prefs.setCaptureShake(!captureShake.value) }
    fun toggleFocusMode()    = viewModelScope.launch { prefs.setFocusMode(!focusModeEnabled.value) }

    fun setAppTheme(v: String)    = viewModelScope.launch { prefs.setAppTheme(v) }
    fun setAppStyle(v: String)   = viewModelScope.launch { prefs.setAppStyle(v) }
    fun setFontSize(v: String)    = viewModelScope.launch { prefs.setFontSize(v) }
    fun setFontFamily(v: String)  = viewModelScope.launch { prefs.setFontFamily(v) }
    fun setAccentColor(v: String) = viewModelScope.launch { prefs.setAccentColor(v) }
    fun setAppLanguage(v: String) = viewModelScope.launch { prefs.setAppLanguage(v) }

    // ── Manual backup ─────────────────────────────────────────────────────────
    fun backupNow() = viewModelScope.launch {
        backupScheduler.scheduleOnce()
        _exportImportMessage.value = "Backup iniciado em segundo plano"
    }

    // ── Auto backup to SAF folder (Pro) ──────────────────────────────────────

    fun setBackupFolder(uri: Uri) = viewModelScope.launch {
        // Persist access permission across reboots
        try {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            context.contentResolver.takePersistableUriPermission(uri, flags)
        } catch (_: Exception) { /* SAF may not require explicit persist on all devices */ }

        prefs.setBackupFolderUri(uri.toString())
        if (!backupEnabled.value) prefs.setBackupEnabled(true)
        scheduleDriveBackup()
        _exportImportMessage.value = "✓ pasta de backup configurada"
    }

    fun toggleDriveBackup() = viewModelScope.launch {
        val newValue = !backupEnabled.value
        prefs.setBackupEnabled(newValue)
        if (newValue && backupFolderUri.value != null) {
            scheduleDriveBackup()
        } else {
            WorkManager.getInstance(context).cancelUniqueWork(AppConstants.Work.DRIVE_BACKUP)
        }
    }

    private fun scheduleDriveBackup() {
        val request = PeriodicWorkRequestBuilder<DriveBackupWorker>(1, TimeUnit.DAYS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                    .setRequiresStorageNotLow(true)
                    .build()
            )
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            AppConstants.Work.DRIVE_BACKUP,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    // ── Export / Import ───────────────────────────────────────────────────────
    fun exportTxt(uri: Uri) = viewModelScope.launch {
        val notes = noteRepository.getAllNotes().first()
        _exportImportMessage.value = exportImportRepository.exportAsTxt(notes, uri).fold(
            onSuccess = { "✓ $it notas exportadas como .txt" },
            onFailure = { "Erro ao exportar: ${it.message}" }
        )
    }

    fun exportJson(uri: Uri) = viewModelScope.launch {
        val notes = noteRepository.getAllNotes().first()
        _exportImportMessage.value = exportImportRepository.exportAsJson(notes, uri).fold(
            onSuccess = { "✓ $it notas exportadas como .json" },
            onFailure = { "Erro ao exportar: ${it.message}" }
        )
    }

    fun importFile(uri: Uri, isTxt: Boolean) = viewModelScope.launch {
        val result = if (isTxt) exportImportRepository.importFromTxt(uri)
                     else       exportImportRepository.importFromJson(uri)
        result.fold(
            onSuccess = { notes ->
                notes.forEach { noteRepository.insert(it) }
                _exportImportMessage.value = "✓ ${notes.size} notas importadas"
            },
            onFailure = { _exportImportMessage.value = "Erro ao importar: ${it.message}" }
        )
    }

    // ── Evernote (.enex) importer ─────────────────────────────────────────────
    fun importEnex(uri: Uri) = viewModelScope.launch {
        importRepository.parseEnex(uri).fold(
            onSuccess = { notes ->
                notes.forEach { noteRepository.insert(it) }
                _importResult.value = "✓ ${notes.size} nota(s) importada(s) do Evernote"
            },
            onFailure = { _importResult.value = "Erro ao importar .enex: ${it.message}" }
        )
    }

    // ── Notion (markdown ZIP) importer ────────────────────────────────────────
    fun importNotionZip(uri: Uri) = viewModelScope.launch {
        importRepository.parseNotionZip(uri).fold(
            onSuccess = { notes ->
                notes.forEach { noteRepository.insert(it) }
                _importResult.value = "✓ ${notes.size} nota(s) importada(s) do Notion"
            },
            onFailure = { _importResult.value = "Erro ao importar ZIP: ${it.message}" }
        )
    }

    fun clearExportImportMessage() { _exportImportMessage.value = null }
    fun clearImportResult()        { _importResult.value = null }
}
