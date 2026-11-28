# Walkthrough: Flexibles Display-, Layout- & Theme-System

- **Datum:** 2026-11-07
- **Branch:** `feature/flexible-display`

Alle geplanten Erweiterungen zur flexiblen Nutzung des Smart Mirrors auf unterschiedlichsten Hardware-Setups (klassischer Zwei-Wege-Spiegel, 4:3-/16:9-Dashboards im Hoch- oder Querformat sowie E-Ink-Displays) sind umgesetzt und getestet. Sämtliche bisherigen Einstellungen bleiben als rückwärtskompatibler Standard (`DARK`, `SYSTEM`-Ausrichtung, `100 %`-Skalierung, klassisches Layout, `LIVE`-Refresh) erhalten.

## Visuelle Ergebnisse auf `"SmartMirror Portrait"`

### 1. Klassischer Zwei-Wege-Spiegel (Standard: Hochformat, `DARK` `#000000`)

![Standard-Ansicht im Hochformat mit reinem Schwarz (#000000)](./portrait_dark_default.png)

### 2. Querformat-Dashboard (`LIGHT` `#FFFFFF` mit kontrastreichen Wetter-Icons)

![Querformat-Dashboard im Light-Theme mit angepasster Wetter-Icon-ColorMatrix](./landscape_light_dashboard.png)

### 3. E-Ink-Modus (`E_INK`: monochromer `#000000`/`#FFFFFF`-Kontrast ohne Alpha-Verläufe)

![Querformat im E-Ink-Modus ohne Graustufen-Verläufe und mit rein schwarzen Icons](./landscape_eink_mode.png)

### 4. Konfigurationsfenster: Visueller 3×3-Zonen-Picker & Reiter *Darstellung*

| Reiter *Module* (3×3-Zonen-Picker, Reihenfolge & Modul-Größe) | Reiter *Darstellung* (Dark-Theme) | Reiter *Darstellung* (adaptives Light-Theme) |
| --- | --- | --- |
| ![Reiter Module mit 3x3-Zonen-Picker](./config_modules_zones.png) | ![Reiter Darstellung im Dark-Modus](./config_display_tab.png) | ![Reiter Darstellung im Light-Modus](./config_display_light.png) |

### 5. Kompaktes Smartphone-Layout (Cutout-Safe) & neues 3D-App-Icon

| Kompakter Konfigurationsdialog auf *Google Pixel 10 Pro* (Android 17) | Neues 3D-Smart-Mirror-App-Icon |
| --- | --- |
| ![Kompakter Konfigurationsdialog mit Cutout-Unterstützung auf Pixel 10 Pro](./config_pixel10pro_compact.png) | ![Neues 3D-Smart-Mirror-App-Icon](./app_icon_preview.png) |

---

## Wichtigste Neuerungen

1. **Rückwärtskompatibles Einstellungsmodell & DataStore-Persistenz**
   - [MirrorSettings.kt](../../app/src/main/java/de/jendit/smartmirror/data/settings/MirrorSettings.kt) und [SettingsRepository.kt](../../app/src/main/java/de/jendit/smartmirror/data/settings/SettingsRepository.kt) persistieren `MirrorThemeMode` (`DARK`, `LIGHT`, `E_INK`), `ScreenOrientationMode` (`SYSTEM`, `PORTRAIT`, `LANDSCAPE`, `REVERSE_PORTRAIT`, `REVERSE_LANDSCAPE`), 3×3-`WidgetZone` + Stapel-Reihenfolge je Modul, globale Schrift-Skalierung (`75 %–150 %`), relative Modul-Größe (`SMALL`, `NORMAL`, `LARGE`), Vorschau-Anzahlen (`1..5`) sowie `RefreshProfile` (`LIVE`, `E_INK`, `CUSTOM`) inklusive Einzelintervallen.
   - Bestehende Installationen übernehmen ohne Datenverlust automatisch die bisherigen Standardwerte.

2. **Responsives 3×3-Zonen-Raster & Ausrichtungslogik**
   - [SmartMirror.kt](../../app/src/main/java/de/jendit/smartmirror/ui/composables/SmartMirror.kt) ordnet aktive Module frei den 9 Bildschirmzonen (`Oben`/`Mitte`/`Unten` × `Links`/`Mitte`/`Rechts`) zu und stapelt mehrere Module innerhalb derselben Zone in konfigurierbarer Reihenfolge.
   - Alleinstehende Zeilen-Widgets (wie standardmäßig `News` in `BOTTOM_START`) dehnen sich automatisch über die volle Bildschirmbreite aus, solange Nachbarspalten derselben Zeile frei sind.
   - Jedes Widget richtet seine Inhalte spaltengerecht (`Start` / `Center` / `End`) aus, während `EmptyMirrorBackground` (Long-Press nur auf freien Flächen) und `widgetPointerShield` auf allen Vordergrund-Widgets unverändert erhalten bleiben.

3. **Drei Farbschemata (`DARK`, `LIGHT`, `E_INK`) & Kontrast-Mapping**
   - [Color.kt](../../app/src/main/java/de/jendit/smartmirror/ui/theme/Color.kt) und [Theme.kt](../../app/src/main/java/de/jendit/smartmirror/ui/theme/Theme.kt) stellen über `LocalMirrorVisuals` modusspezifische Vorder-/Hintergrundfarben, abgedunkelte Temperaturfarben im Light-Modus sowie adaptive Dialog-Paletten (`DarkDialogPalette`, `LightDialogPalette`, `EInkDialogPalette`) bereit.
   - Weiße Wolken-Konturen der bestehenden Wetter-Vektorgrafiken werden im `LIGHT`-Modus verlustfrei per Zero-Offset-`ColorMatrix` (`LightWeatherIconMatrix`) auf dunkles Schiefergrau abgebildet (Sonne und Regentropfen behalten ihre Farbakzente) und im `E_INK`-Modus per `ColorFilter.tint(Color.Black)` rein monochrom dargestellt.
   - Im `E_INK`-Modus werden sämtliche Alpha-Abstufungen in `Weather` und `VgnDepartures` deaktiviert (`useAlphaFade = false`).

4. **Proportionale Schrift- & Icon-Skalierung sowie Vorschau-Anzahlen**
   - Über [WidgetDisplayStyle.kt](../../app/src/main/java/de/jendit/smartmirror/ui/composables/WidgetDisplayStyle.kt) skalieren [DateAndTime.kt](../../app/src/main/java/de/jendit/smartmirror/ui/composables/DateAndTime.kt), [Weather.kt](../../app/src/main/java/de/jendit/smartmirror/ui/composables/Weather.kt), [WeatherItem.kt](../../app/src/main/java/de/jendit/smartmirror/ui/composables/WeatherItem.kt), [VgnDepartures.kt](../../app/src/main/java/de/jendit/smartmirror/ui/composables/VgnDepartures.kt), [News.kt](../../app/src/main/java/de/jendit/smartmirror/ui/composables/News.kt) und [NewsItem.kt](../../app/src/main/java/de/jendit/smartmirror/ui/composables/NewsItem.kt) alle Schriftgrößen, Vektor-Icons und die dynamische `News`-Containerhöhe gemeinsam aus globalem Faktor (`0.75f..1.50f`) × Modul-Faktor (`0.85f` / `1.0f` / `1.20f`).
   - Sowohl die Anzahl der 3-Stunden-Wettereinträge (`weatherForecastCount`, `1..5`) als auch die gleichzeitig sichtbaren Schlagzeilen (`newsVisibleCount`, `1..5`) lassen sich für kompakte Querformat-Displays reduzieren.

5. **Gebündelte Display-Refresh-Raten & E-Ink-Optimierungen**
   - [DateTimeViewModel.kt](../../app/src/main/java/de/jendit/smartmirror/viewmodel/DateTimeViewModel.kt) steuert neben Uhrzeit/Datum einen zentralen `uiTickMillis`-Takt gemäß `uiRefreshSeconds` (`1 s` bis `900 s`, ruhiger Einzel-Wakeup bei `>= 60 s`).
   - [VgnViewModel.kt](../../app/src/main/java/de/jendit/smartmirror/viewmodel/VgnViewModel.kt), [WeatherViewModel.kt](../../app/src/main/java/de/jendit/smartmirror/viewmodel/WeatherViewModel.kt) und [NewsViewModel.kt](../../app/src/main/java/de/jendit/smartmirror/viewmodel/NewsViewModel.kt) übernehmen geänderte Netzwerk-Abrufintervalle reaktiv per `collectLatest`.
   - Bei langsamen Display-Refresh-Intervallen (`uiRefreshSeconds > 60`) blendet `formatDepartureRowText` in [VgnDepartures.kt](../../app/src/main/java/de/jendit/smartmirror/ui/composables/VgnDepartures.kt) potenziell veraltete Minuten-Countdowns `"(X min)"` automatisch aus und zeigt nur exakte Abfahrtszeiten (`HH:mm`).
   - Deaktivierte Animationen (`enableAnimations = false`, Standard im `E_INK`-Profil) schalten den News-Ticker von weichem `animateScrollToItem` auf harte Seitensprünge per `scrollToItem` um.

6. **Kompakt-Display- & Display-Cutout-Anpassung im Konfigurationsfenster**
   - In [ConfigDialog.kt](../../app/src/main/java/de/jendit/smartmirror/ui/composables/settings/ConfigDialog.kt) deckt das `Dialog`-Fenster den Bildschirm per `LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS` + `MATCH_PARENT` auch auf Smartphones mit Punch-Hole-Kamera randlos ab, ohne nach unten verschoben zu werden.
   - Header, Reiter, Scrollbereich und Fußleiste berücksichtigen `WindowInsets.safeDrawing` (Kamera-Cutout, abgerundete Display-Ecken, Systemleisten & Bildschirmtastatur) und schalten auf schmalen (`< 500 dp`) bzw. niedrigen Querformat-Displays (`< 480 dp`) automatisch auf kompaktere Abstände und Schriftgrößen um.

7. **Neues 3D-Smart-Mirror-App-Icon (Adaptive & Material You Monochrom)**
   - Ersetzt das Standard-Android-Icon durch das 3D-Perspektiv-Icon des Smart Mirrors: Vektor-Linearverlauf in [ic_launcher_background.xml](../../app/src/main/res/drawable/ic_launcher_background.xml), hochauflösende Lossless-WebP-Dichten (`mdpi` bis `xxxhdpi`, skaliert für die `72 dp`-Kreismaske), aktualisiertes [ic_launcher_foreground.xml](../../app/src/main/res/drawable/ic_launcher_foreground.xml) sowie eine ausgeschnittene Material-You-Silhouette in [ic_launcher_monochrome.xml](../../app/src/main/res/drawable/ic_launcher_monochrome.xml) (verknüpft über [ic_launcher.xml](../../app/src/main/res/mipmap-anydpi/ic_launcher.xml) und [ic_launcher_round.xml](../../app/src/main/res/mipmap-anydpi/ic_launcher.xml)).

---

## Durchgeführte Verifikation

- `./gradlew testDebugUnitTest`: **Erfolgreich** (inkl. neuer Tests für `MirrorSettings`-Profile/Zonen/Skalierung, `DataStore`-Serialisierung, `DateTimeViewModel`-Refresh-Intervall sowie `formatDepartureRowText` in [SettingsViewModelAndSerializationTest.kt](../../app/src/test/java/de/jendit/smartmirror/viewmodel/SettingsViewModelAndSerializationTest.kt), [DateTimeViewModelTest.kt](../../app/src/test/java/de/jendit/smartmirror/viewmodel/DateTimeViewModelTest.kt) und [VgnAndWeatherHelpersTest.kt](../../app/src/test/java/de/jendit/smartmirror/ui/composables/VgnAndWeatherHelpersTest.kt)).
- `./gradlew connectedDebugAndroidTest`: **12/12 Compose-UI-Tests erfolgreich** ([SmartMirrorComposeTest.kt](../../app/src/androidTest/java/de/jendit/smartmirror/ui/composables/SmartMirrorComposeTest.kt), inkl. Tests für den Reiter *Darstellung*, Theme-Umschaltung, 3×3-Zonen-Neupositionierung sowie kompakte Display-Größen).
- `./gradlew assembleDebug`, `./gradlew installDebug` & `./gradlew assembleRelease`: **Erfolgreich** gebaut (inkl. `lintVitalRelease`).
- **Emulator- & Hardware-Tests:**
  - `SmartMirror_Portrait` (`1080×1920`, Android 15) & neu eingerichtetes Querformat-AVD `SmartMirror_Landscape` (`1920×1080`, Android 15)
  - Neu eingerichtetes `SmartMirror_Pixel10Pro` (`pixel_10_pro`, `1280×2856`, Android 17 / API 37.0)
  - Physisches **Google Pixel 10 Pro** (Android 17 Beta via WLAN-ADB)
  - Physischer **Smart Mirror (Raspberry Pi 4 / `lineage_rpi4`)** via ADB + Remmina VNC
