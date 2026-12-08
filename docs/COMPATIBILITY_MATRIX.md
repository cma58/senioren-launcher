# Compatibiliteit Senioren Ecosysteem

Oud betekent de originele mains `eab0bf2` (Launcher) en `9e5411a` (Beheerder). Nieuw betekent de gekoppelde codecommits in [CROSS_REPOSITORY_STATUS.md](CROSS_REPOSITORY_STATUS.md). 'Broncontrole' inventariseert werkelijk gebruikte commandonamen en bekende invoerafwijkingen. Dat levert geen bewijs van sms-aflevering, Android-toestemming of veilige autorisatie.

| Launcher | Beheerder | Automatisch gecontroleerd | Fysieke verificatie |
| --- | --- | --- | --- |
| Oud | Oud | Alle 32 UI-commandonamen bestaan. Wifi, Bluetooth, stil, scambescherming en slot gebruiken afwijkende schakelwaarden. Oude Beheerder leest historisch volume en stil-modus onvolledig. | Open op Fold7 en A51. Neem de afwijkingen als referentie op. |
| Nieuw | Oud | Alle 32 UI-commandonamen bestaan. Nieuwe Launcher accepteert AAN/UIT en ON/OFF. Oude antwoordparser heeft dezelfde beperkingen. | Open op beide toestellen. |
| Oud | Nieuw | Alle 32 UI-commandonamen bestaan. Nieuwe Beheerder stuurt AAN/UIT en zijn JVM-parser is getoetst op gedeelde historische antwoordvormen. | Open op beide toestellen. |
| Nieuw | Nieuw | Alle 32 UI-commandonamen bestaan. Launcher produceert de gedeelde statusfixtures, Beheerder parseert die en aanvullende locatie-/SOS-gevallen. | Open op beide toestellen. |

## Gezamenlijke praktijktest

Voer elke combinatie uit met beide testtoestellen, gecontroleerde simnummers en fictieve gegevens. Noteer Android en One UI, rolstatus, pakket-ID, ondertekening, beide commits en testuitkomsten. Test verzendrichting op beide toestellen en controleer multi-SIM en landcodes.

- **Rollen en installatie** — Historische en test-APK naast elkaar. Op de seniorentelefoon heeft één Launcher tegelijk de rollen HOME, SMS en DIALER. Controleer wisselen, intrekken, terugzetten en behoud van testprofieldata.
- **Basisverkeer** — Bevestiging, afwijzing, verkeerd afzendernummer, dubbele berichten, multipart en verlies van ontvangst wanneer Beheerder gesloten is. Gebruik alleen eigen testcontacten.
- **Status en instellingen** — Batterij, systeeminformatie, volume, stil-modus, wifi/Bluetooth-systeembeperkingen, lokale PIN en beheerknoppen.
- **Veiligheid en zorg** — Gecontroleerde SOS-bel-/sms-poging, locatie aanwezig of afwezig, contactwijzigingen, medicatie, voorraad, agenda en wekkers.
- **Update/migratie** — Test-Launcher antwoordt dat OTA is uitgeschakeld. Voor productie valideer APK, certificaat, versie, gegevensmigratie en herstelpad voordat een update wordt aangeboden.

Gevoelige opdrachten in v0 vereisen een afbouwbesluit per recht. De vier oude/nieuwe combinaties moeten helpen migreren. Zie [protocolcontract](PROTOCOL_SPECIFICATION.md).
