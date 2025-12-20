package com.example.ceviriuyg1.data.remote.dto

import com.google.gson.annotations.SerializedName // Eğer Gson kullanıyorsan
// Veya Moshi kullanıyorsan @Json(name = "...")

data class TranslationResponse(
    val translations: List<Translation>
)

data class Translation(
    // Değişken adını düzelttik ve SerializedName ekledik
    @SerializedName("detected_source_language")
    val detectedSourceLanguage: String?,

    val text: String
)