package com.example.braindump.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class AppColorScheme(
    val background:       Color,
    val surface:          Color,
    val surfaceSecondary: Color,
    val surfaceElevated:  Color,
    val textPrimary:      Color,
    val textSecondary:    Color,
    val textTertiary:     Color,
    val border:           Color,
    val divider:          Color,
    val danger:           Color = Color(0xFFFF4444)
)

// ── Temas base ───────────────────────────────────────────────────────────

val ThemeDark = AppColorScheme(
    background       = Color(0xFF0D0D0D),
    surface          = Color(0xFF1A1A1A),
    surfaceSecondary = Color(0xFF222222),
    surfaceElevated  = Color(0xFF2A2A2A),
    textPrimary      = Color(0xFFF0F0F0),
    textSecondary    = Color(0xFF888888),
    textTertiary     = Color(0xFF555555),
    border           = Color(0xFF222222),
    divider          = Color(0xFF222222)
)

val ThemeSepia = AppColorScheme(
    background       = Color(0xFF1C1510),
    surface          = Color(0xFF26201A),
    surfaceSecondary = Color(0xFF2E2720),
    surfaceElevated  = Color(0xFF3A322A),
    textPrimary      = Color(0xFFE8D9C0),
    textSecondary    = Color(0xFF9E8E76),
    textTertiary     = Color(0xFF665C4E),
    border           = Color(0xFF2E2720),
    divider          = Color(0xFF2E2720)
)

val ThemeNightBlue = AppColorScheme(
    background       = Color(0xFF0A0D14),
    surface          = Color(0xFF111520),
    surfaceSecondary = Color(0xFF181D2C),
    surfaceElevated  = Color(0xFF1F2538),
    textPrimary      = Color(0xFFD6E4FF),
    textSecondary    = Color(0xFF6B82B0),
    textTertiary     = Color(0xFF3D4F70),
    border           = Color(0xFF181D2C),
    divider          = Color(0xFF181D2C)
)

val ThemeForest = AppColorScheme(
    background       = Color(0xFF0C130E),
    surface          = Color(0xFF141D16),
    surfaceSecondary = Color(0xFF192119),
    surfaceElevated  = Color(0xFF1E2E20),
    textPrimary      = Color(0xFFD4EDD8),
    textSecondary    = Color(0xFF6B9E72),
    textTertiary     = Color(0xFF3D5E42),
    border           = Color(0xFF192119),
    divider          = Color(0xFF192119)
)

val ThemeObsidian = AppColorScheme(
    background       = Color(0xFF1A1A1A),
    surface          = Color(0xFF242424),
    surfaceSecondary = Color(0xFF282828),
    surfaceElevated  = Color(0xFF2E2E2E),
    textPrimary      = Color(0xFFE8E8E8),
    textSecondary    = Color(0xFF777777),
    textTertiary     = Color(0xFF4A4A4A),
    border           = Color(0xFF2E2E2E),
    divider          = Color(0xFF2E2E2E)
)

val ThemeDusk = AppColorScheme(
    background       = Color(0xFF15100E),
    surface          = Color(0xFF201610),
    surfaceSecondary = Color(0xFF281A12),
    surfaceElevated  = Color(0xFF302018),
    textPrimary      = Color(0xFFF2D5B8),
    textSecondary    = Color(0xFFA07855),
    textTertiary     = Color(0xFF6B4E30),
    border           = Color(0xFF281A12),
    divider          = Color(0xFF281A12)
)

// ── Temas Pro ────────────────────────────────────────────────────────────

val ThemeCyberpunk = AppColorScheme(
    background       = Color(0xFF050510),
    surface          = Color(0xFF0A0A1F),
    surfaceSecondary = Color(0xFF0F0F2E),
    surfaceElevated  = Color(0xFF15153A),
    textPrimary      = Color(0xFF00FFEA),
    textSecondary    = Color(0xFF0088AA),
    textTertiary     = Color(0xFF004455),
    border           = Color(0xFF0F0F2E),
    divider          = Color(0xFF0F0F2E)
)

val ThemeMedieval = AppColorScheme(
    background       = Color(0xFF1A1208),
    surface          = Color(0xFF261C0E),
    surfaceSecondary = Color(0xFF302214),
    surfaceElevated  = Color(0xFF3C2C1A),
    textPrimary      = Color(0xFFE8D08A),
    textSecondary    = Color(0xFF9E8040),
    textTertiary     = Color(0xFF664E20),
    border           = Color(0xFF302214),
    divider          = Color(0xFF302214)
)

val ThemePaper = AppColorScheme(
    background       = Color(0xFFF5F0E8),
    surface          = Color(0xFFEDE6D6),
    surfaceSecondary = Color(0xFFE4DCC8),
    surfaceElevated  = Color(0xFFD8CEB8),
    textPrimary      = Color(0xFF1A1208),
    textSecondary    = Color(0xFF6B5C40),
    textTertiary     = Color(0xFF9E8C6A),
    border           = Color(0xFFD4C8A8),
    divider          = Color(0xFFD4C8A8)
)

fun themeFromKey(key: String) = when (key) {
    "sepia"      -> ThemeSepia
    "night_blue" -> ThemeNightBlue
    "forest"     -> ThemeForest
    "obsidian"   -> ThemeObsidian
    "dusk"       -> ThemeDusk
    "cyberpunk"  -> ThemeCyberpunk
    "medieval"   -> ThemeMedieval
    "paper"      -> ThemePaper
    else         -> ThemeDark
}

// ── Acentos predefinidos ─────────────────────────────────────────────────

data class AccentOption(val key: String, val label: String, val hex: String)

val AccentOptions = listOf(
    AccentOption("white",     "padrão",  "#F0F0F0"),
    AccentOption("blue",      "azul",    "#4A9EFF"),
    AccentOption("green",     "verde",   "#4ADE80"),
    AccentOption("purple",    "roxo",    "#A78BFA"),
    AccentOption("amber",     "âmbar",   "#FBBF24"),
    AccentOption("coral",     "coral",   "#FB7185"),
    AccentOption("teal",      "teal",    "#2DD4BF"),
)

// Pro-only accent options
val AccentOptionsPro = listOf(
    AccentOption("neon_cyan", "neon",   "#00FFEA"),
    AccentOption("neon_pink", "neon+",  "#FF00B4"),
    AccentOption("gold",      "ouro",   "#FFD700"),
    AccentOption("ink",       "tinta",  "#2C2C54"),
)

fun accentColorFromHex(hex: String): Color = try {
    Color(android.graphics.Color.parseColor(hex))
} catch (e: Exception) {
    Color(0xFFF0F0F0)
}

// ── Composition locals ───────────────────────────────────────────────────

val LocalAppColors   = staticCompositionLocalOf { ThemeDark }
val LocalAppFontSize = staticCompositionLocalOf { 1f }
val LocalAccentColor = staticCompositionLocalOf { Color(0xFFF0F0F0) }

// Atalho composable para o acento atual
val Accent @Composable @ReadOnlyComposable get() = LocalAccentColor.current

// Cor do conteúdo sobre o acento (preto ou a cor de fundo do tema)
val AccentContent @Composable @ReadOnlyComposable get(): Color {
    val accent = LocalAccentColor.current
    val bg     = LocalAppColors.current.background
    // Se acento for claro (luminância > 0.5), usa fundo do tema; senão usa branco
    val lum = (0.299f * accent.red + 0.587f * accent.green + 0.114f * accent.blue)
    return if (lum > 0.5f) bg else Color(0xFFF0F0F0)
}
