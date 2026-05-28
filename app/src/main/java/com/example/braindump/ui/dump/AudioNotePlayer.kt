package com.example.braindump.ui.dump

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.braindump.domain.model.Note
import com.example.braindump.ui.theme.*
import com.example.braindump.utils.formatDuration

/**
 * Player de uma nota de áudio na lista. Não detém MediaPlayer próprio — observa
 * o [AudioPlaybackVm], que por sua vez delega ao `AudioPlaybackManager` singleton.
 * Resultado: um único MediaPlayer no app inteiro, mesmo com várias audio notes
 * visíveis no LazyColumn.
 */
@Composable
fun AudioNotePlayer(
    note: Note,
    vm: AudioPlaybackVm = hiltViewModel()
) {
    val playingId  by vm.currentNoteId.collectAsStateWithLifecycle()
    val isPlaying  by vm.isPlaying.collectAsStateWithLifecycle()
    val positionMs by vm.positionMs.collectAsStateWithLifecycle()
    val durationMs by vm.durationMs.collectAsStateWithLifecycle()

    val isThisNote = playingId == note.id
    val progress   = if (isThisNote && durationMs > 0) positionMs.toFloat() / durationMs else 0f
    val showPause  = isThisNote && isPlaying

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceSecondary, MaterialTheme.shapes.medium)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = {
                if (showPause) vm.pause()
                else note.audioPath?.let { vm.play(note.id, it) }
            },
            modifier = Modifier
                .size(40.dp)
                .background(SurfaceElevated, CircleShape)
        ) {
            Icon(
                imageVector = if (showPause) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = if (showPause) "Pausar" else "Reproduzir",
                tint = TextPrimary,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text  = note.audioName ?: "gravação",
                color = TextPrimary,
                fontSize = 14.sp
            )
            Spacer(Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(2.dp).clip(CircleShape),
                color      = TextPrimary,
                trackColor = TextTertiary,
            )
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text     = formatDuration(if (isThisNote) positionMs else 0L),
                    color    = TextTertiary,
                    fontSize = 11.sp
                )
                Text(
                    text     = formatDuration(note.audioDuration ?: 0L),
                    color    = TextTertiary,
                    fontSize = 11.sp
                )
            }
        }
    }
}
