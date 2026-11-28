# Walkthrough: Vorbereitung auf Public Release (`feature/public-release-prep`)

## Aktueller Stand (2026-11-21)

### Phase 1: Sicherheit & Datenschutz – Abgeschlossen
- **Veröffentlichungsstrategie festgelegt:** Der ehemalige OpenWeatherMap-API-Key wurde beim Anbieter gelöscht. Zum Abschluss aller Phasen wird ein **neues, sauberes Public-Repository** angelegt (das bisherige private Repo bleibt als Archiv), sodass weder alte PR-Diffs noch frühere Commits oder große Video-Blobs öffentlich sichtbar sind.
- **Neutrale Nürnberg-Defaults:**
  - Wetter-Debug-Default in `MirrorSettings.kt` und `WeatherViewModel.kt` auf Nürnberg Zentrum (`49.4521, 11.0767`) umgestellt.
  - VGN-Defaults, Mocks und Previews in `VgnViewModel.kt`, `SmartMirror.kt` (`MockVgnViewModel`) und `VgnDepartures.kt` (`VgnDeparturesPreview`, `extractShortIncidentInfo`) auf `Nürnberg Hauptbahnhof` (`stopId = 510`), Linie `U1` (`Fürth Hardhöhe` / `Langwasser Süd`) umgestellt.
  - Alle Unit- und Compose-UI-Tests (`SettingsViewModelAndSerializationTest`, `VgnAndWeatherHelpersTest`, `VgnViewModelTest`, `SmartMirrorComposeTest`) entsprechend angepasst.
- **Bereinigte Dateien & Medien:**
  - Persönliche API-Dump-Dateien (`info.txt`, `VgnExample.json`, `VgnExampleIncident.json`, `OpenWeatherFreeExample.json`) sowie `demos/` (`*.mp4`, `*.webm`, `*.png`) entfernt.
  - Alle 22 Screenshots in `devDiary/` geprüft und die 2 betroffenen Screenshots (`screenshot_08_google_news_wrapped.png` und `screenshot_09_weather_attribution.png` in `devDiary/20261115_universal-localization/`) samt Markdown-Referenzen entfernt.
  - Lokale Benutzerpfade und private LAN-IP in `AGENTS.md`, `.idea/deploymentTargetSelector.xml` und `devDiary/` anonymisiert.
- **Verifikation:** Sensitiv-Grep (`0` Treffer), `./gradlew testDebugUnitTest assembleDebug compileDebugAndroidTestKotlin` erfolgreich.

### Phase 2: Lizenz, Rechtliches & Play-Store-Grundlage – Abgeschlossen (2026-11-22)
- **Open-Source-Lizenz:** **Apache License 2.0** im Projekt-Root als `LICENSE` (`Copyright 2025-2026 jendit`) angelegt.
- **Asset- & Icon-Attribution:**
  - `NOTICE` im Projekt-Root angelegt (Dovora Interactive Weather Icons CC BY-SA 4.0, Google Material Icons Apache 2.0, KI-generierte/angepasste App- & Bus-Icons sowie alle API-Datenquellen).
  - In-App-Attribution `IconsAttributionText()` in `ConfigDialog.kt` (*Darstellung/Display*-Tab) samt DE/EN-Strings ergänzt.
- **Google Play Store Grundlage:** Zweisprachige `PRIVACY.md` (EN/DE) im Projekt-Root für die geplante kostenlose, werbefreie Play-Store-Veröffentlichung erstellt.
- **`User-Agent`-URL bestätigt:** Finaler Public-Repo-Name bleibt `https://github.com/jendit/SmartMirrorAndroid` (Umbenennung des bisherigen privaten Repos zum Archiv und Neuanlage des Public-Repos erfolgen erst ganz am Ende nach Phase 5).

### Phase 3: `README.md` & Projektdokumentation – Abgeschlossen (2026-11-22)
- **App-Screenshots & Hardware-Fotos kuratiert:** 7 App-Screenshots + 6 echte Fotos des physischen Smart-Mirror-Aufbaus (Wandmontage, Detailaufnahme der farbcodierten Wetteranzeige durch Spionspiegel-Glas, Konstruktionsskizze, Holzrahmen, Innenansicht mit 21"-Portable-Monitor & Raspberry Pi 4, Keilleisten-Wandhalterung) in `docs/images/` abgelegt.
- **Datenschutz bei Fotos (EXIF-Stripping):** GPS-/EXIF-Metadaten (`0x8825`) aus allen 6 Smartphone-JPEGs verlustfrei entfernt (bei erhaltener aufrechter Orientierung).
- **Englische Root-`README.md` fertiggestellt:** Enthält Projektüberblick, kompakte Entstehungsgeschichte (2017 bis zur aktuellen KI-Agent-Iteration inkl. Link zum 2017er Blog-Artikel), App-Screenshot-Galerie, Features/Bedienung, vollständige Hardware-Nachbau-Anleitung mit allen 6 Aufbau-Fotos, Abschnitt *AI-Assisted Development*, Build-/Test-Anleitung, Datenquellen-/Icon-Attribution sowie Links zu `PRIVACY.md`, `LICENSE` und `NOTICE`.

### Phase 4: Repository-Struktur & Datei-Hygiene – Abgeschlossen (2026-11-28)
- **Quellpfad bereinigt:** 7 Nicht-Kotlin-Altlasten (`readme.md`, `GoogleNewsRssExample.xml`, `TagesschauHeadlinesJsonExample.json`, `WeatherExample_10763.json`, `WeatherForecastMosmis.json`, `WetterExample.json`, `WetterTmp.json`) aus `app/src/main/java/` entfernt.
- **IDE-Dateien & `.gitignore`:** Alle 14 getrackten `.idea/`-Dateien via `git rm -r --cached .idea` aus dem Git-Tracking entfernt und `/.idea/` sowie `.kotlin/` in `.gitignore` ergänzt.
- **Tests & Drawables:** `ExampleUnitTest.kt` und `ExampleInstrumentedTest.kt` entfernt; `WeatherIconMapper.kt` (samt Unit-Tests in `VgnAndWeatherHelpersTest.kt` und `UniversalProvidersAndLocalizationTest.kt`) um Tag-/Nacht-Icons für Schnee (`day_snow`/`night_snow`), Schneeregen/gefrierenden Regen (`day_sleet`/`night_sleet`), Gewitter (`day_rain_thunder`/`night_rain_thunder`) sowie `overcast` und `fog` erweitert; anschließend alle 12 wirklich ungenutzten Drawables (`bus2.xml`, `bus3.xml` + 10 ungenutzte Wetter-SVGs) entfernt und `NOTICE` entsprechend aktualisiert.
- **GitHub Actions CI:** `.github/workflows/ci.yml` (JDK 21, Gradle-Caching, `testDebugUnitTest`, `assembleDebug`, `compileDebugAndroidTestKotlin`) hinzugefügt.
- **Verifikation:** `./gradlew testDebugUnitTest assembleDebug compileDebugAndroidTestKotlin` erfolgreich.

### Phase 5: Code, Architektur & Release-Readiness – Umsetzung 5a & 5b abgeschlossen (2026-11-28)
- **5a – Modularisierung (`ConfigDialog.kt`):** Die 2.312 Zeilen große Datei wurde verlustfrei in 7 fokussierte Dateien unter `ui/composables/settings/` aufgeteilt (`ConfigDialog.kt`, `ConfigComponents.kt`, `ModulesTab.kt`, `DisplayTab.kt`, `WeatherTab.kt`, `TransitTab.kt`, `NewsTab.kt`).
- **5b – Robustheit, Release-Build & Kompatibilität:**
  - Zentraler `OkHttpClient` (`data/network/NetworkClient.kt`, 15 s Connect/Read/Write, 30 s Call-Timeout) in allen 4 Repositories (`Weather`, `Vgn`, `Transitous`, `News`) eingebunden.
  - `ZonedDateTime`-Deserializer in `VgnRepository.kt` mit `runCatching` abgesichert; alle 19 `Log.d`-Aufrufe über `utils/AppLogger.kt` (`debugLog`) auf `BuildConfig.DEBUG` begrenzt.
  - `app/proguard-rules.pro` um Retrofit-/Gson-DTO-Keep-Regeln erweitert und `isMinifyEnabled = true` + `isShrinkResources = true` im `release`-Build aktiviert.
  - `minSdk` von `34` auf `26` (Android 8.0+) abgesenkt (`README.md` & `AGENTS.md` aktualisiert) und `backup_rules.xml` / `data_extraction_rules.xml` gezielt auf `datastore/mirror_settings.preferences_pb` konfiguriert.

### Phase 5c: Finale Build- & Hardware-Verifikation – Abgeschlossen (2026-11-28)
- **Automatisierte Builds & Tests:** `testDebugUnitTest` (18 s, grün), `assembleDebug` (`11 MB`, grün), `assembleRelease` inkl. `minifyReleaseWithR8` & `lintVitalRelease` (`1,7 MB`, grün), `compileDebugAndroidTestKotlin` (grün) sowie GitHub Actions CI (`Android CI` mit Node-24-Actions, grün).
- **Live-Verifikation auf ASUS Googlebook 14:** Wireless-ADB neu gekoppelt, `app-debug.apk` installiert und absturzfrei gestartet.
- **Live-Verifikation auf physischem Smart Mirror (Raspberry Pi 4 / `lineage_rpi4`):** Saubere Neuinstallation per ADB, Live-Screenshots geprüft — modularisierter Ersteinrichtungs-Dialog (`v1.1.1`) öffnet sich automatisch, „Speichern & Anwenden“ lädt sofort Live-Wetter von Open-Meteo (inkl. neuem `overcast`-Icon für *Bedeckt*) und aktuelle Tagesschau-Schlagzeilen auf reinem `#000000`-Spiegelhintergrund.

### Finales Public Release (`v1.2.0` / `versionCode = 4`) – Abgeschlossen (2026-11-28)
Alle Phasen (1–5) sind vollständig umgesetzt und verifiziert. Das bisherige private Repository wurde auf GitHub als `jendit/SmartMirrorAndroid-archive` archiviert und der komplett bereinigte, datenschutzgeprüfte Stand als frischer Initial-Commit (`main` + Tag `v1.2.0`) ins neue öffentliche Repository `https://github.com/jendit/SmartMirrorAndroid` veröffentlicht.
