# Implementation Plan: Fix `ConfigDialog` Bottom Action Button Clipping (`fix/config-dialog-bottom-buttons`)

## Root Cause Analysis
On Android Desktop / Freeform windowing devices (verified on ASUS Googlebook 14 running Android 17):
- `MainActivity`'s task bounds (`2138 × 1402 px`) include the `65 px` desktop window caption bar at the top, while `MainActivity`'s `AndroidComposeView` receives the exact visible client area (`2138 × 1337 px`).
- `ConfigDialog` previously created a separate `androidx.compose.ui.window.Dialog` window with `usePlatformDefaultWidth = false`, `decorFitsSystemWindows = false`, and `dialogWindow.setLayout(MATCH_PARENT, MATCH_PARENT)`.
- Android placed the `Dialog` window surface below the caption bar (`1337 px` tall), while Compose's `DialogLayout` measured against the full task bounds (`1402 px`). This `65 px` mismatch pushed the bottom action bar (`Cancel` / `Save & Apply`) half off the bottom edge of the window.

## Solution
1. **In-Window Fullscreen Overlay (`ConfigDialog.kt` & `SmartMirror.kt`):**
   - Replace the separate `androidx.compose.ui.window.Dialog` window wrapper with an in-window fullscreen `Surface` overlay rendered as the top layer inside `SmartMirror`'s root `Box`.
   - Use `BackHandler` to preserve hardware/gesture Back dismissal.
   - Add touch-passthrough shielding (`detectTapGestures`) in addition to the `PointerEventPass.Initial` inactivity timer tracker so underlying mirror widgets and `EmptyMirrorBackground` remain completely shielded.
   - Ensure `onPreviewKeyEvent` is placed **before** `focusRequester`/`focusable` in both `SmartMirror` and `ConfigDialog`, and handle `Key.Escape` in `SmartMirror`'s root `Box` as well so `S`/`M`/`Menu` ↔ `Escape` keyboard toggling works reliably across focus transitions.
2. **Regression Test (`SmartMirrorComposeTest.kt`):**
   - Add `configDialog_bottomActionButtons_stayFullyInsideVisibleBounds` asserting that both `ConfigCancelButton` and `ConfigSaveButton` remain strictly inside `ConfigDialogRoot`'s bounds.
