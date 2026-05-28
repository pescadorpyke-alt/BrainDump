package com.example.braindump.data.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.braindump.domain.repository.NoteRepository
import com.example.braindump.data.serialization.NoteJsonSerializer

/**
 * Esqueleto comum de backup: carrega notas, serializa via [NoteJsonSerializer] e
 * delega a escrita pra subclasse. `BackupWorker` escreve em `getExternalFilesDir`;
 * `DriveBackupWorker` escreve na pasta SAF escolhida pelo usuário.
 */
abstract class BaseBackupWorker(
    context: Context,
    params:  WorkerParameters,
    private val noteRepository: NoteRepository,
    private val serializer:     NoteJsonSerializer
) : CoroutineWorker(context, params) {

    /** Escreve `bytes` no destino. `Result.success`/`failure` é decidido aqui. */
    protected abstract suspend fun writeOutput(bytes: ByteArray): Result

    /** Limpeza opcional após escrita bem-sucedida (rotação, etc). */
    protected open suspend fun afterWrite() {}

    override suspend fun doWork(): Result = try {
        val notes = noteRepository.getAllNotesOnce()
        if (notes.isEmpty()) {
            Result.success()
        } else {
            val bytes = serializer.toJson(notes).toByteArray(Charsets.UTF_8)
            val outcome = writeOutput(bytes)
            if (outcome == Result.success()) afterWrite()
            outcome
        }
    } catch (e: Exception) {
        if (runAttemptCount < 3) Result.retry() else Result.failure()
    }
}
