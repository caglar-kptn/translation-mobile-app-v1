package com.example.ceviriuyg1.presentation

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ceviriuyg1.data.local.FavoriteTranslation
import com.example.ceviriuyg1.data.repository.TranslationRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TranslatorViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TranslationRepository(application)

    var sourceText by mutableStateOf("")
        private set

    var translatedText by mutableStateOf("")
        private set

    var sourceLang by mutableStateOf("TR")
        private set

    var targetLang by mutableStateOf("EN")
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var detectedLang by mutableStateOf<String?>(null)
        private set

    var showLanguageSuggestion by mutableStateOf(false)
        private set

    var isFavorited by mutableStateOf(false)
        private set

    // Favoriler listesi
    val favorites = repository.getAllFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onSourceTextChange(text: String) {
        sourceText = text
        errorMessage = null
        showLanguageSuggestion = false
    }

    fun onSourceLangChange(lang: String) {
        sourceLang = lang
        showLanguageSuggestion = false
    }

    fun onTargetLangChange(lang: String) {
        targetLang = lang
    }

    fun swapLanguages() {
        val temp = sourceLang
        sourceLang = targetLang
        targetLang = temp

        val tempText = sourceText
        sourceText = translatedText
        translatedText = tempText

        showLanguageSuggestion = false
    }

    fun translate() {
        if (sourceText.isBlank()) {
            errorMessage = "Lütfen çevrilecek metni girin"
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            showLanguageSuggestion = false

            // Eğer kaynak dil "Otomatik" değilse, seçilen dili gönderelim.
            // (Not: UI'da 'Otomatik' seçeneğin varsa onun kodunu kontrol etmelisin,
            // şimdilik seçili olan sourceLang'i gönderiyoruz)
            val langToSend = if (sourceLang == "Auto") null else sourceLang

            repository.translateWithDetection(
                text = sourceText,
                targetLang = targetLang,
                sourceLang = langToSend // Düzeltildi: Artık null değil
            ).onSuccess { (result, detected) ->
                translatedText = result

                // DeepL eğer kaynak dili biz verirsek 'detected' bilgisini boş dönebilir.
                // Eğer boş gelirse, kendi gönderdiğimiz dili detected kabul edelim.
                detectedLang = detected ?: sourceLang

                // Algılanan dil ile seçili dil farklı mı kontrolü (Sadece Auto moddaysa mantıklı olur)
                if (detected != null && detected.uppercase() != sourceLang.uppercase()) {
                    showLanguageSuggestion = true
                }

                checkIfFavorited()
                isLoading = false
            }.onFailure { error ->
                errorMessage = error.message ?: "Bir hata oluştu"
                isLoading = false
            }
        }
    }

    fun toggleFavorite() {
        if (sourceText.isBlank() || translatedText.isBlank()) return

        viewModelScope.launch {
            if (isFavorited) {
                // Favorilerden çıkar
                val favorite = repository.getFavoriteByTexts(sourceText, translatedText)
                favorite?.let {
                    repository.removeFavorite(it)
                    isFavorited = false
                }
            } else {
                // Favorilere ekle
                val favorite = FavoriteTranslation(
                    sourceText = sourceText,
                    translatedText = translatedText,
                    sourceLang = sourceLang,
                    targetLang = targetLang
                )
                repository.addFavorite(favorite)
                isFavorited = true
            }
        }
    }

    fun removeFavoriteById(id: Int) {
        viewModelScope.launch {
            repository.removeFavoriteById(id)
        }
    }

    private fun checkIfFavorited() {
        viewModelScope.launch {
            isFavorited = repository.isFavorite(sourceText, translatedText)
        }
    }

    fun acceptLanguageSuggestion() {
        detectedLang?.let { detected ->
            sourceLang = detected.uppercase()
            showLanguageSuggestion = false
        }
    }

    fun dismissLanguageSuggestion() {
        showLanguageSuggestion = false
    }

    fun clearText() {
        sourceText = ""
        translatedText = ""
        errorMessage = null
        showLanguageSuggestion = false
        detectedLang = null
        isFavorited = false
    }
}