# Tasks: Fix `ConfigDialog` Bottom Action Button Clipping (`fix/config-dialog-bottom-buttons`)

- [x] Create branch `fix/config-dialog-bottom-buttons` from `master`
- [x] Reproduce bug live on ASUS Googlebook 14 via Wireless ADB (`adb devices -l` mDNS auto-discovery) and inspect window geometry (`dumpsys window windows` / `dumpsys activity`)
- [x] Replace separate `Dialog` window in `ConfigDialog.kt` with in-window fullscreen overlay inside `SmartMirror.kt` (`BackHandler`, `FocusRequester`, touch shield, `onPreviewKeyEvent` ordering)
- [x] Add Compose regression test `configDialog_bottomActionButtons_stayFullyInsideVisibleBounds` in `SmartMirrorComposeTest.kt`
- [x] Verify unit tests (`./gradlew testDebugUnitTest`), debug build (`./gradlew assembleDebug`), and live UI in both Freeform and Fullscreen modes plus `S` / `Escape` / `Back` flows
- [x] Persist development diary artifacts and cropped screenshots under `devDiary/20261121_fix-config-dialog-bottom-buttons/`
- [x] Bump SemVer patch version to `1.1.1` (`versionCode = 3`) in `app/build.gradle.kts`
