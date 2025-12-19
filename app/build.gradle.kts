import java.util.Properties
import java.io.FileInputStream

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("com.google.devtools.ksp") version "2.0.21-1.0.25"
}

// --- PROPERTIES OKUMA KISMI (Buraya dokunmuyoruz, çalışıyor) ---
val localProperties = Properties()
val localPropertiesFile = rootProject.file("local.properties")
if (localPropertiesFile.exists()) {
    localProperties.load(FileInputStream(localPropertiesFile))
}
// -------------------------------------------------------------

android {
    namespace = "com.example.ceviriuyg1"
    compileSdk = 35 // ÖNEMLİ: 36 hata veriyordu, 35 yaptık (Kararlı Sürüm)

    defaultConfig {
        applicationId = "com.example.ceviriuyg1"
        minSdk = 26
        targetSdk = 35 // ÖNEMLİ: Burası da 35 olmalı
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // API Key okuma
        val deepLApiKey = localProperties.getProperty("DEEPL_API_KEY") ?: ""
        buildConfigField("String", "DEEPL_API_KEY", "\"$deepLApiKey\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    kotlinOptions {
        jvmTarget = "11"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    // --- 1. SENİN EKLEDİĞİN KÜTÜPHANELER (Aynen Korundu) ---

    // Material Icons Extended (SwapVert ikonu için)
    implementation("androidx.compose.material:material-icons-extended:1.7.5")

    // Retrofit
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // ViewModel & Runtime
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.7.0")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

    // --- 2. DÜZELTİLEN ANDROID X KÜTÜPHANELERİ ---
    // Hata veren 'libs.x' referanslarını elle stabil sürümlere çektik.

    // Core KTX (Hata veren sürüm yerine 1.15.0)
    implementation("androidx.core:core-ktx:1.15.0")

    // Lifecycle Runtime KTX
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")

    // Activity Compose (Hata veren sürüm yerine 1.9.3)
    implementation("androidx.activity:activity-compose:1.9.3")

    // Compose BOM (Versiyonları yöneten yapı - Kararlı 2024.04.01 sürümü)
    implementation(platform("androidx.compose:compose-bom:2024.04.01"))

    // Compose UI Bileşenleri (Versiyonları BOM'dan alırlar)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    // --- 3. TEST KÜTÜPHANELERİ ---
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.04.01"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}