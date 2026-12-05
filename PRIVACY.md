# Privacy Policy / Datenschutzerklärung

**App:** Smart Mirror (`de.jendit.smartmirror`)  
**Last updated:** 2026-11-29

---

## English

### 1. Overview
**Smart Mirror** is a free, ad-free, open-source Android dashboard application. We respect your privacy: the app does **not** require an account, does **not** include advertisements, and does **not** collect, track, or transmit personal analytics or telemetry data.

### 2. Local Data Storage
All configuration settings you choose inside the app — such as enabled modules, display language, theme, layout zones, selected weather city/coordinates, transit stop, and news preferences — are stored **exclusively locally** on your device using Android Jetpack DataStore. No settings are uploaded to any developer-operated server.

### 3. Third-Party Network Requests
To display live information on your mirror or dashboard, the app contacts only the public data providers for the modules you have enabled:

- **Weather (Open-Meteo – `api.open-meteo.com`, `geocoding-api.open-meteo.com`):** Receives the city search query or latitude/longitude of the location you configured in settings.
- **Public Transit – Worldwide (Transitous – `api.transitous.org`):** Receives the stop search query or stop identifier you selected.
- **Public Transit – Nuremberg/Franconia (VAG/VGN – `start.vag.de`):** Receives the VGN stop query or stop ID you selected.
- **News (ARD Tagesschau – `tagesschau.de` / Google News RSS – `news.google.com`):** Receives the news edition, region, or topic filters you configured.

As with any internet request, your device's IP address is technically transmitted to those providers to deliver the response. The app does **not** access GPS/device location permissions — all locations are entered manually by you.

### 4. Permissions
- `INTERNET`: Required to fetch weather, transit, and news data.
- `RECEIVE_BOOT_COMPLETED`: Optional autostart on dedicated smart mirror devices after reboot.

### 5. Contact
If you have questions about this privacy policy or the app, please contact the developer at **dev@jendit.de** or open an issue in the public GitHub repository (`https://github.com/jendit/SmartMirrorAndroid`).

---

## Deutsch

### 1. Überblick
**Smart Mirror** ist eine kostenlose, werbefreie Open-Source-Android-App. Die App benötigt **kein Benutzerkonto**, enthält **keine Werbung** und erhebt **keinerlei Tracking-, Analyse- oder Telemetriedaten**.

### 2. Lokale Datenspeicherung
Sämtliche von dir vorgenommenen Einstellungen (aktivierte Module, Sprache, Theme, Layout-Zonen, manuell gewählter Wetter-Ort, ÖPNV-Haltestelle, Nachrichtenquellen) werden **ausschließlich lokal** auf deinem Gerät mittels Android Jetpack DataStore gespeichert. Es werden keine Daten an Server des Entwicklers übertragen.

### 3. Abrufe externer Datenquellen
Zur Anzeige aktueller Inhalte ruft die App ausschließlich die öffentlichen Schnittstellen der von dir aktivierten Module ab:

- **Wetter (Open-Meteo – `api.open-meteo.com`, `geocoding-api.open-meteo.com`):** Überträgt die manuell eingegebene Ortssuche bzw. die gewählten Koordinaten.
- **ÖPNV weltweit (Transitous – `api.transitous.org`):** Überträgt die gesuchte oder gewählte Haltestelle.
- **ÖPNV Großraum Nürnberg (VAG/VGN – `start.vag.de`):** Überträgt die gesuchte oder gewählte VGN-Haltestellen-ID.
- **Nachrichten (ARD Tagesschau – `tagesschau.de` / Google News RSS – `news.google.com`):** Überträgt die gewählten Regionen, Ressorts bzw. Themen.

Wie bei jeder Internetverbindung wird dabei technisch bedingt deine IP-Adresse an den jeweiligen Anbieter übermittelt. Die App verwendet **keine GPS-/Standortberechtigung** — alle Orte werden manuell ausgewählt.

### 4. Berechtigungen
- `INTERNET`: Zum Abruf von Wetter-, ÖPNV- und Nachrichtendaten.
- `RECEIVE_BOOT_COMPLETED`: Optionaler Autostart auf dedizierten Smart-Mirror-Geräten nach einem Neustart.

### 5. Kontakt
Bei Fragen zum Datenschutz oder zur App wende dich bitte per E-Mail an **dev@jendit.de** oder erstelle ein Issue im öffentlichen GitHub-Repository (`https://github.com/jendit/SmartMirrorAndroid`).
