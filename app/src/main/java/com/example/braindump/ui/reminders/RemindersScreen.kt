package com.example.braindump.ui.reminders

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.braindump.domain.model.Note
import com.example.braindump.ui.shared.components.EmptyState
import com.example.braindump.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Dashboard de lembretes ativos, agrupado por janela temporal
 * (hoje / amanhã / esta semana / depois). Cada item permite remover o
 * lembrete inline ou tocar pra abrir a nota.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemindersScreen(
    onNavigateBack:  () -> Unit,
    onNavigateToNote: (String) -> Unit,
    viewModel: RemindersViewModel = hiltViewModel()
) {
    val grouped by viewModel.grouped.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = Background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Surface),
                title = {
                    Text("lembretes", color = TextPrimary, fontFamily = DmSans, fontSize = 18.sp,
                         fontWeight = FontWeight.Medium)
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar", tint = TextPrimary)
                    }
                }
            )
        }
    ) { padding ->
        if (grouped.isEmpty) {
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                EmptyState(
                    emoji      = "⏰",
                    cyberGlyph = "⊟ NO_PENDING ⊟",
                    headline   = "nenhum lembrete agendado",
                    sub        = "agende um lembrete numa nota pra ver aqui"
                )
            }
        } else {
            LazyColumn(
                modifier        = Modifier.fillMaxSize().padding(padding),
                contentPadding  = PaddingValues(vertical = 12.dp)
            ) {
                section("hoje",          grouped.today,    onNavigateToNote, viewModel::clearReminder)
                section("amanhã",        grouped.tomorrow, onNavigateToNote, viewModel::clearReminder)
                section("esta semana",   grouped.thisWeek, onNavigateToNote, viewModel::clearReminder)
                section("depois",        grouped.later,    onNavigateToNote, viewModel::clearReminder)
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.section(
    label: String,
    notes: List<Note>,
    onNavigateToNote: (String) -> Unit,
    onClearReminder: (Note) -> Unit
) {
    if (notes.isEmpty()) return
    item(key = "header_$label") {
        Text(
            text       = label.uppercase(),
            color      = TextTertiary,
            fontSize   = 11.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = DmSans,
            modifier   = Modifier.padding(start = 20.dp, top = 12.dp, bottom = 6.dp)
        )
    }
    items(notes, key = { n -> "rem_${n.id}" }) { note ->
        ReminderRow(
            note            = note,
            onClick         = { onNavigateToNote(note.id) },
            onClearReminder = { onClearReminder(note) }
        )
    }
}

@Composable
private fun ReminderRow(
    note: Note,
    onClick: () -> Unit,
    onClearReminder: () -> Unit
) {
    val ts = note.reminderAt ?: return
    val timeFmt = remember(ts) {
        SimpleDateFormat("EEE, dd MMM • HH:mm", Locale.getDefault()).format(Date(ts))
    }
    val title = note.title.ifBlank {
        note.text.lines().firstOrNull { it.isNotBlank() }?.trimStart('#')?.trim() ?: "(sem título)"
    }.take(80)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Default.Alarm, null,
            tint     = Accent,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text       = title,
                color      = TextPrimary,
                fontSize   = 14.sp,
                fontFamily = DmSans,
                maxLines   = 1,
                overflow   = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(text = timeFmt, color = TextTertiary, fontSize = 11.sp, fontFamily = DmSans)
        }
        IconButton(onClick = onClearReminder) {
            Icon(Icons.Default.Close, "Remover lembrete", tint = TextTertiary,
                 modifier = Modifier.size(18.dp))
        }
    }
}

