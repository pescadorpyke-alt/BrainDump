package com.example.braindump.ui.shared.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.braindump.ui.shared.components.cyber.GlitchText
import com.example.braindump.ui.theme.Accent
import com.example.braindump.ui.theme.AppStyleCurrent
import com.example.braindump.ui.theme.DmSans
import com.example.braindump.ui.theme.TextPrimary
import com.example.braindump.ui.theme.TextTertiary

/**
 * Empty state padronizado — emoji + headline + sub. Quando o estilo é
 * cyberpunk, o emoji vira um glifo HUD ("⊟ NO_DATA ⊟") e o headline ganha
 * glitch. Em outros estilos é o visual limpo padrão.
 *
 * Usado em Folders, Recordings, Search, Trash, Graph, Stats — qualquer
 * tela onde o estado vazio cabe um placeholder centrado.
 */
@Composable
fun EmptyState(
    headline: String,
    sub: String? = null,
    emoji: String = "🧠",
    cyberGlyph: String = "⊟ NO_DATA ⊟",
    modifier: Modifier = Modifier
) {
    val isCyberpunk = AppStyleCurrent.key == "cyberpunk"

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 60.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text       = if (isCyberpunk) cyberGlyph else emoji,
            color      = if (isCyberpunk) Accent else TextPrimary,
            fontSize   = if (isCyberpunk) 24.sp else 40.sp,
            fontWeight = FontWeight.Medium,
            textAlign  = TextAlign.Center
        )
        GlitchText(
            text     = headline,
            isActive = isCyberpunk,
            style    = TextStyle(
                color      = TextTertiary,
                fontSize   = 15.sp,
                fontFamily = DmSans,
                textAlign  = TextAlign.Center
            )
        )
        if (sub != null) {
            Text(
                text       = sub,
                color      = TextTertiary,
                fontSize   = 12.sp,
                fontFamily = DmSans,
                textAlign  = TextAlign.Center
            )
        }
    }
}
