# Tasks – Google Play Store Erstveröffentlichung (`v1.2.1`)

## Phase 1: Branch & Dev Diary
- [x] Branch `feature/play-store-release` anlegen (`core.fileMode = false`)
- [x] `devDiary/20261129_play-store-release/` anlegen und in `devDiary/README.md` verlinken

## Phase 2: Technische Release-Vorbereitung & Compliance
- [x] Android SDK `platforms;android-36` und `build-tools;36.0.0` installieren
- [x] `app/build.gradle.kts`: `compileSdk = 36`, `targetSdk = 36`, `versionCode = 5`, `versionName = "1.2.1"`
- [x] `.gitignore`: `*.jks`, `*.keystore`, `keystore.properties`, `play-store-keys.json` ausschließen
- [x] `app/build.gradle.kts`: `signingConfigs` (`upload`) über `ANDROID_UPLOAD_KEYSTORE_*`-Umgebungsvariablen einbinden (CI-kompatibel)
- [x] `AndroidManifest.xml`: `android:usesCleartextTraffic="false"` explizit setzen
- [x] `PRIVACY.md` (EN & DE): Kontakt-E-Mail `dev@jendit.de` & Aktualisierungsdatum ergänzen
- [x] `DisplayTab.kt` / `ConfigComponents.kt` / `strings.xml` (EN & DE): Klickbare Links zu GitHub, Privacy Policy & `dev@jendit.de` ergänzen
- [x] `README.md` & `AGENTS.md` auf `targetSdk = 36` aktualisieren

## Phase 3: Build, Tests & Signiertes AAB
- [x] `./gradlew clean testDebugUnitTest` (API 36) bestehen
- [x] `./gradlew bundleRelease` & R8-Build verifizieren (`3,7 MB` AAB + `lintVitalRelease` bestanden)
- [x] Persistenter RSA-4096 Upload-Keystore (`~/.android/keystores/smartmirror-upload.jks`) erzeugt & auf USB-Stick gesichert
- [x] Final signiertes `app-release.aab` gebaut (`smartmirror-1.2.1-release.aab`, `jar verified.`, gültig bis `2054-04-16`, `proguard.map` eingebettet)

## Phase 4: Store-Assets & Texte
- [x] Store-Texte (DE & EN), Release Notes & Play-Console-Checkliste in `store_listing.md` vorbereiten
- [x] Feature Graphic (`1024×500` px) in `docs/store/feature_graphic.png` erstellen & visuell prüfen

## Phase 5 & 6: Play Console & Rollout (nach Account-Verifizierung)
- [ ] Identitäts- & Telefonnummernprüfung in Play Console abschließen (`jendit.dev@gmail.com`)
- [ ] App anlegen, Play App Signing aktivieren, Formulare (Data Safety, IARC, News, EU-DSA „Kein Händler“) ausfüllen
- [ ] Internal Testing → Closed Testing (≥ 12 aktive Tester, 14 Tage am Stück) → Production
