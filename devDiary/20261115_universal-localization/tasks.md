# Tasks: Universelle Lokalisierung & API-Erweiterung (`feature/universal-localization`)

- [x] Feature-Branch `feature/universal-localization` anlegen & Design-Entscheidungen per `/grill-me` abstimmen
- [x] `devDiary/20261115_universal-localization/` anlegen und in `devDiary/README.md` verlinken
- [x] Lokalisierungs-Infrastruktur & String-Ressourcen (`values/strings.xml`, `values-de/strings.xml`, `AppLanguage`, `TemperatureUnit`, `TimeFormatMode`)
- [x] `MirrorSettings.kt` & `SettingsRepository.kt` erweitern (inkl. abwärtskompatibler Migration für bestehende VGN-/Wetter-Daten sowie `TemperatureUnit.AUTO`)
- [x] `TemperatureUnit.AUTO` über Android-14+-Regionalpräferenzen (`-u-mu-*`) & Systemland-Fallback in `LocalizationUtils.kt` und `WeatherItem.kt` umsetzen
- [x] Wetter-Umstellung auf Open-Meteo (`WeatherRepository.kt`, `WeatherApiResponse.kt`, `WeatherIconMapper.kt` mit WMO-Mapping, `WeatherViewModel.kt`, `WeatherItem.kt`)
- [x] ÖPNV-Erweiterung um `api.transitous.org` parallel zu VGN (`TransitousRepository` / `VgnRepository`, `VgnViewModel.kt`, `VgnDepartures.kt`, Ziel-/Linienauswahl)
- [x] News-Erweiterung um Google News RSS (`GoogleNewsRssParser`, `NewsRepository.kt`, `NewsViewModel.kt`, `News.kt`, 2-zeilige nicht-fette Darstellung in `NewsItem.kt`)
- [x] `DateTimeViewModel.kt`, `SmartMirror.kt` & `ConfigDialog.kt` vollständig mehrsprachig (DE/EN) inkl. klickbarer Quellen-/Lizenzhinweise (`Open-Meteo CC BY 4.0`, `Transitous / OpenStreetMap ODbL`, `VGN`) und SemVer-Versionsanzeige (`v1.1.0` / Build `2`) umbauen
- [x] Unit-Tests (`testDebugUnitTest`, 37/37) & instrumentierte Compose-UI-Tests (`connectedDebugAndroidTest`, 14/14) erweitern (inkl. Prüfung aller Quellen-/Lizenztexte & -URLs in EN/DE, SemVer- & `User-Agent`-Header-Prüfung)
- [x] Debug-Build (`assembleDebug`), AVD-Verifikation (`SmartMirror_Portrait`) & Deployment auf physischen Smart Mirror (`Pi 4` via ADB + Remmina VNC)
- [x] `walkthrough.md` (inkl. Screenshots) & `AGENTS.md` aktualisieren
