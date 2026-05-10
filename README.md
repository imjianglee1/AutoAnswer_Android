<div align="center">

<img src="https://img.shields.io/badge/Python-3776AB?style=for-the-badge&logo=python&logoColor=white" alt="Python Origin"/>
<img src="https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin"/>
<img src="https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android"/>
<img src="https://img.shields.io/badge/DeepSeek-000000?style=for-the-badge&logo=openai&logoColor=white" alt="DeepSeek AI"/>

# <img src="https://raw.githubusercontent.com/devicons/devicon/master/icons/python/python-original.svg" width="40" height="40"/> AutoAnswer Android

### *AI-Powered Screen Capture Assistant — From Python Desktop to Android Native*

[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![API](https://img.shields.io/badge/API-34%2B-brightgreen.svg)](https://android-arsenal.com/api?level=34)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.9.20-orange.svg)](https://kotlinlang.org/)
[![Gradle](https://img.shields.io/badge/Gradle-8.2-blueviolet.svg)](https://gradle.org/)

</div>

---

## <img src="https://raw.githubusercontent.com/devicons/devicon/master/icons/python/python-original.svg" width="24" height="24"/> Origin Story

> This project is the **Android native reincarnation** of the original Python-based `AutoAnswer` desktop application.
>
> | Original (Python) | This Project (Android) |
> |:---|:---|
> | `PyQt5` GUI | `Material Design 3` Native UI |
> | `mss` screen capture | `MediaProjection` API |
> | `RapidOCR` (ONNX) | `Google ML Kit` Text Recognition |
> | `keyboard` hotkeys | `Floating Overlay` + `Notification` controls |
> | `openai` Python SDK | `Retrofit2` + `OkHttp3` |

---

## <img src="https://raw.githubusercontent.com/devicons/devicon/master/icons/python/python-original.svg" width="24" height="24"/> Architecture

```mermaid
graph TB
    subgraph "Presentation Layer"
        A[MainActivity]
        B[RegionSelectorActivity]
        C[SettingsActivity]
        D[FloatingOverlayService]
    end

    subgraph "Service Layer"
        E[CaptureService]
        F[FloatingOverlayService]
    end

    subgraph "Domain Layer"
        G[OCREngine]
        H[DeepSeekSolver]
        I[ConfigRepository]
    end

    subgraph "Data Layer"
        J[DeepSeekApi<br/>Retrofit2]
        K[ML Kit OCR]
        L[SharedPreferences]
    end

    A --> E
    A --> D
    E --> G
    E --> H
    G --> K
    H --> J
    I --> L
    B --> I
    C --> I
```

---

## <img src="https://raw.githubusercontent.com/devicons/devicon/master/icons/python/python-original.svg" width="24" height="24"/> Core Features

| Feature | Implementation | Status |
|:---|:---|:---:|
| **Screen Capture** | `MediaProjection` + `ImageReader` | ✅ |
| **OCR Recognition** | Google ML Kit Chinese Text Recognition | ✅ |
| **AI Solving** | DeepSeek API (`deepseek-chat`) | ✅ |
| **Floating Overlay** | `SYSTEM_ALERT_WINDOW` draggable window | ✅ |
| **Region Selection** | Full-screen touch selection activity | ✅ |
| **Local Knowledge Base** | In-memory regex matching | ✅ |
| **Retry Mechanism** | Exponential backoff (3 retries) | ✅ |
| **Configuration** | `SharedPreferences` + Gson | ✅ |

---

## <img src="https://raw.githubusercontent.com/devicons/devicon/master/icons/python/python-original.svg" width="24" height="24"/> Tech Stack

### Languages & Frameworks
```yaml
Language: Kotlin 1.9.20
Build Tool: Gradle 8.2 (Kotlin DSL)
Min SDK: 26 (Android 8.0)
Target SDK: 34 (Android 14)
Compile SDK: 34
```

### Key Dependencies
```kotlin
// UI
implementation("androidx.appcompat:appcompat:1.6.1")
implementation("com.google.android.material:material:1.11.0")
implementation("androidx.constraintlayout:constraintlayout:2.1.4")

// OCR
implementation("com.google.mlkit:text-recognition-chinese:16.0.0")

// Networking
implementation("com.squareup.retrofit2:retrofit:2.9.0")
implementation("com.squareup.retrofit2:converter-gson:2.9.0")
implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

// Coroutines
implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")

// Serialization
implementation("com.google.code.gson:gson:2.10.1")
```

---

## <img src="https://raw.githubusercontent.com/devicons/devicon/master/icons/python/python-original.svg" width="24" height="24"/> Module Mapping

| Python Original | Android Kotlin | File |
|:---|:---|:---|
| `main.py` | `MainActivity.kt` + `CaptureService.kt` | [MainActivity.kt](app/src/main/java/com/autoanswer/app/MainActivity.kt) |
| `ocr_engine.py` | `OCREngine.kt` | [OCREngine.kt](app/src/main/java/com/autoanswer/app/ocr/OCREngine.kt) |
| `ai_solver.py` | `DeepSeekSolver.kt` | [DeepSeekSolver.kt](app/src/main/java/com/autoanswer/app/ai/DeepSeekSolver.kt) |
| `overlay.py` | `FloatingOverlayService.kt` | [FloatingOverlayService.kt](app/src/main/java/com/autoanswer/app/service/FloatingOverlayService.kt) |
| `region_selector.py` | `RegionSelectorActivity.kt` | [RegionSelectorActivity.kt](app/src/main/java/com/autoanswer/app/RegionSelectorActivity.kt) |
| `config.py` | `ConfigRepository.kt` | [ConfigRepository.kt](app/src/main/java/com/autoanswer/app/data/repository/ConfigRepository.kt) |

---

## <img src="https://raw.githubusercontent.com/devicons/devicon/master/icons/python/python-original.svg" width="24" height="24"/> Quick Start

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or later
- JDK 17+
- Android SDK 34
- DeepSeek API Key ([Get one here](https://platform.deepseek.com/))

### Build
```bash
# Clone the repository
git clone https://github.com/imjia/AutoAnser_android.git
cd AutoAnser_android

# Build debug APK
./gradlew assembleDebug
```

### Configuration
1. Launch the app
2. Tap **Settings**
3. Enter your `DeepSeek API Key`
4. Configure scan interval (default: 1.0s)
5. Return and tap **Select Region** to define capture area
6. Tap **Start Capture** to begin

---

## <img src="https://raw.githubusercontent.com/devicons/devicon/master/icons/python/python-original.svg" width="24" height="24"/> Permissions

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE_MEDIA_PROJECTION" />
<uses-permission android:name="android.permission.SYSTEM_ALERT_WINDOW" />
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
```

---

## <img src="https://raw.githubusercontent.com/devicons/devicon/master/icons/python/python-original.svg" width="24" height="24"/> Screenshots

<div align="center">

| Main Interface | Settings | Region Selector | Floating Overlay |
|:---:|:---:|:---:|:---:|
| *MainActivity* | *SettingsActivity* | *RegionSelectorActivity* | *FloatingOverlayService* |

</div>

---

## <img src="https://raw.githubusercontent.com/devicons/devicon/master/icons/python/python-original.svg" width="24" height="24"/> Roadmap

- [ ] Add support for multiple AI providers (OpenAI, Claude, Gemini)
- [ ] Implement offline OCR with Tesseract
- [ ] Add question history and analytics
- [ ] Support for image-based questions (VLM)
- [ ] Accessibility service integration for automatic trigger

---

## <img src="https://raw.githubusercontent.com/devicons/devicon/master/icons/python/python-original.svg" width="24" height="24"/> License

```
MIT License

Copyright (c) 2024 AutoAnswer Project

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT.
```

---

<div align="center">

### <img src="https://raw.githubusercontent.com/devicons/devicon/master/icons/python/python-original.svg" width="20" height="20"/> Powered by DeepSeek AI | Inspired by Python AutoAnswer

[![Stars](https://img.shields.io/github/stars/imjia/AutoAnser_android?style=social)](https://github.com/imjia/AutoAnser_android)
[![Forks](https://img.shields.io/github/forks/imjia/AutoAnser_android?style=social)](https://github.com/imjia/AutoAnser_android)

</div>
