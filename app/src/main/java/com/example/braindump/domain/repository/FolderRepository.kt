package com.example.braindump.domain.repository

import com.example.braindump.domain.model.Folder
import kotlinx.coroutines.flow.Flow

interface FolderRepository {
    fun getAllFolders(): Flow<List<Folder>>
    suspend fun insert(folder: Folder)
    suspend fun rename(folder: Folder, newName: String)
    suspend fun delete(folder: Folder)
}
