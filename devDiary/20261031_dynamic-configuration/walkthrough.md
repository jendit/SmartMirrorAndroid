# Walkthrough: Dynamic & Persistent Smart Mirror Configuration

- **Date:** 2026-10-31
- **Branch:** `feature/dynamic-configuration`

All planned changes for location-independent, persistent Smart Mirror configuration have been implemented and verified.

## Visual Result on `"SmartMirror Portrait"`

![First-launch configuration dialog on the SmartMirror Portrait emulator](./config_dialog_first_launch.png)

---

## Key Changes

1. **Persistent Configuration with Jetpack DataStore**
   - [MirrorSettings.kt](../../app/src/main/java/de/jendit/smartmirror/data/settings/MirrorSettings.kt) and [SettingsRepository.kt](../../app/src/main/java/de/jendit/smartmirror/data/settings/SettingsRepository.kt) persist module visibility, weather location & API key, VGN stop/lines/directions, and Tagesschau regions/sections.
   - In local `debug` builds, weather location (`Nürnberg, Bayern, DE`) and `OPEN_WEATHER_API_KEY` from the untracked `local.properties` (removed from tracked `gradle.properties`; protected against compile-time constant inlining via `String.valueOf(...)` in [build.gradle.kts](../../app/build.gradle.kts)) are conveniently pre-filled via `MirrorSettings.defaultForCurrentBuild`; in `release` builds both remain empty so no personal data or API keys are shipped.
   - On the very first unconfigured launch, the dialog opens automatically; afterward, clicking **"Save & Apply"** applies changes reactively without restarting the app.

2. **Invisible Trigger Strictly on Empty Mirror Areas**
   - In [SmartMirror.kt](../../app/src/main/java/de/jendit/smartmirror/ui/composables/SmartMirror.kt), the long-press listener (`EmptyMirrorBackground`, without visual ripple) sits on the bottom layer.
   - All active widgets (`Weather`, `DateAndTime`, `VgnDepartures`, `News`) sit above it and shield their own bounds via `widgetPointerShield` — keeping future widget interactions cleanly decoupled.
   - The dialog can also be opened via keyboard (`S`, `M`, or `Menu`) and closed via `Esc`.

3. **Fullscreen Configuration Dialog ([ConfigDialog.kt](../../app/src/main/java/de/jendit/smartmirror/ui/composables/settings/ConfigDialog.kt))**
   - Dedicated fullscreen window with a dark gray (non-pitch-black) background (`#1E1E24`) and clear header **"Smart Mirror – Configuration"**.
   - **Consistent immersive fullscreen mode:** Both [MainActivity.kt](../../app/src/main/java/de/jendit/smartmirror/MainActivity.kt) (including `onWindowFocusChanged`, `onResume`, `BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE`, `WindowInsets(0, 0, 0, 0)`, and `singleTask` in [AndroidManifest.xml](../../app/src/main/AndroidManifest.xml)) and the dialog window hide status and navigation bars permanently so no system header bar lingers on Android 15 after dialog or keyboard transitions.
   - **4 tabs:** *Modules*, *Weather* (including API key & OpenWeatherMap geocoding city search), *Transit (VGN)* (live stop search, line filter chips for single/multiple/all lines + manual entry, direction filter, optional stop header), and *News* (any combination of all 16 federal states and 6 sections).
   - **5-minute inactivity timeout**, reset on any mouse, touch, or keyboard input.

4. **Dynamic Repositories & Transit Icons**
   - [WeatherRepository.kt](../../app/src/main/java/de/jendit/smartmirror/data/weather/WeatherRepository.kt), [VgnRepository.kt](../../app/src/main/java/de/jendit/smartmirror/data/vgn/VgnRepository.kt), [VgnDepartures.kt](../../app/src/main/java/de/jendit/smartmirror/ui/composables/VgnDepartures.kt) (including vector icons for tram/subway/commuter rail/mixed), and [NewsRepository.kt](../../app/src/main/java/de/jendit/smartmirror/data/news/NewsRepository.kt) (parallel fetch + deduplication for region + section) all operate dynamically.

---

## Verification Performed

- `./gradlew testDebugUnitTest`: **Passed** (including new tests in [SettingsViewModelAndSerializationTest.kt](../../app/src/test/java/de/jendit/smartmirror/viewmodel/SettingsViewModelAndSerializationTest.kt), [WeatherViewModelTest.kt](../../app/src/test/java/de/jendit/smartmirror/viewmodel/WeatherViewModelTest.kt), [VgnViewModelTest.kt](../../app/src/test/java/de/jendit/smartmirror/viewmodel/VgnViewModelTest.kt), [NewsViewModelTest.kt](../../app/src/test/java/de/jendit/smartmirror/viewmodel/NewsViewModelTest.kt), and [VgnAndWeatherHelpersTest.kt](../../app/src/test/java/de/jendit/smartmirror/ui/composables/VgnAndWeatherHelpersTest.kt)).
- `./gradlew connectedDebugAndroidTest`: **9/9 Compose UI tests passed** on `SmartMirror_Portrait(AVD) - 15` ([SmartMirrorComposeTest.kt](../../app/src/androidTest/java/de/jendit/smartmirror/ui/composables/SmartMirrorComposeTest.kt)).
- `./gradlew assembleRelease` & `./gradlew installDebug`: **Built successfully** (including `lintVitalRelease`), installed, and launched on `"SmartMirror Portrait"`.
