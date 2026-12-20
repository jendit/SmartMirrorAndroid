# Tasks: Dynamic & Persistent Smart Mirror Configuration

- **Date:** 2026-10-31
- **Branch:** `feature/dynamic-configuration`

- [x] **1. Prepare Build & Dependencies**
  - [x] Add `androidx.datastore:datastore-preferences` to `libs.versions.toml` & `app/build.gradle.kts` (and remove unused `firebase-sessions`)
  - [x] Remove `OPEN_WEATHER_API_KEY` from tracked `gradle.properties`, move it to untracked `local.properties`, set it to `""` in `release` builds, and read it from `local.properties` in `debug` builds
- [x] **2. Persistence & Settings Model (`data/settings/`)**
  - [x] Define `MirrorSettings` (including `DirectionFilter`, Tagesschau federal states & sections, and pre-filled debug weather defaults via `defaultForCurrentBuild`)
  - [x] Create `SettingsRepository` (interface + DataStore implementation + in-memory implementation for previews/tests)
- [x] **3. Make Repositories & APIs Dynamic**
  - [x] `WeatherRepository`: `@Query` parameters for forecast + geocoding search (`/geo/1.0/direct`)
  - [x] `VgnRepository`: stop search (`/dm/api/v1/haltestellen/VGN`) + dynamic departures (`/dm/api/v1/abfahrten/VGN/{stopId}`)
  - [x] `NewsRepository` & `NewsApiResponse`: move to `de.jendit.smartmirror.data.news`, add dynamic region/section fetches with merge & deduplication
- [x] **4. Wire ViewModels to `MirrorSettings`**
  - [x] `SettingsViewModel` (draft dialog state, live search for weather location & VGN stops/lines/directions, save & apply)
  - [x] `WeatherViewModel`, `VgnViewModel`, `NewsViewModel`: reactive observation of `SettingsRepository` with immediate live reload & pausing when a module is disabled
- [x] **5. UI: Main Screen, Widgets & Fullscreen Config Dialog**
  - [x] Add transit mode vector icons (`ic_tram.xml`, `ic_subway.xml`, `ic_train.xml`, `ic_transit.xml`) & extend `VgnDepartures.kt` (line numbers, direction filter, fallbacks, optional header, dynamic alert filtering)
  - [x] `SmartMirror.kt`: long-press layer strictly on empty areas behind widgets + keyboard shortcut + show/hide for all 4 widgets + first-launch opening
  - [x] `ConfigDialog.kt`: dark gray fullscreen window (`#1E1E24`) with clear heading, 4 tabs (*Modules*, *Weather*, *Transit (VGN)*, *News*), save/cancel & 5-minute inactivity timeout
- [x] **6. Tests, Emulator Check & Project Documentation**
  - [x] Update unit tests & add new tests for `SettingsRepository`, `NewsRepository`, VGN filtering, debug/release defaults, and ViewModels
  - [x] Update/expand instrumented Compose UI tests & run on emulator `"SmartMirror Portrait"` (9/9 passing)
  - [x] Create `AGENTS.md`, `devDiary` structure, and project workflow rule
