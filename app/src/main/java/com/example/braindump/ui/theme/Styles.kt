package com.example.braindump.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp

// ── PADRÃO (não-Pro, sem mudanças) ───────────────────────────────────────

val StyleDefault = AppStyle(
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

// ── PRO 1: CYBERPUNK ──────────────────────────────────────────────────────
// Estética HUD militar sci-fi. Tríade: amarelo neon (primário) + ciano elétrico
// (secundário) + magenta (alertas). Monospace em tudo, cantos angulares,
// scanlines e indicadores de status nos cards.

val StyleCyberpunk = AppStyle(
    key             = "cyberpunk",
    colors          = AppColorScheme(
        // Quase preto com tom azulado bem profundo — deixa o neon "queimar"
        background       = Color(0xFF03030B),
        surface          = Color(0xFF080818),
        surfaceSecondary = Color(0xFF0D0D24),
        surfaceElevated  = Color(0xFF14142E),
        // Branco com leve tinta ciano — leitura mantém personalidade
        textPrimary      = Color(0xFFE6F7FF),
        // Secundário ciano elétrico (não mais lilás esmaecido)
        textSecondary    = Color(0xFF6FE6E6),
        textTertiary     = Color(0xFF3D5577),
        border           = Color(0xFF1A1A3D),
        divider          = Color(0xFF1A1A3D),
        // Magenta puro Cyberpunk 2077-esque para alertas/erros
        danger           = Color(0xFFFF2A6D)
    ),
    fontFamily      = FontFamily.Monospace,
    cardRadius      = 0.dp,
    chipRadius      = 0.dp,
    buttonRadius    = 0.dp,
    inputRadius     = 0.dp,
    sheetRadius     = 0.dp,
    // Labels com glifos sci-fi pra reforçar o HUD
    navLabelHome    = "◉ HOME",
    navLabelFolders = "▣ VAULT",
    navLabelOrg     = "◢ ORG",
    navLabelProfile = "◆ AGENT",
    inputHint       = "» BUFFER >> █",
    appLabel        = "// BRAINDUMP",
    cardDecorator   = CardDecorator.LEFT_BAR,
    // Amarelo neon ligeiramente mais quente
    accentOverride  = Color(0xFFFAEF00)
)

// ── PRO 2: HACKERMAN ──────────────────────────────────────────────────────
// Terminal Linux. Verde fósforo #00FF41 em preto puro.
// Prompts de comando, bordas de 1px, density alta, zero arredondamento.

val StyleHackerman = AppStyle(
    key             = "hackerman",
    colors          = AppColorScheme(
        background       = Color(0xFF000000),
        surface          = Color(0xFF000D00),
        surfaceSecondary = Color(0xFF001500),
        surfaceElevated  = Color(0xFF001A00),
        textPrimary      = Color(0xFF00CC33),
        textSecondary    = Color(0xFF006620),
        textTertiary     = Color(0xFF003810),
        border           = Color(0x1800FF41),
        divider          = Color(0x1500FF41),
        danger           = Color(0xFFFF3300)
    ),
    fontFamily      = FontFamily.Monospace,
    cardRadius      = 0.dp,
    chipRadius      = 2.dp,
    buttonRadius    = 2.dp,
    inputRadius     = 0.dp,
    sheetRadius     = 0.dp,
    navLabelHome    = "[home]",
    navLabelFolders = "[dir]",
    navLabelOrg     = "[ls]",
    navLabelProfile = "[su]",
    inputHint       = "$ _",
    appLabel        = "~/braindump",
    cardDecorator   = CardDecorator.HEADER_LINE,
    accentOverride  = Color(0xFF00FF41)
)

// ── PRO 3: ESCRITOR ──────────────────────────────────────────────────────
// (era "PRO 4" — "Gótico" foi removido.)
// Páginas de livro físico. Creme envelhecido, serif quente, linhas pautadas.
// Tons de marrom claro/escuro. Sensação de escrever num caderno de notas.

val StyleWriter = AppStyle(
    key             = "writer",
    colors          = AppColorScheme(
        background       = Color(0xFFF5EDD8),
        surface          = Color(0xFFEDE4CC),
        surfaceSecondary = Color(0xFFE5DBBE),
        surfaceElevated  = Color(0xFFDDD2B0),
        textPrimary      = Color(0xFF2C1F0E),
        textSecondary    = Color(0xFF6B5030),
        textTertiary     = Color(0xFFA08060),
        border           = Color(0xFFCCBE9A),
        divider          = Color(0xFFD4C4A0),
        danger           = Color(0xFF8B2010)
    ),
    fontFamily      = FontFamily.Serif,
    cardRadius      = 2.dp,
    chipRadius      = 4.dp,
    buttonRadius    = 4.dp,
    inputRadius     = 2.dp,
    sheetRadius     = 4.dp,
    navLabelHome    = "capítulos",
    navLabelFolders = "cadernos",
    navLabelOrg     = "rascunhos",
    navLabelProfile = "autor",
    inputHint       = "escreva o próximo capítulo...",
    appLabel        = "braindump",
    cardDecorator   = CardDecorator.RULED_LINE,
    accentOverride  = Color(0xFF6B5030)
)

// ── PRO 4: WINDOWS 2000 ──────────────────────────────────────────────────
// Desktop Windows XP/2000. Azul royal, cinza de sistema, barra de título.

val StyleWindows2000 = AppStyle(
    key             = "win2k",
    colors          = AppColorScheme(
        background       = Color(0xFF008080),
        surface          = Color(0xFFD4D0C8),
        surfaceSecondary = Color(0xFFC8C4BC),
        surfaceElevated  = Color(0xFFECE9D8),
        textPrimary      = Color(0xFF000000),
        textSecondary    = Color(0xFF444444),
        textTertiary     = Color(0xFF888888),
        border           = Color(0xFF808080),
        divider          = Color(0xFFA8A8A8),
        danger           = Color(0xFFCC0000)
    ),
    fontFamily      = FontFamily.SansSerif,
    cardRadius      = 0.dp,
    chipRadius      = 2.dp,
    buttonRadius    = 2.dp,
    inputRadius     = 2.dp,
    sheetRadius     = 0.dp,
    navLabelHome    = "Início",
    navLabelFolders = "Meus Docs",
    navLabelOrg     = "Explorer",
    navLabelProfile = "Painel",
    inputHint       = "Nova nota...",
    appLabel        = "BrainDump",
    cardDecorator   = CardDecorator.WINDOW_FRAME,
    accentOverride  = Color(0xFF0A246A)
)

// ── Mapa de estilos ───────────────────────────────────────────────────────

fun styleFromKey(key: String): AppStyle = when (key) {
    "cyberpunk" -> StyleCyberpunk
    "hackerman" -> StyleHackerman
    "writer"    -> StyleWriter
    "win2k"     -> StyleWindows2000
    // Estilo "gothic" foi descontinuado — usuários nesse modo caem no default.
    else        -> StyleDefault
}

val ProStyleKeys = setOf("cyberpunk", "hackerman", "writer", "win2k")
