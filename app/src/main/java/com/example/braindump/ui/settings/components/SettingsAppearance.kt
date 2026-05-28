package com.example.braindump.ui.settings.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.braindump.ui.theme.*

/**
 * Seções de aparência do Settings: estilo visual (Pro themes), tema de cores,
 * cor de acento, tamanho do texto e família de fonte. Originalmente todas
 * inline dentro de `SettingsScreen` — somavam ~230 linhas no monolítico.
 */

// ── Tema de cores ────────────────────────────────────────────────────────────

val builtinThemeOptions = listOf(
    ThemeOption("dark",       "escuro",     Color(0xFF0D0D0D), Color(0xFF1A1A1A), Color(0xFFF0F0F0)),
    ThemeOption("sepia",      "sépia",      Color(0xFF1C1510), Color(0xFF26201A), Color(0xFFE8D9C0)),
    ThemeOption("night_blue", "azul noite", Color(0xFF0A0D14), Color(0xFF111520), Color(0xFFD6E4FF)),
    ThemeOption("forest",     "floresta",   Color(0xFF0C130E), Color(0xFF141D16), Color(0xFFD4EDD8)),
    ThemeOption("obsidian",   "obsidian",   Color(0xFF1A1A1A), Color(0xFF242424), Color(0xFFE8E8E8)),
    ThemeOption("dusk",       "entardecer", Color(0xFF15100E), Color(0xFF201610), Color(0xFFF2D5B8)),
    ThemeOption("cyberpunk",  "cyberpunk",  Color(0xFF050510), Color(0xFF0A0A1F), Color(0xFF00FFEA), isPro = true),
    ThemeOption("medieval",   "medieval",   Color(0xFF1A1208), Color(0xFF261C0E), Color(0xFFE8D08A), isPro = true),
    ThemeOption("paper",      "papel",      Color(0xFFF5F0E8), Color(0xFFEDE6D6), Color(0xFF1A1208), isPro = true),
)

// ── Estilo visual ────────────────────────────────────────────────────────────

private data class StyleUiOption(
    val key:     String,
    val name:    String,
    val emoji:   String,
    val desc:    String,
    val isPro:   Boolean,
    val preview: AppColorScheme
)

private val styleUiOptions = listOf(
    StyleUiOption("default",   "padrão",       "🖤", "interface limpa e moderna",          false, ThemeDark),
    StyleUiOption("cyberpunk", "cyberpunk",    "⚡", "HUD sci-fi. amarelo neon + ciano",   true,  StyleCyberpunk.colors),
    StyleUiOption("hackerman", "hackerman",    "💻", "terminal linux. verde fósforo puro", true,  StyleHackerman.colors),
    StyleUiOption("writer",    "escritor",     "📖", "página de livro. creme e tinta",     true,  StyleWriter.colors),
    StyleUiOption("win2k",     "windows 2000", "🖥", "desktop clássico. cinza e azul",     true,  StyleWindows2000.colors),
)

@Composable
fun VisualStyleSection(
    appStyle: String,
    isPro: Boolean,
    onSelectStyle: (String) -> Unit,
    onNavigateToPaywall: () -> Unit
) {
    SettingsSectionLabel("estilo visual")
    Text(
        "os estilos Pro mudam tipografia, shapes e ornamentos do app inteiro.",
        color      = TextTertiary,
        fontSize   = 12.sp,
        fontFamily = DmSans,
        lineHeight = 17.sp,
        modifier   = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
    )

    styleUiOptions.chunked(2).forEach { row ->
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            row.forEach { opt ->
                val isLocked = opt.isPro && !isPro
                val isSelected = appStyle == opt.key
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(opt.preview.surface)
                        .border(
                            if (isSelected) 1.5.dp else 0.5.dp,
                            if (isSelected) Accent else opt.preview.border,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            if (isLocked) onNavigateToPaywall() else onSelectStyle(opt.key)
                        }
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        repeat(3) { i ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(if (i == 0) 12.dp else 8.dp)
                                    .background(opt.preview.surfaceElevated, RoundedCornerShape(2.dp))
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(opt.emoji, fontSize = 14.sp)
                        Text(
                            opt.name,
                            color = opt.preview.textPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Text(opt.desc, color = opt.preview.textTertiary, fontSize = 10.sp, lineHeight = 13.sp)
                    if (isLocked) {
                        Text("🔒 pro", color = opt.preview.textTertiary, fontSize = 10.sp)
                    } else if (isSelected) {
                        Text("✓ ativo", color = Accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            if (row.size == 1) Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
fun ColorThemeSection(
    themes: List<ThemeOption>,
    selectedThemeKey: String,
    accentHex: String,
    isPro: Boolean,
    onSelectTheme: (String) -> Unit,
    onNavigateToPaywall: () -> Unit
) {
    SettingsSectionLabel("tema de cores")
    Text(
        "aplicado quando o estilo visual for \"padrão\".",
        color      = TextTertiary,
        fontSize   = 12.sp,
        fontFamily = DmSans,
        modifier   = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
    )
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        themes.chunked(3).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { theme ->
                    ThemeCard(
                        theme    = theme,
                        selected = selectedThemeKey == theme.key,
                        accent   = accentColorFromHex(accentHex),
                        locked   = theme.isPro && !isPro,
                        modifier = Modifier.weight(1f),
                        onClick  = {
                            if (theme.isPro && !isPro) onNavigateToPaywall()
                            else onSelectTheme(theme.key)
                        }
                    )
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
fun AccentColorRow(
    selectedHex: String,
    isPro: Boolean,
    onSelectAccent: (String) -> Unit,
    onNavigateToPaywall: () -> Unit
) {
    SettingsRowLabel("cor de acento")
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AccentOptions.forEach { option ->
            AccentDot(
                hex      = option.hex,
                label    = option.label,
                selected = selectedHex == option.hex,
                onClick  = { onSelectAccent(option.hex) }
            )
        }
        AccentOptionsPro.forEach { option ->
            AccentDot(
                hex      = option.hex,
                label    = option.label,
                selected = selectedHex == option.hex,
                locked   = !isPro,
                onClick  = {
                    if (!isPro) onNavigateToPaywall() else onSelectAccent(option.hex)
                }
            )
        }
    }
}

@Composable
fun TextSizeRow(
    selected: String,
    onSelect: (String) -> Unit
) {
    SettingsRowLabel("tamanho do texto")
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf("small" to 12.sp, "medium" to 15.sp, "large" to 19.sp).forEach { (key, fSz) ->
            val isSelected = selected == key
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(SelectorShape)
                    .clickable { onSelect(key) },
                color = if (isSelected) Accent else SurfaceElevated,
                shape = SelectorShape
            ) {
                Text(
                    text = "A",
                    color = if (isSelected) AccentContent else TextSecondary,
                    fontSize = fSz,
                    fontFamily = DmSans,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
fun FontFamilyRow(
    selected: String,
    onSelect: (String) -> Unit
) {
    SettingsRowLabel("estilo da fonte")
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf(
            Triple("default", "padrão",  FontFamily.Default),
            Triple("serif",   "serif",   FontFamily.Serif),
            Triple("mono",    "mono",    FontFamily.Monospace)
        ).forEach { (key, label, ff) ->
            val isSelected = selected == key
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(SelectorShape)
                    .clickable { onSelect(key) },
                color = if (isSelected) Accent else SurfaceElevated,
                shape = SelectorShape
            ) {
                Text(
                    text = label,
                    color = if (isSelected) AccentContent else TextSecondary,
                    fontSize = 13.sp,
                    fontFamily = ff,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 10.dp)
                )
            }
        }
    }
}
