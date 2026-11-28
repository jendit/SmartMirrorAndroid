# Walkthrough: Fix `ConfigDialog` Bottom Action Button Clipping

## Summary of Changes
- **[`ConfigDialog.kt`](../../app/src/main/java/de/jendit/smartmirror/ui/composables/settings/ConfigDialog.kt):**
  - Replaced the separate `androidx.compose.ui.window.Dialog` window and `DialogWindowProvider` / `WindowCompat` side effects with an in-window fullscreen `Surface` overlay.
  - Added `BackHandler { viewModel.cancelDialog() }`, `FocusRequester` + `focusable()` (placed after `onPreviewKeyEvent`), and pointer-passthrough shielding (`detectTapGestures`) while preserving the 5-minute inactivity timeout tracker.
- **[`SmartMirror.kt`](../../app/src/main/java/de/jendit/smartmirror/ui/composables/SmartMirror.kt):**
  - Moved `ConfigDialog` inside `SmartMirror`'s root `Box` so it inherits the exact visible client bounds of `MainActivity`'s `AndroidComposeView` (`2138 × 1337 px` in freeform mode, full screen in fullscreen mode).
  - Restored focus to `SmartMirror`'s root `Box` via `mirrorFocusRequester` when `ConfigDialog` closes and handled `Key.Escape` cleanly in `onPreviewKeyEvent` (placed before `focusable()`).
- **[`SmartMirrorComposeTest.kt`](../../app/src/androidTest/java/de/jendit/smartmirror/ui/composables/SmartMirrorComposeTest.kt):**
  - Added `configDialog_bottomActionButtons_stayFullyInsideVisibleBounds`.

- **[`app/build.gradle.kts`](../../app/build.gradle.kts):**
  - Bumped SemVer patch version from `1.1.0` (`versionCode = 2`) to `1.1.1` (`versionCode = 3`).

## Verification
- **Unit Tests & Debug Build:** `./gradlew testDebugUnitTest assembleDebug` → **PASS** (`BUILD SUCCESSFUL`).
- **Live Verification on ASUS Googlebook 14 (Android 17):**
  - Freeform desktop window: `Abbrechen` and `Speichern & Anwenden` are now 100% visible with symmetric footer padding.
  - Fullscreen mode: `Cancel` and `Save & Apply` are 100% visible with hidden system bars.
  - Keyboard/Navigation flow: `S` opens `ConfigDialog`, `Escape` and `Back` close it cleanly, and `S` reopens it immediately.
- **Note on `connectedDebugAndroidTest` on Android 17:** Espresso `3.6.1` fails all 14 Compose tests on Android 17 with `NoSuchMethodException: android.hardware.input.InputManager.getInstance []` (pre-existing Espresso 3.6.1 incompatibility with Android 17, unrelated to this fix).

## Before / After Screenshots

### Before (Freeform Desktop Window – clipped by 65 px caption-bar mismatch)
![Before: Bottom buttons clipped in freeform window](./screenshots/before_freeform_clipped.png)

### After (Freeform Desktop Window – fully visible)
![After: Bottom buttons fully visible in freeform window](./screenshots/after_freeform_fixed.png)

### After (Fullscreen Mode – fully visible)
![After: ConfigDialog in fullscreen mode](./screenshots/after_fullscreen_fixed.png)
