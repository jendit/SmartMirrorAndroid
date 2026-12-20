# Tasks: Public Release Preparation (`feature/public-release-prep`)

## Phase 1: Security & Privacy (Pre-Public Blockers)
- [x] Delete former OpenWeatherMap API key with provider; set final strategy to a new, clean public repository
- [x] Switch personal coordinates and local stop data in `MirrorSettings.kt`, `WeatherViewModel.kt`, `VgnViewModel.kt`, `SmartMirror.kt` (`MockVgnViewModel`), `VgnDepartures.kt` (`VgnDeparturesPreview`), and unit/Compose tests to neutral Nuremberg defaults (`49.4521, 11.0767` / Hauptbahnhof `510` / `U1`)
- [x] Remove personal dump files (`info.txt`, `VgnExample*.json`, `OpenWeatherFreeExample.json`), old `demos/` media, and 2 affected `devDiary/` screenshots
- [x] Anonymize local user paths and private LAN IP in `AGENTS.md`, `.idea/deploymentTargetSelector.xml`, and `devDiary/`

## Phase 2: License, Legal & Play Store Foundation
- [x] Choose **Apache License 2.0** and add `LICENSE` at repo root (`Copyright 2025-2026 jendit`)
- [x] Audit origin/license of all icon assets and document them in `NOTICE` and inside `ConfigDialog` (`IconsAttributionText`: Dovora Interactive CC BY-SA 4.0 + Material Icons Apache 2.0)
- [x] Create bilingual `PRIVACY.md` (EN/DE) for GitHub and the planned free/ad-free Google Play Store release
- [x] Confirm `User-Agent` URL (`TransitousRepository.kt`: `https://github.com/jendit/SmartMirrorAndroid`) against the final public GitHub repository name (renaming old repo → archive & creating the new public repo happens at the very end)

## Phase 3: `README.md` & Project Documentation (Including Hardware Build)
- [x] Write detailed English root `README.md` (project overview, features, 7 app screenshots in `docs/images/`, controls & shortcuts, AI-Assisted Development section)
- [x] Add structured build guide for the **physical Smart Mirror hardware** in `README.md` (two-way mirror glass, display/frame, Raspberry Pi 4, LineageOS/KonstaKANG, `BootReceiver`/Android 14+ notes, ADB + `droidVNC-NG`/Remmina)
- [x] Document build/test instructions plus data source attribution & terms (Open-Meteo CC BY 4.0 *non-commercial*, Transitous/OSM ODbL, VGN, Tagesschau, Google News RSS, icons) in `README.md`
- [x] Add brief project history (including link to the 2017 blog post) and 6 EXIF-stripped hardware photos of the real smart mirror in `docs/images/` & `README.md`

## Phase 4: Repository Structure & File Hygiene
- [x] Remove `readme.md` and 6 raw API sample JSONs/XMLs from `app/src/main/java/`
- [x] Remove `.idea/` (14 files) from Git tracking (`git rm -r --cached .idea`) and add `/.idea/` + `.kotlin/` to `.gitignore`
- [x] Remove template tests (`ExampleUnitTest.kt`, `ExampleInstrumentedTest.kt`), expand `WeatherIconMapper.kt` with day/night icons (`day_snow`/`night_snow`, `day_sleet`/`night_sleet`, `day_rain_thunder`/`night_rain_thunder`, `overcast`, `fog`), and delete 12 unused drawables (`bus2.xml`, `bus3.xml` + unused weather SVGs)
- [x] Add `.github/workflows/ci.yml` (GitHub Actions: JDK 21 + Gradle cache, `testDebugUnitTest`, `assembleDebug`, `compileDebugAndroidTestKotlin`)

## Phase 5: Code, Architecture & Release Readiness
- [x] Split `ConfigDialog.kt` (2,312 lines) into modular tab & UI component files (`ConfigDialog.kt`, `ConfigComponents.kt`, `ModulesTab.kt`, `DisplayTab.kt`, `WeatherTab.kt`, `TransitTab.kt`, `NewsTab.kt`)
- [x] Add ProGuard/R8 keep rules (`app/proguard-rules.pro`) for all Retrofit/Gson DTOs, enable `isMinifyEnabled = true` + `isShrinkResources = true`, and verify `assembleRelease`
- [x] Introduce shared `OkHttpClient` (`NetworkClient.sharedOkHttpClient` with 15 s / 30 s timeouts) across all repositories, guard `VgnRepository` date parsing with `runCatching`, and restrict `Log.d` to `BuildConfig.DEBUG` via `debugLog()`
- [x] Align `backup_rules.xml` / `data_extraction_rules.xml` with DataStore (`datastore/mirror_settings.preferences_pb`) and lower `minSdk` to `26` (Android 8.0+) (updated `README.md` & `AGENTS.md`)
- [x] Complete final verification (`testDebugUnitTest`, `assembleDebug`, `assembleRelease` / 1.7 MB R8 APK, live ADB check on **ASUS Googlebook 14** + physical **Smart Mirror Raspberry Pi 4** including first-launch dialog, Open-Meteo with new `overcast` icon & Tagesschau) and finalize `walkthrough.md`
- [x] Final publication: rename old private repo on GitHub to `SmartMirrorAndroid-archive`, create new public repo `SmartMirrorAndroid`, and push clean initial commit (`v1.2.0`, `versionCode = 4`) to `main`

## Outlook (After Public Release / Google Play Store)
- [ ] Once the app is live on the Google Play Store: add a Play Store badge/link to `README.md` so users can install the app directly without building it themselves.
