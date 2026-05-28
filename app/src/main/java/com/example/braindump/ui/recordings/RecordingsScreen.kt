package com.example.braindump.ui.recordings

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.braindump.ui.dump.AudioNotePlayer
import com.example.braindump.ui.theme.*
import com.example.braindump.utils.formatRelativeTime

@Composable
fun RecordingsScreen(
    onNavigateBack: () -> Unit,
    viewModel: RecordingsViewModel = hiltViewModel()
) {
    val notes by viewModel.audioNotes.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        // Cabeçalho
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Surface)
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Voltar",
                    tint = TextPrimary
                )
            }
            Text(
                text       = "gravações",
                color      = TextPrimary,
                fontSize   = 18.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = DmSans,
                modifier   = Modifier.padding(start = 4.dp)
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text      = "${notes.size} arquivo${if (notes.size != 1) "s" else ""}",
                color     = TextTertiary,
                fontSize  = 12.sp,
                fontFamily = DmSans,
                modifier  = Modifier.padding(end = 16.dp)
            )
        }

        HorizontalDivider(color = Border, thickness = 1.dp)

        if (notes.isEmpty()) {
            com.example.braindump.ui.shared.components.EmptyState(
                emoji      = "🎙",
                cyberGlyph = "⊟ NO_AUDIO ⊟",
                headline   = "nenhuma gravação ainda",
                sub        = "segure o microfone na tela inicial para gravar"
            )
        } else {
            LazyColumn(
                modifier       = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(notes, key = { it.id }) { note ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Surface, RoundedCornerShape(14.dp))
                            .padding(16.dp)
                    ) {
                        AudioNotePlayer(note = note)

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment     = Alignment.CenterVertically
                        ) {
                            Text(
                                text      = formatRelativeTime(note.createdAt),
                                color     = TextTertiary,
                                fontSize  = 11.sp,
                                fontFamily = DmSans
                            )
                            @Suppress("TextLiteralCorrection")
                            TextButton(
                                onClick          = { viewModel.deleteAudioNote(note) },
                                contentPadding   = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    "deletar",
                                    color      = Danger,
                                    fontSize   = 12.sp,
                                    fontFamily = DmSans
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
