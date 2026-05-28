package com.example.braindump.ui.dump.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.automirrored.filled.DriveFileMove
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.braindump.ui.shared.components.cyber.GlitchText
import com.example.braindump.ui.theme.*

/**
 * Header + input + quick actions extraídos do início do body de DumpScreen.
 */

@Composable
fun DumpHeader(
    isPro: Boolean,
    onNavigateToDailyNote: () -> Unit,
    onNavigateToPaywall: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically
    ) {
        // Glitch ativo só no estilo Cyberpunk; nos outros é Text normal.
        GlitchText(
            text     = StyleAppLabel,
            isActive = AppStyleCurrent.key == "cyberpunk",
            style    = TextStyle(
                color         = TextPrimary,
                fontSize      = 22.sp,
                fontWeight    = FontWeight.SemiBold,
                fontFamily    = StyleFont,
                letterSpacing = (-0.5).sp
            )
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onNavigateToDailyNote) {
                Text("📅", fontSize = 18.sp)
            }
            if (isPro) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Accent.copy(alpha = 0.12f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text       = "pro",
                        color      = Accent,
                        fontSize   = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = DmSans
                    )
                }
            } else {
                TextButton(onClick = onNavigateToPaywall) {
                    Text("upgrade", color = Accent, fontSize = 13.sp, fontFamily = DmSans)
                }
            }
        }
    }
}

/**
 * Action bar contextual exibida quando o usuário tem 1+ notas selecionadas.
 * Substitui o `DumpHeader` enquanto ativo. Mostra contador + ações em massa
 * (mover pasta, fixar, deletar) + cancelar.
 */
@Composable
fun SelectionActionBar(
    count: Int,
    onCancel: () -> Unit,
    onDelete: () -> Unit,
    onMoveToFolder: () -> Unit,
    onPin: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Surface)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        IconButton(onClick = onCancel) {
            Icon(Icons.Default.Close, "Cancelar seleção", tint = TextPrimary)
        }
        Text(
            text       = "$count selecionada${if (count == 1) "" else "s"}",
            color      = TextPrimary,
            fontSize   = 15.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = DmSans,
            modifier   = Modifier.weight(1f).padding(start = 4.dp)
        )
        IconButton(onClick = onPin) {
            Icon(Icons.Default.PushPin, "Fixar/desafixar", tint = TextPrimary)
        }
        IconButton(onClick = onMoveToFolder) {
            Icon(Icons.AutoMirrored.Filled.DriveFileMove, "Mover pra pasta", tint = TextPrimary)
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Default.Delete, "Deletar", tint = Danger)
        }
    }
}

@Composable
fun NoteInputBar(
    inputText: String,
    onInputChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onMicClick: () -> Unit
) {
    val currentStyle = AppStyleCurrent
    val isCyberpunk  = currentStyle.key == "cyberpunk"
    if (currentStyle.key == "hackerman") {
        Text(
            text       = "$ nova_nota --type=text",
            color      = TextTertiary,
            fontSize   = 10.sp,
            fontFamily = FontFamily.Monospace,
            modifier   = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 2.dp)
        )
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 12.dp)
            .clip(RoundedCornerShape(StyleInputRadius))
            .background(Surface)
            .border(1.dp, Border, RoundedCornerShape(StyleInputRadius))
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Bracket esquerdo cyberpunk
        if (isCyberpunk) {
            Text(
                text       = "[",
                color      = Accent,
                fontSize   = 18.sp,
                fontFamily = FontFamily.Monospace,
                modifier   = Modifier.padding(end = 8.dp)
            )
        }
        Box(modifier = Modifier.weight(1f)) {
            BasicTextField(
                value         = inputText,
                onValueChange = onInputChange,
                modifier      = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                textStyle     = TextStyle(
                    color      = TextPrimary,
                    fontSize   = 15.sp,
                    fontFamily = StyleFont
                ),
                cursorBrush   = SolidColor(TextPrimary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onSubmit() }),
                decorationBox = { inner ->
                    if (inputText.isEmpty()) {
                        Text(
                            StyleInputHint,
                            color = TextTertiary, fontSize = 15.sp, fontFamily = StyleFont
                        )
                    }
                    inner()
                }
            )
        }

        AnimatedContent(
            targetState = inputText.isNotBlank(),
            transitionSpec = {
                (fadeIn(tween(150)) + scaleIn(tween(150), initialScale = 0.85f))
                    .togetherWith(fadeOut(tween(100)) + scaleOut(tween(100), targetScale = 0.85f))
            },
            label = "input_action_button"
        ) { hasText ->
            if (hasText) {
                IconButton(onClick = onSubmit) {
                    Icon(Icons.AutoMirrored.Filled.Send, null,
                        tint = Accent, modifier = Modifier.size(20.dp))
                }
            } else {
                IconButton(onClick = onMicClick) {
                    Icon(Icons.Default.Mic, null,
                        tint = TextSecondary, modifier = Modifier.size(20.dp))
                }
            }
        }
        // Bracket direito cyberpunk
        if (isCyberpunk) {
            Text(
                text       = "]",
                color      = Accent,
                fontSize   = 18.sp,
                fontFamily = FontFamily.Monospace,
                modifier   = Modifier.padding(start = 8.dp)
            )
        }
    }
}

@Composable
fun QuickActionsRow(
    onNavigateToCanvas: () -> Unit,
    onNavigateToSharedList: () -> Unit,
    onNavigateToGraph: () -> Unit,
    onNavigateToStats: () -> Unit,
    onNavigateToRecordings: () -> Unit,
    onNavigateToSearch: () -> Unit
) {
    LazyRow(
        contentPadding        = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier              = Modifier.padding(bottom = 10.dp)
    ) {
        item { QuickActionChip(Icons.Default.Dashboard,   "canvas",    onNavigateToCanvas) }
        item { QuickActionChip(Icons.Default.Description, "template",  onNavigateToSharedList) }
        item { QuickActionChip(Icons.Default.AccountTree, "grafo",     onNavigateToGraph) }
        item { QuickActionChip(Icons.Default.BarChart,    "stats",     onNavigateToStats) }
        item { QuickActionChip(Icons.Default.GraphicEq,   "gravações", onNavigateToRecordings) }
        item { QuickActionChip(Icons.Default.Search,      "busca",     onNavigateToSearch) }
    }
}
