package com.example.ceviriuyg1.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
//tablo yapisi
@Entity(tableName = "favorites")
data class FavoriteTranslation(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val sourceText: String,
    val translatedText: String,
    val sourceLang: String,
    val targetLang: String,
    val timestamp: Long = System.currentTimeMillis()
)