# 📟 Full Overview of SMS Commands (v0.8.5)

**🌐 Language:** **English** · [Русский](COMMANDS_RU.md) · [Nederlands](COMMANDS_NL.md)

This page contains all available commands to manage the Senior Launcher remotely. Send these codes via a standard SMS from your own phone to the senior's phone.

> **Note:** Commands only work if your number is registered as an **SOS contact** (Golden Star in contacts) on the senior's phone.

---

## 🔒 Security: the PIN

- Your number must match an SOS contact's number **in full**. If you have a foreign number, save it on the senior's phone in international format (`+32 470 …`).
- **Commands that change something need the helper's PIN as the first word**, for example `#1234 #VEILIG ON` or `#1234 #STIL ON #VOLUME 8`. The PIN is the one chosen in the setup wizard (or later with `#1234 #PIN 5678`).
- **Commands that only ask for information or help find the phone work without the PIN:** `#WAAR`, `#STATUS`, `#STAPPEN`, `#INFO_PLUS`, `#NETWERK`, `#PRIVACY`, `#LAATSTE_OPROEP`, `#AGENDA_VANDAAG`, `#WEKKERS_LIJST`, `#APP_LIJST`, `#HULP`, `#PING`, `#BEL_TERUG`, `#LAMP ON/OFF`, `#KNIPPER`, `#ZOEK`, `#GELUID`. Their replies only ever go to your own number.
- If no PIN was ever chosen, commands that change something are refused until one is set on the phone.
- After 3 wrong PINs, commands that need the PIN are refused for an hour. At most 20 command messages an hour are accepted.
- The senior sees a notification "Changed remotely" naming you and the commands. The PIN is replaced by `#****` in the senior's Messages app.
- **Also over Telegram:** send the same commands as a Telegram message to the senior (a private chat, not a group). Your Telegram account's number must be an SOS contact's number; Telegram vouches for it, so it can't be faked like an SMS sender. Same PIN rules; the reply comes back in the chat, and your command message is removed from the senior's side of the chat (it may contain the PIN). Commands that arrive more than 10 minutes late are not run. `#BEL_TERUG` over Telegram calls you back over Telegram.
- `ON`/`OFF` and `AAN`/`UIT` both work.
- Replies come in the language set on the senior's phone; the commands themselves stay the same in every language.
- **Senioren Launcher Nanny** (the caregiver app) does all of this for you: enter the PIN once in its *Settings*, and it adds it to every command.

---

## 🌐 English and French names

From version 1.5, every command also works under an English or a French name; the original names below keep working too, so older guides and the Nanny app are unaffected. Accents and capitals don't matter (`#ou` works as well as `#OÙ`). Only the command word changes: `ON`/`OFF`, numbers and texts after it are the same. Example: `#1234 #SAFE ON` is the same as `#1234 #VEILIG ON`.

| Original | English | Français |
|:---|:---|:---|
| `#WAAR` | `#WHERE`, `#LOCATION` | `#OÙ`, `#POSITION` |
| `#STATUS` | `#STATUS` | `#ÉTAT` |
| `#STAPPEN` | `#STEPS` | `#PAS` |
| `#INFO_PLUS` | `#INFO` | `#INFO` |
| `#NETWERK` | `#NETWORK` | `#RÉSEAU` |
| `#PRIVACY` | `#PRIVACY` | `#CONFIDENTIALITÉ` |
| `#LAATSTE_OPROEP` | `#LAST_CALL` | `#DERNIER_APPEL` |
| `#AGENDA_VANDAAG` | `#TODAY` | `#AUJOURD'HUI` |
| `#WEKKERS_LIJST` | `#ALARMS` | `#RÉVEILS` |
| `#APP_LIJST` | `#APPS` | `#APPLIS` |
| `#HULP` | `#HELP` | `#AIDE` |
| `#PING` | `#OK` | `#ÇAVA` |
| `#BEL_TERUG` | `#CALLBACK`, `#CALL_ME` | `#RAPPELER`, `#RAPPELLE_MOI` |
| `#LAMP` | `#LIGHT` | `#LAMPE` |
| `#LAMP_AUTO` | `#LIGHT_AUTO` | `#LAMPE_AUTO` |
| `#KNIPPER` | `#BLINK` | `#CLIGNOTER` |
| `#ZOEK` | `#FIND`, `#RING` | `#TROUVER`, `#SONNER` |
| `#GELUID` | `#LOUD` | `#FORT` |
| `#SPEAKER` | `#SPEAKER` | `#HAUT-PARLEUR` |
| `#STIL` | `#SILENT` | `#SILENCE` |
| `#UPGRADE` | `#UPGRADE`, `#UPDATE` | `#MISE_À_JOUR` |
| `#LETTER` | `#TEXT_SIZE` | `#TAILLE` |
| `#THEMA` | `#THEME` | `#THÈME` |
| `#VERWIJDER_CONTACT` | `#DELETE_CONTACT` | `#SUPPRIMER_CONTACT` |
| `#NOTIFICATIES_WEG` | `#CLEAR_NOTIFICATIONS` | `#EFFACER_NOTIFICATIONS` |
| `#VEILIG` | `#SAFE`, `#ANTISCAM` | `#ANTIFRAUDE` |
| `#BLOKKEER` | `#BLOCK` | `#BLOQUER` |
| `#SCHERM_TIJD` | `#SCREEN_TIMEOUT` | `#DÉLAI_ÉCRAN` |
| `#SOS_NU` | `#SOS_NOW` | `#SOS_MAINTENANT` |
| `#RESTART` | `#RESTART` | `#REDÉMARRER` |
| `#RADIO_STOP` | `#RADIO_STOP` | `#ARRÊT_RADIO` |
| `#OPEN` | `#OPEN` | `#OUVRIR` |
| `#WEKKER` | `#ALARM` | `#RÉVEIL` |
| `#MEDICIJN` | `#MEDICATION`, `#MEDS` | `#MÉDICAMENT` |
| `#VOORRAAD` | `#STOCK` | `#STOCK` |
| `#AGENDA` | `#EVENT` | `#RDV`, `#RENDEZ-VOUS` |
| `#BERICHT` | `#MESSAGE` | `#MESSAGE` |
| `#HELDER` | `#BRIGHTNESS` | `#LUMINOSITÉ` |
| `#SLOT` | `#LOCK` | `#VERROU` |
| `#PIN` | `#PIN` | `#NIP` |

---

## 🛡️ 1. Safety & Location
Crucial for the senior's safety and immediate assistance.

| Command | Action | Situation |
|:---|:---|:---|
| **`#WAAR`** | Sends back a Google Maps link with the current GPS location. | Use this if the senior is lost or the phone is missing. |
| **`#SOS_NU`** | Directly starts the full emergency procedure (SMS + calling all SOS contacts). | Acute emergency where the senior cannot press the button. |
| **`#PING`** | Shows a large "ARE YOU OKAY?" button on the screen. | For a quick wellness check without disturbing them with a call. |
| **`#BEL_TERUG`** | Makes the senior's phone call your number immediately. | If the senior doesn't know how to call or is in panic. |
| **`#SPEAKER`** | Forces the loudspeaker ON for the next incoming call. | If the senior has trouble hearing the phone or holding it. |
| **`#VEILIG ON`** | Blocks all incoming calls from numbers not in the contacts (Anti-Scam). | To prevent harassment by telemarketers or scammers. |
| **`#BLOKKEER [nr]`**| Blocks a specific phone number. *Example: `#BLOKKEER 0612345678`* | Manually blocking a persistent harasser. |

---

## ⚙️ 2. System & Connectivity
Restore settings the senior may have changed by accident.

| Command | Action | Situation |
|:---|:---|:---|
| **`#WIFI ON/OFF`** | Enables or disables the WiFi receiver. | If WiFi was accidentally turned off. |
| **`#BT ON/OFF`** | Enables or disables Bluetooth. | Useful for hearing aid connectivity. |
| **`#STIL ON/OFF`** | Enables or disables "Do Not Disturb" (Silent Mode). | If the senior doesn't hear calls. |
| **`#VOLUME [0-10]`**| Sets ringtone volume (scale 0-10). *Example: `#VOLUME 10`* | If the senior repeatedly misses calls. |
| **`#VOLUME_MEDIA [0-10]`**| Sets music/radio volume. *Example: `#VOLUME_MEDIA 5`* | Remote volume adjustment for entertainment. |
| **`#HELDER [1-10]`** | Sets screen brightness (scale 1-10). *Example: `#HELDER 10`* | If the screen is too dark to read. |
| **`#SCHERM_TIJD [min]`**| Sets screen timeout (1, 2, 5, or MAX). *Example: `#SCHERM_TIJD 5`* | Keep screen on longer for easier reading. |
| **`#RESTART`** | Restarts the Senior Launcher app. | To resolve minor UI glitches remotely. |
| **`#UPGRADE`** | Installs the newest launcher version from GitHub (PIN needed). Replies at once, and again when it is installed, when the senior has to tap "Update", or if it failed. Waits if a call or SOS is going on. `#UPDATE_CHECK` does the same. | Keep the phone up to date without visiting. |

---

## 📱 3. UI & App Management
Adjust the interface to the senior's needs.

| Command | Action | Situation |
|:---|:---|:---|
| **`#LETTER [1-5]`** | Sets text size (1 is normal, 5 is huge). *Example: `#LETTER 4`* | Better readability for failing eyesight. |
| **`#THEMA [1-3]`** | 1: Classic, 2: High Contrast, 3: Light. *Example: `#THEMA 2`* | Improve visibility for visual impairments. |
| **`#SLOT ON/OFF`** | Locks or unlocks the settings button. | Prevents accidental configuration changes. |
| **`#PIN [code]`** | Changes the 4-digit security PIN. *Example: `#1234 #PIN 5678` (old PIN first)* | Update access for caregivers. |
| **`#OPEN [name]`** | Opens a specific app on the foreground. *Example: `#OPEN Photos`* | Help the senior find a specific function. |
| **`#NOTIFICATIES_WEG`**| Clears all active notifications from the status bar. | Remove confusing icons and popups. |

---

## 🗓️ 4. Planning & Medication
Manage the calendar and health remotely.

| Command | Action | Situation |
|:---|:---|:---|
| **`#MEDICIJN [time] [name]`**| Adds a daily medication reminder. *Example: `#MEDICIJN 08:30 Aspirin`* | Remote health management. |
| **`#VOORRAAD [name] [count]`**| Updates the number of remaining pills. *Example: `#VOORRAAD Aspirin 20`*| Tracking stock after refill. |
| **`#AGENDA [date] [time] [text]`**| Adds a calendar event. *Example: `#AGENDA 24-12 14:00 Dentist`* | Remote appointment scheduling. |
| **`#WEKKER [time] [label]`**| Sets a one-time or daily alarm. *Example: `#WEKKER 07:30 Wake up`*| Wake-up or task reminders. |
| **`#RADIO_STOP`** | Immediately stops any playing radio stream. | If the senior cannot find the stop button. |

---

## 🔍 5. Diagnostics & Status
Get insight into the device's state.

| Command | Response Content |
|:---|:---|
| **`#STATUS`** | Battery %, current volume, and silent mode status. |
| **`#INFO_PLUS`** | Free storage space and Android version (e.g., Android 16). |
| **`#PRIVACY`** | Status of critical permissions (GPS, SMS, Calling). |
| **`#LAATSTE_OPROEP`**| Details about the last incoming or missed call. |
| **`#AGENDA_VANDAAG`**| List of all appointments for today. |
| **`#WEKKERS_LIJST`** | Overview of all active alarms and medication times. |
| **`#APP_LIJST`** | List of the most used apps on the device. |
| **`#NETWERK`** | Provider name and connection type (4G/5G). |

---

## ✉️ 6. Messaging & Contacts
Manage the contact list remotely.

| Command | Action | Situation |
|:---|:---|:---|
| **`#BERICHT [text]`** | Shows a large popup message on the senior's screen. | *Example: `#BERICHT I will be there in 10 minutes!`* |
| **`#CONTACT [name] [nr]`**| Adds a new contact to the quick-dial list. | *Example: `#CONTACT John 0611223344`* |
| **`#VERWIJDER_CONTACT [name]`**| Removes a contact from the list. | *Example: `#VERWIJDER_CONTACT John`* |

---

## 🔦 7. Search & Tools

| Command | Action | Situation |
|:---|:---|:---|
| **`#ZOEK`** | The phone shouts "I am here!" and vibrates at maximum. | To find a lost phone nearby. |
| **`#LAMP ON/OFF`** | Turns the flashlight on or off. | Help the senior in the dark. |
| **`#LAMP_AUTO [min]`**| Turns flashlight on for X minutes. | *Example: `#LAMP_AUTO 5`* |
| **`#KNIPPER`** | Makes the flashlight blink 10 times. | A visual signal to find the phone. |

---

## 📬 Need help?
Send **`#HELP`** to the senior's phone to receive the most important codes directly on your own phone.
