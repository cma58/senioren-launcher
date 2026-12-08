# 📱 Senioren Launcher 🛡️ (v0.8.8)

[![Open Source Love](https://badges.frapsoft.com/os/v1/open-source.svg?v=103)](https://github.com/cma58/senioren-launcher)
[![License: GPL-3.0](https://img.shields.io/badge/License-GPL%20v3-blue.svg)](LICENSE)
[![Privacy](https://img.shields.io/badge/Privacy-policy-blue.svg)](PRIVACY.md)
[![Android 8+](https://img.shields.io/badge/Android-8%2B-green.svg)](https://developer.android.com)

**The honest, open-source Android launcher for our elders. Created to make technology accessible, safe, and human again.**

Originally developed for digital inclusion in Ghent.

## Development status

Amine Chtaiti (cma58) restarted development from version 0.8.8 on 8 December 2026. Phase 0 work is tracked on `develop/restart-20261208`. The debug build, six JVM regression tests and lint passed locally and in GitHub Actions. Device tests on the Galaxy Z Fold7 and Galaxy A51 are still pending. [Draft PR #4](https://github.com/cma58/senioren-launcher/pull/4) · [Verified CI run](https://github.com/cma58/senioren-launcher/actions/runs/47959706267)

[Roadmap](docs/DEVELOPMENT_ROADMAP.md) · [Project status](docs/PROJECT_STATUS.md) · [Bug register](docs/BUG_REGISTER.md) · [Security audit](docs/SECURITY_AUDIT.md) · [Test results](docs/TEST_RESULTS.md) · [Changelog](CHANGELOG.md) · [Handover](docs/HANDOVER.md)

---

## 🔗 The Ecosystem: How it works
The **Senioren Launcher** is part of a 2-app ecosystem designed for maximum safety and peace of mind.

1.  **Senioren Launcher** (this app): Installed on the **senior's phone**. It provides a simple, safe interface and accepts standard SMS commands from configured SOS contacts.
2.  **[Senioren Beheerder](https://github.com/cma58/SeniorenBeheerder)**: Installed on the **caregiver's phone**. It acts as a remote dashboard to monitor status, location, and settings via standard SMS commands.

---

## 🌟 Why the Senioren Launcher?
Most smartphones are designed for digital natives. We turn that around. The Senioren Launcher is built following strict UX rules for the elderly:
- **Zero-Learning Curve:** No complicated swipe gestures or hidden menus. Everything is immediately visible.
- **Visual Clarity:** Extra-large touch targets (90dp+), high-contrast themes, and customizable font sizes up to 36sp.
- **Audio-Visual Feedback:** Integrated Text-to-Speech (TTS) for alarms and weather, plus haptic feedback for every interaction.
- **Digital Peace:** Zero unnecessary notifications, ads, or confusing pop-ups. Only the essentials.

---

## ✨ Key Features & Innovations

### 🏠 Intelligent Home Screen
- **Flexible Layouts:** Choose between 1x1 (Massive), 2x3 (Large), or 3x4 (Compact) grids.
- **Smart Status Badges:** Visual feedback for missed calls and unread messages.
- **Night Lamp Mode:** Long-press the alarm screen to transform the display into a soft orange night light.
- **PIN-Protected Settings:** The management menu is locked to prevent accidental configuration changes.

### 🆘 Emergency & Active Safety
- **One-Tap SOS:** A large, prominent button triggers a countdown before attempting to call the first configured SOS contact and texting SOS contacts. The text includes the location when available.
- **Fall Detection:** Automatically detects heavy impacts using device sensors and notifies family members immediately.
- **Intercom Mode:** During an SOS call, the speakerphone is automatically forced on, allowing communication without holding the phone.
- **Battery status:** Caregivers can request the current charge by SMS. Automatic low-battery alerts are still incomplete.

### 💊 Health & Activity Suite
- **Visual Medication Reminders:** Alarms show actual photos of the medication (e.g., "the blue pill") to prevent errors.
- **Caregiver Medication Alerts:** A missed dose may trigger an SMS to SOS contacts. The open alarm screen checks after five minutes. The background escalation checks after an hour.
- **Integrated Step Counter:** Tracks daily movement directly on the home screen without requiring a wearable device.
- **Stock Tracking:** Automatically logs usage and counts pills to ensure refills are ordered on time.

### 🌤️ Hyper-Local Weather & Safety Advice
- **Safety Traffic Light:** Color codes (Green/Orange/Red) indicate whether it's safe to go outside based on weather extremes.
- **Personalized Tips:** Contextual advice for clothing ("wear a scarf"), garden care, window safety, and UV protection.
- **Day-Part Forecast:** A simplified view of conditions for Morning, Afternoon, Evening, and Night.

---

## 🎮 Remote Management (via SMS Commands)
Caregivers can manage the phone from anywhere, even without an internet connection:
- **Remote Message Overlay:** Send urgent text messages that take over the full screen and read themselves out loud to the senior.
- **Find My Phone:** Trigger a "Loud Alarm" to find a lost device, even if it is set to silent.
- **Real-Time Location:** Request instant GPS coordinates using the `#WAAR` command.
- **System Status Reports:** Receive detailed reports on battery levels, signal strength, and silent mode status.

---

## 🛡️ Privacy & Permissions
Remote commands and SOS alerts use standard SMS through the mobile carrier. Weather requests send coordinates or a place name to Open-Meteo. The privacy policy covers other network connections and Android backups.
- **SMS:** To receive remote commands and send emergency alerts.
- **Location:** To find the senior in case of emergency or wandering.
- **Phone:** To call SOS contacts directly during an emergency.
- **Camera:** To take photos of medication for visual reminders.
- **Physical Activity:** For the built-in step counter.

---

## 🛠️ Technical Details
- **UI Framework:** Fully built with **Jetpack Compose** for a modern and fluid experience.
- **Local Storage:** Uses **Room Database** for offline storage of contacts, medication, and logs.
- **Background tasks:** Uses foreground services and Android alarms. Availability depends on device settings and permissions.
- **Architecture:** Follows **MVVM (Model-View-ViewModel)** patterns for clean and maintainable code.

---

## Build and test

Use the repository’s Gradle wrapper with JDK 21 (JetBrains for the Gradle daemon), Android SDK 36 and Build Tools 36.0.0. Run this command from the repository root.

```bash
./gradlew --continue :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk` and is also available as the `senioren-launcher-debug` artifact in GitHub Actions. The current Launcher test APK uses `com.seniorenlauncher.debug`. It can be installed alongside the historical app. Select the Launcher that should hold the Android SMS role for each test. See the [ecosystem test procedure](docs/INTEGRATION_TESTS.md). [CI artifacts](https://github.com/cma58/senioren-launcher/pull/4/checks)

## 📸 Screenshots & Visual Guide

<p align="center">
  <img src="screenshots/screenshot_homescreenshot_home.jpeg" width="250" alt="Home screen">
  <img src="screenshots/screenshot_weather.jpeg" width="250" alt="Weather advice">
  <img src="screenshots/screenshot_medication.jpeg" width="250" alt="Medication screen">
</p>
<p align="center">
  <img src="screenshots/screenshot_phone.jpeg" width="250" alt="Phone screen">
  <img src="screenshots/screenshot_sos.jpeg" width="250" alt="SOS screen">
  <img src="screenshots/screenshot_remote_support..jpeg" width="250" alt="Remote support">
</p>

---

## 🇳🇱 Nederlandse Versie
Zie de **[README_NL.md](README_NL.md)** voor de Nederlandstalige versie.

## ❤️ Support & Future
Senior Launcher is and will always remain free and open-source. Digital inclusion for seniors is a right, not a luxury.

[![Donate via PayPal](https://img.shields.io/badge/Donate-PayPal-blue.svg?style=for-the-badge&logo=paypal)](https://www.paypal.com/donate/?business=amine.chtaiti@gmail.com&no_recurring=0&currency_code=EUR)

---
*Created with love to connect generations and provide peace of mind.*
