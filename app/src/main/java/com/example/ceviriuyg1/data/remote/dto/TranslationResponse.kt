package com.example.ceviriuyg1.data.remote.dto
//apiden gelen cevap verisi
import com.google.gson.annotations.SerializedName


data class TranslationResponse(
    val translations: List<Translation>
)

data class Translation(

    @SerializedName("detected_source_language")
    val detectedSourceLanguage: String?,

    val text: String
)