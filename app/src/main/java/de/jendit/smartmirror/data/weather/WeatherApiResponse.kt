package de.jendit.smartmirror.data.weather

data class OpenMeteoForecastResponse(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val utc_offset_seconds: Int = 0,
    val timezone: String = "",
    val hourly: OpenMeteoHourly? = null
)

data class OpenMeteoHourly(
    val time: List<String> = emptyList(),
    val temperature_2m: List<Double?> = emptyList(),
    val precipitation_probability: List<Int?> = emptyList(),
    val weather_code: List<Int?> = emptyList(),
    val is_day: List<Int?> = emptyList()
)

data class OpenMeteoGeocodingResponse(
    val results: List<OpenMeteoLocation>? = null
)

data class OpenMeteoLocation(
    val id: Long = 0L,
    val name: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val country_code: String = "",
    val country: String? = null,
    val admin1: String? = null
)

data class WeatherItem(
    val dt_txt: String,
    val temp: Double,
    val pop: Double,
    val description: String,
    val icon: String,
    val weatherCode: Int = -1,
    val isDay: Boolean = true
)

data class GeocodingItem(
    val name: String,
    val local_names: Map<String, String>? = null,
    val lat: Double,
    val lon: Double,
    val country: String = "",
    val state: String? = null
) {
    val localizedName: String
        get() = local_names?.values?.firstOrNull { it.isNotBlank() } ?: name

    val displayLabel: String
        get() = listOfNotNull(
            localizedName,
            state?.takeIf { it.isNotBlank() },
            country.takeIf { it.isNotBlank() }
        ).joinToString(", ")
}
