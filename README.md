<p align="center">
  <img src="docs/images/app_icon.png" alt="Smart Mirror Android App Icon" width="120" />
</p>

<h1 align="center">Smart Mirror Android</h1>

<p align="center">
  A free, ad-free, keyless native Android smart mirror &amp; dashboard app built with Kotlin and Jetpack Compose.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-API%2026%2B-3DDC84?logo=android&logoColor=white" alt="Android API 26+" />
  <img src="https://img.shields.io/badge/Kotlin-2.0-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin 2.0" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/API%20Keys-None%20Required-brightgreen" alt="No API Keys Required" />
  <img src="https://img.shields.io/badge/License-Apache%202.0-blue" alt="Apache 2.0 License" />
</p>

---

## Overview

**Smart Mirror Android** turns a two-way mirror display (such as a **Raspberry Pi 4 running Android**), a wall-mounted tablet, a 4:3 monitor, or an E-Ink screen into a calm, 24/7 information dashboard — **without cloud accounts, without ads, and without API keys**.

In default **Dark (Mirror)** mode, the entire background stays pure black (`#000000`) with zero permanent chrome, borders, or settings buttons, so only crisp white typography and weather icons shine through two-way mirror glass.

### Origin Story

This smart mirror has been a living personal project across many years, hardware upgrades, and software rewrites. It originally started in 2017 as a DIY build using a Raspberry Pi 3 B, a stripped PC monitor, custom two-way mirror glass, and a Python script ([original 2017 build log](https://jendit.blogspot.com/2017/09/building-smart-mirror.html)). Over the years — all built by hand without AI — it went through a complete Python UI rewrite, several weather-provider migrations (after DarkSky was discontinued), an experiment with voice recognition and speech output ("speaking mirror"), a hardware upgrade to a Raspberry Pi 4 and later a 21-inch portable monitor, and finally a first native Android app written by hand (with only light AI chat support). The latest iteration — bringing the flexible 3×3 layout, keyless APIs, live localization, automated tests, and the complete fullscreen settings system — was then developed end-to-end with AI coding agents.

---

## Screenshots

| Dark Mirror (EN · Live APIs) | Dark Mirror (DE · 24h) |
| :---: | :---: |
| <img src="docs/images/mirror_dark_en.png" alt="Dark Mirror EN" width="320" /> | <img src="docs/images/mirror_dark_de.png" alt="Dark Mirror DE" width="320" /> |

| Light Landscape Dashboard | High-Contrast E-Ink Mode |
| :---: | :---: |
| <img src="docs/images/dashboard_light_landscape.png" alt="Light Landscape Dashboard" width="420" /> | <img src="docs/images/dashboard_eink_landscape.png" alt="E-Ink Mode" width="420" /> |

| Fullscreen Configuration (EN) | Configuration Dialog (DE) |
| :---: | :---: |
| <img src="docs/images/config_dialog_en.png" alt="Configuration Dialog EN" width="420" /> | <img src="docs/images/config_dialog_de.png" alt="Configuration Dialog DE" width="320" /> |

---

## Features

- **Keyless Live Modules (toggle each independently):**
  - **Clock & Date:** Synchronized clock with localized weekday/date and 12h/24h formatting.
  - **Weather Forecast ([Open-Meteo](https://open-meteo.com/)):** City search via Open-Meteo Geocoding, hourly or 3-hourly forecast steps (1–5 visible items), `°C`/`°F`, and WMO weather icon mapping.
  - **Public Transit ([Transitous](https://transitous.org/) & VAG/VGN):** Worldwide GTFS / GTFS-RT stop search and real-time departures via Transitous (MOTIS), plus direct regional support for **VGN (Nuremberg / Franconia)** including line/direction filters and live incident notices.
  - **News Ticker (ARD Tagesschau & Google News RSS):** Auto-rotating German Tagesschau headlines (by region & ressort) or international Google News RSS feeds (by country edition & topic).
- **Flexible 3×3 Zone Grid & Display Modes:**
  - Place any module in any of the **3×3 screen zones** with custom stacking order and automatic full-width expansion when a widget is alone in a row.
  - **Themes:** Pure-black `Dark (Mirror)` (`#000000`), `Light (Dashboard)` (`#FFFFFF`), and monochrome `E-Ink` (disables alpha fades & animations for crisp contrast).
  - **Scaling & Orientation:** Global font/icon scale (`75%–150%`), per-module size presets (`Small` / `Normal` / `Large`), refresh profiles (`Live`, `Balanced`, `E-Ink`, `Custom`), and forced screen orientation (`System`, `Portrait`, `Landscape`, `180°`).
  - **Live Language Switch:** Instant English / German UI switching independent of the Android system language.
- **Unobstructed Mirror Controls:**
  - **First Launch:** Opens the fullscreen Configuration Dialog automatically until configured.
  - **Open Settings Anytime:** **Long-press on any empty mirror area** (all active widgets shield their own touch bounds so accidental touches on widgets never open settings) or press **`S`**, **`M`**, or **`Menu`** on a connected keyboard/remote.
  - **Auto-Close Timeout:** Configuration closes automatically after **5 minutes** of inactivity so the mirror never stays stuck on a settings screen.

---

## Physical Smart Mirror Build (Hardware & Setup Guide)

If you want to build your own physical smart mirror around this app, here is the real-world hardware build and setup:

| Wall-Mounted Smart Mirror | Close-Up: Color-Coded Weather Through Spy Glass |
| :---: | :---: |
| <img src="docs/images/physical_build_wallmounted.jpg" alt="Wall-mounted Smart Mirror" width="320" /> | <img src="docs/images/weather_detail_color_coding.jpg" alt="Weather temperature color coding through two-way mirror glass" width="320" /> |

| Cross-Section Sketch | Custom Wooden Frame |
| :---: | :---: |
| <img src="docs/images/physical_build_drawing.jpg" alt="Cross-section sketch of frame, glass, display, and wedge mount" width="320" /> | <img src="docs/images/physical_build_frame.JPG" alt="Custom wooden smart mirror frame" width="320" /> |

| Inside View (21" Portable Monitor & Pi 4) | French-Cleat / Wedge Wall Mount |
| :---: | :---: |
| <img src="docs/images/physical_build_interior.jpg" alt="Back interior showing 21-inch portable monitor and passively cooled Raspberry Pi 4" width="420" /> | <img src="docs/images/wall_mount.jpg" alt="Wooden wedge wall mount" width="420" /> |

### 1. Why Two-Way Mirror Glass + Pure `#000000` Works
A two-way mirror (spy mirror / semi-transparent acrylic or glass) reflects light on the viewer's side while letting bright light from behind pass through:
- Anything rendered in **pure black (`#000000`)** emits almost no light and appears as a regular mirror.
- White text and bright weather/transit icons shine cleanly through the glass.
- Keeping the main UI completely free of permanent borders, cards, or toolbars prevents distracting grey rectangles behind the mirror.

### 2. Hardware Overview
- **Mirror Glass:** Custom-cut real **two-way spy mirror glass** (mounted flush against the display — much clearer and easier to clean than reflective foil on acrylic).
- **Display:** **21-inch portable HDMI monitor** (replaced the original stripped PC monitor after years of 24/7 use; orientation can be forced directly inside the app).
- **Frame & Enclosure:** Custom wooden frame with a sturdy **French-cleat / wedge wall mount** (easy to lift off for maintenance), passive ventilation, and hidden power routing from the room behind.
- **Compute Board:** **Raspberry Pi 4** running Android (upgraded from an earlier Raspberry Pi 3 B).
- **Power Supply:** Single power entry inside the frame feeding both the display and the Raspberry Pi 4 (5 V / 3 A USB-C).
    
### 3. Android OS & 24/7 Kiosk Setup (Raspberry Pi 4)
1. **OS Image:** Flash **LineageOS for Raspberry Pi 4** (e.g. [KonstaKANG](https://konstakang.com/devices/rpi4/) Android 14+ build) to an SD card or USB SSD.
2. **Display Rotation & Sleep:** Configure HDMI resolution in Android settings (or force Portrait/Landscape directly in Smart Mirror's *Display* tab) and disable screen sleep (`Developer Options → Stay awake` or a high screen timeout).
3. **Autostart on Boot (`BootReceiver`):**
   - The app includes a `BootReceiver` (`RECEIVE_BOOT_COMPLETED`) to launch `MainActivity` after reboot.
   - **Android 14+ Note:** Android restricts background activity starts by default. To allow automatic launch after boot on a dedicated mirror device, grant *"Display over other apps"* (`SYSTEM_ALERT_WINDOW`) or set the app as a home/launcher/kiosk activity via ADB.
4. **Remote Maintenance (No Mouse/Keyboard Needed):**
   - **ADB over Wi-Fi:** Enable Wireless Debugging / ADB over network and discover the Pi via `adb mdns services` → `adb connect <host>:<port>`.
   - **VNC Screen Control:** Install **[droidVNC-NG](https://github.com/bk138/droidVNC-NG)** on port `5900` (with auto-start on boot) and connect from a desktop client such as **Remmina**. On Raspberry Pi 4, VNC is much smoother and far lighter on CPU than software-encoded `scrcpy`.

---

## AI-Assisted Development

While the earlier Python generations and the initial native Android app were built manually, the **latest major overhaul** of this app was intentionally developed using modern **AI-assisted software engineering** — combining human product direction, hardware testing, and iterative review with **Google Gemini** and **Antigravity**:

- **Major Feature Overhaul & Settings System:** The complete fullscreen configuration system (`DataStore` + `ConfigDialog`), flexible 3×3 zone grid layout, Light/E-Ink themes, keyless API migrations (Open-Meteo, Transitous, Google News RSS), live DE/EN localization, and unit/Compose UI tests were designed and implemented with AI coding agents.
- **Visual Assets:** The 3D adaptive launcher icon and simplified bus vector icon were initially generated with **Google Gemini** and refined iteratively.
- **Transparent Dev Log:** Feature plans, task lists, verification notes, and screenshots of the AI-assisted iterations are documented in [`devDiary/`](devDiary/README.md) *(written in German)*.

---

## Build, Install & Test

No API keys, tokens, or `local.properties` secrets are required to build or run the app.

### Prerequisites
- **JDK 11–21** (OpenJDK 21 recommended)
- **Android SDK** with **Compile SDK 35** (`minSdk = 26` / Android 8.0+, `targetSdk = 35`)
- Android Studio (Ladybug / Meerkat or newer) or Gradle CLI

### Commands
```bash
# Run JVM unit tests
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug

# Install on a connected device / emulator / Pi 4 via ADB
adb install -r app/build/outputs/apk/debug/app-debug.apk

# Run instrumented Compose UI tests (requires API 34+ emulator or device)
./gradlew connectedDebugAndroidTest
```

---

## Data Sources, Terms of Use & Attribution

All integrated services work **without personal API keys**:

| Module | Provider | License / Terms |
| :--- | :--- | :--- |
| **Weather & Geocoding** | [Open-Meteo](https://open-meteo.com/) | [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/) — **free tier is for non-commercial use only** |
| **Public Transit (Worldwide)** | [Transitous / MOTIS](https://transitous.org/sources/) | [© OpenStreetMap contributors](https://www.openstreetmap.org/copyright) (ODbL) & open GTFS/GTFS-RT feeds |
| **Public Transit (Nuremberg)** | VAG / VGN PULS API (`start.vag.de`) | Public regional departure & incident API |
| **News (Germany)** | [ARD Tagesschau API](https://www.tagesschau.de/) | Public news feed |
| **News (International)** | Google News RSS | Public RSS feeds by edition & topic |
| **Weather Icons** | [Dovora Interactive](https://www.dovora.com/) | [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/) |
| **Transit Icons** | [Google Material Icons](https://fonts.google.com/icons) | [Apache License 2.0](https://www.apache.org/licenses/LICENSE-2.0) |

Full attribution details are listed in [`NOTICE`](NOTICE) and displayed inside the app under **Configuration → Display**.

---

## Privacy & License

- **Privacy:** Smart Mirror is free, ad-free, and stores all settings locally on-device via Jetpack DataStore with zero analytics or tracking. See [`PRIVACY.md`](PRIVACY.md) (English & German).
- **License:** Licensed under the **Apache License, Version 2.0** — see [`LICENSE`](LICENSE) and [`NOTICE`](NOTICE).
