# Tasks: Vorbereitung auf Public Release (`feature/public-release-prep`)

## Phase 1: Sicherheit & Datenschutz (Blocker vor Public)
- [x] Ehemaligen OpenWeatherMap-API-Key beim Anbieter gelöscht; Abschluss-Strategie auf neues, sauberes Public-Repository festgelegt
- [x] Persönliche Koordinaten und lokale Haltestellendaten in `MirrorSettings.kt`, `WeatherViewModel.kt`, `VgnViewModel.kt`, `SmartMirror.kt` (`MockVgnViewModel`), `VgnDepartures.kt` (`VgnDeparturesPreview`) sowie Unit-/Compose-Tests auf neutrale Nürnberg-Defaults (`49.4521, 11.0767` / Hauptbahnhof `510` / `U1`) umgestellt
- [x] Persönliche Dump-Dateien (`info.txt`, `VgnExample*.json`, `OpenWeatherFreeExample.json`), alte `demos/`-Medien sowie 2 betroffene `devDiary/`-Screenshots entfernt
- [x] Lokale Benutzerpfade und private LAN-IP in `AGENTS.md`, `.idea/deploymentTargetSelector.xml` und `devDiary/` anonymisiert

## Phase 2: Lizenz, Rechtliches & Play-Store-Grundlage
- [x] **Apache License 2.0** ausgewählt und `LICENSE` im Projekt-Root angelegt (`Copyright 2025-2026 jendit`)
- [x] Herkunft/Lizenz aller Icon-Assets geprüft und in `NOTICE` sowie im `ConfigDialog` (`IconsAttributionText`: Dovora Interactive CC BY-SA 4.0 + Material Icons Apache 2.0) dokumentiert
- [x] `PRIVACY.md` (EN/DE) für GitHub und geplante kostenlose/werbefreie Google-Play-Store-Veröffentlichung angelegt
- [x] `User-Agent`-URL (`TransitousRepository.kt`: `https://github.com/jendit/SmartMirrorAndroid`) gegen den finalen Public-GitHub-Repository-Namen bestätigt (Umbenennung Alt-Repo → Archiv & Neuanlage Public-Repo erfolgt erst ganz zum Abschluss)

## Phase 3: `README.md` & Projektdokumentation (inkl. Hardware-Aufbau)
- [x] Ausführliche englische Root-`README.md` verfasst (Projektüberblick, Features, 7 App-Screenshots in `docs/images/`, Bedienung & Shortcuts, AI-Assisted-Development-Abschnitt)
- [x] Strukturierte Nachbau-Anleitung zur **physischen Umsetzung des Smart Mirrors** in `README.md` angelegt (Two-Way-Mirror-Glas, Display/Rahmen, Raspberry Pi 4, LineageOS/KonstaKANG, `BootReceiver`/Android-14+-Hinweise, ADB + `droidVNC-NG`/Remmina)
- [x] Build-/Test-Anleitung sowie Datenquellen-Attribution & Nutzungsbedingungen (Open-Meteo CC BY 4.0 *non-commercial*, Transitous/OSM ODbL, VGN, Tagesschau, Google News RSS, Icons) in `README.md` dokumentiert
- [x] Persönlichen Abriss der Entstehungsgeschichte (inkl. Link zum 2017er Blog-Post) sowie 6 EXIF-bereinigte Hardware-Fotos des realen Smart Mirrors in `docs/images/` & `README.md` ergänzt

## Phase 4: Repository-Struktur & Datei-Hygiene
- [x] `readme.md` sowie 6 rohe API-Beispiel-JSONs/-XMLs aus `app/src/main/java/` entfernt
- [x] `.idea/` (14 Dateien) aus dem Git-Tracking entfernt (`git rm -r --cached .idea`) und `/.idea/` + `.kotlin/` in `.gitignore` ergänzt
- [x] Template-Tests (`ExampleUnitTest.kt`, `ExampleInstrumentedTest.kt`) entfernt, `WeatherIconMapper.kt` um Tag-/Nacht-Icons (`day_snow`/`night_snow`, `day_sleet`/`night_sleet`, `day_rain_thunder`/`night_rain_thunder`, `overcast`, `fog`) erweitert und 12 ungenutzte Drawables (`bus2.xml`, `bus3.xml` + ungenutzte Wetter-SVGs) entfernt
- [x] `.github/workflows/ci.yml` (GitHub Actions: JDK 21 + Gradle Cache, `testDebugUnitTest`, `assembleDebug`, `compileDebugAndroidTestKotlin`) hinzugefügt

## Phase 5: Code, Architektur & Release-Readiness
- [x] `ConfigDialog.kt` (2.312 Zeilen) in modulare Tab- & UI-Komponenten-Dateien aufgeteilt (`ConfigDialog.kt`, `ConfigComponents.kt`, `ModulesTab.kt`, `DisplayTab.kt`, `WeatherTab.kt`, `TransitTab.kt`, `NewsTab.kt`)
- [x] ProGuard-/R8-Keep-Regeln (`app/proguard-rules.pro`) für alle Retrofit/Gson-DTOs ergänzt, `isMinifyEnabled = true` + `isShrinkResources = true` aktiviert und Release-Build (`assembleRelease`) verifiziert
- [x] Zentralen `OkHttpClient` (`NetworkClient.sharedOkHttpClient` mit 15 s / 30 s Timeouts) für alle Repositories eingeführt, `VgnRepository`-Datums-Parsing mit `runCatching` abgesichert und `Log.d` über `debugLog()` auf `BuildConfig.DEBUG` begrenzt
- [x] `backup_rules.xml` / `data_extraction_rules.xml` auf DataStore (`datastore/mirror_settings.preferences_pb`) abgestimmt und `minSdk` auf `26` (Android 8.0+) abgesenkt (`README.md` & `AGENTS.md` aktualisiert)
- [x] Abschließende Verifikation durchgeführt (`testDebugUnitTest`, `assembleDebug`, `assembleRelease` / 1,7 MB R8-APK, Live-ADB-Check auf **ASUS Googlebook 14** + physischem **Smart Mirror Raspberry Pi 4** inkl. Ersteinrichtungs-Dialog, Open-Meteo mit neuem `overcast`-Icon & Tagesschau) und `walkthrough.md` abgeschlossen
- [x] Finale Veröffentlichung: Altes privates Repo auf GitHub in `SmartMirrorAndroid-archive` umbenannt, neues Public-Repo `SmartMirrorAndroid` angelegt und sauberen Initial-Commit (`v1.2.0`, `versionCode = 4`) auf `main` gepusht

## Ausblick (nach Public Release / Google Play Store)
- [ ] Sobald die App im Google Play Store live ist: Play-Store-Badge/Link in `README.md` ergänzen, damit Nutzer die App direkt installieren können, ohne sie selbst bauen zu müssen.
