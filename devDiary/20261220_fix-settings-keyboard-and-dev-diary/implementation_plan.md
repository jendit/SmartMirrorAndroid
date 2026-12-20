# Implementation Plan: Settings Keyboard Fix & English `devDiary` Unification

- **Date:** 2026-12-20
- **Branch:** `fix/settings-keyboard-and-dev-diary` (based on `main` @ `1ded589`)

## Problem Statement

1. **Settings keyboard bug on smartphones:**
   - Opening the soft keyboard inside `ConfigDialog` (e.g., Weather location search or Transit stop search) pushed the header, tabs, and upper content off-screen while leaving a large empty dark gap between the footer buttons (*Cancel* / *Save & Apply*) and the keyboard.
   - Triggering a search (button click or `ImeAction.Search`) or selecting a search result did not automatically dismiss the soft keyboard, forcing users to close it manually before selecting a result.
2. **Mixed-language `devDiary/`:**
   - 16 Markdown files across `devDiary/` (plus the framing/checklist of `store_listing.md`) were still written in German or mixed DE/EN instead of English.
   - `AGENTS.md` and `README.md` did not explicitly enforce English-only `devDiary` entries going forward.

## Root Cause Analysis (Keyboard Bug)

1. **`AndroidManifest.xml` lacked `android:windowSoftInputMode="adjustResize"`** on `MainActivity`. In edge-to-edge mode (`decorFitsSystemWindows = false`), Android fell back to panning the window upward when the soft keyboard appeared.
2. **Double IME offset in `ConfigDialog.kt`:** The footer used `WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)`. Because `safeDrawing` includes `WindowInsets.ime`, Compose shifted the footer up by the full keyboard height a second time on top of window panning, creating a huge dead space and crushing the scrollable form area.
3. **No IME dismissal on search/select/add:** `WeatherTab.kt` and `TransitTab.kt` neither cleared focus nor called `LocalSoftwareKeyboardController.current?.hide()` when running a search, picking a result, or adding a manual transit line.

## Planned Solution

1. **Manifest (`app/src/main/AndroidManifest.xml`):**
   - Set `android:windowSoftInputMode="adjustResize"` on `MainActivity` so the system dispatches IME insets cleanly without panning the header/tabs off-screen.
2. **Config Dialog Insets (`ConfigDialog.kt`):**
   - Apply `Modifier.imePadding()` once on the outer `BoxWithConstraints` so the visible container height (`maxHeight`) dynamically matches the space above the keyboard.
   - Separate system bar and display cutout insets (`WindowInsets.systemBars.union(WindowInsets.displayCutout)`) for header, tabs, scroll area, and footer so no inset is ever double-counted.
   - Hide the bottom footer row while `WindowInsets.isImeVisible` is true so 100% of the height between the tabs and keyboard is available to the scrollable form and results.
3. **Search & Input Dismissal (`WeatherTab.kt`, `TransitTab.kt`):**
   - Clear focus and hide the soft keyboard when clicking Search, pressing `ImeAction.Search`, tapping a search result, or adding a manual transit line (`ImeAction.Done` / Add button).
4. **English `devDiary` & Guidelines:**
   - Update `AGENTS.md` (strictly English `devDiary` rule) and `README.md` (reflect English `devDiary`).
   - Translate all 16 German/mixed `devDiary` Markdown files into English and convert `store_listing.md`'s document framing/checklist into English (keeping verbatim `de-DE` Play Store copy inside fenced blocks).
   - Add this `20261220_fix-settings-keyboard-and-dev-diary/` entry in English.
