package com.example.braindump.data.local

import android.content.ContentValues
import android.content.Context
import android.media.MediaMetadataRetriever
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileInputStream
import javax.inject.Inject
import javax.inject.Singleton

data class SavedAudio(
    val internalPath: String,
    val duration: Long
)

@Singleton
class AudioSaver @Inject constructor(
    @ApplicationContext private val context: Context
) {
    // Pasta interna do app para áudios
    private val audioDir: File
        get() = File(context.filesDir, "recordings").also { it.mkdirs() }

    fun saveToInternal(tempFile: File, name: String): SavedAudio {
        val safeName  = name.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        val destFile  = File(audioDir, "${safeName}_${System.currentTimeMillis()}.m4a")
        tempFile.copyTo(destFile, overwrite = true)

        val duration = getAudioDuration(destFile)
        return SavedAudio(internalPath = destFile.absolutePath, duration = duration)
    }

    fun saveToGallery(internalFile: File, name: String): Boolean {
        return try {
            val values = ContentValues().apply {
                put(MediaStore.Audio.Media.DISPLAY_NAME, "$name.m4a")
                put(MediaStore.Audio.Media.MIME_TYPE, "audio/mp4")
                put(MediaStore.Audio.Media.RELATIVE_PATH,
                    Environment.DIRECTORY_MUSIC + "/Braindump")
                put(MediaStore.Audio.Media.IS_PENDING, 1)
            }

            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, values)
                ?: return false

            resolver.openOutputStream(uri)?.use { out ->
                FileInputStream(internalFile).use { input ->
                    input.copyTo(out)
                }
            }

            values.clear()
            values.put(MediaStore.Audio.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            true
        } catch (e: Exception) {
            false
        }
    }

    fun deleteAudio(path: String) {
        File(path).delete()
    }

    fun getAllRecordings(): List<File> {
        return audioDir.listFiles()
            ?.filter { it.extension == "m4a" }
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList()
    }

    private fun getAudioDuration(file: File): Long {
        return try {
            val retriever = MediaMetadataRetriever()
            retriever.setDataSource(file.absolutePath)
            val duration = retriever.extractMetadata(
                MediaMetadataRetriever.METADATA_KEY_DURATION
            )?.toLong() ?: 0L
            retriever.release()
            duration
        } catch (e: Exception) { 0L }
    }
}