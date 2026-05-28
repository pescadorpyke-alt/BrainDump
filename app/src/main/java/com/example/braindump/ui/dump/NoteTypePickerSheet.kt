package com.example.braindump.ui.dump

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.braindump.ui.theme.*

data class NoteTypeOption(
    val type: String,
    val icon: ImageVector,
    val name: String,
    val desc: String
)

val noteTypeOptions = listOf(
    NoteTypeOption("checklist", Icons.Default.CheckBox,   "checklist",    "lista de tarefas com itens marcáveis"),
    NoteTypeOption("document",  Icons.AutoMirrored.Filled.Article, "documento", "título, seções, conteúdo aprofundado"),
    NoteTypeOption("audio",     Icons.Default.Mic,        "nota de voz",  "gravar e salvar áudio"),
    NoteTypeOption("canvas",    Icons.Default.Dashboard,  "canvas",       "quadro visual com sticky notes")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteTypePickerSheet(
    onSelect:  (String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor   = Background,
        dragHandle       = { BottomSheetDefaults.DragHandle(color = Border) }
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                "nova nota",
                color      = TextPrimary,
                fontSize   = 16.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = DmSans,
                modifier   = Modifier.padding(bottom = 4.dp)
            )
            Text(
                "escolha o formato",
                color      = TextTertiary,
                fontSize   = 13.sp,
                fontFamily = DmSans,
                modifier   = Modifier.padding(bottom = 16.dp)
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    noteTypeOptions.take(2).forEach { opt ->
                        NoteTypeCard(opt, modifier = Modifier.weight(1f)) { onSelect(opt.type) }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    noteTypeOptions.drop(2).forEach { opt ->
                        NoteTypeCard(opt, modifier = Modifier.weight(1f)) { onSelect(opt.type) }
                    }
                }
            }
        }
    }
}

@Composable
private fun NoteTypeCard(
    option:   NoteTypeOption,
    modifier: Modifier = Modifier,
    onClick:  () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Surface)
            .border(0.5.dp, Border, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(SurfaceElevated),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                option.icon, null,
                tint     = TextSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
        Text(
            option.name,
            color      = TextPrimary,
            fontSize   = 13.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = DmSans
        )
        Text(
            option.desc,
            color      = TextTertiary,
            fontSize   = 11.sp,
            fontFamily = DmSans,
            lineHeight = 15.sp
        )
    }
}
