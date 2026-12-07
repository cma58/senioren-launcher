# 📱 Senioren Launcher 🛡️ (v1.5.0)

**🌐** [English](README.md) · [Русский](README_RU.md) · [Nederlands](README_NL.md) · [Deutsch](README_DE.md) · **Français** · [Türkçe](README_TR.md) · [العربية](README_AR.md)

[![Open Source Love](https://badges.frapsoft.com/os/v1/open-source.svg?v=103)](https://github.com/cma58/senioren-launcher)
[![License: GPL-3.0](https://img.shields.io/badge/License-GPL%20v3-blue.svg)](LICENSE)
[![Privacy](https://img.shields.io/badge/Privacy-100%25-brightgreen.svg)](PRIVACY_EN.md)
[![Android 8+](https://img.shields.io/badge/Android-8%2B-green.svg)](https://developer.android.com)

**Le launcher Android honnête et open source pour nos aînés. Fait pour rendre la technologie de nouveau accessible, sûre et humaine.**

100 % gratuit et open source : pas de traceurs, pas de publicité, pas de cloud à nous.

---

## 🔗 Deux applications qui travaillent ensemble
1. **Senioren Launcher** (cette application) s'installe sur le **téléphone de la personne âgée**. Il remplace l'écran d'accueil par un écran simple et sûr, et exécute les commandes de la famille.
2. **[Senioren Launcher Nanny](https://github.com/yhurynovich/senioren-launcher-nanny)** s'installe sur le **propre téléphone de l'aidant**. Elle envoie ces commandes et affiche les réponses : batterie, position, agenda et plus.

Dans l'assistant de configuration du launcher, les deux boutons (*JE SUIS L'AIDANT* / *JE SUIS L'UTILISATEUR*) configurent le même launcher sur ce téléphone ; seules les étapes changent.

---

## 📥 Installation
- Téléchargez l'APK depuis la [dernière version](https://github.com/yhurynovich/senioren-launcher-ru/releases/latest) et ouvrez-le sur le téléphone.
- Ensuite, le launcher se met à jour tout seul depuis GitHub. Sur les téléphones Xiaomi, Android affiche un écran « Mettre à jour » qu'il faut toucher une fois par mise à jour.
- L'assistant demande d'abord la langue, puis l'accord de confidentialité, puis guide à travers les autorisations, les contacts SOS et le PIN des paramètres.

---

## 🌟 Pourquoi le Senioren Launcher ?
La plupart des smartphones sont faits pour ceux qui ont grandi avec. Ce launcher suit des règles strictes pour les personnes âgées :
- **Rien à apprendre :** pas de gestes de balayage ni de menus cachés ; tout est visible.
- **Facile à voir :** très grands boutons, thèmes à fort contraste et texte jusqu'à la taille 36.
- **Son et toucher :** réveils et météo lus à voix haute, vibration à chaque toucher.
- **Tranquillité :** pas de publicité, pas de notifications ni de fenêtres inutiles.

---

## ✨ Fonctions principales

### 🏠 Écran d'accueil
- **Grilles de 1×1, 2×3 ou 3×4 tuiles.** Le nombre de rangées suit la hauteur libre de l'écran et la taille du texte, donc les tuiles ne sont jamais coupées ; les tuiles en plus vont sur des pages à faire défiler.
- **Déplacer les tuiles sans glisser :** appui long sur une tuile, puis les grands boutons **« ◀ Avant »** et **« Après ▶ »**. Chaque étape peut être annulée.
- **Pastilles** pour les appels manqués et les messages non lus ; **veilleuse** sur l'écran du réveil.
- **Paramètres protégés par un PIN** que l'aidant choisit dans l'assistant. Il est enregistré sous forme de hachage et se bloque un moment après 5 essais erronés.
- **Rangement :** après 10 minutes écran éteint, le launcher revient à l'accueil et ferme les applications qui ne servent plus.

### 💬 Telegram intégré
- Les discussions Telegram (privées et de groupe, avec photos si souhaité) apparaissent à côté des SMS ; l'application Telegram n'est pas nécessaire.
- **Appels audio et vidéo** dans le launcher, avec un grand écran d'appel, aussi par-dessus l'écran de verrouillage.
- **Réponse automatique** pour les contacts favoris, sur le haut-parleur ; les appels vidéo décrochés ainsi commencent caméra éteinte.

### 🆘 Urgence et sécurité
- **Bouton SOS :** après un compte à rebours, un SMS avec la position GPS part vers tous les contacts SOS (par Telegram s'il n'y a pas de SIM ou si le SMS échoue). Ensuite, les contacts sont appelés à tour de rôle jusqu'à ce que quelqu'un réponde. Le mode silencieux et Ne pas déranger sont coupés pour cela.
- **L'aide doit arriver :** si rien n'a pu être envoyé, un écran rouge le dit clairement et propose un grand bouton pour le numéro d'urgence (112, ou 911 en Amérique du Nord).
- **La détection de chute** lance la même chaîne SOS.
- **Alarme chez l'aidant :** si ce launcher tourne aussi sur le téléphone de l'aidant, une alarme forte en plein écran sonne dès qu'un message SOS arrive d'un numéro connu.

### 💊 Santé et activité
- **Rappels de médicaments avec une photo** du comprimé ; les contacts SOS reçoivent un SMS si une prise n'est pas confirmée en 5 minutes ; le stock de comprimés est compté.
- **Podomètre** sur l'écran d'accueil, sans montre connectée.

### 🌤️ Météo avec conseils
- Un feu tricolore (vert/orange/rouge) indique s'il est prudent de sortir, avec des conseils pour les vêtements, le jardin et les UV, pour le matin, l'après-midi, le soir et la nuit.

---

## 🎮 Aide à distance par la famille (SMS et Telegram)
Les contacts SOS peuvent aider à distance, même sans internet, avec de courtes commandes qui commencent toutes par `#` (liste complète en anglais : [COMMANDS.md](COMMANDS.md)) :
- **Demander :** `#WAAR` (position), `#STATUS` (batterie, volume), `#AGENDA_VANDAAG`, `#ZOEK` (le téléphone sonne fort pour qu'on le retrouve) et plus. Sans PIN.
- **Modifier :** volume, Wi-Fi, taille du texte, réveils, médicaments, un message en plein écran, `#UPGRADE` (installer la dernière version) et plus. Il faut alors le PIN de l'aidant au début : `#1234 #VEILIG ON`.
- Les commandes marchent par **SMS** et par **message Telegram** d'un contact SOS. Seuls les contacts SOS sont obéis, comparés sur le numéro complet.
- Les **noms anglais et français** marchent aussi : `#OÙ` / `#WHERE` pour `#WAAR`, `#TROUVER` / `#FIND` pour `#ZOEK`, `#1234 #ANTIFRAUDE ON` pour `#1234 #VEILIG ON`, etc. (tableau dans [COMMANDS.md](COMMANDS.md)).
- Les réponses arrivent dans la **langue du téléphone de la personne âgée** ; les commandes elles-mêmes sont les mêmes dans toutes les langues.
- La personne âgée reçoit toujours une notification quand quelque chose a été changé à distance, et par qui.

---

## 🌍 Langues
- **Russe (par défaut), néerlandais, anglais, français, allemand, turc et arabe** ; la langue se choisit sur le premier écran de l'assistant (modifiable ensuite dans les *Paramètres*). L'arabe s'affiche de droite à gauche.
- Le français, l'allemand, le turc et l'arabe sont des traductions assistées par machine ; les corrections de locuteurs natifs sont les bienvenues, voir [CONTRIBUTING_EN.md](CONTRIBUTING_EN.md).
- La recherche de lieu pour la météo et la voix de lecture suivent la langue choisie.

---

## 🛡️ Confidentialité et autorisations
Le launcher n'a pas de serveur à lui et ne nous envoie aucune donnée. Les messages passent directement par SMS ou par Telegram ; les mises à jour viennent de GitHub ; la météo d'Open-Meteo. Détails (en anglais) : [PRIVACY_EN.md](PRIVACY_EN.md).
- **SMS et téléphone :** commandes à distance, messages SOS et appels.
- **Position :** pour le SOS et `#WAAR`.
- **Caméra :** photos des médicaments ; appels vidéo Telegram.
- **Micro :** appels.
- **Activité physique :** podomètre.

---

## 🛠️ Détails techniques
- Interface en **Jetpack Compose**, base **Room**, **WorkManager** et services au premier plan pour une fiabilité 24 h/24, MVVM.
- **Telegram :** TDLib (messages, signalisation des appels) et NTgCalls (médias WebRTC) ; voir [TELEGRAM.md](TELEGRAM.md).
- **Textes :** `res/values*/` (le néerlandais est la langue par défaut des ressources) en 7 langues ; le code utilise `i18n(R.string.key, args)`, qui marche aussi dans les services et les receivers.
- **Prérequis :** `minSdk 26`, `compileSdk 37`, JDK 17 ; le wrapper Gradle est inclus.

### 🔧 Compiler depuis les sources
```bash
# JDK 17 requis (définir JAVA_HOME)
./gradlew assembleDebug          # Windows : gradlew.bat assembleDebug
# APK : app/build/outputs/apk/debug/app-debug.apk
```
Telegram demande votre propre `telegram.properties` (voir [TELEGRAM.md](TELEGRAM.md)) ; sans lui, l'application se compile et le bouton Telegram est masqué. Certains téléphones (par exemple Xiaomi sans carte SIM) bloquent `adb install` : copiez l'APK sur le téléphone et ouvrez-le avec l'application Fichiers.

---

## 📸 Captures d'écran
<p align="center">
  <img src="screenshots/screenshot_homescreenshot_home.jpeg" width="250" title="Écran d'accueil">
  <img src="screenshots/screenshot_sos.jpeg" width="250" title="SOS">
  <img src="screenshots/screenshot_medication.jpeg" width="250" title="Rappel de médicament">
</p>
<p align="center">
  <img src="screenshots/screenshot_weather.jpeg" width="250" title="Météo avec conseils">
  <img src="screenshots/screenshot_phone.jpeg" width="250" title="Téléphone">
  <img src="screenshots/screenshot_remote_support..jpeg" width="250" title="Aide à distance">
</p>

---

## 📚 Plus de documentation
Les guides détaillés existent en anglais, en russe et en néerlandais.

| Document | English | Русский | Nederlands |
|:---|:---|:---|:---|
| Guide de l'aidant | [DOCS_ADMIN.md](DOCS_ADMIN.md) | [DOCS_ADMIN_RU.md](DOCS_ADMIN_RU.md) | [DOCS_BEHEERDER_NL.md](DOCS_BEHEERDER_NL.md) |
| Commandes à distance | [COMMANDS.md](COMMANDS.md) | [COMMANDS_RU.md](COMMANDS_RU.md) | [COMMANDS_NL.md](COMMANDS_NL.md) |
| Politique de confidentialité | [PRIVACY_EN.md](PRIVACY_EN.md) | [PRIVACY_RU.md](PRIVACY_RU.md) | [PRIVACY.md](PRIVACY.md) |
| Contribuer | [CONTRIBUTING_EN.md](CONTRIBUTING_EN.md) | [CONTRIBUTING_RU.md](CONTRIBUTING_RU.md) | [CONTRIBUTING.md](CONTRIBUTING.md) |
| Code de conduite | [CODE_OF_CONDUCT_EN.md](CODE_OF_CONDUCT_EN.md) | [CODE_OF_CONDUCT_RU.md](CODE_OF_CONDUCT_RU.md) | [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) |

## 🙏 Remerciements
Senioren Launcher a été créé par **Amine ([cma58](https://github.com/cma58))** ; l'application d'origine est [cma58/senioren-launcher](https://github.com/cma58/senioren-launcher). L'écran d'accueil, le SOS et la détection de chute, les rappels de médicaments, les conseils météo et les premières commandes SMS à distance viennent de ce travail. Ce fork, maintenu par [Yury](https://github.com/yhurynovich), ajoute les sept langues, les messages et appels Telegram, les commandes à distance protégées par NIP et les mises à jour automatiques. Merci, Amine !

## ❤️ Soutien
Le Senioren Launcher est et restera gratuit et open source. L'inclusion numérique des aînés est un droit, pas un luxe.

[![Donate via PayPal](https://img.shields.io/badge/Donate-PayPal-blue.svg?style=for-the-badge&logo=paypal)](https://www.paypal.com/ncp/payment/U42MC9YY623QA)

---
*Fait avec amour pour relier les générations et apporter la tranquillité d'esprit.*
