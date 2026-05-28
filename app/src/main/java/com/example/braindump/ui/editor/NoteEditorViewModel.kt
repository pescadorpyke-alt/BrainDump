package com.example.braindump.ui.editor

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.braindump.billing.BillingManager
import com.example.braindump.data.local.NoteVersionDao
import com.example.braindump.data.local.NoteVersionEntity
import com.example.braindump.domain.model.NoteVisibility
import com.example.braindump.data.local.PreferencesDataStore
import com.example.braindump.domain.repository.NoteRepository
import com.example.braindump.domain.repository.ShareLinkRepository
import com.example.braindump.domain.model.Note
import com.example.braindump.domain.usecase.AutoContinueListUseCase
import com.example.braindump.domain.usecase.HashNotePasswordUseCase
import com.example.braindump.reminder.ReminderManager
import com.example.braindump.security.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

// ── Dialogs state ─────────────────────────────────────────────────────────────

data class LinkDialogState(
    val show: Boolean = false,
    val url: String = "",
    val label: String = ""
)

data class NoteLinkDialogState(
    val show: Boolean = false,
    val query: String = ""
)

// ── ViewModel ─────────────────────────────────────────────────────────────────

@HiltViewModel
class NoteEditorViewModel @Inject constructor(
    private val noteRepository:    NoteRepository,
    private val noteVersionDao:    NoteVersionDao,
    private val billingManager:    BillingManager,
    private val sessionManager:    SessionManager,
    private val reminderManager:   ReminderManager,
    private val prefs:             PreferencesDataStore,
    private val shareLinkRepo:     ShareLinkRepository,
    private val hashNotePassword:  HashNotePasswordUseCase,
    private val autoContinueList:  AutoContinueListUseCase
) : ViewModel() {

    var noteId         by mutableStateOf<String?>(null)
    var textFieldValue by mutableStateOf(TextFieldValue(""))
    var visibility     by mutableStateOf(NoteVisibility.PRIVATE)
    var isPreviewMode  by mutableStateOf(false)
    var noteType       by mutableStateOf("dump")     // "dump" | "document"
    var docTitle       by mutableStateOf("")          // campo de título separado (só documentos)

    // ── Autosave + Undo/Redo ──────────────────────────────────────────────────
    //
    // Autosave: 3s após o último onTextChanged, saveNote() é disparado.
    // Undo: snapshots throttled (1 a cada 1.5s) em ArrayDeque limitado a 20.

    private var pendingFolderId: String? = null
    fun setPendingFolderId(id: String?) { pendingFolderId = id }

    var lastSavedAt by mutableStateOf<Long?>(null)
        private set

    private var autosaveJob: kotlinx.coroutines.Job? = null
    private val undoStack = ArrayDeque<TextFieldValue>()
    private val redoStack = ArrayDeque<TextFieldValue>()
    private var lastSnapshotTime = 0L
    private val undoLimit = 20

    var canUndo by mutableStateOf(false); private set
    var canRedo by mutableStateOf(false); private set

    private fun snapshotForUndo() {
        val now = System.currentTimeMillis()
        if (now - lastSnapshotTime < 1500) return
        if (undoStack.lastOrNull()?.text == textFieldValue.text) return
        if (undoStack.size >= undoLimit) undoStack.removeFirst()
        undoStack.addLast(textFieldValue)
        redoStack.clear()
        canUndo = true
        canRedo = false
        lastSnapshotTime = now
    }

    fun undo() {
        val prev = undoStack.removeLastOrNull() ?: return
        redoStack.addLast(textFieldValue)
        textFieldValue = prev
        canUndo = undoStack.isNotEmpty()
        canRedo = true
        scheduleAutosave()
    }

    fun redo() {
        val next = redoStack.removeLastOrNull() ?: return
        if (undoStack.size >= undoLimit) undoStack.removeFirst()
        undoStack.addLast(textFieldValue)
        textFieldValue = next
        canRedo = redoStack.isNotEmpty()
        canUndo = true
        scheduleAutosave()
    }

    private fun scheduleAutosave() {
        autosaveJob?.cancel()
        // Não autosalva nota completamente vazia
        if (textFieldValue.text.isBlank() && docTitle.isBlank()) return
        autosaveJob = viewModelScope.launch {
            kotlinx.coroutines.delay(3000)
            saveNote(pendingFolderId, fromAutosave = true)
        }
    }

    // ── Modo foco (fullscreen) ─────────────────────────────────────────────────
    var isFocusMode by mutableStateOf(false)
        private set

    fun toggleFocusMode() { isFocusMode = !isFocusMode }

    // Texto original ao carregar — usado para detectar mudanças e salvar versão
    private var originalText: String = ""

    // Nota original completa — usada para preservar campos ao salvar edição
    private var originalNote: Note? = null

    // ── Senha por nota ────────────────────────────────────────────────────────
    var isPasswordProtected by mutableStateOf(false)
    var notePasswordHash: String? by mutableStateOf(null)
    var isNoteUnlocked by mutableStateOf(true)

    // ── Lembrete ──────────────────────────────────────────────────────────────
    var reminderAt by mutableStateOf<Long?>(null)
        private set
    var showReminderDialog by mutableStateOf(false)
        private set

    fun openReminderDialog()  { showReminderDialog = true }
    fun closeReminderDialog() { showReminderDialog = false }

    fun setReminder(timestamp: Long) {
        reminderAt = timestamp
        showReminderDialog = false
        // Schedule alarm — needs current note saved first; schedule with best-effort note data
        val nId = noteId ?: return
        viewModelScope.launch {
            val existing = allNotes.value.find { it.id == nId }
            val note = existing?.copy(reminderAt = timestamp)
                ?: Note(id = nId, text = textFieldValue.text, reminderAt = timestamp)
            reminderManager.scheduleReminder(note)
            noteRepository.updateReminder(nId, timestamp)
        }
    }

    fun clearReminder() {
        val ts = reminderAt
        reminderAt = null
        if (ts != null) {
            noteId?.let { id ->
                reminderManager.cancelReminder(id)
                viewModelScope.launch { noteRepository.updateReminder(id, null) }
            }
        }
    }

    // ── Pro status ────────────────────────────────────────────────────────────
    val isPro: StateFlow<Boolean> = billingManager.isPro

    // ── Share link (Pro) ──────────────────────────────────────────────────────
    //
    // Antes eram 3 MutableStateFlow soltos (link/loading/error) — possíveis estados
    // ilegais como "loading=true E error=preenchido". Agora um sealed UiState
    // garante que só um estado é possível por vez.
    sealed interface ShareUiState {
        data object Idle    : ShareUiState
        data object Loading : ShareUiState
        data class  Ready(val url: String)    : ShareUiState
        data class  Error(val message: String): ShareUiState
    }

    private val _shareState = MutableStateFlow<ShareUiState>(ShareUiState.Idle)
    val shareState: StateFlow<ShareUiState> = _shareState

    fun generatePublicLink() {
        val note = buildCurrentNote() ?: return
        viewModelScope.launch {
            _shareState.value = ShareUiState.Loading
            _shareState.value = shareLinkRepo.publish(note).fold(
                onSuccess = { ShareUiState.Ready(it) },
                onFailure = { ShareUiState.Error("Erro ao gerar link: ${it.message}") }
            )
        }
    }

    fun clearShareLink() { _shareState.value = ShareUiState.Idle }

    private fun buildCurrentNote(): Note? {
        val id = noteId ?: UUID.randomUUID().toString().also { noteId = it }
        val text = textFieldValue.text.trim()
        if (text.isBlank()) return null
        return originalNote?.copy(text = text, title = docTitle.trim(), noteType = noteType)
            ?: Note(
                id       = id,
                text     = text,
                title    = docTitle.trim(),
                noteType = noteType,
                createdAt = System.currentTimeMillis()
            )
    }

    // ── Editor appearance (font size + line spacing) ───────────────────────────
    val editorFontSize: StateFlow<String> = prefs.editorFontSize
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "medium")
    val editorLineSpacing: StateFlow<String> = prefs.editorLineSpacing
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "normal")

    fun setEditorFontSize(v: String)    = viewModelScope.launch { prefs.setEditorFontSize(v) }
    fun setEditorLineSpacing(v: String) = viewModelScope.launch { prefs.setEditorLineSpacing(v) }

    // ── Link dialog ───────────────────────────────────────────────────────────
    var linkDialog by mutableStateOf(LinkDialogState())
        private set

    // ── Note-link dialog ──────────────────────────────────────────────────────
    var noteLinkDialog by mutableStateOf(NoteLinkDialogState())
        private set

    // All notes for note-link picker and backlinks
    val allNotes: StateFlow<List<Note>> = noteRepository.getAllNotes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val isDecoySession: Boolean get() = sessionManager.isDecoy

    /**
     * Conta backlinks `[[<docTitle>]]` para a nota atual (excluindo ela mesma).
     * Usa a query SQL `NoteDao.countBacklinks` em vez de carregar `allNotes` e
     * varrer cada texto na UI — economiza memória e ciclos a cada keystroke.
     */
    suspend fun countBacklinks(): Int {
        val title = docTitle
        val id = noteId
        if (title.isBlank() || id == null) return 0
        return noteRepository.countBacklinks(title, id)
    }

    // ── Histórico de versões ──────────────────────────────────────────────────
    fun getVersions(noteId: String) = noteVersionDao.getVersionsForNote(noteId)

    fun restoreVersion(version: NoteVersionEntity) {
        textFieldValue = TextFieldValue(version.text)
    }

    // ── Load ──────────────────────────────────────────────────────────────────

    fun loadNote(note: Note?) {
        if (note != null) {
            noteId               = note.id
            textFieldValue       = TextFieldValue(note.text)
            visibility           = note.visibility
            originalText         = note.text
            originalNote         = note
            isPasswordProtected  = note.isPasswordProtected
            notePasswordHash     = note.passwordHash
            isNoteUnlocked       = !note.isPasswordProtected
            reminderAt           = note.reminderAt
            noteType             = note.noteType
            docTitle             = note.title
        } else {
            noteId              = null
            textFieldValue      = TextFieldValue("")
            visibility          = NoteVisibility.PRIVATE
            originalText        = ""
            originalNote        = null
            isPasswordProtected = false
            notePasswordHash    = null
            isNoteUnlocked      = true
            reminderAt          = null
            noteType            = "dump"
            docTitle            = ""
        }
        // Reset undo/redo state quando troca de nota
        undoStack.clear()
        redoStack.clear()
        canUndo = false
        canRedo = false
        lastSnapshotTime = 0L
        lastSavedAt = null
        autosaveJob?.cancel()
    }

    /** Define o tipo inicial para notas NOVAS (antes de qualquer loadNote). */
    fun setInitialNoteType(type: String) {
        if (noteId == null) {
            noteType = type
            if (type == "checklist" && textFieldValue.text.isBlank()) {
                textFieldValue = TextFieldValue("- [ ] \n- [ ] \n- [ ] \n")
            }
        }
    }

    // ── Senha por nota ────────────────────────────────────────────────────────

    fun setNotePassword(password: String) {
        isPasswordProtected = true
        notePasswordHash    = hashNotePassword(password)
        isNoteUnlocked      = true
    }

    fun removeNotePassword() {
        isPasswordProtected = false
        notePasswordHash    = null
    }

    fun checkNotePassword(input: String): Boolean {
        val ok = (hashNotePassword(input) == notePasswordHash)
        if (ok) isNoteUnlocked = true
        return ok
    }

    // ── Interactive checklist toggle ──────────────────────────────────────────

    fun toggleChecklistItem(lineIndex: Int) {
        val lines = textFieldValue.text.lines().toMutableList()
        if (lineIndex < 0 || lineIndex >= lines.size) return
        val line = lines[lineIndex]
        lines[lineIndex] = when {
            line.contains("- [ ] ") -> line.replaceFirst("- [ ] ", "- [x] ")
            line.contains("- [x] ") -> line.replaceFirst("- [x] ", "- [ ] ")
            else                    -> line
        }
        val newText   = lines.joinToString("\n")
        val cursorPos = minOf(textFieldValue.selection.start, newText.length)
        textFieldValue = TextFieldValue(
            text      = newText,
            selection = TextRange(cursorPos)
        )
    }

    // ── Text change (auto-continue lists) ─────────────────────────────────────

    fun onTextChanged(new: TextFieldValue) {
        val old = textFieldValue
        // Snapshot pro undo só quando o texto realmente mudou (não em mudanças
        // só de seleção/cursor).
        if (new.text != old.text) snapshotForUndo()

        val isEnterPressed = new.text.length == old.text.length + 1 &&
                new.text.getOrNull(new.selection.start - 1) == '\n'

        if (isEnterPressed) {
            val lineStart = old.text.lastIndexOf('\n', old.selection.start - 1) + 1
            val currentLine = old.text.substring(lineStart, old.selection.start)
            val continuation = autoContinueList(currentLine)
            if (continuation != null) {
                val withContinuation = new.text.substring(0, new.selection.start) +
                        continuation +
                        new.text.substring(new.selection.start)
                textFieldValue = TextFieldValue(
                    text = withContinuation,
                    selection = TextRange(new.selection.start + continuation.length)
                )
                scheduleAutosave()
                return
            }
        }
        textFieldValue = new
        scheduleAutosave()
    }

    // ── Format actions ────────────────────────────────────────────────────────

    fun applyFormat(action: FormatAction) {
        when (action) {
            is FormatAction.Link     -> linkDialog = LinkDialogState(show = true)
            is FormatAction.NoteLink -> noteLinkDialog = NoteLinkDialogState(show = true)
            else                     -> applyMarkdownFormat(action)
        }
    }

    private fun applyMarkdownFormat(action: FormatAction) {
        val selection = textFieldValue.selection
        val text = textFieldValue.text
        val hasSelection = !selection.collapsed

        if (action is FormatAction.NumberedList) {
            val prefix = "1. "
            val newText = if (hasSelection) {
                val selected = text.substring(selection.start, selection.end)
                val numbered = selected.lines().mapIndexed { i, line -> "${i + 1}. $line" }
                    .joinToString("\n")
                text.substring(0, selection.start) + numbered + text.substring(selection.end)
            } else {
                text.substring(0, selection.start) + prefix + text.substring(selection.start)
            }
            textFieldValue = TextFieldValue(
                text = newText,
                selection = TextRange(selection.start + prefix.length)
            )
            return
        }

        if (action is FormatAction.CodeBlock) {
            val fence = "```\n"
            val fenceEnd = "\n```"
            val newText = if (hasSelection) {
                val selected = text.substring(selection.start, selection.end)
                text.substring(0, selection.start) + fence + selected + fenceEnd + text.substring(selection.end)
            } else {
                text.substring(0, selection.start) + fence + fenceEnd + text.substring(selection.start)
            }
            textFieldValue = TextFieldValue(
                text = newText,
                selection = TextRange(selection.start + fence.length)
            )
            return
        }

        val (prefix, suffix) = when (action) {
            is FormatAction.Bold          -> "**" to "**"
            is FormatAction.Italic        -> "*" to "*"
            is FormatAction.Strikethrough -> "~~" to "~~"
            is FormatAction.Underline     -> "__" to "__"
            is FormatAction.InlineCode    -> "`" to "`"
            is FormatAction.Quote         -> "> " to ""
            is FormatAction.Heading1      -> "# "   to ""
            is FormatAction.Heading2      -> "## "  to ""
            is FormatAction.Heading3      -> "### " to ""
            is FormatAction.Checklist     -> "- [ ] " to ""
            is FormatAction.BulletList    -> "- " to ""
            is FormatAction.Divider       -> "\n---\n" to ""
            else -> "" to ""
        }

        if (prefix.isEmpty()) return

        val newText = if (hasSelection) {
            val selected = text.substring(selection.start, selection.end)
            text.substring(0, selection.start) + prefix + selected + suffix + text.substring(selection.end)
        } else {
            text.substring(0, selection.start) + prefix + suffix + text.substring(selection.start)
        }

        textFieldValue = TextFieldValue(
            text = newText,
            selection = TextRange(selection.start + prefix.length)
        )
    }

    // ── Link dialog actions ───────────────────────────────────────────────────

    fun onLinkUrlChanged(url: String) { linkDialog = linkDialog.copy(url = url) }
    fun onLinkLabelChanged(label: String) { linkDialog = linkDialog.copy(label = label) }
    fun dismissLinkDialog() { linkDialog = LinkDialogState() }

    fun confirmLink() {
        val url   = linkDialog.url.trim()
        val label = linkDialog.label.trim().ifEmpty {
            textFieldValue.let { tfv ->
                if (!tfv.selection.collapsed)
                    tfv.text.substring(tfv.selection.start, tfv.selection.end)
                else url
            }
        }
        if (url.isNotEmpty()) insertAtCursor("[$label]($url)")
        linkDialog = LinkDialogState()
    }

    // ── Note-link dialog actions ──────────────────────────────────────────────

    fun onNoteLinkQueryChanged(q: String) { noteLinkDialog = noteLinkDialog.copy(query = q) }
    fun dismissNoteLinkDialog() { noteLinkDialog = NoteLinkDialogState() }

    fun confirmNoteLink(targetNote: Note) {
        val title = if (targetNote.noteType == "document" && targetNote.title.isNotBlank())
            targetNote.title.take(60)
        else
            targetNote.text.lines().firstOrNull { it.isNotBlank() }?.take(60) ?: targetNote.id
        insertAtCursor("[[$title]]")
        noteLinkDialog = NoteLinkDialogState()
    }

    // ── Preview ───────────────────────────────────────────────────────────────

    fun togglePreview() { isPreviewMode = !isPreviewMode }

    // ── Save ─────────────────────────────────────────────────────────────────

    fun saveNote(folderId: String? = null, fromAutosave: Boolean = false) {
        val currentText = textFieldValue.text
        if (currentText.isBlank() && docTitle.isBlank()) return

        val isNewNote     = noteId == null
        val currentNoteId = noteId ?: UUID.randomUUID().toString()
        val existing      = originalNote

        viewModelScope.launch {
            // Salvar versão anterior se o texto mudou (só para notas existentes)
            if (!isNewNote && currentText.trim() != originalText.trim()) {
                val version = NoteVersionEntity(
                    versionId = UUID.randomUUID().toString(),
                    noteId    = currentNoteId,
                    text      = originalText
                )
                noteVersionDao.insert(version)
                noteVersionDao.pruneOldVersions(currentNoteId)
            }

            val note = if (existing != null) {
                // Edição de nota existente — preserva todos os campos imutáveis
                existing.copy(
                    text                = currentText.trim(),
                    visibility          = visibility,
                    isPasswordProtected = isPasswordProtected,
                    passwordHash        = notePasswordHash,
                    reminderAt          = reminderAt,
                    noteType            = noteType,
                    title               = docTitle.trim()
                )
            } else {
                // Nova nota — usa folderId passado como parâmetro
                Note(
                    id                  = currentNoteId,
                    text                = currentText.trim(),
                    folderId            = folderId,
                    createdAt           = System.currentTimeMillis(),
                    visibility          = visibility,
                    isPasswordProtected = isPasswordProtected,
                    passwordHash        = notePasswordHash,
                    reminderAt          = reminderAt,
                    noteType            = noteType,
                    title               = docTitle.trim()
                )
            }

            noteRepository.insert(note)
            noteId       = currentNoteId
            originalText = currentText.trim()
            originalNote = note
            lastSavedAt  = System.currentTimeMillis()

            // Re-schedule reminder with updated note data if set
            reminderAt?.let { ts ->
                reminderManager.scheduleReminder(note.copy(reminderAt = ts))
            }
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private fun insertAtCursor(markdown: String) {
        val sel  = textFieldValue.selection
        val text = textFieldValue.text
        val newText = if (!sel.collapsed) {
            text.substring(0, sel.start) + markdown + text.substring(sel.end)
        } else {
            text.substring(0, sel.start) + markdown + text.substring(sel.start)
        }
        textFieldValue = TextFieldValue(
            text      = newText,
            selection = TextRange(sel.start + markdown.length)
        )
    }
}
