# 📱 Senioren Launcher 🛡️ (v0.8.8)

[![Open Source Love](https://badges.frapsoft.com/os/v1/open-source.svg?v=103)](https://github.com/cma58/senioren-launcher)
[![License: GPL-3.0](https://img.shields.io/badge/License-GPL%20v3-blue.svg)](LICENSE)
[![Privacy](https://img.shields.io/badge/Privacy-policy-blue.svg)](PRIVACY.md)
[![Android 8+](https://img.shields.io/badge/Android-8%2B-green.svg)](https://developer.android.com)

**De eerlijke, open-source Android launcher voor onze ouderen. Gemaakt om technologie weer toegankelijk, veilig en menselijk te maken.**

Oorspronkelijk ontwikkeld voor digitale inclusie in Gent.

## Ontwikkelingsstatus

Amine Chtaiti (cma58) heeft de ontwikkeling op 8 december 2026 hervat vanaf versie 0.8.8. Fase 0 loopt op `develop/restart-20261208`. De debugbuild, zes JVM-regressietests en lint zijn lokaal en in GitHub Actions geslaagd. De toesteltests op de Galaxy Z Fold7 en Galaxy A51 staan nog open. [Concept-PR #4](https://github.com/cma58/senioren-launcher/pull/4) · [Gecontroleerde CI-run](https://github.com/cma58/senioren-launcher/actions/runs/47959706267)

[Roadmap](docs/DEVELOPMENT_ROADMAP.md) · [Projectstatus](docs/PROJECT_STATUS.md) · [Bugregister](docs/BUG_REGISTER.md) · [Beveiligingsaudit](docs/SECURITY_AUDIT.md) · [Testresultaten](docs/TEST_RESULTS.md) · [Changelog](CHANGELOG.md) · [Overdracht](docs/HANDOVER.md)

---

## 🔗 Het Ecosysteem: Hoe het werkt
De **Senioren Launcher** is onderdeel van een ecosysteem van twee apps die naadloos samenwerken voor maximale veiligheid en rust.

1.  **Senioren Launcher** (deze app): Wordt geïnstalleerd op de **telefoon van de senior**. Het biedt een veilige interface en accepteert gewone sms-commando’s van ingestelde SOS-contacten.
2.  **[Senioren Beheerder](https://github.com/cma58/SeniorenBeheerder)**: Wordt geïnstalleerd op de **telefoon van de mantelzorger**. Dit dient als een afstandsbediening om status, locatie en instellingen te monitoren via gewone sms-commando's.

---

## 🌟 Waarom de Senioren Launcher?
De meeste smartphones zijn ontworpen voor "digital natives". Wij draaien dat om. De Senioren Launcher is gebouwd volgens strikte UX-regels voor ouderen:
- **Zero-Learning Curve:** Geen ingewikkelde veeg-bewegingen of verborgen menu's. Alles is direct zichtbaar.
- **Visuele Duidelijkheid:** Extra grote touch-targets (90dp+), thema's met hoog contrast en aanpasbare lettergroottes tot 36sp.
- **Audio-Visuele Feedback:** Geïntegreerde Text-to-Speech (TTS) die wekkers en weerberichten voorleest, plus haptische feedback bij elke actie.
- **Digitale Rust:** Geen onnodige meldingen, advertenties of verwarrende pop-ups. Alleen de essentie telt.

---

## ✨ Uitgebreide Functies & Innovaties

### 🏠 Intelligent Startscherm
- **Flexibele Lay-outs:** Kies het perfecte raster: 1x1 (Enorm), 2x3 (Groot) of 3x4 (Compact).
- **Slimme Status Badges:** Zie in één oogopslag hoeveel onbeantwoorde oproepen of berichten er zijn.
- **Nachtlamp Modus:** Houd het wekkerscherm lang ingedrukt om het scherm te veranderen in een zacht oranje nachtlampje.
- **PIN-Beveiliging:** Instellingen zijn vergrendeld om te voorkomen dat de configuratie per ongeluk wordt gewijzigd.

### 🆘 Noodhulp & Actieve Veiligheid
- **Eén-Klik SOS:** Een grote knop start een aftelmechanisme, waarna de launcher het eerste ingestelde SOS-contact probeert te bellen en de SOS-contacten per sms waarschuwt. De sms bevat de locatie als die beschikbaar is.
- **Valdetectie:** De app detecteert zware vallen via de sensoren van de telefoon en waarschuwt automatisch de mantelzorger.
- **Intercom Modus:** Bij een SOS-oproep wordt de luidspreker automatisch geforceerd, zodat communicatie mogelijk is zonder de telefoon vast te houden.
- **Batterijstatus:** De mantelzorger kan de batterijstatus per sms opvragen. De automatische melding bij lage batterij is nog onafgewerkt.

### 💊 Gezondheid & Activiteit
- **Medicijn herinneringen met Foto:** Wekkers tonen een echte foto van het medicijn (bijv. "het blauwe pilletje") om fouten te voorkomen.
- **Mantelzorger Alerts:** Een gemiste dosis kan een sms aan de SOS-contacten activeren. Het open alarmscherm controleert na vijf minuten. De achtergrondcontrole volgt na een uur.
- **Ingebouwde Stappenteller:** Volg dagelijkse beweging direct op het startscherm zonder dat er een extra horloge of wearable nodig is.
- **Voorraadbeheer:** De app houdt bij hoeveel pillen er nog zijn en geeft een seintje wanneer er nieuwe besteld moeten worden.

### 🌤️ Hyper-Lokaal Weer & Leefadvies
- **Veiligheid-Stoplicht:** Kleurcodes (Groen/Oranje/Rood) geven direct aan of het weer veilig is om naar buiten te gaan.
- **Persoonlijk Advies:** Specifieke tips over kleding (bijv. "neem een sjaal mee"), tuinonderhoud, ramen sluiten en UV-bescherming.
- **Dagdeel Voorspelling:** Een eenvoudige blik op wat de ochtend, middag, avond en nacht gaan brengen.

---

## 🎮 Beheer op Afstand (SMS Commando's)
Mantelzorgers kunnen de telefoon overal vandaan beheren, zelfs zonder internetverbinding:
- **Bericht op Afstand:** Stuur een dringend tekstbericht dat het volledige scherm overneemt en zichzelf hardop voorleest aan de senior.
- **Telefoon Zoeken:** Activeer een luid alarm om een kwijtgeraakte telefoon terug te vinden, zelfs als deze op stil staat.
- **Real-time Locatie:** Vraag direct de GPS-locatie op met het `#WAAR` commando.
- **Systeem Status:** Krijg een gedetailleerd rapport over de batterij, het bereik en of de telefoon op stil staat.

---

## 🛡️ Privacy & Rechten (Permissions)
Omdat de veiligheid van de senior centraal staat, heeft de app toegang nodig tot essentiële systeemfuncties. Beheer en SOS gebruiken gewone sms via de mobiele provider. De weerfunctie stuurt coördinaten of een plaatsnaam naar Open-Meteo. Het privacybeleid beschrijft ook de overige netwerkverbindingen en Android-back-up.
- **SMS:** Voor het ontvangen van beheercommando's en het versturen van noodmeldingen.
- **Locatie:** Om de senior terug te vinden bij een noodgeval of dwaalgedrag.
- **Telefoon:** Om direct de SOS-contacten te bellen bij nood.
- **Camera:** Voor het maken van foto's van medicijnen.
- **Fysieke Activiteit:** Voor de ingebouwde stappenteller.

---

## 🛠️ Technische Details
- **UI Framework:** Volledig gebouwd met **Jetpack Compose** voor een moderne en vloeiende ervaring.
- **Lokale Opslag:** Gebruikt **Room Database** voor offline opslag van contacten, medicatie en logs.
- **Achtergrondtaken:** Gebruikt foregroundservices en Android-alarmen. Beschikbaarheid hangt af van toestelinstellingen en machtigingen.
- **Architectuur:** Volgt de **MVVM (Model-View-ViewModel)** patronen voor schone en onderhoudbare code.

---

## Bouwen en testen

Gebruik de Gradle-wrapper van de repository met JDK 21 (JetBrains voor de Gradle-daemon), Android SDK 36 en Build Tools 36.0.0. Voer dit commando uit in de hoofdmap van de repository.

```bash
./gradlew --continue :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

De debug-APK staat in `app/build/outputs/apk/debug/app-debug.apk` en is via GitHub Actions beschikbaar als het artifact `senioren-launcher-debug`. De actuele Launcher-test-APK gebruikt `com.seniorenlauncher.debug` en kan naast de historische app worden geïnstalleerd. Kies per test welke Launcher de Android-SMS-rol krijgt. Zie de [gezamenlijke testprocedure](docs/INTEGRATION_TESTS.md). [CI-artifacts](https://github.com/cma58/senioren-launcher/pull/4/checks)

## 📸 Screenshots & Visuele Gids

<p align="center">
  <img src="screenshots/screenshot_homescreenshot_home.jpeg" width="250" alt="Startscherm">
  <img src="screenshots/screenshot_weather.jpeg" width="250" alt="Weeradvies">
  <img src="screenshots/screenshot_medication.jpeg" width="250" alt="Medicatiescherm">
</p>
<p align="center">
  <img src="screenshots/screenshot_phone.jpeg" width="250" alt="Telefoonscherm">
  <img src="screenshots/screenshot_sos.jpeg" width="250" alt="SOS-scherm">
  <img src="screenshots/screenshot_remote_support..jpeg" width="250" alt="Hulp op afstand">
</p>

---

## 🇬🇧 English Version
Zie de **[README.md](README.md)** voor de Engelstalige versie.

## ❤️ Waardering & Toekomst
Senioren Launcher is en blijft gratis en open-source. Digitale inclusie voor ouderen is een recht, geen luxe.

[![Steun via PayPal](https://img.shields.io/badge/Steun-PayPal-blue.svg?style=for-the-badge&logo=paypal)](https://www.paypal.com/donate/?business=amine.chtaiti@gmail.com&no_recurring=0&currency_code=EUR)

---
*Gemaakt met zorg om generaties te verbinden en mantelzorgers rust te geven.*
