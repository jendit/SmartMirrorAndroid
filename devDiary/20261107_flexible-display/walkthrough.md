# Walkthrough: Flexible Display, Layout & Theme System

- **Date:** 2026-11-07
- **Branch:** `feature/flexible-display`

All planned enhancements for running the Smart Mirror flexibly on diverse hardware setups (classic two-way mirror, 4:3 / 16:9 dashboards in portrait or landscape, and E-Ink displays) are implemented and tested. All previous settings remain intact as backward-compatible defaults (`DARK`, `SYSTEM` orientation, `100%` scale, classic layout, `LIVE` refresh).

## Visual Results on `"SmartMirror Portrait"`

### 1. Classic Two-Way Mirror (Default: Portrait, `DARK` `#000000`)

![Default portrait view in pure black (#000000)](./portrait_dark_default.png)

### 2. Landscape Dashboard (`LIGHT` `#FFFFFF` with high-contrast weather icons)

![Landscape dashboard in Light theme with adapted weather icon ColorMatrix](./landscape_light_dashboard.png)

### 3. E-Ink Mode (`E_INK`: monochrome `#000000`/`#FFFFFF` contrast without alpha fades)

![Landscape in E-Ink mode without grayscale gradients and with pure black icons](./landscape_eink_mode.png)

### 4. Configuration Dialog: Visual 3×3 Zone Picker & *Display* Tab

| *Modules* Tab (3×3 zone picker, order & module size) | *Display* Tab (Dark theme) | *Display* Tab (adaptive Light theme) |
| --- | --- | --- |
| ![Modules tab with 3x3 zone picker](./config_modules_zones.png) | ![Display tab in Dark mode](./config_display_tab.png) | ![Display tab in Light mode](./config_display_light.png) |

### 5. Compact Smartphone Layout (Cutout-Safe) & New 3D App Icon

| Compact config dialog on *Google Pixel 10 Pro* (Android 17) | New 3D Smart Mirror App Icon |
| --- | --- |
| ![Compact config dialog with cutout support on Pixel 10 Pro](./config_pixel10pro_compact.png) | ![New 3D Smart Mirror app icon](./app_icon_preview.png) |

---

## Key Changes

1. **Backward-Compatible Settings Model & DataStore Persistence**
   - [MirrorSettings.kt](../../app/src/main/java/de/jendit/smartmirror/data/settings/MirrorSettings.kt) and [SettingsRepository.kt](../../app/src/main/java/de/jendit/smartmirror/data/settings/SettingsRepository.kt) persist `MirrorThemeMode` (`DARK`, `LIGHT`, `E_INK`), `ScreenOrientationMode` (`SYSTEM`, `PORTRAIT`, `LANDSCAPE`, `REVERSE_PORTRAIT`, `REVERSE_LANDSCAPE`), 3×3 `WidgetZone` + per-module stacking order, global font scale (`75%–150%`), relative module size (`SMALL`, `NORMAL`, `LARGE`), preview counts (`1..5`), and `RefreshProfile` (`LIVE`, `E_INK`, `CUSTOM`) including individual intervals.
   - Existing installations seamlessly inherit previous defaults without data loss.

2. **Responsive 3×3 Zone Grid & Alignment Logic**
   - [SmartMirror.kt](../../app/src/main/java/de/jendit/smartmirror/ui/composables/SmartMirror.kt) places active modules freely across 9 screen zones (`Top`/`Middle`/`Bottom` × `Left`/`Center`/`Right`) and stacks multiple modules inside the same zone in configurable order.
   - Standalone row widgets (such as default `News` in `BOTTOM_START`) automatically expand across the full screen width whenever adjacent columns in the same row are empty.
   - Each widget aligns its content per column (`Start` / `Center` / `End`), while `EmptyMirrorBackground` (long-press strictly on empty areas) and `widgetPointerShield` on all foreground widgets remain unchanged.

3. **Three Color Themes (`DARK`, `LIGHT`, `E_INK`) & Contrast Mapping**
   - [Color.kt](../../app/src/main/java/de/jendit/smartmirror/ui/theme/Color.kt) and [Theme.kt](../../app/src/main/java/de/jendit/smartmirror/ui/theme/Theme.kt) provide mode-specific foreground/background colors via `LocalMirrorVisuals`, darkened temperature colors in Light mode, and adaptive dialog palettes (`DarkDialogPalette`, `LightDialogPalette`, `EInkDialogPalette`).
   - White cloud contours in existing weather vectors are mapped losslessly to dark slate via a zero-offset `ColorMatrix` (`LightWeatherIconMatrix`) in `LIGHT` mode (preserving amber sun and blue rain accents) and rendered pure monochrome via `ColorFilter.tint(Color.Black)` in `E_INK` mode.
   - In `E_INK` mode, all alpha fades in `Weather` and `VgnDepartures` are disabled (`useAlphaFade = false`).

4. **Proportional Font & Icon Scaling and Preview Counts**
   - Via [WidgetDisplayStyle.kt](../../app/src/main/java/de/jendit/smartmirror/ui/composables/WidgetDisplayStyle.kt), [DateAndTime.kt](../../app/src/main/java/de/jendit/smartmirror/ui/composables/DateAndTime.kt), [Weather.kt](../../app/src/main/java/de/jendit/smartmirror/ui/composables/Weather.kt), [WeatherItem.kt](../../app/src/main/java/de/jendit/smartmirror/ui/composables/WeatherItem.kt), [VgnDepartures.kt](../../app/src/main/java/de/jendit/smartmirror/ui/composables/VgnDepartures.kt), [News.kt](../../app/src/main/java/de/jendit/smartmirror/ui/composables/News.kt), and [NewsItem.kt](../../app/src/main/java/de/jendit/smartmirror/ui/composables/NewsItem.kt) scale all text sizes, vector icons, and the dynamic `News` container height together from global factor (`0.75f..1.50f`) × module factor (`0.85f` / `1.0f` / `1.20f`).
   - Both the number of 3-hour weather entries (`weatherForecastCount`, `1..5`) and visible headlines (`newsVisibleCount`, `1..5`) can be reduced for compact landscape displays.

5. **Consolidated Display Refresh Rates & E-Ink Optimizations**
   - [DateTimeViewModel.kt](../../app/src/main/java/de/jendit/smartmirror/viewmodel/DateTimeViewModel.kt) drives a central `uiTickMillis` pulse according to `uiRefreshSeconds` (`1 s` to `900 s`, calm single wake-up at `>= 60 s`).
   - [VgnViewModel.kt](../../app/src/main/java/de/jendit/smartmirror/viewmodel/VgnViewModel.kt), [WeatherViewModel.kt](../../app/src/main/java/de/jendit/smartmirror/viewmodel/WeatherViewModel.kt), and [NewsViewModel.kt](../../app/src/main/java/de/jendit/smartmirror/viewmodel/NewsViewModel.kt) pick up updated network polling intervals reactively via `collectLatest`.
   - At slow display refresh intervals (`uiRefreshSeconds > 60`), `formatDepartureRowText` in [VgnDepartures.kt](../../app/src/main/java/de/jendit/smartmirror/ui/composables/VgnDepartures.kt) automatically hides potentially stale minute countdowns `"(X min)"` and shows exact departure times (`HH:mm`) only.
   - Disabling animations (`enableAnimations = false`, default in the `E_INK` profile) switches the news ticker from smooth `animateScrollToItem` to instant `scrollToItem` jumps.

6. **Compact Display & Display Cutout Handling in Config Dialog**
   - In [ConfigDialog.kt](../../app/src/main/java/de/jendit/smartmirror/ui/composables/settings/ConfigDialog.kt), the `Dialog` window covers the screen edge-to-edge on punch-hole smartphones via `LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS` + `MATCH_PARENT` without shifting downward.
   - Header, tabs, scroll area, and footer respect `WindowInsets.safeDrawing` (camera cutout, rounded corners, system bars & soft keyboard) and automatically switch to tighter spacing and font sizes on narrow (`< 500 dp`) or short landscape (`< 480 dp`) displays.

7. **New 3D Smart Mirror App Icon (Adaptive & Material You Monochrome)**
   - Replaces the default Android icon with a 3D perspective Smart Mirror icon: vector linear gradient in [ic_launcher_background.xml](../../app/src/main/res/drawable/ic_launcher_background.xml), high-res lossless WebP densities (`mdpi` through `xxxhdpi`, scaled for the `72 dp` circular mask), updated [ic_launcher_foreground.xml](../../app/src/main/res/drawable/ic_launcher_foreground.xml), and a cutout Material You silhouette in [ic_launcher_monochrome.xml](../../app/src/main/res/drawable/ic_launcher_monochrome.xml) (linked via [ic_launcher.xml](../../app/src/main/res/mipmap-anydpi/ic_launcher.xml) and [ic_launcher_round.xml](../../app/src/main/res/mipmap-anydpi/ic_launcher_round.xml)).

---

## Verification Performed

- `./gradlew testDebugUnitTest`: **Passed** (including new tests for `MirrorSettings` profiles/zones/scaling, `DataStore` serialization, `DateTimeViewModel` refresh interval, and `formatDepartureRowText` in [SettingsViewModelAndSerializationTest.kt](../../app/src/test/java/de/jendit/smartmirror/viewmodel/SettingsViewModelAndSerializationTest.kt), [DateTimeViewModelTest.kt](../../app/src/test/java/de/jendit/smartmirror/viewmodel/DateTimeViewModelTest.kt), and [VgnAndWeatherHelpersTest.kt](../../app/src/test/java/de/jendit/smartmirror/ui/composables/VgnAndWeatherHelpersTest.kt)).
- `./gradlew connectedDebugAndroidTest`: **12/12 Compose UI tests passed** ([SmartMirrorComposeTest.kt](../../app/src/androidTest/java/de/jendit/smartmirror/ui/composables/SmartMirrorComposeTest.kt), including tests for the *Display* tab, theme switching, 3×3 zone repositioning, and compact display sizes).
- `./gradlew assembleDebug`, `./gradlew installDebug` & `./gradlew assembleRelease`: **Built successfully** (including `lintVitalRelease`).
- **Emulator & Hardware Tests:**
  - `SmartMirror_Portrait` (`1080×1920`, Android 15) & newly created landscape AVD `SmartMirror_Landscape` (`1920×1080`, Android 15)
  - Newly created `SmartMirror_Pixel10Pro` (`pixel_10_pro`, `1280×2856`, Android 17 / API 37.0)
  - Physical **Google Pixel 10 Pro** (Android 17 Beta via wireless ADB)
  - Physical **Smart Mirror (Raspberry Pi 4 / `lineage_rpi4`)** via ADB + Remmina VNC
