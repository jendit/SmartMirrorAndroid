package de.jendit.smartmirror.ui.composables

import androidx.compose.ui.graphics.Color
import de.jendit.smartmirror.R
import de.jendit.smartmirror.data.settings.MirrorModuleId
import de.jendit.smartmirror.data.settings.MirrorSettings
import de.jendit.smartmirror.data.settings.MirrorThemeMode
import de.jendit.smartmirror.data.settings.WidgetZone
import de.jendit.smartmirror.data.settings.ZoneColumn
import de.jendit.smartmirror.data.settings.ZoneRow
import de.jendit.smartmirror.data.vgn.Abfahrt
import de.jendit.smartmirror.ui.theme.visualsForThemeMode
import de.jendit.smartmirror.utils.mapWeatherIcon
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZonedDateTime

class VgnAndWeatherHelpersTest {

    @Test
    fun `extractShortIncidentInfo extracts prefix before colon for matching line`() {
        val incidents = listOf(
            "Gleisarbeiten Plärrer: Linie U2 fährt mit Verspätung.",
            "Wartungsarbeiten Hauptbahnhof: Auf Linie U1 Richtung Fürth Hardhöhe Verzögerungen möglich."
        )

        val result = extractShortIncidentInfo(incidents, "U1")
        assertEquals("Wartungsarbeiten Hauptbahnhof", result)
    }

    @Test
    fun `extractShortIncidentInfo supports multiple selected lines and all-lines mode`() {
        val incidents = listOf(
            "Gleisarbeiten Plärrer: Linie U2 fährt mit Verspätung."
        )

        assertNull(extractShortIncidentInfo(incidents, setOf("U1", "U3")))
        assertEquals("Gleisarbeiten Plärrer", extractShortIncidentInfo(incidents, setOf("U2", "U1")))
        assertEquals("Gleisarbeiten Plärrer", extractShortIncidentInfo(incidents, emptySet()))
    }

    @Test
    fun `extractShortIncidentInfo returns null when line is not mentioned`() {
        val incidents = listOf(
            "Gleisarbeiten Plärrer: Linie U2 fährt mit Verspätung."
        )

        assertNull(extractShortIncidentInfo(incidents, "U1"))
    }

    @Test
    fun `resolveTransitIcon chooses matching icon for Bus, Tram, UBahn, SBahn and mixed stops`() {
        fun dep(product: String) = Abfahrt(
            Linienname = "1",
            Richtung = "Richtung1",
            Richtungstext = "Ziel",
            AbfahrtszeitSoll = "2026-10-18T16:00:00+02:00",
            AbfahrtszeitIst = "2026-10-18T16:00:00+02:00",
            Produkt = product
        )

        val (busRes, busFlip) = resolveTransitIcon(listOf(dep("Bus")))
        assertEquals(R.drawable.bus1, busRes)
        assertTrue(busFlip)

        val (tramRes, tramFlip) = resolveTransitIcon(listOf(dep("Tram")))
        assertEquals(R.drawable.ic_tram, tramRes)
        assertFalse(tramFlip)

        val (subwayRes, _) = resolveTransitIcon(listOf(dep("UBahn")))
        assertEquals(R.drawable.ic_subway, subwayRes)

        val (trainRes, _) = resolveTransitIcon(listOf(dep("SBahn")))
        assertEquals(R.drawable.ic_train, trainRes)

        val (mixedRes, _) = resolveTransitIcon(listOf(dep("Bus"), dep("UBahn")))
        assertEquals(R.drawable.ic_transit, mixedRes)
    }

    @Test
    fun `formatStopHeaderLabel combines stop name and selected lines cleanly`() {
        assertEquals("Hauptbahnhof · Linie U1", formatStopHeaderLabel("Hauptbahnhof", setOf("U1")))
        assertEquals("Plärrer · 4, U2", formatStopHeaderLabel("Plärrer", setOf("U2", "4")))
        assertEquals("Hauptbahnhof", formatStopHeaderLabel("Hauptbahnhof", emptySet()))
    }

    @Test
    fun `formatDirectionHeader adds Richtung prefix only when missing`() {
        assertEquals("Richtung Hauptbahnhof", formatDirectionHeader("Hauptbahnhof"))
        assertEquals("Richtung Fürth Hardhöhe", formatDirectionHeader("Richtung Fürth Hardhöhe"))
    }

    @Test
    fun `formatDepartureTime formats ISO offset timestamp to HH_mm`() {
        assertEquals("16:18", formatDepartureTime("2026-10-18T16:18:32+02:00"))
    }

    @Test
    fun `formatDepartureRowText omits relative minutes when showRelativeTime is false`() {
        assertEquals(
            "U1 · 16:37 (5 min)",
            formatDepartureRowText("U1 · ", "16:37", "5 min", showRelativeTime = true)
        )
        assertEquals(
            "U1 · 16:37",
            formatDepartureRowText("U1 · ", "16:37", "5 min", showRelativeTime = false)
        )
    }

    @Test
    fun `computeRowCells expands News to full row width only when neighbor columns in same row are empty`() {
        // Default layout: News alone in BOTTOM_START -> expands full width
        val defaultSettings = MirrorSettings(
            showWeather = true,
            showClock = true,
            showVgn = true,
            showNews = true
        )
        val defaultZoneMap = buildActiveZoneMap(defaultSettings)
        val defaultBottom = computeRowCells(ZoneRow.BOTTOM, defaultZoneMap)
        assertEquals(1, defaultBottom.size)
        assertEquals(ZoneColumn.START, defaultBottom.first().column)
        assertTrue(defaultBottom.first().expandFullRowWidth)

        // Landscape layout: News in BOTTOM_START + VGN in BOTTOM_END -> News does NOT force full row width
        val sharedBottomSettings = defaultSettings.copy(vgnZone = WidgetZone.BOTTOM_END)
        val sharedBottom = computeRowCells(ZoneRow.BOTTOM, buildActiveZoneMap(sharedBottomSettings))
        assertEquals(2, sharedBottom.size)
        assertFalse(sharedBottom.first { it.column == ZoneColumn.START }.expandFullRowWidth)
    }

    @Test
    fun `visualsForThemeMode disables alpha fade and enforces pure black in E_INK mode`() {
        val eInkVisuals = visualsForThemeMode(MirrorThemeMode.E_INK)
        assertFalse(eInkVisuals.useAlphaFade)
        assertEquals(1.0f, eInkVisuals.effectiveAlpha(0.40f), 0.001f)
        assertEquals(Color.Black, eInkVisuals.temperatureColor(29.0))
        assertEquals(Color.Black, eInkVisuals.temperatureColor(-4.0))

        val darkVisuals = visualsForThemeMode(MirrorThemeMode.DARK)
        assertTrue(darkVisuals.useAlphaFade)
        assertEquals(0.40f, darkVisuals.effectiveAlpha(0.40f), 0.001f)
    }

    @Test
    fun `calculateTimeDifference returns departed, now, minutes or hours`() {
        val baseTime = ZonedDateTime.parse("2026-10-18T16:00:00+02:00").toInstant().toEpochMilli()

        assertEquals("departed", calculateTimeDifference("2026-10-18T15:59:00+02:00", baseTime))
        assertEquals("now", calculateTimeDifference("2026-10-18T16:00:30+02:00", baseTime))
        assertEquals("15 min", calculateTimeDifference("2026-10-18T16:15:00+02:00", baseTime))
        assertEquals("1 h 20 min", calculateTimeDifference("2026-10-18T17:20:00+02:00", baseTime))
    }

    @Test
    fun `mapWeatherIcon maps OpenWeatherMap codes to expected drawable resources`() {
        assertEquals(R.drawable.day_clear, mapWeatherIcon("01d"))
        assertEquals(R.drawable.night_clear, mapWeatherIcon("01n"))
        assertEquals(R.drawable.day_partial_cloud, mapWeatherIcon("02d"))
        assertEquals(R.drawable.night_partial_cloud, mapWeatherIcon("02n"))
        assertEquals(R.drawable.cloudy, mapWeatherIcon("03d"))
        assertEquals(R.drawable.overcast, mapWeatherIcon("04d"))
        assertEquals(R.drawable.day_rain, mapWeatherIcon("10d"))
        assertEquals(R.drawable.night_rain, mapWeatherIcon("10n"))
        assertEquals(R.drawable.day_rain_thunder, mapWeatherIcon("11d"))
        assertEquals(R.drawable.night_rain_thunder, mapWeatherIcon("11n"))
        assertEquals(R.drawable.day_snow, mapWeatherIcon("13d"))
        assertEquals(R.drawable.night_snow, mapWeatherIcon("13n"))
        assertEquals(R.drawable.day_sleet, mapWeatherIcon("14d"))
        assertEquals(R.drawable.night_sleet, mapWeatherIcon("14n"))
        assertEquals(R.drawable.fog, mapWeatherIcon("50d"))
        assertEquals(R.drawable.tornado, mapWeatherIcon("unknown"))
    }
}
