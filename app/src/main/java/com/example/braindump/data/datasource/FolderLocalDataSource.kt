package com.example.braindump.data.datasource

import com.example.braindump.data.local.FolderDao
import com.example.braindump.data.local.NoteDao
import com.example.braindump.data.mapper.toDomain
import com.example.braindump.data.mapper.toEntity
import com.example.braindump.domain.model.Folder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Fonte local (Room) de pastas. Responsabilidade única: persistência.
 *
 * Extraído de `FolderRepositoryImpl` (que misturava Room + Firestore + scope
 * próprio). O `FolderRepository` agora apenas orquestra estes data sources.
 */
@Singleton
class FolderLocalDataSource @Inject constructor(
    private val folderDao: FolderDao,
    private val noteDao:   NoteDao
) {
    fun observeAll(): Flow<List<Folder>> =
        folderDao.getAllFolders().map { list -> list.map { it.toDomain() } }

    suspend fun upsert(folder: Folder) = folderDao.insert(folder.toEntity())

    suspend fun delete(folder: Folder) {
        // Remove referências em notes primeiro para manter integridade
        noteDao.clearFolderFromNotes(folder.id)
        folderDao.delete(folder.toEntity())
    }
}
