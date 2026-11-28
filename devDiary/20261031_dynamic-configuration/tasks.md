# Tasks: Dynamische & persistente Smart-Mirror-Konfiguration

- **Datum:** 2026-10-31
- **Branch:** `feature/dynamic-configuration`

- [x] **1. Build & Dependencies vorbereiten**
  - [x] `androidx.datastore:datastore-preferences` in `libs.versions.toml` & `app/build.gradle.kts` einbinden (und ungenutztes `firebase-sessions` entfernen)
  - [x] `OPEN_WEATHER_API_KEY` aus der getrackten `gradle.properties` entfernen, nach `local.properties` (ungetrackt) umziehen, im `release`-Build auf `""` setzen und im `debug`-Build aus `local.properties` lesen
- [x] **2. Persistenz & Einstellungs-Modell (`data/settings/`)**
  - [x] `MirrorSettings` (inkl. `DirectionFilter`, Tagesschau-Bundesländer & Ressorts sowie vorausgefüllter Wetter-Defaults im Debug-Build via `defaultForCurrentBuild`) definieren
  - [x] `SettingsRepository` (Interface + DataStore-Implementierung + In-Memory-Implementierung für Previews/Tests) erstellen
- [x] **3. Repositories & APIs dynamisch machen**
  - [x] `WeatherRepository`: `@Query`-Parameter für Forecast + Geocoding-Suche (`/geo/1.0/direct`)
  - [x] `VgnRepository`: Haltestellensuche (`/dm/api/v1/haltestellen/VGN`) + dynamische Abfahrten (`/dm/api/v1/abfahrten/VGN/{stopId}`)
  - [x] `NewsRepository` & `NewsApiResponse`: Package `de.jendit.smartmirror.data.news`, dynamische Regionen-/Ressort-Abrufe inkl. Merge & Deduplizierung
- [x] **4. ViewModels an `MirrorSettings` anbinden**
  - [x] `SettingsViewModel` (Entwurfs-State für den Dialog, Live-Suche für Wetter-Ort & VGN-Haltestelle/Linien/Richtungen, Speichern & Anwenden)
  - [x] `WeatherViewModel`, `VgnViewModel`, `NewsViewModel`: Reaktive Beobachtung von `SettingsRepository` inkl. sofortigem Live-Reload & Pausieren bei deaktiviertem Modul
- [x] **5. UI: Hauptbildschirm, Widgets & Vollbild-Konfigurationsdialog**
  - [x] Verkehrsmittel-Vektor-Icons (`ic_tram.xml`, `ic_subway.xml`, `ic_train.xml`, `ic_transit.xml`) anlegen & `VgnDepartures.kt` erweitern (Liniennummern, Richtungsfilter, Fallbacks, optionaler Header, dynamische Störungsfilterung)
  - [x] `SmartMirror.kt`: Long-Press-Layer ausschließlich auf freien Flächen hinter den Widgets + Key-Shortcut + Ein-/Ausblenden aller 4 Widgets + Erststart-Öffnung
  - [x] `ConfigDialog.kt`: Dunkelgraues Vollbild-Fenster (`#1E1E24`) mit klarer Überschrift, 4 Tabs (*Module*, *Wetter*, *ÖPNV (VGN)*, *News*), Speichern/Abbrechen & 5-Minuten-Inaktivitäts-Timeout
- [x] **6. Tests, Emulator-Prüfung & Projektdokumentation**
  - [x] Unit-Tests aktualisieren & neue Tests für `SettingsRepository`, `NewsRepository`, VGN-Filterung, Debug/Release-Defaults und ViewModels ergänzen
  - [x] Instrumentierte Compose-UI-Tests aktualisieren/erweitern & auf Emulator `"SmartMirror Portrait"` ausführen (9/9 grün)
  - [x] `AGENTS.md` sowie `devDiary`-Struktur und Projekt-Regel anlegen
