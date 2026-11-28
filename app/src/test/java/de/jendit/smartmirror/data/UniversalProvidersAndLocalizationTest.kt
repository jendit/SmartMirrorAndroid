package de.jendit.smartmirror.data

import de.jendit.smartmirror.BuildConfig
import de.jendit.smartmirror.R
import de.jendit.smartmirror.data.news.GoogleNewsRssParser
import de.jendit.smartmirror.data.news.buildGoogleNewsRssUrl
import de.jendit.smartmirror.data.news.stripPublisherSuffix
import de.jendit.smartmirror.data.settings.AppLanguage
import de.jendit.smartmirror.data.settings.GoogleNewsEdition
import de.jendit.smartmirror.data.settings.NewsSourceMode
import de.jendit.smartmirror.data.settings.InMemorySettingsRepository
import de.jendit.smartmirror.data.settings.MirrorSettings
import de.jendit.smartmirror.data.settings.TemperatureUnit
import de.jendit.smartmirror.data.settings.TimeFormatMode
import de.jendit.smartmirror.data.settings.TransitProvider
import de.jendit.smartmirror.data.settings.WeatherForecastInterval
import de.jendit.smartmirror.data.news.NewsItem
import de.jendit.smartmirror.data.news.NewsRepository
import de.jendit.smartmirror.data.vgn.TransitousApiService
import de.jendit.smartmirror.data.vgn.TransitousGeocodeItem
import de.jendit.smartmirror.data.vgn.TransitousPlace
import de.jendit.smartmirror.data.vgn.TransitousRepository
import de.jendit.smartmirror.data.vgn.TransitousStopTime
import de.jendit.smartmirror.data.vgn.TransitousStopTimesResponse
import de.jendit.smartmirror.data.vgn.VgnData
import de.jendit.smartmirror.data.vgn.VgnRepository
import de.jendit.smartmirror.data.vgn.buildTransitousOkHttpClient
import de.jendit.smartmirror.data.vgn.mapTransitousModeToProduct
import de.jendit.smartmirror.data.vgn.mapTransitousStopTimesToVgnData
import de.jendit.smartmirror.data.vgn.transitousUserAgent
import de.jendit.smartmirror.data.weather.OpenMeteoForecastResponse
import de.jendit.smartmirror.data.weather.OpenMeteoHourly
import de.jendit.smartmirror.data.weather.mapOpenMeteoForecastToItems
import de.jendit.smartmirror.ui.composables.buildTransitousSections
import de.jendit.smartmirror.utils.formatDateForLocale
import de.jendit.smartmirror.utils.formatTemperature
import de.jendit.smartmirror.utils.formatTimeForSettings
import de.jendit.smartmirror.utils.resolveLocale
import de.jendit.smartmirror.utils.uses24HourFormat
import de.jendit.smartmirror.utils.wmoCodeToDescriptionRes
import de.jendit.smartmirror.utils.wmoCodeToIconCode
import de.jendit.smartmirror.viewmodel.NewsViewModel
import de.jendit.smartmirror.viewmodel.VgnViewModel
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
class UniversalProvidersAndLocalizationTest {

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
    fun `mapOpenMeteoForecastToItems selects 3-hourly or 1-hourly slots from reference time and maps WMO codes and day-night`() {
        val response = OpenMeteoForecastResponse(
            timezone = "Europe/Berlin",
            hourly = OpenMeteoHourly(
                time = listOf(
                    "2026-11-15T08:00",
                    "2026-11-15T09:00",
                    "2026-11-15T10:00",
                    "2026-11-15T11:00",
                    "2026-11-15T12:00",
                    "2026-11-15T13:00",
                    "2026-11-15T14:00",
                    "2026-11-15T15:00",
                    "2026-11-15T16:00",
                    "2026-11-15T17:00",
                    "2026-11-15T18:00"
                ),
                temperature_2m = listOf(4.0, 5.2, 6.0, 7.0, 8.4, 9.0, 9.5, 8.1, 7.0, 6.0, 5.0),
                precipitation_probability = listOf(10, 15, 20, 25, 30, 40, 50, 60, 70, 80, 90),
                weather_code = listOf(0, 1, 2, 3, 61, 63, 71, 95, 45, 0, 0),
                is_day = listOf(1, 1, 1, 1, 1, 1, 1, 1, 0, 0, 0)
            )
        )

        val ref = LocalDateTime.of(2026, 11, 15, 9, 25)

        val threeHourly = mapOpenMeteoForecastToItems(
            response = response,
            interval = WeatherForecastInterval.THREE_HOURLY,
            maxItems = 5,
            referenceLocalTime = ref
        )
        assertEquals(4, threeHourly.size) // 09:00, 12:00, 15:00, 18:00
        assertEquals("2026-11-15 09:00:00", threeHourly[0].dt_txt)
        assertEquals(5.2, threeHourly[0].temp, 0.01)
        assertEquals(0.15, threeHourly[0].pop, 0.001)
        assertEquals("01d", threeHourly[0].icon)
        assertEquals("10d", threeHourly[1].icon) // 12:00 -> WMO 61 rain day
        assertEquals("11d", threeHourly[2].icon) // 15:00 -> WMO 95 thunderstorm day
        assertEquals("01n", threeHourly[3].icon) // 18:00 -> WMO 0 clear night

        val hourly = mapOpenMeteoForecastToItems(
            response = response,
            interval = WeatherForecastInterval.HOURLY,
            maxItems = 3,
            referenceLocalTime = ref
        )
        assertEquals(listOf("2026-11-15 09:00:00", "2026-11-15 10:00:00", "2026-11-15 11:00:00"), hourly.map { it.dt_txt })
    }

    @Test
    fun `WMO weather codes map to expected icons and string resources`() {
        assertEquals("01d", wmoCodeToIconCode(0, isDay = true))
        assertEquals("01n", wmoCodeToIconCode(1, isDay = false))
        assertEquals("02d", wmoCodeToIconCode(2, isDay = true))
        assertEquals("04d", wmoCodeToIconCode(3, isDay = true))
        assertEquals("50n", wmoCodeToIconCode(45, isDay = false))
        assertEquals("09d", wmoCodeToIconCode(80, isDay = true))
        assertEquals("10n", wmoCodeToIconCode(63, isDay = false))
        assertEquals("14d", wmoCodeToIconCode(66, isDay = true))
        assertEquals("13d", wmoCodeToIconCode(73, isDay = true))
        assertEquals("11d", wmoCodeToIconCode(95, isDay = true))

        assertEquals(R.string.wmo_clear_sky, wmoCodeToDescriptionRes(0))
        assertEquals(R.string.wmo_rain_moderate, wmoCodeToDescriptionRes(63))
        assertEquals(R.string.wmo_thunderstorm_hail, wmoCodeToDescriptionRes(99))
    }

    @Test
    fun `Transitous stop times map to Abfahrt, filter cancelled, and group cleanly by headsign`() {
        val response = TransitousStopTimesResponse(
            place = TransitousPlace(name = "Berlin Hbf"),
            stopTimes = listOf(
                TransitousStopTime(
                    place = TransitousPlace(departure = "2026-11-15T10:05:00Z", scheduledDeparture = "2026-11-15T10:04:00Z"),
                    mode = "SUBURBAN",
                    realTime = true,
                    headsign = "Westkreuz",
                    routeShortName = "S5",
                    cancelled = false
                ),
                TransitousStopTime(
                    place = TransitousPlace(departure = "2026-11-15T10:07:00Z", cancelled = true),
                    mode = "SUBURBAN",
                    headsign = "Westkreuz",
                    routeShortName = "S5"
                ),
                TransitousStopTime(
                    place = TransitousPlace(departure = "2026-11-15T10:09:00Z"),
                    mode = "SUBWAY",
                    headsign = "Bundestag",
                    routeShortName = "U55"
                ),
                TransitousStopTime(
                    place = TransitousPlace(departure = "2026-11-15T10:15:00Z"),
                    mode = "SUBURBAN",
                    headsign = "Westkreuz",
                    routeShortName = "S3"
                )
            )
        )

        val mapped = mapTransitousStopTimesToVgnData(response)
        assertEquals("Berlin Hbf", mapped.stopName)
        assertEquals(3, mapped.departures.size)
        assertEquals("SBahn", mapped.departures[0].Produkt)
        assertEquals("UBahn", mapped.departures[1].Produkt)
        assertTrue(mapped.departures[0].Prognose)

        // Auto top-2 headsigns: Westkreuz (2) and Bundestag (1)
        val autoSections = buildTransitousSections(mapped.departures, emptySet())
        assertEquals(2, autoSections.size)
        assertEquals("Westkreuz", autoSections[0].title)
        assertEquals(2, autoSections[0].departures.size)
        assertEquals("Bundestag", autoSections[1].title)

        // Explicit single headsign selection shows up to 3 items
        val filteredSections = buildTransitousSections(mapped.departures, setOf("Westkreuz"))
        assertEquals(1, filteredSections.size)
        assertEquals("Westkreuz", filteredSections[0].title)
        assertEquals(2, filteredSections[0].departures.size)

        assertEquals("Bus", mapTransitousModeToProduct("BUS"))
        assertEquals("Tram", mapTransitousModeToProduct("TRAM"))
        assertEquals("Bahn", mapTransitousModeToProduct("REGIONAL_RAIL"))
    }

    @Test
    fun `GoogleNewsRssParser cleans publisher suffix, parses RFC1123 dates and builds topic URLs`() {
        val sampleXml = """
            <rss version="2.0">
              <channel>
                <title>Google News</title>
                <item>
                  <title>Quantum breakthrough announced - BBC News</title>
                  <link>https://news.google.com/rss/articles/abc</link>
                  <pubDate>Sun, 15 Nov 2026 08:30:00 GMT</pubDate>
                  <source url="https://bbc.com">BBC News</source>
                </item>
                <item>
                  <title>Clean headline without source tag - Reuters</title>
                  <guid>guid-2</guid>
                  <pubDate>Sun, 15 Nov 2026 07:15:00 GMT</pubDate>
                </item>
              </channel>
            </rss>
        """.trimIndent()

        val parsed = GoogleNewsRssParser.parse(
            xmlContent = sampleXml,
            zoneId = ZoneId.of("UTC"),
            timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
        )

        assertEquals(2, parsed.size)
        assertEquals("Quantum breakthrough announced", parsed[0].title)
        assertEquals("BBC News · 08:30", parsed[0].firstSentence)
        assertEquals("https://news.google.com/rss/articles/abc", parsed[0].shareURL)
        assertEquals("2026-11-15T08:30:00Z", parsed[0].date)

        assertEquals("Clean headline without source tag", parsed[1].title)
        assertEquals("Reuters · 07:15", parsed[1].firstSentence)
        assertEquals("guid-2", parsed[1].shareURL)

        assertEquals(
            "https://news.google.com/rss?hl=en-US&gl=US&ceid=US:en",
            buildGoogleNewsRssUrl(GoogleNewsEdition.US_EN, "TOP")
        )
        assertEquals(
            "https://news.google.com/rss/headlines/section/topic/TECHNOLOGY?hl=de&gl=DE&ceid=DE:de",
            buildGoogleNewsRssUrl(GoogleNewsEdition.DE_DE, "technology")
        )
        assertEquals("Headline" to "CNN", stripPublisherSuffix("Headline - CNN", "CNN"))
    }

    @Test
    fun `Localization helpers format temperature, time and dates accurately for DE and EN`() {
        assertEquals("20°C", TemperatureUnit.CELSIUS.formatTemperature(20.0))
        assertEquals("68°F", TemperatureUnit.FAHRENHEIT.formatTemperature(20.0))
        assertEquals("20°C", TemperatureUnit.AUTO.formatTemperature(20.0, Locale.GERMANY))
        assertEquals("68°F", TemperatureUnit.AUTO.formatTemperature(20.0, Locale.US))
        assertEquals(
            "68°F",
            TemperatureUnit.AUTO.formatTemperature(20.0, Locale.forLanguageTag("de-DE-u-mu-fahrenhe"))
        )
        assertEquals(
            "20°C",
            TemperatureUnit.AUTO.formatTemperature(20.0, Locale.forLanguageTag("en-US-u-mu-celsius"))
        )

        val afternoon = LocalTime.of(16, 5)
        assertEquals("16:05", formatTimeForSettings(afternoon, TimeFormatMode.HOUR_24, Locale.US))
        assertEquals("4:05 PM", formatTimeForSettings(afternoon, TimeFormatMode.HOUR_12, Locale.US))
        assertFalse(TimeFormatMode.AUTO.uses24HourFormat(Locale.US))
        assertTrue(TimeFormatMode.AUTO.uses24HourFormat(Locale.GERMANY))

        assertEquals("15. November 2026", formatDateForLocale(LocalDate.of(2026, 11, 15), Locale.GERMAN))
        assertEquals("November 15, 2026", formatDateForLocale(LocalDate.of(2026, 11, 15), Locale.ENGLISH))
        assertEquals(Locale.ENGLISH, AppLanguage.EN.resolveLocale(Locale.GERMANY))
    }

    @Test
    fun `NewsViewModel switches cleanly between Tagesschau and Google News RSS`() = runTest(testDispatcher) {
        val fakeRepo = object : NewsRepository() {
            override suspend fun getNews(regions: Set<Int>, ressorts: Set<String>): List<NewsItem> {
                return listOf(NewsItem("Tagesschau Meldung", "Inhalt", "2026-11-15T09:00:00Z", "https://ts.de/1"))
            }

            override suspend fun getGoogleNews(edition: GoogleNewsEdition, topics: Set<String>): List<NewsItem> {
                return listOf(NewsItem("Google News Headline", "BBC · 09:10", "2026-11-15T09:10:00Z", "https://gn.com/1"))
            }
        }
        val settingsRepo = InMemorySettingsRepository(
            MirrorSettings(isConfigured = true, showNews = true, newsSource = NewsSourceMode.TAGESSCHAU)
        )

        val vm = object : NewsViewModel(fakeRepo, settingsRepo) {
            override fun startPeriodicUpdates() {}
        }
        runCurrent()
        assertEquals("Tagesschau Meldung", vm.news.value.first().title)

        settingsRepo.updateSettings(
            settingsRepo.state.value.copy(
                newsSource = NewsSourceMode.GOOGLE_NEWS_RSS,
                googleNewsEdition = GoogleNewsEdition.GB_EN,
                googleNewsTopics = setOf("WORLD")
            )
        )
        runCurrent()
        assertEquals("Google News Headline", vm.news.value.first().title)
    }

    @Test
    fun `VgnViewModel fetches Transitous departures when TransitProvider is TRANSITOUS`() = runTest(testDispatcher) {
        val fakeVgnRepo = object : VgnRepository() {}
        val fakeTransitousRepo = object : TransitousRepository() {
            override suspend fun getDepartures(stopId: String, count: Int): VgnData {
                return VgnData(
                    stopName = "London Victoria",
                    departures = listOf(
                        de.jendit.smartmirror.data.vgn.Abfahrt(
                            Linienname = "Victoria",
                            Richtung = "1",
                            Richtungstext = "Brixton",
                            AbfahrtszeitSoll = "2026-11-15T10:00:00Z",
                            AbfahrtszeitIst = "2026-11-15T10:02:00Z",
                            Produkt = "UBahn"
                        )
                    )
                )
            }
        }
        val settingsRepo = InMemorySettingsRepository(
            MirrorSettings(
                isConfigured = true,
                showVgn = true,
                transitProvider = TransitProvider.TRANSITOUS,
                transitStopId = "uk-123",
                transitStopName = "London Victoria"
            )
        )

        val vm = object : VgnViewModel(fakeVgnRepo, settingsRepo, fakeTransitousRepo) {
            override fun startPeriodicUpdates() {}
        }
        runCurrent()
        assertEquals(1, vm.departures.value.size)
        assertEquals("Brixton", vm.departures.value.first().Richtungstext)
    }

    @Test
    fun `App versioning follows SemVer and Transitous client injects versioned User-Agent header`() {
        assertTrue(
            "Expected SemVer VERSION_NAME (e.g. 1.1.0), got '${BuildConfig.VERSION_NAME}'",
            Regex("""^\d+\.\d+\.\d+$""").matches(BuildConfig.VERSION_NAME)
        )
        assertTrue("Expected VERSION_CODE >= 2, got ${BuildConfig.VERSION_CODE}", BuildConfig.VERSION_CODE >= 2)

        val expectedUserAgent = "SmartMirrorAndroid/${BuildConfig.VERSION_NAME} (+https://github.com/jendit/SmartMirrorAndroid)"
        assertEquals(expectedUserAgent, transitousUserAgent())
        assertTrue(buildTransitousOkHttpClient().interceptors().isNotEmpty())

        val searchMethod = TransitousApiService::class.java.methods.first { it.name == "searchStops" }
        val stopTimesMethod = TransitousApiService::class.java.methods.first { it.name == "getStopTimes" }
        listOf(searchMethod, stopTimesMethod).forEach { method ->
            val headersAnnotation = method.getAnnotation(retrofit2.http.Headers::class.java)
            assertNotNull("Missing @Headers on ${method.name}", headersAnnotation)
            val headers = headersAnnotation!!.value.toList()
            assertTrue(
                "Expected Accept: application/json on ${method.name}",
                headers.any { it.equals("Accept: application/json", ignoreCase = true) }
            )
        }
    }
}
