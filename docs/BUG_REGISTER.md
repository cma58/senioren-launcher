# Bugregister

P0 blokkeert een stabiele productieversie. P1 vraagt herstel of testbewijs vóór brede ingebruikname. P2 is onderhoud. De onderstaande bevindingen zijn bronbevindingen tenzij [TEST_RESULTS.md](TEST_RESULTS.md) uitvoering aantoont.

| ID | Prioriteit | Bevinding | Status en volgende stap |
| --- | --- | --- | --- |
| CI-01 | P0 | Historische workflow publiceert een debug-APK op main-push en handmatige uitvoering. | Hersteld op de ontwikkelingsbranch. Nieuwe workflow bouwt, test en uploadt alleen een Actions-artifact. |
| SEC-01 | P0 | SOS-contactstatus is de enige sms-autorisatie voor gevoelige lees- en schrijfcommando’s. | Open. Gecontroleerde pairing, authenticatie, anti-replay, rate limiting en compatibele overgang met beheerder. |
| SEC-02 | P0 | Geëxporteerde startactiviteit leest interne navigatie-extra’s en kan alarm- en vergrendelschermgedrag activeren. | Open. Scheid publieke intentafhandeling van interne alarmnavigatie en toets rol-, bel- en alarmstromen. |
| DB-01 | P0 | Room v9 gebruikt destructieve fallback en heeft geen geëxporteerde schema’s. Historische upgrades kunnen gebruiksdata verwijderen. | Open. Reconstrueer werkelijk uitgeleverde schema’s en test datahoudende migraties met fixtures. |
| SOS-01 | P0 | Locatie-servicetype kan zonder toepasselijke rechten worden geweigerd. Locatie ophalen kon de rest van SOS onbeperkt ophouden. | Fallback naar servicetype specialUse toegevoegd bij locatiebeperking. Locatiebudget vijf seconden. Eind-tot-eind op Samsung staat open. |
| BOOT-01 | P0 | Een geweigerde achtergrondstart van valdetectie/stappenteller breekt herstel van medicatiealarmen en wekkers af. | Hersteld voor de gedocumenteerde startuitzonderingen. Test herstart onder batterijbeperkingen. |
| MED-01 | P0 | Medicatie-alarmreceiver start asynchroon Room-, alarm- en meldwerk zonder de broadcastlevensduur te verlengen. | Hersteld met goAsync/finish. Koude processtart en escalatie op toestel toetsen. |
| UPD-01 | P0 | Update kiest eerste APK, vergelijkt tags alleen op ongelijkheid en controleert APK-identiteit niet vooraf. Receiver volgt geen eigen download-ID. | Open. Pin update-identiteit, controleer pakket/certificaat/versie en koppel completion aan de eigen taak. Verifieer officiële signing en expliciete toestemming. |
| PIN-01 | P0 | Sms kon een nieuwe PIN opslaan die de numerieke viercijferige instellingeninvoer niet accepteert. | Nieuwe sms-PIN beperkt tot vier ASCII-cijfers. Bestaande waarden vragen gecontroleerde migratie of herstel. |
| PIN-02 | P1 | Standaard-PIN, gewone DataStore-opslag, geen centrale poginglimiet en sms-herstel via nummervergelijking. | Open. Ontwerp opslag, poginglimiet en veilige recovery samen met SEC-01. |
| SMS-01 | P1 | Oude suffixvergelijking kon verschillende internationale nummers gelijkstellen. | Volledige vergelijking op herstartbranch. JVM-dekking toegevoegd. Werkelijke Android-nummermetadata en dual-SIM/roaming open. |
| SMS-02 | P1 | Beheerder stuurt ON/OFF. Launcher vroeg AAN/UIT of behandelde onbekende invoer als schakelactie. | Aliassen en invoervalidatie voor wifi, Bluetooth, stil, scambescherming en slot toegevoegd. Android kan wifi/BT weigeren. |
| SMS-03 | P1 | Een runtime-uitzondering in sms-afstandsverwerking kon het launcherproces stoppen. | Receiver vangt runtimefouten op en logt type zonder inhoud. Per-commando-isolatie en time-outs open. |
| ADM-02 | P1 | De statusparser van de beheerder verwacht een numerieke waarde direct na het volume-icoon en een apart stil-veld. De launcher gebruikt een tekstlabel en levert geen apart stil-veld. | Open. Leg beide formaten vast in contracttesten en controleer multipartantwoorden. |
| SMS-04 | P1 | Prefixparser en splitsing op elke # maken vrije tekst en argumenten ambigu. Schermtijdcode wijkt af van labels. | Open. Catalogus met exacte commandonamen, argumenttypes, versiebeheer en contracttesten. |
| ADM-01 | P1 | Beheerder verwerkt losse sms-delen, logt inhoud en nummer, filtert antwoorden niet op ingestelde afzender en gebruikt een geëxporteerde interne broadcast. | Open in aparte repository. Scopereview prioriteren vóór secure pairing. |
| PERM-01 | P1 | Ruime rechten voor apps, overlay, installatie, full-screen, exacte alarmen en back-up. CalendarReminderReceiver bewaart agenda-oppervlak. | Open. Test per functie en Android-versie welke rechten nodig zijn. |
| FGS-01 | P1 | Samsung-achtergrondbeleid, Activity-start uit achtergrond, inkomend belscherm en exacte alarmen kunnen verschillen per versie. | Open. Praktijktest op Fold7/A51 met en zonder toestemmingen. |
| PRIV-01 | P1 | Documentatie noemde versleutelde sms en uitsluitend lokale gegevensverwerking, terwijl onder meer weer en back-up extern kunnen zijn. | Hoofdteksten gecorrigeerd. Toets overige schermteksten, gevoelige meldingen, telemetrieclaims en netwerkgedrag. |
| BAT-01 | P1 | Automatische sms bij lage batterij is een placeholder. | Open. Drempel, achtergrondregistratie en ontdubbeling ontwerpen en testen. |
| MMS-01 | P1 | De WAP-receiver logt alleen terwijl de app de SMS-rol kan overnemen. | Open. Maak de scope van MMS-ondersteuning expliciet en controleer gedrag als standaard sms-app. |
| QA-01 | P1 | Historische bron bevatte geen actieve unit- of instrumentatietests. | Eerste regressies toegevoegd. Kernflows en migratietests staan open. |
| LINT-01 | P1 | De eerste lint-run gaf ongeldige notification-channelwaarden, permissiefouten en ontbrekende vertalingen. | Technische correcties en vertalingen toegevoegd. Tweede lint-run had 0 fouten, 92 waarschuwingen en 3 hints. Warnings worden in de vervolgreview opgevolgd. |
| LIC-01 | P1 | Licentiebestand verwijst naar de volledige GPL-tekst. Asset- en dependency-notices en productiecertificaat onbevestigd. | Open vóór officiële distributie. |
| DOC-01 | P2 | Commandohandleidingen op 0.8.5, enkele claims en voorbeelden lopen uiteen. | Open. Synchroniseer handleidingen met geteste contracten. |
| ARCH-01 | P2 | Historische Desktop-kopie, grote receiver en schermbestanden maken onderhoud foutgevoeliger. | Open. Migreer incrementeel en dek gedrag af vóór opruiming. |

## Gezamenlijke opvolging

De Beheerder-paden voor afzenderfilter, interne broadcast, multipart en statusinterpretatie zijn aangepast. P0 voor cryptografische pairing, rechten, anti-replay en intrekking blijft gezamenlijk open. De Launcher-testvariant gebruikt een eigen pakket-ID en schakelt productie-updates uit. Zie [Beheerder-bugregister](https://github.com/cma58/SeniorenBeheerder/blob/develop/ecosystem-20261208/docs/BUG_REGISTER.md) en de [matrix](COMPATIBILITY_MATRIX.md).
