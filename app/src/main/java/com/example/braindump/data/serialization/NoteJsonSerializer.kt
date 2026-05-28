package com.example.braindump.data.serialization

import com.example.braindump.domain.model.Note
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Serializer canônico Note ↔ JSON, consumido pelos dois workers de backup
 * ([BackupWorker], [DriveBackupWorker]) e pelo [ExportImportRepository].
 *
 * Antes da consolidação, cada caller montava um JSONArray à mão com chaves
 * ligeiramente divergentes — qualquer evolução do schema exigia editar 3 lugares.
 */
@Singleton
class NoteJsonSerializer @Inject constructor() {

    fun toJson(notes: List<Note>, pretty: Boolean = true): String {
        val array = JSONArray()
        notes.forEach { array.put(it.toJsonObject()) }
        return if (pretty) array.toString(2) else array.toString()
    }

    fun fromJson(json: String, regenerateIds: Boolean = false): List<Note> {
        val array = JSONArray(json)
        return (0 until array.length()).map { i ->
            array.getJSONObject(i).toNote(regenerateIds)
        }
    }

    private fun Note.toJsonObject(): JSONObject = JSONObject().apply {
        put("id",           id)
        put("text",         text)
        put("title",        title)
        put("noteType",     noteType)
        put("isPinned",     isPinned)
        put("folderId",     folderId   ?: JSONObject.NULL)
        put("audioName",    audioName  ?: JSONObject.NULL)
        put("isAudioNote",  isAudioNote)
        put("createdAt",    createdAt)
        put("reminderAt",   reminderAt ?: JSONObject.NULL)
        put("tags",         JSONArray(tags))
        put("isDeleted",    isDeleted)
        put("deletedAt",    deletedAt  ?: JSONObject.NULL)
    }

    private fun JSONObject.toNote(regenerateIds: Boolean): Note {
        val id = if (regenerateIds) UUID.randomUUID().toString()
                 else optString("id").ifBlank { UUID.randomUUID().toString() }

        val tagsArr = optJSONArray("tags") ?: JSONArray()
        val tags    = (0 until tagsArr.length()).map { tagsArr.getString(it) }

        return Note(
            id          = id,
            text        = optString("text"),
            title       = optString("title", ""),
            noteType    = optString("noteType", "dump"),
            isPinned    = optBoolean("isPinned", false),
            folderId    = optStringOrNull("folderId"),
            audioName   = optStringOrNull("audioName"),
            isAudioNote = optBoolean("isAudioNote", false),
            createdAt   = optLong("createdAt", System.currentTimeMillis()),
            reminderAt  = if (isNull("reminderAt")) null else optLong("reminderAt"),
            tags        = tags,
            isDeleted   = optBoolean("isDeleted", false),
            deletedAt   = if (isNull("deletedAt")) null else optLong("deletedAt")
        )
    }

    private fun JSONObject.optStringOrNull(key: String): String? =
        if (isNull(key)) null else optString(key).ifBlank { null }
}
