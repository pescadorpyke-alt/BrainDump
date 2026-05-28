package com.example.braindump.data.repository

import com.example.braindump.domain.repository.TranscribeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TranscribeRepositoryImpl @Inject constructor(
    private val okHttpClient: OkHttpClient
) : TranscribeRepository {
    private val transcribeUrl =
        "https://6g9fxsp7qhfq3t2m6szzn5merzs8w2xd.app.specular.dev/api/transcribe"

    override suspend fun transcribe(audioFile: File): Result<String> = withContext(Dispatchers.IO) {
        try {
            val requestBody = audioFile.asRequestBody("audio/m4a".toMediaType())
            val multipart = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("file", audioFile.name, requestBody)
                .build()

            val request = Request.Builder()
                .url(transcribeUrl)
                .post(multipart)
                .build()

            val response = okHttpClient.newCall(request).execute()
            val body = response.body?.string()
                ?: return@withContext Result.failure(Exception("Resposta vazia"))

            if (!response.isSuccessful) {
                audioFile.delete()
                return@withContext Result.failure(Exception("Erro ${response.code}"))
            }

            val text = JSONObject(body).getString("text")

            // CORRIGIDO: deleta arquivo após uso
            audioFile.delete()

            Result.success(text.trim())

        } catch (e: Exception) {
            audioFile.delete()
            Result.failure(e)
        }
    }
}