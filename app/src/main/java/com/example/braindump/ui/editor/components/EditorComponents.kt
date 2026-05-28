package com.example.braindump.ui.editor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.braindump.data.local.NoteVersionEntity
import com.example.braindump.domain.model.Note
import com.example.braindump.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Composables extraídos de `NoteEditorScreen.kt` (que tinha 985 linhas e
 * concentrava o editor inteiro). Cada um aqui é puro e sem state interno
 * próprio além do estritamente local da UI.
 */

@Composable
fun DocMetaChip(icon: ImageVector, label: String) {
    Row(
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, null, tint = TextTertiary, modifier = Modifier.size(11.dp))
        Text(label, color = TextTertiary, fontSize = 11.sp, fontFamily = DmSans)
    }
}

@Composable
fun BacklinksPanel(
    backlinks: List<Note>,
    onNoteClick: (Note) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth().background(Surface)
    ) {
        HorizontalDivider(color = Border, thickness = 1.dp)
        Text(
            text     = "backlinks (${backlinks.size})",
            color    = TextTertiary,
            fontSize = 11.sp,
            fontFamily = DmSans,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        backlinks.forEach { note ->
            val preview = note.text.lines().firstOrNull { it.isNotBlank() }
                ?.trimStart('#').orEmpty().trim().take(60)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNoteClick(note) }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Link, null, tint = Accent, modifier = Modifier.size(14.dp))
                Text(
                    text       = preview.ifEmpty { note.id },
                    color      = Accent,
                    fontSize   = 13.sp,
                    fontFamily = DmSans
                )
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
fun NoteUnlockScreen(
    onNavigateBack: () -> Unit,
    onUnlock: (String) -> Boolean
) {
    var input by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxSize().background(Background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(Icons.Default.Lock, null, tint = Accent, modifier = Modifier.size(40.dp))
            Text("nota protegida", color = TextPrimary, fontSize = 18.sp, fontFamily = DmSans)
            Text("insira a senha para abrir", color = TextTertiary, fontSize = 13.sp, fontFamily = DmSans)

            OutlinedTextField(
                value = input,
                onValueChange = { input = it; error = false },
                placeholder = { Text("senha", fontFamily = DmSans) },
                isError = error,
                supportingText = if (error) {
                    { Text("senha incorreta", color = MaterialTheme.colorScheme.error) }
                } else null,
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = { if (!onUnlock(input)) error = true },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Accent)
            ) {
                Text("desbloquear", color = Color.Black, fontFamily = DmSans)
            }

            TextButton(onClick = onNavigateBack) {
                Text("voltar", color = TextTertiary, fontFamily = DmSans)
            }
        }
    }
}

@Composable
fun VersionCard(version: NoteVersionEntity, onClick: () -> Unit) {
    val dateStr = remember(version.savedAt) {
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(version.savedAt))
    }
    val preview = version.text.lines().firstOrNull { it.isNotBlank() }?.take(60) ?: "(vazia)"

    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = Background
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(dateStr, color = TextTertiary, fontSize = 11.sp, fontFamily = DmSans)
            Spacer(Modifier.height(4.dp))
            Text(preview, color = TextPrimary, fontSize = 13.sp, fontFamily = DmSans, maxLines = 2)
        }
    }
}

@Composable
fun SetPasswordDialog(
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var password by remember { mutableStateOf("") }
    var confirm  by remember { mutableStateOf("") }
    val mismatch = password.isNotEmpty() && confirm.isNotEmpty() && password != confirm

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Definir senha", fontFamily = DmSans) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Senha") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = confirm,
                    onValueChange = { confirm = it },
                    label = { Text("Confirmar senha") },
                    isError = mismatch,
                    supportingText = if (mismatch) {
                        { Text("senhas não coincidem") }
                    } else null,
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(password) },
                enabled = password.isNotBlank() && password == confirm
            ) { Text("Definir", color = Accent) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
fun LinkInsertDialog(
    url: String,
    label: String,
    onUrlChange: (String) -> Unit,
    onLabelChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Inserir Link") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = url,
                    onValueChange = onUrlChange,
                    label = { Text("URL") },
                    placeholder = { Text("https://exemplo.com") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = label,
                    onValueChange = onLabelChange,
                    label = { Text("Texto do Link (opcional)") },
                    placeholder = { Text("Deixe em branco para usar a URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = url.isNotBlank()) { Text("Inserir") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
fun NoteLinkPickerDialog(
    query: String,
    notes: List<Note>,
    onQueryChange: (String) -> Unit,
    onSelect: (Note) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Linkar Nota") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    label = { Text("Buscar nota...") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (notes.isEmpty()) {
                    Text(
                        text = if (query.isBlank()) "Nenhuma nota disponível"
                               else "Nenhum resultado para \"$query\"",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 300.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(notes) { note ->
                            val preview = note.text.lines()
                                .firstOrNull { it.isNotBlank() }
                                ?.take(80) ?: "(sem conteúdo)"
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelect(note) },
                                shape = RoundedCornerShape(8.dp),
                                tonalElevation = 2.dp
                            ) {
                                Text(
                                    text = preview,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
