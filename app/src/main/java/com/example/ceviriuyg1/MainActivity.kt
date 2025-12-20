package com.example.ceviriuyg1

import android.app.Activity
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ceviriuyg1.data.local.FavoriteTranslation
import com.example.ceviriuyg1.presentation.Language
import com.example.ceviriuyg1.presentation.TranslatorViewModel
import com.example.ceviriuyg1.presentation.languages
import com.example.ceviriuyg1.ui.theme.CeviriUyg1Theme
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CeviriUyg1Theme {
                MainScreen()
            }
        }
    }
}

// --- RENK PALETİ VE GRADIENT ---
val BackgroundGradient = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF667EEA), // Açık Mor/Mavi
        Color(0xFF764BA2)  // Koyu Mor
    )
)

val CardBackground = Color(0xFFFFFFFF).copy(alpha = 0.95f)

@Composable
fun MainScreen() {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Translate, contentDescription = "Çeviri") },
                    label = { Text("Çeviri") },
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF764BA2),
                        selectedTextColor = Color(0xFF764BA2),
                        indicatorColor = Color(0xFF764BA2).copy(alpha = 0.1f)
                    )
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Bookmark, contentDescription = "Sözlüğüm") },
                    label = { Text("Sözlüğüm") },
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF764BA2),
                        selectedTextColor = Color(0xFF764BA2),
                        indicatorColor = Color(0xFF764BA2).copy(alpha = 0.1f)
                    )
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundGradient)
                .padding(paddingValues)
        ) {
            when (selectedTab) {
                0 -> TranslatorScreen()
                1 -> DictionaryScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TranslatorScreen(
    viewModel: TranslatorViewModel = viewModel()
) {
    var showSourceLangMenu by remember { mutableStateOf(false) }
    var showTargetLangMenu by remember { mutableStateOf(false) }

    // Animasyon Durumu
    var isSwapped by remember { mutableStateOf(false) }
    val rotationAngle by animateFloatAsState(
        targetValue = if (isSwapped) 180f else 0f,
        animationSpec = tween(durationMillis = 500), label = "RotateAnimation"
    )

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    // --- SESLİ OKUMA (TTS) AYARLARI ---
    var tts: TextToSpeech? by remember { mutableStateOf(null) }

    DisposableEffect(context) {
        val ttsInstance = TextToSpeech(context) { status ->
            if (status != TextToSpeech.SUCCESS) {
                // Hata loglanabilir
            }
        }
        tts = ttsInstance
        onDispose {
            ttsInstance.stop()
            ttsInstance.shutdown()
        }
    }

    // --- SESLİ YAZMA (Speech-to-Text) ---
    val speechRecognizerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            val resultArrayList = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spokenText = resultArrayList?.get(0)
            if (!spokenText.isNullOrEmpty()) {
                viewModel.onSourceTextChange(spokenText)
            }
        }
    }

    // Ekran Yönünü Kontrol Et
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    // --- ORTAK BİLEŞENLER ---

    val LanguageSelectionSection = @Composable {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(50.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.2f)),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LanguageSelectorPill(
                    selectedLang = viewModel.sourceLang,
                    onClick = { showSourceLangMenu = true },
                    isSource = true
                )

                IconButton(
                    onClick = {
                        viewModel.swapLanguages()
                        isSwapped = !isSwapped
                    },
                    modifier = Modifier
                        .background(Color.White, CircleShape)
                        .size(40.dp)
                        .rotate(rotationAngle)
                        .shadow(4.dp, CircleShape)
                ) {
                    Icon(
                        Icons.Default.SwapVert,
                        contentDescription = "Dilleri Değiştir",
                        tint = Color(0xFF764BA2)
                    )
                }

                LanguageSelectorPill(
                    selectedLang = viewModel.targetLang,
                    onClick = { showTargetLangMenu = true },
                    isSource = false
                )
            }
        }
    }

    val InputCardSection = @Composable { modifier: Modifier ->
        Card(
            modifier = modifier.shadow(8.dp, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = languages.find { it.code == viewModel.sourceLang }?.name ?: "Dil Seç",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF764BA2)
                    )

                    Row {
                        // MİKROFON BUTONU
                        IconButton(
                            onClick = {
                                try {
                                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                        val locale = when(viewModel.sourceLang.uppercase()) {
                                            "TR" -> "tr-TR"
                                            "EN" -> "en-US"
                                            "DE" -> "de-DE"
                                            "FR" -> "fr-FR"
                                            else -> "en-US"
                                        }
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, locale)
                                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Şimdi Konuşun...")
                                    }
                                    speechRecognizerLauncher.launch(intent)
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Cihazda ses girişi desteklenmiyor", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = "Konuşarak Yaz",
                                tint = Color(0xFF764BA2)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        if (viewModel.sourceText.isNotEmpty()) {
                            Icon(
                                Icons.Default.Clear,
                                contentDescription = "Temizle",
                                modifier = Modifier
                                    .clickable { viewModel.clearText() }
                                    .size(24.dp),
                                tint = Color.Gray
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                TextField(
                    value = viewModel.sourceText,
                    onValueChange = { viewModel.onSourceTextChange(it) },
                    modifier = Modifier.fillMaxSize(),
                    placeholder = { Text("Metin girin veya konuşun...", color = Color.Gray.copy(alpha = 0.7f)) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    ),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp),
                    singleLine = false,
                    // Yatay modda satır sayısını kısıtlamayalım, scroll çalışsın
                    maxLines = Int.MAX_VALUE,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        autoCorrect = false,
                        keyboardType = KeyboardType.Text
                    )
                )
            }
        }
    }

    val ActionAndResultSection = @Composable {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(
                onClick = { viewModel.translate() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .shadow(10.dp, RoundedCornerShape(16.dp)),
                enabled = !viewModel.isLoading && viewModel.sourceText.isNotBlank(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    disabledContainerColor = Color.White.copy(alpha = 0.5f)
                ),
                contentPadding = PaddingValues()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            if (!viewModel.isLoading && viewModel.sourceText.isNotBlank())
                                Brush.horizontalGradient(listOf(Color(0xFFFF9966), Color(0xFFFF5E62)))
                            else
                                Brush.linearGradient(listOf(Color.Gray, Color.LightGray))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (viewModel.isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text("Şimdi Çevir", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }

            AnimatedVisibility(
                visible = viewModel.showLanguageSuggestion && viewModel.detectedLang != null,
                enter = fadeIn() + slideInVertically()
            ) {
                val detectedLanguage = languages.find { it.code.uppercase() == viewModel.detectedLang!!.uppercase() }
                SuggestionCard(
                    detectedLanguage = detectedLanguage,
                    onReject = { viewModel.dismissLanguageSuggestion() },
                    onAccept = { viewModel.acceptLanguageSuggestion() }
                )
            }

            AnimatedVisibility(visible = viewModel.errorMessage != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = viewModel.errorMessage ?: "",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            // --- SONUÇ KARTI ---
            AnimatedVisibility(
                visible = viewModel.translatedText.isNotEmpty(),
                enter = fadeIn() + slideInVertically(initialOffsetY = { 50 })
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(8.dp, RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F4F8))
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = languages.find { it.code == viewModel.targetLang }?.name ?: "İngilizce",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF764BA2)
                            )

                            Row {
                                IconButton(onClick = {
                                    val locale = when(viewModel.targetLang.uppercase()) {
                                        "TR" -> Locale("tr", "TR")
                                        "EN" -> Locale.ENGLISH
                                        "DE" -> Locale.GERMAN
                                        "FR" -> Locale.FRENCH
                                        else -> Locale.ENGLISH
                                    }
                                    tts?.language = locale
                                    tts?.speak(viewModel.translatedText, TextToSpeech.QUEUE_FLUSH, null, null)
                                }) {
                                    Icon(Icons.Default.VolumeUp, contentDescription = "Seslendir", tint = Color(0xFF764BA2))
                                }

                                IconButton(onClick = {
                                    clipboardManager.setText(AnnotatedString(viewModel.translatedText))
                                    Toast.makeText(context, "Kopyalandı", Toast.LENGTH_SHORT).show()
                                }) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Kopyala", tint = Color(0xFF764BA2))
                                }

                                IconButton(onClick = {
                                    val sendIntent = Intent().apply {
                                        action = Intent.ACTION_SEND
                                        putExtra(Intent.EXTRA_TEXT, viewModel.translatedText)
                                        type = "text/plain"
                                    }
                                    val shareIntent = Intent.createChooser(sendIntent, "Çeviriyi Paylaş")
                                    context.startActivity(shareIntent)
                                }) {
                                    Icon(Icons.Default.Share, contentDescription = "Paylaş", tint = Color(0xFF764BA2))
                                }

                                IconButton(onClick = { viewModel.toggleFavorite() }) {
                                    Icon(
                                        imageVector = if (viewModel.isFavorited) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                        contentDescription = "Favori",
                                        tint = Color(0xFFFF5E62)
                                    )
                                }
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color.LightGray.copy(alpha = 0.5f))

                        Text(
                            text = viewModel.translatedText,
                            fontSize = 20.sp,
                            lineHeight = 28.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF2D3748)
                        )
                    }
                }
            }
        }
    }

    // --- EKRAN YERLEŞİMİ (LAYOUT) ---
    if (isLandscape) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp), // windowInsetsPadding kaldırıldı, scroll halledecek
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "LingoFlow",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                LanguageSelectionSection()
                // GİRİŞ KARTI (Sabit Yükseklik Verildi)
                InputCardSection(
                    Modifier
                        .fillMaxWidth()
                        .height(220.dp) // Klavye açılınca ezilmemesi için sabit yükseklik
                )

                // Klavye açılınca altta boşluk kalsın ki yukarı kaydırabilsin
                Spacer(modifier = Modifier.height(200.dp))
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Spacer(modifier = Modifier.height(40.dp))
                ActionAndResultSection()
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    } else {
        // Dikey Mod
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                text = "LingoFlow",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
            )
            LanguageSelectionSection()
            InputCardSection(Modifier.fillMaxWidth().height(220.dp))
            ActionAndResultSection()
            Spacer(modifier = Modifier.height(80.dp))
        }
    }

    LanguageDropdown(showSourceLangMenu, { showSourceLangMenu = false }) {
        viewModel.onSourceLangChange(it.code)
    }
    LanguageDropdown(showTargetLangMenu, { showTargetLangMenu = false }) {
        viewModel.onTargetLangChange(it.code)
    }
}

// --- YARDIMCI BİLEŞENLER ---

@Composable
fun LanguageSelectorPill(
    selectedLang: String,
    onClick: () -> Unit,
    isSource: Boolean
) {
    val lang = languages.find { it.code == selectedLang }

    Surface(
        onClick = onClick,
        color = Color.Transparent,
        modifier = Modifier
            .clip(RoundedCornerShape(50.dp))
            .width(130.dp)
    ) {
        Row(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalArrangement = if(isSource) Arrangement.Start else Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if(!isSource) Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.White)
            Text(
                text = "${lang?.flag} ${lang?.code}",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            if(isSource) Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.White)
        }
    }
}

@Composable
fun LanguageDropdown(
    expanded: Boolean,
    onDismiss: () -> Unit,
    onSelect: (Language) -> Unit
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        modifier = Modifier.background(Color.White)
    ) {
        languages.forEach { language ->
            DropdownMenuItem(
                text = { Text("${language.flag} ${language.name}", color = Color.Black) },
                onClick = {
                    onSelect(language)
                    onDismiss()
                }
            )
        }
    }
}

@Composable
fun SuggestionCard(
    detectedLanguage: Language?,
    onReject: () -> Unit,
    onAccept: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF4E6)),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFF9966))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Algılanan Dil: ", fontSize = 14.sp, color = Color.Black)
                Text(
                    "${detectedLanguage?.flag} ${detectedLanguage?.name}",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFF5E62)
                )
            }
            Row {
                TextButton(onClick = onReject) { Text("Hayır", color = Color.Gray) }
                TextButton(onClick = onAccept) { Text("Evet, değiştir", color = Color(0xFFFF5E62), fontWeight = FontWeight.Bold) }
            }
        }
    }
}

// --- GÜNCELLENEN SÖZLÜK EKRANI ---
@Composable
fun DictionaryScreen(
    viewModel: TranslatorViewModel = viewModel()
) {
    val favorites by viewModel.favorites.collectAsState()
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Sözlüğüm",
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            modifier = Modifier.padding(vertical = 16.dp)
        )

        if (favorites.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.BookmarkBorder,
                    contentDescription = null,
                    modifier = Modifier.size(100.dp),
                    tint = Color.White.copy(alpha = 0.5f)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Favoriler Boş",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Beğendiğiniz çevirileri kaydedin.",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 16.sp
                )
            }
        } else {
            // YATAY MODDA IZGARA, DİKEY MODDA LİSTE
            if (isLandscape) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2), // Yan yana 2 kart
                    contentPadding = PaddingValues(bottom = 80.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(favorites) { favorite ->
                        FavoriteCard(
                            favorite = favorite,
                            onDelete = { viewModel.removeFavoriteById(favorite.id) }
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(favorites) { favorite ->
                        FavoriteCard(
                            favorite = favorite,
                            onDelete = { viewModel.removeFavoriteById(favorite.id) }
                        )
                    }
                }
            }
        }
    }
}

// --- MODERNİZE EDİLMİŞ FAVORİ KARTI ---
@Composable
fun FavoriteCard(
    favorite: FavoriteTranslation,
    onDelete: () -> Unit
) {
    val sourceLang = languages.find { it.code == favorite.sourceLang }
    val targetLang = languages.find { it.code == favorite.targetLang }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White) // Temiz Beyaz
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // ÜST KISIM: Dil Etiketleri ve Silme Butonu
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Kaynak Dil Etiketi (Mor)
                    LanguageBadge(text = "${sourceLang?.flag} ${sourceLang?.code}", color = Color(0xFF764BA2))

                    Icon(
                        imageVector = Icons.Default.Translate,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(16.dp).padding(horizontal = 4.dp)
                    )

                    // Hedef Dil Etiketi (Turuncu)
                    LanguageBadge(text = "${targetLang?.flag} ${targetLang?.code}", color = Color(0xFFFF5E62))
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Sil",
                        tint = Color.LightGray
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // METİNLER
            Text(
                text = favorite.sourceText,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            HorizontalDivider(
                color = Color.LightGray.copy(alpha = 0.2f),
                thickness = 1.dp,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            Text(
                text = favorite.translatedText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2D3748), // Koyu Gri
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun LanguageBadge(text: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.padding(end = 4.dp)
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}