<div align="center">

<img src="https://img.shields.io/badge/Python-3776AB?style=for-the-badge&logo=python&logoColor=white" alt="Python Origin"/>
<img src="https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin"/>
<img src="https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android"/>
<img src="https://img.shields.io/badge/DeepSeek-000000?style=for-the-badge&logo=openai&logoColor=white" alt="DeepSeek AI"/>

# <img src="https://raw.githubusercontent.com/devicons/devicon/master/icons/python/python-original.svg" width="48" height="48"/> AutoAnswer Android v1.0.0

### *AI-Powered Screen Capture Assistant — Android Native Edition*

[![Release](https://img.shields.io/badge/Release-v1.0.0-blue.svg)](https://github.com/imjia/AutoAnser_android/releases)
[![APK](https://img.shields.io/badge/APK-47.9%20MB-green.svg)](https://github.com/imjia/AutoAnser_android/releases/download/v1.0.0/app-debug.apk)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-26%20(Android%208.0)-brightgreen.svg)](https://developer.android.com/about/versions/oreo)
[![Target SDK](https://img.shields.io/badge/Target%20SDK-34%20(Android%2014)-blue.svg)](https://developer.android.com/about/versions/14)

</div>

---

## <img src="https://raw.githubusercontent.com/devicons/devicon/master/icons/python/python-original.svg" width="24" height="24"/> What's New

> This release marks the **first stable Android native port** of the original Python-based AutoAnswer desktop application, bringing the full AI-powered screen capture and question-solving experience to mobile devices.

---

## <img src="https://raw.githubusercontent.com/devicons/devicon/master/icons/python/python-original.svg" width="24" height="24"/> Release Highlights

### 🎯 Core Capabilities

| Capability | Description | Status |
|:---|:---|:---:|
| **Real-time Screen Capture** | MediaProjection API with configurable scan intervals | ✅ Stable |
| **Chinese OCR** | Google ML Kit Text Recognition (Chinese) | ✅ Stable |
| **AI Question Solving** | DeepSeek API integration with retry logic | ✅ Stable |
| **Floating Answer Overlay** | Draggable SYSTEM_ALERT_WINDOW with auto-dismiss | ✅ Stable |
| **Touch Region Selection** | Full-screen gesture-based area selection | ✅ Stable |
| **Local Knowledge Base** | Regex-based in-memory caching | ✅ Stable |
| **Persistent Configuration** | SharedPreferences with Gson serialization | ✅ Stable |

### 🔧 Technical Stack

```yaml
Build System:
  Gradle: 8.2 (Kotlin DSL)
  Android Gradle Plugin: 8.2.0

Language & Runtime:
  Kotlin: 1.9.20
  JVM Target: 1.8
  Min SDK: 26 (Android 8.0 Oreo)
  Target SDK: 34 (Android 14)
  Compile SDK: 34

Key Libraries:
  UI: Material Design 3 (1.11.0)
  OCR: Google ML Kit Chinese Text Recognition (16.0.0)
  Networking: Retrofit 2.9.0 + OkHttp 4.12.0
  Coroutines: kotlinx-coroutines-android 1.7.3
  Lifecycle: AndroidX Lifecycle 2.7.0
  Serialization: Gson 2.10.1
```

---

## <img src="https://raw.githubusercontent.com/devicons/devicon/master/icons/python/python-original.svg" width="24" height="24"/> Architecture Overview

```
┌─────────────────────────────────────────────────────────────┐
│                    PRESENTATION LAYER                        │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │ MainActivity │  │SettingsActivity│ │RegionSelector│      │
│  └──────┬───────┘  └──────┬───────┘  └──────┬───────┘      │
└─────────┼─────────────────┼─────────────────┼──────────────┘
          │                 │                 │
          ▼                 ▼                 ▼
┌─────────────────────────────────────────────────────────────┐
│                     SERVICE LAYER                            │
│  ┌──────────────────────┐  ┌──────────────────────────────┐ │
│  │   CaptureService     │  │  FloatingOverlayService      │ │
│  │  (MediaProjection)   │  │  (SYSTEM_ALERT_WINDOW)       │ │
│  └──────────┬───────────┘  └──────────────┬───────────────┘ │
└─────────────┼─────────────────────────────┼─────────────────┘
              │                             │
              ▼                             ▼
┌─────────────────────────────────────────────────────────────┐
│                     DOMAIN LAYER                             │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │  OCREngine   │  │DeepSeekSolver│  │ConfigRepository│     │
│  │  (ML Kit)    │  │  (DeepSeek)  │  │(SharedPrefs) │      │
│  └──────────────┘  └──────────────┘  └──────────────┘      │
└─────────────────────────────────────────────────────────────┘
```

---

## <img src="https://raw.githubusercontent.com/devicons/devicon/master/icons/python/python-original.svg" width="24" height="24"/> Installation

### Prerequisites
- Android 8.0 (API 26) or higher
- DeepSeek API Key ([platform.deepseek.com](https://platform.deepseek.com/))
- `SYSTEM_ALERT_WINDOW` permission (granted on first launch)
- Screen capture permission (granted per-session)

### Download

| Asset | Size | SHA-256 |
|:---|:---|:---|
| `app-debug.apk` | 47.9 MB | *(see release assets)* |
| `sorcecode.7z` | 70 KB | *(see release assets)* |

### Install
```bash
# Via ADB
adb install app-debug.apk

# Or manually transfer to device and install
```

---

## <img src="https://raw.githubusercontent.com/devicons/devicon/master/icons/python/python-original.svg" width="24" height="24"/> Quick Start Guide

### 1. Initial Setup
```
Launch App → Settings → Enter DeepSeek API Key → Save
```

### 2. Configure Capture Region
```
Main Screen → Select Region → Drag to define area → Release to confirm
```

### 3. Start Recognition
```
Main Screen → Start Capture → Grant Screen Capture permission
```

### 4. View Results
```
Floating overlay appears automatically with:
├── Answer Letter (A/B/C/D)
├── Brief Explanation
└── Source Indicator (DeepSeek / Local Cache)
```

---

## <img src="https://raw.githubusercontent.com/devicons/devicon/master/icons/python/python-original.svg" width="24" height="24"/> Feature Comparison

### Python Desktop vs Android Native

| Feature | Python (Original) | Android (This Release) |
|:---|:---|:---|
| **Platform** | Windows/Linux/macOS | Android 8.0+ |
| **GUI Framework** | PyQt5 | Material Design 3 |
| **Screen Capture** | `mss` library | `MediaProjection` API |
| **OCR Engine** | RapidOCR (ONNX Runtime) | Google ML Kit |
| **AI Backend** | DeepSeek API | DeepSeek API |
| **Overlay** | PyQt5 Frameless Window | `SYSTEM_ALERT_WINDOW` Service |
| **Hotkeys** | `keyboard` library | In-app buttons + Notification |
| **Region Select** | Mouse drag overlay | Touch gesture overlay |
| **Config Storage** | JSON file | `SharedPreferences` |
| **Package Size** | ~200 MB (with ONNX) | ~48 MB (ML Kit bundled) |

---

## <img src="https://raw.githubusercontent.com/devicons/devicon/master/icons/python/python-original.svg" width="24" height="24"/> Changelog

### v1.0.0 (2024-05-09)

#### Added
- ✅ Initial Android native port from Python codebase
- ✅ MediaProjection-based screen capture service
- ✅ Google ML Kit Chinese text recognition
- ✅ DeepSeek API integration with exponential backoff retry
- ✅ Draggable floating answer overlay
- ✅ Touch-based region selection activity
- ✅ Material Design 3 UI with dark theme
- ✅ Local knowledge base with regex matching
- ✅ Persistent configuration via SharedPreferences
- ✅ Foreground service with notification
- ✅ Gradle 8.2 + Kotlin DSL build configuration

#### Technical Decisions
- **ML Kit over Tesseract**: Better Chinese recognition accuracy, smaller APK size
- **Retrofit over Ktor**: Mature ecosystem, easier debugging with OkHttp interceptor
- **Coroutines over RxJava**: Native Kotlin support, cleaner syntax
- **ViewBinding over Compose**: Stable API, better IDE support

---

## <img src="https://raw.githubusercontent.com/devicons/devicon/master/icons/python/python-original.svg" width="24" height="24"/> Known Limitations

| Limitation | Workaround | Planned Fix |
|:---|:---|:---:|
| Requires manual API key entry | Settings page configuration | 🔜 QR code scan |
| Screen capture permission per session | Re-grant on app restart | 🔜 Accessibility service |
| Floating overlay may be blocked on some OEMs | Enable in system settings | 🔜 Auto-detection prompt |
| No offline AI capability | Internet connection required | 🔜 Local LLM integration |
| Single region per session | Re-select for different apps | 🔜 Multi-region profiles |

---

## <img src="https://raw.githubusercontent.com/devicons/devicon/master/icons/python/python-original.svg" width="24" height="24"/> Contributing

```bash
# Fork and clone
git clone https://github.com/imjia/AutoAnser_android.git

# Create feature branch
git checkout -b feature/amazing-feature

# Commit changes
git commit -m "feat: add amazing feature"

# Push to branch
git push origin feature/amazing-feature

# Open Pull Request
```

---

## <img src="https://raw.githubusercontent.com/devicons/devicon/master/icons/python/python-original.svg" width="24" height="24"/> Acknowledgments

- **Original Python Project**: The desktop AutoAnswer tool that inspired this port
- **DeepSeek**: For providing the powerful `deepseek-chat` API
- **Google ML Kit**: For on-device Chinese OCR capabilities
- **Material Design Team**: For the beautiful design system

---

<div align="center">

### <img src="https://raw.githubusercontent.com/devicons/devicon/master/icons/python/python-original.svg" width="20" height="20"/> Built with passion from Python to Kotlin

[![GitHub Stars](https://img.shields.io/github/stars/imjia/AutoAnser_android?style=social)](https://github.com/imjia/AutoAnser_android)
[![GitHub Forks](https://img.shields.io/github/forks/imjia/AutoAnser_android?style=social)](https://github.com/imjia/AutoAnser_android)
[![GitHub Issues](https://img.shields.io/github/issues/imjia/AutoAnser_android)](https://github.com/imjia/AutoAnser_android/issues)

**[⬇ Download APK](https://github.com/imjia/AutoAnser_android/releases/download/v1.0.0/app-debug.apk)** | **[📖 Documentation](https://github.com/imjia/AutoAnser_android#readme)** | **[🐛 Report Issue](https://github.com/imjia/AutoAnser_android/issues)**

</div>
