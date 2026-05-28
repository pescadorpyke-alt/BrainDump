package com.example.braindump.data.local

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudioRecorder @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private const val TAG = "AudioRecorder"
        const val MAX_DURATION_MS     = 10 * 60 * 1000          // 10 minutos
        const val MAX_FILE_SIZE_BYTES = 100L * 1024 * 1024      // 100 MB
    }

    private var recorder: MediaRecorder? = null
    private var currentFile: File? = null

    fun startRecording(): File {
        // Garante que qualquer gravação anterior seja liberada antes de iniciar nova
        if (recorder != null) cancelRecording()

        val file = File(context.cacheDir, "voice_${System.currentTimeMillis()}.m4a")
        currentFile = file

        recorder = (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }).apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setAudioSamplingRate(44100)
            setAudioEncodingBitRate(128000)
            setMaxDuration(MAX_DURATION_MS)
            setMaxFileSize(MAX_FILE_SIZE_BYTES)
            setOutputFile(file.absolutePath)
            setOnErrorListener { _, what, extra ->
                Log.e(TAG, "MediaRecorder error: what=$what extra=$extra")
                safeRelease()
            }
            setOnInfoListener { _, what, _ ->
                when (what) {
                    MediaRecorder.MEDIA_RECORDER_INFO_MAX_DURATION_REACHED,
                    MediaRecorder.MEDIA_RECORDER_INFO_MAX_FILESIZE_REACHED -> {
                        Log.i(TAG, "Recording limit reached (what=$what), stopping.")
                        safeRelease()
                    }
                }
            }
            prepare()
            start()
        }

        return file
    }

    fun stopRecording(): File? {
        return try {
            recorder?.stop()
            val file = currentFile
            safeRelease()
            file
        } catch (e: Exception) {
            safeRelease()
            null
        }
    }

    fun cancelRecording() {
        safeRelease()
        currentFile?.delete()
        currentFile = null
    }

    fun isRecording() = recorder != null

    private fun safeRelease() {
        try { recorder?.stop()    } catch (_: Exception) {}
        try { recorder?.reset()   } catch (_: Exception) {}
        try { recorder?.release() } catch (_: Exception) {}
        recorder = null
    }
}
