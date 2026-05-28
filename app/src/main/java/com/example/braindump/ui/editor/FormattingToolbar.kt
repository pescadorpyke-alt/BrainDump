package com.example.braindump.ui.editor

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.NoteAdd
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.braindump.ui.theme.*

sealed class FormatAction(val name: String, val icon: ImageVector) {
    object Bold          : FormatAction("Negrito",         Icons.Default.FormatBold)
    object Italic        : FormatAction("Itálico",         Icons.Default.FormatItalic)
    object Underline     : FormatAction("Sublinhado",      Icons.Default.FormatUnderlined)
    object Strikethrough : FormatAction("Tachado",         Icons.Default.StrikethroughS)
    object Heading1      : FormatAction("H1",              Icons.Default.Title)
    object Heading2      : FormatAction("H2",              Icons.Default.Title)
    object Heading3      : FormatAction("H3",              Icons.Default.Title)
    object BulletList    : FormatAction("Lista",           Icons.AutoMirrored.Filled.FormatListBulleted)
    object NumberedList  : FormatAction("Numerada",        Icons.Default.FormatListNumbered)
    object Checklist     : FormatAction("Checklist",       Icons.Default.CheckBox)
    object Quote         : FormatAction("Citação",         Icons.Default.FormatQuote)
    object InlineCode    : FormatAction("Código",          Icons.Default.Code)
    object Divider       : FormatAction("Divisor",         Icons.Default.HorizontalRule)
    object Link          : FormatAction("Link",            Icons.Default.Link)
    object NoteLink      : FormatAction("Linkar nota",     Icons.AutoMirrored.Filled.NoteAdd)
    // CodeBlock kept for ViewModel compatibility but not shown in toolbar
    object CodeBlock     : FormatAction("Bloco de Código", Icons.Default.Terminal)
}

/**
 * Toolbar vertical flutuante — fica na borda direita da tela,
 * ancorada no meio. O usuário toca com o polegar direito sem
 * mover a atenção para longe do texto.
 *
 * Uso no NoteEditorScreen:
 *
 *   Box(Modifier.fillMaxSize()) {
 *       BasicTextField(...)
 *       FormattingToolbar(
 *           modifier = Modifier
 *               .align(Alignment.CenterEnd)
 *               .padding(end = 4.dp),
 *           onAction = viewModel::applyFormat,
 *           activeFormats = emptySet()
 *       )
 *   }
 */
@Composable
fun FormattingToolbar(
    modifier:      Modifier            = Modifier,
    onAction:      (FormatAction) -> Unit,
    activeFormats: Set<FormatAction>   = emptySet(),
    isVisible:     Boolean             = true
) {
    AnimatedVisibility(
        visible  = isVisible,
        modifier = modifier,
        enter    = slideInHorizontally { it } + fadeIn(),
        exit     = slideOutHorizontally { it } + fadeOut()
    ) {
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(Surface.copy(alpha = 0.96f))
                .padding(vertical = 6.dp, horizontal = 4.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement   = Arrangement.spacedBy(2.dp),
            horizontalAlignment   = Alignment.CenterHorizontally
        ) {
            // Grupo texto
            SideToolbarButton(FormatAction.Bold,          onAction, FormatAction.Bold          in activeFormats)
            SideToolbarButton(FormatAction.Italic,        onAction, FormatAction.Italic        in activeFormats)
            SideToolbarButton(FormatAction.Underline,     onAction, FormatAction.Underline     in activeFormats)
            SideToolbarButton(FormatAction.Strikethrough, onAction, FormatAction.Strikethrough in activeFormats)

            SideToolbarDivider()

            // Grupo estrutura
            SideToolbarButton(FormatAction.Heading1, onAction, FormatAction.Heading1 in activeFormats)
            SideToolbarButton(FormatAction.Heading2, onAction, FormatAction.Heading2 in activeFormats)
            SideToolbarButton(FormatAction.Heading3, onAction, FormatAction.Heading3 in activeFormats)

            SideToolbarDivider()

            // Grupo listas
            SideToolbarButton(FormatAction.BulletList,   onAction, FormatAction.BulletList   in activeFormats)
            SideToolbarButton(FormatAction.NumberedList, onAction, FormatAction.NumberedList in activeFormats)
            SideToolbarButton(FormatAction.Checklist,    onAction, FormatAction.Checklist    in activeFormats)

            SideToolbarDivider()

            // Links — destacados com Accent
            SideToolbarButton(FormatAction.Link,     onAction, false, tintOverride = Accent)
            SideToolbarButton(FormatAction.NoteLink, onAction, false, tintOverride = Accent)

            SideToolbarDivider()

            // Inserção
            SideToolbarButton(FormatAction.Quote,      onAction, FormatAction.Quote      in activeFormats)
            SideToolbarButton(FormatAction.InlineCode, onAction, FormatAction.InlineCode in activeFormats)
            SideToolbarButton(FormatAction.Divider,    onAction, false)
        }
    }
}

@Composable
private fun SideToolbarButton(
    action:       FormatAction,
    onAction:     (FormatAction) -> Unit,
    isActive:     Boolean,
    tintOverride: Color? = null
) {
    IconButton(
        onClick  = { onAction(action) },
        modifier = Modifier
            .size(38.dp)
            .background(
                if (isActive) SurfaceElevated else Color.Transparent,
                RoundedCornerShape(8.dp)
            )
    ) {
        Icon(
            action.icon,
            contentDescription = action.name,
            modifier           = Modifier.size(18.dp),
            tint               = tintOverride
                ?: if (isActive) TextPrimary else TextSecondary
        )
    }
}

@Composable
private fun SideToolbarDivider() {
    Box(
        modifier = Modifier
            .padding(vertical = 3.dp)
            .width(20.dp)
            .height(0.5.dp)
            .background(Border)
    )
}
