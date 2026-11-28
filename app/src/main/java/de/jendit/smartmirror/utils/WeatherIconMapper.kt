package de.jendit.smartmirror.utils

import androidx.annotation.StringRes
import de.jendit.smartmirror.R

fun mapWeatherIcon(iconCode: String): Int {
    return when (iconCode) {
        "01d" -> R.drawable.day_clear
        "01n" -> R.drawable.night_clear
        "02d" -> R.drawable.day_partial_cloud
        "02n" -> R.drawable.night_partial_cloud
        "03d", "03n" -> R.drawable.cloudy
        "04d", "04n" -> R.drawable.overcast
        "09d", "10d" -> R.drawable.day_rain
        "09n", "10n" -> R.drawable.night_rain
        "11d" -> R.drawable.day_rain_thunder
        "11n" -> R.drawable.night_rain_thunder
        "13d" -> R.drawable.day_snow
        "13n" -> R.drawable.night_snow
        "14d" -> R.drawable.day_sleet
        "14n" -> R.drawable.night_sleet
        "50d", "50n" -> R.drawable.fog
        else -> R.drawable.tornado
    }
}

fun wmoCodeToIconCode(wmoCode: Int, isDay: Boolean): String {
    val suffix = if (isDay) "d" else "n"
    return when (wmoCode) {
        0, 1 -> "01$suffix"
        2 -> "02$suffix"
        3 -> "04$suffix"
        45, 48 -> "50$suffix"
        51, 53, 55, 80, 81, 82 -> "09$suffix"
        56, 57, 66, 67 -> "14$suffix"
        71, 73, 75, 77, 85, 86 -> "13$suffix"
        61, 63, 65 -> "10$suffix"
        95, 96, 99 -> "11$suffix"
        else -> "03$suffix"
    }
}

@StringRes
fun wmoCodeToDescriptionRes(wmoCode: Int): Int {
    return when (wmoCode) {
        0 -> R.string.wmo_clear_sky
        1 -> R.string.wmo_mainly_clear
        2 -> R.string.wmo_partly_cloudy
        3 -> R.string.wmo_overcast
        45 -> R.string.wmo_fog
        48 -> R.string.wmo_rime_fog
        51 -> R.string.wmo_drizzle_light
        53 -> R.string.wmo_drizzle_moderate
        55 -> R.string.wmo_drizzle_dense
        56, 57 -> R.string.wmo_freezing_drizzle
        61 -> R.string.wmo_rain_slight
        63 -> R.string.wmo_rain_moderate
        65 -> R.string.wmo_rain_heavy
        66, 67 -> R.string.wmo_freezing_rain
        71 -> R.string.wmo_snow_slight
        73 -> R.string.wmo_snow_moderate
        75 -> R.string.wmo_snow_heavy
        77 -> R.string.wmo_snow_grains
        80 -> R.string.wmo_rain_showers_slight
        81 -> R.string.wmo_rain_showers_moderate
        82 -> R.string.wmo_rain_showers_violent
        85, 86 -> R.string.wmo_snow_showers
        95 -> R.string.wmo_thunderstorm
        96, 99 -> R.string.wmo_thunderstorm_hail
        else -> R.string.wmo_unknown
    }
}
