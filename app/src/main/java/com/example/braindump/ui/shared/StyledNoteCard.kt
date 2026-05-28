package com.example.braindump.ui.shared

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.braindump.ui.theme.*

/**
 * Wrapper de card que aplica o decorador do estilo ativo.
 * Envolva o conteúdo de cada NoteItem com este composable.
 *
 * Uso:
 *   StyledNoteCard(modifier = Modifier.fillMaxWidth(), onClick = { ... }) {
 *       // conteúdo do card (recebe ColumnScope)
 *   }
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun StyledNoteCard(
    modifier:    Modifier = Modifier,
    isPinned:    Boolean  = false,
    noteIndex:   Int      = 0,
    onClick:     () -> Unit = {},
    onLongClick: () -> Unit = {},
    content:     @Composable ColumnScope.() -> Unit
) {
    val style     = AppStyleCurrent
    val accent    = Accent
    val decorator = style.cardDecorator
    val radius    = style.cardRadius

    val clickMod = modifier.combinedClickable(
        onClick     = onClick,
        onLongClick = onLongClick
    )

    when (decorator) {

        CardDecorator.NONE -> {
            Column(
                modifier = clickMod
                    .clip(RoundedCornerShape(radius))
                    .background(Surface, RoundedCornerShape(radius))
                    .border(
                        1.dp,
                        if (isPinned) Accent.copy(alpha = 0.15f) else Border,
                        RoundedCornerShape(radius)
                    )
                    .padding(14.dp)
            ) { content() }
        }

        CardDecorator.RULED_LINE -> {
            Column(
                modifier = clickMod
                    .clip(RoundedCornerShape(radius))
                    .background(Surface, RoundedCornerShape(radius))
                    .border(
                        1.dp,
                        if (isPinned) Accent.copy(alpha = 0.15f) else Border,
                        RoundedCornerShape(radius)
                    )
                    .drawBehind {
                        // Linha pautada pontilhada na base do card
                        val y = size.height - 1.dp.toPx()
                        var x = 0f
                        while (x < size.width) {
                            drawLine(
                                color  = Color(0xFFCCBE9A),
                                start  = Offset(x, y),
                                end    = Offset((x + 4.dp.toPx()).coerceAtMost(size.width), y),
                                strokeWidth = 0.8f
                            )
                            x += 8.dp.toPx()
                        }
                    }
                    .padding(14.dp)
            ) { content() }
        }

        CardDecorator.LEFT_BAR -> {
            // Cyberpunk — barra lateral + cantos + HUD readout (ID + status dots + scanline)
            val cyan      = Color(0xFF00E5FF)
            val yellow    = Color(0xFFFAEF00)
            val magenta   = Color(0xFFFF2A6D)
            val barColor  = if (isPinned) cyan else yellow
            // Indicador de ID no canto superior direito (#0001 estilo)
            val idText    = "#${(noteIndex + 1).toString().padStart(4, '0')}"
            Box(modifier = clickMod) {
                Column(
                    modifier = Modifier
                        .background(Color(0xFF080818))
                        .border(0.5.dp, Color(0x22FAEF00))
                        .drawBehind {
                            val sw      = 1f
                            val len     = 10.dp.toPx()
                            val barW    = 3.dp.toPx()
                            // Barra lateral esquerda (acent)
                            drawRect(barColor, Offset(0f, 0f), Size(barW, size.height))
                            // Pino ciano abaixo da barra quando pinned (decorativo)
                            if (isPinned) {
                                drawRect(magenta, Offset(0f, 0f), Size(barW, 6.dp.toPx()))
                            }
                            // ── Cantos angulares (4) ───────────────────────────────────
                            // TopLeft
                            drawLine(barColor, Offset(0f, 0f), Offset(len, 0f), sw)
                            // TopRight
                            drawLine(barColor, Offset(size.width - len, 0f), Offset(size.width, 0f), sw)
                            drawLine(barColor, Offset(size.width, 0f), Offset(size.width, len), sw)
                            // BottomLeft
                            drawLine(barColor, Offset(0f, size.height), Offset(len, size.height), sw)
                            drawLine(barColor, Offset(0f, size.height - len), Offset(0f, size.height), sw)
                            // BottomRight
                            drawLine(barColor, Offset(size.width - len, size.height), Offset(size.width, size.height), sw)
                            drawLine(barColor, Offset(size.width, size.height - len), Offset(size.width, size.height), sw)
                            // ── Scanline pontilhada na base (HUD) ──────────────────────
                            val y = size.height - 2.dp.toPx()
                            var x = len + 4.dp.toPx()
                            val dot = 2.dp.toPx()
                            val gap = 3.dp.toPx()
                            while (x < size.width - len - 4.dp.toPx()) {
                                drawRect(
                                    color   = Color(0x4400E5FF),
                                    topLeft = Offset(x, y),
                                    size    = Size(dot, 1f)
                                )
                                x += dot + gap
                            }
                        }
                        .padding(start = 14.dp, end = 12.dp, top = 18.dp, bottom = 10.dp)
                ) { content() }

                // Cabeçalho HUD: ID + 3 status dots
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 4.dp, end = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text       = idText,
                        color      = Color(0x88FAEF00),
                        fontSize   = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier   = Modifier.padding(end = 6.dp)
                    )
                    // 3 bolinhas: verde / amarelo / cinza — visual de status
                    listOf(
                        Color(0xFF00FF66),
                        Color(0xFFFAEF00),
                        Color(0xFF3D5577)
                    ).forEach { c ->
                        Box(
                            modifier = Modifier
                                .padding(end = 3.dp)
                                .size(4.dp)
                                .background(c)
                        )
                    }
                }
            }
        }

        CardDecorator.HEADER_LINE -> {
            // Hackerman — linha de cabeçalho tipo log de terminal
            Column(
                modifier = clickMod
                    .background(Color(0xFF000D00))
                    .border(0.5.dp, Color(0x1800FF41))
            ) {
                Text(
                    text       = "── note#${noteIndex.toString().padStart(4, '0')} ─────────────────────────",
                    color      = Color(0x4000FF41),
                    fontSize   = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier   = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
                Column(modifier = Modifier.padding(start = 10.dp, end = 10.dp, bottom = 10.dp)) {
                    content()
                }
            }
        }

        CardDecorator.ORNAMENT -> {
            // Gótico — borda fina + ornamento ⁜ centrado no topo
            Box(modifier = clickMod) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF111111))
                        .border(0.5.dp, Color(0xFF282020))
                        .padding(top = 14.dp, start = 12.dp, end = 12.dp, bottom = 10.dp)
                ) { content() }
                // Ornamento central no topo
                Text(
                    text       = "⁜",
                    color      = Color(0xFF484040),
                    fontSize   = 12.sp,
                    fontFamily = FontFamily.Serif,
                    modifier   = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = (-6).dp)
                        .background(Color(0xFF111111))
                        .padding(horizontal = 4.dp)
                )
            }
        }

        CardDecorator.WINDOW_FRAME -> {
            // Windows 2000 — janela com barra de título azul clássica
            Column(
                modifier = clickMod.border(1.dp, Color(0xFF808080))
            ) {
                // Barra de título Win
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(20.dp)
                        .background(Color(0xFF0A246A))
                        .padding(horizontal = 6.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text       = "nota.txt",
                        color      = Color.White,
                        fontSize   = 10.sp,
                        fontFamily = FontFamily.SansSerif
                    )
                    // Botões Win no canto direito
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        listOf("_", "□", "✕").forEach { btn ->
                            Box(
                                modifier = Modifier
                                    .size(16.dp, 14.dp)
                                    .background(Color(0xFFD4D0C8))
                                    .border(0.5.dp, Color(0xFF808080)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(btn, color = Color.Black, fontSize = 9.sp,
                                    fontFamily = FontFamily.SansSerif)
                            }
                        }
                    }
                }
                // Conteúdo
                Column(
                    modifier = Modifier
                        .background(Color(0xFFECE9D8))
                        .padding(8.dp)
                ) { content() }
            }
        }
    }
}
