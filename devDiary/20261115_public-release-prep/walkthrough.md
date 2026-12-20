# Walkthrough: Public Release Preparation (`feature/public-release-prep`)

## Status Summary (2026-11-21)

### Phase 1: Security & Privacy – Completed
- **Release strategy finalized:** The former OpenWeatherMap API key was deleted with the provider. At the end of all phases, a **new, clean public repository** is created (keeping the previous private repo as an archive) so neither old PR diffs nor earlier commits or large video blobs are publicly visible.
- **Neutral Nuremberg defaults:**
  - Switched weather debug default in `MirrorSettings.kt` and `WeatherViewModel.kt` to Nuremberg city center (`49.4521, 11.0767`).
  - Switched VGN defaults, mocks, and previews in `VgnViewModel.kt`, `SmartMirror.kt` (`MockVgnViewModel`), and `VgnDepartures.kt` (`VgnDeparturesPreview`, `extractShortIncidentInfo`) to `Nürnberg Hauptbahnhof` (`stopId = 510`), line `U1` (`Fürth Hardhöhe` / `Langwasser Süd`).
  - Updated all unit and Compose UI tests (`SettingsViewModelAndSerializationTest`, `VgnAndWeatherHelpersTest`, `VgnViewModelTest`, `SmartMirrorComposeTest`) accordingly.
- **Cleaned files & media:**
  - Removed personal API dump files (`info.txt`, `VgnExample.json`, `VgnExampleIncident.json`, `OpenWeatherFreeExample.json`) and `demos/` (`*.mp4`, `*.webm`, `*.png`).
  - Reviewed all 22 screenshots in `devDiary/` and removed the 2 affected screenshots (`screenshot_08_google_news_wrapped.png` and `screenshot_09_weather_attribution.png` in `devDiary/20261115_universal-localization/`) along with their Markdown references.
  - Anonymized local user paths and private LAN IP in `AGENTS.md`, `.idea/deploymentTargetSelector.xml`, and `devDiary/`.
- **Verification:** Sensitive-data grep (`0` hits), `./gradlew testDebugUnitTest assembleDebug compileDebugAndroidTestKotlin` passing.

### Phase 2: License, Legal & Play Store Foundation – Completed (2026-11-22)
- **Open-source license:** Added **Apache License 2.0** as `LICENSE` (`Copyright 2025-2026 jendit`) at repo root.
- **Asset & icon attribution:**
  - Added `NOTICE` at repo root (Dovora Interactive Weather Icons CC BY-SA 4.0, Google Material Icons Apache 2.0, AI-generated/refined app & bus icons, and all API data sources).
  - Added in-app attribution `IconsAttributionText()` in `ConfigDialog.kt` (*Display* tab) with DE/EN strings.
- **Google Play Store foundation:** Created bilingual `PRIVACY.md` (EN/DE) at repo root for the planned free, ad-free Play Store release.
- **`User-Agent` URL confirmed:** Final public repo name stays `https://github.com/jendit/SmartMirrorAndroid` (renaming the previous private repo to an archive and creating the new public repo happen after Phase 5).

### Phase 3: `README.md` & Project Documentation – Completed (2026-11-22)
- **Curated app screenshots & hardware photos:** Placed 7 app screenshots + 6 real photos of the physical smart mirror build (wall mount, close-up of color-coded weather behind spy-mirror glass, construction sketch, wood frame, interior with 21" portable monitor & Raspberry Pi 4, French-cleat wall mount) in `docs/images/`.
- **Photo privacy (EXIF stripping):** Losslessly stripped GPS/EXIF metadata (`0x8825`) from all 6 smartphone JPEGs while preserving upright orientation.
- **Completed English root `README.md`:** Includes project overview, concise origin story (2017 through the current AI-agent iteration, linking to the 2017 blog post), app screenshot gallery, features/controls, full hardware build guide with all 6 photos, *AI-Assisted Development* section, build/test instructions, data source/icon attributions, and links to `PRIVACY.md`, `LICENSE`, and `NOTICE`.

### Phase 4: Repository Structure & File Hygiene – Completed (2026-11-28)
- **Cleaned source path:** Removed 7 non-Kotlin leftovers (`readme.md`, `GoogleNewsRssExample.xml`, `TagesschauHeadlinesJsonExample.json`, `WeatherExample_10763.json`, `WeatherForecastMosmis.json`, `WetterExample.json`, `WetterTmp.json`) from `app/src/main/java/`.
- **IDE files & `.gitignore`:** Removed all 14 tracked `.idea/` files via `git rm -r --cached .idea` and added `/.idea/` and `.kotlin/` to `.gitignore`.
- **Tests & drawables:** Deleted `ExampleUnitTest.kt` and `ExampleInstrumentedTest.kt`; expanded `WeatherIconMapper.kt` (along with unit tests in `VgnAndWeatherHelpersTest.kt` and `UniversalProvidersAndLocalizationTest.kt`) with day/night icons for snow (`day_snow`/`night_snow`), sleet/freezing rain (`day_sleet`/`night_sleet`), thunderstorms (`day_rain_thunder`/`night_rain_thunder`), plus `overcast` and `fog`; then removed all 12 genuinely unused drawables (`bus2.xml`, `bus3.xml` + 10 unused weather SVGs) and updated `NOTICE` accordingly.
- **GitHub Actions CI:** Added `.github/workflows/ci.yml` (JDK 21, Gradle caching, `testDebugUnitTest`, `assembleDebug`, `compileDebugAndroidTestKotlin`).
- **Verification:** `./gradlew testDebugUnitTest assembleDebug compileDebugAndroidTestKotlin` passed.

### Phase 5: Code, Architecture & Release Readiness – 5a & 5b Completed (2026-11-28)
- **5a – Modularization (`ConfigDialog.kt`):** Losslessly split the 2,312-line file into 7 focused files under `ui/composables/settings/` (`ConfigDialog.kt`, `ConfigComponents.kt`, `ModulesTab.kt`, `DisplayTab.kt`, `WeatherTab.kt`, `TransitTab.kt`, `NewsTab.kt`).
- **5b – Robustness, release build & compatibility:**
  - Wired shared `OkHttpClient` (`data/network/NetworkClient.kt`, 15 s connect/read/write, 30 s call timeout) into all 4 repositories (`Weather`, `Vgn`, `Transitous`, `News`).
  - Guarded `ZonedDateTime` deserializer in `VgnRepository.kt` with `runCatching`; gated all 19 `Log.d` calls behind `BuildConfig.DEBUG` via `utils/AppLogger.kt` (`debugLog`).
  - Added Retrofit/Gson DTO keep rules to `app/proguard-rules.pro` and enabled `isMinifyEnabled = true` + `isShrinkResources = true` for `release` builds.
  - Lowered `minSdk` from `34` to `26` (Android 8.0+) (updated `README.md` & `AGENTS.md`) and scoped `backup_rules.xml` / `data_extraction_rules.xml` to `datastore/mirror_settings.preferences_pb`.

### Phase 5c: Final Build & Hardware Verification – Completed (2026-11-28)
- **Automated builds & tests:** `testDebugUnitTest` (18 s, green), `assembleDebug` (`11 MB`, green), `assembleRelease` including `minifyReleaseWithR8` & `lintVitalRelease` (`1.7 MB`, green), `compileDebugAndroidTestKotlin` (green), and GitHub Actions CI (`Android CI` with Node-24 actions, green).
- **Live verification on ASUS Googlebook 14:** Re-paired wireless ADB, installed `app-debug.apk`, and launched crash-free.
- **Live verification on physical Smart Mirror (Raspberry Pi 4 / `lineage_rpi4`):** Clean reinstall via ADB, live screenshots inspected — modularized first-launch dialog (`v1.1.1`) opens automatically, "Save & Apply" immediately loads live Open-Meteo weather (including the new `overcast` icon) and current Tagesschau headlines on a pure `#000000` mirror background.

### Final Public Release (`v1.2.0` / `versionCode = 4`) – Completed (2026-11-28)
All phases (1–5) are fully implemented and verified. The previous private repository was archived on GitHub as `jendit/SmartMirrorAndroid-archive`, and the fully cleaned, privacy-audited state was published as a fresh initial commit (`main` + tag `v1.2.0`) to the new public repository `https://github.com/jendit/SmartMirrorAndroid`.
