package com.example.braindump.ui.dump.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.braindump.ui.dump.DumpViewModel
import com.example.braindump.ui.dump.VoiceRecorderState
import com.example.braindump.ui.theme.*
import kotlinx.coroutines.launch

/**
 * Bottom sheet acionado quando uma gravação de voz termina — usuário escolhe
 * salvar como áudio, transcrever via IA ou descartar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceActionSheet(
    state:      VoiceRecorderState.AwaitingAction,
    sheetState: SheetState,
    viewModel:  DumpViewModel
) {
    val scope = rememberCoroutineScope()
    val durationStr = remember(state.durationMs) {
        val seconds = (state.durationMs / 1000).toInt()
        "%d:%02d".format(seconds / 60, seconds % 60)
    }

    Column(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Mic, null, tint = Accent, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                "Áudio gravado • $durationStr",
                color      = TextPrimary,
                fontSize   = 16.sp,
                fontFamily = DmSans,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(Modifier.height(24.dp))

        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                        viewModel.saveCurrentAudioNote("Áudio - $durationStr")
                    }
                },
                modifier = Modifier.weight(1f),
                colors   = ButtonDefaults.buttonColors(containerColor = Accent),
                shape    = RoundedCornerShape(12.dp)
            ) {
                Text("Salvar Áudio", color = AccentContent)
            }

            OutlinedButton(
                onClick = {
                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                        viewModel.cancelRecording()
                    }
                },
                modifier = Modifier.weight(1f),
                border   = BorderStroke(1.dp, Border),
                shape    = RoundedCornerShape(12.dp)
            ) {
                Text("Descartar", color = TextSecondary)
            }
        }

        Spacer(Modifier.height(12.dp))

        OutlinedButton(
            onClick = {
                scope.launch { sheetState.hide() }.invokeOnCompletion {
                    viewModel.transcribeCurrentAudio()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            border   = BorderStroke(1.dp, Border),
            shape    = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.TextFields, null, tint = TextSecondary, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text("Transcrever com IA", color = TextSecondary)
        }
    }
}
