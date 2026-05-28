package com.example.braindump.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Identidade visual completa de um estilo.
 * Vai além das cores — define tipografia, shapes e decoradores.
 */
data class AppStyle(
    val key:             String,
    val colors:          AppColorScheme,
    val fontFamily:      FontFamily,
    val cardRadius:      Dp,
    val chipRadius:      Dp,
    val buttonRadius:    Dp,
    val inputRadius:     Dp,
    val sheetRadius:     Dp,
    val navLabelHome:    String,
    val navLabelFolders: String,
    val navLabelOrg:     String,
    val navLabelProfile: String,
    val inputHint:       String,
    val appLabel:        String,
    val cardDecorator:   CardDecorator,
    val accentOverride:  Color? = null  // null = usa o acento do usuário
)

/** Como o card de nota é decorado visualmente */
enum class CardDecorator {
    NONE,          // padrão — sem decoração extra
    LEFT_BAR,      // Cyberpunk — barra lateral colorida + cantos
    HEADER_LINE,   // Hackerman — linha de cabeçalho tipo log
    ORNAMENT,      // Gótico — ornamento central no topo
    RULED_LINE,    // Escritor — linha pontilhada embaixo como página
    WINDOW_FRAME   // Windows 2000 — barra de título azul clássica
}

// ── Composition Local ──────────────────────────────────────────────────────
// Note: LocalAppStyle default is set lazily and resolved at runtime from Styles.kt

val LocalAppStyle = staticCompositionLocalOf {
    AppStyle(
        key             = "default",
        colors          = ThemeDark,
        fontFamily      = FontFamily.Default,
        cardRadius      = 12.dp,
        chipRadius      = 20.dp,
        buttonRadius    = 14.dp,
        inputRadius     = 20.dp,
        sheetRadius     = 20.dp,
        navLabelHome    = "notas",
        navLabelFolders = "pastas",
        navLabelOrg     = "organizar",
        navLabelProfile = "perfil",
        inputHint       = "brain dump...",
        appLabel        = "braindump",
        cardDecorator   = CardDecorator.NONE
    )
}

val AppStyleCurrent
    @Composable @ReadOnlyComposable
    get() = LocalAppStyle.current

// Atalhos para uso direto nos composables
val StyleCardRadius    @Composable @ReadOnlyComposable get() = LocalAppStyle.current.cardRadius
val StyleChipRadius    @Composable @ReadOnlyComposable get() = LocalAppStyle.current.chipRadius
val StyleButtonRadius  @Composable @ReadOnlyComposable get() = LocalAppStyle.current.buttonRadius
val StyleInputRadius   @Composable @ReadOnlyComposable get() = LocalAppStyle.current.inputRadius
val StyleFont          @Composable @ReadOnlyComposable get() = LocalAppStyle.current.fontFamily
val StyleCardDecorator @Composable @ReadOnlyComposable get() = LocalAppStyle.current.cardDecorator
val StyleNavHome       @Composable @ReadOnlyComposable get() = LocalAppStyle.current.navLabelHome
val StyleNavFolders    @Composable @ReadOnlyComposable get() = LocalAppStyle.current.navLabelFolders
val StyleNavOrg        @Composable @ReadOnlyComposable get() = LocalAppStyle.current.navLabelOrg
val StyleNavProfile    @Composable @ReadOnlyComposable get() = LocalAppStyle.current.navLabelProfile
val StyleInputHint     @Composable @ReadOnlyComposable get() = LocalAppStyle.current.inputHint
val StyleAppLabel      @Composable @ReadOnlyComposable get() = LocalAppStyle.current.appLabel
