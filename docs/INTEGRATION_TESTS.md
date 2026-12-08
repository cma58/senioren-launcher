# Geautomatiseerde en fysieke integratietests

Plaats de twee originele Git-checkouts naast elkaar en kies de exacte commits uit [CROSS_REPOSITORY_STATUS.md](CROSS_REPOSITORY_STATUS.md). Houd beide historische commits beschikbaar in de Git-geschiedenis. Gebruik JDK 21, Android-platformen 36 en 36.1, en Build Tools 36.0.0 en 36.1.0.

```bash
./scripts/test_ecosystem.sh ../SeniorenBeheerder
```

De opdracht controleert in alle vier broncombinaties of Beheerder-commandonamen bestaan en of legacy-schakelwaarden verschillen. Daarna bouwt ze beide debug-APK's en voert ze beide JVM-suites uit. De Launcher maakt zijn statusantwoord aan naast de canonieke fixtures. De Beheerder leest die fixtures met zijn productieparser. De eigen Android-workflows voeren lint uit. De ecosysteemworkflow pint de bijbehorende Beheerder-codecommit en draait de gezamenlijke test bij een Launcher-PR.

Voor telefoontests gebruik de test-APK's `com.seniorenlauncher.debug` en `com.example.seniorenbeheerder.debug`. Historische app-ID's zijn respectievelijk `com.seniorenlauncher` en `com.example.seniorenbeheerder`. De Launcher-FileProvider-authority gebruikt `${applicationId}.fileprovider` en is in de testvariant `com.seniorenlauncher.debug.fileprovider`. Beheerder gebruikt geen eigen FileProvider. Beide test-APK's gebruiken projectisolatie en debugondertekening. Het onderscheid in pakket-ID houdt hun gegevens apart.

Volg de [fysieke toestelmatrix](COMPATIBILITY_MATRIX.md) voor de SMS-, HOME- en DIALER-rollen en daadwerkelijke simroutering. De app-pakketten communiceren via mobiele sms, onafhankelijk van applicationId. De Android-SMS-rol bepaalt welke Launcher het commando ontvangt. Geen echte alarmnummers gebruiken.
