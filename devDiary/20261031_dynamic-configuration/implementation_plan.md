# Implementation Plan: Dynamic & Persistent Smart Mirror Configuration

- **Date:** 2026-10-31
- **Branch:** `feature/dynamic-configuration`

This plan summarizes all design decisions to make the Smart Mirror universally and location-independently configurable without cluttering the pure mirror surface with visible buttons.

> [!IMPORTANT]
> **Mirror Principle in Normal Operation:** No additional icons, borders, or ripple effects are rendered on the main screen ([SmartMirror.kt](../../app/src/main/java/de/jendit/smartmirror/ui/composables/SmartMirror.kt)). The background stays `#000000`.

---

## 1. Architecture Overview

```mermaid
flowchart LR
    DS["Preferences DataStore"] --> SR["SettingsRepository (Flow)"]
    SR --> SVM["SettingsViewModel"]
    SR --> WVM["WeatherViewModel"]
    SR --> VVM["VgnViewModel"]
    SR --> NVM["NewsViewModel"]
    SVM <--> CD["ConfigDialog (Fullscreen Window)"]
    WVM --> WR["WeatherRepository (Forecast + Geocoding)"]
    VVM --> VR["VgnRepository (Stops + Departures)"]
    NVM --> NR["NewsRepository (Regions + Sections)"]
```

- **Persistence (`SettingsRepository` + `MirrorSettings`):**
  - Dependency `androidx.datastore:datastore-preferences` in [libs.versions.toml](../../gradle/libs.versions.toml) and [app/build.gradle.kts](../../app/build.gradle.kts).
  - Persists all settings across app restarts and system reboots ([BootReceiver.kt](../../app/src/main/java/de/jendit/smartmirror/BootReceiver.kt)).
  - Exposes `settingsFlow: Flow<MirrorSettings>`. As soon as the config dialog is saved, all ViewModels react to the updated parameters and **immediately** trigger a refresh (`forceUpdate`).

---

## 2. `MirrorSettings` Data Model & First-Launch Behavior

Package structure under `de.jendit.smartmirror.data.settings`:

| Area | Fields in `MirrorSettings` | First-Launch Defaults |
| :--- | :--- | :--- |
| **Status & Modules** | `isConfigured: Boolean`, `showClock: Boolean`, `showWeather: Boolean`, `showVgn: Boolean`, `showNews: Boolean` | `isConfigured = false`, `showClock = true`, `showNews = true`, `showWeather = true`, `showVgn = false` (until a stop is selected) |
| **Weather** | `weatherCityName: String`, `weatherLat: Double?`, `weatherLon: Double?`, `weatherApiKey: String` | **Release build:** Empty (`null` / `""`), user sets their own API key and location in the dialog.<br>**Debug build:** Pre-filled with `Nürnberg, Bayern, DE` (Nuremberg city center) and `OPEN_WEATHER_API_KEY` from the untracked `local.properties`. |
| **Transit (VGN)** | `vgnStopId: Int?`, `vgnStopName: String`, `vgnSelectedLines: Set<String>` (empty = all lines), `vgnDirectionFilter: DirectionFilter` (`BOTH`, `DIRECTION_1`, `DIRECTION_2`), `vgnDirection1Fallback: String`, `vgnDirection2Fallback: String`, `vgnShowStopHeader: Boolean` | No fixed stop (`null`), `BOTH`, `vgnShowStopHeader = false` |
| **News** | `newsRegions: Set<Int>` (`1..16`), `newsRessorts: Set<String>` (`inland`, `ausland`, `wirtschaft`, `sport`, `wissen`, `investigativ`) | `newsRegions = emptySet()`, `newsRessorts = setOf("inland")` (national news) |

- **First Launch:** When `isConfigured == false`, the configuration dialog opens automatically after app startup. On the first save (or skip), `isConfigured = true` is set.

---

## 3. Invisible Trigger & Fullscreen Configuration Dialog

### Trigger on the Main Screen ([SmartMirror.kt](../../app/src/main/java/de/jendit/smartmirror/ui/composables/SmartMirror.kt) & [MainActivity.kt](../../app/src/main/java/de/jendit/smartmirror/MainActivity.kt))
- **Mouse & Touch – exclusively on empty areas:**
  - A dedicated background layer (`EmptyMirrorBackground`) receives `detectTapGestures(onLongPress = { ... })` without visual ripple indication.
  - The 4 widget containers (`Weather`, `DateAndTime`, `VgnDepartures`, `News`) sit **above** this background layer in Z-order and shield their own bounds via `widgetPointerShield`, so a long-press on a widget does **not** open the config dialog and widgets stay ready for future interactions.
- **Keyboard / Remote:** Additional key handler (`onPreviewKeyEvent`) for `S`, `M`, or `Menu` to open and `Esc` to close.

### Fullscreen Dialog ([ConfigDialog.kt](../../app/src/main/java/de/jendit/smartmirror/ui/composables/settings/ConfigDialog.kt))
- Dedicated fullscreen Compose `Dialog` window (`DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false)`).
- **Dark, non-pitch-black design:** Deliberately distinct dark gray background (`#1E1E24`) instead of `#000000`, with a prominent header **"Smart Mirror – Configuration"**.
- **4 clear tabs** (optimized for mouse & touch):
  1. **Modules:** Toggle switches (`Switch`) for *Time & Date*, *Weather*, *Transit (VGN)*, and *News*.
  2. **Weather:** Input field for a personal **OpenWeatherMap API key** + city search field via the OpenWeatherMap Geocoding API (`/geo/1.0/direct`).
  3. **Transit (VGN):**
     - Live stop-name search (`/dm/api/v1/haltestellen/VGN?name=...`).
     - Automatic loading of lines & direction destinations serving that stop (`/dm/api/v1/abfahrten/VGN/{stopId}?timespan=180`).
     - Filter chip selection (*All Lines* or single/multiple lines) + manual line entry.
     - Direction filter (*Both*, *Direction 1 Only*, *Direction 2 Only*) including persistence of discovered `Richtungstext` fallbacks.
     - Toggle for optional stop/line display in the widget header.
  4. **News:** Multi-select chips for **German federal states** (`1` to `16`) and **sections** (*National*, *World*, *Business*, *Science*, *Sports*, *Investigative*).
- **Safety Timeout:** Automatic dialog close after **5 minutes** without interaction (when `isConfigured == true`).

---

## 4. Data Source, ViewModel & Widget Updates

- **Weather** ([WeatherRepository.kt](../../app/src/main/java/de/jendit/smartmirror/data/weather/WeatherRepository.kt), [WeatherViewModel.kt](../../app/src/main/java/de/jendit/smartmirror/viewmodel/WeatherViewModel.kt)): Dynamic `@Query` parameters for forecast + geocoding search, live reload on settings change.
- **Transit / VGN** ([VgnRepository.kt](../../app/src/main/java/de/jendit/smartmirror/data/vgn/VgnRepository.kt), [VgnViewModel.kt](../../app/src/main/java/de/jendit/smartmirror/viewmodel/VgnViewModel.kt), [VgnDepartures.kt](../../app/src/main/java/de/jendit/smartmirror/ui/composables/VgnDepartures.kt)): Stop search, dynamic line & direction filtering, matching transit mode icon (bus, tram, subway, commuter rail, mixed), line prefix when multiple lines are shown, and dynamic service-alert filtering.
- **News** ([NewsRepository.kt](../../app/src/main/java/de/jendit/smartmirror/data/news/NewsRepository.kt), [NewsViewModel.kt](../../app/src/main/java/de/jendit/smartmirror/viewmodel/NewsViewModel.kt)): Package cleanup (`de.jendit.smartmirror.data.news`), parallel fetching of `regions` and `ressort` with deduplication by `shareURL` and chronological sorting.
