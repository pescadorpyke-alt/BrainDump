package com.example.braindump.data.repository

import com.example.braindump.domain.model.Folder
import com.example.braindump.domain.model.Note
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

@Singleton
class CollabRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    companion object {
        private const val COL_SHARED_FOLDERS = "shared_folders"
        private const val COL_SHARED_NOTES   = "shared_notes"
    }

    /** Gera código de 6 dígitos e publica a pasta + notas no Firestore. */
    suspend fun generateCollabCode(folder: Folder, notes: List<Note>): String {
        val code = (100_000..999_999).random(Random).toString()
        val folderData = mapOf(
            "code"      to code,
            "name"      to folder.name,
            "folderId"  to folder.id,
            "createdAt" to System.currentTimeMillis()
        )
        val docRef = firestore.collection(COL_SHARED_FOLDERS).document(code)
        docRef.set(folderData).await()

        // Publica cada nota como subdocumento
        val batch = firestore.batch()
        notes.forEach { note ->
            val noteRef = docRef.collection(COL_SHARED_NOTES).document(note.id)
            batch.set(noteRef, mapOf(
                "text"     to note.text,
                "title"    to note.title,
                "noteType" to note.noteType,
                "createdAt" to note.createdAt
            ))
        }
        batch.commit().await()
        return code
    }

    /** Busca o folder e notas compartilhados pelo código de 6 dígitos. */
    suspend fun joinByCode(code: String): Pair<String, List<Note>>? {
        val docSnap = firestore.collection(COL_SHARED_FOLDERS).document(code).get().await()
        if (!docSnap.exists()) return null
        val folderName = docSnap.getString("name") ?: return null
        val notesSnap  = docSnap.reference.collection(COL_SHARED_NOTES).get().await()
        val notes = notesSnap.documents.mapNotNull { it.toSharedNote() }
        return folderName to notes
    }

    /** Observa mudanças nas notas de uma pasta compartilhada (live sync). */
    fun observeCollabFolder(code: String): Flow<List<Note>> = callbackFlow {
        val listener = firestore
            .collection(COL_SHARED_FOLDERS).document(code)
            .collection(COL_SHARED_NOTES)
            .addSnapshotListener { snap, _ ->
                trySend(snap?.documents?.mapNotNull { it.toSharedNote() } ?: emptyList())
            }
        awaitClose { listener.remove() }
    }

    /** Subset de Note publicado/observado via collab — schema reduzido. */
    private fun DocumentSnapshot.toSharedNote(): Note? = try {
        Note(
            id        = id,
            text      = getString("text") ?: "",
            title     = getString("title") ?: "",
            noteType  = getString("noteType") ?: "dump",
            createdAt = getLong("createdAt") ?: System.currentTimeMillis()
        )
    } catch (_: Exception) { null }
}
