# Tasks: Flexible Display, Layout & Theme System (`feature/flexible-display`)

- [x] Create branch `feature/flexible-display` & align design decisions
- [x] Initialize `devDiary/20261107_flexible-display/`
- [x] Data model & DataStore persistence (`MirrorSettings.kt`, `SettingsRepository.kt`)
- [x] Theme & display system (`Color.kt`, `Theme.kt`, `WidgetDisplayStyle.kt`)
- [x] ViewModels & configurable refresh intervals (`DateTimeViewModel`, `VgnViewModel`, `WeatherViewModel`, `NewsViewModel`, `SettingsViewModel`)
- [x] 3×3 zone layout, orientation & widget scaling (`MainActivity.kt`, `SmartMirror.kt`, `DateAndTime.kt`, `Weather.kt`, `WeatherItem.kt`, `VgnDepartures.kt`, `News.kt`, `NewsItem.kt`)
- [x] Extend configuration dialog (`ConfigDialog.kt`: `Display` tab, zone picker in `Modules` tab, item counts, adaptive dialog theme)
- [x] Extend and run unit tests (passing) & instrumented Compose UI tests
- [x] Visual verification on emulators (`SmartMirror_Portrait`, newly created `SmartMirror_Landscape` & `SmartMirror_Pixel10Pro` running Android 17)
- [x] Adapt `ConfigDialog` for compact displays (`< 500 dp` width / `< 480 dp` height) & display cutouts (`LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS` + `WindowInsets.safeDrawing`)
- [x] Integrate new 3D Smart Mirror app icon (`ic_launcher`, adaptive icon WebPs `mdpi..xxxhdpi` & Material You `<monochrome>`)
- [x] Live testing & installation on physical Google Pixel 10 Pro (wireless ADB) and physical Smart Mirror (Raspberry Pi 4)
- [x] Fully update `walkthrough.md` and `AGENTS.md`
