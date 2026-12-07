# 📱 Senioren Launcher 🛡️ (v1.5.0)

**🌐** [English](README.md) · [Русский](README_RU.md) · [Nederlands](README_NL.md) · **Deutsch** · [Français](README_FR.md) · [Türkçe](README_TR.md) · [العربية](README_AR.md)

[![Open Source Love](https://badges.frapsoft.com/os/v1/open-source.svg?v=103)](https://github.com/cma58/senioren-launcher)
[![License: GPL-3.0](https://img.shields.io/badge/License-GPL%20v3-blue.svg)](LICENSE)
[![Privacy](https://img.shields.io/badge/Privacy-100%25-brightgreen.svg)](PRIVACY_EN.md)
[![Android 8+](https://img.shields.io/badge/Android-8%2B-green.svg)](https://developer.android.com)

**Der ehrliche Open-Source-Launcher für Android, gemacht für ältere Menschen. Damit Technik wieder zugänglich, sicher und menschlich wird.**

100 % kostenlos und quelloffen: keine Tracker, keine Werbung, keine eigene Cloud.

---

## 🔗 Zwei Apps, die zusammenarbeiten
1. **Senioren Launcher** (diese App) kommt auf das **Telefon der Seniorin / des Seniors**. Er ersetzt den Startbildschirm durch einen einfachen, sicheren und führt Befehle von Angehörigen aus.
2. **[Senioren Launcher Nanny](https://github.com/yhurynovich/senioren-launcher-nanny)** kommt auf das **eigene Telefon der Betreuungsperson**. Sie sendet die Befehle und zeigt die Antworten: Akku, Standort, Kalender und mehr.

Im Einrichtungsassistenten des Launchers richten beide Tasten (*ICH BIN DER BETREUER* / *ICH BIN DER NUTZER*) denselben Launcher auf diesem Telefon ein; nur die Schritte sind anders.

---

## 📥 Installation
- Laden Sie die APK aus dem [neuesten Release](https://github.com/yhurynovich/senioren-launcher-ru/releases/latest) herunter und öffnen Sie sie auf dem Telefon.
- Danach aktualisiert sich der Launcher selbst über GitHub. Auf Xiaomi-Telefonen zeigt Android einen Bildschirm „Aktualisieren“, auf den bei jedem Update einmal getippt werden muss.
- Der Assistent fragt zuerst nach der Sprache, dann nach der Datenschutz-Zustimmung, und führt dann durch Berechtigungen, SOS-Kontakte und die PIN für die Einstellungen.

---

## 🌟 Warum der Senioren Launcher?
Die meisten Smartphones sind für Menschen gemacht, die damit aufgewachsen sind. Dieser Launcher folgt strengen Regeln für ältere Menschen:
- **Nichts zu lernen:** keine Wischgesten, keine versteckten Menüs; alles ist sichtbar.
- **Gut zu sehen:** sehr große Tasten, kontrastreiche Designs und Schriftgrößen bis 36.
- **Ton und Gefühl:** Wecker und Wetter werden vorgelesen, jedes Tippen vibriert.
- **Ruhe:** keine Werbung, keine unnötigen Benachrichtigungen oder Pop-ups.

---

## ✨ Wichtigste Funktionen

### 🏠 Startbildschirm
- **Raster mit 1×1, 2×3 oder 3×4 Kacheln.** Die Zahl der Reihen richtet sich nach der freien Bildschirmhöhe und der Schriftgröße, sodass Kacheln nie abgeschnitten werden; weitere Kacheln kommen auf Seiten zum Wischen.
- **Kacheln verschieben ohne Ziehen:** Kachel lange drücken und die großen Tasten **„◀ Früher“** und **„Später ▶“** benutzen. Jeder Schritt lässt sich rückgängig machen.
- **Markierungen** für verpasste Anrufe und ungelesene Nachrichten; **Nachtlicht** auf dem Weckerbildschirm.
- **Einstellungen hinter einer PIN**, die die Betreuungsperson im Assistenten wählt. Sie wird als Hash gespeichert und nach 5 Fehlversuchen eine Zeit lang gesperrt.
- **Aufräumen:** nach 10 Minuten mit ausgeschaltetem Bildschirm kehrt der Launcher zum Startbildschirm zurück und schließt Apps, die nicht mehr benutzt werden.

### 💬 Telegram eingebaut
- Telegram-Chats (privat und in Gruppen, auf Wunsch mit Fotos) erscheinen neben den SMS; die Telegram-App wird nicht gebraucht.
- **Sprach- und Videoanrufe** im Launcher, mit großem Anrufbildschirm, auch über dem Sperrbildschirm.
- **Automatisch annehmen** für Kontakte mit Stern, über den Lautsprecher; so angenommene Videoanrufe beginnen mit ausgeschalteter Kamera.

### 🆘 Notfall und Sicherheit
- **SOS-Taste:** nach einem Countdown geht eine SMS mit dem GPS-Standort an alle SOS-Kontakte (über Telegram, wenn keine SIM da ist oder die SMS scheitert). Danach werden die Kontakte nacheinander angerufen, bis jemand abnimmt. Stummmodus und „Nicht stören“ werden dafür ausgeschaltet.
- **Hilfe muss ankommen:** konnte nichts gesendet werden, sagt ein roter Bildschirm das deutlich und bietet eine große Taste für den Notruf (112, in Nordamerika 911).
- **Sturzerkennung** startet dieselbe SOS-Kette.
- **Alarm bei der Betreuungsperson:** läuft dieser Launcher auch auf ihrem Telefon, ertönt dort ein lauter Vollbildalarm, sobald eine SOS-Nachricht von einer bekannten Nummer ankommt.

### 💊 Gesundheit und Bewegung
- **Medikamenten-Erinnerungen mit Foto** der Tablette; SOS-Kontakte bekommen eine SMS, wenn eine Einnahme nicht innerhalb von 5 Minuten bestätigt wird; der Tablettenvorrat wird mitgezählt.
- **Schrittzähler** auf dem Startbildschirm, ohne Smartwatch.

### 🌤️ Wetter mit Rat
- Eine Ampel (grün/orange/rot) zeigt, ob es sicher ist hinauszugehen, mit Tipps zu Kleidung, Garten und UV, für Morgen, Mittag, Abend und Nacht.

---

## 🎮 Hilfe aus der Ferne durch Angehörige (SMS und Telegram)
SOS-Kontakte können aus der Ferne helfen, auch ohne Internet, mit kurzen Befehlen, die alle mit `#` beginnen (vollständige Liste auf Englisch: [COMMANDS.md](COMMANDS.md)):
- **Abfragen:** `#WAAR` (Standort), `#STATUS` (Akku, Lautstärke), `#AGENDA_VANDAAG`, `#ZOEK` (das Telefon klingelt laut, damit man es findet) und mehr. Diese gehen ohne PIN.
- **Ändern:** Lautstärke, WLAN, Schriftgröße, Wecker, Medikamente, eine Nachricht über den ganzen Bildschirm, `#UPGRADE` (neueste Version installieren) und mehr. Dafür braucht es die PIN der Betreuungsperson vorne: `#1234 #VEILIG ON`.
- Befehle funktionieren per **SMS** und als **Telegram-Nachricht** von einem SOS-Kontakt. Nur SOS-Kontakten wird gehorcht, verglichen wird die vollständige Telefonnummer.
- Auch **englische und französische Namen** funktionieren: `#WHERE` / `#OÙ` für `#WAAR`, `#FIND` / `#TROUVER` für `#ZOEK`, `#1234 #SAFE ON` für `#1234 #VEILIG ON` usw. (Tabelle in [COMMANDS.md](COMMANDS.md)).
- Antworten kommen in der **Sprache des Telefons der Seniorin / des Seniors**; die Befehle selbst sind in jeder Sprache gleich.
- Die Seniorin / der Senior bekommt immer eine Benachrichtigung, wenn aus der Ferne etwas geändert wurde, und von wem.

---

## 🌍 Sprachen
- **Russisch (Standard), Niederländisch, Englisch, Französisch, Deutsch, Türkisch und Arabisch**; die Sprache wird auf dem ersten Bildschirm des Assistenten gewählt (später in den *Einstellungen* änderbar). Arabisch wird von rechts nach links angezeigt.
- Französisch, Deutsch, Türkisch und Arabisch sind maschinell unterstützte Übersetzungen; Korrekturen von Muttersprachlern sind willkommen, siehe [CONTRIBUTING_EN.md](CONTRIBUTING_EN.md).
- Die Ortssuche für das Wetter und die Vorlesestimme folgen der gewählten Sprache.

---

## 🛡️ Datenschutz und Berechtigungen
Der Launcher hat keinen eigenen Server und schickt uns keine Daten. Nachrichten gehen direkt per SMS oder über Telegram; Updates kommen von GitHub; das Wetter von Open-Meteo. Details (Englisch): [PRIVACY_EN.md](PRIVACY_EN.md).
- **SMS und Telefon:** Fernbefehle, SOS-Nachrichten und Anrufe.
- **Standort:** für SOS und `#WAAR`.
- **Kamera:** Fotos von Medikamenten; Telegram-Videoanrufe.
- **Mikrofon:** Anrufe.
- **Körperliche Aktivität:** Schrittzähler.

---

## 🛠️ Technische Details
- Oberfläche in **Jetpack Compose**, **Room**-Datenbank, **WorkManager** und Vordergrunddienste für Zuverlässigkeit rund um die Uhr, MVVM.
- **Telegram:** TDLib (Nachrichten, Anruf-Signalisierung) und NTgCalls (WebRTC-Medien); siehe [TELEGRAM.md](TELEGRAM.md).
- **Texte:** `res/values*/` (Niederländisch ist der Standard der Ressourcen) in 7 Sprachen; der Code nutzt `i18n(R.string.key, args)`, das auch in Diensten und Receivern funktioniert.
- **Voraussetzungen:** `minSdk 26`, `compileSdk 37`, JDK 17; der Gradle-Wrapper ist dabei.

### 🔧 Aus dem Quellcode bauen
```bash
# JDK 17 nötig (JAVA_HOME setzen)
./gradlew assembleDebug          # Windows: gradlew.bat assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```
Für Telegram braucht es eine eigene `telegram.properties` (siehe [TELEGRAM.md](TELEGRAM.md)); ohne sie lässt sich die App bauen, die Telegram-Taste ist dann ausgeblendet. Manche Telefone (zum Beispiel Xiaomi ohne SIM-Karte) blockieren `adb install`: kopieren Sie die APK aufs Telefon und öffnen Sie sie mit der App „Dateien“.

---

## 📸 Bildschirmfotos
<p align="center">
  <img src="screenshots/screenshot_homescreenshot_home.jpeg" width="250" title="Startbildschirm">
  <img src="screenshots/screenshot_sos.jpeg" width="250" title="SOS">
  <img src="screenshots/screenshot_medication.jpeg" width="250" title="Medikamenten-Erinnerung">
</p>
<p align="center">
  <img src="screenshots/screenshot_weather.jpeg" width="250" title="Wetter mit Rat">
  <img src="screenshots/screenshot_phone.jpeg" width="250" title="Telefon">
  <img src="screenshots/screenshot_remote_support..jpeg" width="250" title="Hilfe aus der Ferne">
</p>

---

## 📚 Weitere Dokumentation
Die ausführlichen Anleitungen gibt es auf Englisch, Russisch und Niederländisch.

| Dokument | English | Русский | Nederlands |
|:---|:---|:---|:---|
| Anleitung für Betreuende | [DOCS_ADMIN.md](DOCS_ADMIN.md) | [DOCS_ADMIN_RU.md](DOCS_ADMIN_RU.md) | [DOCS_BEHEERDER_NL.md](DOCS_BEHEERDER_NL.md) |
| Fernbefehle | [COMMANDS.md](COMMANDS.md) | [COMMANDS_RU.md](COMMANDS_RU.md) | [COMMANDS_NL.md](COMMANDS_NL.md) |
| Datenschutzerklärung | [PRIVACY_EN.md](PRIVACY_EN.md) | [PRIVACY_RU.md](PRIVACY_RU.md) | [PRIVACY.md](PRIVACY.md) |
| Mitmachen | [CONTRIBUTING_EN.md](CONTRIBUTING_EN.md) | [CONTRIBUTING_RU.md](CONTRIBUTING_RU.md) | [CONTRIBUTING.md](CONTRIBUTING.md) |
| Verhaltenskodex | [CODE_OF_CONDUCT_EN.md](CODE_OF_CONDUCT_EN.md) | [CODE_OF_CONDUCT_RU.md](CODE_OF_CONDUCT_RU.md) | [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) |

## 🙏 Danksagung
Der Senioren Launcher wurde von **Amine ([cma58](https://github.com/cma58))** entwickelt; die ursprüngliche App ist [cma58/senioren-launcher](https://github.com/cma58/senioren-launcher). Startbildschirm, SOS und Sturzerkennung, Medikamentenerinnerungen, Wetterhinweise und die ersten SMS-Fernbefehle stammen aus dieser Arbeit. Dieser Fork, betreut von [Yury](https://github.com/yhurynovich), ergänzt die sieben Sprachen, Telegram-Nachrichten und -Anrufe, PIN-geschützte Fernbefehle und Selbst-Updates. Danke, Amine!

## ❤️ Unterstützung
Der Senioren Launcher ist und bleibt kostenlos und quelloffen. Digitale Teilhabe für ältere Menschen ist ein Recht, kein Luxus.

[![Donate via PayPal](https://img.shields.io/badge/Donate-PayPal-blue.svg?style=for-the-badge&logo=paypal)](https://www.paypal.com/ncp/payment/U42MC9YY623QA)

---
*Mit Liebe gemacht, um Generationen zu verbinden und Sicherheit zu geben.*
