package de.jendit.smartmirror.utils

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import de.jendit.smartmirror.data.settings.AppLanguage
import de.jendit.smartmirror.data.settings.TemperatureUnit
import de.jendit.smartmirror.data.settings.TimeFormatMode
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlin.math.roundToInt

val LocalAppResources = compositionLocalOf<Resources?> { null }
val LocalAppLanguage = compositionLocalOf { AppLanguage.AUTO }

fun AppLanguage.resolveLocale(systemLocale: Locale = Locale.getDefault()): Locale {
    return when (this) {
        AppLanguage.AUTO -> systemLocale
        AppLanguage.DE -> Locale.GERMAN
        AppLanguage.EN -> Locale.ENGLISH
    }
}

fun resolveLocalizedResources(context: Context, appLanguage: AppLanguage): Resources {
    val targetLocale = appLanguage.resolveLocale()
    val config = Configuration(context.resources.configuration).apply {
        setLocale(targetLocale)
    }
    return context.createConfigurationContext(config).resources
}

@Composable
fun rememberLocalizedResources(appLanguage: AppLanguage): Resources {
    val context = LocalContext.current
    val systemLocale = context.resources.configuration.locales[0] ?: Locale.getDefault()
    return remember(context, appLanguage, systemLocale) {
        if (appLanguage == AppLanguage.AUTO) {
            context.resources
        } else {
            resolveLocalizedResources(context, appLanguage)
        }
    }
}

@Composable
fun localizedString(@StringRes id: Int, vararg formatArgs: Any): String {
    val res = LocalAppResources.current ?: LocalContext.current.resources
    return if (formatArgs.isEmpty()) {
        res.getString(id)
    } else {
        res.getString(id, *formatArgs)
    }
}

fun TimeFormatMode.uses24HourFormat(locale: Locale = Locale.getDefault()): Boolean {
    return when (this) {
        TimeFormatMode.HOUR_24 -> true
        TimeFormatMode.HOUR_12 -> false
        TimeFormatMode.AUTO -> {
            val country = locale.country.uppercase(Locale.ROOT)
            val lang = locale.language.lowercase(Locale.ROOT)
            // US, AU, CA (English), PH, etc. typically use 12-hour clocks; most others use 24h
            !(lang == "en" && country in setOf("US", "CA", "AU", "NZ", "PH", "IN"))
        }
    }
}

fun formatTimeForSettings(
    time: LocalTime,
    timeFormatMode: TimeFormatMode,
    locale: Locale = Locale.getDefault()
): String {
    val pattern = if (timeFormatMode.uses24HourFormat(locale)) "HH:mm" else "h:mm a"
    return time.format(DateTimeFormatter.ofPattern(pattern, locale))
}

fun formatTimeForSettings(
    dateTime: ZonedDateTime,
    timeFormatMode: TimeFormatMode,
    locale: Locale = Locale.getDefault()
): String {
    return formatTimeForSettings(dateTime.toLocalTime(), timeFormatMode, locale)
}

fun formatTimeForSettings(
    dateTime: LocalDateTime,
    timeFormatMode: TimeFormatMode,
    locale: Locale = Locale.getDefault()
): String {
    return formatTimeForSettings(dateTime.toLocalTime(), timeFormatMode, locale)
}

fun formatDateForLocale(date: LocalDate, locale: Locale): String {
    val pattern = if (locale.language.lowercase(Locale.ROOT) == "de") {
        "dd. MMMM yyyy"
    } else {
        "MMMM d, yyyy"
    }
    return date.format(DateTimeFormatter.ofPattern(pattern, locale))
}

private val FAHRENHEIT_COUNTRIES = setOf("US", "BS", "BZ", "KY", "PW", "FM", "MH", "LR")

/**
 * Resolves [TemperatureUnit.AUTO] using the Unicode measurement-unit extension (`-u-mu-*`,
 * set by Android 14+ Regional Preferences) with a fallback to the system locale's country.
 */
fun TemperatureUnit.resolveEffectiveUnit(systemLocale: Locale = Locale.getDefault()): TemperatureUnit {
    return when (this) {
        TemperatureUnit.CELSIUS -> TemperatureUnit.CELSIUS
        TemperatureUnit.FAHRENHEIT -> TemperatureUnit.FAHRENHEIT
        TemperatureUnit.AUTO -> {
            when (systemLocale.getUnicodeLocaleType("mu")?.lowercase(Locale.ROOT)) {
                "celsius" -> TemperatureUnit.CELSIUS
                "fahrenhe", "fahrenheit" -> TemperatureUnit.FAHRENHEIT
                else -> {
                    val country = systemLocale.country.uppercase(Locale.ROOT)
                    if (country in FAHRENHEIT_COUNTRIES) {
                        TemperatureUnit.FAHRENHEIT
                    } else {
                        TemperatureUnit.CELSIUS
                    }
                }
            }
        }
    }
}

fun TemperatureUnit.convertFromCelsius(
    celsius: Double,
    systemLocale: Locale = Locale.getDefault()
): Double {
    return when (resolveEffectiveUnit(systemLocale)) {
        TemperatureUnit.CELSIUS -> celsius
        TemperatureUnit.FAHRENHEIT -> (celsius * 9.0 / 5.0) + 32.0
        TemperatureUnit.AUTO -> celsius
    }
}

fun TemperatureUnit.formatTemperature(
    celsius: Double,
    systemLocale: Locale = Locale.getDefault()
): String {
    val effectiveUnit = resolveEffectiveUnit(systemLocale)
    val value = effectiveUnit.convertFromCelsius(celsius, systemLocale).roundToInt()
    val suffix = when (effectiveUnit) {
        TemperatureUnit.CELSIUS -> "°C"
        TemperatureUnit.FAHRENHEIT -> "°F"
        TemperatureUnit.AUTO -> "°C"
    }
    return "$value$suffix"
}
