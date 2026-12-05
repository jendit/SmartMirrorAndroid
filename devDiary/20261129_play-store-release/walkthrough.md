# Walkthrough – Google Play Store Erstveröffentlichung (`v1.2.1`)

## Zusammenfassung der Änderungen

Auf dem Branch `feature/play-store-release` wurde **Smart Mirror** (`de.jendit.smartmirror`) technisch, rechtlich und grafisch für die erste Veröffentlichung im **Google Play Store** (`versionCode = 5`, `versionName = "1.2.1"`) vorbereitet:

### 1. Android 16 (`targetSdk = 36`) & Versionierung
- Android SDK `platforms;android-36` und `build-tools;36.0.0` installiert.
- `app/build.gradle.kts` auf `compileSdk = 36`, `targetSdk = 36`, `versionCode = 5`, `versionName = "1.2.1"` aktualisiert (`minSdk = 26` / Android 8.0+ bleibt vollständig erhalten).
- `README.md` und `AGENTS.md` entsprechend nachgezogen.

### 2. Upload-Signing & Play-Protect-Härtung
- `.gitignore` um `*.jks`, `*.keystore`, `keystore.properties` und `play-store-keys.json` erweitert.
- `signingConfigs.create("upload")` in `app/build.gradle.kts` integriert: lädt Keystore-Pfad, Passwörter und Alias ausschließlich aus Umgebungsvariablen (`ANDROID_UPLOAD_KEYSTORE_PATH`, `ANDROID_UPLOAD_KEYSTORE_PASSWORD`, `ANDROID_UPLOAD_KEY_ALIAS`, `ANDROID_UPLOAD_KEY_PASSWORD`) mit aktiviertem V1/V2/V3-Signing. Sind die Variablen nicht gesetzt (z. B. in GitHub Actions oder bei Open-Source-Mitwirkenden), bleibt der Build ohne Keystore vollständig lauffähig.
- `android:usesCleartextTraffic="false"` explizit in `app/src/main/AndroidManifest.xml` gesetzt.

### 3. Datenschutz, Kontakt & In-App-Transparenz
- `PRIVACY.md` (EN & DE) auf `2026-11-29` aktualisiert und die zentrale Entwickler-Kontaktadresse **`dev@jendit.de`** sowie die GitHub-URL ergänzt.
- In `ConfigDialog → Display` (`DisplaySourcesAttributionCard`) eine neue klickbare Zeile (`ProjectPrivacyAttributionText`) mit Links zu **GitHub (Apache 2.0)**, **Privacy Policy / Datenschutzerklärung** und **`dev@jendit.de`** ergänzt (DE & EN), während die Haupt-Spiegeloberfläche komplett unverändert frei bleibt.

### 4. Store-Assets & Play-Console-Unterlagen
- **Feature Graphic (`1024 × 500 px`, PNG, 580 KB):** Neu erstellt unter `docs/store/feature_graphic.png` im Stil des App-Icons (`docs/images/app_icon.png`):

![Smart Mirror Play Store Feature Graphic](../../docs/store/feature_graphic.png)

- **Store-Texte & Play-Console-Checkliste:** Komplett in Deutsch (`de-DE`) und Englisch (`en-US`) inkl. Release Notes und Formular-Checkliste (Data Safety, IARC, News-Policy, EU-DSA „Kein Händler“) in [`store_listing.md`](./store_listing.md) hinterlegt.

---

## Verifikation

- **Unit-Tests (`clean testDebugUnitTest` mit API 36):** `BUILD SUCCESSFUL` (alle 27 Tasks grün).
- **R8-Release-Bundle (`bundleRelease` mit API 36, `lintVitalRelease`, `isMinifyEnabled = true`, `isShrinkResources = true`):** `BUILD SUCCESSFUL` (50 Tasks grün).
  - Erzeugtes Bundle: `app/build/outputs/bundle/release/app-release.aab` (**3,7 MB**)
  - Erzeugte R8-Mapping-Datei: `app/build/outputs/mapping/release/mapping.txt` (**30 MB**)
- **Feature Graphic:** `1024 × 500 px`, 8-Bit RGB PNG, visuell geprüft (keine abgeschnittenen Ränder oder Typo-Fehler).

---

## Nächste Schritte (Phase 3b, 5 & 6)

1. **Upload-Keystore einmalig erzeugen & extern sichern** (außerhalb des Git-Repos unter `~/.android/keystores/smartmirror-upload.jks`):
   ```bash
   mkdir -p "$HOME/.android/keystores"
   keytool -genkey -v \
     -keystore "$HOME/.android/keystores/smartmirror-upload.jks" \
     -keyalg RSA -keysize 4096 -validity 10000 \
     -alias smartmirror-upload
   ```
2. **Signiertes `.aab` bauen & prüfen:**
   ```bash
   ANDROID_HOME=/home/droid/Android/Sdk \
   ANDROID_UPLOAD_KEYSTORE_PATH="$HOME/.android/keystores/smartmirror-upload.jks" \
   ANDROID_UPLOAD_KEY_ALIAS="smartmirror-upload" \
   ANDROID_UPLOAD_KEYSTORE_PASSWORD="<dein-keystore-passwort>" \
   ANDROID_UPLOAD_KEY_PASSWORD="<dein-key-passwort>" \
   ./gradlew bundleRelease \
     --project-cache-dir="$HOME/.cache/projects/$(basename "$PWD")-$(pwd -P | sha1sum | cut -c1-8)/gradle" \
     --no-daemon --max-workers=1 -Dorg.gradle.jvmargs="-Xmx2048m"
   ```
3. **Play Console (nach Identitäts- & Telefon-Freischaltung):** App anlegen, Play App Signing aktivieren, Checkliste aus `store_listing.md` ausfüllen, `app-release.aab` in **Internal Testing** prüfen → **Closed Testing** (≥ 12 aktive Tester, 14 Tage am Stück) → **Production**.
