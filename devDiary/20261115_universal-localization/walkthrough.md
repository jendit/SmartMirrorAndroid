# Walkthrough: Universelle Lokalisierung & API-Erweiterung (`feature/universal-localization`)

## Zusammenfassung der Änderungen

Die App wurde auf internationale Nutzbarkeit, Live-Sprachumschaltung (EN/DE) sowie API-Key-freie und weltweit verfügbare Datenquellen umgestellt:

1. **Lokalisierung & regionale Formate:**
   - Vollständige String-Ressourcen in `app/src/main/res/values/strings.xml` (EN Default) und `app/src/main/res/values-de/strings.xml` (DE).
   - `LocalizationUtils.kt` stellt `LocalAppResources`, `LocalAppLanguage`, `rememberLocalizedResources` (über `createConfigurationContext` für sofortige UI-Umschaltung ohne Neustart) sowie lokalisierte Datums-/Zeit- (`AUTO`, `HOUR_24`, `HOUR_12`) und Temperaturformatierung (`AUTO`, `CELSIUS`, `FAHRENHEIT`) bereit. `TemperatureUnit.AUTO` erkennt dabei die Android-14+-Regionalpräferenz über die Unicode-Locale-Extension `-u-mu-*` (`celsius` / `fahrenhe`) mit Fallback auf das Systemland (z. B. `US` → °F, `DE` → °C).
   - `MirrorSettings` erweitert um `appLanguage`, `temperatureUnit`, `timeFormatMode`, `weatherForecastInterval`, `transitProvider`, `transitStopId`, `transitStopName`, `transitSelectedLines`, `transitSelectedHeadsigns`, `newsSource`, `googleNewsEdition` und `googleNewsTopics`.
   - Abwärtskompatible DataStore-Migration in `SettingsRepository.kt`: Bestehende Setups mit `VGN_STOP_ID` bleiben automatisch bei `TransitProvider.VGN`.

2. **Wetter (Open-Meteo ohne API-Key):**
   - `WeatherRepository.kt` und `WeatherApiResponse.kt` nutzen jetzt `api.open-meteo.com/v1/forecast` (stündliche Vorhersagen inklusive `weather_code`, `is_day`, `precipitation_probability`) sowie `geocoding-api.open-meteo.com/v1/search`.
   - `OPEN_WEATHER_API_KEY` wurde vollständig aus `app/build.gradle.kts`, `MirrorSettings` und `ConfigDialog` entfernt.
   - `WeatherIconMapper.kt` bildet WMO-Wettercodes + `is_day` auf bestehende Icons und lokalisierte String-Ressourcen ab; `WeatherViewModel` unterstützt 3h- und 1h-Vorhersageintervalle (`WeatherForecastInterval`).
   - Im Wetter-Tab sowie gebündelt im Darstellungs-Tab weist `ConfigDialog` prominent auf die **Open-Meteo**-Datenquelle und die **CC BY 4.0**-Lizenz (klickbare Links auf `open-meteo.com` und `creativecommons.org/licenses/by/4.0/`) hin.

3. **ÖPNV (`api.transitous.org` + VGN parallel):**
   - `TransitousRepository.kt` integriert das weltweite MOTIS-/GTFS-RT-Routing (`api.transitous.org/api/v1/geocode` und `/api/v1/stoptimes`) mit eigenem `User-Agent` (`SmartMirrorAndroid/${BuildConfig.VERSION_NAME}`) und lokaler Zeitumrechnung der UTC-ISO-Zeitstempel.
   - `VgnRepository` bleibt parallel für Nürnberg/Franken (inklusive VGN-Störungsmeldungen) auswählbar.
   - `VgnViewModel` und `VgnDepartures.kt` unterstützen Linien- sowie Ziel-/Richtungsfilter (`selectedHeadsigns`, automatische Top-2-Gruppierung pro Richtung bei Transitous). Im Transit-Tab (direkt unter der Provider-Auswahl) sowie gebündelt im Darstellungs-Tab zeigt `ConfigDialog` klickbare Attribution-Links auf **`https://transitous.org/sources/`**, **`© OpenStreetMap contributors` (ODbL)** und die offenen GTFS-/GTFS-RT-Feeds, sodass der Hauptbildschirm frei bleibt.

4. **News (Tagesschau + Google News RSS):**
   - `GoogleNewsRssParser.kt` und `NewsRepository.kt` ergänzen Tagesschau um weltweite Google-News-RSS-Feeds mit auswählbaren Länderausgaben (`GoogleNewsEdition`: DE, AT, CH, US, GB, CA, AU, FR, ES, IT) und Themen (`GoogleNewsTopic`).
   - Suffixe im Format `" – Publisher"` werden sauber vom Titel getrennt und als Quelle + Zeitstempel in der Unterzeile dargestellt.
   - `News.kt` & `NewsItem.kt` rendern Google-News-RSS-Schlagzeilen über `WidgetDisplayStyle.newsSource` mit `FontWeight.Normal` (`15sp` / `19sp` Zeilenhöhe) und **2-zeiligem Umbruch** (`maxLines = 2`), kompakter einzeiliger Quellenzeile und `66dp` Elementhöhe (`Tagesschau` behält fett + 1 Zeile + 2-zeiligen Anreißertext).

5. **Semantische Versionierung (`1.1.0` / `versionCode = 2`):**
   - `app/build.gradle.kts` erhöht `versionCode` auf `2` und führt SemVer mit `versionName = "1.1.0"` ein.
   - `TransitousRepository.kt` (OkHttp-Interceptor) und `NewsRepository.kt` nutzen `BuildConfig.VERSION_NAME` dynamisch für ihre `User-Agent`-Header.
   - `ConfigDialog.kt` zeigt die aktuelle Version als kompaktes Badge (`v1.1.0`) direkt im Dialog-Header sowie mit Build-Nummer (`App version: 1.1.0 (Build 2)`) unter *Datenquellen & Lizenzen* im Darstellungs-Tab.

## Verifikation

- **Unit Tests (`./gradlew testDebugUnitTest`):**
  - 37/37 Unit-Tests erfolgreich (`0` Fehler, `0` übersprungen), u. a.:
    - `UniversalProvidersAndLocalizationTest` (8 Tests: Open-Meteo WMO-Codes & Intervall-Filterung, Transitous Stop- & Stoptime-JSON + Headsign-Gruppierung + `User-Agent`-Header-Prüfung, Google News RSS XML-Parsing & Themen-URLs, Temperatur-/`AUTO`-Erkennung & Zeitformatierung)
    - `SettingsViewModelAndSerializationTest` (5 Tests inkl. Legacy-VGN-Migration)
    - `WeatherViewModelTest` (3 Tests), `VgnViewModelTest` (2 Tests), `NewsViewModelTest` (4 Tests), `DateTimeViewModelTest` (2 Tests), `VgnAndWeatherHelpersTest` (12 Tests), `ExampleUnitTest` (1 Test)
- **Debug APK (`./gradlew assembleDebug`):** Erfolgreich gebaut.
- **Instrumentierte UI-Tests (`./gradlew connectedDebugAndroidTest` auf `SmartMirror_Portrait(AVD) - 15`):**
  - 14/14 Compose-UI-Tests erfolgreich (`0` Fehler, `0` übersprungen), inklusive Live-Sprachumschaltung (`EN` ↔ `DE`), Temperatureinheit (`AUTO` / `°C` ↔ `°F`), Transit-Provider (`VGN` ↔ `Transitous`), News-Quelle (`Tagesschau` ↔ `Google News RSS`), 3×3-Grid, Widget Pointer Shield, E-Ink-Modus sowie inhaltlicher & Link-Verifikation (`Open-Meteo.com`, `CC BY 4.0`, `transitous.org/sources/`, `© OpenStreetMap`, `ODbL`, `VAG / VGN`) in EN/DE inklusive sauberem Hauptbildschirm ohne Hinweise.
- **Hardware-Deployment & Emulator-Optimierung:** Debug-APK (`1.1.0`, Build `2`) auf dem physischen Smart Mirror (`Pi 4`, `<MIRROR_LAN_IP>:5555`) installiert und via Remmina (`droidVNC-NG`) verifiziert; lokale AVD-Konfigurationen (`SmartMirror_Portrait`, `SmartMirror_Landscape`, `SmartMirror_Pixel10Pro`) für flüssigeres Rendering angepasst (`hw.ramSize=2048`, `hw.gpu.mode=host`).

## Emulator-Screenshots (`SmartMirror_Portrait`)

| Initial Setup (EN) | Display Tab (Language & Units) |
| --- | --- |
| ![Initial Config Dialog](screenshot_01_initial_config.png) | ![Display Tab](screenshot_02_display_tab.png) |

| Transit Tab (Transitous Live Search) | News Tab (Google News RSS) |
| --- | --- |
| ![Transit Tab](screenshot_03_transit_tab.png) | ![News Tab](screenshot_04_news_tab.png) |

| Main Mirror (Dark EN · Live APIs) | Config Live DE | Main Mirror (Dark DE · 24h) |
| --- | --- | --- |
| ![Mirror Dark EN](screenshot_05_mirror_dark_en.png) | ![Config DE](screenshot_06_config_de.png) | ![Mirror Dark DE](screenshot_07_mirror_dark_de.png) |

| Transit Attribution (Transitous · OSM ODbL) |
| --- |
| ![Transit Attribution](screenshot_10_transit_attribution.png) |
