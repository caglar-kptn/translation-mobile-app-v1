package com.example.ceviriuyg1.presentation
//DİLLER TUTULUR
data class Language(
    val code: String,
    val name: String,
    val flag: String
)

val languages = listOf(
    Language("TR", "Türkçe", "🇹🇷"),
    Language("EN", "İngilizce", "🇬🇧"),
    Language("DE", "Almanca", "🇩🇪"),
    Language("FR", "Fransızca", "🇫🇷"),
    Language("ES", "İspanyolca", "🇪🇸"),
    Language("IT", "İtalyanca", "🇮🇹"),
    Language("PT", "Portekizce", "🇵🇹"),
    Language("RU", "Rusça", "🇷🇺"),
    Language("AR", "Arapça", "🇸🇦"),
    Language("ZH", "Çince", "🇨🇳"),
    Language("JA", "Japonca", "🇯🇵"),
    Language("KO", "Korece", "🇰🇷")
)