package de.jendit.smartmirror.ui.composables

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.jendit.smartmirror.data.settings.TimeFormatMode
import de.jendit.smartmirror.data.weather.WeatherItem
import de.jendit.smartmirror.ui.theme.LocalMirrorVisuals
import de.jendit.smartmirror.ui.theme.SmartMirrorTheme
import de.jendit.smartmirror.utils.formatTemperature
import de.jendit.smartmirror.utils.formatTimeForSettings
import de.jendit.smartmirror.utils.localizedString
import de.jendit.smartmirror.utils.mapWeatherIcon
import de.jendit.smartmirror.utils.resolveLocale
import de.jendit.smartmirror.utils.wmoCodeToDescriptionRes
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun getTemperatureColor(temp: Double): Color {
    return LocalMirrorVisuals.current.temperatureColor(temp)
}

@Composable
fun WeatherItem(
    weatherItem: WeatherItem,
    isLarge: Boolean = false,
    alpha: Float = 1f,
    modifier: Modifier = Modifier
) {
    val displayStyle = LocalWidgetDisplayStyle.current
    val visuals = LocalMirrorVisuals.current
    val scale = displayStyle.scaleFactor
    val horizAlign = displayStyle.horizontalAlignment(defaultAlignment = Alignment.Start)
    val textAlign = displayStyle.textAlign(defaultTextAlign = TextAlign.Start)
    val locale = displayStyle.appLanguage.resolveLocale()
    val configLocales = LocalConfiguration.current.locales
    val systemLocale = if (!configLocales.isEmpty) configLocales[0] else Locale.getDefault()

    val effectiveAlpha = visuals.effectiveAlpha(alpha)
    val fontSize = ((if (isLarge) 30f else 16f) * scale).sp
    val iconSize = ((if (isLarge) 60f else 36f) * scale).dp
    val smallFontSize = ((if (isLarge) 18f else 12f) * scale).sp
    val fontWeight = if (isLarge) FontWeight.ExtraBold else FontWeight.Bold
    val bottomPadding = ((if (isLarge) 16f else 8f) * scale).dp
    val temperatureColor = getTemperatureColor(weatherItem.temp).copy(alpha = effectiveAlpha)

    val resolvedDescription = if (weatherItem.weatherCode >= 0) {
        localizedString(wmoCodeToDescriptionRes(weatherItem.weatherCode))
    } else {
        weatherItem.description
    }

    Column(
        modifier = modifier.padding(bottom = bottomPadding, start = 8.dp, end = 8.dp),
        horizontalAlignment = horizAlign
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = mapWeatherIcon(weatherItem.icon)),
                contentDescription = resolvedDescription,
                modifier = Modifier.size(iconSize),
                alpha = effectiveAlpha,
                colorFilter = visuals.weatherIconColorFilter
            )
            Spacer(modifier = Modifier.width((10f * scale).dp))
            Text(
                text = formatForecastTime(weatherItem.dt_txt, displayStyle.timeFormatMode, locale),
                style = TextStyle(
                    fontSize = smallFontSize,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = effectiveAlpha)
                )
            )
            Spacer(modifier = Modifier.width((10f * scale).dp))
            Text(
                text = displayStyle.temperatureUnit.formatTemperature(weatherItem.temp, systemLocale),
                style = TextStyle(
                    fontSize = fontSize,
                    fontWeight = fontWeight,
                    color = temperatureColor
                )
            )
            Spacer(modifier = Modifier.width((10f * scale).dp))
            Text(
                text = "${(weatherItem.pop * 100).toInt()}%",
                style = TextStyle(
                    fontSize = smallFontSize,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = effectiveAlpha)
                )
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = resolvedDescription,
            style = TextStyle(
                fontSize = smallFontSize,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = effectiveAlpha)
            ),
            textAlign = textAlign
        )
    }
}

private fun formatForecastTime(
    dateString: String,
    timeFormatMode: TimeFormatMode,
    locale: Locale
): String {
    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
    val dateTime = LocalDateTime.parse(dateString, formatter)
    return formatTimeForSettings(dateTime, timeFormatMode, locale)
}

@Preview(name = "Large WeatherItem", showBackground = true, backgroundColor = 0xFF000000, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun LargeWeatherItemPreview() {
    SmartMirrorTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            WeatherItem(
                weatherItem = WeatherItem(
                    dt_txt = "2023-06-15 14:00:00",
                    temp = 25.5,
                    pop = 0.1,
                    description = "Bewölkt",
                    icon = "02d"
                ),
                isLarge = true
            )
        }
    }
}

@Preview(name = "Regular WeatherItem", showBackground = true, backgroundColor = 0xFF000000, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun RegularWeatherItemPreview() {
    SmartMirrorTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            WeatherItem(
                weatherItem = WeatherItem(
                    dt_txt = "2023-06-15 17:00:00",
                    temp = 17.9,
                    pop = 0.3,
                    description = "Leichter Regen",
                    icon = "10d"
                ),
                isLarge = false
            )
        }
    }
}
