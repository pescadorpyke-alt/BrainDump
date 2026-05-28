package com.example.braindump.ui.dump

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.braindump.ui.theme.*
import kotlinx.coroutines.delay

private const val MAX_RECORDING_SECONDS = 600   // 10 minutos

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordingFullScreen(
    onStop:   () -> Unit,
    onCancel: () -> Unit
) {
    var seconds by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (seconds < MAX_RECORDING_SECONDS) {
            delay(1_000)
            seconds++
        }
        // Auto-stop ao atingir 10 minutos
        onStop()
    }

    val timeLabel = remember(seconds) {
        "%d:%02d".format(seconds / 60, seconds % 60)
    }

    ModalBottomSheet(
        onDismissRequest = onCancel,
        sheetState       = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor   = Background,
        dragHandle       = null,
        modifier         = Modifier.fillMaxHeight(0.92f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp)
                .padding(top = 56.dp, bottom = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // ── Indicador e timer ──────────────────────────────────────────
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    verticalAlignment     = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PulsingDot()
                    Text(
                        text       = "gravando",
                        color      = TextPrimary,
                        fontSize   = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = DmSans
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text       = timeLabel,
                    color      = TextSecondary,
                    fontSize   = 15.sp,
                    fontFamily = DmSans
                )
            }

            // ── Visualizador de onda ───────────────────────────────────────
            WaveformVisualizer()

            // ── Botões ─────────────────────────────────────────────────────
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedButton(
                    onClick   = onCancel,
                    modifier  = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape     = RoundedCornerShape(14.dp),
                    border    = BorderStroke(1.dp, Border)
                ) {
                    Icon(
                        Icons.Default.Close, null,
                        tint     = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text       = "cancelar",
                        color      = TextSecondary,
                        fontSize   = 15.sp,
                        fontFamily = DmSans
                    )
                }

                Button(
                    onClick  = onStop,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape    = RoundedCornerShape(14.dp),
                    colors   = ButtonDefaults.buttonColors(containerColor = Danger)
                ) {
                    Icon(
                        Icons.Default.Stop, null,
                        tint     = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text       = "parar",
                        color      = Color.White,
                        fontSize   = 15.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = DmSans
                    )
                }
            }
        }
    }
}

// ── Ponto pulsante vermelho ────────────────────────────────────────────────

@Composable
private fun PulsingDot() {
    val transition = rememberInfiniteTransition(label = "dot_pulse")
    val alpha by transition.animateFloat(
        initialValue  = 1f,
        targetValue   = 0.2f,
        animationSpec = infiniteRepeatable(
            animation  = tween(700, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot_alpha"
    )
    Box(
        modifier = Modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(Danger.copy(alpha = alpha))
    )
}

// ── Visualizador de forma de onda ──────────────────────────────────────────

@Composable
private fun WaveformVisualizer() {
    val transition = rememberInfiniteTransition(label = "waveform")
    val barCount   = 15

    val heights = (0 until barCount).map { i ->
        transition.animateFloat(
            initialValue  = 0.15f,
            targetValue   = 0.90f,
            animationSpec = infiniteRepeatable(
                animation        = tween(
                    durationMillis = 600 + i * 40,
                    easing         = EaseInOut
                ),
                repeatMode       = RepeatMode.Reverse,
                initialStartOffset = StartOffset((i * 80) % 500)
            ),
            label = "bar$i"
        )
    }

    Row(
        modifier              = Modifier
            .fillMaxWidth()
            .height(80.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        verticalAlignment     = Alignment.CenterVertically
    ) {
        heights.forEach { height ->
            val fraction = height.value
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight(fraction)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Danger.copy(alpha = 0.4f + fraction * 0.6f))
            )
        }
    }
}
