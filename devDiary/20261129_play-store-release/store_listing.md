# Google Play Store – Texte, Assets & Play-Console-Checkliste (`v1.2.1`)

Diese Datei enthält alle fertig formulierten **Store-Listing-Texte (Deutsch & Englisch)** sowie eine **Copy-Paste-Checkliste** für sämtliche Formulare in der Google Play Console.

---

## 1. Store-Listing-Texte – Deutsch (`de-DE`)

### App-Name *(max. 30 Zeichen)*
```text
Smart Mirror
```
*(12 Zeichen)*

### Kurzbeschreibung *(max. 80 Zeichen)*
```text
Kostenloses, werbefreies Smart-Mirror- & Info-Dashboard ohne API-Keys.
```
*(70 Zeichen)*

### Vollständige Beschreibung *(max. 4.000 Zeichen)*
```text
Smart Mirror verwandelt einen Zwei-Wege-Spiegel (z. B. mit Raspberry Pi 4 unter Android), ein Wand-Tablet, einen 4:3-Monitor oder ein E-Ink-Display in ein ruhiges 24/7-Informations-Dashboard – komplett kostenlos, werbefrei, ohne Konto und ohne API-Keys.

Im standardmäßigen Dark-(Mirror-)Modus bleibt der gesamte Hintergrund tiefschwarz (#000000) – ganz ohne dauerhafte Rahmen, Menüs oder Buttons, sodass hinter halbdurchlässigem Spiegelglas ausschließlich gestochen scharfe Typografie und Icons durchscheinen.

MODULE (EINZELN AKTIVIERBAR)
• Uhr & Datum: Synchronisierte Uhrzeit im 12h-/24h-Format mit lokalisiertem Wochentag und Datum.
• Wettervorhersage (Open-Meteo): Weltweite Ortssuche ohne GPS-Berechtigung, stündliche oder 3-stündliche Vorhersageschritte (1–5 Einträge), °C/°F und übersichtliche Wetter-Icons.
• ÖPNV-Abfahrten (Transitous & VGN): Weltweite Haltestellensuche und Echtzeit-Abfahrten über Transitous (MOTIS / offene GTFS-Daten) sowie direkte Unterstützung für den Verkehrsverbund Großraum Nürnberg (VAG/VGN) inkl. Linien-/Richtungsfilter und Sonderinformationen.
• Nachrichten-Ticker: Automatisch rotierende Schlagzeilen von ARD Tagesschau (nach Bundesland & Ressort) oder internationale Google-News-RSS-Feeds (nach Land/Sprache & Thema).

FLEXIBLES LAYOUT & DISPLAY-MODI
• 3×3-Zonen-Raster: Platziere jedes Modul frei in den 9 Bildschirmzonen mit individueller Stapelreihenfolge und automatischer Vollbreite bei alleinstehenden Zeilen-Widgets.
• Drei Themes: Tiefschwarz für Zwei-Wege-Spiegel (Dark), helles Dashboard (Light) und kontrastreicher Schwarz-Weiß-Modus für E-Ink-Displays (ohne Alpha-Fades/Animationen).
• Skalierung & Ausrichtung: Globale Schrift-/Icon-Skalierung (75 %–150 %), modulweise Größenstufen, Aktualisierungsprofile (Live, Ausgewogen, E-Ink, Benutzerdefiniert), optionale Bildschirmausrichtung und sofortiger Sprachwechsel (Deutsch / Englisch) direkt in der App.

UNAUFFÄLLIGE BEDIENUNG IM SPIEGELBETRIEB
• Erster Start: Öffnet automatisch den Vollbild-Konfigurationsdialog.
• Einstellungen jederzeit öffnen: Langes Tippen auf eine freie Fläche (aktive Widgets blocken versehentliche Eingaben) oder Taste S, M bzw. Menü auf einer angeschlossenen Tastatur/Fernbedienung.
• Auto-Close-Timeout: Der Einstellungsdialog schließt nach 5 Minuten Inaktivität automatisch.

DATENSCHUTZ, OPEN SOURCE & PROJEKTHINTERGRUND
• 100 % kostenlos & werbefrei – kein Tracking, keine Analyse-SDKs, kein Benutzerkonto.
• Alle Einstellungen werden ausschließlich lokal auf dem Gerät (Jetpack DataStore) gespeichert. Die App benötigt keine Standort-/GPS-Berechtigung.
• Open Source unter Apache-2.0-Lizenz: https://github.com/jendit/SmartMirrorAndroid
• Transparentes Portfolio-Projekt: Entstanden aus einem privaten DIY-Smart-Mirror-Projekt (seit 2017) und in der aktuellen Jetpack-Compose-Generation gezielt mit moderner KI-Unterstützung (Google Gemini / Antigravity) entwickelt – inklusive offenem Entwicklungs-Tagebuch (devDiary) auf GitHub.
```

### Versionshinweise (`v1.2.1` – `de-DE`, max. 500 Zeichen)
```text
Erste Google-Play-Version (1.2.1):
• Ziel-SDK auf Android 16 (API 36) aktualisiert (weiterhin kompatibel ab Android 8.0 / API 26)
• Projekt-, Datenschutz- & Kontaktlinks im Einstellungsbereich (Display → Quellen & Version) ergänzt
• Release-Optimierung mit R8 und gehärteter HTTPS-Konfiguration
```

---

## 2. Store-Listing-Texte – Englisch (`en-US`)

### App Name *(max. 30 characters)*
```text
Smart Mirror
```
*(12 characters)*

### Short Description *(max. 80 characters)*
```text
Free, ad-free, keyless Android smart mirror & 24/7 info dashboard.
```
*(66 characters)*

### Full Description *(max. 4,000 characters)*
```text
Smart Mirror turns a two-way mirror display (such as a Raspberry Pi 4 running Android), a wall-mounted tablet, a 4:3 monitor, or an E-Ink screen into a calm 24/7 information dashboard — completely free, ad-free, without accounts, and without API keys.

In default Dark (Mirror) mode, the entire screen stays pure black (#000000) with zero permanent borders, chrome, or settings buttons, so only crisp white typography and bright icons shine cleanly through two-way mirror glass.

KEYLESS LIVE MODULES (TOGGLE INDEPENDENTLY)
• Clock & Date: Synchronized clock with 12h/24h formatting and localized weekday & date.
• Weather Forecast (Open-Meteo): Worldwide city search without GPS permission, hourly or 3-hourly forecast steps (1–5 items), °C/°F, and clear weather icons.
• Public Transit (Transitous & VGN): Worldwide GTFS / GTFS-RT stop search and live departures via Transitous (MOTIS), plus dedicated regional support for VAG/VGN (Nuremberg/Franconia) including line/direction filters and incident notices.
• News Ticker: Auto-rotating headlines from ARD Tagesschau (Germany, by state & category) or international Google News RSS feeds (by country edition & topic).

FLEXIBLE LAYOUT & DISPLAY MODES
• 3×3 Zone Grid: Place any module in any of the 9 screen zones with custom stacking order and automatic full-width expansion for standalone row widgets.
• Three Themes: Pure-black Dark (Mirror), Light (Dashboard), and high-contrast monochrome E-Ink mode (disables alpha fades & animations).
• Scaling & Orientation: Global font/icon scale (75%–150%), per-module size presets, refresh profiles (Live, Balanced, E-Ink, Custom), forced screen orientation, and instant in-app English / German language switching.

UNOBSTRUCTED MIRROR CONTROLS
• First Launch: Opens the fullscreen configuration dialog automatically.
• Open Settings Anytime: Long-press on any empty mirror area (active widgets shield their own touch bounds) or press S, M, or Menu on a connected keyboard/remote.
• Auto-Close Timeout: Settings automatically close after 5 minutes of inactivity so your mirror never stays stuck on a menu.

PRIVACY, OPEN SOURCE & PORTFOLIO TRANSPARENCY
• 100% free & ad-free — zero tracking, zero analytics SDKs, no account required.
• All settings stay strictly on-device via Jetpack DataStore. No GPS/location permission required.
• Open Source under Apache License 2.0: https://github.com/jendit/SmartMirrorAndroid
• Transparent AI-Assisted Portfolio Project: Evolved from a personal 2017 DIY smart mirror build and modernized into this Jetpack Compose edition using AI-assisted software engineering (Google Gemini / Antigravity), documented openly in the GitHub repository's devDiary.
```

### Release Notes (`v1.2.1` – `en-US`, max. 500 characters)
```text
Initial Google Play release (1.2.1):
• Updated target SDK to Android 16 (API 36) while keeping Android 8.0+ (API 26) compatibility
• Added clickable project, privacy policy, and developer contact links in Settings (Display → Sources & Version)
• R8-optimized release build with explicit HTTPS-only network configuration
```

---

## 3. Store-Assets Übersicht

| Asset | Anforderung | Datei im Repo | Status |
| :--- | :--- | :--- | :--- |
| **App-Icon** | `512 × 512 px`, PNG (32-bit, ≤ 1 MB) | `docs/images/app_icon.png` (65 KB) | ✅ Bereit |
| **Feature Graphic** | `1024 × 500 px`, PNG/JPEG | `docs/store/feature_graphic.png` (580 KB) | ✅ Bereit |
| **Phone-Screenshots** | Mind. 2, 16:9 / 9:16 | `docs/images/mirror_dark_en.png`, `mirror_dark_de.png`, `dashboard_light_landscape.png`, `dashboard_eink_landscape.png` | ✅ Bereit |
| **Tablet / Large-Screen Screenshots** | Empfohlen (7" & 10") | `docs/images/dashboard_light_landscape.png` (`1920×1080`), `dashboard_eink_landscape.png` (`1920×1080`), `config_dialog_en.png` (`2880×1800`) | ✅ Bereit |

---

## 4. Play-Console-Formulare (Copy-Paste-Checkliste)

| Abschnitt in Play Console | Empfohlene Angabe |
| :--- | :--- |
| **App-Name & Typ** | `Smart Mirror` · **App** (kein Spiel) · **Kostenlos** |
| **Kategorie** | **Tools** *(oder Personalisierung)* |
| **Öffentliche Kontakt-E-Mail** | `dev@jendit.de` |
| **Website** | `https://github.com/jendit/SmartMirrorAndroid` |
| **Datenschutzerklärung (URL)** | `https://github.com/jendit/SmartMirrorAndroid/blob/main/PRIVACY.md` |
| **Play App Signing** | Aktiviert (Google verwaltet App Signing Key; lokaler Key ist Upload Key) |
| **Datensicherheit (Data Safety)** | Erhebt oder teilt die App Nutzerdaten? → **Nein** (Einstellungen nur lokal in DataStore; kein Tracking/Analytics/Account; keine GPS-Berechtigung) |
| **Werbung (Ads)** | **Nein**, meine App enthält keine Werbung |
| **App-Zugriff** | **Alle Funktionen sind ohne besonderen Zugriff (Login) verfügbar** |
| **Inhaltsbewertung (IARC)** | Fragebogen ausfüllen → erwartet: **USK 0 / PEGI 3 / Everyone** |
| **Zielgruppe** | **18+** *(oder 13+ – vermeidet zusätzliche „Families Policy“-Prüfungen)* |
| **News-Apps** | Hauptzweck ist ein konfigurierbares Smart-Mirror-/Dashboard-Tool mit optionalem News-Ticker (ARD Tagesschau & Google News RSS). Falls als News-Aggregator deklariert: Einzelentwickler, Kontakt `dev@jendit.de`, Quellen werden transparent angezeigt und in-app im Display-Tab inkl. Kontakt/Datenschutz verlinkt. |
| **KI-generierte Inhalte (In-App)** | **Nein** (die App enthält keine generativen KI-Funktionen für Nutzer) |
| **Regierungs-Apps / Finanzen / Gesundheit** | Jeweils **Nein** |
| **EU-DSA-Händlerstatus** | **Kein Händler (Privatperson)** – komplett kostenlos, keine Werbung, keine IAPs |
| **Rollout-Tracks** | 1. **Internal Testing** (eigener Smoke-Test mit Play-signiertem APK) → 2. **Closed Testing** (≥ 12 aktive Tester, empfohlen 14–16 als Puffer, **14 Tage am Stück**) → 3. **Production** |
