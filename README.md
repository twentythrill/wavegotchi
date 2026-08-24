<div align="center">

<img src="app/src/main/res/drawable-nodpi/wavegotchi_logo.png" alt="Wavegotchi Logo" width="128" height="128" />

# Wavegotchi

**Retro-Styled Passive Wi-Fi Companion & Kaomoji Virtual Pet for Rabbit R1 & Android Devices**

[![License: Apache 2.0](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android_10.0+-green.svg)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin_2.0-purple.svg)](https://kotlinlang.org)
[![Target SDK](https://img.shields.io/badge/Target_SDK-35_(Android_15)-orange.svg)](https://developer.android.com/about/versions/15)

---

### 📷 Live Hardware Preview

<img src="wavegotchi_demo.jpg" alt="Wavegotchi Running on Rabbit R1" width="480" style="border-radius: 12px; box-shadow: 0 4px 12px rgba(0,0,0,0.15);" />

</div>

> [!CAUTION]
> **IMPORTANT DISCLAIMER**
> In order to install and run Wavegotchi on a Rabbit R1, your device **must be rooted** and running an Android custom ROM.
> 
> The author does **NOT** recommend rooting your Rabbit R1 device and assumes **NO responsibility or liability** for any broken, bricked, or non-functional devices, data loss, or voided warranties.

---

## 📖 Overview & Core Features

**Wavegotchi** is a retro-styled Wi-Fi companion and virtual pet application engineered for compact Android hardware, including the **Rabbit R1**.

Heavily inspired by the **[pwnagotchi](https://github.com/evilsocket/pwnagotchi)** project, Wavegotchi was created as a completely harmless, passive companion version for the Rabbit R1. Instead of capturing handshakes or interacting with network traffic, Wavegotchi lives peacefully on your device screen, periodically listening for ambient Wi-Fi network names (802.11 beacon frames), cataloging newly discovered SSIDs into an on-device SQLite database, and reacting to ambient Wi-Fi density through dynamic pixel kaomoji faces and mood states.

### 🌟 Key Highlights

- 📡 **Passive Wi-Fi Discovery**: Periodically scans for ambient Wi-Fi beacon frames via native Android `WifiManager` broadcast receivers without requiring active connection to networks.
- 💾 **Isolated Local Storage**: Automatically saves unique SSIDs, discovery timestamps, and historical scan records in a local SQLite database powered by AndroidX Room.
- 🎭 **Dynamic Kaomoji Moods**: Features 15+ animated emotional states reflecting Wi-Fi availability (scanning animations, happy when encountering fresh networks, sad or sleeping during quiet dry streaks).
- 📊 **Real-Time Discovery Counters**: Displays live daily (`Today`) and all-time cumulative (`Total`) unique SSID counters.
- 📱 **Double-Tap Navigation**: Seamlessly toggle between the animated pet screen and the scrollable timestamped list of captured SSIDs with a double tap.
- 💡 **Always-On Ambient Mode**: Integrated screen wake lock keeps the companion display visible for continuous desktop or mobile monitoring.
- 🔒 **100% Offline & Private**: Zero cloud dependencies, zero external network requests, zero telemetry, and zero tracking.

---

## 🎭 Kaomoji Mood State Matrix

Wavegotchi updates its personality and status based on environmental signals and network scan results:

| Mood State | Kaomoji Face | Status & Behavior Trigger |
| :--- | :---: | :--- |
| **Awakening** | `(≖‿‿≖)` | Initial boot sequence and startup (first 3 seconds). |
| **Normal / Awake** | `(◕‿‿◕)` | Standard resting state, watching for 802.11 signals. |
| **Scanning** | `( ⚆⚆)` ↔ `(☉☉ )` | Active Wi-Fi scan cycle (animated eye movement). |
| **Observing** | `( ◕‿◕)` ↔ `(◕‿◕ )` | Scan completed with no new unique SSIDs found. |
| **Saving / Smart** | `(✜‿‿✜)` | Successfully cataloged new unique SSIDs. |
| **Happy** | `(•‿‿•)` | 3 to 5 new SSIDs discovered in a single scan cycle. |
| **Motivated** | `(☼‿‿☼)` | Dense signal field detected (>5 new SSIDs found). |
| **Excited** | `(ᵔ◡◡ᵔ)` | Milestone celebration (every 100 total cumulative SSIDs). |
| **Friendly** | `(♥‿‿♥)` | Random ambient burst of affection during active periods. |
| **Grateful** | `(^‿‿^)` | Opening the saved SSID history list. |
| **Bored** | `(-__-)` | 3 consecutive scans with no new networks. |
| **Demotivated** | `(≖__≖)` | 5 consecutive scans with no new networks. |
| **Sad** | `(╥☁╥ )` | 10 consecutive scans with no new networks. |
| **Lonely** | `(ب__ب)` | 15 consecutive scans with no new networks. |
| **Sleeping** | `(⇀‿‿↼)` | 20+ consecutive scans with no new networks. |
| **Broken** | `(☓‿‿☓)` | Wi-Fi hardware is toggled off. |
| **Debugging** | `(#__#)` | Missing permissions or Location services disabled. |

---

## 🎮 Navigation & Gestures

Designed for simple, single-handed touch interaction:

| Gesture | Screen | Action |
| :--- | :--- | :--- |
| **Double Tap** | Main Companion Screen | Opens the **Saved SSIDs History List** showing chronological timestamps. |
| **Double Tap** | Saved SSIDs List | Returns to the **Main Companion Face**. |

---

## 🛠️ Tech Stack & Requirements

- **Language**: Kotlin 2.0.21
- **UI Framework**: Jetpack Compose (BOM 2024.12.01) + Material 3
- **Architecture**: Single-Activity, ViewModel, Kotlin Coroutines, StateFlow, Repository Pattern
- **Local Persistence**: AndroidX Room 2.6.1 (SQLite) with unique SSID indexing
- **Minimum SDK**: API 29 (Android 10.0)
- **Target SDK**: API 35 (Android 15)
- **Target Hardware**: Rooted Rabbit R1 or any compatible Android device / emulator

---

## 📁 Project Structure

```text
wavegotchi/
├── wavegotchi_demo.jpg                   # Hardware Preview Photo
├── app/
│   ├── src/main/
│   │   ├── java/com/wavegotchi/app/
│   │   │   ├── MainActivity.kt           # System bars & permission lifecycle coordinator
│   │   │   ├── WavegotchiViewModel.kt    # Scan scheduler, mood state machine & database flow
│   │   │   ├── data/
│   │   │   │   ├── WavegotchiDatabase.kt # Room database definition
│   │   │   │   ├── WavegotchiRepository.kt # Unique SSID insertion & query repository
│   │   │   │   ├── WifiScanDao.kt        # SQLite Data Access Object queries
│   │   │   │   └── WifiScanRecord.kt     # Room entity definition with unique index
│   │   │   ├── scan/
│   │   │   │   ├── PermissionState.kt    # Android runtime permissions handler
│   │   │   │   └── WifiScanner.kt        # WifiManager scan receiver & coroutine adapter
│   │   │   └── ui/
│   │   │       ├── ScreenWakeLock.kt     # Compose KeepScreenOn wake lock helper
│   │   │       ├── WavegotchiApp.kt      # Main Compose UI & list screens
│   │   │       ├── WavegotchiFace.kt     # Kaomoji definitions & face data classes
│   │   │       └── WavegotchiUiState.kt  # Immutable UI state holder
│   │   ├── res/
│   │   │   ├── drawable-nodpi/
│   │   │   │   └── wavegotchi_logo.png   # Pixel art app icon
│   │   │   ├── font/
│   │   │   │   └── better_vcr_25_09.ttf  # Retro bitmap pixel font
│   │   │   └── values/
│   │   │       ├── strings.xml           # App labels
│   │   │       └── themes.xml            # Pure black AMOLED theme
│   │   └── AndroidManifest.xml
│   ├── proguard-rules.pro
│   └── build.gradle.kts
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew
├── .gitignore
├── LICENSE                               # Apache License 2.0
└── README.md                             # Repository Documentation
```

---

## 🚀 Building & Installation

### Prerequisites
- JDK 17 or higher
- Android SDK with API Level 35 and Build Tools installed
- Rooted Rabbit R1 (or Android device) with ADB debugging enabled

### 1. Clone the Repository
```bash
git clone https://github.com/twentythrill/wavegotchi.git
cd wavegotchi
```

### 2. Build Debug APK
```bash
./gradlew assembleDebug
```
*The compiled APK will be output to: `app/build/outputs/apk/debug/app-debug.apk`*

### 3. Install on Device via ADB
Connect your device via USB with ADB enabled:
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

---

## 📜 License & Attributions

- **Inspiration**: Heavily inspired by the **[pwnagotchi](https://github.com/evilsocket/pwnagotchi)** project by evilsocket — created as a harmless, passive virtual pet companion for the Rabbit R1.
- **Source Code**: Released under the **[Apache License 2.0](LICENSE)**.
- **Typography**: Uses the **[Better VCR](https://www.dafont.com/better-vcr.font)** font by **artdzyk** (Siroutyugist), featuring Kanji characters adapted from PAWFONT by Yasuaki Ohno. Categorized under Public Domain / SIL Open Font License / GPL (Free for personal and commercial use).
- **Artwork & Logo**: Custom pixel art created specifically for Wavegotchi.
- **Dependencies**: Built with official Google `androidx`, `compose`, and `jetbrains` components under Apache 2.0.

> [!IMPORTANT]
> **Trademark Disclaimer**: *Rabbit R1 and Rabbit are trademarks of Rabbit Inc. Wavegotchi is an independent open-source software project developed by the community and is not affiliated with, endorsed by, or sponsored by Rabbit Inc.*
