package de.jendit.smartmirror.ui.composables

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import android.content.Context
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import de.jendit.smartmirror.BuildConfig
import de.jendit.smartmirror.R
import de.jendit.smartmirror.data.news.NewsItem
import de.jendit.smartmirror.data.settings.AppLanguage
import de.jendit.smartmirror.data.settings.InMemorySettingsRepository
import de.jendit.smartmirror.data.settings.MirrorSettings
import de.jendit.smartmirror.data.settings.MirrorThemeMode
import de.jendit.smartmirror.data.settings.NewsSourceMode
import de.jendit.smartmirror.data.settings.RefreshProfile
import de.jendit.smartmirror.data.settings.TemperatureUnit
import de.jendit.smartmirror.data.settings.TimeFormatMode
import de.jendit.smartmirror.data.settings.TransitProvider
import de.jendit.smartmirror.data.settings.WidgetZone
import de.jendit.smartmirror.data.time.TimeProvider
import de.jendit.smartmirror.data.vgn.VgnData
import de.jendit.smartmirror.data.vgn.VgnRepository
import de.jendit.smartmirror.data.weather.WeatherRepository
import de.jendit.smartmirror.ui.composables.settings.CONFIG_DIALOG_TIMEOUT_MS
import de.jendit.smartmirror.ui.composables.settings.ConfigDialogContent
import de.jendit.smartmirror.ui.theme.SmartMirrorTheme
import de.jendit.smartmirror.viewmodel.DateTimeViewModel
import de.jendit.smartmirror.viewmodel.NewsViewModel
import de.jendit.smartmirror.viewmodel.SettingsViewModel
import de.jendit.smartmirror.viewmodel.VgnViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@RunWith(AndroidJUnit4::class)
class SmartMirrorComposeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val mockTimeProvider = object : TimeProvider {
        override fun getCurrentDateTime(): LocalDateTime = LocalDateTime.of(2026, 10, 31, 16, 45)
        override fun getCurrentDateTimeFormatted(pattern: String): String {
            return getCurrentDateTime().format(DateTimeFormatter.ofPattern(pattern, Locale.GERMAN))
        }
    }

    @Test
    fun smartMirrorPreview_displaysAllMainSections() {
        composeTestRule.setContent {
            SmartMirrorPreview()
        }

        // Weather section (from MockWeatherViewModel / defaultMockWeatherItems)
        composeTestRule.onNodeWithText("28°C").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sonnig & heiß").assertIsDisplayed()

        // VGN Departures section (from MockVgnViewModel)
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        composeTestRule.onNodeWithText(ctx.getString(R.string.transit_direction_prefix, "Fürth Hardhöhe")).assertIsDisplayed()
        composeTestRule.onNodeWithText(ctx.getString(R.string.transit_direction_prefix, "Langwasser Süd")).assertIsDisplayed()
        composeTestRule.onNodeWithText("Wartungsarbeiten Hauptbahnhof").assertIsDisplayed()

        // News section (from MockNewsViewModel)
        composeTestRule.onNodeWithText("News:").assertIsDisplayed()
        composeTestRule.onNodeWithText("Breaking News 1").assertIsDisplayed()
    }

    @Test
    fun weatherPreview_displaysFiveForecastItems() {
        composeTestRule.setContent {
            WeatherPreview()
        }

        composeTestRule.onNodeWithText("28°C").assertIsDisplayed()
        composeTestRule.onNodeWithText("21°C").assertIsDisplayed()
        composeTestRule.onNodeWithText("14°C").assertIsDisplayed()
        composeTestRule.onNodeWithText("5°C").assertIsDisplayed()
        composeTestRule.onNodeWithText("-3°C").assertIsDisplayed()
    }

    @Test
    fun weatherContent_whenEmpty_displaysFallbackMessage() {
        composeTestRule.setContent {
            SmartMirrorTheme(darkTheme = true) {
                WeatherContent(weatherItems = emptyList())
            }
        }

        val noWeatherText = ApplicationProvider.getApplicationContext<Context>()
            .getString(R.string.weather_no_data)
        composeTestRule.onNodeWithText(noWeatherText).assertIsDisplayed()
    }

    @Test
    fun vgnDeparturesEmptyPreview_displaysEmptyMessageForBothDirections() {
        val emptyViewModel = object : VgnViewModel(object : VgnRepository() {
            override suspend fun getVgnData(stopId: Int, timespanMinutes: Int) = VgnData()
        }) {
            override fun startPeriodicUpdates() {}
        }

        composeTestRule.setContent {
            SmartMirrorTheme(darkTheme = true) {
                VgnDepartures(viewModel = emptyViewModel)
            }
        }

        val ctx = ApplicationProvider.getApplicationContext<Context>()
        composeTestRule.onNodeWithText(ctx.getString(R.string.transit_direction_prefix, "Fürth Hardhöhe")).assertIsDisplayed()
        composeTestRule.onNodeWithText(ctx.getString(R.string.transit_direction_prefix, "Langwasser Süd")).assertIsDisplayed()
    }

    @Test
    fun news_autoScrollsBeyondInitialListWithoutJumpingToStart() {
        composeTestRule.mainClock.autoAdvance = false

        val twoItemNewsViewModel = object : NewsViewModel(MockNewsRepository()) {
            override val news = MutableStateFlow(
                listOf(
                    NewsItem("First Headline", "Sentence 1", "2026-10-24T08:00:00Z", "https://example.com/1"),
                    NewsItem("Second Headline", "Sentence 2", "2026-10-24T08:05:00Z", "https://example.com/2")
                )
            )
            override fun observeSettings() {}
            override fun startPeriodicUpdates() {}
        }

        composeTestRule.setContent {
            SmartMirrorTheme(darkTheme = true) {
                News(viewModel = twoItemNewsViewModel)
            }
        }

        composeTestRule.mainClock.advanceTimeBy(60_000)
        composeTestRule.waitForIdle()

        composeTestRule.mainClock.advanceTimeBy(60_000)
        composeTestRule.waitForIdle()

        composeTestRule.onAllNodes(hasText("First Headline"))[0].assertIsDisplayed()
    }

    @Test
    fun longPressOnWidget_doesNotOpenConfigDialog_whileEmptyAreaOpensIt() {
        val settingsRepo = InMemorySettingsRepository(
            MirrorSettings(
                isConfigured = true,
                showClock = true,
                showWeather = true,
                showVgn = false,
                showNews = false
            )
        )
        val settingsVm = SettingsViewModel(
            settingsRepository = settingsRepo,
            weatherRepository = object : WeatherRepository() {},
            vgnRepository = object : VgnRepository() {}
        )

        composeTestRule.setContent {
            SmartMirrorTheme(darkTheme = true) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    SmartMirror(
                        dateTimeViewModel = DateTimeViewModel(mockTimeProvider),
                        newsViewModel = MockNewsViewModel(),
                        weatherViewModel = MockWeatherViewModel(),
                        vgnViewModel = MockVgnViewModel(),
                        settingsViewModel = settingsVm
                    )
                }
            }
        }

        // Long-press directly on Weather widget -> must NOT open dialog
        composeTestRule.onNodeWithTag("Widget_Weather").performTouchInput {
            longClick()
        }
        composeTestRule.onAllNodesWithTag("ConfigDialogTitle").assertCountEquals(0)

        // Long-press directly on Clock widget -> must NOT open dialog
        composeTestRule.onNodeWithTag("Widget_Clock").performTouchInput {
            longClick()
        }
        composeTestRule.onAllNodesWithTag("ConfigDialogTitle").assertCountEquals(0)

        // Long-press on empty lower-middle area -> MUST open dialog
        composeTestRule.onNodeWithTag("EmptyMirrorBackground").performTouchInput {
            longClick(Offset(width * 0.5f, height * 0.8f))
        }
        composeTestRule.onNodeWithTag("ConfigDialogTitle").assertIsDisplayed()
    }

    @Test
    fun configDialog_togglingWidgetsAndSaving_immediatelyUpdatesMirrorScreen() {
        val settingsRepo = InMemorySettingsRepository(
            MirrorSettings(
                isConfigured = true,
                showClock = true,
                showWeather = true,
                showVgn = true,
                showNews = true,
                temperatureUnit = TemperatureUnit.CELSIUS
            )
        )
        val settingsVm = SettingsViewModel(
            settingsRepository = settingsRepo,
            weatherRepository = object : WeatherRepository() {},
            vgnRepository = object : VgnRepository() {}
        )

        composeTestRule.setContent {
            SmartMirrorTheme(darkTheme = true) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    SmartMirror(
                        dateTimeViewModel = DateTimeViewModel(mockTimeProvider),
                        newsViewModel = MockNewsViewModel(),
                        weatherViewModel = MockWeatherViewModel(),
                        vgnViewModel = MockVgnViewModel(),
                        settingsViewModel = settingsVm
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("28°C").assertIsDisplayed()
        settingsVm.openDialog()
        composeTestRule.waitForIdle()

        // Toggle Weather off and click Save
        composeTestRule.onNodeWithTag("Switch_Weather").performClick()
        composeTestRule.onNodeWithTag("ConfigSaveButton").performClick()
        composeTestRule.waitForIdle()

        // Dialog is closed and Weather widget is immediately hidden
        composeTestRule.onAllNodesWithTag("ConfigDialogTitle").assertCountEquals(0)
        composeTestRule.onAllNodesWithText("28°C").assertCountEquals(0)
        composeTestRule.onNodeWithText("News:").assertIsDisplayed()
    }

    @Test
    fun movingWidgetsAcross3x3Zones_movesBoundsAndKeepsPointerShieldIntact() {
        val settingsRepo = InMemorySettingsRepository(
            MirrorSettings(
                isConfigured = true,
                showClock = true,
                showWeather = true,
                showVgn = false,
                showNews = false,
                temperatureUnit = TemperatureUnit.CELSIUS,
                weatherForecastCount = 2
            )
        )
        val settingsVm = SettingsViewModel(
            settingsRepository = settingsRepo,
            weatherRepository = object : WeatherRepository() {},
            vgnRepository = object : VgnRepository() {}
        )

        composeTestRule.setContent {
            val saved by settingsVm.savedSettings.collectAsState()
            SmartMirrorTheme(themeMode = saved.themeMode) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    SmartMirror(
                        dateTimeViewModel = DateTimeViewModel(mockTimeProvider),
                        newsViewModel = MockNewsViewModel(),
                        weatherViewModel = MockWeatherViewModel(),
                        vgnViewModel = MockVgnViewModel(),
                        settingsViewModel = settingsVm
                    )
                }
            }
        }

        // Only 2 weather items rendered because weatherForecastCount = 2
        composeTestRule.onNodeWithText("28°C").assertIsDisplayed()
        composeTestRule.onNodeWithText("21°C").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("14°C").assertCountEquals(0)

        val initialWeatherTop = composeTestRule.onNodeWithTag("Widget_Weather").fetchSemanticsNode().boundsInRoot.top

        // Open dialog and move Weather from TOP_START to BOTTOM_END
        settingsVm.openDialog()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("ZoneCell_WEATHER_BOTTOM_END").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("ConfigSaveButton").performClick()
        composeTestRule.waitForIdle()

        assertEquals(WidgetZone.BOTTOM_END, settingsRepo.state.value.weatherZone)
        val movedWeatherTop = composeTestRule.onNodeWithTag("Widget_Weather").fetchSemanticsNode().boundsInRoot.top
        assertTrue("Weather widget should move vertically down to bottom row", movedWeatherTop > initialWeatherTop + 100f)

        // Long-press on moved Weather widget must STILL not open ConfigDialog
        composeTestRule.onNodeWithTag("Widget_Weather").performTouchInput {
            longClick()
        }
        composeTestRule.onAllNodesWithTag("ConfigDialogTitle").assertCountEquals(0)
    }

    @Test
    fun displayTab_switchingToEInkThemeAndProfile_updatesFontScaleAndHidesStaleTransitCountdown() {
        val settingsRepo = InMemorySettingsRepository(
            MirrorSettings(
                isConfigured = true,
                showClock = true,
                showWeather = false,
                showVgn = true,
                showNews = false,
                timeFormatMode = TimeFormatMode.HOUR_24
            )
        )
        val settingsVm = SettingsViewModel(
            settingsRepository = settingsRepo,
            weatherRepository = object : WeatherRepository() {},
            vgnRepository = object : VgnRepository() {}
        )

        composeTestRule.setContent {
            val saved by settingsVm.savedSettings.collectAsState()
            SmartMirrorTheme(themeMode = saved.themeMode) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    SmartMirror(
                        dateTimeViewModel = DateTimeViewModel(mockTimeProvider, settingsRepo),
                        newsViewModel = MockNewsViewModel(),
                        weatherViewModel = MockWeatherViewModel(),
                        vgnViewModel = MockVgnViewModel(),
                        settingsViewModel = settingsVm
                    )
                }
            }
        }

        val departedLabel = ApplicationProvider.getApplicationContext<Context>()
            .getString(R.string.transit_departed)
        // In default LIVE mode, relative time "(departed)" is displayed for 16:18 vs 16:45 mock clock
        composeTestRule.onNodeWithText("16:18 ($departedLabel)").assertIsDisplayed()

        // Open Display tab, choose E-Ink theme + 110% font scale + E-Ink refresh profile
        settingsVm.openDialog()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("ConfigTab_DISPLAY").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("ThemeChip_E_INK").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("FontScaleIncrease").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("FontScaleIncrease").performScrollTo().performClick()
        composeTestRule.onNodeWithText("110 %").assertIsDisplayed()

        composeTestRule.onNodeWithTag("RefreshProfile_E_INK").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("ConfigSaveButton").performClick()
        composeTestRule.waitForIdle()

        assertEquals(MirrorThemeMode.E_INK, settingsRepo.state.value.themeMode)
        assertEquals(RefreshProfile.E_INK, settingsRepo.state.value.refreshProfile)
        assertEquals(1.10f, settingsRepo.state.value.normalizedGlobalFontScale, 0.001f)

        // In E-Ink slow refresh (5 min > 1 min), only absolute departure times ("16:18", "16:37") are shown
        composeTestRule.onNodeWithText("16:18").assertIsDisplayed()
        composeTestRule.onNodeWithText("16:37").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("16:18 ($departedLabel)").assertCountEquals(0)
    }

    @Test
    fun configDialog_closesAutomaticallyAfterFiveMinutesOfInactivity() {
        composeTestRule.mainClock.autoAdvance = false

        val settingsRepo = InMemorySettingsRepository(MirrorSettings(isConfigured = true))
        val settingsVm = SettingsViewModel(
            settingsRepository = settingsRepo,
            weatherRepository = object : WeatherRepository() {},
            vgnRepository = object : VgnRepository() {}
        )

        composeTestRule.setContent {
            SmartMirrorTheme(darkTheme = true) {
                SmartMirror(
                    dateTimeViewModel = DateTimeViewModel(mockTimeProvider),
                    newsViewModel = MockNewsViewModel(),
                    weatherViewModel = MockWeatherViewModel(),
                    vgnViewModel = MockVgnViewModel(),
                    settingsViewModel = settingsVm,
                    configTimeoutMs = CONFIG_DIALOG_TIMEOUT_MS
                )
            }
        }

        settingsVm.openDialog()
        composeTestRule.mainClock.advanceTimeBy(1_000)
        composeTestRule.onNodeWithTag("ConfigDialogTitle").assertIsDisplayed()

        // Advance past 5-minute timeout
        composeTestRule.mainClock.advanceTimeBy(CONFIG_DIALOG_TIMEOUT_MS + 1_000)
        composeTestRule.onAllNodesWithTag("ConfigDialogTitle").assertCountEquals(0)
    }

    @Test
    fun configDialogContent_onCompactScreens_keepsSaveAndCancelButtonsFullyVisible() {
        composeTestRule.setContent {
            SmartMirrorTheme(darkTheme = true) {
                Box(modifier = Modifier.size(width = 360.dp, height = 380.dp)) {
                    ConfigDialogContent(
                        draft = MirrorSettings(isConfigured = true),
                        isFirstSetup = false,
                        weatherQuery = "",
                        weatherResults = emptyList(),
                        isSearchingWeather = false,
                        weatherError = null,
                        vgnQuery = "",
                        vgnResults = emptyList(),
                        isSearchingVgn = false,
                        vgnError = null,
                        availableLines = emptyList(),
                        isLoadingStopDetails = false,
                        onUpdateDraft = {},
                        onWeatherQueryChange = {},
                        onSearchWeather = {},
                        onSelectWeatherLocation = {},
                        onVgnQueryChange = {},
                        onSearchVgnStops = {},
                        onSelectVgnStop = {},
                        onSelectAllVgnLines = {},
                        onToggleVgnLine = {},
                        onToggleNewsRegion = {},
                        onToggleNewsRessort = {},
                        onCancel = {},
                        onSave = {}
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("ConfigDialogTitle").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ConfigVersionBadge").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ConfigCancelButton").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ConfigSaveButton").assertIsDisplayed()
    }

    @Test
    fun localizationAndProviderSelection_updatesLanguageUnitsTransitAndNews() {
        val settingsRepo = InMemorySettingsRepository(
            MirrorSettings(
                isConfigured = true,
                appLanguage = AppLanguage.EN,
                temperatureUnit = TemperatureUnit.CELSIUS,
                transitProvider = TransitProvider.VGN,
                newsSource = NewsSourceMode.TAGESSCHAU
            )
        )
        val settingsVm = SettingsViewModel(
            settingsRepository = settingsRepo,
            weatherRepository = object : WeatherRepository() {},
            vgnRepository = object : VgnRepository() {}
        )

        composeTestRule.setContent {
            SmartMirrorTheme(darkTheme = true) {
                SmartMirror(
                    dateTimeViewModel = DateTimeViewModel(mockTimeProvider),
                    newsViewModel = MockNewsViewModel(),
                    weatherViewModel = MockWeatherViewModel(),
                    vgnViewModel = MockVgnViewModel(),
                    settingsViewModel = settingsVm
                )
            }
        }

        // Initial Celsius value
        composeTestRule.onNodeWithText("28°C").assertIsDisplayed()

        settingsVm.openDialog()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Smart Mirror – Configuration").assertIsDisplayed()

        // Switch Language to DE and Temperature Unit to Fahrenheit in Display tab
        composeTestRule.onNodeWithTag("ConfigTab_DISPLAY").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("LanguageChip_DE").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Smart Mirror – Konfiguration").assertIsDisplayed()

        composeTestRule.onNodeWithTag("TempUnitChip_AUTO").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("TempUnitChip_FAHRENHEIT").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // Verify Open-Meteo CC BY 4.0 attribution is visible in Weather tab
        composeTestRule.onNodeWithTag("ConfigTab_WEATHER").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("WeatherAttributionCard").performScrollTo().assertIsDisplayed()

        // Switch Transit Provider to Transitous in Transit tab and verify attribution
        composeTestRule.onNodeWithTag("ConfigTab_VGN").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("TransitProvider_TRANSITOUS").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("TransitAttributionCard").performScrollTo().assertIsDisplayed()

        // Switch News Source to Google News RSS in News tab
        composeTestRule.onNodeWithTag("ConfigTab_NEWS").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("NewsSource_GOOGLE_NEWS_RSS").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("ConfigSaveButton").performClick()
        composeTestRule.waitForIdle()

        val saved = settingsRepo.state.value
        assertEquals(AppLanguage.DE, saved.appLanguage)
        assertEquals(TemperatureUnit.FAHRENHEIT, saved.temperatureUnit)
        assertEquals(TransitProvider.TRANSITOUS, saved.transitProvider)
        assertEquals(NewsSourceMode.GOOGLE_NEWS_RSS, saved.newsSource)

        // Weather converts 28.0°C -> 82°F immediately
        composeTestRule.onNodeWithText("82°F").assertIsDisplayed()
    }

    private fun readAttributionCardContent(cardTag: String): Pair<String, List<String>> {
        composeTestRule.onNodeWithTag(cardTag).performScrollTo().assertIsDisplayed()
        val childNodes = composeTestRule
            .onAllNodes(hasAnyAncestor(hasTestTag(cardTag)), useUnmergedTree = true)
            .fetchSemanticsNodes()
        val textParts = mutableListOf<String>()
        val urls = mutableListOf<String>()
        childNodes.forEach { node ->
            node.config.getOrNull(SemanticsProperties.Text)?.forEach { annotated ->
                textParts += annotated.text
                annotated.getLinkAnnotations(0, annotated.length).forEach { range ->
                    val link = range.item as? LinkAnnotation.Url
                    if (link != null) {
                        urls += link.url
                    }
                }
            }
        }
        return textParts.joinToString("\n") to urls
    }

    private fun assertAttributionTextsAndLinks(
        languageLabel: String,
        expectedWeatherScope: String,
        expectedOsmNotice: String
    ) {
        // 1. Display tab: consolidated Data Sources & Licenses card
        composeTestRule.onNodeWithTag("ConfigTab_DISPLAY").performClick()
        composeTestRule.waitForIdle()
        val (displayText, displayUrls) = readAttributionCardContent("DisplaySourcesAttributionCard")
        assertTrue("[$languageLabel] Display sources missing Open-Meteo: $displayText", displayText.contains("Open-Meteo.com"))
        assertTrue("[$languageLabel] Display sources missing CC BY 4.0: $displayText", displayText.contains("CC BY 4.0"))
        assertTrue("[$languageLabel] Display sources missing scope '$expectedWeatherScope': $displayText", displayText.contains(expectedWeatherScope))
        assertTrue("[$languageLabel] Display sources missing OSM '$expectedOsmNotice': $displayText", displayText.contains(expectedOsmNotice))
        assertTrue("[$languageLabel] Display sources missing ODbL: $displayText", displayText.contains("ODbL"))
        assertTrue("[$languageLabel] Display sources missing Tagesschau: $displayText", displayText.contains("Tagesschau"))
        assertTrue("[$languageLabel] Display sources missing Google News RSS: $displayText", displayText.contains("Google News RSS"))
        assertTrue(
            "[$languageLabel] Display sources missing version '${BuildConfig.VERSION_NAME}' / build ${BuildConfig.VERSION_CODE}: $displayText",
            displayText.contains(BuildConfig.VERSION_NAME) && displayText.contains(BuildConfig.VERSION_CODE.toString())
        )
        assertEquals(
            listOf(
                "https://open-meteo.com/",
                "https://creativecommons.org/licenses/by/4.0/",
                "https://transitous.org/sources/",
                "https://www.openstreetmap.org/copyright"
            ),
            displayUrls
        )

        // 2. Weather tab: Open-Meteo CC BY 4.0 card & links
        composeTestRule.onNodeWithTag("ConfigTab_WEATHER").performClick()
        composeTestRule.waitForIdle()
        val (weatherText, weatherUrls) = readAttributionCardContent("WeatherAttributionCard")
        assertTrue("[$languageLabel] Weather card missing Open-Meteo: $weatherText", weatherText.contains("Open-Meteo.com"))
        assertTrue("[$languageLabel] Weather card missing CC BY 4.0: $weatherText", weatherText.contains("CC BY 4.0"))
        assertTrue("[$languageLabel] Weather card missing scope '$expectedWeatherScope': $weatherText", weatherText.contains(expectedWeatherScope))
        assertEquals(
            listOf(
                "https://open-meteo.com/",
                "https://creativecommons.org/licenses/by/4.0/"
            ),
            weatherUrls
        )

        // 3. Transit tab: VGN attribution + Transitous/OpenStreetMap ODbL attribution & links
        composeTestRule.onNodeWithTag("ConfigTab_VGN").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("TransitProvider_VGN").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        val (vgnText, vgnUrls) = readAttributionCardContent("TransitAttributionCard")
        assertTrue("[$languageLabel] VGN card missing VAG / VGN: $vgnText", vgnText.contains("VAG / VGN"))
        assertTrue("[$languageLabel] VGN card missing start.vag.de: $vgnText", vgnText.contains("start.vag.de"))
        assertTrue("[$languageLabel] VGN card should not declare Transitous URLs: $vgnUrls", vgnUrls.isEmpty())

        composeTestRule.onNodeWithTag("TransitProvider_TRANSITOUS").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        val (transitousText, transitousUrls) = readAttributionCardContent("TransitAttributionCard")
        assertTrue("[$languageLabel] Transitous card missing OSM '$expectedOsmNotice': $transitousText", transitousText.contains(expectedOsmNotice))
        assertTrue("[$languageLabel] Transitous card missing ODbL: $transitousText", transitousText.contains("ODbL"))
        assertEquals(
            listOf(
                "https://transitous.org/sources/",
                "https://www.openstreetmap.org/copyright"
            ),
            transitousUrls
        )
    }

    @Test
    fun configDialog_attributionsAndLegalNotices_verifyTextsAndLinksInEnAndDe_andMainMirrorStaysClean() {
        val settingsRepo = InMemorySettingsRepository(
            MirrorSettings(
                isConfigured = true,
                showClock = true,
                showWeather = true,
                showVgn = true,
                showNews = true,
                appLanguage = AppLanguage.EN,
                temperatureUnit = TemperatureUnit.CELSIUS,
                transitProvider = TransitProvider.VGN
            )
        )
        val settingsVm = SettingsViewModel(
            settingsRepository = settingsRepo,
            weatherRepository = object : WeatherRepository() {},
            vgnRepository = object : VgnRepository() {}
        )

        composeTestRule.setContent {
            SmartMirrorTheme(darkTheme = true) {
                SmartMirror(
                    dateTimeViewModel = DateTimeViewModel(mockTimeProvider),
                    newsViewModel = MockNewsViewModel(),
                    weatherViewModel = MockWeatherViewModel(),
                    vgnViewModel = MockVgnViewModel(),
                    settingsViewModel = settingsVm
                )
            }
        }

        // Main mirror surface must stay unobstructed without attribution cards or license banners
        composeTestRule.onAllNodesWithTag("WeatherAttributionCard").assertCountEquals(0)
        composeTestRule.onAllNodesWithTag("TransitAttributionCard").assertCountEquals(0)
        composeTestRule.onAllNodesWithTag("DisplaySourcesAttributionCard").assertCountEquals(0)
        composeTestRule.onAllNodesWithTag("ConfigVersionBadge").assertCountEquals(0)
        composeTestRule.onAllNodesWithText("CC BY 4.0", substring = true).assertCountEquals(0)
        composeTestRule.onAllNodesWithText("ODbL", substring = true).assertCountEquals(0)

        settingsVm.openDialog()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("ConfigVersionBadge").assertIsDisplayed()
        composeTestRule.onNodeWithText("v${BuildConfig.VERSION_NAME}").assertIsDisplayed()

        // Verify in English
        assertAttributionTextsAndLinks(
            languageLabel = "EN",
            expectedWeatherScope = "Non-commercial use",
            expectedOsmNotice = "© OpenStreetMap contributors"
        )

        // Switch live to German and verify all attribution notices & URLs again
        composeTestRule.onNodeWithTag("ConfigTab_DISPLAY").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("LanguageChip_DE").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        assertAttributionTextsAndLinks(
            languageLabel = "DE",
            expectedWeatherScope = "Nicht-kommerzielle Nutzung",
            expectedOsmNotice = "© OpenStreetMap-Mitwirkende"
        )
    }

    @Test
    fun configDialog_bottomActionButtons_stayFullyInsideVisibleBounds() {
        val settingsRepo = InMemorySettingsRepository(MirrorSettings(isConfigured = true))
        val settingsVm = SettingsViewModel(settingsRepo, WeatherRepository(), VgnRepository())

        composeTestRule.setContent {
            SmartMirrorTheme(darkTheme = true) {
                SmartMirror(
                    dateTimeViewModel = DateTimeViewModel(mockTimeProvider),
                    newsViewModel = MockNewsViewModel(),
                    weatherViewModel = MockWeatherViewModel(),
                    vgnViewModel = MockVgnViewModel(),
                    settingsViewModel = settingsVm
                )
            }
        }

        settingsVm.openDialog()
        composeTestRule.waitForIdle()

        val rootBounds = composeTestRule.onNodeWithTag("ConfigDialogRoot")
            .assertIsDisplayed()
            .getBoundsInRoot()
        val cancelBounds = composeTestRule.onNodeWithTag("ConfigCancelButton")
            .assertIsDisplayed()
            .getBoundsInRoot()
        val saveBounds = composeTestRule.onNodeWithTag("ConfigSaveButton")
            .assertIsDisplayed()
            .getBoundsInRoot()

        assertTrue(
            "Cancel button bottom (${cancelBounds.bottom}) must stay within dialog root (${rootBounds.bottom})",
            cancelBounds.top >= rootBounds.top && cancelBounds.bottom <= rootBounds.bottom
        )
        assertTrue(
            "Save button bottom (${saveBounds.bottom}) must stay within dialog root (${rootBounds.bottom})",
            saveBounds.top >= rootBounds.top && saveBounds.bottom <= rootBounds.bottom
        )
    }

    @Test
    fun configDialog_switchingTabs_resetsScrollPositionToTop() {
        composeTestRule.setContent {
            SmartMirrorTheme(darkTheme = true) {
                Box(modifier = Modifier.size(width = 412.dp, height = 640.dp)) {
                    ConfigDialogContent(
                        draft = MirrorSettings(isConfigured = true),
                        isFirstSetup = false,
                        weatherQuery = "",
                        weatherResults = emptyList(),
                        isSearchingWeather = false,
                        weatherError = null,
                        vgnQuery = "",
                        vgnResults = emptyList(),
                        isSearchingVgn = false,
                        vgnError = null,
                        availableLines = emptyList(),
                        isLoadingStopDetails = false,
                        onUpdateDraft = {},
                        onWeatherQueryChange = {},
                        onSearchWeather = {},
                        onSelectWeatherLocation = {},
                        onVgnQueryChange = {},
                        onSearchVgnStops = {},
                        onSelectVgnStop = {},
                        onSelectAllVgnLines = {},
                        onToggleVgnLine = {},
                        onToggleNewsRegion = {},
                        onToggleNewsRessort = {},
                        onCancel = {},
                        onSave = {}
                    )
                }
            }
        }

        // Scroll far down on the Display tab
        composeTestRule.onNodeWithTag("ConfigTab_DISPLAY").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("DisplaySourcesAttributionCard").performScrollTo().assertIsDisplayed()

        val scrollBeforeSwitch = composeTestRule.onNodeWithTag("ConfigTabScrollContainer")
            .fetchSemanticsNode()
            .config
            .getOrNull(SemanticsProperties.VerticalScrollAxisRange)
            ?.value
            ?.invoke() ?: 0f
        assertTrue("Expected Display tab to be scrolled down before switching tabs", scrollBeforeSwitch > 0f)

        // Switching to another tab must reset scroll position back to 0 (top of list)
        composeTestRule.onNodeWithTag("ConfigTab_MODULES").performClick()
        composeTestRule.waitForIdle()

        val scrollAfterSwitch = composeTestRule.onNodeWithTag("ConfigTabScrollContainer")
            .fetchSemanticsNode()
            .config
            .getOrNull(SemanticsProperties.VerticalScrollAxisRange)
            ?.value
            ?.invoke() ?: -1f
        assertEquals(0f, scrollAfterSwitch, 0.5f)
    }

    @Test
    fun floatingSettingsButton_hiddenWhenIdle_appearsOnTouch_opensDialog_andAutoHides() {
        composeTestRule.mainClock.autoAdvance = false
        val settingsRepo = InMemorySettingsRepository(
            MirrorSettings(isConfigured = true, enableAnimations = false)
        )
        val settingsVm = SettingsViewModel(settingsRepo, WeatherRepository(), VgnRepository())

        composeTestRule.setContent {
            SmartMirrorTheme(darkTheme = true) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    SmartMirror(
                        dateTimeViewModel = DateTimeViewModel(mockTimeProvider),
                        newsViewModel = MockNewsViewModel(),
                        weatherViewModel = MockWeatherViewModel(),
                        vgnViewModel = MockVgnViewModel(),
                        settingsViewModel = settingsVm
                    )
                }
            }
        }

        // Hidden by default so mirror surface remains completely unobstructed
        composeTestRule.onAllNodesWithTag("FloatingSettingsButton").assertCountEquals(0)

        // Touching the mirror reveals the temporary settings button
        composeTestRule.onNodeWithTag("EmptyMirrorBackground").performTouchInput {
            click(Offset(width * 0.5f, height * 0.5f))
        }
        composeTestRule.mainClock.advanceTimeBy(100)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("FloatingSettingsButton").assertIsDisplayed()

        // After inactivity timeout it hides automatically
        composeTestRule.mainClock.advanceTimeBy(SETTINGS_BUTTON_TIMEOUT_MS + 200)
        composeTestRule.waitForIdle()
        composeTestRule.onAllNodesWithTag("FloatingSettingsButton").assertCountEquals(0)

        // Touch again and click the floating button to open ConfigDialog
        composeTestRule.onNodeWithTag("EmptyMirrorBackground").performTouchInput {
            click(Offset(width * 0.5f, height * 0.5f))
        }
        composeTestRule.mainClock.advanceTimeBy(100)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("FloatingSettingsButton").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("ConfigDialogTitle").assertIsDisplayed()
    }
}
