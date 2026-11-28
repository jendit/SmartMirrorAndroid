package de.jendit.smartmirror.data.weather

import de.jendit.smartmirror.data.network.NetworkClient
import de.jendit.smartmirror.data.settings.WeatherForecastInterval
import de.jendit.smartmirror.utils.debugLog
import de.jendit.smartmirror.utils.wmoCodeToIconCode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

interface OpenMeteoForecastService {
    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") lat: Double,
        @Query("longitude") lon: Double,
        @Query("hourly") hourly: String = "temperature_2m,precipitation_probability,weather_code,is_day",
        @Query("temperature_unit") temperatureUnit: String = "celsius",
        @Query("timezone") timezone: String = "auto",
        @Query("forecast_days") forecastDays: Int = 2
    ): OpenMeteoForecastResponse
}

interface OpenMeteoGeocodingService {
    @GET("v1/search")
    suspend fun searchLocations(
        @Query("name") name: String,
        @Query("count") count: Int = 6,
        @Query("language") language: String = "en",
        @Query("format") format: String = "json"
    ): OpenMeteoGeocodingResponse
}

fun mapOpenMeteoForecastToItems(
    response: OpenMeteoForecastResponse,
    interval: WeatherForecastInterval = WeatherForecastInterval.THREE_HOURLY,
    maxItems: Int = 5,
    referenceLocalTime: LocalDateTime? = null
): List<WeatherItem> {
    val hourly = response.hourly ?: return emptyList()
    val times = hourly.time
    if (times.isEmpty()) return emptyList()

    val currentLocalHour = (referenceLocalTime ?: resolveLocationNow(response))
        .truncatedTo(ChronoUnit.HOURS)

    val parsedTimes = times.map { raw ->
        runCatching { LocalDateTime.parse(raw, DateTimeFormatter.ISO_LOCAL_DATE_TIME) }.getOrNull()
    }

    val startIndex = parsedTimes.indexOfFirst { it != null && !it.isBefore(currentLocalHour) }
        .takeIf { it >= 0 } ?: 0

    val step = interval.stepHours.coerceAtLeast(1)
    val outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

    val items = mutableListOf<WeatherItem>()
    var idx = startIndex
    while (idx < times.size && items.size < maxItems) {
        val slotTime = parsedTimes[idx]
        val temp = hourly.temperature_2m.getOrNull(idx)
        if (slotTime != null && temp != null) {
            val precipPercent = (hourly.precipitation_probability.getOrNull(idx) ?: 0).coerceIn(0, 100)
            val wmoCode = hourly.weather_code.getOrNull(idx) ?: 0
            val isDay = (hourly.is_day.getOrNull(idx) ?: 1) == 1
            val iconCode = wmoCodeToIconCode(wmoCode, isDay)
            items.add(
                WeatherItem(
                    dt_txt = slotTime.format(outputFormatter),
                    temp = temp,
                    pop = precipPercent / 100.0,
                    description = "",
                    icon = iconCode,
                    weatherCode = wmoCode,
                    isDay = isDay
                )
            )
        }
        idx += step
    }
    return items
}

private fun resolveLocationNow(response: OpenMeteoForecastResponse): LocalDateTime {
    val zoneId = runCatching {
        if (response.timezone.isNotBlank()) ZoneId.of(response.timezone) else null
    }.getOrNull() ?: ZoneOffset.ofTotalSeconds(response.utc_offset_seconds)
    return LocalDateTime.now(zoneId)
}

open class WeatherRepository {
    private val forecastRetrofit = Retrofit.Builder()
        .baseUrl("https://api.open-meteo.com/")
        .client(NetworkClient.sharedOkHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val geocodingRetrofit = Retrofit.Builder()
        .baseUrl("https://geocoding-api.open-meteo.com/")
        .client(NetworkClient.sharedOkHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val forecastService = forecastRetrofit.create(OpenMeteoForecastService::class.java)
    private val geocodingService = geocodingRetrofit.create(OpenMeteoGeocodingService::class.java)

    open suspend fun getWeatherForecast(
        lat: Double,
        lon: Double,
        interval: WeatherForecastInterval = WeatherForecastInterval.THREE_HOURLY
    ): List<WeatherItem> = withContext(Dispatchers.IO) {
        val response = forecastService.getForecast(
            lat = lat,
            lon = lon
        )
        val items = mapOpenMeteoForecastToItems(response = response, interval = interval)
        debugLog("Weather", "Received Open-Meteo forecast items: ${items.size}")
        items
    }

    open suspend fun searchLocations(
        query: String,
        language: String = "en"
    ): List<GeocodingItem> = withContext(Dispatchers.IO) {
        val trimmedQuery = query.trim()
        if (trimmedQuery.isEmpty()) {
            return@withContext emptyList()
        }
        val response = geocodingService.searchLocations(
            name = trimmedQuery,
            language = language.ifBlank { "en" }
        )
        response.results.orEmpty().map { loc ->
            GeocodingItem(
                name = loc.name,
                lat = loc.latitude,
                lon = loc.longitude,
                country = loc.country_code.ifBlank { loc.country.orEmpty() },
                state = loc.admin1
            )
        }
    }
}
