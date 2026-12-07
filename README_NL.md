# 📱 Senioren Launcher 🛡️ (v1.5.0)

**🌐** [English](README.md) · [Русский](README_RU.md) · **Nederlands** · [Deutsch](README_DE.md) · [Français](README_FR.md) · [Türkçe](README_TR.md) · [العربية](README_AR.md)

[![Open Source Love](https://badges.frapsoft.com/os/v1/open-source.svg?v=103)](https://github.com/cma58/senioren-launcher)
[![License: GPL-3.0](https://img.shields.io/badge/License-GPL%20v3-blue.svg)](LICENSE)
[![Privacy](https://img.shields.io/badge/Privacy-100%25-brightgreen.svg)](PRIVACY.md)
[![Android 8+](https://img.shields.io/badge/Android-8%2B-green.svg)](https://developer.android.com)

**De eerlijke, open-source Android-launcher voor onze ouderen. Gemaakt om technologie weer toegankelijk, veilig en menselijk te maken.**

100% gratis en open source: geen trackers, geen reclame, geen eigen cloud.

---

## 🔗 Twee apps die samenwerken
1. **Senioren Launcher** (deze app) komt op de **telefoon van de senior**. Hij vervangt het startscherm door een eenvoudig, veilig scherm en voert opdrachten van familieleden uit.
2. **[Senioren Launcher Nanny](https://github.com/yhurynovich/senioren-launcher-nanny)** komt op de **eigen telefoon van de mantelzorger**. Die stuurt de opdrachten en toont de antwoorden: batterij, locatie, agenda en meer.

In de installatiewizard van de launcher richten beide knoppen (*IK BEN DE MANTELZORGER* / *IK BEN DE GEBRUIKER*) dezelfde launcher in op die telefoon; alleen de stappen verschillen.

---

## 📥 Installatie
- Download de APK van de [nieuwste release](https://github.com/yhurynovich/senioren-launcher-ru/releases/latest) en open hem op de telefoon.
- Daarna werkt de launcher zichzelf bij vanaf GitHub. Op Xiaomi-telefoons toont Android een scherm "Bijwerken" waarop bij elke update één keer getikt moet worden.
- De wizard vraagt eerst de taal, dan de privacy-toestemming, en loopt daarna de toestemmingen, SOS-contacten en de PIN van de instellingen door.

---

## 🌟 Waarom de Senioren Launcher?
De meeste smartphones zijn gemaakt voor mensen die ermee opgegroeid zijn. Deze launcher volgt strikte regels voor ouderen:
- **Niets te leren:** geen veegbewegingen of verborgen menu's; alles is zichtbaar.
- **Goed te zien:** heel grote knoppen, thema's met veel contrast en tekstgroottes tot 36.
- **Geluid en gevoel:** wekkers en weer worden voorgelezen, elke tik trilt.
- **Rust:** geen reclame, geen overbodige meldingen of pop-ups.

---

## ✨ Belangrijkste functies

### 🏠 Startscherm
- **Rasters van 1×1, 2×3 of 3×4 tegels.** Het aantal rijen volgt de vrije schermhoogte en de tekstgrootte, zodat tegels nooit worden afgesneden; extra tegels gaan naar pagina's om te vegen.
- **Tegels verplaatsen zonder slepen:** houd een tegel lang ingedrukt en gebruik de grote knoppen **"◀ Eerder"** en **"Later ▶"**. Elke stap is terug te draaien.
- **Badges** voor gemiste oproepen en ongelezen berichten; **nachtlamp** op het wekkerscherm.
- **Instellingen achter een PIN** die de mantelzorger in de wizard kiest. Hij wordt als hash bewaard en blokkeert een tijdje na 5 foute pogingen.
- **Opruimen:** na 10 minuten met het scherm uit gaat de launcher terug naar het startscherm en sluit apps die niet meer gebruikt worden.

### 💬 Telegram ingebouwd
- Telegram-chats (privé en groepen, desgewenst met foto's) staan naast de sms'jes; de senior heeft de Telegram-app niet nodig.
- **Spraak- en videogesprekken** in de launcher, met een groot belscherm, ook over het vergrendelscherm.
- **Automatisch opnemen** voor contacten met een ster, op de luidspreker; videogesprekken die zo worden opgenomen beginnen met de camera uit.

### 🆘 Nood en veiligheid
- **SOS-knop:** na een aftelling gaat een sms met de GPS-locatie naar alle SOS-contacten (via Telegram als er geen simkaart is of de sms mislukt). Daarna worden de contacten om de beurt gebeld tot iemand opneemt. Stille modus en Niet storen worden hiervoor uitgezet.
- **Hulp moet aankomen:** lukte het versturen niet, dan zegt een rood scherm dat duidelijk en biedt een grote knop voor het alarmnummer (112, of 911 in Noord-Amerika).
- **Valdetectie** start dezelfde SOS-keten.
- **Alarm bij de mantelzorger:** draait deze launcher ook op de telefoon van de mantelzorger, dan klinkt daar een luid alarm over het hele scherm zodra een SOS-bericht van een bekend nummer binnenkomt.

### 💊 Gezondheid en beweging
- **Medicijnherinneringen met een foto** van de pil; SOS-contacten krijgen een sms als een dosis niet binnen 5 minuten is bevestigd; de pillenvoorraad wordt bijgehouden.
- **Stappenteller** op het startscherm, zonder smartwatch.

### 🌤️ Weer met advies
- Een verkeerslicht (groen/oranje/rood) zegt of het veilig is om naar buiten te gaan, met tips voor kleding, tuin en uv, voor ochtend, middag, avond en nacht.

---

## 🎮 Hulp op afstand door familie (sms en Telegram)
SOS-contacten kunnen op afstand helpen, ook zonder internet, met korte commando's die allemaal met `#` beginnen (volledige lijst: [COMMANDS_NL.md](COMMANDS_NL.md)):
- **Opvragen:** `#WAAR` (locatie), `#STATUS` (batterij, volume), `#AGENDA_VANDAAG`, `#ZOEK` (de telefoon gaat hard rinkelen om hem te vinden) en meer. Die werken zonder PIN.
- **Wijzigen:** volume, wifi, tekstgrootte, wekkers, medicijnen, een bericht over het hele scherm, `#UPGRADE` (nieuwste versie installeren) en meer. Daarvoor is de PIN van de beheerder vooraan nodig: `#1234 #VEILIG AAN`.
- Commando's werken per **sms** en als **Telegram-bericht** van een SOS-contact. Alleen SOS-contacten worden gehoorzaamd, vergeleken op het volledige telefoonnummer.
- Ook **Engelse en Franse namen** werken: `#WHERE` / `#OÙ` voor `#WAAR`, `#FIND` / `#TROUVER` voor `#ZOEK`, `#1234 #SAFE ON` voor `#1234 #VEILIG ON`, enzovoort (tabel in [COMMANDS_NL.md](COMMANDS_NL.md)).
- Antwoorden komen in de **taal van de telefoon van de senior**; de commando's zelf zijn in elke taal hetzelfde.
- De senior krijgt altijd een melding als er op afstand iets is gewijzigd, en door wie.

---

## 🌍 Talen
- **Russisch (standaard), Nederlands, Engels, Frans, Duits, Turks en Arabisch**; de taal wordt gekozen op het eerste scherm van de wizard (later te wijzigen in *Instellingen*). Arabisch wordt van rechts naar links getoond.
- Frans, Duits, Turks en Arabisch zijn machinaal ondersteunde vertalingen; verbeteringen door moedertaalsprekers zijn welkom, zie [CONTRIBUTING.md](CONTRIBUTING.md).
- Het zoeken van een plaats voor het weer en de voorleesstem volgen de gekozen taal.

---

## 🛡️ Privacy en toestemmingen
De launcher heeft geen eigen server en stuurt geen gegevens naar ons. Berichten gaan rechtstreeks per sms of via Telegram; updates komen van GitHub; het weer komt van Open-Meteo. Details: [PRIVACY.md](PRIVACY.md).
- **Sms en telefoon:** commando's op afstand, SOS-berichten en oproepen.
- **Locatie:** voor SOS en `#WAAR`.
- **Camera:** foto's van medicijnen; Telegram-videogesprekken.
- **Microfoon:** gesprekken.
- **Fysieke activiteit:** stappenteller.

---

## 🛠️ Technische details
- UI in **Jetpack Compose**, **Room**-database, **WorkManager** en foreground services voor 24/7 betrouwbaarheid, MVVM.
- **Telegram:** TDLib (berichten, signalering van gesprekken) en NTgCalls (WebRTC-media); zie [TELEGRAM.md](TELEGRAM.md).
- **Teksten:** `res/values*/` (Nederlands is de standaard van de resources) in 7 talen; de code gebruikt `i18n(R.string.key, args)`, dat ook in services en receivers werkt.
- **Vereisten:** `minSdk 26`, `compileSdk 37`, JDK 17; de Gradle-wrapper zit erbij.

### 🔧 Zelf bouwen
```bash
# JDK 17 nodig (zet JAVA_HOME)
./gradlew assembleDebug          # Windows: gradlew.bat assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```
Voor Telegram is een eigen `telegram.properties` nodig (zie [TELEGRAM.md](TELEGRAM.md)); zonder dat bestand bouwt de app wel, maar is de Telegram-knop verborgen. Sommige telefoons (bijvoorbeeld Xiaomi zonder simkaart) blokkeren `adb install`: kopieer de APK naar de telefoon en open hem met de app Bestanden.

---

## 📸 Schermafbeeldingen
<p align="center">
  <img src="screenshots/screenshot_homescreenshot_home.jpeg" width="250" title="Startscherm">
  <img src="screenshots/screenshot_sos.jpeg" width="250" title="SOS">
  <img src="screenshots/screenshot_medication.jpeg" width="250" title="Medicijnherinnering">
</p>
<p align="center">
  <img src="screenshots/screenshot_weather.jpeg" width="250" title="Weer met advies">
  <img src="screenshots/screenshot_phone.jpeg" width="250" title="Telefoon">
  <img src="screenshots/screenshot_remote_support..jpeg" width="250" title="Hulp op afstand">
</p>

---

## 📚 Meer documentatie
De uitgebreide handleidingen zijn er in het Engels, Russisch en Nederlands.

| Document | English | Русский | Nederlands |
|:---|:---|:---|:---|
| Handleiding mantelzorger | [DOCS_ADMIN.md](DOCS_ADMIN.md) | [DOCS_ADMIN_RU.md](DOCS_ADMIN_RU.md) | [DOCS_BEHEERDER_NL.md](DOCS_BEHEERDER_NL.md) |
| Commando's op afstand | [COMMANDS.md](COMMANDS.md) | [COMMANDS_RU.md](COMMANDS_RU.md) | [COMMANDS_NL.md](COMMANDS_NL.md) |
| Privacybeleid | [PRIVACY_EN.md](PRIVACY_EN.md) | [PRIVACY_RU.md](PRIVACY_RU.md) | [PRIVACY.md](PRIVACY.md) |
| Bijdragen | [CONTRIBUTING_EN.md](CONTRIBUTING_EN.md) | [CONTRIBUTING_RU.md](CONTRIBUTING_RU.md) | [CONTRIBUTING.md](CONTRIBUTING.md) |
| Gedragscode | [CODE_OF_CONDUCT_EN.md](CODE_OF_CONDUCT_EN.md) | [CODE_OF_CONDUCT_RU.md](CODE_OF_CONDUCT_RU.md) | [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) |

## 🙏 Met dank aan
De Senioren Launcher is gemaakt door **Amine ([cma58](https://github.com/cma58))**; de oorspronkelijke app staat op [cma58/senioren-launcher](https://github.com/cma58/senioren-launcher). Het startscherm, SOS en valdetectie, medicijnherinneringen, weeradvies en de eerste SMS-commando's komen uit dat werk. Deze fork, onderhouden door [Yury](https://github.com/yhurynovich), voegt de zeven talen, Telegram-berichten en -gesprekken, met PIN beveiligde commando's op afstand en zelf-updates toe. Bedankt, Amine!

## ❤️ Steun
De Senioren Launcher is en blijft gratis en open source. Digitale inclusie voor ouderen is een recht, geen luxe.

[![Donate via PayPal](https://img.shields.io/badge/Donate-PayPal-blue.svg?style=for-the-badge&logo=paypal)](https://www.paypal.com/ncp/payment/U42MC9YY623QA)

---
*Met liefde gemaakt om generaties te verbinden en gemoedsrust te geven.*
