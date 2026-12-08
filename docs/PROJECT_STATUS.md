# Projectstatus — herstart 8 december 2026

| Onderdeel | Vastgesteld |
| --- | --- |
| Oorsprong | Amine Chtaiti (cma58), [oorspronkelijke repository](https://github.com/cma58/senioren-launcher) |
| Baseline | `eab0bf21a85f43b8b15ad8a7f99d90c64f6e4282` op `main`, versie `0.8.8`, versionCode 15 |
| Herstart | `develop/restart-20261208`, [concept-PR #4](https://github.com/cma58/senioren-launcher/pull/4), vertrekpunt `ec978a23e230aabaa4df7ffb45993c82c6245d63` |
| Beheerder | `cma58/SeniorenBeheerder` op `9e5411a0d3b578fe9b2d75055be2bf2bcc0a1334`, buildconfig versie 1.0, versie 1.1 genoemd in documentatie |
| Platform | `com.seniorenlauncher`, minSdk 26, compile/target 36, JVM-bytecode 17, Gradle 9.4.1 met JetBrains JDK 21 |
| Fase 0 | Build en uitgevoerde controles staan in [TEST_RESULTS.md](TEST_RESULTS.md). Beveiliging, migratie en praktijktests bepalen of dit een stabiele referentie wordt. |

## Ontwikkelingsgeschiedenis

De geïnspecteerde Git-referenties bevatten 68 commits bij aanvang. In maart 2026 kwam de eerste launcher met basisschermen en CI. In april volgden radio, weekalarmen, agenda, notities, vergrootglas, stappenteller, schermschaling en de uitgebreidere sms-suite. In mei volgden de Android 16-wizard, vaste wifi-/Bluetoothtegels, automatische prereleases, SOS-stabilisatie en versie 0.8.8. Tag `v0.8.8` wijst naar `419193a`. Commit `c7cb791` voegde vervolgens sms-, foregroundservice- en privacywijzigingen toe. Juni bracht Compose- en documentatiecorrecties. De augustuscommits gingen over een apart Nederlands-leerproject. `eab0bf2` verplaatste het uit deze repo. Het decemberwerk begon met volledige internationale nummervergelijking en een roadmap. [Git-geschiedenis](https://github.com/cma58/senioren-launcher/commits/main/) · [Historisch issue #2](https://github.com/cma58/senioren-launcher/issues/2)

De review betrof de actieve bronboom, resources, rootdocumentatie, Gradle, workflow, tags, issues en relevante historische diffs. `Desktop/senioren-launcher/` bevat een oudere kopie met eigen buildbestanden en workflow. De actieve Gradle-root includeert alleen `:app`. Zoekactie in de actieve Kotlin-bron op TODO en FIXME leverde geen markeringen op. Open werk is herleid uit issue #2, de documentatie en broncontrole. De historische kopie blijft behouden. De forks vallen buiten de bronbasis voor deze herstart. GitHub toont de eerdere wifi-PR als gemerged en de externe lokalisatie-PR als open. [Wifi-PR #1](https://github.com/cma58/senioren-launcher/pull/1) · [Lokalisatie-PR #3](https://github.com/cma58/senioren-launcher/pull/3)

## Architectuur en afhankelijkheden

Eén Android-appmodule met Kotlin en Jetpack Compose, `MainActivity` en Compose Navigation. ViewModels leveren schermstatus. `LauncherApp` initialiseert Room, DataStore en notificatiekanalen. Room v9 bevat tien entiteiten. Instellingen staan in DataStore. Android ContentProviders leveren telefonie, sms, agenda en media. BroadcastReceivers, AlarmManager en foregroundservices verzorgen signalering en achtergrondtaken. Sms-afstandsbediening combineert parsing, autorisatie, handlerlogica en antwoorden in één receiver.

Directe afhankelijkheden omvatten AndroidX/BOM, Room/KSP, DataStore, WorkManager, Play Services Location en coroutines, CameraX, Coil, Media3, Retrofit/Gson en OkHttp. Versies staan in `gradle/libs.versions.toml`. De workflow bouwt vanaf de root. Controle van alle transitieve licenties en dependency-advisories staat open.

## Functie-inventaris

| Functie | Implementatie en status bij broncontrole |
| --- | --- |
| Startscherm, tegels, appzoeker | Compose-grids, vaste systeemtegels, appzoeker en badges aanwezig. OEM- en foldablegedrag open. |
| Setup en rolbeheer | Technische en seniorwizard, permissieschermen en SMS/DIALER-aanvragen aanwezig. HOME gebruikt systeeminstellingen. Afwijzing en hervatten toetsen. |
| Weergave | Thema, lettergrootte en zes resourcevarianten, met hardgecodeerde teksten naast vertalingen. TalkBack en grote schaal toetsen. |
| Bellen en contacten | Kiezer, oproeplog, inkomend scherm, luidspreker, snelcontacten, SOS-ster en blokkeerlijst aanwezig. Rolafhankelijk. |
| Sms en mms | Inbox, verzending, conversaties, sms-ontvanger en antwoordservice aanwezig. De MMS/WAP-ontvanger logt alleen, zonder berichtverwerking. Groepsberichten zijn onbevestigd. |
| SOS en noodinfo | Aftelpad, noodkaart, sms aan SOS-contacten, belpoging naar eerste contact en locatie indien beschikbaar. Praktijkverificatie vereist. |
| Valdetectie, batterij, stappen | Sensorservices, dialoog/annulering en dagteller aanwezig. Batterijstatus kan via sms worden opgevraagd. De receiver voor automatische waarschuwing heeft alleen een placeholder voor verzending. Herstel na herstart op toestellen toetsen. |
| Medicatie | Foto, voorraad, schema, snooze, bevestiging, gebruikslog en meldpad aanwezig. Onbevestigde dosis, herstart en migratie toetsen. |
| Wekker en agenda | Dagen, opslaan, snooze, TTS, agenda via provider en herinneringen. Exact-alarmrechten, full-screen en Samsung-provider toetsen. |
| Hulpmiddelen | Notities, foto's, zaklamp, vergrootglas en meldingen aanwezig. Toegangsontzegging en offlinegebruik toetsen. |
| Radio en weer | Media3 en minispeler, favorieten/zoekopdracht, Open-Meteo en weeradvies. Netwerk vereist voor actuele inhoud. |
| Beheer op afstand | Sms-acties voor nood/locatie, status, apps, systeem, gezondheid en zorgagenda. RustDesk is een optionele externe app. Geen cryptografische pairing. |
| Updates | GitHub API, DownloadManager, FileProvider en pakketinstaller aanwezig. Prerelease, versie- en certificaatcontrole zijn open punten. |

## Distributie en auteursrecht

GitHub Releases bij `cma58/senioren-launcher` is de in code gebruikte upstream. De API gaf negen historische prereleases terug. `v0.8.8` bevat `app-debug.apk`. `/releases/latest` kiest een stabiele release en maakt zo de in-app ontdekking onbetrouwbaar bij uitsluitend prereleases. De historische APK is geverifieerd met apksigner. Pakket `com.seniorenlauncher`, versiecode 15, signer `CN=Android Debug`, certificaat-SHA-256 `6c0e817ecf35e90da4678e89218e918d331a7d017ceee295bbd885722f06059e`. Het release-asset werd op 3 augustus 2026 bijgewerkt terwijl de tag nog naar de meicommit wijst. GitHub gaf `NOASSERTION` terug als gedetecteerde SPDX-licentie. Een officiële appwinkelvermelding en het verwachte productiecertificaat zijn niet bevestigd.

`LICENSE` vermeldt GPL v3 en “Copyright (C) 2026 Senioren Launcher Contributors”, met een link naar de volledige tekst. README-badges vermelden GPL-3.0. Git toont auteurschap van cma58 en andere auteursvermeldingen. Voeg bij distributie de volledige GPL-tekst en toepasselijke notices toe, bevestig rechten op meegeleverde assets en leg de releasecertificaatvingerafdruk en overeenkomende bronversie vast. Voor deze fase zijn geen licentierechten of auteursvermeldingen gewijzigd. [Officiële releasepagina](https://github.com/cma58/senioren-launcher/releases)

## Uitbreiding naar gezamenlijk product

Beheerder heeft een eigen gecontroleerde ontwikkeltak. Beide apps krijgen een afzonderlijk herkenbare ontwikkel-APK. Het v0-contract, de vier broncombinaties en alle gezamenlijk geteste revisies staan in het [revisieregister](CROSS_REPOSITORY_STATUS.md).
