# Overdracht Senioren Launcher

## Begin bij de actuele branch

- Repo `cma58/senioren-launcher`, branch `develop/restart-20261208`, concept-PR [#4](https://github.com/cma58/senioren-launcher/pull/4).
- Baseline `eab0bf21a85f43b8b15ad8a7f99d90c64f6e4282` op main. Appversie 0.8.8 (15). Herover de vertreksituatie alleen als Git-referenties zijn gewijzigd. Gebruik [PROJECT_STATUS.md](PROJECT_STATUS.md) voor de reconstructie.
- Bouw de rootmodule `:app`. `Desktop/senioren-launcher` is historische bron. Beheerder is een aparte repo en werd beoordeeld op `9e5411a0d3b578fe9b2d75055be2bf2bcc0a1334`.
- Start ieder nieuw werkpakket met branchstatus en PR-head. Controleer [BUG_REGISTER.md](BUG_REGISTER.md), [SECURITY_AUDIT.md](SECURITY_AUDIT.md) en [TEST_RESULTS.md](TEST_RESULTS.md). Werk de documenten bij met gebruikte commits, observaties en open verificaties.

## Eerstvolgende werk

1. Controleer de debugbuild en Actions-checks voor de actuele PR-head. Werk met Gradle-wrapper 9.4.1, JetBrains JDK 21, Android SDK 36 en build-tools 36.0.0.
2. Voer de toestelmatrix uit op Galaxy Z Fold7 en Galaxy A51 met eigen testcontacten. Leg OS, One UI, rolstatus en geïnstalleerde versie vast.
3. Werk P0-punten in afzonderlijke commits uit. Begin met interne activiteitgrenzen, SOS-regressies en Room-migratiefixtures. Ontwerp de sms-protocolmigratie gezamenlijk met de beheerderapp voordat bestaande installaties overschakelen.
4. Houd secure pairing, geverifieerde APK-updates, Room-databehoud en geteste ondertekeningscontinuïteit als vrijgavevoorwaarden bij.
5. Bij een merge- of releasebesluit is expliciete goedkeuring van Amine vereist. Werk op ontwikkelingsbranches, behoud functionaliteit en GPL-rechten, importeer geen onbeoordeelde forkcode en verleen geen externe toegang.

Bij een Cloud-build via de netwerkproxy moet ook de Gradle-daemon de systeemtruststore gebruiken. Pas dit lokaal toe in de uitvoeromgeving. De uitgevoerde aanpak en resultaten staan in [TEST_RESULTS.md](TEST_RESULTS.md).

## Gezamenlijke projectregels

Lees [AGENTS.md](../AGENTS.md) en [CROSS_REPOSITORY_STATUS.md](CROSS_REPOSITORY_STATUS.md) bij hervatten. Bouw en controleer beide apps en leg gerelateerde commits, PR's en compatibiliteitstests vast. De centrale testprocedure staat in [INTEGRATION_TESTS.md](INTEGRATION_TESTS.md). Werk ook het [Beheerder-overdrachtsbestand](https://github.com/cma58/SeniorenBeheerder/blob/develop/ecosystem-20261208/docs/HANDOVER.md) bij.
