package com.example.braindump.data.repository

import com.example.braindump.domain.model.Note
import com.example.braindump.domain.repository.ShareLinkRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Publica notas em `public_notes/{shareId}` no Firestore para leitura anônima.
 * O link gerado é: https://braindump.app/share/{shareId}
 */
@Singleton
class ShareLinkRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : ShareLinkRepository {
    companion object {
        private const val COLLECTION = "public_notes"
        private const val BASE_URL   = "https://braindump.app/share"
    }

    override suspend fun publish(note: Note): Result<String> = runCatching {
        val shareId = UUID.randomUUID().toString().replace("-", "").take(12)
        val data    = mapOf(
            "title"       to (note.title.ifBlank { null }),
            "text"        to note.text,
            "noteType"    to note.noteType,
            "publishedAt" to System.currentTimeMillis()
        )
        firestore.collection(COLLECTION).document(shareId).set(data).await()
        "$BASE_URL/$shareId"
    }

    override suspend fun revoke(shareUrl: String): Result<Unit> = runCatching {
        val shareId = shareUrl.substringAfterLast("/")
        if (shareId.isNotBlank()) {
            firestore.collection(COLLECTION).document(shareId).delete().await()
        }
    }
}
