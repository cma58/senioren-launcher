# Senioren Launcher — ontwikkelingsroadmap

Herstart op 8 december 2026 vanaf `eab0bf21a85f43b8b15ad8a7f99d90c64f6e4282` (0.8.8). Onderhoudstak `develop/restart-20261208`, [PR #4](https://github.com/cma58/senioren-launcher/pull/4). Deze roadmap werkt [issue #2](https://github.com/cma58/senioren-launcher/issues/2) bij.

## P0 — referentieversie

- [x] Originele geschiedenis, functie-inventaris en vroegere CI vastleggen.
- [x] Volledige internationale nummervergelijking, eerste regressiedekking en broncontrole van de beheerder.
- [x] PIN, sms, componentexport, machtigingen, privacy, CI en distributie auditen.
- [x] Debug-CI omzetten naar build, tests en workflowartifact met leesrechten.
- [x] Lokale debugbuild, lint en zes JVM-tests bevestigen. Zie [testresultaten](TEST_RESULTS.md).
- [ ] Praktijktests uitvoeren op de Galaxy Z Fold7 en Galaxy A51.
- [ ] Interne activiteiten en receivers afschermen en OTA-update-identiteit, versiecontrole en signing valideren.
- [ ] Expliciete beheerderpairing en anti-replay ontwerpen samen met Senioren Beheerder. Scheid beheerder- en SOS-rechten en behoud een getest overgangspad.
- [ ] Room-schema’s reconstrueren en databehoud bij upgrades aantonen.
- [ ] Ondertekeningscontinuïteit, licentietekst en asset-/dependency-notices afronden vóór distributie.

## P1 — toegankelijkheid en betrouwbaarheid

- [ ] Kernflows en permissieherstel voor startscherm, SOS, bellen, sms, agenda, medicatie, wekkers, valdetectie en offlinegebruik testen.
- [ ] Grote weergave, TalkBack, Android 8+ en beide Samsung-vormfactoren toetsen.
- [ ] SMS-ontvangst, autorisatie en handlers incrementeel scheiden. Verbeter diagnose en voorzie toestemming- en rolstatus.
- [ ] UI-teksten naar resources verplaatsen en vertalingen aanvullen.

## P2 — uitbreiding

- [ ] Optionele communicatieproviders, veilige mantelzorgerfuncties, versleutelde back-up en gezondheidsfuncties evalueren.
- [ ] Documentatie, officiële publicatiekanalen en onderhoud van oude bronkopieën verbeteren.
- [ ] Beoordeel externe bijdragen afzonderlijk, inclusief herkomst, naamsvermelding en licentierechten.

## Vrijgavevoorwaarden

Een productie-merge en release vereisen expliciete goedkeuring van Amine, een groene build en regressietests, afhandeling van P0, praktijktests, veilige migraties en verificatie van de ondertekening. Gebruik voor noodtests uitsluitend gecontroleerde testcontacten. Bewaar ondertekeningssleutels en credentials buiten de repository. [Overdracht](HANDOVER.md)

## Gezamenlijke ontwikkeling

Senioren Launcher en Senioren Beheerder vormen één product. Per wijziging worden impact, builds en relevante contract- en toesteltests voor beide apps vastgelegd. De gezamenlijke vrijgave vereist beide groene builds, werkend protocol, geteste datamigratie, afgehandelde releaseblokkerende beveiliging, fysieke verificatie en expliciet akkoord van Amine. [Protocol](PROTOCOL_SPECIFICATION.md) · [Compatibiliteit](COMPATIBILITY_MATRIX.md) · [Revisies](CROSS_REPOSITORY_STATUS.md)
