package com.example.braindump.domain.repository

import com.example.braindump.domain.model.Note

interface ShareLinkRepository {
    /** Publica a nota; retorna URL na sucess, Result.failure em falha de rede. */
    suspend fun publish(note: Note): Result<String>
    suspend fun revoke(shareUrl: String): Result<Unit>
}
