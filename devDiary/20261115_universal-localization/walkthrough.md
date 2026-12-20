# Walkthrough: Universal Localization & API Expansion (`feature/universal-localization`)

## Summary of Changes

The app was upgraded for international usability, live language switching (EN/DE), and keyless, globally available data sources:

1. **Localization & Regional Formats:**
   - Complete string resources in `app/src/main/res/values/strings.xml` (EN default) and `app/src/main/res/values-de/strings.xml` (DE).
   - `LocalizationUtils.kt` provides `LocalAppResources`, `LocalAppLanguage`, `rememberLocalizedResources` (via `createConfigurationContext` for instant UI switching without restart), plus localized date/time (`AUTO`, `HOUR_24`, `HOUR_12`) and temperature formatting (`AUTO`, `CELSIUS`, `FAHRENHEIT`). `TemperatureUnit.AUTO` detects the Android 14+ regional preference via the Unicode locale extension `-u-mu-*` (`celsius` / `fahrenhe`), falling back to system country (e.g., `US` → °F, `DE` → °C).
   - Extended `MirrorSettings` with `appLanguage`, `temperatureUnit`, `timeFormatMode`, `weatherForecastInterval`, `transitProvider`, `transitStopId`, `transitStopName`, `transitSelectedLines`, `transitSelectedHeadsigns`, `newsSource`, `googleNewsEdition`, and `googleNewsTopics`.
   - Backward-compatible DataStore migration in `SettingsRepository.kt`: existing setups with `VGN_STOP_ID` stay automatically on `TransitProvider.VGN`.

2. **Weather (Keyless Open-Meteo):**
   - `WeatherRepository.kt` and `WeatherApiResponse.kt` now use `api.open-meteo.com/v1/forecast` (hourly forecast including `weather_code`, `is_day`, `precipitation_probability`) and `geocoding-api.open-meteo.com/v1/search`.
   - Completely removed `OPEN_WEATHER_API_KEY` from `app/build.gradle.kts`, `MirrorSettings`, and `ConfigDialog`.
   - `WeatherIconMapper.kt` maps WMO weather codes + `is_day` to existing icons and localized strings; `WeatherViewModel` supports 3h and 1h forecast intervals (`WeatherForecastInterval`).
   - Inside both the Weather tab and consolidated Display tab, `ConfigDialog` clearly credits **Open-Meteo** under **CC BY 4.0** (clickable links to `open-meteo.com` and `creativecommons.org/licenses/by/4.0/`).

3. **Transit (`api.transitous.org` + VGN side by side):**
   - `TransitousRepository.kt` integrates worldwide MOTIS/GTFS-RT routing (`api.transitous.org/api/v1/geocode` and `/api/v1/stoptimes`) with a dedicated `User-Agent` (`SmartMirrorAndroid/${BuildConfig.VERSION_NAME}`) and local timezone conversion for UTC ISO timestamps.
   - `VgnRepository` remains selectable in parallel for Nuremberg/Franconia (including VGN service alerts).
   - `VgnViewModel` and `VgnDepartures.kt` support line and destination/direction filtering (`selectedHeadsigns`, automatic top-2 direction grouping for Transitous). In the Transit tab (directly below provider selection) and consolidated in the Display tab, `ConfigDialog` renders clickable attribution links to **`https://transitous.org/sources/`**, **`© OpenStreetMap contributors` (ODbL)**, and open GTFS/GTFS-RT feeds so the main screen remains unobstructed.

4. **News (Tagesschau + Google News RSS):**
   - `GoogleNewsRssParser.kt` and `NewsRepository.kt` complement Tagesschau with worldwide Google News RSS feeds supporting selectable country editions (`GoogleNewsEdition`: DE, AT, CH, US, GB, CA, AU, FR, ES, IT) and topics (`GoogleNewsTopic`).
   - Trailing `" – Publisher"` suffixes are cleanly stripped from titles and shown as source + timestamp in the subtitle line.
   - `News.kt` & `NewsItem.kt` render Google News RSS headlines via `WidgetDisplayStyle.newsSource` with `FontWeight.Normal` (`15sp` / `19sp` line height), **2-line wrapping** (`maxLines = 2`), a compact single-line source row, and `66dp` item height (`Tagesschau` retains bold + 1 line + 2-line teaser).

5. **Semantic Versioning (`1.1.0` / `versionCode = 2`):**
   - `app/build.gradle.kts` bumps `versionCode` to `2` and introduces SemVer with `versionName = "1.1.0"`.
   - `TransitousRepository.kt` (OkHttp interceptor) and `NewsRepository.kt` use `BuildConfig.VERSION_NAME` dynamically in their `User-Agent` headers.
   - `ConfigDialog.kt` displays the current version as a compact badge (`v1.1.0`) directly in the dialog header and with build number (`App version: 1.1.0 (Build 2)`) under *Data Sources & Licenses* in the Display tab.

## Verification

- **Unit Tests (`./gradlew testDebugUnitTest`):**
  - 37/37 unit tests passed (`0` failed, `0` skipped), including:
    - `UniversalProvidersAndLocalizationTest` (8 tests: Open-Meteo WMO codes & interval filtering, Transitous stop/stoptime JSON + headsign grouping + `User-Agent` header check, Google News RSS XML parsing & topic URLs, temperature/`AUTO` detection & time formatting)
    - `SettingsViewModelAndSerializationTest` (5 tests including legacy VGN migration)
    - `WeatherViewModelTest` (3 tests), `VgnViewModelTest` (2 tests), `NewsViewModelTest` (4 tests), `DateTimeViewModelTest` (2 tests), `VgnAndWeatherHelpersTest` (12 tests), `ExampleUnitTest` (1 test)
- **Debug APK (`./gradlew assembleDebug`):** Built successfully.
- **Instrumented UI Tests (`./gradlew connectedDebugAndroidTest` on `SmartMirror_Portrait(AVD) - 15`):**
  - 14/14 Compose UI tests passed (`0` failed, `0` skipped), including live language switching (`EN` ↔ `DE`), temperature unit (`AUTO` / `°C` ↔ `°F`), transit provider (`VGN` ↔ `Transitous`), news source (`Tagesschau` ↔ `Google News RSS`), 3×3 grid, widget pointer shield, E-Ink mode, plus content & link verification (`Open-Meteo.com`, `CC BY 4.0`, `transitous.org/sources/`, `© OpenStreetMap`, `ODbL`, `VAG / VGN`) in EN/DE with a clean main mirror screen.
- **Hardware Deployment & Emulator Tuning:** Debug APK (`1.1.0`, Build `2`) installed on the physical Smart Mirror (`Pi 4`, `<MIRROR_LAN_IP>:5555`) and verified via Remmina (`droidVNC-NG`); local AVD configs (`SmartMirror_Portrait`, `SmartMirror_Landscape`, `SmartMirror_Pixel10Pro`) tuned for smoother rendering (`hw.ramSize=2048`, `hw.gpu.mode=host`).

## Emulator Screenshots (`SmartMirror_Portrait`)

| Initial Setup (EN) | Display Tab (Language & Units) |
| --- | --- |
| ![Initial Config Dialog](screenshot_01_initial_config.png) | ![Display Tab](screenshot_02_display_tab.png) |

| Transit Tab (Transitous Live Search) | News Tab (Google News RSS) |
| --- | --- |
| ![Transit Tab](screenshot_03_transit_tab.png) | ![News Tab](screenshot_04_news_tab.png) |

| Main Mirror (Dark EN · Live APIs) | Config Live DE | Main Mirror (Dark DE · 24h) |
| --- | --- | --- |
| ![Mirror Dark EN](screenshot_05_mirror_dark_en.png) | ![Config DE](screenshot_06_config_de.png) | ![Mirror Dark DE](screenshot_07_mirror_dark_de.png) |

| Transit Attribution (Transitous · OSM ODbL) |
| --- |
| ![Transit Attribution](screenshot_10_transit_attribution.png) |
