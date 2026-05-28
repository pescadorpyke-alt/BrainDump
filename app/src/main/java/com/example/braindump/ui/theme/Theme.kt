package com.example.braindump.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

fun fontFamilyFromKey(key: String) = when (key) {
    "serif" -> FontFamily.Serif
    "mono"  -> FontFamily.Monospace
    else    -> FontFamily.Default
}

fun fontScaleFromKey(key: String) = when (key) {
    "small" -> 0.85f
    "large" -> 1.18f
    else    -> 1f
}

@Composable
fun BrainDumpTheme(
    appTheme:    String = "dark",
    appStyle:    String = "default",   // estilo visual Pro
    fontSize:    String = "medium",
    fontFamily:  String = "default",
    accentHex:   String = "#F0F0F0",
    content: @Composable () -> Unit
) {
    val style = styleFromKey(appStyle)

    // Se há estilo Pro ativo, ele sobrescreve cores e fonte
    val colorScheme = if (appStyle != "default") style.colors else themeFromKey(appTheme)
    val family      = if (appStyle != "default") style.fontFamily else fontFamilyFromKey(fontFamily)
    val accent      = style.accentOverride ?: accentColorFromHex(accentHex)

    val fontScale = fontScaleFromKey(fontSize)

    val materialColors = darkColorScheme(
        background   = colorScheme.background,
        surface      = colorScheme.surface,
        onBackground = colorScheme.textPrimary,
        onSurface    = colorScheme.textPrimary,
        primary      = accent,
        onPrimary    = colorScheme.background,
        error        = colorScheme.danger
    )

    CompositionLocalProvider(
        LocalAppColors   provides colorScheme,
        LocalAppStyle    provides style,
        LocalAppFontSize provides fontScale,
        LocalAccentColor provides accent
    ) {
        MaterialTheme(
            colorScheme = materialColors,
            typography  = getTypography(colorScheme.textPrimary, colorScheme.textSecondary).copy(
                bodyLarge   = MaterialTheme.typography.bodyLarge.copy(fontFamily = family),
                bodyMedium  = MaterialTheme.typography.bodyMedium.copy(fontFamily = family),
                bodySmall   = MaterialTheme.typography.bodySmall.copy(fontFamily = family),
                titleLarge  = MaterialTheme.typography.titleLarge.copy(fontFamily = family),
                titleMedium = MaterialTheme.typography.titleMedium.copy(fontFamily = family),
                titleSmall  = MaterialTheme.typography.titleSmall.copy(fontFamily = family),
                labelLarge  = MaterialTheme.typography.labelLarge.copy(fontFamily = family),
                labelMedium = MaterialTheme.typography.labelMedium.copy(fontFamily = family),
                labelSmall  = MaterialTheme.typography.labelSmall.copy(fontFamily = family)
            ),
            content = content
        )
    }
}
