package com.example.braindump.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "note_versions",
    indices = [Index(value = ["noteId", "savedAt"])]
)
data class NoteVersionEntity(
    @PrimaryKey val versionId: String,
    val noteId: String,
    val text: String,
    val savedAt: Long = System.currentTimeMillis()
)
