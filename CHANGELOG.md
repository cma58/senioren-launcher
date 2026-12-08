# Wijzigingen Senioren Launcher

## In ontwikkeling — fase 0, december 2026

- Herstart vanaf oorspronkelijke versie 0.8.8. Volledige internationale sms-afzendervergelijking vervangt vergelijking van de laatste negen cijfers. Een geweigerde afzender verschijnt zonder telefoonnummer in de waarschuwing.
- Schakelaars in sms-afstandsbeheer accepteren AAN/UIT en ON/OFF. De launcher meldt een Android-weigering van wifi, Bluetooth of stil-modus. Een nieuwe PIN via sms moet vier cijfers bevatten. JVM-regressies dekken nummer- en argumentverwerking.
- Een geweigerde achtergrondstart van sensormonitoring bij opstarten onderbreekt het herstel van medicatiealarmen en wekkers niet langer.
- Medicatiealarmen houden de broadcast open tot de achtergrondverwerking klaar is.
- SOS kan zonder locatietoegang doorgaan en wacht maximaal vijf seconden op een locatie. De notificatie geeft aan dat de app de SOS-contacten probeert te bereiken.
- GitHub Actions voert debugbuild, unit-tests en lint uit. De debug-APK wordt een tijdelijk workflowartifact.
- Telefonie, netwerkstatus en locatie vallen gecontroleerd terug bij geweigerde machtigingen. Alarm- en kalenderkanalen gebruiken ondersteunde notificatieprioriteit.
- De zes bestaande talen hebben nu dezelfde resourcekeys voor kernlabels en het privacyscherm.
- Privacy- en beheerderdocumentatie verduidelijken sms, weer, apparaatback-up en werkelijke SOS-bestemming. De herstartdocumentatie bevat de audit, prioriteiten, resultaten en overdracht.

## 0.8.8 — oorspronkelijke bèta

- Sms-afstandsbeheer, Android 14+-foregroundservices en privacyteksten bijgewerkt. Compose-correcties en documentatie volgden op main.
- Kijk voor releasedata en historische versies op [GitHub Releases](https://github.com/cma58/senioren-launcher/releases).

## Ecosysteemuitbreiding — in ontwikkeling

- Launcher en Beheerder delen voortaan ontwikkelregels, protocolcontract en regressiefixtures.
- Launcher-debug installeert als `com.seniorenlauncher.debug` en gebruikt een eigen FileProvider-authority. Productie-updates zijn in deze variant uitgeschakeld.
- De gezamenlijke test bouwt beide revisies, controleert vier broncombinaties en vergelijkt de statusproducent met de Beheerder-parser.
