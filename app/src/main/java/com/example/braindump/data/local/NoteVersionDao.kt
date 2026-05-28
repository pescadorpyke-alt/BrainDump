package com.example.braindump.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteVersionDao {
    @Query("SELECT * FROM note_versions WHERE noteId = :noteId ORDER BY savedAt DESC LIMIT 20")
    fun getVersionsForNote(noteId: String): Flow<List<NoteVersionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(version: NoteVersionEntity)

    @Query("DELETE FROM note_versions WHERE noteId = :noteId AND versionId NOT IN (SELECT versionId FROM note_versions WHERE noteId = :noteId ORDER BY savedAt DESC LIMIT 20)")
    suspend fun pruneOldVersions(noteId: String)

    @Query("DELETE FROM note_versions WHERE noteId = :noteId")
    suspend fun deleteAllVersionsForNote(noteId: String)
}
