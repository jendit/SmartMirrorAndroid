package de.jendit.smartmirror.ui.composables

import android.content.res.Configuration
import de.jendit.smartmirror.utils.debugLog
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.jendit.smartmirror.R
import de.jendit.smartmirror.data.weather.WeatherItem
import de.jendit.smartmirror.ui.theme.LocalMirrorVisuals
import de.jendit.smartmirror.ui.theme.SmartMirrorTheme
import de.jendit.smartmirror.utils.localizedString
import de.jendit.smartmirror.viewmodel.WeatherViewModel

@Composable
fun Weather(viewModel: WeatherViewModel, modifier: Modifier = Modifier) {
    val collectedState by viewModel.weather.collectAsState()
    val weatherItems = collectedState.ifEmpty { viewModel.weather.value }
    debugLog("Weather", "Composable recomposed. Weather items: $weatherItems")
    WeatherContent(weatherItems = weatherItems, modifier = modifier)
}

@Composable
fun WeatherContent(
    weatherItems: List<WeatherItem>,
    modifier: Modifier = Modifier,
    maxItems: Int? = null
) {
    val displayStyle = LocalWidgetDisplayStyle.current
    val visuals = LocalMirrorVisuals.current
    val scale = displayStyle.scaleFactor
    val horizAlign = displayStyle.horizontalAlignment(defaultAlignment = Alignment.Start)
    val forecastLimit = (maxItems ?: displayStyle.weatherForecastCount).coerceIn(1, 5)

    Box(modifier = modifier) {
        if (weatherItems.isEmpty()) {
            debugLog("Weather", "No weather data available")
            Text(
                text = localizedString(R.string.weather_no_data),
                style = TextStyle(
                    fontSize = (16f * scale).sp,
                    color = MaterialTheme.colorScheme.onBackground
                ),
                modifier = Modifier.padding(16.dp)
            )
        } else {
            debugLog("Weather", "Displaying weather data")
            Column(
                modifier = modifier,
                horizontalAlignment = horizAlign
            ) {
                weatherItems.take(forecastLimit).forEachIndexed { index, weatherItem ->
                    val baseAlpha = when (index) {
                        0 -> 1.0f
                        1 -> 0.85f
                        2 -> 0.70f
                        3 -> 0.55f
                        4 -> 0.40f
                        else -> 0.40f
                    }
                    WeatherItem(
                        weatherItem = weatherItem,
                        isLarge = index == 0,
                        alpha = visuals.effectiveAlpha(baseAlpha)
                    )
                }
            }
        }
    }
}

@Preview(name = "Weather Preview", showBackground = true, backgroundColor = 0xFF000000, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun WeatherPreview() {
    val sampleItems = listOf(
        WeatherItem(
            dt_txt = "2025-06-15 12:00:00",
            temp = 28.0,
            pop = 0.0,
            description = "Sonnig & heiß",
            icon = "01d"
        ),
        WeatherItem(
            dt_txt = "2025-06-15 15:00:00",
            temp = 21.0,
            pop = 0.1,
            description = "Leicht bewölkt",
            icon = "02d"
        ),
        WeatherItem(
            dt_txt = "2025-06-15 18:00:00",
            temp = 14.0,
            pop = 0.6,
            description = "Mäßiger Regen",
            icon = "10d"
        ),
        WeatherItem(
            dt_txt = "2025-06-15 21:00:00",
            temp = 5.0,
            pop = 0.8,
            description = "Gewitter",
            icon = "11d"
        ),
        WeatherItem(
            dt_txt = "2025-06-16 00:00:00",
            temp = -3.0,
            pop = 0.9,
            description = "Schneefall",
            icon = "13d"
        )
    )

    SmartMirrorTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            WeatherContent(weatherItems = sampleItems)
        }
    }
}
