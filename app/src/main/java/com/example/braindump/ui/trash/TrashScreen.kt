package com.example.braindump.ui.trash

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.RestoreFromTrash
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.braindump.domain.model.Note
import com.example.braindump.ui.theme.*
import kotlin.math.max

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrashScreen(
    onNavigateBack: () -> Unit,
    viewModel: TrashViewModel = hiltViewModel()
) {
    val notes by viewModel.deletedNotes.collectAsStateWithLifecycle()
    var showConfirmEmpty by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text      = "lixeira",
                        color     = TextPrimary,
                        fontSize  = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = TextPrimary)
                    }
                },
                actions = {
                    if (notes.isNotEmpty()) {
                        TextButton(onClick = { showConfirmEmpty = true }) {
                            Text("esvaziar", color = Accent, fontSize = 13.sp)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Background)
            )
        }
    ) { padding ->
        if (notes.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                com.example.braindump.ui.shared.components.EmptyState(
                    emoji      = "🗑",
                    cyberGlyph = "⊟ TRASH_EMPTY ⊟",
                    headline   = "lixeira vazia",
                    sub        = "notas excluídas aparecem aqui por 30 dias"
                )
            }
        } else {
            LazyColumn(
                modifier            = Modifier.fillMaxSize().padding(padding),
                contentPadding      = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(notes, key = { it.id }) { note ->
                    TrashNoteItem(
                        note       = note,
                        onRestore  = { viewModel.restore(note) },
                        onDelete   = { viewModel.hardDelete(note) }
                    )
                }
            }
        }
    }

    if (showConfirmEmpty) {
        AlertDialog(
            onDismissRequest = { showConfirmEmpty = false },
            title   = { Text("Esvaziar lixeira?", color = TextPrimary) },
            text    = { Text("Todas as notas serão excluídas permanentemente.", color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.emptyTrash()
                    showConfirmEmpty = false
                }) { Text("Excluir", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmEmpty = false }) { Text("Cancelar", color = TextSecondary) }
            },
            containerColor = Surface
        )
    }
}

@Composable
private fun TrashNoteItem(
    note:      Note,
    onRestore: () -> Unit,
    onDelete:  () -> Unit
) {
    val daysLeft = note.deletedAt?.let { deletedAt ->
        val elapsed = System.currentTimeMillis() - deletedAt
        val remaining = 30 - (elapsed / (24 * 60 * 60 * 1000L)).toInt()
        max(0, remaining)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Surface, RoundedCornerShape(10.dp))
            .border(1.dp, Border, RoundedCornerShape(10.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            val preview = if (note.noteType == "document" && note.title.isNotBlank())
                note.title
            else
                note.text.lines().firstOrNull { it.isNotBlank() }?.take(80) ?: note.id.take(8)
            Text(
                text     = preview,
                color    = TextPrimary,
                fontSize = 14.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (daysLeft != null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text     = "expira em $daysLeft dia${if (daysLeft != 1) "s" else ""}",
                    color    = if (daysLeft <= 3) Accent.copy(alpha = 0.9f) else TextSecondary,
                    fontSize = 11.sp
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        IconButton(onClick = onRestore) {
            Icon(Icons.Default.RestoreFromTrash, contentDescription = "Restaurar", tint = Accent)
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Default.Delete, contentDescription = "Excluir", tint = MaterialTheme.colorScheme.error)
        }
    }
}
