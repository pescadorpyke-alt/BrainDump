package com.example.braindump.ui.settings.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.braindump.ui.shared.StyledDivider
import com.example.braindump.ui.theme.*

/**
 * Componentes auxiliares de SettingsScreen extraídos para reduzir o monolítico
 * `SettingsScreen.kt` (era 953 linhas).
 */

val SelectorShape = RoundedCornerShape(10.dp)

data class ThemeOption(
    val key: String,
    val label: String,
    val bgColor: Color,
    val surfaceColor: Color,
    val textColor: Color,
    val isPro: Boolean = false
)

@Composable
fun ThemeCard(
    theme:    ThemeOption,
    selected: Boolean,
    accent:   Color,
    locked:   Boolean  = false,
    modifier: Modifier = Modifier,
    onClick:  () -> Unit
) {
    val borderColor = if (selected) accent else Color.Transparent
    Box(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(SelectorShape)
                .border(2.dp, borderColor, SelectorShape)
                .background(theme.bgColor, SelectorShape)
                .clickable { onClick() }
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(theme.surfaceColor, RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 5.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Box(Modifier.fillMaxWidth(0.9f).height(3.dp).background(theme.textColor.copy(alpha = 0.7f), CircleShape))
                    Box(Modifier.fillMaxWidth(0.6f).height(3.dp).background(theme.textColor.copy(alpha = 0.35f), CircleShape))
                    Box(Modifier.size(5.dp).background(accent, CircleShape))
                }
            }
            Spacer(Modifier.height(5.dp))
            Text(
                text       = theme.label,
                color      = theme.textColor.copy(alpha = if (selected) 1f else 0.6f),
                fontSize   = 10.sp,
                fontFamily = DmSans,
                textAlign  = TextAlign.Center
            )
        }
        if (locked) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(SelectorShape)
                    .background(Color(0x99000000)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Lock, "Pro", tint = Color(0xFFFBBF24), modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
fun AccentDot(
    hex:      String,
    label:    String,
    selected: Boolean,
    locked:   Boolean  = false,
    onClick:  () -> Unit
) {
    val color = accentColorFromHex(hex)
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(if (selected) color else color.copy(alpha = if (locked) 0.3f else 0.5f))
            .border(
                width = if (selected) 2.dp else 0.dp,
                color = if (selected) TextPrimary else Color.Transparent,
                shape = CircleShape
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (locked) {
            Icon(Icons.Default.Lock, label, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(12.dp))
        } else if (selected) {
            val lum = 0.299f * color.red + 0.587f * color.green + 0.114f * color.blue
            Icon(
                Icons.Default.Check, label,
                tint     = if (lum > 0.5f) Color(0xFF0D0D0D) else Color.White,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
fun SettingsSectionLabel(text: String) {
    Text(
        text = text, color = TextTertiary, fontSize = 11.sp, fontFamily = DmSans,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
    )
}

@Composable
fun SettingsRowLabel(text: String) {
    Text(
        text = text, color = TextPrimary, fontSize = 14.sp, fontFamily = DmSans,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
    )
}

@Composable
fun SettingsDivider(full: Boolean = false) {
    StyledDivider(modifier = if (full) Modifier else Modifier.padding(horizontal = 20.dp))
}

@Composable
fun SettingsToggleItem(
    title: String, subtitle: String, checked: Boolean, onToggle: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title,    color = TextPrimary,   fontSize = 15.sp, fontFamily = DmSans)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, color = TextSecondary, fontSize = 12.sp, fontFamily = DmSans)
        }
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(
                checkedThumbColor   = Accent,
                checkedTrackColor   = SurfaceElevated,
                uncheckedThumbColor = TextTertiary,
                uncheckedTrackColor = Surface
            )
        )
    }
}

@Composable
fun SettingsActionItem(title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title,    color = TextPrimary,   fontSize = 14.sp, fontFamily = DmSans)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, color = TextSecondary, fontSize = 12.sp, fontFamily = DmSans)
        }
        Icon(
            Icons.AutoMirrored.Filled.ArrowForward, null,
            tint = TextTertiary, modifier = Modifier.size(16.dp)
        )
    }
}
