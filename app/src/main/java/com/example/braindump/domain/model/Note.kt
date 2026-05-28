package com.example.braindump.domain.model

import androidx.compose.runtime.Immutable

/**
 * @Immutable diz ao compilador do Compose que esta classe NUNCA muda após
 * construída — o que permite skipping de recomposições quando a referência
 * não muda. `List<String> tags` em Kotlin é tecnicamente mutável (pode ser
 * MutableList por baixo), mas garantimos via convenção que sempre passamos
 * listas imutáveis aqui. Para 100% de garantia, migrar para
 * `kotlinx.collections.immutable.ImmutableList`.
 */
@Immutable
data class Note(
    val id:            String,
    val text:          String,
    val folderId:      String?       = null,
    val isPinned:      Boolean       = false,
    val audioPath:     String?       = null,
    val audioName:     String?       = null,
    val audioDuration: Long?         = null,
    val isTranscribed: Boolean       = false,
    val isAudioNote:   Boolean       = false,
    val createdAt:     Long          = System.currentTimeMillis(),
    val reminderAt:    Long?         = null,
    val tags:          List<String>  = emptyList(),
    val visibility:    NoteVisibility = NoteVisibility.PRIVATE,
    val isPasswordProtected: Boolean = false,
    val passwordHash:        String? = null,
    val noteType:  String  = "dump",  // "dump" | "document"
    val title:     String  = "",      // título separado, usado só em documentos
    val isDeleted: Boolean = false,
    val deletedAt: Long?   = null
)
