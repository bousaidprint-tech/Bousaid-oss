# BOUSAID OS (v1.0 Alpha)

**BOUSAID OS** is an Android Home Launcher and Islamic Smartphone Environment built in **Kotlin**, **Jetpack Compose**, **Material 3**, **Room**, and **DataStore**, targeting **Android 10 (API 29) and newer**.

> **Architectural Honesty**: BOUSAID OS is an Android launcher and system-management application—not a replacement Android kernel or firmware ROM. It uses standard Android APIs (`RoleManager.ROLE_HOME`, `NotificationListenerService`, `UsageStatsManager`, `VpnService`, `SensorManager`, and optional user-consented `AccessibilityService`) and never alters protected system security, private messages, or hardware firmware.

## Module & Package Layout

- `app/` — Gradle module, `AndroidManifest.xml`, application entry (`BousaidApplication.kt`, `MainActivity.kt`)
- `core/` — Permission & device compatibility checks, AR/FR/EN RTL locale manager, Hijri calendar math
- `design/` — BOUSAID Material 3 palette, typography, Dark/Light theme, reusable components
- `data/` — Room database (`bousaid_os.db`), DataStore preferences, Islamic & Protection repositories
- `applications/` — `PackageManager` launcher app loader & `NotificationListenerService` bridge
- `islamic/` — Prayer time astronomical engine, Adhan `AlarmManager` scheduler, Qibla sensor compass, Quran reader & audio player, Azkar & learning hub
- `protection/` — **BOUSAID PROTECTION** local DNS `VpnService`, `UsageStatsManager` screen-time monitor, optional `AccessibilityService` app guard, PIN lock
- `home/` — Custom Home Screen, Searchable App Drawer, Companion Daily Lock Dashboard
- `settings/` — Default Launcher selector, Language/RTL, Theme, Device Compatibility screen
- `features/onboarding/` — Guided first-launch configuration wizard

## Building an Installable APK

1. Open this `android-project/` directory in **Android Studio Ladybug (2024.2+)** or newer with **JDK 17**.
2. Let Gradle sync (`compileSdk = 35`, `minSdk = 29`).
3. To build a debug APK from Android Studio: **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
4. Or from terminal (with Gradle & Android SDK configured):
   ```bash
   gradle assembleDebug
   # Output: app/build/outputs/apk/debug/app-debug.apk
   ```
5. Or push to GitHub and run the included `.github/workflows/build-apk.yml` workflow to download the compiled `.apk` artifact directly.

## Installing & Activating on Android

1. Transfer `app-debug.apk` to your Android 10+ smartphone and allow **Install unknown apps** for your file manager, or install via USB:
   ```bash
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```
2. Open **BOUSAID OS** and complete the onboarding wizard.
3. Tap **Set BOUSAID OS as Default Home Launcher** (uses `RoleManager.ROLE_HOME` or opens Android Default Home Settings).
4. Grant optional permissions only for the modules you choose to activate (Location for Qibla/Prayer times, Notification Access for the Notifications Hub, Usage Access / Local VPN for BOUSAID PROTECTION).
5. You may return to your original phone launcher anytime from **Settings → Default Home App**.
