# Walkthrough: Settings Keyboard Fix & English `devDiary` Unification

- **Date:** 2026-12-20
- **Branch:** `fix/settings-keyboard-and-dev-diary`

## Summary of Changes

### 1. Settings Soft Keyboard Fix (Issue [#3](https://github.com/jendit/SmartMirrorAndroid/issues/3))
- **`app/src/main/AndroidManifest.xml`:** Added `android:windowSoftInputMode="adjustResize"` on `MainActivity` so Android stops panning the edge-to-edge window when the soft keyboard opens.
- **`app/src/main/java/de/jendit/smartmirror/ui/composables/settings/ConfigDialog.kt`:**
  - Replaced mixed `WindowInsets.safeDrawing` padding with explicit `WindowInsets.systemBars.union(WindowInsets.displayCutout)` insets on header, tabs, content, and footer.
  - Applied `Modifier.imePadding()` once on the outer `BoxWithConstraints` so the layout resizes flush to the top edge of the soft keyboard with zero double-offset gap, and `maxHeight` automatically triggers compact chrome when space is tight.
  - Hid the footer (*Cancel* / *Save & Apply*) while `WindowInsets.isImeVisible` is true to maximize visible space for search fields and results during typing; it reappears immediately once the keyboard closes.
- **`app/src/main/java/de/jendit/smartmirror/ui/composables/settings/WeatherTab.kt` & `TransitTab.kt`:**
  - Added a `dismissKeyboard` helper (`focusManager.clearFocus()` + `keyboardController?.hide()`) invoked on Search button clicks, `ImeAction.Search`, tapping a location/stop result, and adding a manual transit line (`ImeAction.Done` / Add button).
  - Added a `BringIntoViewRequester` wrapping the search results and inline error container so that once a search completes (`!isSearching`) and the soft keyboard finishes closing (`200 ms` delay), the results automatically scroll into view.

### 2. English-Only `devDiary` & Policy Update
- Updated **`AGENTS.md`** to require all future `devDiary/` documents (`implementation_plan.md`, `tasks.md`, `walkthrough.md`, and `devDiary/README.md`) to be written strictly in English (allowing non-English text only for verbatim localized copy such as `de-DE` Play Store listings inside fenced blocks).
- Updated **`README.md`** to note that `devDiary/` is maintained in English.
- Translated `devDiary/README.md` and all 16 German/mixed Markdown files across:
  - `20261031_dynamic-configuration/`
  - `20261107_flexible-display/`
  - `20261115_public-release-prep/`
  - `20261115_universal-localization/`
  - `20261129_play-store-release/` (kept the verbatim `de-DE` Play Store copy inside fenced blocks in `store_listing.md` while translating its headings, notes, and Play Console checklist into English)
- Added this session's English diary entry under `devDiary/20261220_fix-settings-keyboard-and-dev-diary/`.

### 3. Tab Scroll Reset in `ConfigDialog` (Issue [#2](https://github.com/jendit/SmartMirrorAndroid/issues/2))
- **`app/src/main/java/de/jendit/smartmirror/ui/composables/settings/ConfigDialog.kt`:** Replaced the shared `rememberScrollState()` with `remember(selectedTab) { ScrollState(0) }` (and tagged `ConfigTabScrollContainer`) so switching to another tab always renders from the top of the list on the very first frame.
- **`app/src/androidTest/java/de/jendit/smartmirror/ui/composables/SmartMirrorComposeTest.kt`:** Added `configDialog_switchingTabs_resetsScrollPositionToTop` verifying that scrolling down in `Display` and switching to `Modules` resets `VerticalScrollAxisRange.value` to `0f`.

### 4. Rounded Corners & Display Cutout Safe Padding on Main Screen (Issue [#9](https://github.com/jendit/SmartMirrorAndroid/issues/9))
- **`app/src/main/java/de/jendit/smartmirror/ui/composables/SmartMirror.kt`:** Added `computeSafeEdgeInsetsPx` and `rememberMirrorSafePadding()` combining `WindowInsets.displayCutout` and Android 12+ (`API 31+`) `RoundedCorner` radii (`ceil(radius * (1 - 1 / sqrt(2)))`) with the existing `5.dp` margin using `PaddingValues.Absolute`. Rectangular monitors without cutouts/rounded corners remain unchanged at `5.dp`, and `EmptyMirrorBackground` stays full-screen edge-to-edge.
- **`app/src/test/java/de/jendit/smartmirror/ui/composables/SmartMirrorSafeInsetsTest.kt`:** Added 4 unit tests covering square monitors, equal rounded corners (including curve-clearance geometry), display cutouts taking precedence, and asymmetric/negative inputs.

### 5. Custom Screen Edge Padding / Overscan Setting (Issue [#11](https://github.com/jendit/SmartMirrorAndroid/issues/11))
- **`MirrorSettings.kt` & `SettingsRepository.kt`:** Added `customPaddingTopDp`, `customPaddingBottomDp`, `customPaddingStartDp`, and `customPaddingEndDp` (clamped `0..64 dp`, default `5 dp`, backward-compatible) with `hasUniformScreenPadding` and `withUniformScreenPadding(dp)`.
- **`DisplayTab.kt` & `strings.xml` (EN/DE):** Added a *Screen Edge Padding (Overscan)* card with uniform `− 2 dp` / `+ 2 dp` steppers, slider, reset button (`5 dp`), and an expandable *Adjust edges individually* toggle for per-edge sliders.
- **`SmartMirror.kt`:** Integrated per-edge custom padding cleanly into `computeSafeEdgeInsetsPx` / `rememberMirrorSafePadding()` (respecting RTL `start`/`end` mapping) on top of automatic cutout and rounded-corner clearance from `#9`.

### 6. Temporary Settings Button on Touch or Pointer Hover (Issue [#12](https://github.com/jendit/SmartMirrorAndroid/issues/12))
- **`SmartMirror.kt` & `res/drawable/ic_settings.xml`:** Added a non-consuming `PointerEventPass.Initial` listener detecting `Press`, `Move`, and `Enter` events to reveal a subtle bottom-end **Settings** pill (theme-aware via `dialogPalette`, auto-hiding after `4 s` of inactivity via `SETTINGS_BUTTON_TIMEOUT_MS`). Uses smooth fade on `DARK`/`LIGHT` and instant show/hide without alpha fades when `enableAnimations == false` (`E_INK`). Existing empty-area long-press, `widgetPointerShield`, and keyboard shortcuts (`S`, `M`, `Menu`) remain unchanged.

### 7. Versioning
- **`app/build.gradle.kts`:** Bumped `versionCode` from `5` to `6` and `versionName` from `"1.2.1"` to `"1.2.2"` for the patch release.

## Verification

- **Language audit across `devDiary/**/*.md`:** Passed with `0` German prose hits (only proper nouns `Nürnberg`, `Fürth Hardhöhe`, `Langwasser Süd`, and the verbatim `de-DE` Play Store fenced copy in `store_listing.md` remain).
- **`./gradlew clean testDebugUnitTest`:** `BUILD SUCCESSFUL` after bumping to `1.2.2` / `versionCode = 6` (a clean build ensured `TransitousRepository`'s inlined `BuildConfig.VERSION_NAME` default parameter updated from `1.2.1` to `1.2.2`).
- **`./gradlew assembleDebug`:** `BUILD SUCCESSFUL`
- **`./gradlew compileDebugAndroidTestKotlin`:** `BUILD SUCCESSFUL`
- **Live smartphone test (`192.168.178.92:41147`):** Verified improved keyboard handling on device; rebuilt and reinstalled `app-debug.apk` with auto-scroll-to-results enabled.
