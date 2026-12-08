# Gezamenlijke revisies en PR's

| App | Historische code | Gezamenlijke code | Ontwikkelingstrack |
| --- | --- | --- | --- |
| Senioren Launcher | `eab0bf21a85f43b8b15ad8a7f99d90c64f6e4282` | `2e01c8b264df2d7d737f2ba011a0848c2fd271c7` | `develop/restart-20261208`, [PR #4](https://github.com/cma58/senioren-launcher/pull/4) |
| Senioren Beheerder | `9e5411a0d3b578fe9b2d75055be2bf2bcc0a1334` | `1672ba795e3323f4b075ba3c635199bad81501ee` | `develop/ecosystem-20261208`, [concept-PR #1](https://github.com/cma58/SeniorenBeheerder/pull/1) |

De Beheerder-codecommit is vastgezet in `.github/workflows/ecosystem.yml`. Pas die pin bij een volgende gekoppelde wijziging aan. Dit register volgt code- en testrevisies, documentatiecommits kunnen later volgen. De [compatibiliteitsmatrix](COMPATIBILITY_MATRIX.md) en [testresultaten](TEST_RESULTS.md) bevatten de uitslag en de nog open bewijsstappen.

De lokaal uitgevoerde gezamenlijke opdracht gebruikte Launcher `159a975` (inclusief manifestcontrole) en Beheerder `210c2bc` (dezelfde appcode als `1672ba7`). Beide builds en de gezamenlijke contractcontrole slaagden.
