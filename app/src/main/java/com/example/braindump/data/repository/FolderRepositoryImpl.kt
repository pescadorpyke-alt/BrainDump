package com.example.braindump.data.repository

import com.example.braindump.data.datasource.FolderLocalDataSource
import com.example.braindump.data.datasource.FolderRemoteDataSource
import com.example.braindump.di.ApplicationScope
import com.example.braindump.domain.model.Folder
import com.example.braindump.domain.repository.FolderRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Orquestra Local + Remote. O fan-out para a nuvem é fire-and-forget num
 * `CoroutineScope` injetado ([ApplicationScope]) — antes era um scope privado
 * criado no construtor, o que vazava ciclo de vida e impossibilitava testes.
 */
@Singleton
class FolderRepositoryImpl @Inject constructor(
    private val local:  FolderLocalDataSource,
    private val remote: FolderRemoteDataSource,
    @ApplicationScope private val appScope: CoroutineScope
) : FolderRepository {

    override fun getAllFolders(): Flow<List<Folder>> = local.observeAll()

    override suspend fun insert(folder: Folder) {
        local.upsert(folder)
        appScope.launch { remote.upsert(folder) }
    }

    override suspend fun rename(folder: Folder, newName: String) {
        val updated = folder.copy(name = newName)
        local.upsert(updated)
        appScope.launch { remote.upsert(updated) }
    }

    override suspend fun delete(folder: Folder) {
        local.delete(folder)
        appScope.launch { remote.delete(folder.id) }
    }
}
