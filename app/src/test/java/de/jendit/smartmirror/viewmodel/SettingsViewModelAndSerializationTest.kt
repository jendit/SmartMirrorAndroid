package de.jendit.smartmirror.viewmodel

import androidx.datastore.preferences.core.mutablePreferencesOf
import de.jendit.smartmirror.data.settings.AppLanguage
import de.jendit.smartmirror.data.settings.DirectionFilter
import de.jendit.smartmirror.data.settings.GoogleNewsEdition
import de.jendit.smartmirror.data.settings.InMemorySettingsRepository
import de.jendit.smartmirror.data.settings.MirrorModuleId
import de.jendit.smartmirror.data.settings.MirrorPreferenceKeys
import de.jendit.smartmirror.data.settings.MirrorSettings
import de.jendit.smartmirror.data.settings.MirrorThemeMode
import de.jendit.smartmirror.data.settings.NewsSourceMode
import de.jendit.smartmirror.data.settings.RefreshProfile
import de.jendit.smartmirror.data.settings.ScreenOrientationMode
import de.jendit.smartmirror.data.settings.TemperatureUnit
import de.jendit.smartmirror.data.settings.TimeFormatMode
import de.jendit.smartmirror.data.settings.TransitProvider
import de.jendit.smartmirror.data.settings.WeatherForecastInterval
import de.jendit.smartmirror.data.settings.WidgetSizeScale
import de.jendit.smartmirror.data.settings.WidgetZone
import de.jendit.smartmirror.data.settings.toMirrorSettings
import de.jendit.smartmirror.data.settings.writeMirrorSettings
import de.jendit.smartmirror.data.vgn.Abfahrt
import de.jendit.smartmirror.data.vgn.TransitousRepository
import de.jendit.smartmirror.data.vgn.TransitousStop
import de.jendit.smartmirror.data.vgn.VgnData
import de.jendit.smartmirror.data.vgn.VgnRepository
import de.jendit.smartmirror.data.vgn.VgnStop
import de.jendit.smartmirror.data.weather.GeocodingItem
import de.jendit.smartmirror.data.weather.WeatherRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelAndSerializationTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `MirrorSettings round-trips cleanly through DataStore Preferences including localization, providers, layout and refresh`() {
        val original = MirrorSettings(
            isConfigured = true,
            showClock = true,
            showWeather = true,
            showVgn = true,
            showNews = true,
            appLanguage = AppLanguage.EN,
            temperatureUnit = TemperatureUnit.FAHRENHEIT,
            timeFormatMode = TimeFormatMode.HOUR_12,
            weatherCityName = "München, Bayern, DE",
            weatherLat = 48.1371,
            weatherLon = 11.5754,
            weatherForecastCount = 3,
            weatherForecastInterval = WeatherForecastInterval.HOURLY,
            transitProvider = TransitProvider.TRANSITOUS,
            transitStopId = "de-DELFI_de:09162:2",
            transitStopName = "München Hbf",
            transitSelectedLines = setOf("S1", "U2"),
            transitSelectedHeadsigns = setOf("Flughafen", "Feldmoching"),
            vgnStopId = 510,
            vgnStopName = "Hauptbahnhof",
            vgnSelectedLines = setOf("U1", "U2"),
            vgnDirectionFilter = DirectionFilter.DIRECTION_1,
            vgnDirection1Fallback = "Röthenbach",
            vgnDirection2Fallback = "Flughafen",
            vgnShowStopHeader = true,
            newsSource = NewsSourceMode.GOOGLE_NEWS_RSS,
            newsRegions = setOf(2, 7),
            newsRessorts = setOf("inland", "wissen"),
            googleNewsEdition = GoogleNewsEdition.US_EN,
            googleNewsTopics = setOf("WORLD", "TECHNOLOGY"),
            newsVisibleCount = 2,
            themeMode = MirrorThemeMode.E_INK,
            screenOrientation = ScreenOrientationMode.LANDSCAPE,
            customPaddingTopDp = 12,
            customPaddingBottomDp = 24,
            customPaddingStartDp = 8,
            customPaddingEndDp = 16,
            weatherZone = WidgetZone.TOP_START,
            weatherOrder = 0,
            clockZone = WidgetZone.TOP_CENTER,
            clockOrder = 0,
            vgnZone = WidgetZone.TOP_END,
            vgnOrder = 0,
            newsZone = WidgetZone.BOTTOM_CENTER,
            newsOrder = 0,
            globalFontScale = 1.25f,
            weatherSizeScale = WidgetSizeScale.SMALL,
            clockSizeScale = WidgetSizeScale.LARGE,
            vgnSizeScale = WidgetSizeScale.NORMAL,
            newsSizeScale = WidgetSizeScale.LARGE,
            refreshProfile = RefreshProfile.CUSTOM,
            uiRefreshSeconds = 300,
            newsRotationSeconds = 120,
            enableAnimations = false,
            vgnRefreshMinutes = 5,
            weatherRefreshMinutes = 120,
            newsRefreshMinutes = 30
        )

        val prefs = mutablePreferencesOf()
        prefs.writeMirrorSettings(original)
        val restored = prefs.toMirrorSettings()

        assertEquals(original, restored)
    }

    @Test
    fun `legacy DataStore preferences without new keys fall back to defaults and migrate legacy VGN stop to VGN provider`() {
        val legacyPrefsWithoutStop = mutablePreferencesOf(
            MirrorPreferenceKeys.IS_CONFIGURED to true,
            MirrorPreferenceKeys.SHOW_CLOCK to true,
            MirrorPreferenceKeys.SHOW_WEATHER to true,
            MirrorPreferenceKeys.SHOW_VGN to true,
            MirrorPreferenceKeys.SHOW_NEWS to true,
            MirrorPreferenceKeys.WEATHER_CITY_NAME to "Nürnberg"
        )

        val restored = legacyPrefsWithoutStop.toMirrorSettings()

        assertEquals(MirrorThemeMode.DARK, restored.themeMode)
        assertEquals(ScreenOrientationMode.SYSTEM, restored.screenOrientation)
        assertEquals(WidgetZone.TOP_START, restored.weatherZone)
        assertEquals(WidgetZone.TOP_END, restored.clockZone)
        assertEquals(0, restored.clockOrder)
        assertEquals(WidgetZone.TOP_END, restored.vgnZone)
        assertEquals(1, restored.vgnOrder)
        assertEquals(WidgetZone.BOTTOM_START, restored.newsZone)
        assertEquals(1.0f, restored.globalFontScale, 0.001f)
        assertEquals(5, restored.weatherForecastCount)
        assertEquals(5, restored.newsVisibleCount)
        assertEquals(RefreshProfile.LIVE, restored.refreshProfile)
        assertEquals(15, restored.uiRefreshSeconds)
        assertEquals(60, restored.newsRotationSeconds)
        assertTrue(restored.enableAnimations)
        assertTrue(restored.showRelativeTransitTime)
        assertEquals(TransitProvider.TRANSITOUS, restored.transitProvider)

        // Legacy setup with an existing VGN stop ID must auto-migrate to TransitProvider.VGN
        val legacyVgnPrefs = mutablePreferencesOf(
            MirrorPreferenceKeys.IS_CONFIGURED to true,
            MirrorPreferenceKeys.SHOW_VGN to true,
            MirrorPreferenceKeys.VGN_STOP_ID to 510,
            MirrorPreferenceKeys.VGN_STOP_NAME to "Hauptbahnhof"
        )
        assertEquals(TransitProvider.VGN, legacyVgnPrefs.toMirrorSettings().transitProvider)
    }

    @Test
    fun `refresh profiles, zone reordering and layout reset work deterministically in SettingsViewModel`() = runTest(testDispatcher) {
        val settingsRepo = InMemorySettingsRepository(MirrorSettings(isConfigured = true))
        val vm = SettingsViewModel(
            settingsRepository = settingsRepo,
            weatherRepository = object : WeatherRepository() {},
            vgnRepository = object : VgnRepository() {}
        )
        runCurrent()
        vm.openDialog()

        vm.selectRefreshProfile(RefreshProfile.E_INK)
        assertEquals(RefreshProfile.E_INK, vm.draftSettings.value.refreshProfile)
        assertEquals(300, vm.draftSettings.value.uiRefreshSeconds)
        assertFalse(vm.draftSettings.value.enableAnimations)
        assertFalse(vm.draftSettings.value.showRelativeTransitTime)

        vm.updateRefreshParameter { it.copy(vgnRefreshMinutes = 10) }
        assertEquals(RefreshProfile.CUSTOM, vm.draftSettings.value.refreshProfile)
        assertEquals(10, vm.draftSettings.value.vgnRefreshMinutes)

        assertEquals(0, vm.draftSettings.value.clockOrder)
        assertEquals(1, vm.draftSettings.value.vgnOrder)
        vm.moveModuleOrderInZone(MirrorModuleId.VGN, -1)
        assertEquals(0, vm.draftSettings.value.vgnOrder)
        assertEquals(1, vm.draftSettings.value.clockOrder)

        vm.setModuleZone(MirrorModuleId.WEATHER, WidgetZone.MIDDLE_CENTER)
        assertEquals(WidgetZone.MIDDLE_CENTER, vm.draftSettings.value.weatherZone)

        vm.resetLayoutToDefaults()
        assertEquals(WidgetZone.TOP_START, vm.draftSettings.value.weatherZone)
        assertEquals(WidgetZone.TOP_END, vm.draftSettings.value.clockZone)
        assertEquals(0, vm.draftSettings.value.clockOrder)
        assertEquals(WidgetZone.TOP_END, vm.draftSettings.value.vgnZone)
        assertEquals(1, vm.draftSettings.value.vgnOrder)
        assertEquals(WidgetZone.BOTTOM_START, vm.draftSettings.value.newsZone)
    }

    @Test
    fun `first unconfigured launch opens ConfigDialog automatically and saveAndClose persists settings`() = runTest(testDispatcher) {
        val settingsRepo = InMemorySettingsRepository(MirrorSettings(isConfigured = false))
        val fakeWeatherRepo = object : WeatherRepository() {
            override suspend fun searchLocations(query: String, language: String): List<GeocodingItem> {
                return listOf(
                    GeocodingItem(
                        name = "Berlin",
                        lat = 52.52,
                        lon = 13.405,
                        country = "DE",
                        state = "Berlin"
                    )
                )
            }
        }
        val fakeVgnRepo = object : VgnRepository() {
            override suspend fun searchStops(query: String): List<VgnStop> {
                return listOf(VgnStop("Plärrer", "PL", 704, "UBahn,Tram,Bus"))
            }

            override suspend fun getVgnData(stopId: Int, timespanMinutes: Int): VgnData {
                return VgnData(
                    stopName = "Plärrer",
                    departures = listOf(
                        Abfahrt(
                            Linienname = "U2",
                            Richtung = "Richtung1",
                            Richtungstext = "Flughafen",
                            AbfahrtszeitSoll = "2026-10-31T17:00:00+01:00",
                            AbfahrtszeitIst = "2026-10-31T17:00:00+01:00",
                            Produkt = "UBahn"
                        ),
                        Abfahrt(
                            Linienname = "U2",
                            Richtung = "Richtung2",
                            Richtungstext = "Röthenbach",
                            AbfahrtszeitSoll = "2026-10-31T17:02:00+01:00",
                            AbfahrtszeitIst = "2026-10-31T17:02:00+01:00",
                            Produkt = "UBahn"
                        )
                    )
                )
            }
        }
        val fakeTransitousRepo = object : TransitousRepository() {
            override suspend fun searchStops(query: String): List<TransitousStop> {
                return listOf(TransitousStop("de-DELFI_1", "Berlin Hbf", "Berlin, DE"))
            }

            override suspend fun getDepartures(stopId: String, count: Int): VgnData {
                return VgnData(
                    stopName = "Berlin Hbf",
                    departures = listOf(
                        Abfahrt("S5", "", "Westkreuz", "Westkreuz", "2026-11-15T10:00:00Z", "2026-11-15T10:00:00Z", "SBahn"),
                        Abfahrt("S5", "", "Strausberg", "Strausberg", "2026-11-15T10:05:00Z", "2026-11-15T10:05:00Z", "SBahn")
                    )
                )
            }
        }

        val vm = SettingsViewModel(settingsRepo, fakeWeatherRepo, fakeVgnRepo, fakeTransitousRepo)
        runCurrent()

        assertTrue(vm.isDialogOpen.value)

        vm.onInactivityTimeout()
        assertTrue(vm.isDialogOpen.value)

        // Open-Meteo location search requires no API key
        vm.onWeatherSearchQueryChange("Berlin")
        vm.searchWeatherLocations()
        runCurrent()
        assertEquals(1, vm.weatherSearchResults.value.size)
        vm.selectWeatherLocation(vm.weatherSearchResults.value.first())

        // Transitous search & headsign discovery
        vm.onVgnSearchQueryChange("Berlin Hbf")
        vm.searchVgnStops()
        runCurrent()
        assertEquals(1, vm.transitousStopResults.value.size)
        vm.selectTransitousStop(vm.transitousStopResults.value.first())
        runCurrent()
        assertEquals(listOf(VgnLineOption("S5", "SBahn")), vm.availableLinesAtStop.value)
        assertTrue(vm.availableHeadsignsAtStop.value.containsAll(listOf("Westkreuz", "Strausberg")))

        // Switch to VGN and pick stop
        vm.selectTransitProvider(TransitProvider.VGN)
        vm.onVgnSearchQueryChange("Plärrer")
        vm.searchVgnStops()
        runCurrent()
        vm.selectVgnStop(vm.vgnStopResults.value.first())
        runCurrent()

        assertEquals(listOf(VgnLineOption("U2", "UBahn")), vm.availableLinesAtStop.value)
        assertEquals("Flughafen", vm.draftSettings.value.vgnDirection1Fallback)
        assertEquals("Röthenbach", vm.draftSettings.value.vgnDirection2Fallback)

        vm.saveAndClose()
        runCurrent()

        assertFalse(vm.isDialogOpen.value)
        assertTrue(settingsRepo.state.value.isConfigured)
        assertEquals("Berlin, Berlin, DE", settingsRepo.state.value.weatherCityName)
        assertEquals(704, settingsRepo.state.value.vgnStopId)

        vm.openDialog()
        assertTrue(vm.isDialogOpen.value)
        vm.onInactivityTimeout()
        assertFalse(vm.isDialogOpen.value)
    }

    @Test
    fun `defaultForCurrentBuild prefills weather in debug builds and stays blank in release builds`() {
        val debugDefaults = MirrorSettings.defaultForCurrentBuild(isDebug = true)
        assertEquals("Nürnberg, Bayern, DE", debugDefaults.weatherCityName)
        assertEquals(49.4521, debugDefaults.weatherLat ?: 0.0, 0.0001)
        assertEquals(11.0767, debugDefaults.weatherLon ?: 0.0, 0.0001)

        val releaseDefaults = MirrorSettings.defaultForCurrentBuild(isDebug = false)
        assertEquals("", releaseDefaults.weatherCityName)
        assertEquals(null, releaseDefaults.weatherLat)
        assertEquals(null, releaseDefaults.weatherLon)
    }
}
