package com.example.ceviriuyg1.data.remote.dto
//APİYE HEDEF DİL MEVCUT DİL GÖNDERİR
data class TranslationRequest(
    val text: List<String>,
    val target_lang: String,
    val source_lang: String? = null
)