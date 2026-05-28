package com.example.braindump.data.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.WorkerParameters
import com.example.braindump.core.AppConstants
import com.example.braindump.domain.repository.NoteRepository
import com.example.braindump.data.serialization.NoteJsonSerializer
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@HiltWorker
class BackupWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params:  WorkerParameters,
    noteRepository: NoteRepository,
    serializer:     NoteJsonSerializer
) : BaseBackupWorker(context, params, noteRepository, serializer) {

    private val backupDir: File
        get() = File(applicationContext.getExternalFilesDir(null), "backups").also { it.mkdirs() }

    override suspend fun writeOutput(bytes: ByteArray): Result {
        val sdf  = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val name = "${AppConstants.BACKUP_FILE_PREFIX}${sdf.format(Date())}.json"
        File(backupDir, name).writeBytes(bytes)
        return Result.success()
    }

    override suspend fun afterWrite() {
        // Manter apenas os últimos 7 backups locais
        backupDir.listFiles { f -> f.name.startsWith(AppConstants.BACKUP_FILE_PREFIX) }
            ?.sortedByDescending { it.lastModified() }
            ?.drop(7)
            ?.forEach { it.delete() }
    }
}
