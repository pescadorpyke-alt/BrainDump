package com.example.braindump.ui.dump.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.braindump.domain.model.Note
import com.example.braindump.ui.dump.tagColor
import com.example.braindump.ui.shared.StyledNoteCard
import com.example.braindump.ui.theme.*

/**
 * Card de nota da `DumpScreen` (lista principal). Foi o maior helper inline
 * do `DumpScreen.kt` — 135 linhas. Documento e dump têm layouts ligeiramente
 * diferentes, mas o resto (tags, folder chip, reminder, pin) é compartilhado.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NoteItem(
    note:        Note,
    noteIndex:   Int      = 0,
    folderName:  String?,
    modifier:    Modifier = Modifier,
    onClick:     () -> Unit,
    onLongClick: () -> Unit,
    onDelete:    () -> Unit
) {
    StyledNoteCard(
        modifier    = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        isPinned    = note.isPinned,
        noteIndex   = noteIndex,
        onClick     = onClick,
        onLongClick = onLongClick
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
                if (note.noteType == "document" && note.title.isNotBlank()) {
                    DocumentHeader(note)
                } else {
                    Text(
                        text       = note.text,
                        color      = TextPrimary,
                        fontSize   = 15.sp,
                        fontFamily = DmSans,
                        lineHeight = 20.sp,
                        maxLines   = 4,
                        overflow   = TextOverflow.Ellipsis
                    )
                }

                if (note.tags.isNotEmpty() || folderName != null || note.reminderAt != null) {
                    Spacer(Modifier.height(10.dp))
                    NoteMetadataRow(note, folderName)
                }
            }

            if (note.isPinned) {
                Icon(
                    Icons.Default.PushPin, null,
                    tint     = Accent,
                    modifier = Modifier.size(14.dp).offset(y = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun DocumentHeader(note: Note) {
    Row(
        modifier              = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.Top
    ) {
        Text(
            note.title,
            color      = TextPrimary,
            fontSize   = 15.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = DmSans,
            maxLines   = 1,
            overflow   = TextOverflow.Ellipsis,
            modifier   = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(SurfaceElevated)
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text("doc", color = TextTertiary, fontSize = 10.sp, fontFamily = DmSans)
        }
    }
    if (note.text.isNotBlank()) {
        val preview = remember(note.text) {
            note.text.lines().firstOrNull { it.isNotBlank() }?.trimStart('#')?.trim() ?: ""
        }
        if (preview.isNotBlank()) {
            Text(
                preview,
                color      = TextTertiary,
                fontSize   = 13.sp,
                fontFamily = DmSans,
                maxLines   = 2,
                overflow   = TextOverflow.Ellipsis,
                modifier   = Modifier.padding(top = 3.dp)
            )
        }
    }
}

@Composable
private fun NoteMetadataRow(note: Note, folderName: String?) {
    Row(
        verticalAlignment     = Alignment.CenterVertically,
        modifier              = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (folderName != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Folder, null, tint = TextTertiary, modifier = Modifier.size(12.dp))
                Spacer(Modifier.width(4.dp))
                Text(folderName, color = TextTertiary, fontSize = 11.sp)
            }
        }
        if (note.reminderAt != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Notifications, null, tint = Accent, modifier = Modifier.size(12.dp))
                Spacer(Modifier.width(4.dp))
                Text("lembrete", color = Accent, fontSize = 11.sp)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            note.tags.take(3).forEach { tag ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(tagColor(tag).copy(alpha = 0.15f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(tag, color = tagColor(tag), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
            if (note.tags.size > 3) {
                Text("+${note.tags.size - 3}", color = TextTertiary, fontSize = 10.sp)
            }
        }
    }
}
