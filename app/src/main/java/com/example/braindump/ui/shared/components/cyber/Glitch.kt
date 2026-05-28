package com.example.braindump.ui.shared.components.cyber

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * Texto com efeito de "glitch" tipo cyberpunk — esporadicamente jitter horizontal
 * + fantasmas RGB (cyano + magenta) sobre o texto principal por ~150ms.
 *
 * Ative apenas quando o estilo visual for Cyberpunk; em outros estilos passe
 * `isActive = false` que vira um Text comum.
 *
 * Frequência de glitch: a cada 3–7s aleatórios.
 */
@Composable
fun GlitchText(
    text: String,
    style: TextStyle,
    isActive: Boolean = true,
    modifier: Modifier = Modifier
) {
    if (!isActive) {
        androidx.compose.material3.Text(text = text, style = style, modifier = modifier)
        return
    }

    var offsetXDp by remember { mutableIntStateOf(0) }
    var ghostVisible by remember { mutableStateOf(false) }

    LaunchedEffect(text) {
        while (true) {
            // Intervalo entre glitches (entre 3 e 7 segundos)
            delay((3000L..7000L).random())
            // Burst de 3 frames jittery
            repeat(3) {
                offsetXDp   = (-2..2).random()
                ghostVisible = true
                delay(50)
            }
            offsetXDp   = 0
            ghostVisible = false
        }
    }

    Box(modifier = modifier) {
        // Fantasmas RGB (apenas durante glitch)
        if (ghostVisible) {
            androidx.compose.material3.Text(
                text  = text,
                style = style.copy(color = Color(0xFFFF2A6D)),
                modifier = Modifier.offset(x = (-1).dp)
            )
            androidx.compose.material3.Text(
                text  = text,
                style = style.copy(color = Color(0xFF00E5FF)),
                modifier = Modifier.offset(x = 1.dp)
            )
        }
        // Texto principal com jitter horizontal
        androidx.compose.material3.Text(
            text  = text,
            style = style,
            modifier = Modifier.offset(x = offsetXDp.dp)
        )
    }
}

/**
 * Modifier que sobrepõe scanlines sutis horizontais (estilo CRT) sobre
 * qualquer Composable. Para usar com cuidado — pesado quando aplicado em
 * superfícies grandes. Recomendado em headers ou áreas curtas.
 *
 * @param lineColor cor das linhas (use baixa alpha pra não competir com o conteúdo)
 * @param spacing distância entre linhas em dp
 */
fun Modifier.cyberScanlines(
    lineColor: Color = Color(0x1A00E5FF),
    spacing: Int = 3
): Modifier = drawWithCache {
    val step = spacing.dp.toPx()
    onDrawWithContent {
        drawContent()
        var y = 0f
        while (y < size.height) {
            drawLine(
                color  = lineColor,
                start  = Offset(0f, y),
                end    = Offset(size.width, y),
                strokeWidth = 0.5f
            )
            y += step
        }
    }
}
