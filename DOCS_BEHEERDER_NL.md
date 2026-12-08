# 📖 Handleiding voor Beheerders & Familie (v0.8.5)

Welkom bij de Senioren Launcher. Deze handleiding is bedoeld voor familieleden, mantelzorgers en beheerders. De launcher richt zich op Android 16 en ondersteunt oudere Android-versies vanaf Android 8.

---

## 🔐 1. Autorisatie: Jezelf instellen als Beheerder
Om de telefoon op afstand te kunnen beheren, moet uw nummer herkend worden als een geautoriseerd SOS-contact.

### Stappenplan voor installatie:
1.  **Open Contacten:** Tik op het scherm van de senior op de knop **"Contacten"**.
2.  **Contact toevoegen:** Voeg uzelf toe (of bewerk uw bestaande contact).
3.  **Ster-markering:** Zorg dat u bent gemarkeerd als een **Favoriet/SOS contact** (meestal door op het sterretje bij de naam te tikken). 
4.  **Nummerherkenning:** Sla uw nummer bij voorkeur op met landcode. Lokale nummers worden geïnterpreteerd met de landcode van de simkaart, het netwerk of de apparaattaal:
    *   Lokaal: `0487123456`
    *   Internationaal: `+32487123456` of `0032487123456`
5.  **Testen:** Stuur een SMS met de tekst `#PING` vanaf uw telefoon naar de senior. Controleer of de checkmelding verschijnt op het toestel van de senior en of uw toestel een antwoord ontvangt.

---

## 📱 2. Privacy & Veiligheid (Android 16 Ready)
Beheercommando’s en antwoorden gebruiken gewone sms via de provider. Het huidige protocol vergelijkt het afzendernummer met de SOS-contacten en gebruikt geen end-to-end-versleuteling.
*   **Privacy Labels:** Op schermen waar gevoelige data wordt gebruikt (zoals Locatie of Contacten), ziet de senior nu expliciet een blauw privacy-icoon met uitleg waarom deze data nodig is.
*   **App-updates:** De launcher controleert op updates via GitHub. Android vraagt toestemming voor installatie buiten de appwinkel. [Beveiligingsaudit](docs/SECURITY_AUDIT.md)
*   **Scambescherming:** De launcher blokkeert automatisch bekende spam-nummers en waarschuwt bij verdachte SMS-berichten.

---

## 🎮 3. Afstandsbediening via SMS (Volledige Lijst)
Stuur een SMS naar de senior met een van de volgende codes. De app reageert direct.

| Categorie | Code | Actie |
|:----------|:-----|:------|
| **Welzijn** | `#WAAR` | Ontvang de GPS-locatie via Google Maps. |
| | `#STATUS` | Check batterij, signaalsterkte en volume. |
| | `#PING` | Toon "ALLES GOED?" groot op het scherm. |
| | `#BEL_TERUG` | De telefoon belt u onmiddellijk terug. |
| **Hulp** | `#LAMP AAN` / `#LAMP UIT` | Schakel de zaklamp op afstand. |
| | `#KNIPPER` | Laat de zaklamp 10x knipperen (om de telefoon te vinden). |
| | `#ALARM [tekst]` | Activeer een luid alarm met een boodschap. |
| **Instellingen** | `#VOLUME [1-15]` | Pas het belvolume aan (bijv. `#VOLUME 15`). |
| | `#HELDER [1-100]` | Pas de schermhelderheid aan. |
| | `#WIFI AAN` / `#WIFI UIT` | Beheer de internetverbinding. |
| | `#STIL AAN` / `#STIL UIT` | Schakel de stille modus (Niet Storen). |
| **Beheer** | `#PRIVACY` | Ontvang een overzicht van de privacy-instellingen. |
| | `#UPDATE_CHECK` | Forceer een controle op beschikbare app-updates. |
| | `#RESTART` | Herstart de launcher app. |
| | `#THEMA [1, 2 of 3]` | Wijzig thema (1=Klassiek, 2=Hoog Contrast, 3=Licht). |

---

## ❓ Veelgestelde Vragen (FAQ)

**V: Waarom reageert de telefoon niet op mijn SMS?**
*   Controleer of uw nummer met een sterretje (SOS) in de contactenlijst staat.
*   Zorg dat de senior beltegoed heeft voor het versturen van de antwoord-SMS.

**V: Kan ik meerdere beheerders instellen?**
*Ja, elk contact dat gemarkeerd is als SOS/Favoriet kan de commando's gebruiken.*

**V: Is de locatiebepaling nauwkeurig?**
*De app gebruikt GPS. Als de senior binnen is, kan de nauwkeurigheid variëren. De SMS bevat altijd de geschatte afwijking in meters.*

---

## 📬 Contact voor Beheerders
Voor technische ondersteuning bij het instellen van meerdere toestellen of specifieke Android 16 vragen: [amine.chtaiti@gmail.com](mailto:amine.chtaiti@gmail.com).
