package com.example.braindump.ui.dump

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.Manifest
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DriveFileMove
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.braindump.domain.model.Folder
import com.example.braindump.domain.model.Note
import com.example.braindump.ui.dump.components.BraindumpBottomBar
import com.example.braindump.ui.dump.components.DumpHeader
import com.example.braindump.ui.dump.components.EditNoteDialog
import com.example.braindump.ui.dump.components.MoveToFolderDialog
import com.example.braindump.ui.dump.components.NoteInputBar
import com.example.braindump.ui.dump.components.NoteItem
import com.example.braindump.ui.dump.components.NoteMenuAction
import com.example.braindump.ui.dump.components.QuickActionChip
import com.example.braindump.ui.dump.components.QuickActionsRow
import com.example.braindump.ui.dump.components.SelectionActionBar
import com.example.braindump.ui.dump.components.TagSelectionDialog
import com.example.braindump.ui.dump.components.VoiceActionSheet
import com.example.braindump.ui.shared.StyledNoteCard
import com.example.braindump.ui.shared.components.cyber.GlitchText
import com.example.braindump.ui.theme.*
import kotlinx.coroutines.launch
import java.util.*
import kotlin.math.abs

// ── Cores de tag ──────────────────────────────────────────────────────────

val tagPalette = listOf(
    "trabalho"  to Color(0xFF4A9EFF),
    "pessoal"   to Color(0xFF4ADE80),
    "ideia"     to Color(0xFFA78BFA),
    "urgente"   to Color(0xFFFB7185),
    "compras"   to Color(0xFFFBBF24),
    "saúde"     to Color(0xFF2DD4BF),
    "estudo"    to Color(0xFFF97316),
    "família"   to Color(0xFFEC4899),
)

fun tagColor(tag: String): Color =
    tagPalette.find { it.first == tag }?.second ?: Color(0xFF888888)

private val folderChipColors = listOf(
    Color(0xFF4A9EFF), Color(0xFF4ADE80), Color(0xFFA78BFA),
    Color(0xFFFBBF24), Color(0xFF2DD4BF), Color(0xFFF97316), Color(0xFFEC4899)
)

fun folderDotColor(name: String): Color =
    folderChipColors[abs(name.hashCode()) % folderChipColors.size]

// ── DumpScreen ────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun DumpScreen(
    onNavigateToOrganized:  () -> Unit,
    onNavigateToSettings:   () -> Unit,
    onNavigateToFolders:    () -> Unit,
    onNavigateToRecordings: () -> Unit,
    onNavigateToStats:      () -> Unit,
    onNavigateToSharedList: () -> Unit,
    onNavigateToCanvas:     () -> Unit,
    onNavigateToSearch:     () -> Unit,
    onNavigateToGraph:      () -> Unit = {},
    onNavigateToPaywall:    () -> Unit = {},
    onNavigateToEditor:     (folderId: String?, noteType: String) -> Unit = { _, _ -> },
    onNavigateToDailyNote:  () -> Unit = {},
    viewModel: DumpViewModel = hiltViewModel()
) {
    val notes         by viewModel.notes.collectAsStateWithLifecycle()
    val folders       by viewModel.folders.collectAsStateWithLifecycle()
    val voiceState    by viewModel.voiceState.collectAsStateWithLifecycle()
    val focusMode     by viewModel.focusMode.collectAsStateWithLifecycle()
    val isPro         by viewModel.isPro.collectAsStateWithLifecycle()
    val pendingDelete by viewModel.pendingDelete.collectAsStateWithLifecycle()
    val selectedIds      by viewModel.selectedIds.collectAsStateWithLifecycle()
    val isSelectionMode  by viewModel.isSelectionMode.collectAsStateWithLifecycle()

    var inputText          by remember { mutableStateOf("") }
    var selectedFolderId   by remember { mutableStateOf<String?>(null) }

    val filteredNotes = remember(notes, selectedFolderId) {
        if (selectedFolderId == null) notes
        else notes.filter { it.folderId == selectedFolderId }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope             = rememberCoroutineScope()
    val context           = LocalContext.current
    val clipboardManager  = LocalClipboardManager.current

    var selectedNoteForMenu    by remember { mutableStateOf<Note?>(null) }
    var showMoveToFolderDialog by remember { mutableStateOf(false) }
    var showTagDialog          by remember { mutableStateOf(false) }
    var noteToEdit             by remember { mutableStateOf<Note?>(null) }
    var showTypePicker         by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> if (granted) viewModel.startRecording(context) {} }

    LaunchedEffect(voiceState) {
        if (voiceState is VoiceRecorderState.Error) {
            snackbarHostState.showSnackbar((voiceState as VoiceRecorderState.Error).message)
            viewModel.dismissVoiceError()
        }
    }

    LaunchedEffect(pendingDelete) {
        if (pendingDelete != null) {
            val result = snackbarHostState.showSnackbar(
                message    = "nota excluída",
                actionLabel = "desfazer",
                duration   = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.undoDelete()
            } else {
                viewModel.confirmDelete()
            }
        }
    }

    // ── Tela de gravação em fullscreen ─────────────────────────────────────
    if (voiceState is VoiceRecorderState.Recording) {
        RecordingFullScreen(
            onStop   = { viewModel.stopRecording() },
            onCancel = { viewModel.cancelRecording() }
        )
    }

    // ── AwaitingAction sheet ───────────────────────────────────────────────
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val showSheet  = voiceState is VoiceRecorderState.AwaitingAction

    Scaffold(
        containerColor = Background,
        snackbarHost   = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(data, containerColor = SurfaceElevated,
                    contentColor = TextPrimary, actionColor = TextSecondary)
            }
        },
        bottomBar = {
            if (!focusMode) {
                BraindumpBottomBar(
                    onNavigateToFolders   = onNavigateToFolders,
                    onNavigateToOrganized = onNavigateToOrganized,
                    onNavigateToSettings  = onNavigateToSettings,
                    onNewNote             = { showTypePicker = true }
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Action bar de seleção múltipla — substitui o header quando ativa
            if (isSelectionMode) {
                SelectionActionBar(
                    count          = selectedIds.size,
                    onCancel       = { viewModel.clearSelection() },
                    onDelete       = { viewModel.deleteSelected() },
                    onMoveToFolder = { showMoveToFolderDialog = true },
                    onPin          = { viewModel.pinSelected() }
                )
            } else {
                DumpHeader(
                    isPro                 = isPro,
                    onNavigateToDailyNote = onNavigateToDailyNote,
                    onNavigateToPaywall   = onNavigateToPaywall
                )
            }

            NoteInputBar(
                inputText     = inputText,
                onInputChange = { inputText = it },
                onSubmit      = {
                    if (inputText.isNotBlank()) {
                        viewModel.addNote(inputText)
                        inputText = ""
                    }
                },
                onMicClick    = { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) }
            )

            QuickActionsRow(
                onNavigateToCanvas     = onNavigateToCanvas,
                onNavigateToSharedList = onNavigateToSharedList,
                onNavigateToGraph      = onNavigateToGraph,
                onNavigateToStats      = onNavigateToStats,
                onNavigateToRecordings = onNavigateToRecordings,
                onNavigateToSearch     = onNavigateToSearch
            )

            // ── REDESIGN 2: Folder filter chips ─────────────────────────────
            if (folders.isNotEmpty()) {
                LazyRow(
                    contentPadding        = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier              = Modifier.padding(bottom = 8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedFolderId == null,
                            onClick  = { selectedFolderId = null },
                            label    = {
                                Text(
                                    "todas",
                                    fontSize   = 13.sp,
                                    fontFamily = DmSans
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Accent.copy(alpha = 0.12f),
                                selectedLabelColor     = Accent
                            )
                        )
                    }
                    itemsIndexed(folders) { _, folder ->
                        val dotColor = folderDotColor(folder.name)
                        FilterChip(
                            selected = selectedFolderId == folder.id,
                            onClick  = {
                                selectedFolderId = if (selectedFolderId == folder.id) null else folder.id
                            },
                            label = {
                                Row(
                                    verticalAlignment     = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(dotColor)
                                    )
                                    Text(
                                        folder.name,
                                        fontSize   = 13.sp,
                                        fontFamily = DmSans
                                    )
                                }
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Accent.copy(alpha = 0.12f),
                                selectedLabelColor     = Accent
                            )
                        )
                    }
                }
            }

            // ── REDESIGN 5: Lista de notas ──────────────────────────────────
            val folderNameById = remember(folders) { folders.associate { it.id to it.name } }

            LazyColumn(
                modifier       = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                // REDESIGN 5: Empty state com emoji
                if (filteredNotes.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillParentMaxWidth()
                                .padding(top = 80.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val isCyber = AppStyleCurrent.key == "cyberpunk"
                            Text(
                                text     = if (isCyber) "⊟ NO_DATA ⊟" else "🧠",
                                color    = if (isCyber) Accent else TextPrimary,
                                fontSize = if (isCyber) 28.sp else 40.sp
                            )
                            GlitchText(
                                text = if (selectedFolderId != null) "nenhuma nota nessa pasta"
                                       else if (isCyber) "BUFFER VAZIO — INICIE A CAPTURA"
                                       else "nenhuma nota ainda",
                                isActive = isCyber,
                                style = TextStyle(
                                    color      = TextTertiary,
                                    fontSize   = 15.sp,
                                    fontFamily = DmSans
                                )
                            )
                            Text(
                                text       = "comece digitando algo acima",
                                color      = TextTertiary,
                                fontSize   = 12.sp,
                                fontFamily = DmSans
                            )
                        }
                    }
                }

                itemsIndexed(filteredNotes, key = { _, note -> note.id }) { index, note ->
                    val isSelected = note.id in selectedIds
                    // Swipe-to-delete (só fora do modo seleção). Em selection mode
                    // o swipe causaria conflito com a interação de toggle.
                    if (isSelectionMode) {
                        NoteItem(
                            note        = note,
                            noteIndex   = index,
                            folderName  = folderNameById[note.folderId],
                            modifier    = Modifier
                                .animateItem()
                                .background(
                                    if (isSelected) Accent.copy(alpha = 0.12f) else Color.Transparent
                                ),
                            onClick     = { viewModel.toggleSelection(note.id) },
                            onLongClick = { viewModel.toggleSelection(note.id) },
                            onDelete    = { viewModel.deleteNote(note) }
                        )
                    } else {
                        val dismissState = androidx.compose.material3.rememberSwipeToDismissBoxState(
                            confirmValueChange = { value ->
                                if (value == androidx.compose.material3.SwipeToDismissBoxValue.EndToStart) {
                                    viewModel.deleteNote(note)
                                    true
                                } else false
                            },
                            positionalThreshold = { it * 0.4f }
                        )
                        androidx.compose.material3.SwipeToDismissBox(
                            state = dismissState,
                            enableDismissFromStartToEnd = false,
                            backgroundContent = {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 6.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Danger.copy(alpha = 0.15f))
                                        .padding(horizontal = 20.dp),
                                    contentAlignment = Alignment.CenterEnd
                                ) {
                                    Icon(
                                        Icons.Default.Delete, "Deletar",
                                        tint = Danger, modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        ) {
                            NoteItem(
                                note        = note,
                                noteIndex   = index,
                                folderName  = folderNameById[note.folderId],
                                modifier    = Modifier.animateItem(),
                                onClick     = { noteToEdit = note },
                                onLongClick = { viewModel.toggleSelection(note.id) },
                                onDelete    = { viewModel.deleteNote(note) }
                            )
                        }
                    }
                }
            }
        }
    }

    // ── AwaitingAction sheet ───────────────────────────────────────────────
    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.cancelRecording() },
            sheetState       = sheetState,
            containerColor   = SurfaceElevated,
            dragHandle       = { BottomSheetDefaults.DragHandle(color = Border) }
        ) {
            VoiceActionSheet(
                state      = voiceState as VoiceRecorderState.AwaitingAction,
                sheetState = sheetState,
                viewModel  = viewModel
            )
        }
    }

    // ── Menus e Diálogos ──────────────────────────────────────────────────
    if (selectedNoteForMenu != null) {
        ModalBottomSheet(
            onDismissRequest = { selectedNoteForMenu = null },
            containerColor   = SurfaceElevated,
            shape            = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
        ) {
            val note = selectedNoteForMenu!!
            Column(modifier = Modifier.padding(bottom = 32.dp)) {
                NoteMenuAction(
                    label   = if (note.isPinned) "desafixar" else "fixar",
                    icon    = Icons.Default.Star,
                    onClick = { viewModel.togglePin(note); selectedNoteForMenu = null }
                )
                NoteMenuAction(
                    label   = "copiar",
                    icon    = Icons.Default.ContentCopy,
                    onClick = {
                        clipboardManager.setText(AnnotatedString(note.text))
                        selectedNoteForMenu = null
                        scope.launch { snackbarHostState.showSnackbar("nota copiada ✓") }
                    }
                )
                NoteMenuAction(
                    label   = "tags",
                    icon    = Icons.AutoMirrored.Filled.Label,
                    onClick = { showTagDialog = true }
                )
                if (note.reminderAt != null) {
                    NoteMenuAction(
                        label   = "cancelar lembrete",
                        icon    = Icons.Default.NotificationsOff,
                        onClick = { viewModel.cancelReminder(note); selectedNoteForMenu = null }
                    )
                } else {
                    NoteMenuAction(
                        label   = "definir lembrete",
                        icon    = Icons.Default.Notifications,
                        onClick = {
                            selectedNoteForMenu = null
                            showReminderPicker(context, note) { ts -> viewModel.setReminder(note, ts) }
                        }
                    )
                }
                NoteMenuAction(
                    label   = "mover para pasta",
                    icon    = Icons.AutoMirrored.Filled.DriveFileMove,
                    onClick = { showMoveToFolderDialog = true }
                )
                NoteMenuAction(
                    label   = "excluir",
                    icon    = Icons.Default.DeleteOutline,
                    onClick = { viewModel.deleteNote(note); selectedNoteForMenu = null },
                    color   = Color(0xFFFB7185)
                )
            }
        }
    }

    // Dialog "Mover pra pasta" suporta tanto seleção única (selectedNoteForMenu)
    // quanto batch (selectedIds) — quem estiver não-vazio determina o alvo.
    if (showMoveToFolderDialog && (selectedNoteForMenu != null || isSelectionMode)) {
        MoveToFolderDialog(
            folders   = folders,
            onSelect  = { folderId ->
                if (isSelectionMode) {
                    viewModel.moveSelectedToFolder(folderId)
                } else {
                    viewModel.moveNote(selectedNoteForMenu!!.id, folderId)
                }
                showMoveToFolderDialog = false
                selectedNoteForMenu    = null
            },
            onDismiss = { showMoveToFolderDialog = false }
        )
    }

    if (showTagDialog && selectedNoteForMenu != null) {
        TagSelectionDialog(
            currentTags   = selectedNoteForMenu!!.tags,
            onTagsChanged = { newTags ->
                viewModel.updateTags(selectedNoteForMenu!!.id, newTags)
                showTagDialog       = false
                selectedNoteForMenu = null
            },
            onDismiss = { showTagDialog = false }
        )
    }

    if (noteToEdit != null) {
        EditNoteDialog(
            note      = noteToEdit!!,
            onDismiss = { noteToEdit = null },
            onConfirm = { content ->
                viewModel.editNote(noteToEdit!!.id, content)
                noteToEdit = null
            }
        )
    }

    // ── Seletor de tipo de nova nota ──────────────────────────────────────
    if (showTypePicker) {
        NoteTypePickerSheet(
            onSelect = { type ->
                showTypePicker = false
                when (type) {
                    "audio"     -> permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    "canvas"    -> onNavigateToCanvas()
                    "checklist" -> onNavigateToEditor(null, "checklist")
                    else        -> onNavigateToEditor(null, type) // "document"
                }
            },
            onDismiss = { showTypePicker = false }
        )
    }
}

fun showReminderPicker(context: android.content.Context, note: Note, onSet: (Long) -> Unit) {
    val cal = Calendar.getInstance()
    DatePickerDialog(context, { _, y, m, d ->
        cal.set(Calendar.YEAR, y)
        cal.set(Calendar.MONTH, m)
        cal.set(Calendar.DAY_OF_MONTH, d)
        TimePickerDialog(context, { _, hh, mm ->
            cal.set(Calendar.HOUR_OF_DAY, hh)
            cal.set(Calendar.MINUTE, mm)
            onSet(cal.timeInMillis)
        }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show()
    }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
}
