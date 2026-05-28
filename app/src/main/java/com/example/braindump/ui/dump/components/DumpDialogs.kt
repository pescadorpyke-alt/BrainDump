package com.example.braindump.ui.dump.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.braindump.domain.model.Folder
import com.example.braindump.domain.model.Note
import com.example.braindump.ui.dump.tagPalette
import com.example.braindump.ui.theme.*

/**
 * Dialogs leves usados em DumpScreen — mover-para-pasta, escolher tags,
 * editar nota. Extraídos para reduzir o tamanho do arquivo principal.
 */

@Composable
fun MoveToFolderDialog(
    folders:   List<Folder>,
    onSelect:  (String?) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title            = { Text("Mover para pasta", color = TextPrimary, fontFamily = DmSans) },
        containerColor   = SurfaceElevated,
        text = {
            LazyColumn {
                item {
                    TextButton(
                        onClick  = { onSelect(null) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Nenhuma (Entrada)", color = TextSecondary)
                    }
                }
                itemsIndexed(folders) { _, folder ->
                    TextButton(
                        onClick  = { onSelect(folder.id) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(folder.name, color = TextPrimary)
                    }
                }
            }
        },
        confirmButton = {}
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TagSelectionDialog(
    currentTags:   List<String>,
    onTagsChanged: (List<String>) -> Unit,
    onDismiss:     () -> Unit
) {
    var selected by remember { mutableStateOf(currentTags.toSet()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title            = { Text("Tags", color = TextPrimary, fontFamily = DmSans) },
        containerColor   = SurfaceElevated,
        text = {
            FlowRow(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement   = Arrangement.spacedBy(8.dp)
            ) {
                tagPalette.forEach { (tag, color) ->
                    val isSelected = selected.contains(tag)
                    FilterChip(
                        selected = isSelected,
                        onClick  = {
                            selected = if (isSelected) selected - tag else selected + tag
                        },
                        label  = { Text(tag) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = color.copy(alpha = 0.2f),
                            selectedLabelColor     = color
                        )
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onTagsChanged(selected.toList()) }) {
                Text("Confirmar", color = Accent)
            }
        }
    )
}

@Composable
fun EditNoteDialog(
    note:      Note,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var text by remember { mutableStateOf(note.text) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title            = { Text("Editar Nota", color = TextPrimary) },
        containerColor   = SurfaceElevated,
        text = {
            OutlinedTextField(
                value         = text,
                onValueChange = { text = it },
                modifier      = Modifier.fillMaxWidth(),
                colors        = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor   = Accent,
                    unfocusedBorderColor = Border
                )
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(text) }) { Text("Salvar", color = Accent) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = TextSecondary) }
        }
    )
}
