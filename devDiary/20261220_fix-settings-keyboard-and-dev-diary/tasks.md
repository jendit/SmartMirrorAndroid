# Tasks: Settings Keyboard Fix & English `devDiary` Unification

- **Date:** 2026-12-20
- **Branch:** `fix/settings-keyboard-and-dev-diary`

- [x] Sync local `main` with `origin/main` (`1ded589`) and branch `fix/settings-keyboard-and-dev-diary`
- [x] Update `AGENTS.md` and `README.md` to enforce English-only `devDiary` documentation
- [x] Add `android:windowSoftInputMode="adjustResize"` to `MainActivity` in `AndroidManifest.xml`
- [x] Separate `systemBars.union(displayCutout)` from single `imePadding()` in `ConfigDialog.kt` and hide footer while soft keyboard is open
- [x] Dismiss keyboard and clear focus on search, result selection, and manual line addition in `WeatherTab.kt` and `TransitTab.kt`
- [x] Auto-scroll search results (and inline errors) into view after search completes via `BringIntoViewRequester` in `WeatherTab.kt` and `TransitTab.kt`
- [x] Translate all 16 German/mixed `devDiary/` files to English and translate `store_listing.md` framing/checklist (preserving verbatim `de-DE` listing text)
- [x] Create English `devDiary/20261220_fix-settings-keyboard-and-dev-diary/` entry and update `devDiary/README.md`
- [x] Run unit tests, debug build, and Android test compilation verification
- [x] Install and verify updated debug APK on physical smartphone via wireless ADB
- [x] Bump app version to `1.2.2` (`versionCode = 6`)
- [x] Reset `ConfigDialog` tab scroll position to top when switching tabs (tester feedback) and add `configDialog_switchingTabs_resetsScrollPositionToTop` Compose UI test
- [x] Respect `displayCutout` and API 31+ `RoundedCorner` safe-area insets on main `SmartMirror` grid ([Issue #9](https://github.com/jendit/SmartMirrorAndroid/issues/9)) and add `SmartMirrorSafeInsetsTest`
- [x] Add custom screen edge padding / overscan setting (uniform & per-edge, persisted in `DataStore`, EN/DE localized) ([Issue #11](https://github.com/jendit/SmartMirrorAndroid/issues/11))
- [x] Show temporary settings button pill on touch/tap/pointer hover with auto-hide and E-Ink instant visibility ([Issue #12](https://github.com/jendit/SmartMirrorAndroid/issues/12))
