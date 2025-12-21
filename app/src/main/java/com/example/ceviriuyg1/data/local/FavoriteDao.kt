package com.example.ceviriuyg1.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow
//SQL KOMUTLARIYLA DATABASE E KAYDEDEN FONK
@Dao
interface FavoriteDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteTranslation)

    @Delete
    suspend fun deleteFavorite(favorite: FavoriteTranslation)

    @Query("SELECT * FROM favorites ORDER BY timestamp DESC")
    fun getAllFavorites(): Flow<List<FavoriteTranslation>>

    @Query("SELECT * FROM favorites WHERE sourceText = :sourceText AND translatedText = :translatedText LIMIT 1")
    suspend fun getFavoriteByTexts(sourceText: String, translatedText: String): FavoriteTranslation?

    @Query("DELETE FROM favorites WHERE id = :id")
    suspend fun deleteFavoriteById(id: Int)
}