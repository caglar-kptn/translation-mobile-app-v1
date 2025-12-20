package com.example.ceviriuyg1.data.repository

import android.content.Context
import com.example.ceviriuyg1.data.RetrofitInstance
import com.example.ceviriuyg1.data.local.AppDatabase
import com.example.ceviriuyg1.data.local.FavoriteTranslation
import com.example.ceviriuyg1.data.remote.dto.TranslationRequest
import kotlinx.coroutines.flow.Flow

class TranslationRepository(context: Context) {

    private val api = RetrofitInstance.api
    private val favoriteDao = AppDatabase.getDatabase(context).favoriteDao()

    suspend fun translate(
        text: String,
        targetLang: String,
        sourceLang: String? = null
    ): Result<String> {
        return try {
            val request = TranslationRequest(
                text = listOf(text),
                target_lang = targetLang,
                source_lang = sourceLang
            )

            val response = api.translate(request)
            // Eğer liste boşsa hata fırlatmaması için güvenli çağrı yapalım
            val translatedText = response.translations.firstOrNull()?.text ?: ""
            Result.success(translatedText)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Değişiklik burada yapıldı: Dönüş tipi Pair<String, String?> oldu (İkincisi null olabilir)
    suspend fun translateWithDetection(
        text: String,
        targetLang: String,
        sourceLang: String? = null
    ): Result<Pair<String, String?>> {
        return try {
            val request = TranslationRequest(
                text = listOf(text),
                target_lang = targetLang,
                source_lang = sourceLang
            )

            val response = api.translate(request)
            val translation = response.translations.first()

            // DÜZELTME: detected_source_language -> detectedSourceLanguage olarak değiştirildi
            Result.success(Pair(translation.text, translation.detectedSourceLanguage))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // FAVORİ İŞLEMLERİ
    suspend fun addFavorite(favorite: FavoriteTranslation) {
        favoriteDao.insertFavorite(favorite)
    }

    suspend fun removeFavorite(favorite: FavoriteTranslation) {
        favoriteDao.deleteFavorite(favorite)
    }

    suspend fun removeFavoriteById(id: Int) {
        favoriteDao.deleteFavoriteById(id)
    }

    fun getAllFavorites(): Flow<List<FavoriteTranslation>> {
        return favoriteDao.getAllFavorites()
    }

    suspend fun isFavorite(sourceText: String, translatedText: String): Boolean {
        return favoriteDao.getFavoriteByTexts(sourceText, translatedText) != null
    }

    suspend fun getFavoriteByTexts(sourceText: String, translatedText: String): FavoriteTranslation? {
        return favoriteDao.getFavoriteByTexts(sourceText, translatedText)
    }
}