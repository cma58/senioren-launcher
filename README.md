# 📱 Senioren Launcher 🛡️ (v1.5.0)

**🌐** **English** · [Русский](README_RU.md) · [Nederlands](README_NL.md) · [Deutsch](README_DE.md) · [Français](README_FR.md) · [Türkçe](README_TR.md) · [العربية](README_AR.md)

[![Open Source Love](https://badges.frapsoft.com/os/v1/open-source.svg?v=103)](https://github.com/cma58/senioren-launcher)
[![License: GPL-3.0](https://img.shields.io/badge/License-GPL%20v3-blue.svg)](LICENSE)
[![Privacy](https://img.shields.io/badge/Privacy-100%25-brightgreen.svg)](PRIVACY_EN.md)
[![Android 8+](https://img.shields.io/badge/Android-8%2B-green.svg)](https://developer.android.com)

**The honest, open-source Android launcher for our elders. Made to make technology accessible, safe and human again.**

100% free and open source: no trackers, no ads, no cloud of our own.

---

## 🔗 Two apps that work together
1. **Senioren Launcher** (this app) goes on the **senior's phone**. It replaces the home screen with a simple, safe one and carries out commands from family members.
2. **[Senioren Launcher Nanny](https://github.com/yhurynovich/senioren-launcher-nanny)** goes on the **caregiver's own phone**. It sends those commands and shows the answers: battery, location, agenda and more.

In the launcher's setup wizard, both buttons (*I AM THE CAREGIVER* / *I AM THE USER*) set up the same launcher on that phone; only the steps differ.

---

## 📥 Installation
- Download the APK from the [latest release](https://github.com/yhurynovich/senioren-launcher-ru/releases/latest) and open it on the phone.
- After that the launcher updates itself from GitHub. On Xiaomi phones Android shows an "Update" screen that has to be tapped once per update.
- The setup wizard asks for the language first, then the privacy consent, then guides through permissions, SOS contacts and the settings PIN.

---

## 🌟 Why the Senioren Launcher?
Most smartphones are made for people who grew up with them. This launcher follows strict rules for older users:
- **Nothing to learn:** no swipe gestures or hidden menus; everything is visible.
- **Clear to see:** very large buttons, high-contrast themes and text sizes up to 36.
- **Sound and touch:** spoken alarms and weather, vibration on every tap.
- **Peace and quiet:** no ads, no unnecessary notifications or pop-ups.

---

## ✨ Main features

### 🏠 Home screen
- **Grids of 1×1, 2×3 or 3×4 tiles.** The number of rows follows the free screen height and the text size, so tiles are never cut off; extra tiles go to swipeable pages.
- **Moving tiles without dragging:** long-press a tile and use the big **"◀ Earlier"** and **"Later ▶"** buttons. Every step can be undone.
- **Badges** for missed calls and unread messages; **night lamp** on the alarm screen.
- **Settings behind a PIN** that the caregiver chooses in the setup wizard. It is stored hashed and locks for a while after 5 wrong tries.
- **Tidy up:** after 10 minutes with the screen off, the launcher goes back home and closes apps that are no longer in use.

### 💬 Telegram built in
- Telegram chats (private and group, with photos if wanted) appear next to SMS; the senior never needs the Telegram app.
- **Voice and video calls** inside the launcher, with a large call screen, also over the lock screen.
- **Auto-answer** for starred contacts, on the loudspeaker; video calls answered this way start with the camera off.

### 🆘 Emergency and safety
- **SOS button:** after a countdown, an SMS with the GPS location goes to every SOS contact (by Telegram when there is no SIM or the SMS fails). Then the contacts are called in turn until someone answers. Silent mode and Do Not Disturb are switched off for this.
- **Help must get through:** if nothing could be sent, a red screen says so clearly and offers a big button for the emergency number (112, or 911 in North America).
- **Fall detection** starts the same SOS chain.
- **Caregiver alarm:** a caregiver whose phone also runs this launcher gets a loud full-screen alarm when an SOS message arrives from a known number.

### 💊 Health and activity
- **Medication reminders with a photo** of the pill; SOS contacts get an SMS when a dose is not confirmed within 5 minutes; pill stock is counted.
- **Step counter** on the home screen, no smartwatch needed.

### 🌤️ Weather with advice
- A traffic light (green/orange/red) says whether it is safe to go out, with clothing, garden and UV tips, for morning, afternoon, evening and night.

---

## 🎮 Remote help from family (SMS and Telegram)
SOS contacts can help from a distance, even without internet, with short commands that all start with `#` (full list: [COMMANDS.md](COMMANDS.md)):
- **Asking:** `#WAAR` (location), `#STATUS` (battery, volume), `#AGENDA_VANDAAG`, `#ZOEK` (the phone rings loudly to be found) and more. These work without a PIN.
- **Changing:** volume, Wi-Fi, text size, alarms, medication, a full-screen message, `#UPGRADE` (install the newest version) and more. These need the helper's PIN in front: `#1234 #VEILIG ON`.
- Commands work by **SMS** and as a **Telegram message** from an SOS contact. Only SOS contacts are obeyed, matched on the full phone number.
- **English and French names** work too: `#WHERE` / `#OÙ` for `#WAAR`, `#FIND` / `#TROUVER` for `#ZOEK`, `#1234 #SAFE ON` for `#1234 #VEILIG ON`, and so on (table in [COMMANDS.md](COMMANDS.md)).
- Replies come in the **language of the senior's phone**; the commands themselves are the same in every language.
- The senior always gets a notification when something was changed remotely, and by whom.

---

## 🌍 Languages
- **Russian (default), Dutch, English, French, German, Turkish and Arabic**, with the language chosen on the first screen of the setup wizard (changeable later in *Settings*). Arabic is shown right to left.
- French, German, Turkish and Arabic are machine-assisted translations; corrections by native speakers are welcome, see [CONTRIBUTING_EN.md](CONTRIBUTING_EN.md).
- Weather search and spoken text follow the chosen language.

---

## 🛡️ Privacy and permissions
The launcher has no server of its own and sends no data to us. Messages go directly by SMS or through Telegram; updates come from GitHub; weather comes from Open-Meteo. Details: [PRIVACY_EN.md](PRIVACY_EN.md).
- **SMS and phone:** remote commands, SOS messages and calls.
- **Location:** for SOS and `#WAAR`.
- **Camera:** photos of medication; Telegram video calls.
- **Microphone:** calls.
- **Physical activity:** step counter.

---

## 🛠️ Technical details
- **Jetpack Compose** UI, **Room** database, **WorkManager** and foreground services for 24/7 reliability, MVVM.
- **Telegram:** TDLib (messages, call signalling) and NTgCalls (WebRTC media); see [TELEGRAM.md](TELEGRAM.md).
- **Strings:** `res/values*/` (Dutch is the resource default) in 7 locales; code uses `i18n(R.string.key, args)`, which also works in services and receivers.
- **Requirements:** `minSdk 26`, `compileSdk 37`, JDK 17; the Gradle wrapper is included.

### 🔧 Building from source
```bash
# JDK 17 required (set JAVA_HOME)
./gradlew assembleDebug          # Windows: gradlew.bat assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```
Telegram needs your own `telegram.properties` (see [TELEGRAM.md](TELEGRAM.md)); without it the app builds and the Telegram button is hidden. Some phones (for example Xiaomi without a SIM card) block `adb install`: copy the APK to the phone and open it with the Files app.

---

## 📸 Screenshots
<p align="center">
  <img src="screenshots/screenshot_homescreenshot_home.jpeg" width="250" title="Home screen">
  <img src="screenshots/screenshot_sos.jpeg" width="250" title="SOS">
  <img src="screenshots/screenshot_medication.jpeg" width="250" title="Medication reminder">
</p>
<p align="center">
  <img src="screenshots/screenshot_weather.jpeg" width="250" title="Weather advice">
  <img src="screenshots/screenshot_phone.jpeg" width="250" title="Phone">
  <img src="screenshots/screenshot_remote_support..jpeg" width="250" title="Remote support">
</p>

---

## 📚 More documentation
The detailed guides exist in English, Russian and Dutch.

| Document | English | Русский | Nederlands |
|:---|:---|:---|:---|
| Caregiver guide | [DOCS_ADMIN.md](DOCS_ADMIN.md) | [DOCS_ADMIN_RU.md](DOCS_ADMIN_RU.md) | [DOCS_BEHEERDER_NL.md](DOCS_BEHEERDER_NL.md) |
| Remote commands | [COMMANDS.md](COMMANDS.md) | [COMMANDS_RU.md](COMMANDS_RU.md) | [COMMANDS_NL.md](COMMANDS_NL.md) |
| Privacy policy | [PRIVACY_EN.md](PRIVACY_EN.md) | [PRIVACY_RU.md](PRIVACY_RU.md) | [PRIVACY.md](PRIVACY.md) |
| Contributing | [CONTRIBUTING_EN.md](CONTRIBUTING_EN.md) | [CONTRIBUTING_RU.md](CONTRIBUTING_RU.md) | [CONTRIBUTING.md](CONTRIBUTING.md) |
| Code of conduct | [CODE_OF_CONDUCT_EN.md](CODE_OF_CONDUCT_EN.md) | [CODE_OF_CONDUCT_RU.md](CODE_OF_CONDUCT_RU.md) | [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) |

## 🙏 Credits
Senioren Launcher was created by **Amine ([cma58](https://github.com/cma58))**; the original app is [cma58/senioren-launcher](https://github.com/cma58/senioren-launcher). The home screen, SOS and fall detection, medication reminders, weather advice and the first SMS remote commands come from that work. This fork, maintained by [Yury](https://github.com/yhurynovich), adds the seven languages, Telegram messages and calls, PIN-protected remote commands and self-updates. Thank you, Amine!

## ❤️ Support
The Senioren Launcher is and will stay free and open source. Digital inclusion for older people is a right, not a luxury.

[![Donate via PayPal](https://img.shields.io/badge/Donate-PayPal-blue.svg?style=for-the-badge&logo=paypal)](https://www.paypal.com/ncp/payment/U42MC9YY623QA)

---
*Made with love to connect generations and give peace of mind.*
