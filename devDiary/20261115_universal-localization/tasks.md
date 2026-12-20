# Tasks: Universal Localization & API Expansion (`feature/universal-localization`)

- [x] Create feature branch `feature/universal-localization` & align design decisions via `/grill-me`
- [x] Create `devDiary/20261115_universal-localization/` and link it in `devDiary/README.md`
- [x] Localization infrastructure & string resources (`values/strings.xml`, `values-de/strings.xml`, `AppLanguage`, `TemperatureUnit`, `TimeFormatMode`)
- [x] Extend `MirrorSettings.kt` & `SettingsRepository.kt` (including backward-compatible migration for existing VGN/weather data and `TemperatureUnit.AUTO`)
- [x] Implement `TemperatureUnit.AUTO` using Android 14+ regional preferences (`-u-mu-*`) & system country fallback in `LocalizationUtils.kt` and `WeatherItem.kt`
- [x] Migrate weather to Open-Meteo (`WeatherRepository.kt`, `WeatherApiResponse.kt`, `WeatherIconMapper.kt` with WMO mapping, `WeatherViewModel.kt`, `WeatherItem.kt`)
- [x] Add `api.transitous.org` alongside VGN (`TransitousRepository` / `VgnRepository`, `VgnViewModel.kt`, `VgnDepartures.kt`, destination/line selection)
- [x] Add Google News RSS (`GoogleNewsRssParser`, `NewsRepository.kt`, `NewsViewModel.kt`, `News.kt`, 2-line non-bold rendering in `NewsItem.kt`)
- [x] Make `DateTimeViewModel.kt`, `SmartMirror.kt`, and `ConfigDialog.kt` fully multilingual (DE/EN) including clickable source/license attributions (`Open-Meteo CC BY 4.0`, `Transitous / OpenStreetMap ODbL`, `VGN`) and SemVer version badge (`v1.1.0` / Build `2`)
- [x] Expand unit tests (`testDebugUnitTest`, 37/37) & instrumented Compose UI tests (`connectedDebugAndroidTest`, 14/14), including EN/DE verification of all source/license texts & URLs, SemVer, and `User-Agent` headers
- [x] Build debug APK (`assembleDebug`), verify on AVD (`SmartMirror_Portrait`) & deploy to physical Smart Mirror (`Pi 4` via ADB + Remmina VNC)
- [x] Update `walkthrough.md` (with screenshots) & `AGENTS.md`
