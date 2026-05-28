package com.example.braindump.data.datasource

import com.example.braindump.data.mapper.toFirestoreMap
import com.example.braindump.data.mapper.toFolderOrNull
import com.example.braindump.domain.model.Folder
import com.example.braindump.domain.repository.AuthRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Fonte remota (Firestore) de pastas. Lê o `userId` via [AuthRepository] — não
 * conhece `FirebaseAuth` diretamente, o que mantém a fronteira de abstração.
 */
@Singleton
class FolderRemoteDataSource @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val authRepo:  AuthRepository
) {

    fun observe(): Flow<List<Folder>> {
        val uid = authRepo.userId ?: return flowOf(emptyList())
        return callbackFlow {
            val listener = firestore.collection("users").document(uid)
                .collection("folders")
                .addSnapshotListener { snap, _ ->
                    trySend(snap?.documents?.mapNotNull { it.toFolderOrNull() } ?: emptyList())
                }
            awaitClose { listener.remove() }
        }
    }

    suspend fun upsert(folder: Folder): Result<Unit> = runCatching {
        val uid = authRepo.userId ?: return@runCatching
        firestore.collection("users").document(uid)
            .collection("folders").document(folder.id)
            .set(folder.toFirestoreMap(), SetOptions.merge())
            .await()
    }

    suspend fun delete(folderId: String): Result<Unit> = runCatching {
        val uid = authRepo.userId ?: return@runCatching
        firestore.collection("users").document(uid)
            .collection("folders").document(folderId)
            .delete()
            .await()
    }
}
