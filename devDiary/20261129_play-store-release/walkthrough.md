# Walkthrough – Google Play Store Initial Release (`v1.2.1`)

## Summary of Changes

On branch `feature/play-store-release`, **Smart Mirror** (`de.jendit.smartmirror`) was prepared technically, legally, and visually for its initial **Google Play Store** release (`versionCode = 5`, `versionName = "1.2.1"`):

### 1. Android 16 (`targetSdk = 36`) & Versioning
- Installed Android SDK `platforms;android-36` and `build-tools;36.0.0`.
- Updated `app/build.gradle.kts` to `compileSdk = 36`, `targetSdk = 36`, `versionCode = 5`, `versionName = "1.2.1"` (preserving `minSdk = 26` / Android 8.0+).
- Updated `README.md` and `AGENTS.md` accordingly.

### 2. Upload Signing & Play Protect Hardening
- Added `*.jks`, `*.keystore`, `keystore.properties`, and `play-store-keys.json` to `.gitignore`.
- Integrated `signingConfigs.create("upload")` in `app/build.gradle.kts`: loads keystore path, passwords, and alias strictly from environment variables (`ANDROID_UPLOAD_KEYSTORE_PATH`, `ANDROID_UPLOAD_KEYSTORE_PASSWORD`, `ANDROID_UPLOAD_KEY_ALIAS`, `ANDROID_UPLOAD_KEY_PASSWORD`) with V1/V2/V3 signing enabled. When unset (e.g., in GitHub Actions or for open-source contributors), the build still succeeds without a keystore.
- Explicitly set `android:usesCleartextTraffic="false"` in `app/src/main/AndroidManifest.xml`.

### 3. Privacy, Contact & In-App Transparency
- Updated `PRIVACY.md` (EN & DE) to `2026-11-29` and added the central developer contact email **`dev@jendit.de`** plus the GitHub URL.
- Added a clickable row (`ProjectPrivacyAttributionText`) in `ConfigDialog → Display` (`DisplaySourcesAttributionCard`) linking to **GitHub (Apache 2.0)**, **Privacy Policy**, and **`dev@jendit.de`** (DE & EN), keeping the main mirror surface completely clean.

### 4. Store Assets & Play Console Materials
- **Feature Graphic (`1024 × 500 px`, PNG, 580 KB):** Created at `docs/store/feature_graphic.png` matching the app icon style (`docs/images/app_icon.png`):

![Smart Mirror Play Store Feature Graphic](../../docs/store/feature_graphic.png)

- **Store copy & Play Console checklist:** Stored completely in German (`de-DE`) and English (`en-US`) including release notes and form checklist (Data Safety, IARC, News policy, EU-DSA "Non-trader") in [`store_listing.md`](./store_listing.md).

---

## Verification

- **Unit tests (`clean testDebugUnitTest` with API 36):** `BUILD SUCCESSFUL` (all 27 tasks green).
- **R8 release bundle (`bundleRelease` with API 36, `lintVitalRelease`, `isMinifyEnabled = true`, `isShrinkResources = true`):** `BUILD SUCCESSFUL` (50 tasks green).
  - Generated bundle: `app/build/outputs/bundle/release/app-release.aab` (**3.7 MB**)
  - Generated R8 mapping file: `app/build/outputs/mapping/release/mapping.txt` (**30 MB**)
- **Feature Graphic:** `1024 × 500 px`, 8-bit RGB PNG, visually checked (no clipped edges or typos).

---

## Next Steps (Phase 3b, 5 & 6)

1. **Generate upload keystore once & back up externally** (outside the Git repo at `~/.android/keystores/smartmirror-upload.jks`):
   ```bash
   mkdir -p "$HOME/.android/keystores"
   keytool -genkey -v \
     -keystore "$HOME/.android/keystores/smartmirror-upload.jks" \
     -keyalg RSA -keysize 4096 -validity 10000 \
     -alias smartmirror-upload
   ```
2. **Build & verify signed `.aab`:**
   ```bash
   ANDROID_HOME=/home/droid/Android/Sdk \
   ANDROID_UPLOAD_KEYSTORE_PATH="$HOME/.android/keystores/smartmirror-upload.jks" \
   ANDROID_UPLOAD_KEY_ALIAS="smartmirror-upload" \
   ANDROID_UPLOAD_KEYSTORE_PASSWORD="<your-keystore-password>" \
   ANDROID_UPLOAD_KEY_PASSWORD="<your-key-password>" \
   ./gradlew bundleRelease \
     --project-cache-dir="$HOME/.cache/projects/$(basename "$PWD")-$(pwd -P | sha1sum | cut -c1-8)/gradle" \
     --no-daemon --max-workers=1 -Dorg.gradle.jvmargs="-Xmx2048m"
   ```
3. **Play Console (after identity & phone verification):** Create app, enable Play App Signing, complete the checklist from `store_listing.md`, smoke-test `app-release.aab` in **Internal Testing** → **Closed Testing** (≥ 12 active testers, 14 consecutive days) → **Production**.
