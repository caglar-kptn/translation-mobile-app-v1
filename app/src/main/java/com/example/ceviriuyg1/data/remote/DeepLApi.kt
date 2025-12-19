package com.example.ceviriuyg1.data.remote

import com.example.ceviriuyg1.data.remote.dto.TranslationRequest
import com.example.ceviriuyg1.data.remote.dto.TranslationResponse
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface DeepLApi {
    @POST("v2/translate")
    suspend fun translate(
        @Header("Authorization") authKey: String,
        @Body request: TranslationRequest
    ): TranslationResponse

    companion object {
        const val BASE_URL = "https://api-free.deepl.com/"
    }
}