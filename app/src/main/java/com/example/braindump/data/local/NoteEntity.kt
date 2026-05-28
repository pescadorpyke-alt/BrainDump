package com.example.braindump.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.braindump.domain.model.NoteVisibility

@Entity(
    tableName = "notes",
    indices = [
        Index(value = ["isDeleted", "isPinned", "createdAt"]),
        Index(value = ["folderId"]),
        Index(value = ["reminderAt"]),
        Index(value = ["deletedAt"])
    ]
)
data class NoteEntity(
    @PrimaryKey val id:            String,
    val text:          String,
    val folderId:      String?  = null,
    val isPinned:      Boolean  = false,
    val audioPath:     String?  = null,
    val audioName:     String?  = null,
    val audioDuration: Long?    = null,
    val isTranscribed: Boolean  = false,
    val isAudioNote:   Boolean  = false,
    val createdAt:     Long     = System.currentTimeMillis(),
    val reminderAt:    Long?    = null,
    val tags:          String   = "[]",
    val visibility:    NoteVisibility = NoteVisibility.PRIVATE,
    val isPasswordProtected: Boolean = false,
    val passwordHash:        String? = null,
    val noteType:  String  = "dump",  // "dump" | "document"
    val title:     String  = "",      // título separado, usado só em documentos
    val isDeleted: Boolean = false,   // soft delete
    val deletedAt: Long?   = null     // timestamp da deleção (para purge de 30 dias)
)
