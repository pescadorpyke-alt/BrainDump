package com.example.braindump.data.remote

import com.example.braindump.data.remote.dto.CategorizeRequest
import com.example.braindump.data.remote.dto.CategorizeResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface CategorizeApiService {
    @POST("api/categorize")
    suspend fun categorize(@Body request: CategorizeRequest): CategorizeResponse
}
