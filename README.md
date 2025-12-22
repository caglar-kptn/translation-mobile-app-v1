#  LingoFlow - Smart Translation Assistant

![Android](https://img.shields.io/badge/Platform-Android-green) ![Kotlin](https://img.shields.io/badge/Language-Kotlin-purple) ![Architecture](https://img.shields.io/badge/Architecture-MVVM-blue) ![UI](https://img.shields.io/badge/UI-Jetpack_Compose-orange)

**LingoFlow** is a modern, fast, and intelligent translation application built with **Jetpack Compose** and powered by the **DeepL API**. It aims to break language barriers by providing high-accuracy translations, voice input, text-to-speech, and offline capabilities.


## ✨ Key Features

* **🚀 High-Quality Translation:** Leverages DeepL’s AI-powered engine for natural translations.
* **💾 Offline Dictionary (Favorites):** Save important translations locally using **Room Database**.
* **🗣️ Text-to-Speech (TTS):** Listen to translations with accurate pronunciation.
* **🎙️ Voice Input:** Speech-to-text functionality for hands-free translation.
* **🔍 Smart Language Detection:** Automatically detects the source language.
* **🎨 Modern UI:** Built entirely with **Jetpack Compose** following Material 3 guidelines.

## 🛠️ Tech Stack & Architecture

This project is built using **Modern Android Development (MAD)** practices:

* **Language:** [Kotlin](https://kotlinlang.org/)
* **UI Toolkit:** [Jetpack Compose](https://developer.android.com/jetpack/compose)
* **Architecture:** MVVM (Model-View-ViewModel) + Repository Pattern
* **Networking:** Retrofit2 & OkHttp3 & Gson
* **Local Storage:** Room Database
* **Concurrency:** Coroutines & Flow
* **Other:** Android Speech Recognizer, TextToSpeech Engine

## 📂 Project Structure

The application follows a clean, layered architecture:

* **Data Layer:** Handles data operations using `Repository`. It manages both Remote (API) and Local (Room) data sources.
* **Presentation Layer:** `ViewModel` manages the UI state and business logic, ensuring a reactive UI.
* **UI Layer:** Composable functions display data and handle user interactions.

## 🚀 Getting Started

To run this project on your local machine:

1.  **Clone the repository:**
    ```bash
    git clone [https://github.com/caglar-kptn/translation-mobile-app-v1.git](https://github.com/caglar-kptn/translation-mobile-app-v1.git)
    ```

2.  **Open in Android Studio:**
    Open the project using the latest version of Android Studio.

3.  **API Configuration:**
    * This app uses the DeepL API. You will need a valid API key to enable translation features.
    * *Note: Add your API key to `local.properties` or your environment variables.*

4.  **Build & Run:**
    Sync Gradle and run the app on an emulator or physical device.



## 📞 Contact

**Developer:** Bayram Çağlar Kaptan
**Email:** caglarkaptan38@gmail.com


