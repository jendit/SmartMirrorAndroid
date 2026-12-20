# Implementation Plan: Public Release Preparation (`feature/public-release-prep`)

- **Date:** 2026-11-15
- **Branch:** `feature/public-release-prep`
- **Goal:** Prepare the repository `jendit/SmartMirrorAndroid` for public release on GitHub (security/privacy, license & legal compliance, documentation including physical smart mirror hardware, repository hygiene, and release/maintainability polish).

> [!IMPORTANT]
> **Release Strategy (Decision 2026-11-21):**
> The former OpenWeatherMap API key was revoked with the provider. At the end of all phases, a **new, clean public repository** will be created (keeping the previous private repo as an archive) so neither old PR diffs nor earlier commits or large video blobs are publicly visible.

---

## 1. Security & Privacy (Secrets, History, Personal Data)

1. **Revoke API Keys & Clean Public Repository:**
   - Former OpenWeatherMap API key deleted with the provider.
   - Remove outdated video/screenshot demos (`app/src/main/java/de/jendit/smartmirror/demos/`) as well as personal screenshots from `devDiary/`; finish by migrating the cleaned working tree into a new public repository.
2. **Neutralize Personal/Local Location & Device Data:**
   - Switch debug/ViewModel/preview defaults in `MirrorSettings.kt`, `WeatherViewModel.kt`, `VgnViewModel.kt`, `SmartMirror.kt` (`MockVgnViewModel`), and `VgnDepartures.kt` (`VgnDeparturesPreview`) to neutral public demo values (no private home coordinates or local stops/lines).
   - Remove or replace local filesystem paths (`$ANDROID_HOME`, `$HOME`) and private LAN IP addresses in `AGENTS.md`, `.idea/deploymentTargetSelector.xml`, and `devDiary/` docs with placeholders (`$ANDROID_HOME`, `<MIRROR_LAN_IP>`, `~`).
   - Remove or anonymize test/sample JSON files containing real local stop data (`VgnExample.json`, `VgnExampleIncident.json`, `info.txt`).

---

## 2. Documentation (`README.md`) Including Physical Smart Mirror Build

Create a comprehensive root `README.md` covering both the **Android software** and the **physical build and operation of the smart mirror**:

1. **Project Overview & Motivation:**
   - Why a native Android dashboard (Jetpack Compose, OLED/two-way-mirror black `#000000`, Light, and E-Ink modes) without cloud lock-in or API keys.
   - App screenshots (Dark Mirror Portrait, Landscape Dashboard, E-Ink, ConfigDialog EN/DE) from `devDiary/` or a dedicated `docs/images/` folder.
2. **Physical Smart Mirror Implementation (Hardware & Setup):**
   - Mounting behind two-way mirror glass (spy-mirror principle; why pure `#000000` and reduced opacity matter).
   - Hardware components used (display/monitor, frame/enclosure, power supply, **Raspberry Pi 4** as Android host).
   - OS & system setup: LineageOS / KonstaKANG Android on Raspberry Pi 4, kiosk/24-7 operation, autostart via `BootReceiver` (including note on `SYSTEM_ALERT_WINDOW` / background activity launch restrictions starting on Android 14+), display orientation, and remote maintenance (ADB over Wi-Fi + `droidVNC-NG` / Remmina).
   - Rough build guide and photos of the real smart mirror (added to `docs/images/` and `README.md` before moving to the new public repo).
3. **Software Features & Controls:**
   - 3×3 zone grid with stacking order, scaling (`75%–150%`), and automatic full-width expansion.
   - Modules: Clock/Date, Weather (Open-Meteo), Transit (Transitous worldwide + VGN regional), News (Tagesschau + Google News RSS).
   - Hidden controls: long-press on empty mirror space (widget pointer shielding) plus keyboard shortcuts (`S`, `M`, `Menu`) + 5-minute inactivity timeout.
4. **Build, Install & Tests:**
   - Prerequisites (Android Studio / JDK 11–21 / Android SDK 35, `minSdk = 34`), `./gradlew assembleDebug`, `./gradlew testDebugUnitTest`, `./gradlew connectedDebugAndroidTest`.
5. **Data Sources, Terms & Attribution:**
   - Open-Meteo (CC BY 4.0, noting **non-commercial use**), Transitous (`transitous.org/sources`, `© OpenStreetMap contributors` ODbL), VGN, Tagesschau, Google News RSS.

---

## 3. License, Legal & Play Store Preparation

1. **Create `LICENSE` & `NOTICE` at Repo Root:**
   - **Apache License 2.0** (`LICENSE`, `Copyright 2025-2026 jendit`) plus `NOTICE` with third-party attributions.
2. **Asset & Icon License Review (Including In-App Attribution):**
   - App icon & bus icon (`bus1.xml`): AI-generated (Gemini) / custom-refined.
   - Transit icons (`ic_subway`, `ic_train`, `ic_tram`, `ic_transit`): Material Icons (Apache 2.0).
   - Weather icons (`day_*.xml`, `night_*.xml`, etc.): Dovora Interactive Weather Icon Pack (CC BY-SA 4.0) — disclosed in `NOTICE` and inside `ConfigDialog` (*Display*).
3. **Google Play Store Preparation (Free & Ad-Free):**
   - Create bilingual `PRIVACY.md` (EN/DE) at repo root as the privacy policy for GitHub & Play Console (no data collection, only local DataStore storage and user-chosen API fetches; compatible with Open-Meteo CC BY 4.0 non-commercial).
4. **API Compliance:**
   - Verify `User-Agent` headers in `TransitousRepository.kt` and `NewsRepository.kt` against the final public repo URL.

---

## 4. Repository Structure & File Hygiene

1. **Clean `src/main/java/`:**
   - Remove video/image demos (`app/src/main/java/de/jendit/smartmirror/demos/*.mp4`, `*.webm`, `*.png`), personal notes (`readme.md`, `data/info.txt`), and raw API dump files (`WetterTmp.json`, `TagesschauHeadlinesJsonExample.json`, `GoogleNewsRssExample.xml`, etc.) from production source paths, or move needed test fixtures cleanly into `app/src/test/resources/`.
2. **Remove IDE & Template Leftovers:**
   - Exclude local `.idea/*.xml` files (including `deploymentTargetSelector.xml`, `deviceManager.xml`, `misc.xml`, `gradle.xml`) via `.gitignore` and remove them from the Git index (keep `codeStyles/` at most).
   - Remove default boilerplate (`ExampleUnitTest.kt`, `ExampleInstrumentedTest.kt`).
   - Either clean up unused drawables (`bus2.xml`, `bus3.xml`, unused weather SVGs) or map them deliberately in `WeatherIconMapper`.
3. **GitHub Community Files (Optional):**
   - GitHub Actions workflow (`.github/workflows/ci.yml`) for automated unit tests and debug APK builds, plus issue/PR templates.

---

## 5. Code, Architecture & Release Readiness

1. **Modularize `ConfigDialog.kt`:**
   - Split the 2,298-line file into clean subcomponents (`ConfigDialog.kt`, `ModulesTab.kt`, `DisplayTab.kt`, `WeatherTab.kt`, `TransitTab.kt`, `NewsTab.kt`, `ConfigComponents.kt`).
2. **Release Build & R8/ProGuard Hardening:**
   - Add keep rules (or `@Keep` / `@SerializedName`) in `app/proguard-rules.pro` for all Retrofit/Gson DTOs (`data/weather/`, `data/vgn/`, `data/news/`) so `isMinifyEnabled = true` can be enabled safely.
   - Document signing notes (or optional Gradle signing config via environment variables/local `keystore.properties`).
3. **24/7 Robustness & Android Compatibility:**
   - Central `OkHttpClient` with explicit connect/read timeouts (e.g. 10–15 s) for all repositories.
   - Defensive parsing in `VgnRepository.kt` (`ZonedDateTime.parse` via `runCatching`).
   - Gate debug logs (`Log.d`) behind `BuildConfig.DEBUG`; explicitly configure `android:allowBackup`, `backup_rules.xml`, and `data_extraction_rules.xml`.
   - Evaluate whether `minSdk` should stay at `34` (Android 14+) or be lowered for older mirror tablets/Pi images, and document `BootReceiver` caveats for Android 14+.
