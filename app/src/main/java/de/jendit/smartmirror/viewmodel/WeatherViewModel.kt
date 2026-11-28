package de.jendit.smartmirror.viewmodel

import android.util.Log
import de.jendit.smartmirror.utils.debugLog
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.jendit.smartmirror.data.settings.InMemorySettingsRepository
import de.jendit.smartmirror.data.settings.MirrorSettings
import de.jendit.smartmirror.data.settings.SettingsRepository
import de.jendit.smartmirror.data.settings.WeatherForecastInterval
import de.jendit.smartmirror.data.weather.WeatherItem
import de.jendit.smartmirror.data.weather.WeatherRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.Instant

private data class WeatherConfigKey(
    val enabled: Boolean,
    val lat: Double?,
    val lon: Double?,
    val interval: WeatherForecastInterval = WeatherForecastInterval.THREE_HOURLY,
    val refreshMinutes: Int = 60
)

open class WeatherViewModel(
    private val repository: WeatherRepository,
    private val settingsRepository: SettingsRepository = InMemorySettingsRepository(
        MirrorSettings(
            isConfigured = true,
            showWeather = true,
            weatherCityName = "Nürnberg",
            weatherLat = 49.4521,
            weatherLon = 11.0767
        )
    ),
    initialData: List<WeatherItem> = emptyList()
) : ViewModel() {
    protected val _weather = MutableStateFlow<List<WeatherItem>>(initialData)
    open val weather = _weather.asStateFlow()

    private val _cityName = MutableStateFlow("")
    open val cityName = _cityName.asStateFlow()

    private var currentConfig = WeatherConfigKey(
        enabled = true,
        lat = 49.4521,
        lon = 11.0767,
        interval = WeatherForecastInterval.THREE_HOURLY,
        refreshMinutes = 60
    )
    private val refreshMinutesFlow = MutableStateFlow(60)
    private var lastUpdateTime: Instant = Instant.EPOCH

    init {
        debugLog("Weather", "WeatherViewModel initialized")
        observeSettings()
        startPeriodicUpdates()
    }

    protected open fun observeSettings() {
        viewModelScope.launch {
            settingsRepository.settingsFlow
                .map { settings ->
                    _cityName.value = settings.weatherCityName
                    WeatherConfigKey(
                        enabled = settings.showWeather,
                        lat = settings.weatherLat,
                        lon = settings.weatherLon,
                        interval = settings.weatherForecastInterval,
                        refreshMinutes = settings.weatherRefreshMinutes.coerceIn(15, 360)
                    )
                }
                .distinctUntilChanged()
                .collect { config ->
                    val previous = currentConfig
                    currentConfig = config
                    refreshMinutesFlow.value = config.refreshMinutes

                    val locationOrIntervalChanged = previous.enabled != config.enabled ||
                        previous.lat != config.lat ||
                        previous.lon != config.lon ||
                        previous.interval != config.interval

                    if (!config.enabled || config.lat == null || config.lon == null) {
                        if (config.lat == null || config.lon == null) {
                            _weather.value = emptyList()
                            lastUpdateTime = Instant.EPOCH
                        }
                    } else if (locationOrIntervalChanged || lastUpdateTime == Instant.EPOCH) {
                        fetchWeather(force = true)
                    } else if (previous.refreshMinutes != config.refreshMinutes && shouldUpdate()) {
                        fetchWeather(force = false)
                    }
                }
        }
    }

    protected open fun startPeriodicUpdates() {
        viewModelScope.launch {
            refreshMinutesFlow.collectLatest { minutes ->
                val checkDelayMs = minOf(15, minutes.coerceAtLeast(15)) * 60_000L
                while (isActive) {
                    delay(checkDelayMs)
                    fetchWeather(force = false)
                }
            }
        }
    }

    fun fetchWeather(force: Boolean = false) {
        val config = currentConfig
        if (!config.enabled || config.lat == null || config.lon == null) {
            return
        }
        viewModelScope.launch {
            if (force || shouldUpdate()) {
                try {
                    debugLog("Weather", "Fetching Open-Meteo forecast for (${config.lat}, ${config.lon})...")
                    val forecast = repository.getWeatherForecast(
                        lat = config.lat,
                        lon = config.lon,
                        interval = config.interval
                    )
                    if (forecast.isNotEmpty()) {
                        _weather.value = forecast
                        lastUpdateTime = Instant.now()
                    }
                } catch (e: Exception) {
                    Log.e("Weather", "Error fetching weather forecast: ${e.message}", e)
                    // Keep last valid data on transient network errors
                }
            } else {
                debugLog("Weather", "Weather data is up to date, skipping fetch")
            }
        }
    }

    private fun shouldUpdate(): Boolean {
        val now = Instant.now()
        val maxAgeSeconds = currentConfig.refreshMinutes.coerceAtLeast(15) * 60L
        return lastUpdateTime == Instant.EPOCH ||
            now.minusSeconds(maxAgeSeconds) > lastUpdateTime
    }

    fun forceUpdate() {
        fetchWeather(force = true)
    }
}
