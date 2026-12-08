# Beveiligingsaudit — fase 0

De audit is een defensieve broncontrole van de actieve launcher, de originele Git-geschiedenis en het gedeelde sms-contract. Er zijn geen productiegegevens of ondertekeningssleutels gebruikt. Bevindingen en prioriteit staan in [BUG_REGISTER.md](BUG_REGISTER.md).

## Componenten en machtigingen

| Component | Grens in het manifest | Aanpak |
| --- | --- | --- |
| MainActivity | Exporteert HOME, LAUNCHER, DIAL, SENDTO en SEND. Kan boven vergrendelscherm worden getoond. | Publieke Android-rollen behouden en interne navigatie-extra’s achter een interne ingang plaatsen. Review activiteiten die gevoelige informatie tonen bij vergrendeling. |
| SmsReceiver | Export met `BROADCAST_SMS`. De receiver verwerkt `SMS_DELIVER`. | Android beperkt toegang tot de broadcast. Nummervergelijking blijft een losse autorisatiegrens. |
| MmsReceiver en HeadlessSmsSendService | Export met `BROADCAST_WAP_PUSH` en `SEND_RESPOND_VIA_MESSAGE`. | Rollen, providers en minimale machtigingen toetsen. |
| SeniorInCallService en NotificationListener | Export met `BIND_INCALL_SERVICE` en `BIND_NOTIFICATION_LISTENER_SERVICE`. | Beperk zichtbaarheid van oproepen en notificaties bij vergrendeling en toets rolverlies. |
| UpdateReceiver, CalendarReminderReceiver, BootReceiver | Export zonder expliciete zendermachtiging in manifest. Boot controleert acties. CalendarReminderReceiver is direct-boot-aware. | Bescherm entrypoints en valideer de herkomst en ID van downloads of agenda-events. Toets gedrag vóór ontgrendeling. |
| RadioService | Export als Media3-sessieservice. | Beperk controllers tot ondersteunde mediaclients en verifieer headset-, notificatie- en lockscreenbediening. |
| SOS, valdetectie, stappen, batterij- en alarmreceivers | Interne componenten. SOS, valdetectie en stappen gebruiken foregroundtypes. | Verifieer Android 14+ startregels, ontbrekende rechten en Samsung-energiebeleid. |
| FileProvider | Intern, met tijdelijke URI-grants. | Beperk deelbare paden en controleer grants per functie. |

Rechten omvatten sms, oproeplog, locatie, kalender, telefoon/contacten, media, camera, fysieke activiteit, meldingen, alarmen, package discovery/installer, overlay en batterij-uitzonderingen. Appniveau staat cleartext en back-up toe. Onderzoek streams op noodzakelijke HTTP-uitzonderingen vóór beperking. Controleer back-up van Room en DataStore, opslag van PIN en overdracht tussen toestellen. Vooral agenda-, sms- en medicatiemeldingen vragen lockscreenreview.

Het gemergede debugmanifest bevat 46 `uses-permission`-regels en 14 geëxporteerde componenten. Vier daarvan komen uit afhankelijkheden. WorkManager levert `SystemJobService` met `BIND_JOB_SERVICE` en `DiagnosticsReceiver` met `DUMP`. Profile Installer levert `ProfileInstallReceiver` met `DUMP`. Compose Tooling levert de alleen in debug aanwezige `PreviewActivity`. De FileProvider is intern, maar zijn padconfiguratie bestrijkt brede externe, cache- en appbestandsmappen. De huidige APK-installatiefunctie is de enige plek die via deze provider een URI aanmaakt.

## PIN, sms en beheerder

De PIN is een lokale instellingenvergrendeling. DataStore bewaart de leesbare waarde met historische standaard `1234`. Pogingen worden niet centraal begrensd. Nieuwe PIN-wijzigingen via sms valideren vier ASCII-cijfers, passend bij het instellingenkeypad. Bestaande waarden vragen een expliciet herstelpad. PIN-invoer en setup hebben afzonderlijke paden.

De launcher autoriseert een afzender via volledige nummervergelijking met SOS-contacten. De regio voor lokale nummers komt uit sim, netwerk en vervolgens locale. Formaten met `+` of `00` worden op internationale structuur gecontroleerd. De structurele check valideert niet de toewijzing van een landcode of bereik. De Android-formatter valideert lokale invoer volgens toestelspecifieke nummermetadata. Gebruik voor roaming of gemengde landen bij voorkeur opgeslagen nummers mét landcode. Er is geen afzonderlijke beheerrol, cryptografische pairing, integriteitscontrole, replaybescherming of rate limiting. De app slaat ontvangen commando’s ook op in de gewone inbox, wat gevoelige argumenten kan bewaren.

Het protocol ondersteunt zowel gevoelige lezingen (locatie, agenda, laatste oproep, geïnstalleerde apps) als wijzigingen (o.a. PIN, blokkeren, instellingen, medicijnen, agenda, SOS en callback). Een aparte zorgrelatie kan meerdere SOS-contacten omvatten met verschillende rechten. Dat model moet vóór hardening expliciet worden gemaakt. Het transport en antwoordprefix `Sionro Remote:` zijn behouden. Op basis van beheerderbron `9e5411a` komen de aanwezige UI-commando’s grotendeels overeen met de launcher. ON/OFF en AAN/UIT werken nu in dezelfde schakelpaden. Wifi en Bluetooth zijn onderhevig aan Android-platformbeperkingen. Beheerdercodering van langere berichten, antwoordcorrelatie en de interpretatie van volume/stil in het statusantwoord blijven open. [Senioren Beheerder](https://github.com/cma58/SeniorenBeheerder/tree/9e5411a0d3b578fe9b2d75055be2bf2bcc0a1334)

## Updates, gegevensbehoud en distributie

Het platform controleert bij een geïnstalleerde update onder meer de pakkethandtekening. De app verifieert vóór de installer zelf geen verwacht productiecertificaat, pakketnaam, digest of monotone versie. GitHub-endpointnamen en ondertekeningsidentiteit zijn samen nodig voor een betrouwbare overgang tussen historische builds. Bevestig certificaatcontinuïteit voordat een productie-APK wordt aangeboden. Android- en gebruikersdata moeten behouden blijven over de geteste Room-schema’s heen.

Historische workflow publiceerde debugartefacten als GitHub-prereleases. De branchworkflow heeft alleen leesrechten en levert tijdelijke Actions-artifacts. Bewaar productiecertificaten, sleutels en accounttoegang buiten de repository. De review van launcher-Gitpaden voor gebruikelijke keystore- en lokale configuratiebestanden vond geen treffers. Dat is geen volledige secretscan.

De GPL-vermelding, Git-auteursvermeldingen en originele upstream blijven leidend. De relatie met externe forks en de herkomst van assets zijn afzonderlijke controles bij toelating van bijdragen.

## Aanvulling gezamenlijke audit

Beheerder gebruikt platformmachtigingen voor SmsReceiver, een private pakketbroadcast en controle van het genormaliseerde Launcher-nummer voor alle binnenkomende delen. Nummercontrole blijft v0. Het [canonieke contract](PROTOCOL_SPECIFICATION.md) behandelt het v1-pairingontwerp en migratie. De Launcher-testvariant gebruikt een eigen package-id, eigen FileProvider-authority en uitgeschakelde APK-updates.
