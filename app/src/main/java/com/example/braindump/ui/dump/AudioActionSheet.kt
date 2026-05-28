package com.example.braindump.ui.dump

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.braindump.domain.model.Folder
import com.example.braindump.ui.shared.components.AuthField
import com.example.braindump.ui.theme.*
import com.example.braindump.utils.formatDuration

private val BtnShape = RoundedCornerShape(14.dp)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioActionSheet(
    durationMs: Long,
    folders: List<Folder>,
    onTranscribe: (folderId: String?) -> Unit,
    onSaveAudio: (name: String, folderId: String?, saveToGallery: Boolean) -> Unit,
    onDiscard: () -> Unit
) {
    var selectedFolderId by remember { mutableStateOf<String?>(null) }
    var showSaveDialog   by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceElevated)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Handle
        Box(
            modifier = Modifier
                .width(36.dp)
                .height(3.dp)
                .clip(CircleShape)
                .background(TextTertiary)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text       = "gravação finalizada",
            color      = TextPrimary,
            fontSize   = 16.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = DmSans
        )

        // Duração em destaque
        Text(
            text       = formatDuration(durationMs),
            color      = TextSecondary,
            fontSize   = 28.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = DmSans,
            modifier   = Modifier.padding(top = 4.dp, bottom = 24.dp)
        )

        // Seletor de pasta
        if (folders.isNotEmpty()) {
            Text(
                text       = "pasta (opcional)",
                color      = TextTertiary,
                fontSize   = 11.sp,
                fontFamily = DmSans,
                modifier   = Modifier
                    .align(Alignment.Start)
                    .padding(bottom = 8.dp)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedFolderId == null,
                    onClick  = { selectedFolderId = null },
                    label    = {
                        Text("nenhuma", fontSize = 12.sp, fontFamily = DmSans)
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = TextPrimary,
                        selectedLabelColor     = Background
                    )
                )
                folders.take(3).forEach { folder ->
                    FilterChip(
                        selected = selectedFolderId == folder.id,
                        onClick  = { selectedFolderId = folder.id },
                        label    = {
                            Text(folder.name, fontSize = 12.sp, fontFamily = DmSans)
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TextPrimary,
                            selectedLabelColor     = Background
                        )
                    )
                }
            }
        }

        // Ação: transcrever
        Button(
            onClick  = { onTranscribe(selectedFolderId) },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape  = BtnShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = TextPrimary,
                contentColor   = Background
            )
        ) {
            Text(
                "transcrever para texto",
                fontSize   = 15.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = DmSans
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Ação: salvar como áudio
        OutlinedButton(
            onClick  = { showSaveDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape  = BtnShape,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
            border = androidx.compose.foundation.BorderStroke(1.dp, Border)
        ) {
            Text(
                "salvar como áudio",
                fontSize   = 15.sp,
                fontFamily = DmSans
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Ação: descartar
        TextButton(
            onClick  = onDiscard,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                "descartar",
                color      = Danger,
                fontSize   = 14.sp,
                fontFamily = DmSans
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }

    if (showSaveDialog) {
        SaveAudioDialog(
            onConfirm = { name, saveToGallery ->
                onSaveAudio(name, selectedFolderId, saveToGallery)
                showSaveDialog = false
            },
            onDismiss = { showSaveDialog = false }
        )
    }
}

@Composable
fun SaveAudioDialog(
    onConfirm: (name: String, saveToGallery: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var name          by remember { mutableStateOf("") }
    var saveToGallery by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "nomear gravação",
                color      = TextPrimary,
                fontFamily = DmSans,
                fontWeight = FontWeight.Medium
            )
        },
        text = {
            Column {
                AuthField(
                    value         = name,
                    onValueChange = { name = it },
                    placeholder   = "ex: reunião, ideia, lembrete..."
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier          = Modifier.fillMaxWidth()
                ) {
                    @Suppress("TextLiteralCorrection")
                    Checkbox(
                        checked         = saveToGallery,
                        onCheckedChange = { saveToGallery = it },
                        colors          = CheckboxDefaults.colors(
                            checkedColor   = TextPrimary,
                            checkmarkColor = Background
                        )
                    )
                    Text(
                        "salvar também na galeria",
                        color      = TextSecondary,
                        fontSize   = 14.sp,
                        fontFamily = DmSans
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val finalName = name.ifBlank { "gravação_${System.currentTimeMillis()}" }
                onConfirm(finalName, saveToGallery)
            }) {
                Text("salvar", color = TextPrimary, fontFamily = DmSans)
            }
        },
        dismissButton = {
            @Suppress("TextLiteralCorrection")
            TextButton(onClick = onDismiss) {
                Text("cancelar", color = TextSecondary, fontFamily = DmSans)
            }
        },
        containerColor = SurfaceElevated
    )
}

