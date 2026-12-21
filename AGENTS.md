# Smart Mirror – Agent & Developer Guide (`AGENTS.md`)

## Project Overview & Tech Stack
- **Platform:** Native Android (`com.android.application`, `namespace = "de.jendit.smartmirror"`, `minSdk = 26`, `targetSdk = 36`, Kotlin `2.0.0`, JVM 11).
- **Target Hardware:** 24/7 smart mirror display behind two-way mirror glass (e.g. Raspberry Pi 4 running Android 14+, auto-starting via `BootReceiver`), as well as flexible portrait/landscape dashboards, 4:3 monitors, and E-Ink displays.
- **Architecture:** MVVM with **Jetpack Compose** (Material 3), Kotlin `StateFlow`, **Jetpack DataStore** (`datastore-preferences`), and **Retrofit2 + Gson**. Manual `ViewModelProvider.Factory` wiring in `MainActivity.kt`.

## Package Structure (`app/src/main/java/de/jendit/smartmirror/`)
- `MainActivity.kt` / `BootReceiver.kt`: Edge-to-edge fullscreen setup with hidden system bars, dynamic `requestedOrientation` (`SYSTEM`, `PORTRAIT`, `LANDSCAPE`, `REVERSE_PORTRAIT`, `REVERSE_LANDSCAPE`), theme selection, and boot auto-start.
- `data/settings/`: `MirrorSettings` (including `AppLanguage`, `TemperatureUnit`, `TimeFormatMode`, `WeatherForecastInterval`, `TransitProvider`, `NewsSourceMode`, `GoogleNewsEdition`, `GoogleNewsTopic`, `MirrorThemeMode`, `ScreenOrientationMode`, 3×3 `WidgetZone` + stacking order, `WidgetSizeScale`, `RefreshProfile`), `SettingsRepository`, `DataStoreSettingsRepository`, and `InMemorySettingsRepository`.
- `data/weather/`: `WeatherRepository` & `WeatherApiResponse` (API-key-free Open-Meteo hourly forecast + `geocoding-api.open-meteo.com` city search with WMO weather codes).
- `data/vgn/`: `VgnRepository` & `VgnApiResponse` (VAG/VGN Nürnberg PULS API) alongside `TransitousRepository` (`api.transitous.org` MOTIS worldwide stop geocoding & GTFS/GTFS-RT departures).
- `data/news/`: `NewsRepository`, `NewsApiResponse` & `GoogleNewsRssParser` (ARD Tagesschau `api2u/news/` with parallel region/ressort merging & deduplication, plus international Google News RSS feeds by edition & topic).
- `utils/`: `LocalizationUtils.kt` (live `AppLanguage` resource & `Locale` resolution, `°C`/`°F` and 12h/24h formatting) & `WeatherIconMapper.kt` (WMO code + `is_day` to weather icon & localized label resolution).
- `data/time/`: `TimeProvider` & `SystemTimeProvider`.
- `viewmodel/`: `SettingsViewModel`, `WeatherViewModel`, `VgnViewModel`, `NewsViewModel`, `DateTimeViewModel` (exposing synchronized `uiTickMillis` and configurable refresh intervals).
- `ui/theme/`: `Theme.kt` & `Color.kt` (`DARK` `#000000`, `LIGHT` `#FFFFFF` with `ColorMatrix` weather-icon contrast mapping, and monochrome `E_INK` mode without alpha fades).
- `ui/composables/`:
  - `SmartMirror.kt` & `WidgetDisplayStyle.kt`: Responsive 3×3 zone grid layout, automatic full-width expansion for standalone row widgets, column-aware alignment, font/icon scaling, empty-area-only long-press trigger, and keyboard shortcuts (`S`, `M`, `Menu`).
  - `Weather.kt`, `WeatherItem.kt`, `DateAndTime.kt`, `VgnDepartures.kt`, `News.kt`, `NewsItem.kt`.
  - `settings/`: `ConfigDialog.kt` (fullscreen configuration overlay adapting to theme & live `AppLanguage`), `ConfigComponents.kt`, `ModulesTab.kt`, `DisplayTab.kt`, `WeatherTab.kt`, `TransitTab.kt`, `NewsTab.kt`.

## Strict UI & Security Guidelines
1. **Unobstructed Mirror & Dashboard Surface:** In `DARK` mode (default), keep the main screen background pure black (`#000000`) for two-way mirrors; `LIGHT` and `E_INK` modes use pure white (`#FFFFFF`), with `E_INK` disabling alpha fades (`useAlphaFade = false`) and using pure `#000000` monochrome contrast. Never add permanent settings buttons, borders, attribution banners, or visual tap ripples on the main view.
2. **Empty-Area Long-Press & Widget Z-Order:** Opening `ConfigDialog` via long-press (`EmptyMirrorBackground`) must **only** trigger on empty mirror space across all 3×3 grid zones. Non-interactive grid layout containers pass touches through, while all foreground widgets (`Weather`, `DateAndTime`, `VgnDepartures`, `News`) shield their own pointer bounds (`widgetPointerShield`) so widget interactions never trigger the settings dialog.
3. **Config Dialog UX:** `ConfigDialog` runs as a fullscreen window with a distinct non-black surface (`#1E1E24` in Dark, `#F2F4F8` in Light, high-contrast bordered `#FFFFFF` in E-Ink), prominent header, auto-open on unconfigured first launch (`isConfigured == false`), immediate live reload on save (plus live UI language switching via `LocalAppResources`), and a **5-minute** inactivity auto-close timeout.
4. **Keyless APIs & Provider Attribution:**
   - All integrated data sources (**Open-Meteo**, **Transitous**, **VGN**, **Tagesschau**, **Google News RSS**) work without personal API keys or credentials. Never introduce hardcoded keys in source or `gradle.properties`.
   - **Open-Meteo** (CC BY 4.0 for non-commercial use) and **Transitous** (`transitous.org/sources` + `© OpenStreetMap contributors` / ODbL + User-Agent `SmartMirrorAndroid/1.0`) display clickable source/license attribution inside `ConfigDialog` (`Weather` tab, `Transit` tab, and consolidated in `Display` tab), keeping the main mirror surface unobstructed.
   - **Tagesschau** (`tagesschau.de/api2u`) ignores `regions` if `ressort` is passed in the same HTTP call—always fetch them in separate requests and merge via `mergeAndDeduplicateNews`.

## Build, Test, Emulator & Hardware Commands
- **Unit Tests:** `./gradlew testDebugUnitTest`
- **Debug APK Build:** `./gradlew assembleDebug`
- **Instrumented UI Tests:** `./gradlew connectedDebugAndroidTest`
- **Approved Test Emulators:**
  - **`"SmartMirror Portrait (1080x1920)"`** (CLI AVD ID: `SmartMirror_Portrait`, Android 15) – primary portrait mirror test AVD, **may be started autonomously** when needed (e.g. via `$ANDROID_HOME/emulator/emulator -avd SmartMirror_Portrait`).
  - **`"SmartMirror Landscape (1920x1080)"`** (CLI AVD ID: `SmartMirror_Landscape`, Android 15) – native 16:9 landscape dashboard test AVD.
  - **`"Google Pixel 10 Pro (Android 17)"`** (CLI AVD ID: `SmartMirror_Pixel10Pro`, Android 17 / API 37.0) – compact punch-hole smartphone test AVD.
- **Physical Smart Mirror (Raspberry Pi 4 / `lineage_rpi4`):**
  - Discoverable on the local network via `adb mdns services` (`adb connect <host>:<port>`). Runs **`droidVNC-NG`** on port `5900` (with `PROJECT_MEDIA` & `InputService` granted and auto-start on boot enabled), which avoids the heavy CPU lag of software-encoded `scrcpy` on the Pi 4.

## Development Diary (`devDiary/`) – Mandatory Workflow Rule
- Always maintain the project's development diary in `devDiary/` (**strictly in English**):
  - For each new feature branch or milestone, create a subfolder `devDiary/YYYYMMDD_<name>/` (or update the existing folder when continuing work on that branch) and add it to `devDiary/README.md`.
  - Write all dev diary documents (`implementation_plan.md`, `tasks.md`, `walkthrough.md`, and `devDiary/README.md` entries) strictly in **English** so the public open-source repository stays consistent. Only verbatim localized copy (e.g., `de-DE` Play Store listing text inside fenced blocks) may remain in another language.
  - Persist and update the feature's Markdown development documents (plus any embedded screenshots using relative repo links) inside that folder before wrapping up work.

## GitHub Workflow: Issues, Milestones, Board & Commits
- **Issues & Labels:** Track concrete bugs (`bug`) and actionable features (`enhancement`) in GitHub Issues (keep rough brainstorming in external project notes). Use the `in-review` label for issues implemented on a branch/PR awaiting merge or testing. Keep issues **open** until the PR is merged into `main`.
- **Milestones (Release Targets):** Use one milestone per planned SemVer release (e.g., `v1.2.2`, `v1.3.0`), keeping only 1–2 active milestones at a time without artificial due dates. Leave unscheduled backlog items without a milestone.
- **Project Board (`Smart Mirror Roadmap`):** Track status on `https://github.com/users/jendit/projects/1` with columns `Backlog` → `In Progress` → `In Review / Testing` → `Done` (move implemented branch issues out of `Backlog` to `In Review / Testing`; GitHub moves them to `Done` on merge/close).
- **Branching, Commits & Versioning:**
  - Always run `git fetch origin` and sync the local base branch (`main`) before creating a new branch.
  - Keep commits logically split (one commit per bugfix referencing `Fixes #<num>`, plus dedicated documentation/diary commits).
  - Bump `versionCode` and `versionName` (SemVer) normally as the final commit before merging/tagging a release (or earlier only when distinguishing test APKs on physical devices).
  - Prefer **Create a merge commit** (or **Rebase and merge**) when commits are already cleanly split; if squashing, retain every `Fixes #<num>` in the final commit message so GitHub auto-closes all linked issues.
  - When updating `build.gradle.kts` version numbers, run `./gradlew clean testDebugUnitTest` so inlined `BuildConfig.VERSION_NAME` default parameters (e.g., in `TransitousRepository`) recompile cleanly.
