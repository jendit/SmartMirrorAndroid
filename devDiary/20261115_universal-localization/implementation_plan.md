# Implementation Plan: Universal Localization & API Expansion (`feature/universal-localization`)

- **Date:** 2026-11-15
- **Branch:** `feature/universal-localization`

This plan describes evolving the Smart Mirror app from a setup tailored exclusively to Germany/Franconia (Tagesschau, VGN, German UI) and an OpenWeatherMap API key into a **universally usable, multilingual** dashboard and mirror app without mandatory API keys.

> [!IMPORTANT]
> **Backward Compatibility & Seamless Migration:** Existing DataStore configurations are preserved:
> - Existing coordinates (`weatherLat`, `weatherLon`) continue directly with Open-Meteo (no API key needed).
> - Existing VGN stops (`vgnStopId != null`) migrate automatically to `TransitProvider.VGN`, while fresh installs default to worldwide `TransitProvider.TRANSITOUS`.
> - The unobstructed mirror surface (`EmptyMirrorBackground`, no permanent UI chrome) remains untouched; required attributions (Transitous / Open-Meteo) and app version (`BuildConfig.VERSION_NAME` / `VERSION_CODE`) appear exclusively inside the configuration dialog.

---

## 1. Architecture Overview

```mermaid
flowchart TD
    DS["Preferences DataStore"] --> SR["SettingsRepository"]
    SR --> LOC["AppLanguage / Units / TimeFormat"]
    LOC --> UI["Resources (values / values-de)"]
    SR --> WVM["WeatherViewModel (Open-Meteo, 1h/3h)"]
    SR --> VVM["VgnViewModel (Transitous + VGN)"]
    SR --> NVM["NewsViewModel (Tagesschau + Google News RSS)"]
    SR --> DTVM["DateTimeViewModel (Locale + 12h/24h)"]
    WVM --> WMO["WMO Weather Code & Icon Mapper"]
    VVM --> TR["TransitousRepository (api.transitous.org)"]
    VVM --> VR["VgnRepository (start.vag.de)"]
    NVM --> TS["Tagesschau JSON API"]
    NVM --> GN["Google News RSS Parser"]
```

---

## 2. Localization, Language & Units

- **Configuration fields in `MirrorSettings`:**
  - `appLanguage: AppLanguage` (`AUTO`, `DE`, `EN`)
  - `temperatureUnit: TemperatureUnit` (`AUTO`, `CELSIUS`, `FAHRENHEIT` — `AUTO` reads Android 14+ regional preferences `-u-mu-*` with country fallback)
  - `timeFormatMode: TimeFormatMode` (`AUTO`, `HOUR_24`, `HOUR_12`)
- **Android string resources:**
  - `app/src/main/res/values/strings.xml` (English default fallback)
  - `app/src/main/res/values-de/strings.xml` (German)
  - Live locale resolution in Compose UI via a `LocalizedResources` provider (`createConfigurationContext`) so language switches inside `ConfigDialog` take effect immediately without recreating the Activity.
- **Formatting in widgets & ViewModels:**
  - `DateTimeViewModel`: formats weekday (`EEEE`), date (locale-aware, e.g., `dd. MMMM yyyy` in DE / `MMMM d, yyyy` in EN), and time (`HH:mm` / `h:mm a` depending on `TimeFormatMode` & locale).
  - `WeatherItem`: renders `°C` or converted `°F` per `TemperatureUnit`, while always computing temperature colors from normalized Celsius values.
  - `VgnDepartures`: localizes `Richtung` / `To`, `Linie` / `Line`, `Keine Abfahrten` / `No departures`, `jetzt` / `now`, `abgefahren` / `departed`, and time format (`24h`/`12h`).

---

## 3. Weather: Migration to Open-Meteo (No API Key)

- **Removed mandatory API key:**
  - `WeatherRepository` uses exclusively:
    - Geocoding: `https://geocoding-api.open-meteo.com/v1/search` (`name`, `count`, `language`)
    - Forecast: `https://api.open-meteo.com/v1/forecast` (`latitude`, `longitude`, `hourly=temperature_2m,precipitation_probability,weather_code,is_day`, `timezone=auto`, `forecast_days=2`)
  - `hasValidWeatherConfig` only checks `weatherLat != null && weatherLon != null`.
  - API key field in `ConfigDialog` and OpenWeatherMap key checks are removed; `local.properties` / `BuildConfig.OPEN_WEATHER_API_KEY` are no longer required for weather.
- **Forecast step (`WeatherForecastInterval`):**
  - `THREE_HOURLY` (default: current hour + 3h steps, up to 5 slots as before)
  - `HOURLY` (current hour + 1h steps)
- **Icon & label mapping:**
  - All existing weather drawables (`day_clear`, `night_clear`, `day_partial_cloud`, `cloudy`, `day_rain`, `night_rain`, `rain_thunder`, `snow`, `mist`, `tornado`) remain mapped via WMO code + `is_day` in `WeatherIconMapper.kt`.
  - WMO codes (`0..99`) also map to localized string resources (`strings.xml` DE/EN).

---

## 4. Transit: Parallel Support for Transitous (`api.transitous.org`) + VGN (`start.vag.de`)

- **Provider selection (`TransitProvider`):**
  - `TRANSITOUS` (default for new setups, worldwide)
  - `VGN` (regional provider for Nuremberg/Franconia; automatic default for existing configs with a saved `vgnStopId`)
- **Transitous / MOTIS v2 integration (`TransitousRepository` / `VgnRepository`):**
  - Stop search: `GET https://api.transitous.org/api/v1/geocode?text=...&type=STOP` (with required `User-Agent: SmartMirrorAndroid/1.0 (+https://github.com/jendit/SmartMirrorAndroid)`).
  - Departures: `GET https://api.transitous.org/api/v1/stoptimes?stopId=...&n=60`
  - Mapping onto the shared departure model (`Abfahrt` / `TransitDeparture`):
    - `routeShortName` -> `Linienname`
    - `headsign` (fallback `tripTo.name`) -> `Richtungstext`
    - `place.departure` (ISO UTC -> local timezone) -> `AbfahrtszeitIst`
    - `mode` (`BUS`, `TRAM`, `SUBWAY`, `SUBURBAN`, `REGIONAL_RAIL`, `HIGHSPEED_RAIL`, …) -> `Produkt` for existing icon mapping
    - `directionId` / destination grouping -> compatible with direction display
- **Direction & destination filtering in `ConfigDialog`:**
  - As with VGN, available **lines** and **destinations (`headsign`)** are extracted from current departures.
  - A destination filter (`transitSelectedHeadsigns` for Transitous / `DirectionFilter` for VGN) and destination grouping keep the compact 1- to 2-direction layout on the mirror.
  - Attributions (`Open-Meteo` under `CC BY 4.0` non-commercial, `Transitous Sources` / `© OpenStreetMap` under `ODbL`, and `VAG / VGN`) appear with clickable links in each respective tab and consolidated in the Display tab of `ConfigDialog` — keeping the mirror surface completely clean.

---

## 5. News: Tagesschau (DE) + Google News RSS (International)

- **Source selection (`NewsSourceMode`):**
  - `TAGESSCHAU` (existing API with `regions` and `ressorts`)
  - `GOOGLE_NEWS_RSS` (worldwide Google News RSS feeds with selectable edition/language and topic categories)
- **Google News RSS (`GoogleNewsRssParser`):**
  - Fetched from `https://news.google.com/rss` or `https://news.google.com/rss/headlines/section/topic/<TOPIC>` with `hl`, `gl`, `ceid` parameters (e.g., `DE:de`, `AT:de`, `CH:de`, `US:en`, `GB:en`, `FR:fr`, `ES:es`, `IT:it`, `JP:ja`).
  - Supported topics (`GoogleNewsTopic`): Top Stories, World, National, Business, Technology, Science, Sports, Entertainment, Health.
  - Parsed via `XmlPullParser` (`<item>`: `title`, `pubDate`, `source`, `link`, `guid`):
    - Strips trailing `" - <Publisher>"` suffix from `<title>` when it matches `<source>` (or via final `" - "` split).
    - Subtitle (`firstSentence`) is composed cleanly from publisher (`<source>`) and formatted time/date.
    - `NewsItem.kt` / `News.kt` render Google News RSS entries non-bold (`FontWeight.Normal`) with up to **2 lines** of headline wrapping (`66dp` item height), while Tagesschau keeps its familiar 1-line title + 2-line teaser.
    - RFC-1123 `pubDate` is normalized to ISO-8601 so `mergeAndDeduplicateNews` and sorting behave uniformly.
