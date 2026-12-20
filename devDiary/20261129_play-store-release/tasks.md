# Tasks – Google Play Store Initial Release (`v1.2.1`)

## Phase 1: Branch & Dev Diary
- [x] Create branch `feature/play-store-release` (`core.fileMode = false`)
- [x] Create `devDiary/20261129_play-store-release/` and link it in `devDiary/README.md`

## Phase 2: Technical Release Prep & Compliance
- [x] Install Android SDK `platforms;android-36` and `build-tools;36.0.0`
- [x] `app/build.gradle.kts`: `compileSdk = 36`, `targetSdk = 36`, `versionCode = 5`, `versionName = "1.2.1"`
- [x] `.gitignore`: exclude `*.jks`, `*.keystore`, `keystore.properties`, `play-store-keys.json`
- [x] `app/build.gradle.kts`: wire `signingConfigs` (`upload`) via `ANDROID_UPLOAD_KEYSTORE_*` environment variables (CI-compatible)
- [x] `AndroidManifest.xml`: explicitly set `android:usesCleartextTraffic="false"`
- [x] `PRIVACY.md` (EN & DE): add contact email `dev@jendit.de` & updated date
- [x] `DisplayTab.kt` / `ConfigComponents.kt` / `strings.xml` (EN & DE): add clickable links to GitHub, Privacy Policy & `dev@jendit.de`
- [x] Update `README.md` & `AGENTS.md` to `targetSdk = 36`

## Phase 3: Build, Tests & Signed AAB
- [x] Pass `./gradlew clean testDebugUnitTest` (API 36)
- [x] Verify `./gradlew bundleRelease` & R8 build (`3.7 MB` AAB + `lintVitalRelease` passed)
- [x] Generate persistent RSA-4096 upload keystore (`~/.android/keystores/smartmirror-upload.jks`) & back it up to USB drive
- [x] Build final signed `app-release.aab` (`smartmirror-1.2.1-release.aab`, `jar verified.`, valid until `2054-04-16`, `proguard.map` embedded)

## Phase 4: Store Assets & Copy
- [x] Prepare store copy (DE & EN), release notes & Play Console checklist in `store_listing.md`
- [x] Create Feature Graphic (`1024×500` px) at `docs/store/feature_graphic.png` & verify visually

## Phase 5 & 6: Play Console & Rollout (After Account Verification)
- [ ] Complete identity & phone verification in Play Console (`jendit.dev@gmail.com`)
- [ ] Create app, enable Play App Signing, complete forms (Data Safety, IARC, News, EU-DSA "Non-trader")
- [ ] Internal Testing → Closed Testing (≥ 12 active testers, 14 consecutive days) → Production
