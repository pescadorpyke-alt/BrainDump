package com.example.braindump.ui.dump

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.braindump.ui.theme.*

@Composable
fun VoiceRecorderButton(
    voiceState: VoiceRecorderState,
    onStartRecording: (android.content.Context) -> Unit,
    onStopRecording: () -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current

    when (voiceState) {
        is VoiceRecorderState.Idle -> {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(SurfaceElevated, CircleShape)
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onLongPress = { onStartRecording(context) }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("🎙", fontSize = 20.sp)
            }
        }

        is VoiceRecorderState.Recording -> {
            val pulseAnim = rememberInfiniteTransition(label = "pulse")
            val scale by pulseAnim.animateFloat(
                initialValue = 1f,
                targetValue = 1.18f,
                animationSpec = infiniteRepeatable(
                    animation = tween(600, easing = EaseInOut),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "scale"
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconButton(
                    onClick = onCancel,
                    modifier = Modifier
                        .size(40.dp)
                        .background(SurfaceSecondary, CircleShape)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Cancelar", tint = TextSecondary)
                }

                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .scale(scale)
                        .background(Danger, CircleShape)
                        .pointerInput(Unit) {
                            detectTapGestures(onTap = { onStopRecording() })
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .background(Color.White, CircleShape)
                    )
                }
            }
        }

        is VoiceRecorderState.Transcribing -> {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(SurfaceElevated, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = TextSecondary,
                    strokeWidth = 2.dp
                )
            }
        }

        else -> {
            // AwaitingAction or Error: handled outside
        }
    }
}
