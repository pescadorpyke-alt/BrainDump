package com.example.braindump.data.mapper

import com.example.braindump.data.local.NoteEntity
import com.example.braindump.domain.model.Note
import org.json.JSONArray

fun NoteEntity.toDomain(): Note = Note(
    id                  = id,
    text                = text,
    folderId            = folderId,
    isPinned            = isPinned,
    audioPath           = audioPath,
    audioName           = audioName,
    audioDuration       = audioDuration,
    isTranscribed       = isTranscribed,
    isAudioNote         = isAudioNote,
    createdAt           = createdAt,
    reminderAt          = reminderAt,
    tags                = tags.tagsFromJson(),
    visibility          = visibility,
    isPasswordProtected = isPasswordProtected,
    passwordHash        = passwordHash,
    noteType            = noteType,
    title               = title,
    isDeleted           = isDeleted,
    deletedAt           = deletedAt
)

fun Note.toEntity(): NoteEntity = NoteEntity(
    id                  = id,
    text                = text,
    folderId            = folderId,
    isPinned            = isPinned,
    audioPath           = audioPath,
    audioName           = audioName,
    audioDuration       = audioDuration,
    isTranscribed       = isTranscribed,
    isAudioNote         = isAudioNote,
    createdAt           = createdAt,
    reminderAt          = reminderAt,
    tags                = tags.tagsToJson(),
    visibility          = visibility,
    isPasswordProtected = isPasswordProtected,
    passwordHash        = passwordHash,
    noteType            = noteType,
    title               = title,
    isDeleted           = isDeleted,
    deletedAt           = deletedAt
)

internal fun List<String>.tagsToJson(): String = JSONArray(this).toString()

internal fun String.tagsFromJson(): List<String> = try {
    val arr = JSONArray(this)
    (0 until arr.length()).map { arr.getString(it) }
} catch (_: Exception) { emptyList() }
