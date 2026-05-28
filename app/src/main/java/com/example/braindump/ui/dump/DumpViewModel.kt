package com.example.braindump.ui.dump

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.braindump.billing.BillingManager
import com.example.braindump.data.local.AudioRecorder
import com.example.braindump.data.local.AudioSaver
import com.example.braindump.data.local.PreferencesDataStore
import com.example.braindump.domain.repository.FolderRepository
import com.example.braindump.domain.repository.NoteRepository
import com.example.braindump.domain.repository.TranscribeRepository
import com.example.braindump.domain.model.Folder
import com.example.braindump.domain.model.Note
import com.example.braindump.domain.usecase.GetOrCreateDailyNoteUseCase
import com.example.braindump.reminder.ReminderManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class DumpViewModel @Inject constructor(
    private val noteRepository:       NoteRepository,
    private val folderRepository:     FolderRepository,
    private val audioRecorder:        AudioRecorder,
    private val audioSaver:           AudioSaver,
    private val transcribeRepository: TranscribeRepository,
    private val prefs:                PreferencesDataStore,
    private val reminderManager:      ReminderManager,
    private val billingManager:       BillingManager,
    private val getOrCreateDailyNoteUseCase: GetOrCreateDailyNoteUseCase
) : ViewModel() {

    val isPro: StateFlow<Boolean> = billingManager.isPro

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _voiceState = MutableStateFlow<VoiceRecorderState>(VoiceRecorderState.Idle)
    val voiceState: StateFlow<VoiceRecorderState> = _voiceState

    // Lixeira — nota em espera de deleção definitiva (para snackbar de desfazer)
    private val _pendingDelete = MutableStateFlow<Note?>(null)
    val pendingDelete: StateFlow<Note?> = _pendingDelete.asStateFlow()

    // ── Modo seleção múltipla ────────────────────────────────────────────────
    private val _selectedIds = MutableStateFlow<Set<String>>(emptySet())
    val selectedIds: StateFlow<Set<String>> = _selectedIds.asStateFlow()
    val isSelectionMode: StateFlow<Boolean> = _selectedIds
        .map { it.isNotEmpty() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun toggleSelection(noteId: String) {
        _selectedIds.update { current ->
            if (noteId in current) current - noteId else current + noteId
        }
    }
    fun clearSelection() { _selectedIds.value = emptySet() }

    fun deleteSelected() = viewModelScope.launch {
        val ids = _selectedIds.value
        ids.forEach { noteRepository.softDelete(it) }
        _selectedIds.value = emptySet()
    }

    fun moveSelectedToFolder(folderId: String?) = viewModelScope.launch {
        val ids = _selectedIds.value
        ids.forEach { noteRepository.moveToFolder(it, folderId) }
        _selectedIds.value = emptySet()
    }

    fun pinSelected() = viewModelScope.launch {
        val ids = _selectedIds.value
        val all = noteRepository.getAllNotesOnce()
        // Pin se houver pelo menos uma não-pinada; senão unpin todas
        val anyUnpinned = all.any { it.id in ids && !it.isPinned }
        ids.forEach { id ->
            val n = all.find { it.id == id } ?: return@forEach
            if (anyUnpinned && !n.isPinned) noteRepository.togglePin(n)
            else if (!anyUnpinned && n.isPinned) noteRepository.togglePin(n)
        }
        _selectedIds.value = emptySet()
    }

    private var currentTempFile: File? = null

    val folders: StateFlow<List<Folder>> = folderRepository.getAllFolders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(FlowPreview::class, kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val notes: StateFlow<List<Note>> = _searchQuery
        .debounce(150)
        .flatMapLatest { query ->
            // Query vazia → carrega via getAllNotes (ordenado por isPinned, createdAt).
            // Caso contrário → delega LIKE/COLLATE NOCASE ao SQLite via NoteDao.
            if (query.isBlank()) noteRepository.getAllNotes()
            else                  noteRepository.search(query)
        }
        .combine(prefs.sortByOldest) { results, sortByOldest ->
            if (sortByOldest) results.reversed() else results
        }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val hapticEnabled: StateFlow<Boolean> = prefs.hapticEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    // NOVO — modo foco
    val focusMode: StateFlow<Boolean> = prefs.focusMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun onSearchQueryChange(query: String) { _searchQuery.value = query }

    fun toggleFocusMode() = viewModelScope.launch { prefs.setFocusMode(!focusMode.value) }

    // ── GRAVAÇÃO ────────────────────────────────────────────────────────

    fun startRecording(context: Context, onPermissionDenied: () -> Unit) {
        val granted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) { onPermissionDenied(); return }
        try {
            currentTempFile = audioRecorder.startRecording()
            _voiceState.value = VoiceRecorderState.Recording
        } catch (e: Exception) {
            _voiceState.value = VoiceRecorderState.Error("Não foi possível iniciar gravação")
        }
    }

    fun stopRecording() {
        val file = audioRecorder.stopRecording() ?: run {
            _voiceState.value = VoiceRecorderState.Error("Gravação falhou"); return
        }
        currentTempFile = file
        _voiceState.value = VoiceRecorderState.AwaitingAction(getDuration(file))
    }

    fun transcribeCurrentAudio(folderId: String? = null) {
        val file = currentTempFile ?: run {
            _voiceState.value = VoiceRecorderState.Error("Arquivo não encontrado"); return
        }
        viewModelScope.launch {
            _voiceState.value = VoiceRecorderState.Transcribing
            transcribeRepository.transcribe(file).fold(
                onSuccess = { text ->
                    noteRepository.insert(Note(
                        id = UUID.randomUUID().toString(), text = text,
                        folderId = folderId, isTranscribed = true,
                        createdAt = System.currentTimeMillis()
                    ))
                    _voiceState.value = VoiceRecorderState.Idle
                },
                onFailure = { _voiceState.value = VoiceRecorderState.Error(it.message ?: "Erro na transcrição") }
            )
            currentTempFile = null
        }
    }

    fun saveCurrentAudioNote(name: String, folderId: String? = null, saveToGallery: Boolean = true) {
        val file = currentTempFile ?: run {
            _voiceState.value = VoiceRecorderState.Error("Arquivo não encontrado"); return
        }
        viewModelScope.launch {
            try {
                val saved = audioSaver.saveToInternal(file, name)
                if (saveToGallery) audioSaver.saveToGallery(File(saved.internalPath), name)
                noteRepository.insert(Note(
                    id = UUID.randomUUID().toString(), text = name, folderId = folderId,
                    audioPath = saved.internalPath, audioName = name,
                    audioDuration = saved.duration, isAudioNote = true,
                    createdAt = System.currentTimeMillis()
                ))
                _voiceState.value = VoiceRecorderState.Idle
            } catch (e: Exception) {
                _voiceState.value = VoiceRecorderState.Error("Erro ao salvar áudio")
            }
            currentTempFile = null
        }
    }

    fun cancelRecording() {
        audioRecorder.cancelRecording()
        currentTempFile?.delete()
        currentTempFile = null
        _voiceState.value = VoiceRecorderState.Idle
    }

    override fun onCleared() {
        super.onCleared()
        // Libera o MediaRecorder apenas se estiver gravando ou aguardando ação
        val state = _voiceState.value
        if (state is VoiceRecorderState.Recording || state is VoiceRecorderState.AwaitingAction) {
            audioRecorder.cancelRecording()
            currentTempFile?.delete()
            currentTempFile = null
        }
    }

    fun dismissVoiceError() { _voiceState.value = VoiceRecorderState.Idle }

    // ── NOTAS ───────────────────────────────────────────────────────────

    fun addNote(text: String, folderId: String? = null) {
        if (text.isBlank()) return
        viewModelScope.launch {
            noteRepository.insert(Note(
                id = UUID.randomUUID().toString(), text = text.trim(),
                folderId = folderId, createdAt = System.currentTimeMillis()
            ))
        }
    }

    fun restoreNote(note: Note) = viewModelScope.launch { noteRepository.insert(note) }

    fun editNote(noteId: String, newText: String) {
        if (newText.isBlank()) return
        viewModelScope.launch { noteRepository.updateText(noteId, newText.trim()) }
    }

    fun togglePin(note: Note)  = viewModelScope.launch { noteRepository.togglePin(note) }

    fun moveNote(noteId: String, folderId: String?) =
        viewModelScope.launch { noteRepository.moveToFolder(noteId, folderId) }

    // NOVO — atualiza tags de uma nota
    fun updateTags(noteId: String, tags: List<String>) =
        viewModelScope.launch { noteRepository.updateTags(noteId, tags) }

    // ── LIXEIRA (soft delete + undo) ────────────────────────────────────────

    fun deleteNote(note: Note) = viewModelScope.launch {
        noteRepository.softDelete(note.id)
        _pendingDelete.value = note
    }

    fun undoDelete() = viewModelScope.launch {
        _pendingDelete.value?.let { noteRepository.restore(it.id) }
        _pendingDelete.value = null
    }

    fun confirmDelete() = viewModelScope.launch {
        // Chamado quando o snackbar expirar sem undo — a nota já está soft-deletada,
        // apenas limpa o estado pendente.
        _pendingDelete.value = null
    }

    // ── NOTA DIÁRIA ─────────────────────────────────────────────────────────

    suspend fun getOrCreateDailyNote(): String = getOrCreateDailyNoteUseCase()

    fun setReminder(note: Note, timestampMs: Long) = viewModelScope.launch {
        noteRepository.updateReminder(note.id, timestampMs)
        reminderManager.scheduleReminder(note.copy(reminderAt = timestampMs))
    }

    fun cancelReminder(note: Note) = viewModelScope.launch {
        noteRepository.updateReminder(note.id, null)
        reminderManager.cancelReminder(note.id)
    }

    private fun getDuration(file: File): Long = try {
        android.media.MediaMetadataRetriever().run {
            setDataSource(file.absolutePath)
            val d = extractMetadata(android.media.MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLong() ?: 0L
            release(); d
        }
    } catch (e: Exception) { 0L }
}