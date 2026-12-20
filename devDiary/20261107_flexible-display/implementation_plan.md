# Implementation Plan: Flexible Display, Layout & Theme System (`feature/flexible-display`)

- **Date:** 2026-11-07
- **Branch:** `feature/flexible-display`

This plan summarizes all agreed architectural and design decisions to run the Smart Mirror flexibly on diverse hardware setups (classic two-way mirror, landscape dashboards, tablets, 4:3 monitors, and E-Ink panels), while keeping all existing settings 100% intact as defaults.

> [!IMPORTANT]
> **100% Backward Compatibility & Mirror Defaults:** All previous values (`DARK` theme `#000000`, system orientation, 100% font scale, 5 weather/news entries, live refresh, and the exact previous widget layout) are kept as defaults. The empty-area-only long-press principle (`EmptyMirrorBackground` + `widgetPointerShield`) remains intact across all zones.

---

## 1. Architecture Overview

```mermaid
flowchart TD
    DS["Preferences DataStore"] --> SR["SettingsRepository"]
    SR --> SVM["SettingsViewModel"]
    SR --> MA["MainActivity (Orientation + Theme)"]
    SR --> WVM["WeatherViewModel (Interval)"]
    SR --> VVM["VgnViewModel (Interval)"]
    SR --> NVM["NewsViewModel (Interval)"]
    SR --> DTVM["DateTimeViewModel (UI Tick)"]
    MA --> SMT["SmartMirrorTheme (DARK / LIGHT / E_INK)"]
    SMT --> SM["SmartMirror (3x3 Zone Grid + LocalWidgetStyle)"]
    SM --> W1["Weather (Scaling + Forecast Count)"]
    SM --> W2["DateAndTime (Scaling + Alignment)"]
    SM --> W3["VgnDepartures (Scaling + Relative Time Logic)"]
    SM --> W4["News (Dynamic Height + Visible Count + Scroll Mode)"]
    SVM <--> CD["ConfigDialog (Adaptive Theme + Display Tab)"]
```

---

## 2. Data Model & Persistence Extensions

New types and fields in [MirrorSettings.kt](../../app/src/main/java/de/jendit/smartmirror/data/settings/MirrorSettings.kt) and [SettingsRepository.kt](../../app/src/main/java/de/jendit/smartmirror/data/settings/SettingsRepository.kt):

| Area | New Types / Fields | Default (Existing Behavior) |
| :--- | :--- | :--- |
| **Color Theme** | `MirrorThemeMode` (`DARK`, `LIGHT`, `E_INK`) | `MirrorThemeMode.DARK` (`#000000`) |
| **Orientation** | `ScreenOrientationMode` (`SYSTEM`, `PORTRAIT`, `LANDSCAPE`, `REVERSE_PORTRAIT`, `REVERSE_LANDSCAPE`) | `ScreenOrientationMode.SYSTEM` |
| **3×3 Zone Layout** | `WidgetZone` (`TOP_START` .. `BOTTOM_END`) + `Order` per module | `Weather = TOP_START (0)`, `Clock = TOP_END (0)`, `VGN = TOP_END (1)`, `News = BOTTOM_START (0)` |
| **Font & Icon Scale** | `globalFontScale: Float` (`0.75f..1.50f`), `WidgetSizeScale` (`SMALL`, `NORMAL`, `LARGE`) per module | `1.0f` global, all modules `NORMAL` |
| **Compactness / Count** | `weatherForecastCount: Int` (`1..5`), `newsVisibleCount: Int` (`1..5`) | `5` each |
| **Refresh & E-Ink** | `RefreshProfile` (`LIVE`, `E_INK`, `CUSTOM`), `uiRefreshSeconds`, `newsRotationSeconds`, `enableAnimations`, `vgnRefreshMinutes`, `weatherRefreshMinutes`, `newsRefreshMinutes` | `LIVE` (`15s` UI, `60s` news scroll, animations on, `1m` VGN, `60m` weather/news) |

---

## 3. Themes: Dark, Light & E-Ink High-Contrast Mode

- **`DARK` (Mirror Default):** Pure black (`#000000`), white text (`#FFFFFF`), original weather icons & temperature colors, alpha fade (`1.0f..0.40f`), dialog in `#1E1E24`.
- **`LIGHT` (Light Dashboard):** White background (`#FFFFFF`), dark text (`#111827`), high-contrast temperature colors, `ColorMatrix` filter for weather vectors (maps `#F1F2F2` clouds to dark slate `#334155` while preserving amber sun and rain blue), light dialog (`#F2F4F8`).
- **`E_INK` (Monochrome High Contrast):** Pure black on white (`#000000` on `#FFFFFF`), `useAlphaFade = false` (no grayscale dithering), black icon tinting, crisp black borders in `ConfigDialog`.

---

## 4. 3×3 Zone Grid, Scaling & Refresh Logic

- **3×3 Grid in [SmartMirror.kt](../../app/src/main/java/de/jendit/smartmirror/ui/composables/SmartMirror.kt):**
  - Active rows (`TOP`, `MIDDLE`, `BOTTOM`) distribute flexibly across the screen height; empty rows collapse.
  - Automatic full-width rule: when an expandable widget like `News` is alone in its row (default `BOTTOM_START`), it uses `fillMaxWidth()`. When neighboring widgets share the same row, active columns share width without overlap.
  - Automatic horizontal alignment (`Start`, `Center`, `End`) based on column.
- **Dynamic Scaling:** All text, icons, and the `News` container height scale proportionally with `globalFontScale * widgetSizeScale.factor`.
- **Calm E-Ink Operation:** Shared `uiTickMillis` from `DateTimeViewModel`; when `uiRefreshSeconds > 60`, `VgnDepartures` automatically omits stale relative countdowns `"(X min)"`, and `News` uses `scrollToItem` instead of `animateScrollToItem` when animations are disabled.
- **Compact Display & Cutout Safety in `ConfigDialog`:** Fullscreen coverage via `LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS`, `WindowInsets.safeDrawing` insets for camera cutouts/rounded corners, and compact chrome for narrow (`< 500 dp`) and short (`< 480 dp`) displays.
- **Custom 3D App Icon:** Adaptive launcher resources (`ic_launcher_background.xml`, lossless WebP foregrounds for all densities, and `ic_launcher_monochrome.xml` for Material You themed icons).
