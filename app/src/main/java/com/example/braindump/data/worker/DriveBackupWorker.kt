package com.example.braindump.data.worker

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import androidx.hilt.work.HiltWorker
import androidx.work.WorkerParameters
import com.example.braindump.core.AppConstants
import com.example.braindump.data.local.PreferencesDataStore
import com.example.braindump.domain.repository.NoteRepository
import com.example.braindump.data.serialization.NoteJsonSerializer
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@HiltWorker
class DriveBackupWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params:  WorkerParameters,
    noteRepository:     NoteRepository,
    serializer:         NoteJsonSerializer,
    private val prefs:  PreferencesDataStore
) : BaseBackupWorker(context, params, noteRepository, serializer) {

    override suspend fun writeOutput(bytes: ByteArray): Result {
        val folderUriStr = prefs.backupFolderUri.first() ?: return Result.failure()
        val folderUri    = Uri.parse(folderUriStr)

        val sdf  = SimpleDateFormat("yyyy-MM-dd_HHmm", Locale.getDefault())
        val name = "${AppConstants.BACKUP_FILE_PREFIX}${sdf.format(Date())}.json"

        val dir  = DocumentFile.fromTreeUri(applicationContext, folderUri)
            ?: return Result.failure()
        val file = dir.createFile("application/json", name)
            ?: return Result.failure()

        applicationContext.contentResolver.openOutputStream(file.uri)?.use { it.write(bytes) }
            ?: return Result.failure()

        return Result.success()
    }
}
