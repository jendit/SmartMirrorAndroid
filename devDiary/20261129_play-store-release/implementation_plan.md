# Implementation Plan – Google Play Store Initial Release (`v1.2.1`)

## Goal
Prepare **Smart Mirror** (`de.jendit.smartmirror`) for its initial **Google Play Store** release as a completely free, ad-free, open-source app (`Apache 2.0`, compliant with Open-Meteo CC BY 4.0 *non-commercial*) and transparent AI-assisted portfolio project.

## Starting Point (`v1.2.0`, `versionCode = 4`)
- `compileSdk = 35`, `targetSdk = 35`, `minSdk = 26`, AGP `8.13.2`
- R8 (`isMinifyEnabled = true`, `isShrinkResources = true`) and `proguard-rules.pro` already enabled
- `LICENSE`, `NOTICE`, `PRIVACY.md`, and in-app attributions already present
- **Open blockers before Play upload:**
  1. Starting **2026-08-31**, Google Play requires **`targetSdk = 36` (Android 16)** for new apps and updates.
  2. No upload signing config (`signingConfigs`) in `app/build.gradle.kts` and no keystore exclusions in `.gitignore`.
  3. No explicit `android:usesCleartextTraffic="false"` declaration in the manifest.
  4. No developer contact email (`dev@jendit.de`) in `PRIVACY.md` and no in-app links to privacy/contact inside `DisplayTab`.
  5. Required **Feature Graphic (`1024×500` px)** and store listing copy (DE/EN) were still missing.

## Implementation Plan
1. **SDK Upgrade & Versioning:** Set `compileSdk = 36`, `targetSdk = 36` (`minSdk = 26` unchanged), `versionCode = 5`, `versionName = "1.2.1"`. Install Android SDK Platform 36 & Build-Tools 36.0.0 locally.
2. **Secure Upload Signing:** Add `*.jks`, `*.keystore`, `keystore.properties`, and `play-store-keys.json` to `.gitignore`; configure `signingConfigs.create("upload")` in `app/build.gradle.kts` exclusively via environment variables (`ANDROID_UPLOAD_KEYSTORE_*`) so CI and open-source builds continue working without a keystore.
3. **Compliance & Transparency:** Add `android:usesCleartextTraffic="false"` in `AndroidManifest.xml`; add `dev@jendit.de` in `PRIVACY.md` (EN/DE); add clickable links to GitHub, `PRIVACY.md`, and `dev@jendit.de` in `ConfigDialog → Display` (`ProjectPrivacyAttributionText`).
4. **Store Assets & Play Console Prep:** Create the `1024×500` Feature Graphic (`docs/store/feature_graphic.png`) and document DE/EN store copy & Play Console checklist in `store_listing.md`.
5. **Build & Verification:** Sequentially (`--no-daemon --max-workers=1`, cache on VM `ext4`) build and verify `clean testDebugUnitTest`, `bundleRelease` (`.aab`), and `assembleRelease` (`.apk`); after creating the local upload keystore, provide the signed `.aab` for Internal → 14-day Closed Testing → Production.
