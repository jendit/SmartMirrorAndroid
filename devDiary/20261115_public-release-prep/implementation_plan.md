# Umsetzungsplan: Vorbereitung auf Public Release (`feature/public-release-prep`)

- **Datum:** 2026-11-15
- **Branch:** `feature/public-release-prep`
- **Ziel:** Vorbereitung des Repositories `jendit/SmartMirrorAndroid` auf die öffentliche Bereitstellung auf GitHub (Sicherheit/Datenschutz, Lizenz & Rechtliches, Dokumentation inkl. physischer Smart-Mirror-Hardware, Repository-Hygiene sowie Release- & Wartbarkeits-Feinschliff).

> [!IMPORTANT]
> **Veröffentlichungsstrategie (Entscheidung 2026-11-21):**
> Der ehemalige OpenWeatherMap-API-Key wurde beim Anbieter widerrufen. Zum Abschluss aller Phasen wird ein **neues, sauberes Public-Repository** angelegt (das bisherige private Repo bleibt als privates Archiv), sodass weder alte PR-Diffs noch frühere Commits oder große Video-Blobs öffentlich sichtbar sind.

---

## 1. Sicherheit & Datenschutz (Secrets, Historie, persönliche Daten)

1. **API-Keys widerrufen & sauberes Public-Repository:**
   - Ehemaliger OpenWeatherMap-API-Key beim Anbieter gelöscht.
   - Veraltete Video-/Screenshot-Demos (`app/src/main/java/de/jendit/smartmirror/demos/`) sowie persönliche Screenshots aus `devDiary/` entfernen; zum Abschluss erfolgt der Umzug des bereinigten Arbeitsstands in ein neues Public-Repository.
2. **Persönliche/lokale Standort- & Gerätedaten neutralisieren:**
   - Debug-/ViewModel-/Preview-Defaults in `MirrorSettings.kt`, `WeatherViewModel.kt`, `VgnViewModel.kt`, `SmartMirror.kt` (`MockVgnViewModel`) und `VgnDepartures.kt` (`VgnDeparturesPreview`) auf neutrale öffentliche Demo-Werte umstellen (keine privaten Wohnort-Koordinaten oder lokale Haltestellen/Linien).
   - Lokale Dateisystempfade (`$ANDROID_HOME`, `$HOME`) und private LAN-IP-Adressen aus `AGENTS.md`, `.idea/deploymentTargetSelector.xml` und `devDiary/`-Dokumenten entfernen bzw. durch Platzhalter (`$ANDROID_HOME`, `<MIRROR_LAN_IP>`, `~`) ersetzen.
   - Test-/Beispiel-JSON-Dateien mit realen lokalen Haltestellendaten (`VgnExample.json`, `VgnExampleIncident.json`, `info.txt`) entfernen oder anonymisieren.

---

## 2. Dokumentation (`README.md`) inkl. physischer Smart-Mirror-Umsetzung

Eine ausführliche Root-`README.md` erstellen, die sowohl die **Android-Software** als auch den **physischen Bau und Betrieb des Smart Mirrors** nachvollziehbar beschreibt:

1. **Projektvorstellung & Motivation:**
   - Warum ein natives Android-Dashboard (Jetpack Compose, OLED-/Two-Way-Mirror-Schwarz `#000000`, Light- und E-Ink-Modus) ohne Cloud-Zwang und ohne API-Keys.
   - Screenshots der App (Dark Mirror Portrait, Landscape Dashboard, E-Ink, ConfigDialog EN/DE) aus `devDiary/` bzw. einem dedizierten `docs/images/`-Ordner.
2. **Physische Umsetzung des Smart Mirrors (Hardware & Aufbau):**
   - Aufbau hinter Einwegspiegel / Two-Way-Mirror-Glas (Spionspiegel-Prinzip, warum reines `#000000` und reduzierte Opazität entscheidend sind).
   - Verwendete Hardware-Komponenten (Display/Monitor, Rahmen/Gehäuse, Stromversorgung, **Raspberry Pi 4** als Android-Host).
   - Betriebssystem & System-Setup: LineageOS / KonstaKANG Android auf dem Raspberry Pi 4, Kiosk-/24-7-Betrieb, Autostart via `BootReceiver` (inkl. Hinweis auf `SYSTEM_ALERT_WINDOW` / Background-Activity-Launch-Restriktionen ab Android 14+), Display-Orientierung und Fernwartung (ADB over Wi-Fi + `droidVNC-NG` / Remmina).
   - Grobe Nachbau-Anleitung und Fotos des realen Smart Mirrors (direkt vor dem Umzug ins neue Public-Repo in `docs/images/` und `README.md` ergänzen).
3. **Software-Features & Bedienung:**
   - 3×3-Zonen-Grid mit Stapelreihenfolge, Skalierung (`75%–150%`) und automatischer Vollbreite.
   - Module: Uhr/Datum, Wetter (Open-Meteo), ÖPNV (Transitous weltweit + VGN regional), Nachrichten (Tagesschau + Google News RSS).
   - Versteckte Bedienung: Long-Press auf freie Spiegelfläche (Widget-Pointer-Shielding) sowie Tastatur-Shortcuts (`S`, `M`, `Menu`) + 5-Minuten-Inaktivitäts-Timeout.
4. **Build, Installation & Tests:**
   - Voraussetzungen (Android Studio / JDK 11–21 / Android SDK 35, `minSdk = 34`), `./gradlew assembleDebug`, `./gradlew testDebugUnitTest`, `./gradlew connectedDebugAndroidTest`.
5. **Datenquellen, Nutzungsbedingungen & Attribution:**
   - Open-Meteo (CC BY 4.0, Hinweis auf **nicht-kommerzielle Nutzung**), Transitous (`transitous.org/sources`, `© OpenStreetMap contributors` ODbL), VGN, Tagesschau, Google News RSS.

---

## 3. Lizenz, Rechtliches & Play-Store-Vorbereitung

1. **`LICENSE` & `NOTICE` im Projekt-Root anlegen:**
   - **Apache License 2.0** (`LICENSE`, `Copyright 2025-2026 jendit`) sowie `NOTICE` mit Drittanbieter-Attribution.
2. **Asset- & Icon-Lizenzprüfung (inkl. In-App-Attribution):**
   - App-Icon & Bus-Icon (`bus1.xml`): KI-generiert (Gemini) / selbst angepasst.
   - Transit-Icons (`ic_subway`, `ic_train`, `ic_tram`, `ic_transit`): Material Icons (Apache 2.0).
   - Wetter-Icons (`day_*.xml`, `night_*.xml`, etc.): Dovora Interactive Weather Icon Pack (CC BY-SA 4.0) — in `NOTICE` und im `ConfigDialog` (*Display/Darstellung*) ausgewiesen.
3. **Google Play Store Vorbereitung (kostenlos & werbefrei):**
   - `PRIVACY.md` (EN/DE) im Projekt-Root als Datenschutzerklärung für GitHub & Play Console anlegen (keine Datenerhebung, nur lokale DataStore-Speicherung und nutzergewählte API-Abrufe; kompatibel mit Open-Meteo CC BY 4.0 non-commercial).
4. **API-Compliance:**
   - User-Agent-Header in `TransitousRepository.kt` und `NewsRepository.kt` gegen die finale Public-Repo-URL prüfen.

---

## 4. Repository-Struktur & Datei-Hygiene

1. **`src/main/java/` bereinigen:**
   - Video-/Bild-Demos (`app/src/main/java/de/jendit/smartmirror/demos/*.mp4`, `*.webm`, `*.png`), persönliche Notizen (`readme.md`, `data/info.txt`) und rohe API-Dump-Dateien (`WetterTmp.json`, `TagesschauHeadlinesJsonExample.json`, `GoogleNewsRssExample.xml`, etc.) aus dem Produktiv-Quellpfad entfernen bzw. benötigte Test-Fixtures sauber nach `app/src/test/resources/` verschieben.
2. **IDE- & Template-Reste aufräumen:**
   - Lokale `.idea/*.xml`-Dateien (u. a. `deploymentTargetSelector.xml`, `deviceManager.xml`, `misc.xml`, `gradle.xml`) über `.gitignore` ausschließen und aus dem Git-Index entfernen (maximal `codeStyles/` behalten).
   - Standard-Boilerplate (`ExampleUnitTest.kt`, `ExampleInstrumentedTest.kt`) entfernen.
   - Ungenutzte Drawables (`bus2.xml`, `bus3.xml`, ungenutzte Wetter-SVGs) entweder aufräumen oder im `WeatherIconMapper` gezielt zuordnen.
3. **GitHub-Community-Dateien (optional):**
   - GitHub-Actions-Workflow (`.github/workflows/ci.yml`) für automatisierte Unit-Tests und Debug-APK-Builds sowie Issue-/PR-Templates.

---

## 5. Code, Architektur & Release-Readiness

1. **Modularisierung von `ConfigDialog.kt`:**
   - Die aktuell 2.298 Zeilen große Datei in übersichtliche Teilkomponenten aufteilen (`ConfigDialog.kt`, `ModulesTab.kt`, `DisplayTab.kt`, `WeatherTab.kt`, `TransitTab.kt`, `NewsTab.kt`, `ConfigComponents.kt`).
2. **Release-Build & R8/ProGuard-Absicherung:**
   - `app/proguard-rules.pro` um Keep-Regeln (bzw. `@Keep` / `@SerializedName`) für alle Retrofit/Gson-DTOs (`data/weather/`, `data/vgn/`, `data/news/`) erweitern, damit `isMinifyEnabled = true` sicher aktiviert werden kann.
   - Signing-Hinweise (oder optionale Gradle-Signing-Konfiguration über Umgebungsvariablen/lokale `keystore.properties`) dokumentieren.
3. **24/7-Robustheit & Android-Kompatibilität:**
   - Zentraler `OkHttpClient` mit expliziten Connect-/Read-Timeouts (z. B. 10–15 s) für alle Repositories.
   - Defensives Parsing in `VgnRepository.kt` (`ZonedDateTime.parse` via `runCatching`).
   - Debug-Logs (`Log.d`) auf `BuildConfig.DEBUG` begrenzen; `android:allowBackup` und `backup_rules.xml` / `data_extraction_rules.xml` gezielt konfigurieren.
   - Prüfen, ob `minSdk` bewusst bei `34` (Android 14+) bleibt oder für ältere Mirror-Tablets/Pi-Images abgesenkt werden kann, und `BootReceiver`-Hinweise für Android 14+ dokumentieren.
