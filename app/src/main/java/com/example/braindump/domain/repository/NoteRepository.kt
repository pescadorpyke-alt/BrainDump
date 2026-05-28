package com.example.braindump.domain.repository

import com.example.braindump.domain.model.Note
import kotlinx.coroutines.flow.Flow

interface NoteRepository {
    fun getAllNotes(): Flow<List<Note>>
    fun getNotesByFolder(folderId: String): Flow<List<Note>>
    fun getNotesWithoutFolder(): Flow<List<Note>>

    suspend fun insert(note: Note)
    suspend fun delete(note: Note)
    suspend fun togglePin(note: Note)
    suspend fun moveToFolder(noteId: String, folderId: String?)
    suspend fun updateText(noteId: String, newText: String)
    suspend fun updateTags(noteId: String, tags: List<String>)
    suspend fun updateReminder(noteId: String, reminderAt: Long?)

    suspend fun getNotesWithUpcomingReminders(now: Long): List<Note>
    fun observeUpcomingReminders(now: Long): Flow<List<Note>>
    suspend fun getAllNotesOnce(): List<Note>

    // Lixeira
    fun getDeletedNotes(): Flow<List<Note>>
    suspend fun softDelete(noteId: String)
    suspend fun restore(noteId: String)
    suspend fun hardDelete(noteId: String)
    suspend fun purgeExpiredTrash()

    // Filtros SQL
    fun getAudioNotes(): Flow<List<Note>>
    fun search(query: String): Flow<List<Note>>
    suspend fun findDocumentByTitle(title: String): Note?
    suspend fun countBacklinks(noteTitle: String, excludeNoteId: String): Int
}
