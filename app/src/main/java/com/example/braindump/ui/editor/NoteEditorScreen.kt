package com.example.braindump.ui.editor

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.ui.platform.LocalDensity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.braindump.data.local.NoteVersionEntity
import com.example.braindump.domain.model.NoteVisibility
import com.example.braindump.domain.model.Note
import com.example.braindump.ui.editor.components.BacklinksPanel
import com.example.braindump.ui.editor.components.DocMetaChip
import com.example.braindump.ui.editor.components.DocumentTopBar
import com.example.braindump.ui.editor.components.DumpTopBar
import com.example.braindump.ui.editor.components.HistoryVersionsSheet
import com.example.braindump.ui.editor.components.LinkInsertDialog
import com.example.braindump.ui.editor.components.NoteLinkPickerDialog
import com.example.braindump.ui.editor.components.NoteUnlockScreen
import com.example.braindump.ui.editor.components.RemovePasswordConfirmDialog
import com.example.braindump.ui.editor.components.SetPasswordDialog
import com.example.braindump.ui.editor.components.ShareLinkDialog
import com.example.braindump.ui.editor.components.VersionCard
import com.example.braindump.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.flowOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorScreen(
    onNavigateBack:      () -> Unit,
    onNavigateToNote:    (String) -> Unit = {},
    onNavigateToPaywall: () -> Unit       = {},
    folderId:            String?          = null,
    initialNoteId:       String?          = null,
    initialNoteType:     String           = "dump",
    viewModel:           NoteEditorViewModel = hiltViewModel()
) {
    val allNotes        by viewModel.allNotes.collectAsStateWithLifecycle()
    val isPro           by viewModel.isPro.collectAsStateWithLifecycle()
    val editorFontSize  by viewModel.editorFontSize.collectAsStateWithLifecycle()
    val editorLineSpacing by viewModel.editorLineSpacing.collectAsStateWithLifecycle()

    // Derived text style values
    val editorFontSizeSp = when (editorFontSize) {
        "small"  -> 13.sp
        "large"  -> 18.sp
        "xlarge" -> 22.sp
        else     -> 15.sp
    }
    val editorLineHeightSp = when (editorLineSpacing) {
        "compact"  -> editorFontSizeSp * 1.3f
        "relaxed"  -> editorFontSizeSp * 1.9f
        else       -> editorFontSizeSp * 1.6f   // normal
    }

    // ── Fullscreen / focus mode via WindowInsetsController ────────────────────
    val activity = LocalContext.current as? Activity
    val insetsController = remember(activity) {
        activity?.window?.let { WindowCompat.getInsetsController(it, it.decorView) }
    }
    DisposableEffect(viewModel.isFocusMode) {
        if (viewModel.isFocusMode) {
            insetsController?.hide(WindowInsetsCompat.Type.systemBars())
            insetsController?.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        } else {
            insetsController?.show(WindowInsetsCompat.Type.systemBars())
        }
        onDispose { insetsController?.show(WindowInsetsCompat.Type.systemBars()) }
    }

    // Carrega a nota UMA ÚNICA VEZ quando ela aparece pela primeira vez na lista.
    // Usar allNotes como chave causava reload a cada mudança no DB enquanto o usuário digitava.
    val noteLoaded = remember { mutableStateOf(false) }
    LaunchedEffect(initialNoteId, allNotes) {
        if (initialNoteId != null && !noteLoaded.value) {
            val note = allNotes.find { it.id == initialNoteId }
            if (note != null) {
                viewModel.loadNote(note)
                noteLoaded.value = true
            }
        } else if (initialNoteId == null && !noteLoaded.value) {
            // Nova nota — aplica o tipo inicial sem sobrescrever campos
            viewModel.setInitialNoteType(initialNoteType)
            noteLoaded.value = true
        }
        // Propaga folderId atual pro VM (necessário para o autosave saber
        // em qual pasta criar a nota se ainda for nova).
        viewModel.setPendingFolderId(folderId)
    }

    // ── Tela de desbloqueio por senha ─────────────────────────────────────────
    if (!viewModel.isNoteUnlocked) {
        NoteUnlockScreen(
            onNavigateBack = onNavigateBack,
            onUnlock = { input ->
                if (!viewModel.checkNotePassword(input)) false else true
            }
        )
        return
    }

    // ── Estados de diálogos ───────────────────────────────────────────────────
    var showHistorySheet by remember { mutableStateOf(false) }
    var showSetPasswordDialog by remember { mutableStateOf(false) }
    var showRemovePasswordDialog by remember { mutableStateOf(false) }
    var showShareDialog  by remember { mutableStateOf(false) }

    val shareState   by viewModel.shareState.collectAsStateWithLifecycle()

    val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current

    // Versões do histórico (só busca se tiver noteId)
    val versions by remember(viewModel.noteId) {
        viewModel.noteId?.let { viewModel.getVersions(it) }
            ?: flowOf(emptyList<NoteVersionEntity>())
    }.collectAsStateWithLifecycle(emptyList())

    Scaffold(
        containerColor = Background,
        topBar = {
            if (viewModel.noteType == "document") {
                // SQL-backed: NoteDao.countBacklinks() em vez de varrer allNotes a cada keystroke.
                var backlinkCount by remember { mutableStateOf(0) }
                LaunchedEffect(viewModel.docTitle, viewModel.noteId) {
                    backlinkCount = viewModel.countBacklinks()
                }
                DocumentTopBar(
                    noteId           = viewModel.noteId,
                    docTitle         = viewModel.docTitle,
                    text             = viewModel.textFieldValue.text,
                    reminderAt       = viewModel.reminderAt,
                    isFocusMode      = viewModel.isFocusMode,
                    backlinkCount    = backlinkCount,
                    canUndo          = viewModel.canUndo,
                    canRedo          = viewModel.canRedo,
                    onDocTitleChange = { viewModel.docTitle = it },
                    onNavigateBack   = onNavigateBack,
                    onUndo           = viewModel::undo,
                    onRedo           = viewModel::redo,
                    onShowHistory    = { showHistorySheet = true },
                    onOpenReminder   = viewModel::openReminderDialog,
                    onToggleFocus    = viewModel::toggleFocusMode,
                    onSave           = {
                        viewModel.saveNote(folderId)
                        onNavigateBack()
                    }
                )
            } else {
                DumpTopBar(
                    noteId             = viewModel.noteId,
                    noteType           = viewModel.noteType,
                    reminderAt         = viewModel.reminderAt,
                    isFocusMode        = viewModel.isFocusMode,
                    isPro              = isPro,
                    isPasswordProtected = viewModel.isPasswordProtected,
                    isDecoySession     = viewModel.isDecoySession,
                    visibility         = viewModel.visibility,
                    editorFontSize     = editorFontSize,
                    editorLineSpacing  = editorLineSpacing,
                    canUndo            = viewModel.canUndo,
                    canRedo            = viewModel.canRedo,
                    onNavigateBack     = onNavigateBack,
                    onUndo             = viewModel::undo,
                    onRedo             = viewModel::redo,
                    onShowHistory      = { showHistorySheet = true },
                    onOpenReminder     = viewModel::openReminderDialog,
                    onShareClick       = {
                        if (!isPro) onNavigateToPaywall()
                        else { showShareDialog = true; viewModel.generatePublicLink() }
                    },
                    onPasswordClick    = {
                        if (!isPro) onNavigateToPaywall()
                        else if (viewModel.isPasswordProtected) showRemovePasswordDialog = true
                        else showSetPasswordDialog = true
                    },
                    onVisibilityChange = { viewModel.visibility = it },
                    onEditorFontSize   = viewModel::setEditorFontSize,
                    onEditorLineSpacing = viewModel::setEditorLineSpacing,
                    onToggleFocus      = viewModel::toggleFocusMode,
                    onSave             = {
                        viewModel.saveNote(folderId)
                        onNavigateBack()
                    }
                )
            }
        },
        bottomBar = {},
        floatingActionButton = {
            FloatingActionButton(
                onClick = viewModel::togglePreview,
                containerColor = Surface
            ) {
                Icon(
                    if (viewModel.isPreviewMode) Icons.Default.Edit else Icons.Default.Visibility,
                    contentDescription = "Alternar Preview",
                    tint = TextPrimary
                )
            }
        }
    ) { padding ->
        // Detect IME (keyboard) visibility for side toolbar
        val imeBottom = WindowInsets.ime.getBottom(LocalDensity.current)
        val isKeyboardOpen = imeBottom > 100

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (viewModel.isPreviewMode) {
                // ── Backlinks: notas que linkam para esta ────────────────────
                val currentTitle = remember(viewModel.textFieldValue.text, viewModel.docTitle, viewModel.noteType) {
                    if (viewModel.noteType == "document" && viewModel.docTitle.isNotBlank())
                        viewModel.docTitle
                    else
                        viewModel.textFieldValue.text
                            .lines().firstOrNull { it.isNotBlank() }
                            ?.trimStart('#').orEmpty().trim()
                            .take(60)
                }
                val backlinks = remember(allNotes, currentTitle, viewModel.noteId) {
                    if (currentTitle.isEmpty()) emptyList()
                    else allNotes.filter { note ->
                        note.id != viewModel.noteId &&
                        note.text.contains("[[$currentTitle]]")
                    }
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    MarkdownViewer(
                        markdown          = viewModel.textFieldValue.text,
                        modifier          = Modifier.weight(1f),
                        onWikiLinkClick   = { title ->
                            val target = allNotes.find { note ->
                                note.text.lines()
                                    .firstOrNull { it.isNotBlank() }
                                    ?.trimStart('#').orEmpty().trim()
                                    .take(60) == title
                            }
                            if (target != null) onNavigateToNote(target.id)
                        },
                        onChecklistToggle = viewModel::toggleChecklistItem
                    )

                    if (backlinks.isNotEmpty()) {
                        BacklinksPanel(
                            backlinks   = backlinks,
                            onNoteClick = { onNavigateToNote(it.id) }
                        )
                    }
                }
            } else {
                // ── Editor com espaço reservado para toolbar lateral ──────────
                BasicTextField(
                    value         = viewModel.textFieldValue,
                    onValueChange = viewModel::onTextChanged,
                    modifier      = Modifier
                        .fillMaxSize()
                        .padding(
                            start   = 20.dp,
                            end     = 52.dp, // reservar espaço para a toolbar lateral
                            top     = 16.dp,
                            bottom  = 16.dp
                        )
                        // Atalhos de teclado (Ctrl/Cmd + ...) para usuários com
                        // teclado físico/bluetooth. Devolve `false` quando o evento
                        // não corresponde a um atalho, pra digitação normal seguir.
                        .onPreviewKeyEvent { ev ->
                            if (ev.type != androidx.compose.ui.input.key.KeyEventType.KeyDown) return@onPreviewKeyEvent false
                            if (!(ev.isCtrlPressed || ev.isMetaPressed)) return@onPreviewKeyEvent false
                            when (ev.key) {
                                androidx.compose.ui.input.key.Key.Z -> {
                                    if (ev.isShiftPressed) viewModel.redo() else viewModel.undo()
                                    true
                                }
                                androidx.compose.ui.input.key.Key.Y -> { viewModel.redo(); true }
                                androidx.compose.ui.input.key.Key.S -> { viewModel.saveNote(folderId); true }
                                androidx.compose.ui.input.key.Key.B -> { viewModel.applyFormat(FormatAction.Bold); true }
                                androidx.compose.ui.input.key.Key.I -> { viewModel.applyFormat(FormatAction.Italic); true }
                                androidx.compose.ui.input.key.Key.U -> { viewModel.applyFormat(FormatAction.Underline); true }
                                androidx.compose.ui.input.key.Key.K -> { viewModel.applyFormat(FormatAction.Link); true }
                                androidx.compose.ui.input.key.Key.LeftBracket -> {
                                    viewModel.applyFormat(FormatAction.NoteLink); true
                                }
                                else -> false
                            }
                        },
                    textStyle   = TextStyle(
                        color      = TextPrimary,
                        fontSize   = editorFontSizeSp,
                        lineHeight = editorLineHeightSp,
                        fontFamily = StyleFont
                    ),
                    cursorBrush = SolidColor(Accent)
                )
            }

            // ── Toolbar lateral flutuante ─────────────────────────────────────
            if (!viewModel.isPreviewMode) {
                FormattingToolbar(
                    modifier      = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 4.dp)
                        .heightIn(max = 480.dp),
                    onAction      = viewModel::applyFormat,
                    activeFormats = emptySet(),
                    isVisible     = isKeyboardOpen || viewModel.noteType == "document"
                )
            }
        }
    }

    if (showHistorySheet) {
        HistoryVersionsSheet(
            isPro            = isPro,
            versions         = versions,
            onDismiss        = { showHistorySheet = false },
            onRestoreVersion = {
                viewModel.restoreVersion(it)
                showHistorySheet = false
            },
            onNavigateToPaywall = onNavigateToPaywall
        )
    }

    // ── Diálogo: Lembrete ────────────────────────────────────────────────────
    if (viewModel.showReminderDialog) {
        DateTimePickerDialog(
            initialMs = viewModel.reminderAt,
            onConfirm = viewModel::setReminder,
            onDismiss = viewModel::closeReminderDialog
        )
    }

    // ── Diálogo: Definir senha ────────────────────────────────────────────────
    if (showSetPasswordDialog) {
        SetPasswordDialog(
            onConfirm = { password ->
                viewModel.setNotePassword(password)
                showSetPasswordDialog = false
            },
            onDismiss = { showSetPasswordDialog = false }
        )
    }

    if (showRemovePasswordDialog) {
        RemovePasswordConfirmDialog(
            onConfirm = {
                viewModel.removeNotePassword()
                showRemovePasswordDialog = false
            },
            onDismiss = { showRemovePasswordDialog = false }
        )
    }

    // ── External Link Dialog ─────────────────────────────────────────────────
    if (viewModel.linkDialog.show) {
        LinkInsertDialog(
            url     = viewModel.linkDialog.url,
            label   = viewModel.linkDialog.label,
            onUrlChange   = viewModel::onLinkUrlChanged,
            onLabelChange = viewModel::onLinkLabelChanged,
            onConfirm = viewModel::confirmLink,
            onDismiss = viewModel::dismissLinkDialog
        )
    }

    // ── Note-Link Dialog ─────────────────────────────────────────────────────
    if (viewModel.noteLinkDialog.show) {
        NoteLinkPickerDialog(
            query = viewModel.noteLinkDialog.query,
            notes = allNotes.filter { note ->
                note.id != viewModel.noteId &&
                (viewModel.noteLinkDialog.query.isBlank() ||
                 note.text.contains(viewModel.noteLinkDialog.query, ignoreCase = true))
            },
            onQueryChange = viewModel::onNoteLinkQueryChanged,
            onSelect      = viewModel::confirmNoteLink,
            onDismiss     = viewModel::dismissNoteLinkDialog
        )
    }

    if (showShareDialog) {
        ShareLinkDialog(
            state     = shareState,
            onDismiss = { showShareDialog = false; viewModel.clearShareLink() }
        )
    }
}

