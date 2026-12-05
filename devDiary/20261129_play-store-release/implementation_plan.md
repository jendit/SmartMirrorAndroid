# Implementation Plan – Google Play Store Erstveröffentlichung (`v1.2.1`)

## Ziel
Vorbereitung von **Smart Mirror** (`de.jendit.smartmirror`) für die erste Veröffentlichung im **Google Play Store** als komplett kostenlose, werbefreie Open-Source-App (`Apache 2.0`, konform mit Open-Meteo CC BY 4.0 *non-commercial*) und transparent KI-unterstütztes Portfolio-Projekt.

## Ausgangslage (`v1.2.0`, `versionCode = 4`)
- `compileSdk = 35`, `targetSdk = 35`, `minSdk = 26`, AGP `8.13.2`
- R8 (`isMinifyEnabled = true`, `isShrinkResources = true`) und `proguard-rules.pro` bereits aktiv
- `LICENSE`, `NOTICE`, `PRIVACY.md` und In-App-Attribution vorhanden
- **Offene Blocker vor Play-Upload:**
  1. Google Play erfordert seit **31.08.2026** zwingend **`targetSdk = 36` (Android 16)** für neue Apps/Updates.
  2. Keine Upload-Signing-Konfiguration (`signingConfigs`) in `app/build.gradle.kts` und keine Keystore-Ausschlüsse in `.gitignore`.
  3. Keine explizite `android:usesCleartextTraffic="false"`-Deklaration im Manifest.
  4. Keine Developer-Kontakt-E-Mail (`dev@jendit.de`) in `PRIVACY.md` und kein In-App-Link zu Datenschutz/Kontakt in `DisplayTab`.
  5. Pflicht-Asset **Feature Graphic (`1024×500` px)** und Store-Listing-Texte (DE/EN) fehlten noch.

## Umsetzungsplan
1. **SDK-Upgrade & Versionierung:** `compileSdk = 36`, `targetSdk = 36` (`minSdk = 26` bleibt unverändert), `versionCode = 5`, `versionName = "1.2.1"`. Android SDK Platform 36 & Build-Tools 36.0.0 lokal installieren.
2. **Sicheres Upload-Signing:** `.gitignore` um `*.jks`, `*.keystore`, `keystore.properties`, `play-store-keys.json` erweitern; `signingConfigs.create("upload")` in `app/build.gradle.kts` ausschließlich über Umgebungsvariablen (`ANDROID_UPLOAD_KEYSTORE_*`), sodass CI und Open-Source-Builds ohne Keystore weiterhin funktionieren.
3. **Compliance & Transparenz:** `android:usesCleartextTraffic="false"` in `AndroidManifest.xml`; `dev@jendit.de` in `PRIVACY.md` (EN/DE); klickbare Links zu GitHub, `PRIVACY.md` und `dev@jendit.de` in `ConfigDialog → Display` (`ProjectPrivacyAttributionText`).
4. **Store-Assets & Play-Console-Vorbereitung:** `1024×500` Feature Graphic (`docs/store/feature_graphic.png`) erstellen sowie DE/EN Store-Texte & Play-Console-Checkliste in `store_listing.md` dokumentieren.
5. **Build & Verifikation:** Sequentiell (`--no-daemon --max-workers=1`, Cache auf VM-`ext4`) `clean testDebugUnitTest`, `bundleRelease` (`.aab`) und `assembleRelease` (`.apk`) bauen und verifizieren; nach Erzeugung des lokalen Upload-Keystores das signierte `.aab` für Internal → 14-Tage Closed Testing → Production bereitstellen.
