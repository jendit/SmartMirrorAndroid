package de.jendit.smartmirror.viewmodel

import de.jendit.smartmirror.data.settings.InMemorySettingsRepository
import de.jendit.smartmirror.data.settings.MirrorSettings
import de.jendit.smartmirror.data.settings.WeatherForecastInterval
import de.jendit.smartmirror.data.weather.WeatherItem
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
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherViewModelTest {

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
    fun `fetchWeather updates state and keeps last valid data on network error`() = runTest(testDispatcher) {
        val sampleForecast = listOf(
            WeatherItem("2026-10-24 12:00:00", 18.5, 0.2, "", "02d", weatherCode = 2)
        )
        var shouldThrowError = false

        val fakeRepository = object : WeatherRepository() {
            override suspend fun getWeatherForecast(
                lat: Double,
                lon: Double,
                interval: WeatherForecastInterval
            ): List<WeatherItem> {
                if (shouldThrowError) {
                    throw IOException("Network unavailable")
                }
                return sampleForecast
            }
        }

        val viewModel = object : WeatherViewModel(fakeRepository) {
            override fun startPeriodicUpdates() {}
        }
        runCurrent()

        assertEquals(sampleForecast, viewModel.weather.value)

        shouldThrowError = true
        viewModel.forceUpdate()
        runCurrent()

        assertEquals(sampleForecast, viewModel.weather.value)
    }

    @Test
    fun `forceUpdate bypasses hourly cache check`() = runTest(testDispatcher) {
        var callCount = 0
        val fakeRepository = object : WeatherRepository() {
            override suspend fun getWeatherForecast(
                lat: Double,
                lon: Double,
                interval: WeatherForecastInterval
            ): List<WeatherItem> {
                callCount++
                return listOf(
                    WeatherItem("2026-10-24 12:00:00", 15.0 + callCount, 0.0, "", "01d", weatherCode = 0)
                )
            }
        }

        val viewModel = object : WeatherViewModel(fakeRepository) {
            override fun startPeriodicUpdates() {}
        }
        runCurrent()
        assertEquals(1, callCount)
        assertEquals(16.0, viewModel.weather.value.first().temp, 0.01)

        viewModel.fetchWeather(force = false)
        runCurrent()
        assertEquals(1, callCount)

        viewModel.forceUpdate()
        runCurrent()
        assertEquals(2, callCount)
        assertEquals(17.0, viewModel.weather.value.first().temp, 0.01)
    }

    @Test
    fun `updating city or interval in SettingsRepository immediately reloads weather`() = runTest(testDispatcher) {
        val requestedCalls = mutableListOf<Triple<Double, Double, WeatherForecastInterval>>()
        val fakeRepository = object : WeatherRepository() {
            override suspend fun getWeatherForecast(
                lat: Double,
                lon: Double,
                interval: WeatherForecastInterval
            ): List<WeatherItem> {
                requestedCalls.add(Triple(lat, lon, interval))
                return listOf(WeatherItem("2026-10-24 12:00:00", lat, 0.0, "", "01d", weatherCode = 0))
            }
        }

        val settingsRepo = InMemorySettingsRepository(
            MirrorSettings(
                isConfigured = true,
                showWeather = true,
                weatherCityName = "Nürnberg",
                weatherLat = 49.45,
                weatherLon = 11.08
            )
        )

        val viewModel = object : WeatherViewModel(fakeRepository, settingsRepo) {
            override fun startPeriodicUpdates() {}
        }
        runCurrent()
        assertEquals(listOf(Triple(49.45, 11.08, WeatherForecastInterval.THREE_HOURLY)), requestedCalls)

        settingsRepo.updateSettings(
            settingsRepo.state.value.copy(
                weatherCityName = "Hamburg",
                weatherLat = 53.55,
                weatherLon = 9.99,
                weatherForecastInterval = WeatherForecastInterval.HOURLY
            )
        )
        runCurrent()

        assertEquals(
            listOf(
                Triple(49.45, 11.08, WeatherForecastInterval.THREE_HOURLY),
                Triple(53.55, 9.99, WeatherForecastInterval.HOURLY)
            ),
            requestedCalls
        )
        assertEquals(53.55, viewModel.weather.value.first().temp, 0.01)
    }
}
