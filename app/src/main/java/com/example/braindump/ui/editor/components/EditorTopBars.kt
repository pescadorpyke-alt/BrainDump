package com.example.braindump.ui.editor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AlarmAdd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Redo
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.braindump.domain.model.NoteVisibility
import com.example.braindump.ui.shared.components.cyber.cyberScanlines
import com.example.braindump.ui.theme.*

/**
 * Os dois layouts de TopBar do NoteEditorScreen extraídos. Cada um era um
 * bloco enorme inline no slot `topBar` do Scaffold — ~100 e ~140 linhas
 * respectivamente. Agora ambos são Composables puros, com state e callbacks
 * passados explicitamente.
 */

@Composable
fun DocumentTopBar(
    noteId: String?,
    docTitle: String,
    text: String,
    reminderAt: Long?,
    isFocusMode: Boolean,
    backlinkCount: Int,
    canUndo: Boolean,
    canRedo: Boolean,
    onDocTitleChange: (String) -> Unit,
    onNavigateBack: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onShowHistory: () -> Unit,
    onOpenReminder: () -> Unit,
    onToggleFocus: () -> Unit,
    onSave: () -> Unit
) {
    Column(modifier = Modifier.background(Surface)) {
        // Linha 1: navegação e ações
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = TextPrimary)
            }
            // Undo / Redo (disabled visualmente quando não há histórico)
            IconButton(onClick = onUndo, enabled = canUndo) {
                Icon(
                    Icons.Default.Undo, "Desfazer",
                    tint = if (canUndo) TextPrimary else TextTertiary.copy(alpha = 0.4f)
                )
            }
            IconButton(onClick = onRedo, enabled = canRedo) {
                Icon(
                    Icons.Default.Redo, "Refazer",
                    tint = if (canRedo) TextPrimary else TextTertiary.copy(alpha = 0.4f)
                )
            }
            Spacer(Modifier.weight(1f))
            if (noteId != null) {
                IconButton(onClick = onShowHistory) {
                    Icon(Icons.Default.History, null, tint = TextPrimary)
                }
                IconButton(onClick = onOpenReminder) {
                    Icon(
                        if (reminderAt != null) Icons.Default.Alarm else Icons.Default.AlarmAdd,
                        null,
                        tint = if (reminderAt != null) Accent else TextPrimary
                    )
                }
            }
            IconButton(onClick = onToggleFocus) {
                Icon(
                    if (isFocusMode) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                    null,
                    tint = if (isFocusMode) Accent else TextPrimary
                )
            }
            IconButton(onClick = onSave) {
                Icon(Icons.Default.Check, null, tint = Accent)
            }
        }

        // Linha 2: título grande
        BasicTextField(
            value = docTitle,
            onValueChange = onDocTitleChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 4.dp)
                .padding(bottom = 12.dp),
            textStyle = TextStyle(
                color = TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = StyleFont
            ),
            cursorBrush = SolidColor(TextPrimary),
            singleLine = true,
            decorationBox = { inner ->
                if (docTitle.isEmpty()) {
                    Text(
                        "título do documento",
                        color = TextTertiary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = StyleFont
                    )
                }
                inner()
            }
        )

        // Linha 3: metadata (só para notas salvas)
        if (noteId != null) {
            val wordCount = remember(text) {
                text.trim().split("\\s+".toRegex()).count { it.isNotEmpty() }
            }
            val readingMin = (wordCount / 200).coerceAtLeast(1)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DocMetaChip(Icons.Default.Timer, "leitura $readingMin min")
                if (backlinkCount > 0) {
                    DocMetaChip(Icons.Default.Link, "$backlinkCount links")
                }
            }
        }

        HorizontalDivider(color = Border, thickness = 1.dp)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DumpTopBar(
    noteId: String?,
    noteType: String,
    reminderAt: Long?,
    isFocusMode: Boolean,
    isPro: Boolean,
    isPasswordProtected: Boolean,
    isDecoySession: Boolean,
    visibility: NoteVisibility,
    editorFontSize: String,
    editorLineSpacing: String,
    canUndo: Boolean,
    canRedo: Boolean,
    onNavigateBack: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onShowHistory: () -> Unit,
    onOpenReminder: () -> Unit,
    onShareClick: () -> Unit,
    onPasswordClick: () -> Unit,
    onVisibilityChange: (NoteVisibility) -> Unit,
    onEditorFontSize: (String) -> Unit,
    onEditorLineSpacing: (String) -> Unit,
    onToggleFocus: () -> Unit,
    onSave: () -> Unit
) {
    val isCyberpunk = AppStyleCurrent.key == "cyberpunk"
    TopAppBar(
        modifier = if (isCyberpunk) Modifier.cyberScanlines() else Modifier,
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Surface),
        title = {
            Text(
                when {
                    noteId != null            -> "editar nota"
                    noteType == "checklist"   -> "nova checklist"
                    else                      -> "nova nota"
                },
                color = TextPrimary, fontFamily = DmSans, fontSize = 16.sp
            )
        },
        navigationIcon = {
            IconButton(onClick = onNavigateBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar", tint = TextPrimary)
            }
        },
        actions = {
            IconButton(onClick = onUndo, enabled = canUndo) {
                Icon(
                    Icons.Default.Undo, "Desfazer",
                    tint = if (canUndo) TextPrimary else TextTertiary.copy(alpha = 0.4f)
                )
            }
            IconButton(onClick = onRedo, enabled = canRedo) {
                Icon(
                    Icons.Default.Redo, "Refazer",
                    tint = if (canRedo) TextPrimary else TextTertiary.copy(alpha = 0.4f)
                )
            }
            if (noteId != null) {
                IconButton(onClick = onShowHistory) {
                    Icon(Icons.Default.History, "Histórico", tint = TextPrimary)
                }
                IconButton(onClick = onOpenReminder) {
                    Icon(
                        if (reminderAt != null) Icons.Default.Alarm else Icons.Default.AlarmAdd,
                        "Lembrete",
                        tint = if (reminderAt != null) Accent else TextPrimary
                    )
                }
            }

            IconButton(onClick = onShareClick) {
                Icon(Icons.Default.Share, "Compartilhar", tint = TextPrimary)
            }

            IconButton(onClick = onPasswordClick) {
                Icon(
                    if (isPasswordProtected) Icons.Default.Lock else Icons.Default.LockOpen,
                    "Senha",
                    tint = if (isPasswordProtected) Accent else TextPrimary
                )
            }

            if (!isDecoySession) {
                VisibilityMenuButton(
                    visibility = visibility,
                    onVisibilityChange = onVisibilityChange
                )
            }

            TextAppearanceMenuButton(
                editorFontSize = editorFontSize,
                editorLineSpacing = editorLineSpacing,
                onEditorFontSize = onEditorFontSize,
                onEditorLineSpacing = onEditorLineSpacing
            )

            IconButton(onClick = onToggleFocus) {
                Icon(
                    if (isFocusMode) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                    "Modo foco",
                    tint = if (isFocusMode) Accent else TextPrimary
                )
            }
            IconButton(onClick = onSave) {
                Icon(Icons.Default.Check, "Salvar", tint = TextPrimary)
            }
        }
    )
}

@Composable
private fun VisibilityMenuButton(
    visibility: NoteVisibility,
    onVisibilityChange: (NoteVisibility) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    IconButton(onClick = { expanded = true }) {
        Icon(
            if (visibility == NoteVisibility.PRIVATE) Icons.Default.Lock else Icons.Default.Public,
            "Visibilidade", tint = TextPrimary
        )
    }
    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
        DropdownMenuItem(
            text = { Text("Privada (Só Principal)") },
            onClick = { onVisibilityChange(NoteVisibility.PRIVATE); expanded = false },
            leadingIcon = { Icon(Icons.Default.Lock, null) }
        )
        DropdownMenuItem(
            text = { Text("Geral (Aparece em Todas)") },
            onClick = { onVisibilityChange(NoteVisibility.GENERAL); expanded = false },
            leadingIcon = { Icon(Icons.Default.Public, null) }
        )
    }
}

@Composable
private fun TextAppearanceMenuButton(
    editorFontSize: String,
    editorLineSpacing: String,
    onEditorFontSize: (String) -> Unit,
    onEditorLineSpacing: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(Icons.Default.TextFields, "Aparência do texto", tint = TextPrimary)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            Text(
                "tamanho",
                color = TextTertiary, fontSize = 11.sp, fontFamily = DmSans,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
            listOf("small" to "pequeno", "medium" to "médio", "large" to "grande", "xlarge" to "enorme")
                .forEach { (key, label) ->
                    DropdownMenuItem(
                        text = { Text(label, fontFamily = DmSans) },
                        onClick = { onEditorFontSize(key); expanded = false },
                        leadingIcon = {
                            if (editorFontSize == key) {
                                Icon(Icons.Default.Check, null, tint = Accent, modifier = Modifier.size(16.dp))
                            } else Spacer(Modifier.size(16.dp))
                        }
                    )
                }
            HorizontalDivider(color = Border)
            Text(
                "espaçamento",
                color = TextTertiary, fontSize = 11.sp, fontFamily = DmSans,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
            listOf("compact" to "compacto", "normal" to "normal", "relaxed" to "espaçado")
                .forEach { (key, label) ->
                    DropdownMenuItem(
                        text = { Text(label, fontFamily = DmSans) },
                        onClick = { onEditorLineSpacing(key); expanded = false },
                        leadingIcon = {
                            if (editorLineSpacing == key) {
                                Icon(Icons.Default.Check, null, tint = Accent, modifier = Modifier.size(16.dp))
                            } else Spacer(Modifier.size(16.dp))
                        }
                    )
                }
        }
    }
}
