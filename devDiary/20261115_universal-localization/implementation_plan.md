# Umsetzungsplan: Universelle Lokalisierung & API-Erweiterung (`feature/universal-localization`)

- **Datum:** 2026-11-15
- **Branch:** `feature/universal-localization`

Dieser Plan beschreibt die Weiterentwicklung der Smart-Mirror-App von einer rein auf Deutschland/Franken (Tagesschau, VGN, deutsche UI) und einen OpenWeatherMap-API-Key zugeschnittenen Anwendung hin zu einer **universell nutzbaren, mehrsprachigen** Dashboard- und Spiegel-App ohne verpflichtende API-Keys.

> [!IMPORTANT]
> **Abwärtskompatibilität & nahtlose Migration:** Bestehende DataStore-Konfigurationen bleiben erhalten:
> - Bestehende Koordinaten (`weatherLat`, `weatherLon`) werden direkt mit Open-Meteo weiterverwendet (ohne API-Key).
> - Bestehende VGN-Haltestellen (`vgnStopId != null`) migrieren automatisch auf `TransitProvider.VGN`, während Neuinstallationen mit `TransitProvider.TRANSITOUS` als weltweitem Standard starten.
> - Die reine Spiegelfläche (`EmptyMirrorBackground`, kein permanentes UI-Chrome) bleibt unangetastet; erforderliche Attributions (Transitous / Open-Meteo) sowie die App-Version (`BuildConfig.VERSION_NAME` / `VERSION_CODE`) erscheinen ausschließlich im Konfigurationsdialog.

---

## 1. Architektur-Überblick

```mermaid
flowchart TD
    DS["Preferences DataStore"] --> SR["SettingsRepository"]
    SR --> LOC["AppLanguage / Units / TimeFormat"]
    LOC --> UI["Resourcen (values / values-de)"]
    SR --> WVM["WeatherViewModel (Open-Meteo, 1h/3h)"]
    SR --> VVM["VgnViewModel (Transitous + VGN)"]
    SR --> NVM["NewsViewModel (Tagesschau + Google News RSS)"]
    SR --> DTVM["DateTimeViewModel (Locale + 12h/24h)"]
    WVM --> WMO["WMO Weather Code & Icon Mapper"]
    VVM --> TR["TransitousRepository (api.transitous.org)"]
    VVM --> VR["VgnRepository (start.vag.de)"]
    NVM --> TS["Tagesschau JSON API"]
    NVM --> GN["Google News RSS Parser"]
```

---

## 2. Lokalisierung, Sprache & Einheiten

- **Konfigurationsfelder in `MirrorSettings`:**
  - `appLanguage: AppLanguage` (`AUTO`, `DE`, `EN`)
  - `temperatureUnit: TemperatureUnit` (`AUTO`, `CELSIUS`, `FAHRENHEIT` – `AUTO` liest Android-14+-Regionalpräferenzen `-u-mu-*` mit Länder-Fallback aus)
  - `timeFormatMode: TimeFormatMode` (`AUTO`, `HOUR_24`, `HOUR_12`)
- **Android String-Ressourcen:**
  - `app/src/main/res/values/strings.xml` (Englisch als Standard-Fallback)
  - `app/src/main/res/values-de/strings.xml` (Deutsch)
  - Live-Locale-Auflösung im Compose-UI über einen `LocalizedResources`-Provider (`createConfigurationContext`), sodass Sprachwechsel im `ConfigDialog` sofort ohne Activity-Neustart wirksam werden.
- **Formatierung in Widgets & ViewModels:**
  - `DateTimeViewModel`: Formatiert Wochentag (`EEEE`), Datum (locale-gerecht, z. B. `dd. MMMM yyyy` in DE bzw. `MMMM d, yyyy` in EN) und Uhrzeit (`HH:mm` / `h:mm a` je nach `TimeFormatMode` & Locale).
  - `WeatherItem`: Zeigt je nach `TemperatureUnit` `°C` oder konvertiertes `°F`, nutzt für die Temperaturfarbe aber stets die normalisierte Celsius-Temperatur.
  - `VgnDepartures`: Lokalisiert `Richtung` / `To`, `Linie` / `Line`, `Keine Abfahrten` / `No departures`, `jetzt` / `now`, `abgefahren` / `departed` und Zeitformat (`24h`/`12h`).

---

## 3. Wetter: Umstellung auf Open-Meteo (ohne API-Key)

- **Entfernung der API-Key-Pflicht:**
  - `WeatherRepository` nutzt ausschließlich:
    - Geocoding: `https://geocoding-api.open-meteo.com/v1/search` (`name`, `count`, `language`)
    - Forecast: `https://api.open-meteo.com/v1/forecast` (`latitude`, `longitude`, `hourly=temperature_2m,precipitation_probability,weather_code,is_day`, `timezone=auto`, `forecast_days=2`)
  - `hasValidWeatherConfig` prüft nur noch `weatherLat != null && weatherLon != null`.
  - API-Key-Feld im `ConfigDialog` und OpenWeatherMap-Key-Prüfungen entfallen; `local.properties` / `BuildConfig.OPEN_WEATHER_API_KEY` werden für Wetter nicht mehr benötigt.
- **Taktung (`WeatherForecastInterval`):**
  - `THREE_HOURLY` (Standard: aktuelle Stunde + 3h-Schritte, bis zu 5 Slots wie bisher)
  - `HOURLY` (aktuelle Stunde + 1h-Schritte)
- **Icon- & Text-Mapping:**
  - Alle bestehenden Wetter-Drawables (`day_clear`, `night_clear`, `day_partial_cloud`, `cloudy`, `day_rain`, `night_rain`, `rain_thunder`, `snow`, `mist`, `tornado`) bleiben über eine WMO-Code + `is_day`-Zuordnung in `WeatherIconMapper.kt` erhalten.
  - WMO-Codes (`0..99`) werden zusätzlich auf lokalisierte String-Ressourcen (`strings.xml` DE/EN) gemappt.

---

## 4. ÖPNV: Parallelbetrieb Transitous (`api.transitous.org`) + VGN (`start.vag.de`)

- **Provider-Auswahl (`TransitProvider`):**
  - `TRANSITOUS` (Standard für neue Setups, weltweit)
  - `VGN` (Regional-Provider für Nürnberg/Franken; automatischer Default für bestehende Konfigurationen mit gespeicherter `vgnStopId`)
- **Transitous / MOTIS v2 Integration (`TransitousRepository` / `VgnRepository`):**
  - Haltestellensuche: `GET https://api.transitous.org/api/v1/geocode?text=...&type=STOP` (inkl. Pflicht-`User-Agent: SmartMirrorAndroid/1.0 (+https://github.com/jendit/SmartMirrorAndroid)`).
  - Abfahrten: `GET https://api.transitous.org/api/v1/stoptimes?stopId=...&n=60`
  - Mapping auf das gemeinsame Abfahrtsmodell (`Abfahrt` / `TransitDeparture`):
    - `routeShortName` -> `Linienname`
    - `headsign` (Fallback `tripTo.name`) -> `Richtungstext`
    - `place.departure` (ISO UTC -> lokale Zeitzone) -> `AbfahrtszeitIst`
    - `mode` (`BUS`, `TRAM`, `SUBWAY`, `SUBURBAN`, `REGIONAL_RAIL`, `HIGHSPEED_RAIL`, …) -> `Produkt` für bestehendes Icon-Mapping
    - `directionId` / Zielgruppierung -> kompatibel zur Richtungsanzeige
- **Richtungs- & Zielauswahl im `ConfigDialog`:**
  - Wie bei VGN werden aus den aktuellen Abfahrten verfügbare **Linien** und **Ziele (`headsign`)** ermittelt.
  - Über einen Ziel-Filter (`transitSelectedHeadsigns` bei Transitous bzw. `DirectionFilter` bei VGN) und die Gruppierung nach Ziel im Widget bleibt die kompakte 1- bis 2-Richtungs-Darstellung auf dem Spiegel erhalten.
  - Attribution (`Open-Meteo` unter `CC BY 4.0` für nicht-kommerzielle Nutzung, `Transitous Sources` / `© OpenStreetMap` unter `ODbL` sowie `VAG / VGN`) erscheint mit klickbaren Links im jeweiligen Tab sowie gebündelt im Darstellungs-Tab des `ConfigDialog` – die Spiegelfläche bleibt komplett frei.

---

## 5. News: Tagesschau (DE) + Google News RSS (International)

- **Quellen-Auswahl (`NewsSourceMode`):**
  - `TAGESSCHAU` (bestehende API mit `regions` und `ressorts`)
  - `GOOGLE_NEWS_RSS` (weltweite Google-News-RSS-Feeds mit wählbarer Edition/Sprache und Themen-Kategorien)
- **Google News RSS (`GoogleNewsRssParser`):**
  - Abruf über `https://news.google.com/rss` bzw. `https://news.google.com/rss/headlines/section/topic/<TOPIC>` mit Parametern `hl`, `gl`, `ceid` (z. B. `DE:de`, `AT:de`, `CH:de`, `US:en`, `GB:en`, `FR:fr`, `ES:es`, `IT:it`, `JP:ja`).
  - Unterstützte Themen (`GoogleNewsTopic`): Top-Meldungen, Welt, Inland/National, Wirtschaft, Technologie, Wissenschaft, Sport, Unterhaltung, Gesundheit.
  - Parsing via `XmlPullParser` (`<item>`: `title`, `pubDate`, `source`, `link`, `guid`):
    - Entfernung des trailing `" - <Verlag>"`-Suffixes aus `<title>`, wenn es zu `<source>` passt (oder per letztem `" - "`-Split).
    - Untertitel (`firstSentence`) wird sauber aus Verlag (`<source>`) und formatierter Uhrzeit/Datum gebildet.
    - `NewsItem.kt` / `News.kt` rendern Google-News-RSS-Einträge nicht-fett (`FontWeight.Normal`) mit bis zu **2 Zeilen** Überschriftenumbruch (`66dp` Elementhöhe), während Tagesschau beim gewohnten 1-Zeilen-Titel + 2-Zeilen-Anreißer bleibt.
    - RFC-1123-`pubDate` wird in ISO-8601 normalisiert, sodass `mergeAndDeduplicateNews` und Sortierung einheitlich funktionieren.
