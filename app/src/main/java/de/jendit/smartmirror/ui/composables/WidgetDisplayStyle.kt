package de.jendit.smartmirror.ui.composables

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import de.jendit.smartmirror.data.settings.AppLanguage
import de.jendit.smartmirror.data.settings.NewsSourceMode
import de.jendit.smartmirror.data.settings.TemperatureUnit
import de.jendit.smartmirror.data.settings.TimeFormatMode
import de.jendit.smartmirror.data.settings.TransitProvider
import de.jendit.smartmirror.data.settings.ZoneColumn

@Immutable
data class WidgetDisplayStyle(
    val scaleFactor: Float = 1.0f,
    val zoneColumn: ZoneColumn? = null,
    val uiTickMillis: Long? = null,
    val showRelativeTransitTime: Boolean = true,
    val enableAnimations: Boolean = true,
    val weatherForecastCount: Int = 5,
    val newsVisibleCount: Int = 5,
    val newsRotationSeconds: Int = 60,
    val newsSource: NewsSourceMode = NewsSourceMode.TAGESSCHAU,
    val appLanguage: AppLanguage = AppLanguage.AUTO,
    val temperatureUnit: TemperatureUnit = TemperatureUnit.CELSIUS,
    val timeFormatMode: TimeFormatMode = TimeFormatMode.AUTO,
    val transitProvider: TransitProvider = TransitProvider.TRANSITOUS,
    val transitSelectedHeadsigns: Set<String> = emptySet()
) {
    fun horizontalAlignment(defaultAlignment: Alignment.Horizontal = Alignment.Start): Alignment.Horizontal {
        return when (zoneColumn) {
            ZoneColumn.START -> Alignment.Start
            ZoneColumn.CENTER -> Alignment.CenterHorizontally
            ZoneColumn.END -> Alignment.End
            null -> defaultAlignment
        }
    }

    fun textAlign(defaultTextAlign: TextAlign = TextAlign.Start): TextAlign {
        return when (zoneColumn) {
            ZoneColumn.START -> TextAlign.Start
            ZoneColumn.CENTER -> TextAlign.Center
            ZoneColumn.END -> TextAlign.End
            null -> defaultTextAlign
        }
    }
}

val LocalWidgetDisplayStyle = compositionLocalOf { WidgetDisplayStyle() }
