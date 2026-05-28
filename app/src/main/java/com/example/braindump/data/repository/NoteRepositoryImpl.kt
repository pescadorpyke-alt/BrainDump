package com.example.braindump.data.repository

import com.example.braindump.data.local.NoteDao
import com.example.braindump.data.mapper.tagsToJson
import com.example.braindump.data.mapper.toDomain
import com.example.braindump.data.mapper.toEntity
import com.example.braindump.domain.model.Note
import com.example.braindump.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NoteRepositoryImpl @Inject constructor(
    private val dao: NoteDao
) : NoteRepository {

    override fun getAllNotes(): Flow<List<Note>> =
        dao.getAllNotes().map { list -> list.map { it.toDomain() } }

    override fun getNotesByFolder(folderId: String): Flow<List<Note>> =
        dao.getNotesByFolder(folderId).map { list -> list.map { it.toDomain() } }

    override fun getNotesWithoutFolder(): Flow<List<Note>> =
        dao.getNotesWithoutFolder().map { list -> list.map { it.toDomain() } }

    override suspend fun insert(note: Note)                                = dao.insert(note.toEntity())
    override suspend fun delete(note: Note)                                = dao.delete(note.toEntity())
    override suspend fun togglePin(note: Note)                             = dao.updatePinned(note.id, !note.isPinned)
    override suspend fun moveToFolder(noteId: String, folderId: String?)   = dao.updateFolder(noteId, folderId)
    override suspend fun updateText(noteId: String, newText: String)       = dao.updateText(noteId, newText)
    override suspend fun updateTags(noteId: String, tags: List<String>)    = dao.updateTags(noteId, tags.tagsToJson())
    override suspend fun updateReminder(noteId: String, reminderAt: Long?) = dao.updateReminder(noteId, reminderAt)

    override suspend fun getNotesWithUpcomingReminders(now: Long): List<Note> =
        dao.getNotesWithUpcomingReminders(now).map { it.toDomain() }

    override fun observeUpcomingReminders(now: Long): Flow<List<Note>> =
        dao.observeUpcomingReminders(now).map { list -> list.map { it.toDomain() } }

    override suspend fun getAllNotesOnce(): List<Note> =
        dao.getAllNotesOnce().map { it.toDomain() }

    override fun getDeletedNotes(): Flow<List<Note>> =
        dao.getDeletedNotes().map { list -> list.map { it.toDomain() } }

    override suspend fun softDelete(noteId: String) =
        dao.softDelete(noteId, System.currentTimeMillis())

    override suspend fun restore(noteId: String)   = dao.restore(noteId)
    override suspend fun hardDelete(noteId: String) = dao.hardDelete(noteId)

    override suspend fun purgeExpiredTrash() {
        val cutoff = System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000
        dao.purgeOldDeleted(cutoff)
    }

    override fun getAudioNotes(): Flow<List<Note>> =
        dao.getAudioNotes().map { list -> list.map { it.toDomain() } }

    override fun search(query: String): Flow<List<Note>> {
        val pattern = "%${query.trim()}%"
        return dao.searchNotes(pattern).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun findDocumentByTitle(title: String): Note? =
        dao.findDocumentByTitle(title)?.toDomain()

    override suspend fun countBacklinks(noteTitle: String, excludeNoteId: String): Int =
        dao.countBacklinks(excludeNoteId, "%[[$noteTitle]]%")
}
