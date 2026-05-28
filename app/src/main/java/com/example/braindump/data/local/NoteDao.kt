package com.example.braindump.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {

    @Query("SELECT * FROM notes WHERE isDeleted = 0 ORDER BY isPinned DESC, createdAt DESC")
    fun getAllNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE folderId = :folderId AND isDeleted = 0 ORDER BY isPinned DESC, createdAt DESC")
    fun getNotesByFolder(folderId: String): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE folderId IS NULL AND isDeleted = 0 ORDER BY isPinned DESC, createdAt DESC")
    fun getNotesWithoutFolder(): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: NoteEntity)

    @Delete
    suspend fun delete(note: NoteEntity)

    @Query("UPDATE notes SET isPinned = :pinned WHERE id = :id")
    suspend fun updatePinned(id: String, pinned: Boolean)

    @Query("UPDATE notes SET folderId = :folderId WHERE id = :id")
    suspend fun updateFolder(id: String, folderId: String?)

    @Query("UPDATE notes SET text = :newText WHERE id = :id")
    suspend fun updateText(id: String, newText: String)

    @Query("UPDATE notes SET tags = :tags WHERE id = :id")   // NOVO
    suspend fun updateTags(id: String, tags: String)

    @Query("UPDATE notes SET folderId = NULL WHERE folderId = :folderId")
    suspend fun clearFolderFromNotes(folderId: String)

    @Query("UPDATE notes SET reminderAt = :reminderAt WHERE id = :id")
    suspend fun updateReminder(id: String, reminderAt: Long?)

    @Query("SELECT * FROM notes WHERE reminderAt IS NOT NULL AND reminderAt > :now")
    suspend fun getNotesWithUpcomingReminders(now: Long): List<NoteEntity>

    /**
     * Notas com lembrete futuro, ordenadas por proximidade. Para o dashboard
     * de Lembretes — observado, então usa Flow.
     */
    @Query("SELECT * FROM notes WHERE reminderAt IS NOT NULL AND reminderAt > :now AND isDeleted = 0 ORDER BY reminderAt ASC")
    fun observeUpcomingReminders(now: Long): kotlinx.coroutines.flow.Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE isDeleted = 0 ORDER BY isPinned DESC, createdAt DESC")
    suspend fun getAllNotesOnce(): List<NoteEntity>

    // ── Lixeira ──────────────────────────────────────────────────────────────

    @Query("SELECT * FROM notes WHERE isDeleted = 1 ORDER BY deletedAt DESC")
    fun getDeletedNotes(): Flow<List<NoteEntity>>

    @Query("UPDATE notes SET isDeleted = 1, deletedAt = :deletedAt WHERE id = :id")
    suspend fun softDelete(id: String, deletedAt: Long)

    @Query("UPDATE notes SET isDeleted = 0, deletedAt = NULL WHERE id = :id")
    suspend fun restore(id: String)

    @Query("DELETE FROM notes WHERE isDeleted = 1 AND deletedAt < :cutoff")
    suspend fun purgeOldDeleted(cutoff: Long)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun hardDelete(id: String)

    // ── Filtros SQL (substituem filtragens in-memory) ─────────────────────────

    /** Apenas notas com áudio. Usado por RecordingsScreen. */
    @Query("SELECT * FROM notes WHERE isAudioNote = 1 AND isDeleted = 0 ORDER BY createdAt DESC")
    fun getAudioNotes(): Flow<List<NoteEntity>>

    /**
     * Busca por substring (LIKE) em text/title/audioName/tags. Insensível a caso
     * via COLLATE NOCASE. `query` deve vir do caller envolvendo em `%`.
     */
    @Query(
        """
        SELECT * FROM notes
        WHERE isDeleted = 0
          AND (
                text       LIKE :query COLLATE NOCASE
             OR title      LIKE :query COLLATE NOCASE
             OR audioName  LIKE :query COLLATE NOCASE
             OR tags       LIKE :query COLLATE NOCASE
          )
        ORDER BY isPinned DESC, createdAt DESC
        """
    )
    fun searchNotes(query: String): Flow<List<NoteEntity>>

    /** Busca um documento (`noteType = 'document'`) pelo título exato. Daily note. */
    @Query("SELECT * FROM notes WHERE noteType = 'document' AND title = :title AND isDeleted = 0 LIMIT 1")
    suspend fun findDocumentByTitle(title: String): NoteEntity?

    /**
     * Conta quantas notas (excluindo `excludeId`) contêm o padrão `[[<título>]]`
     * em seu texto. Usado pelo editor pra calcular backlinks sem carregar toda
     * a base de dados.
     */
    @Query(
        "SELECT COUNT(*) FROM notes WHERE id != :excludeId AND isDeleted = 0 AND text LIKE :pattern"
    )
    suspend fun countBacklinks(excludeId: String, pattern: String): Int
}