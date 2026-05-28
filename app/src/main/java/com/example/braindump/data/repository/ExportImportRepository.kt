package com.example.braindump.data.repository

import android.content.Context
import android.net.Uri
import com.example.braindump.data.serialization.NoteJsonSerializer
import com.example.braindump.domain.model.Note
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExportImportRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val serializer: NoteJsonSerializer
) {

    suspend fun exportAsTxt(notes: List<Note>, uri: Uri): Result<Int> =
        withContext(Dispatchers.IO) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    val sb = StringBuilder()
                    notes.forEach { note ->
                        sb.appendLine(note.text)
                        sb.appendLine("---")
                    }
                    stream.write(sb.toString().toByteArray())
                }
                notes.size
            }
        }

    suspend fun exportAsJson(notes: List<Note>, uri: Uri): Result<Int> =
        withContext(Dispatchers.IO) {
            runCatching {
                val bytes = serializer.toJson(notes).toByteArray(Charsets.UTF_8)
                context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                notes.size
            }
        }

    suspend fun importFromTxt(uri: Uri): Result<List<Note>> =
        withContext(Dispatchers.IO) {
            runCatching {
                readUri(uri)
                    .split("---")
                    .map { it.trim() }
                    .filter { it.isNotBlank() }
                    .map { block ->
                        Note(
                            id        = UUID.randomUUID().toString(),
                            text      = block,
                            createdAt = System.currentTimeMillis()
                        )
                    }
            }
        }

    suspend fun importFromJson(uri: Uri): Result<List<Note>> =
        withContext(Dispatchers.IO) {
            runCatching {
                serializer.fromJson(readUri(uri), regenerateIds = true)
            }
        }

    private fun readUri(uri: Uri): String {
        val sb = StringBuilder()
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BufferedReader(InputStreamReader(stream)).forEachLine { sb.appendLine(it) }
        }
        return sb.toString()
    }
}
