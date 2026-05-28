package com.example.braindump.ui.dump.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.braindump.ui.shared.components.cyber.cyberScanlines
import com.example.braindump.ui.theme.*

/**
 * Bottom bar + helpers (chip de quick action, item de menu de nota) extraídos
 * de `DumpScreen.kt` (que ainda concentra `NoteItem`, `VoiceActionSheet` e os
 * dialogs — extrações futuras).
 */

@Composable
fun BraindumpBottomBar(
    onNavigateToFolders:   () -> Unit,
    onNavigateToOrganized: () -> Unit,
    onNavigateToSettings:  () -> Unit,
    onNewNote:             () -> Unit
) {
    val isCyberpunk = AppStyleCurrent.key == "cyberpunk"
    Box(modifier = Modifier.fillMaxWidth().height(76.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .align(Alignment.BottomCenter)
                .background(Surface)
                .then(if (isCyberpunk) Modifier.cyberScanlines() else Modifier)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            BottomNavItem(Icons.Default.Home,        StyleNavHome,    {})
            BottomNavItem(Icons.Default.Folder,      StyleNavFolders, onNavigateToFolders)
            Spacer(Modifier.width(52.dp))
            BottomNavItem(Icons.Default.AccountTree, StyleNavOrg,     onNavigateToOrganized)
            BottomNavItem(Icons.Default.Person,      StyleNavProfile, onNavigateToSettings)
        }

        Box(
            modifier = Modifier
                .size(52.dp)
                .offset(y = (-10).dp)
                .clip(RoundedCornerShape(16.dp))
                .background(TextPrimary)
                .clickable { onNewNote() }
                .align(Alignment.TopCenter),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Add, null, tint = Background, modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
private fun BottomNavItem(icon: ImageVector, label: String, onClick: () -> Unit) {
    val style = AppStyleCurrent
    val win2kMod = if (style.key == "win2k") {
        Modifier.drawBehind {
            val sw = 1f
            drawLine(Color.White,       Offset(0f, 0f),          Offset(size.width, 0f),            sw)
            drawLine(Color.White,       Offset(0f, 0f),          Offset(0f, size.height),           sw)
            drawLine(Color(0xFF808080), Offset(0f, size.height), Offset(size.width, size.height),   sw)
            drawLine(Color(0xFF808080), Offset(size.width, 0f),  Offset(size.width, size.height),   sw)
        }
    } else Modifier

    Column(
        modifier = win2kMod
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(icon, null, tint = TextTertiary, modifier = Modifier.size(22.dp))
        Text(label, color = TextTertiary, fontSize = 10.sp, fontFamily = StyleFont)
    }
}

@Composable
fun QuickActionChip(
    icon:    ImageVector,
    label:   String,
    onClick: () -> Unit
) {
    Surface(
        onClick        = onClick,
        shape          = RoundedCornerShape(StyleChipRadius),
        color          = SurfaceElevated,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier              = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment     = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, null, tint = TextSecondary, modifier = Modifier.size(14.dp))
            Text(label, color = TextSecondary, fontSize = 13.sp, fontFamily = DmSans)
        }
    }
}

@Composable
fun NoteMenuAction(
    label:   String,
    icon:    ImageVector,
    onClick: () -> Unit,
    color:   Color = TextPrimary
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = color, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(16.dp))
        Text(label, color = color, fontSize = 16.sp, fontFamily = DmSans)
    }
}
