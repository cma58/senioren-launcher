# Testresultaten — fase 0

## Geteste referenties en bouwomgeving

- Historische build [30816375789](https://github.com/cma58/senioren-launcher/actions/runs/30816375789) had conclusie `success` op main-commit `eab0bf21a85f43b8b15ad8a7f99d90c64f6e4282` met oude assembleDebug- en releaseworkflow.
- PR #4 begon op `ec978a23e230aabaa4df7ffb45993c82c6245d63`. De laatste app-bronrevisie voor de tweede bouwronde is `6e88556`.
- Cloud startte zonder Android SDK. SDK-platform 36, build-tools 36.0.0 en platform-tools zijn geïnstalleerd in de lokale werkruimte. De gedownloade Gradle 9.4.1-zip heeft dezelfde SHA-256 als de wrapperdistributie. De daemon gebruikt JetBrains JDK 21.0.10.
- Wrapperpoging gaf `Connection refused`. Een expliciete proxy herstelde verbinding. De JetBrains-daemon kon daarna de Foojay-plugin pas ophalen met de vertrouwde systeemtruststore. De uiteindelijke opdracht gebruikte `:app:assembleDebug :app:testDebugUnitTest :app:lintDebug`, via SDK 36 en een lokale heaplimiet. Voor de tweede ronde is de geverifieerde zip in de wrappercache geplaatst en is `./gradlew` gebruikt.
- ADB `devices -l` gaf een lege lijst. Er is geen `/dev/kvm` voor een versnelde emulator. Er zijn geen resultaten voor fysieke toesteltests.

## Resultaten

| Controle | Eerste Cloud-rondgang |
| --- | --- |
| `:app:assembleDebug` | Geslaagd, ook al faalde de gecombineerde aanroep later op lint. |
| `:app:testDebugUnitTest` | 6 geslaagd, 0 mislukt, 0 overgeslagen. |
| `:app:lintDebug` | Mislukt met 26 fouten, 92 waarschuwingen en 3 hints. Errors betroffen runtime-rechten voor telefoon en locatie, ongeldige notification-channel-importance en ontbrekende vertalingen. |
| Workflowconfiguratie | actionlint 1.7.7 geslaagd. |

## Tweede Cloud-rondgang

`./gradlew --continue :app:assembleDebug :app:testDebugUnitTest :app:lintDebug` eindigde met `BUILD SUCCESSFUL` in 2m 21s. De APK en alle zes JVM-tests slaagden. Lint rapporteerde 0 fouten, 92 waarschuwingen en 3 hints. Onder de resterende waarschuwingen vallen ontvangeractiecontroles, geëxporteerde radioservice, gebruik van het eigen telefoonnummer, een mogelijke contextreferentie in de wekker-ViewModel, compatibiliteitsadvies en afhankelijkheidsversies. Het volledige rapport verschijnt als Actions-artifact. Relatieve links in de acht projectdocumenten en 19 resourcekeys in elk van zes locales zijn gecontroleerd. `apksigner verify` bevestigde de lokale debughandtekening. Het pakket is `com.seniorenlauncher` versie `0.8.8` (15) met minSdk 26 en targetSdk 36.

| Controle | Waarde |
| --- | --- |
| SHA-256 lokaal debugbestand | `129a81d68340e389e3f2f2012a1b6e7635650edeb0ad150292f4ed383762efee` |
| SHA-256 lokaal debugcertificaat | `cca52d06cf5cb60c08b75daac973ad767eac392199455863c5b1302afe3987dd` |
| SHA-256 historisch debugcertificaat | `6c0e817ecf35e90da4678e89218e918d331a7d017ceee295bbd885722f06059e` |

De lokale test-APK kan door het certificaatverschil de historische GitHub-APK niet ter plaatse bijwerken. Gebruik voor toesteltests een lege testinstallatie of een afzonderlijk testprofiel. Actions genereert uit dezelfde bron een eigen debugartifact met de sleutel van de runner.

## GitHub Actions

De eerste workflows op `4b204f8` haalden de buildstap niet. De runner had geen `sdkmanager` op PATH. De workflow stelt de SDK-tools en pakketten nu expliciet in via `android-actions/setup-android`. De uitslag van de volgende run is te volgen bij de PR-checks. [Mislukte run](https://github.com/cma58/senioren-launcher/actions/runs/47959515359) · [PR-checks](https://github.com/cma58/senioren-launcher/pull/4/checks)

## Regressiedekking

`SmsCommandInputTest` dekt internationale invoer met `+`, `00`, koppeltekens, spaties en niet-afbrekende spaties, verschillende landen met identiek lokaal nummer, ontbrekende SOS-contacten, ongeldig formaat, landskeuze en het nationale formattercontract, NL- en EN-schakelargumenten en de numerieke instellingen-PIN. De nationale formatter is in deze JVM-tests vervangen door expliciete verwachtingen. Werkelijke Android-metadata en telephony-routing horen bij de toestelmatrix.

## Toestelmatrix

Noteer per run appversie/commit, Android en One UI, rolstatus, simconfiguratie en exacte alarm-/notificatierechten. Alle onderstaande rijen hebben status **open** op zowel Galaxy Z Fold7 als Galaxy A51. Gebruik eigen testcontactsims en fictieve zorggegevens.

| Volgorde | Scenario | Verwacht resultaat |
| --- | --- | --- |
| 1 | Schone installatie en herstart. HOME/SMS/DIALER toestaan, weigeren en terugwinnen. | Setup blijft navigeerbaar, behoudt keuzes en toont relevante beperkingen. |
| 2 | Debugtoestel met test-SOS-contact. Met en zonder locatierecht, gps-fix en mobiele data. | Aftelpad, sms met locatie indien beschikbaar en belpoging naar eerste contact. Annulering stuurt geen alarm. |
| 3 | Senioren Beheerder en launcher met eigen nummers. Volledige nationale en internationale varianten, andere sim/roaming en geweigerde afzender. | Bij erkende afzender juist antwoord via provider. Testonderwerpen zijn PING, STATUS, stille modus, agenda, locatie en PIN. |
| 4 | Medicatie, alarm, snooze en dagagenda na reboot, bij ingetrokken rechten en batterijbeperking. | Meldingen verschijnen passend bij rechten. Sensorstart verhindert herstel van alarmen niet. |
| 5 | Inkomend/uitgaand gesprek, caller UI, weigeren, terugbellen, sms en mms. | Standaardrollen werken en keuzeschermen blijven beschikbaar zonder rol. |
| 6 | Valdetectie met gesimuleerde sensorbeweging en annulering, stappen en batterijtest. | Gecontroleerde meldingen, dagelijks tellerherstel en correcte fallback zonder sensor. |
| 7 | Fold7 dicht/open, A51 in portret, grote systeemlettergrootte, TalkBack en weinig licht. | Tegels, dialogs, tekst en essentiële labels blijven bereikbaar en verstaanbaar. |
| 8 | Offline notities, foto's, zaklamp en weer/radio bij wegvallend netwerk. | Lokale functies blijven beschikbaar en netwerkfuncties geven bruikbare feedback. |
| 9 | Upgrade vanuit oudere databaserevisies en officieel ondertekende distributie. | Afspraken, contacten, medicijnen, notities en wekkers behouden. Certificaten en versies stemmen overeen. |

## Gezamenlijke ecosysteemronde

Op `c964e23` slaagden de Launcher-debugbuild en zeven JVM-tests, waaronder de contracttest met twee statusvectoren. Op Beheerder `1166d3a` slaagden de debugbuild en vier JVM-tests. De Beheerder-contracttest verwerkte zes gedeelde antwoordvectoren. De vier oude/nieuwe broncombinaties zijn gecontroleerd voor 32 UI-commandonamen. De [gezamenlijke CI](https://github.com/cma58/senioren-launcher/pull/4/checks) volgt deze broncombinaties en bouwt beide nieuwe apps.

| Getoetste debugvariant | Package-ID | Lokale APK SHA-256 |
| --- | --- | --- |
| Launcher 0.8.8-dev | `com.seniorenlauncher.debug` | `f742e838d1269dc7451e489b806805e400c391aa77999dc63ad5f6de58ce8bd0` |
| Beheerder 1.0-dev | `com.example.seniorenbeheerder.debug` | `e7b0704ca14e678590144079b2ae14b3dc04120aa1bb49244646521e56cc7fa1` |

De ondertekening en labels zijn afgelezen uit de twee APK's. Launcher heeft in het gemergede debugmanifest `com.seniorenlauncher.debug.fileprovider`, schakelt de OTA-receiver uit en behoudt de HOME-, SENDTO- en DIAL-filters. De Beheerder gebruikt geen eigen FileProvider en ontvangt via de beveiligde SMS_RECEIVED-receiver. ADB toonde geen aangesloten toestellen. De [fysieke matrix](COMPATIBILITY_MATRIX.md) blijft open. Zie het [revisieregister](CROSS_REPOSITORY_STATUS.md) voor de gekoppelde PR's.

### Definitieve gekoppelde lokale run

`scripts/test_ecosystem.sh` slaagde voor Launcher `159a975` en Beheerder `210c2bc`. Het Beheerder-appgedeelte is `1672ba7`, de Launcher-appcode is `2e01c8b`. De opdracht bevestigde vier bronparen, beide builds, de JVM-/contracttests en beide gemergede debugmanifests. De Beheerder-instrumentatie-APK is apart gecompileerd. Beide lint-taken slaagden. Launcher rapporteerde 0 fouten, 93 waarschuwingen en 3 hints. Beheerder rapporteerde 0 fouten, 26 waarschuwingen en 4 hints. De eerdere Beheerder-lintfouten zijn vastgelegd in de [Beheerder-testresultaten](https://github.com/cma58/SeniorenBeheerder/blob/develop/ecosystem-20261208/docs/TEST_RESULTS.md).

De hashes in de bovenstaande tabel horen bij de eerste ecosysteemronde. De uiteindelijke lokale Launcher-APK heeft SHA-256 `8649be2a06f4b48d12e6ade166f745c7b24f71aa269c0b7f25018b4aa81c5964`. De uiteindelijke lokale Beheerder-APK heeft SHA-256 `8d333107e1fdc8e7f9e89d54c60e50555702d1b394e801c99214c4df7fdc7ab7`. Beide APK's zijn geverifieerd met APK Signature Scheme v2.
