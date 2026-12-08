# Senioren Ecosysteem — sms-protocolcontract

Dit is de canonieke contractbron in de Launcher-repository. De Beheerder verwijst naar deze bron. De bestaande draadversie heet hier **v0**. Berichten bevatten geen versienummer. Versie **v1** is een ontwerpdoel. [Compatibiliteit](COMPATIBILITY_MATRIX.md) · [Testuitvoering](INTEGRATION_TESTS.md)

## Transport, autorisatie en fouten

De Beheerder stuurt gewone sms aan het ingestelde seniornummer. De Launcher ontvangt via de Android-SMS-rol en autoriseert alle onderstaande commando's met het volledige afzendernummer van een gemarkeerd SOS-contact. De historische Launcher kon een overeenkomst op een nummersuffix accepteren. De Beheerder op de ontwikkeltak voegt sms-delen binnen één Android-broadcast samen en toont alleen berichten van het genormaliseerde, ingestelde Launcher-nummer. Gebruik liefst internationale nummers met landcode. Android bepaalt sms-routering en gekozen sim. Sms bevat leesbare inhoud en het afzendernummer levert geen cryptografisch bewijs.

Voor gewone commando-antwoorden voegt Launcher `Sionro Remote:\n` toe. Uitkomsten zijn Nederlandstalige tekst, vaak met ✅ of ❌. Een samengestelde sms met meerdere #-opdrachten kan meerdere regels opleveren. De huidige parser splitst op iedere `#`, ook in vrije tekst. De LAUN-opdrachten worden als één opdracht behandeld. Hoofdlettergevoeligheid van argumentextractie verschilt per handler. Gebruik de namen uit onderstaande tabel. Onbekende of geweigerde afzenders krijgen geen antwoord. Ook onbekende commando's kunnen stil blijven. Bij bepaalde runtimefouten kan het antwoord uitblijven. Een bevestiging betekent zo nodig 'poging gestart'. Android en de provider bepalen de feitelijke uitvoering of aflevering.

De foutcategorieën hieronder zijn testlabels voor v0, geen letterlijke draadcodes. `ARG` = ongeldige invoer, `RECHT` = machtiging/rol geweigerd, `AFWEZIG` = gevonden resultaat of hardware ontbreekt, `ANDROID` = systeemactie geweigerd of mislukt, `STIL` = resultaat kan ontbreken. Iedere rij heeft dezelfde v0-autorisatie **SOS-contact**. Voor v1 moet iedere rij een expliciet capability-recht krijgen.

| Commando | Argumenten | Antwoordstructuur | Foutcategorieën |
| --- | --- | --- | --- |
| `#WAAR` | Geen | Locatieveld met Maps-URL en decimale coördinaten | RECHT, AFWEZIG |
| `#SPEAKER` | Geen | Bevestiging luidspreker bij volgend gesprek | STIL |
| `#WIFI` | AAN/UIT; nieuwe Launcher ook ON/OFF | Wifi-status of weigering | ARG, ANDROID |
| `#BT` | AAN/UIT; nieuwe Launcher ook ON/OFF | Bluetooth-status of weigering | ARG, RECHT, AFWEZIG, ANDROID |
| `#BLUETOOTH` | Alias voor #BT | Zie #BT | ARG, RECHT, AFWEZIG, ANDROID |
| `#STIL` | AAN/UIT; nieuwe Launcher ook ON/OFF | Bevestiging stil-modus | ARG, RECHT, ANDROID |
| `#BEL_TERUG` | Geen | Bevestiging belpoging naar afzender | RECHT, ANDROID |
| `#UPDATE_CHECK` | Geen | Bevestiging start; test-APK meldt updates uitgeschakeld | ANDROID, STIL |
| `#PRIVACY` | Geen | Privacy Status met GPS, SMS en BEL | STIL |
| `#LETTER` | Niveau 1–5 | Bevestiging gekozen niveau | ARG of standaardwaarde |
| `#THEMA` | Thema, zie launcherhandler | Bevestiging thema | ARG of standaardwaarde |
| `#APP_LIJST` | Geen | Apps, kommagescheiden | AFWEZIG, STIL |
| `#VERWIJDER_CONTACT` | Contactnaam | Verwijderd of niet gevonden | ARG, AFWEZIG |
| `#NOTIFICATIES_WEG` | Geen | Bevestiging wisactie | RECHT, STIL |
| `#INFO_PLUS` | Geen | Info, batterij, vrije opslag en Android-versie | STIL |
| `#VEILIG` | AAN/UIT; nieuwe Launcher ook ON/OFF | Anti-scam aan/uit | ARG |
| `#BLOKKEER` | Telefoonnummer | Bevestiging blokkade | ARG |
| `#SCHERM_TIJD` | 1, 2, 5 of MAX; huidige interpretatie wijkt af van minuutlabels | Bevestiging schermtijd | RECHT, ANDROID |
| `#LAATSTE_OPROEP` | Geen | Laatste oproep met naam, nummer, type | RECHT, AFWEZIG |
| `#SOS_NU` | Geen | Bevestiging startprocedure; afzonderlijke SOS-sms'en en belpoging | RECHT, ANDROID, STIL |
| `#RESTART` | Geen | Bevestiging herstartpoging | ANDROID, STIL |
| `#AGENDA_VANDAAG` | Geen | Agenda met regels of 'Geen afspraken vandaag' | RECHT |
| `#WEKKERS_LIJST` | Geen | Wekkers met regels of 'Geen actieve wekkers' | STIL |
| `#VOLUME_MEDIA` | Niveau 0–10 | Bevestiging mediavolume | ARG of standaardwaarde, ANDROID |
| `#NETWERK` | Geen | Netwerk met provider en type | STIL |
| `#RADIO_STOP` | Geen | Bevestiging radiostop | ANDROID, STIL |
| `#OPEN` | Appnaam | Bevestiging start of app niet gevonden | ARG, AFWEZIG, ANDROID |
| `#WEKKER` | HH:mm [label] | Bevestiging tijd | ARG, ANDROID |
| `#MEDICIJN` | HH:mm naam-zonder-spaties [dosis] | Bevestiging toegevoegd | ARG, ANDROID |
| `#VOORRAAD` | naam-zonder-spaties aantal | Bevestiging voorraad | ARG, AFWEZIG |
| `#AGENDA` | DD-MM HH:mm titel | Bevestiging afspraak | ARG, RECHT, ANDROID |
| `#STATUS` | Geen | Status, `🔋 n%`, `🔊 Vol: n/15` of `🔕 Vol: n/15`, DND | STIL |
| `#STAPPEN` | Geen | Stappen vandaag en afstand | STIL |
| `#BERICHT` | Vrije tekst | Bevestiging meldpoging | ARG, ANDROID |
| `#PING` | Geen | Bevestiging checkmelding | ANDROID |
| `#FLASH` | AAN/UIT of ON/OFF | Bevestiging zaklamp | AFWEZIG, ANDROID |
| `#FLASHLIGHT` | Alias voor #FLASH | Zie #FLASH | AFWEZIG, ANDROID |
| `#CONTACT` | naam-zonder-spaties nummer | Bevestiging toegevoegd | ARG |
| `#HELDER` | Niveau 1–10 | Bevestiging helderheid | ARG of standaardwaarde, RECHT, ANDROID |
| `#VOLUME` | Niveau 0–10 | Bevestiging belvolume | ARG of standaardwaarde, ANDROID |
| `#SLOT` | AAN/UIT; nieuwe Launcher ook ON/OFF | Instellingen open/dicht | ARG |
| `#PIN` | Vier ASCII-cijfers op de nieuwe Launcher | Bevestiging PIN gewijzigd | ARG |
| `#LAMP_AUTO` | Minuten, met standaardwaarde | Bevestiging duur | ARG of standaardwaarde, ANDROID |
| `#LAMP` | AAN/UIT of ON/OFF | Bevestiging zaklamp | AFWEZIG, ANDROID |
| `#KNIPPER` | Geen | Bevestiging knipperen | AFWEZIG, ANDROID |
| `#HULP` | Geen | Losse hulp-sms'en en bevestiging | STIL |
| `#HELP` | Alias voor #HULP | Zie #HULP | STIL |
| `LAUN_GELUID` | Geen | Bevestiging maximaal volume | ANDROID |
| `LAUN_ZOEK` | Geen | Bevestiging zoekalarm | ANDROID |

Ongevraagde meldingen vanuit de Launcher zijn gewone sms zonder het antwoordprefix. SOS kan een locatie-URL delen. Medicatie kan een gemiste dosis en medicatienaam bevatten. Automatische lage-batterij-sms is onafgewerkt. Beheerder heeft een apart UI-subset van de commandolijst en parseert onder meer batterij, volume, stil-modus, locatie, privacy, agenda, wekkers, netwerk en oproepinformatie. Andere bevestigingen hebben nog geen afzonderlijk veld. V0 heeft geen betrouwbare correlatie tussen aanvraag en antwoord.

## Gedeelde implementatie en migratie

Gebruik dit bestand voor documentatie en de projectoverstijgende commandocontrole. `protocol/legacy-replies.tsv` bevat de fictieve v0-fixtures die de Beheerder-parser kan testen. Een los versiegebonden Kotlin/JVM-artifact met Android-onafhankelijke commandotypen, codec en testvectoren heeft de voorkeur zodra v1 concreet is. Publiceer het als apart artifact vanuit een originele repository en pin dezelfde versie in beide builds. Houd Android-rollen, SmsManager/ContentProviders en toestemming in de twee apps. Vermijd een Git-submodule die tijdens iedere Android-build een tweede branch nodig heeft.

Ontwerp v1 rond gecontroleerde lokale koppeling per mantelzorger, expliciete rechten, intrekking en een protocolversie die onderdeel is van het geauthenticeerde bericht. Onderzoek een gevestigde beveiligde transportimplementatie, bijvoorbeeld TLS 1.3 voor een optioneel online kanaal. Gebruik een gecontroleerde cryptografische bibliotheek voor sleutelbeheer en eventuele berichtversleuteling. Houd sleutels waar ondersteund in Android Keystore. Ontwerp request-ID, verloopmoment, herhalingsbescherming, verlies en intrekking gezamenlijk. Een lokale PIN is een afzonderlijk mechanisme met poginglimieten en fysiek herstel, geen sms-geheim. Telegram is geen voorwaarde.

Activeer v1 alleen na expliciete pairing en test rotatie, verlies en intrekking. Schakel gevoelige v0-opdrachten vervolgens gecontroleerd uit na een vooraf aangekondigde overgang. Downgrade mag nooit automatisch terugvallen op onbeveiligde gevoelige opdrachten. V1 blijft onbeproefd totdat authenticatie-, versleutelings-, replay- en migratietests slagen.

### Acceptatiecriteria voor v1

1. **Koppeling** — De senior of een bevoegd persoon start koppeling lokaal en bevestigt de nieuwe mantelzorger op het seniortoestel. Gebruik een gecontroleerde korte uitnodiging en de geauthenticeerde sessie van het gekozen transport. Registreer een afzonderlijke identiteit en toegestane acties per mantelzorger.
2. **Opdracht en antwoord** — Ontwerp de gedeelde codec rond protocolversie, aanvraag-ID, doelidentiteit, commandotype en getypeerde argumenten. Antwoorden dragen dezelfde aanvraag-ID en één machineleesbaar resultaat. Voorlopige resultaatcategorieën zijn `INVALID_ARGUMENT`, `AUTH_REQUIRED`, `FORBIDDEN`, `EXPIRED`, `REPLAYED`, `UNSUPPORTED_VERSION` en `UNAVAILABLE`. V0 gebruikt deze codes niet.
3. **Uitvoering** — Valideer de geauthenticeerde identiteit, toestemming, positie in de toestandsmachine, geldigheid en request-ID vóór bijwerkingen. Schrijf request-ID en uitvoerstatus duurzaam per relatie weg zodat herhaalde aflevering of procesherstart geen tweede zorgactie veroorzaakt. Test confusie tussen twee gekoppelde mantelzorgers en tussen twee senioren.
4. **Intrekking en herstel** — De senior kan lokaal één beheerder intrekken. Het doeltoestel weigert daarna ook nog in de wachtrij staande opdrachten van die identiteit. Vervanging van een toestel of sleutel vereist opnieuw koppelen. Houd PIN-terugstelling en intrekking beschikbaar zonder een externe berichtendienst.
5. **Gegevens en observatie** — Bewaar alleen wat nodig is voor koppeling, beveiligingsstatus en gekozen auditretentie. Verwijder commando-inhoud, nummers, coördinaten, authenticatiegegevens en PIN's uit diagnostiek. Test tokenverlies, toestelherstel, sleutelrotatie, klokafwijking en veilig gedrag bij offlinegebruik.
