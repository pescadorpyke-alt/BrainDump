package com.example.braindump.domain.repository

import java.io.File

interface TranscribeRepository {
    suspend fun transcribe(audioFile: File): Result<String>
}
