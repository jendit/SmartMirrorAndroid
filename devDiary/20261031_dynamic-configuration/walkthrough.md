# Walkthrough: Dynamische & persistente Smart-Mirror-Konfiguration

- **Datum:** 2026-10-31
- **Branch:** `feature/dynamic-configuration`

Alle geplanten Änderungen zur ortsunabhängigen, persistenten Konfiguration des Smart Mirrors sind umgesetzt und verifiziert.

## Visuelles Ergebnis auf `"SmartMirror Portrait"`

![Erststart-Konfigurationsfenster auf dem Emulator SmartMirror Portrait](./config_dialog_first_launch.png)

---

## Wichtigste Neuerungen

1. **Persistente Konfiguration mit Jetpack DataStore**
   - [MirrorSettings.kt](../../app/src/main/java/de/jendit/smartmirror/data/settings/MirrorSettings.kt) und [SettingsRepository.kt](../../app/src/main/java/de/jendit/smartmirror/data/settings/SettingsRepository.kt) speichern Modul-Sichtbarkeit, Wetter-Standort & API-Key, VGN-Haltestelle/Linien/Richtungen sowie Tagesschau-Regionen/Ressorts dauerhaft.
   - Im lokalen `debug`-Build sind Wetter-Standort (`Nürnberg, Bayern, DE`) und `OPEN_WEATHER_API_KEY` aus der ungetrackten `local.properties` (aus der getrackten `gradle.properties` entfernt; in [build.gradle.kts](../../app/build.gradle.kts) via `String.valueOf(...)` gegen Compile-Time-Constant-Inlining geschützt) über `MirrorSettings.defaultForCurrentBuild` bequem vorausgefüllt; im `release`-Build bleiben beide leer, damit keine persönlichen Daten oder API-Keys ausgeliefert werden.
   - Beim allerersten unkonfigurierten Start öffnet sich der Dialog automatisch; danach werden Änderungen beim Klick auf **„Speichern & Anwenden“** reaktiv ohne App-Neustart übernommen.

2. **Unsichtbarer Trigger ausschließlich auf freien Spiegelflächen**
   - In [SmartMirror.kt](../../app/src/main/java/de/jendit/smartmirror/ui/composables/SmartMirror.kt) liegt der Long-Press-Listener (`EmptyMirrorBackground`, ohne visuellen Ripple-Effekt) auf der untersten Ebene.
   - Alle aktiven Widgets (`Weather`, `DateAndTime`, `VgnDepartures`, `News`) liegen darüber und schirmen ihre eigene Fläche per `widgetPointerShield` ab – künftige Widget-Interaktionen sind damit sauber entkoppelt.
   - Zusätzlich lässt sich der Dialog per Tastatur (`S`, `M` oder `Menu`) öffnen und per `Esc` schließen.

3. **Vollbild-Konfigurationsfenster ([ConfigDialog.kt](../../app/src/main/java/de/jendit/smartmirror/ui/composables/settings/ConfigDialog.kt))**
   - Eigenes, bildschirmfüllendes Fenster mit dunkelgrauem (nicht tiefschwarzem) Hintergrund (`#1E1E24`) und klarer Kopfzeile **„Smart Mirror – Konfiguration“**.
   - **Durchgängiger Immersive-Fullscreen-Modus:** Sowohl [MainActivity.kt](../../app/src/main/java/de/jendit/smartmirror/MainActivity.kt) (inkl. `onWindowFocusChanged`, `onResume`, `BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE`, `WindowInsets(0, 0, 0, 0)` und `singleTask` in [AndroidManifest.xml](../../app/src/main/AndroidManifest.xml)) als auch das separate Dialog-Fenster blenden Status- und Navigationsleisten dauerhaft aus, sodass auch nach Dialog- oder Tastaturwechseln unter Android 15 keine System-Kopfzeile stehen bleibt.
   - **4 Reiter:** *Module*, *Wetter* (inkl. API-Key & OpenWeatherMap-Geocoding-Städtesuche), *ÖPNV (VGN)* (Live-Haltestellensuche, Linien-Chips für einzelne/mehrere/alle Linien + manuelle Ergänzung, Richtungsfilter, optionaler Haltestellen-Header) und *News* (freie Kombination aus allen 16 Bundesländern und 6 Ressorts).
   - **5-Minuten-Inaktivitäts-Timeout**, der bei jeder Maus- oder Tastatureingabe zurückgesetzt wird.

4. **Dynamische Repositories & Verkehrsmittel-Icons**
   - [WeatherRepository.kt](../../app/src/main/java/de/jendit/smartmirror/data/weather/WeatherRepository.kt), [VgnRepository.kt](../../app/src/main/java/de/jendit/smartmirror/data/vgn/VgnRepository.kt), [VgnDepartures.kt](../../app/src/main/java/de/jendit/smartmirror/ui/composables/VgnDepartures.kt) (inkl. Vektor-Icons für Tram/U-Bahn/S-Bahn/Gemischt) und [NewsRepository.kt](../../app/src/main/java/de/jendit/smartmirror/data/news/NewsRepository.kt) (paralleler Abruf + Deduplizierung bei Region+Ressort) arbeiten vollständig dynamisch.

---

## Durchgeführte Verifikation

- `./gradlew testDebugUnitTest`: **Erfolgreich** (inkl. neuer Tests in [SettingsViewModelAndSerializationTest.kt](../../app/src/test/java/de/jendit/smartmirror/viewmodel/SettingsViewModelAndSerializationTest.kt), [WeatherViewModelTest.kt](../../app/src/test/java/de/jendit/smartmirror/viewmodel/WeatherViewModelTest.kt), [VgnViewModelTest.kt](../../app/src/test/java/de/jendit/smartmirror/viewmodel/VgnViewModelTest.kt), [NewsViewModelTest.kt](../../app/src/test/java/de/jendit/smartmirror/viewmodel/NewsViewModelTest.kt) und [VgnAndWeatherHelpersTest.kt](../../app/src/test/java/de/jendit/smartmirror/ui/composables/VgnAndWeatherHelpersTest.kt)).
- `./gradlew connectedDebugAndroidTest`: **9/9 Compose-UI-Tests erfolgreich** auf `SmartMirror_Portrait(AVD) - 15` ([SmartMirrorComposeTest.kt](../../app/src/androidTest/java/de/jendit/smartmirror/ui/composables/SmartMirrorComposeTest.kt)).
- `./gradlew assembleRelease` & `./gradlew installDebug`: **Erfolgreich** gebaut (inkl. `lintVitalRelease`) und auf `"SmartMirror Portrait"` installiert & gestartet.
