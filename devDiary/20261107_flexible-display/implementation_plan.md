# Umsetzungsplan: Flexibles Display-, Layout- & Theme-System (`feature/flexible-display`)

- **Datum:** 2026-11-07
- **Branch:** `feature/flexible-display`

Dieser Plan fasst alle abgestimmten Architektur- und Design-Entscheidungen zusammen, um den Smart Mirror flexibel auf unterschiedlichsten Hardware-Setups (klassischer Zwei-Wege-Spiegel, Querformat-Dashboards, Tablets, 4:3-Monitore und E-Ink-Panels) betreiben zu können, während alle bisherigen Einstellungen zu 100 % der Standard bleiben.

> [!IMPORTANT]
> **100 % Abwärtskompatibilität & Spiegel-Defaults:** Sämtliche bisherigen Werte (`DARK`-Theme `#000000`, System-Ausrichtung, 100 % Schriftgröße, 5 Wetter-/News-Einträge, Live-Refresh sowie die exakte bisherige Widget-Verteilung) sind als Standard hinterlegt. Das Langdruck-Prinzip ausschließlich auf leeren Flächen (`EmptyMirrorBackground` + `widgetPointerShield`) bleibt über alle Zonen hinweg erhalten.

---

## 1. Architektur-Überblick

```mermaid
flowchart TD
    DS["Preferences DataStore"] --> SR["SettingsRepository"]
    SR --> SVM["SettingsViewModel"]
    SR --> MA["MainActivity (Orientation + Theme)"]
    SR --> WVM["WeatherViewModel (Intervall)"]
    SR --> VVM["VgnViewModel (Intervall)"]
    SR --> NVM["NewsViewModel (Intervall)"]
    SR --> DTVM["DateTimeViewModel (UI-Takt)"]
    MA --> SMT["SmartMirrorTheme (DARK / LIGHT / E_INK)"]
    SMT --> SM["SmartMirror (3x3 Zonen-Grid + LocalWidgetStyle)"]
    SM --> W1["Weather (Skalierung + Vorschau-Anzahl)"]
    SM --> W2["DateAndTime (Skalierung + Ausrichtung)"]
    SM --> W3["VgnDepartures (Skalierung + Relativzeit-Logik)"]
    SM --> W4["News (Dynamische Höhe + Sichtbare Anzahl + Scroll-Modus)"]
    SVM <--> CD["ConfigDialog (Adaptives Theme + Tab Darstellung)"]
```

---

## 2. Erweiterung des Datenmodells & der Persistenz

Neue Typen und Felder in [MirrorSettings.kt](../../app/src/main/java/de/jendit/smartmirror/data/settings/MirrorSettings.kt) und [SettingsRepository.kt](../../app/src/main/java/de/jendit/smartmirror/data/settings/SettingsRepository.kt):

| Bereich | Neue Typen / Felder | Default (Ist-Zustand) |
| :--- | :--- | :--- |
| **Farbschema** | `MirrorThemeMode` (`DARK`, `LIGHT`, `E_INK`) | `MirrorThemeMode.DARK` (`#000000`) |
| **Ausrichtung** | `ScreenOrientationMode` (`SYSTEM`, `PORTRAIT`, `LANDSCAPE`, `REVERSE_PORTRAIT`, `REVERSE_LANDSCAPE`) | `ScreenOrientationMode.SYSTEM` |
| **3×3 Zonen-Layout** | `WidgetZone` (`TOP_START` .. `BOTTOM_END`) + `Order` je Modul | `Weather = TOP_START (0)`, `Clock = TOP_END (0)`, `VGN = TOP_END (1)`, `News = BOTTOM_START (0)` |
| **Schrift- & Icon-Skalierung** | `globalFontScale: Float` (`0.75f..1.50f`), `WidgetSizeScale` (`SMALL`, `NORMAL`, `LARGE`) pro Modul | `1.0f` global, alle Module `NORMAL` |
| **Kompaktheit / Anzahl** | `weatherForecastCount: Int` (`1..5`), `newsVisibleCount: Int` (`1..5`) | Je `5` |
| **Refresh & E-Ink** | `RefreshProfile` (`LIVE`, `E_INK`, `CUSTOM`), `uiRefreshSeconds`, `newsRotationSeconds`, `enableAnimations`, `vgnRefreshMinutes`, `weatherRefreshMinutes`, `newsRefreshMinutes` | `LIVE` (`15s` UI, `60s` News-Scroll, Animationen an, `1m` VGN, `60m` Wetter/News) |

---

## 3. Themes: Dark, Light & E-Ink-Kontrastmodus

- **`DARK` (Spiegel-Standard):** Reines Schwarz (`#000000`), weiße Schrift (`#FFFFFF`), originale Wetter-Icons & Temperaturfarben, Alpha-Verlauf (`1.0f..0.40f`), Dialog in `#1E1E24`.
- **`LIGHT` (Helles Dashboard):** Weißer Hintergrund (`#FFFFFF`), dunkle Schrift (`#111827`), kontraststarke Temperaturfarben, `ColorMatrix`-Filter für Wetter-Vektoren (transformiert `#F1F2F2`-Wolken in dunkles Schiefergrau `#334155` bei Erhalt von Amber-Sonne und Regen-Blau), heller Dialog (`#F2F4F8`).
- **`E_INK` (Monochromer Hochkontrast):** Reines Schwarz auf Weiß (`#000000` auf `#FFFFFF`), `useAlphaFade = false` (kein Graustufen-Dithering), schwarzes Icon-Tinting, klare schwarze Rahmen im `ConfigDialog`.

---

## 4. 3×3-Zonen-Grid, Skalierung & Refresh-Logik

- **3×3-Grid in [SmartMirror.kt](../../app/src/main/java/de/jendit/smartmirror/ui/composables/SmartMirror.kt):**
  - Aktive Zeilen (`TOP`, `MIDDLE`, `BOTTOM`) verteilen sich flexibel über die Bildschirmhöhe; leere Zeilen kollabieren.
  - Automatische Volle-Breite-Regel: Ist ein breitenfähiges Widget wie `News` allein in seiner Zeile (Standard `BOTTOM_START`), nutzt es `fillMaxWidth()`. Liegen Nachbar-Widgets in derselben Zeile, teilen sich die aktiven Spalten den Platz überlappungsfrei.
  - Automatische horizontale Ausrichtung (`Start`, `Center`, `End`) je nach Spalte.
- **Dynamische Skalierung:** Alle Texte, Icons und die `News`-Containerhöhe skalieren proportional mit `globalFontScale * widgetSizeScale.factor`.
- **Ruhiger E-Ink-Betrieb:** Gemeinsamer `uiTickMillis` aus `DateTimeViewModel`; bei `uiRefreshSeconds > 60` entfällt in `VgnDepartures` automatisch die veraltende Relativangabe `"(X min)"`, und `News` nutzt bei deaktivierten Animationen `scrollToItem` statt `animateScrollToItem`.
- **Kompakt-Display- & Cutout-Sicherheit im `ConfigDialog`:** Vollbild-Abdeckung via `LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS`, `WindowInsets.safeDrawing`-Abstände gegen Kamera-Cutouts/abgerundete Ecken sowie kompaktes Chrome für schmale (`< 500 dp`) und niedrige (`< 480 dp`) Displays.
- **Eigenständiges 3D-App-Icon:** Adaptive Launcher-Ressourcen (`ic_launcher_background.xml`, Lossless-WebP-Vordergründe für alle Dichten sowie `ic_launcher_monochrome.xml` für Material-You-Designsymbole).
