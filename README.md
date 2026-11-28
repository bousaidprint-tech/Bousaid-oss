# BOUSAID OS 0.1 Alpha

**Premium Islamic Smartphone Operating System Prototype**

Phase 1 — Working interface prototype built on Android (Kotlin + Jetpack Compose).

---

## Vision

BOUSAID OS is a professional smartphone operating system concept based on the Android Open Source Project (AOSP), featuring a modern interface and built-in Islamic modules.

**Brand:** BOUSAID  
**OS:** BOUSAID OS  
**Version:** 0.1.0-alpha  
**Design philosophy:** Premium · Modern · Secure · Elegant · Islamic  

**Visual identity:** Deep emerald green, black, white and subtle gold accents.

---

## Phase 1 Scope (Current Deliverable)

This repository contains a **functional Android application prototype** that demonstrates the BOUSAID OS interface and architecture. It is **not** a full custom ROM yet (that is Phase 4).

### Implemented screens

| Screen | Status | Description |
|--------|--------|-------------|
| Home | Complete | Greeting, next prayer highlight, quick access tiles, today's prayer summary, Islamic tools |
| Prayer Times | Complete | Full day schedule, adhan toggle, calculation method placeholder, Qibla placeholder |
| Quran | Complete | Surah list with Arabic names, search, bookmarks/recitation chips (UI) |
| Islamic Protection Mode | Complete | User-controlled toggles, disclaimer, configurable categories, transparent architecture notes |
| Settings | Complete | Dark/light theme, language selection (EN/AR/FR), about, roadmap |

### Architecture

- **Language:** Kotlin
- **UI:** Jetpack Compose + Material 3
- **Navigation:** Navigation Compose
- **Modular packages:** `ui/`, `data/`, `domain/`, `service/` (ready for Phase 2+)
- **Local storage ready:** DataStore dependency included
- **Location ready:** Play Services Location dependency included (used from Phase 2)

---

## Requirements

- Android Studio Ladybug (2024.2.1) or newer (or equivalent)
- JDK 17
- Android SDK 35
- Minimum device/emulator: API 26 (Android 8.0)
- Recommended: Pixel emulator or physical device with API 30+

---

## Build & Run Instructions

1. **Clone or copy** this project folder to your machine.

2. Open **Android Studio** → **Open** → select the `BOUSAID-OS` directory (the one containing `settings.gradle.kts`).

3. Let Gradle sync. If prompted, accept SDK licenses and install missing components.

4. Create or start an emulator (API 30+ recommended) **or** connect a physical device with USB debugging enabled.

5. Click **Run** (green triangle) or press `Shift+F10`.

6. The BOUSAID OS prototype will launch with the Home screen.

### Command-line build (optional)

```bash
cd BOUSAID-OS
./gradlew assembleDebug          # produces app/build/outputs/apk/debug/
./gradlew installDebug           # installs on connected device/emulator
```

> Note: On first clone you may need to generate the Gradle wrapper:
> `gradle wrapper --gradle-version 8.9`

---

## Project Structure

```
BOUSAID-OS/
├── app/
│   ├── src/main/
│   │   ├── java/com/bousaid/os/
│   │   │   ├── MainActivity.kt
│   │   │   ├── BousaidApplication.kt
│   │   │   ├── data/Models.kt
│   │   │   ├── ui/
│   │   │   │   ├── theme/          # Colors, Typography, Theme
│   │   │   │   ├── components/     # Reusable UI components
│   │   │   │   ├── home/
│   │   │   │   ├── prayer/
│   │   │   │   ├── quran/
│   │   │   │   ├── protection/
│   │   │   │   └── settings/
│   │   │   ├── domain/             # Ready for use-cases
│   │   │   └── service/            # Ready for system services
│   │   ├── res/
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── README.md
```

---

## Islamic Protection Mode — Design Principles

- **User-controlled only.** No hidden blocking.
- **Transparent.** Clear explanation of what each toggle does.
- **No surveillance.** No monitoring of private messages, no collection of personal data by the OS for this feature.
- **Configurable categories.** Users decide rules. Islamic rulings can differ; the system does not claim to automatically identify or prohibit everything considered ḥarām.
- **Local-first.** Usage reports (when enabled) stay on device.

Real enforcement (Phase 3) will use only supported Android APIs under explicit user consent.

---

## Development Roadmap

| Phase | Goal | Status |
|-------|------|--------|
| **1** | Working interface prototype (this repo) | **Delivered** |
| **2** | Islamic applications, live prayer calculation (GPS + methods), Adhan service, Qibla, full Quran + audio, Azkar, Hijri calendar | Planned |
| **3** | Configurable content protection & app restrictions using supported Android APIs | Planned |
| **4** | Custom Android ROM based on a supported device + compatible AOSP source | Planned |
| **5** | Performance, battery, security, stability and hardware compatibility testing | Planned |

---

## Important Notes

- Prayer times currently use **sample static data**. Live GPS + calculation engines arrive in Phase 2.
- Quran list is a **sample subset**. Full 114 surahs + offline text + audio in Phase 2.
- This is **not** a full operating system ROM. It is a high-fidelity, modular application prototype that prepares the architecture for later system-level work.
- Never claim a feature “works” until it has been implemented and tested on real hardware/emulator.

---

## License

Source code in this repository is provided for the BOUSAID OS project development.  
All rights reserved pending formal license decision by the project owner.

---

**BOUSAID OS** — Premium Islamic Operating System  
Phase 1 Prototype · November 2026
