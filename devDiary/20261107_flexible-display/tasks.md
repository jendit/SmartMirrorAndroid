# Tasks: Flexibles Display-, Layout- & Theme-System (`feature/flexible-display`)

- [x] Branch `feature/flexible-display` erstellen & Design-Entscheidungen abstimmen
- [x] `devDiary/20261107_flexible-display/` initialisieren
- [x] Datenmodell & DataStore-Persistenz (`MirrorSettings.kt`, `SettingsRepository.kt`)
- [x] Theme- & Darstellungs-System (`Color.kt`, `Theme.kt`, `WidgetDisplayStyle.kt`)
- [x] ViewModels & anpassbare Refresh-Intervalle (`DateTimeViewModel`, `VgnViewModel`, `WeatherViewModel`, `NewsViewModel`, `SettingsViewModel`)
- [x] 3×3-Zonen-Layout, Ausrichtung & Widget-Skalierung (`MainActivity.kt`, `SmartMirror.kt`, `DateAndTime.kt`, `Weather.kt`, `WeatherItem.kt`, `VgnDepartures.kt`, `News.kt`, `NewsItem.kt`)
- [x] Konfigurations-Dialog erweitern (`ConfigDialog.kt`: Tab `Darstellung`, Zonen-Picker im Tab `Module`, Vorschau-Anzahlen, adaptives Dialog-Theme)
- [x] Unit-Tests (erfolgreich) & Instrumentierte Compose-UI-Tests erweitern und ausführen
- [x] Visuelle Verifikation auf Emulatoren (`SmartMirror_Portrait`, neu erstelltes `SmartMirror_Landscape` & `SmartMirror_Pixel10Pro` mit Android 17)
- [x] `ConfigDialog` für kompakte Displays (`< 500 dp` Breite / `< 480 dp` Höhe) & Display-Cutouts (`LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS` + `WindowInsets.safeDrawing`) anpassen
- [x] Neues 3D-Smart-Mirror-App-Icon (`ic_launcher`, Adaptive-Icon-WebPs `mdpi..xxxhdpi` & Material-You-`<monochrome>`) einbinden
- [x] Live-Tests & Installation auf physischem Google Pixel 10 Pro (WLAN-ADB) sowie physischem Smart Mirror (Raspberry Pi 4)
- [x] `walkthrough.md` und `AGENTS.md` vollständig aktualisieren
