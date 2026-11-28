# Umsetzungsplan: Dynamische & persistente Smart-Mirror-Konfiguration

- **Datum:** 2026-10-31
- **Branch:** `feature/dynamic-configuration`

Dieser Plan fasst alle Design-Entscheidungen zusammen, um den Smart Mirror universeller und ortsunabhängig konfigurierbar zu machen, ohne die reine Spiegel-Oberfläche durch sichtbare Buttons zu beeinträchtigen.

> [!IMPORTANT]
> **Spiegel-Prinzip im Normalbetrieb:** Auf dem Hauptbildschirm ([SmartMirror.kt](../../app/src/main/java/de/jendit/smartmirror/ui/composables/SmartMirror.kt)) werden keinerlei zusätzliche Icons, Rahmen oder Ripple-Effekte gerendert. Der Hintergrund bleibt `#000000`.

---

## 1. Architektur-Überblick

```mermaid
flowchart LR
    DS["Preferences DataStore"] --> SR["SettingsRepository (Flow)"]
    SR --> SVM["SettingsViewModel"]
    SR --> WVM["WeatherViewModel"]
    SR --> VVM["VgnViewModel"]
    SR --> NVM["NewsViewModel"]
    SVM <--> CD["ConfigDialog (Vollbild-Fenster)"]
    WVM --> WR["WeatherRepository (Forecast + Geocoding)"]
    VVM --> VR["VgnRepository (Haltestellen + Abfahrten)"]
    NVM --> NR["NewsRepository (Regionen + Ressorts)"]
```

- **Persistenz (`SettingsRepository` + `MirrorSettings`):**
  - Dependency `androidx.datastore:datastore-preferences` in [libs.versions.toml](../../gradle/libs.versions.toml) und [app/build.gradle.kts](../../app/build.gradle.kts).
  - Speichert sämtliche Einstellungen persistent über App-Neustarts und System-Reboots ([BootReceiver.kt](../../app/src/main/java/de/jendit/smartmirror/BootReceiver.kt)) hinweg.
  - Exponiert `settingsFlow: Flow<MirrorSettings>`. Sobald der Config-Dialog gespeichert wird, reagieren alle ViewModels reaktiv auf die geänderten Parameter und lösen **sofort** einen Neuabruf (`forceUpdate`) aus.

---

## 2. Datenmodell `MirrorSettings` & Erststart-Verhalten

Paketstruktur unter `de.jendit.smartmirror.data.settings`:

| Bereich | Felder in `MirrorSettings` | Erststart-Defaults |
| :--- | :--- | :--- |
| **Status & Module** | `isConfigured: Boolean`, `showClock: Boolean`, `showWeather: Boolean`, `showVgn: Boolean`, `showNews: Boolean` | `isConfigured = false`, `showClock = true`, `showNews = true`, `showWeather = true`, `showVgn = false` (bis Haltestelle gewählt) |
| **Wetter** | `weatherCityName: String`, `weatherLat: Double?`, `weatherLon: Double?`, `weatherApiKey: String` | **Release-Build:** Leer (`null` / `""`), eigener API-Key und Ort werden im Dialog gesetzt.<br>**Debug-Build:** Automatisch vorausgefüllt mit `Nürnberg, Bayern, DE` (Nürnberg Zentrum) sowie `OPEN_WEATHER_API_KEY` aus der ungetrackten `local.properties`. |
| **ÖPNV (VGN)** | `vgnStopId: Int?`, `vgnStopName: String`, `vgnSelectedLines: Set<String>` (leer = alle Linien), `vgnDirectionFilter: DirectionFilter` (`BOTH`, `DIRECTION_1`, `DIRECTION_2`), `vgnDirection1Fallback: String`, `vgnDirection2Fallback: String`, `vgnShowStopHeader: Boolean` | Keine feste Haltestelle (`null`), `BOTH`, `vgnShowStopHeader = false` |
| **News** | `newsRegions: Set<Int>` (`1..16`), `newsRessorts: Set<String>` (`inland`, `ausland`, `wirtschaft`, `sport`, `wissen`, `investigativ`) | `newsRegions = emptySet()`, `newsRessorts = setOf("inland")` (überregionale Inland-News) |

- **Erststart:** Ist `isConfigured == false`, öffnet sich nach dem App-Start automatisch das Konfigurationsfenster. Beim ersten Speichern (oder Überspringen) wird `isConfigured = true` gesetzt.

---

## 3. Unsichtbarer Trigger & Vollbild-Konfigurationsfenster

### Trigger auf dem Hauptbildschirm ([SmartMirror.kt](../../app/src/main/java/de/jendit/smartmirror/ui/composables/SmartMirror.kt) & [MainActivity.kt](../../app/src/main/java/de/jendit/smartmirror/MainActivity.kt))
- **Maus & Touch – ausschließlich auf „leeren“ Bereichen:**
  - Ein dedizierter Hintergrund-Layer (`EmptyMirrorBackground`) erhält `detectTapGestures(onLongPress = { ... })` ohne visuelle Ripple-Indication.
  - Die 4 Widget-Container (`Weather`, `DateAndTime`, `VgnDepartures`, `News`) liegen in der Z-Order **über** diesem Hintergrund-Layer und schirmen ihre eigene Fläche per `widgetPointerShield` ab, sodass ein Long-Press auf einem Widget **nicht** den Config-Dialog öffnet und die Widgets für spätere eigene Interaktionen vorbereitet sind.
- **Tastatur / Remote:** Zusätzlicher Key-Handler (`onPreviewKeyEvent`) für Taste `S`, `M` oder `Menu` zum Öffnen und `Esc` zum Schließen.

### Vollbild-Dialog ([ConfigDialog.kt](../../app/src/main/java/de/jendit/smartmirror/ui/composables/settings/ConfigDialog.kt))
- Eigenes, bildschirmfüllendes Compose-`Dialog`-Fenster (`DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false)`).
- **Dunkles, aber nicht tiefschwarzes Design:** Bewusst abgesetzter dunkelgrauer Hintergrund (`#1E1E24`) statt `#000000` sowie prominente Kopfzeile **„Smart Mirror – Konfiguration“**.
- **4 übersichtliche Tabs** (optimiert für Maus- & Touch-Bedienung):
  1. **Module:** Ein-/Ausschalter (`Switch`) für *Uhrzeit & Datum*, *Wetter*, *ÖPNV (VGN)* und *News*.
  2. **Wetter:** Eingabefeld für den persönlichen **OpenWeatherMap API-Key** + Suchfeld für Städtenamen über die OpenWeatherMap Geocoding-API (`/geo/1.0/direct`).
  3. **ÖPNV (VGN):**
     - Live-Suche nach Haltestellennamen (`/dm/api/v1/haltestellen/VGN?name=...`).
     - Automatisches Laden der an dieser Haltestelle verkehrenden Linien & Richtungsziele (`/dm/api/v1/abfahrten/VGN/{stopId}?timespan=180`).
     - Auswahl per Filter-Chips (*Alle Linien* oder einzelne/mehrere Linien) + manuelle Linienergänzung.
     - Richtungsauswahl (*Beide*, *Nur Richtung 1*, *Nur Richtung 2*) inkl. Speicherung der ermittelten `Richtungstext`-Fallbacks.
     - Schalter für optionale Haltestellen-/Linienanzeige im Widget-Header.
  4. **News:** Multi-Select-Chips für **Bundesländer** (`1` bis `16`) und **Ressorts** (*Inland*, *Ausland*, *Wirtschaft*, *Wissen*, *Sport*, *Investigativ*).
- **Sicherheits-Timeout:** Automatischer Dialog-Close nach **5 Minuten** ohne Interaktion (sofern `isConfigured == true`).

---

## 4. Anpassungen an Datenquellen, ViewModels & Widgets

- **Wetter** ([WeatherRepository.kt](../../app/src/main/java/de/jendit/smartmirror/data/weather/WeatherRepository.kt), [WeatherViewModel.kt](../../app/src/main/java/de/jendit/smartmirror/viewmodel/WeatherViewModel.kt)): Dynamische `@Query`-Parameter für Forecast + Geocoding-Suche, Live-Reload bei Einstellungsänderung.
- **ÖPNV / VGN** ([VgnRepository.kt](../../app/src/main/java/de/jendit/smartmirror/data/vgn/VgnRepository.kt), [VgnViewModel.kt](../../app/src/main/java/de/jendit/smartmirror/viewmodel/VgnViewModel.kt), [VgnDepartures.kt](../../app/src/main/java/de/jendit/smartmirror/ui/composables/VgnDepartures.kt)): Haltestellensuche, dynamische Linien- & Richtungsfilterung, passendes Verkehrsmittel-Icon (Bus, Tram, U-Bahn, S-Bahn, Gemischt), Linienpräfix bei mehreren Linien und dynamische Störungsfilterung.
- **News** ([NewsRepository.kt](../../app/src/main/java/de/jendit/smartmirror/data/news/NewsRepository.kt), [NewsViewModel.kt](../../app/src/main/java/de/jendit/smartmirror/viewmodel/NewsViewModel.kt)): Package-Bereinigung (`de.jendit.smartmirror.data.news`), paralleler Abruf von `regions` und `ressort` inkl. Deduplizierung über `shareURL` und chronologischer Sortierung.
