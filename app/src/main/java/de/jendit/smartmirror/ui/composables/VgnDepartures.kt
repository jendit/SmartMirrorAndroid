package de.jendit.smartmirror.ui.composables

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.jendit.smartmirror.R
import de.jendit.smartmirror.data.settings.DirectionFilter
import de.jendit.smartmirror.data.settings.TimeFormatMode
import de.jendit.smartmirror.data.settings.TransitProvider
import de.jendit.smartmirror.data.settings.ZoneColumn
import de.jendit.smartmirror.data.vgn.Abfahrt
import de.jendit.smartmirror.data.vgn.VgnData
import de.jendit.smartmirror.data.vgn.VgnRepository
import de.jendit.smartmirror.ui.theme.LocalMirrorVisuals
import de.jendit.smartmirror.ui.theme.SmartMirrorTheme
import de.jendit.smartmirror.utils.formatTimeForSettings
import de.jendit.smartmirror.utils.localizedString
import de.jendit.smartmirror.utils.resolveLocale
import de.jendit.smartmirror.viewmodel.VgnViewModel
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class TransitSectionData(
    val title: String,
    val departures: List<Abfahrt>
)

fun buildTransitousSections(
    departures: List<Abfahrt>,
    selectedHeadsigns: Set<String>
): List<TransitSectionData> {
    val withHeadsigns = departures.filter { it.Richtungstext.isNotBlank() }
    if (withHeadsigns.isEmpty()) return emptyList()

    val grouped = withHeadsigns.groupBy { it.Richtungstext.trim() }

    val targetHeadsigns = if (selectedHeadsigns.isNotEmpty()) {
        val normalizedSelected = selectedHeadsigns.map { it.trim() }
        val matching = normalizedSelected.filter { it in grouped.keys }
        matching.ifEmpty { normalizedSelected.take(2) }
    } else {
        grouped.entries
            .sortedByDescending { it.value.size }
            .take(2)
            .map { it.key }
    }

    val maxItemsPerSection = if (targetHeadsigns.size <= 1) 3 else 2
    return targetHeadsigns.map { headsign ->
        TransitSectionData(
            title = headsign,
            departures = grouped[headsign].orEmpty().take(maxItemsPerSection)
        )
    }
}

fun extractShortIncidentInfo(incidents: List<String>, lineName: String = "U1"): String? {
    return extractShortIncidentInfo(incidents, setOf(lineName))
}

fun extractShortIncidentInfo(incidents: List<String>, selectedLines: Set<String>): String? {
    if (incidents.isEmpty()) return null

    val matching = if (selectedLines.isEmpty()) {
        incidents.firstOrNull()
    } else {
        incidents.firstOrNull { incident ->
            selectedLines.any { lineName ->
                incident.contains("Linie $lineName") ||
                    incident.contains("Line $lineName") ||
                    incident.contains(" $lineName ")
            }
        }
    } ?: return null

    val beforeColon = matching.substringBefore(":").trim()
    return if (beforeColon.isNotBlank() && beforeColon.length < matching.length) {
        beforeColon
    } else {
        matching.take(30).trim()
    }
}

fun formatDirectionHeader(richtungstext: String): String {
    val text = richtungstext.trim()
    return if (text.startsWith("Richtung", ignoreCase = true)) {
        text
    } else {
        "Richtung $text"
    }
}

@Composable
fun localizedDirectionHeader(destination: String): String {
    val text = destination.trim()
    if (text.startsWith("Richtung", ignoreCase = true) ||
        text.startsWith("To ", ignoreCase = true)
    ) {
        return text
    }
    return localizedString(R.string.transit_direction_prefix, text)
}

fun resolveTransitIcon(departures: List<Abfahrt>): Pair<Int, Boolean> {
    val products = departures
        .map { it.Produkt.trim().lowercase() }
        .filter { it.isNotEmpty() }
        .distinct()

    if (products.isEmpty()) {
        return R.drawable.bus1 to true
    }
    if (products.size > 1) {
        return R.drawable.ic_transit to false
    }
    return when (products.first()) {
        "bus" -> R.drawable.bus1 to true
        "tram" -> R.drawable.ic_tram to false
        "ubahn", "u-bahn" -> R.drawable.ic_subway to false
        "sbahn", "s-bahn", "rbahn", "bahn" -> R.drawable.ic_train to false
        else -> R.drawable.ic_transit to false
    }
}

fun formatStopHeaderLabel(
    stopName: String,
    selectedLines: Set<String>,
    singleLineTemplate: String = "Linie %1\$s"
): String {
    val cleanStop = stopName.trim()
    val linesPart = when {
        selectedLines.size == 1 -> String.format(singleLineTemplate, selectedLines.first())
        selectedLines.size > 1 -> selectedLines.sorted().joinToString(", ")
        else -> ""
    }
    return listOf(cleanStop, linesPart)
        .filter { it.isNotBlank() }
        .joinToString(" · ")
}

fun formatDepartureRowText(
    linePrefix: String,
    formattedTime: String,
    timeDifference: String,
    showRelativeTime: Boolean
): String {
    return if (showRelativeTime) {
        "$linePrefix$formattedTime ($timeDifference)"
    } else {
        "$linePrefix$formattedTime"
    }
}

@Composable
fun VgnDepartures(viewModel: VgnViewModel, modifier: Modifier = Modifier) {
    val departures by viewModel.departures.collectAsState()
    val incidents by viewModel.incidents.collectAsState()
    val config by viewModel.displayConfig.collectAsState()

    val displayStyle = LocalWidgetDisplayStyle.current
    val visuals = LocalMirrorVisuals.current
    val scale = displayStyle.scaleFactor
    val horizAlign = displayStyle.horizontalAlignment(defaultAlignment = Alignment.End)
    val isLeftAligned = displayStyle.zoneColumn == ZoneColumn.START

    val incidentNotice = remember(incidents, config.selectedLines) {
        extractShortIncidentInfo(incidents, config.selectedLines)
    }

    val sections = if (config.provider == TransitProvider.TRANSITOUS) {
        remember(departures, config.selectedHeadsigns) {
            buildTransitousSections(departures, config.selectedHeadsigns)
        }
    } else {
        val maxItemsPerSection = if (config.directionFilter == DirectionFilter.BOTH) 2 else 3
        val r1Departures = remember(departures, maxItemsPerSection) {
            departures.filter { it.Richtung == "Richtung1" }.take(maxItemsPerSection)
        }
        val r2Departures = remember(departures, maxItemsPerSection) {
            departures.filter { it.Richtung == "Richtung2" }.take(maxItemsPerSection)
        }
        val defaultD1 = localizedString(R.string.transit_direction_1_default)
        val defaultD2 = localizedString(R.string.transit_direction_2_default)
        val r1Title = r1Departures.firstOrNull()?.Richtungstext
            ?.takeIf { it.isNotBlank() }
            ?: config.direction1Fallback.ifBlank { defaultD1 }
        val r2Title = r2Departures.firstOrNull()?.Richtungstext
            ?.takeIf { it.isNotBlank() }
            ?: config.direction2Fallback.ifBlank { defaultD2 }

        buildList {
            if (config.directionFilter == DirectionFilter.BOTH || config.directionFilter == DirectionFilter.DIRECTION_1) {
                add(TransitSectionData(title = r1Title, departures = r1Departures))
            }
            if (config.directionFilter == DirectionFilter.BOTH || config.directionFilter == DirectionFilter.DIRECTION_2) {
                add(TransitSectionData(title = r2Title, departures = r2Departures))
            }
        }
    }

    val (iconRes, flipHorizontally) = remember(departures) {
        resolveTransitIcon(departures)
    }
    val showLinePrefix = config.selectedLines.size != 1
    val lineTemplate = localizedString(R.string.transit_line_prefix, "%1\$s")
    val headerLabel = remember(config.stopName, config.selectedLines, lineTemplate) {
        formatStopHeaderLabel(config.stopName, config.selectedLines, lineTemplate)
    }
    val headerAlpha = visuals.effectiveAlpha(0.8f)

    Column(modifier = modifier, horizontalAlignment = horizAlign) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (isLeftAligned) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = "Transit Icon",
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier
                        .size(((if (flipHorizontally) 56f else 40f) * scale).dp)
                        .graphicsLayer(scaleX = if (flipHorizontally) -1f else 1f)
                )
                if (config.showStopHeader && headerLabel.isNotBlank()) {
                    Text(
                        text = headerLabel,
                        style = TextStyle(
                            fontSize = (13f * scale).sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = headerAlpha)
                        ),
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            } else {
                if (config.showStopHeader && headerLabel.isNotBlank()) {
                    Text(
                        text = headerLabel,
                        style = TextStyle(
                            fontSize = (13f * scale).sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = headerAlpha)
                        ),
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = "Transit Icon",
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier
                        .size(((if (flipHorizontally) 56f else 40f) * scale).dp)
                        .graphicsLayer(scaleX = if (flipHorizontally) -1f else 1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
        }
        Spacer(modifier = Modifier.height((4f * scale).dp))

        if (sections.isEmpty()) {
            Text(
                text = localizedString(R.string.transit_no_departures),
                textAlign = displayStyle.textAlign(defaultTextAlign = TextAlign.End),
                style = TextStyle(
                    fontSize = (12f * scale).sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = visuals.effectiveAlpha(0.7f))
                ),
                modifier = Modifier.padding(vertical = 2.dp, horizontal = 8.dp)
            )
        } else {
            sections.forEachIndexed { index, section ->
                if (index > 0) {
                    Spacer(modifier = Modifier.height((10f * scale).dp))
                }
                DepartureSection(
                    title = localizedDirectionHeader(section.title),
                    departures = section.departures,
                    incidentNotice = incidentNotice,
                    showLinePrefix = showLinePrefix
                )
            }
        }
    }
}

@Composable
fun DepartureSection(
    title: String,
    departures: List<Abfahrt>,
    incidentNotice: String?,
    showLinePrefix: Boolean = false
) {
    val displayStyle = LocalWidgetDisplayStyle.current
    val visuals = LocalMirrorVisuals.current
    val scale = displayStyle.scaleFactor
    val horizAlign = displayStyle.horizontalAlignment(defaultAlignment = Alignment.End)
    val textAlign = displayStyle.textAlign(defaultTextAlign = TextAlign.End)
    val emptyAlpha = visuals.effectiveAlpha(0.7f)

    Column(horizontalAlignment = horizAlign) {
        Text(
            text = title,
            textAlign = textAlign,
            style = TextStyle(
                fontSize = (14f * scale).sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            ),
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))

        if (departures.isNotEmpty()) {
            departures.forEach { departure ->
                DynamicDepartureItem(
                    departure = departure,
                    showLinePrefix = showLinePrefix
                )
            }
        } else {
            val emptyText = if (!incidentNotice.isNullOrBlank()) {
                incidentNotice
            } else {
                localizedString(R.string.transit_no_departures)
            }
            Text(
                text = emptyText,
                textAlign = textAlign,
                style = TextStyle(
                    fontSize = (12f * scale).sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = emptyAlpha)
                ),
                modifier = Modifier.padding(vertical = 2.dp, horizontal = 8.dp)
            )
        }
    }
}

@Composable
fun DynamicDepartureItem(
    departure: Abfahrt,
    showLinePrefix: Boolean = false
) {
    val displayStyle = LocalWidgetDisplayStyle.current
    val scale = displayStyle.scaleFactor
    val textAlign = displayStyle.textAlign(defaultTextAlign = TextAlign.End)
    val externalTick = displayStyle.uiTickMillis
    val locale = displayStyle.appLanguage.resolveLocale()

    var fallbackCurrentTime by remember { mutableLongStateOf(System.currentTimeMillis()) }

    if (externalTick == null && displayStyle.showRelativeTransitTime) {
        LaunchedEffect(Unit) {
            while (true) {
                delay(15_000L)
                fallbackCurrentTime = System.currentTimeMillis()
            }
        }
    }

    val effectiveTimeMillis = externalTick ?: fallbackCurrentTime

    val formattedTime = remember(departure.AbfahrtszeitIst, displayStyle.timeFormatMode, locale) {
        formatDepartureTime(departure.AbfahrtszeitIst, displayStyle.timeFormatMode, locale)
    }
    val timeDifference = if (displayStyle.showRelativeTransitTime) {
        localizedTimeDifference(departure.AbfahrtszeitIst, effectiveTimeMillis)
    } else {
        ""
    }

    val linePrefix = if (showLinePrefix && departure.Linienname.isNotBlank()) {
        "${departure.Linienname} · "
    } else {
        ""
    }

    Row(
        modifier = Modifier
            .wrapContentWidth()
            .padding(vertical = (4f * scale).dp, horizontal = 8.dp)
    ) {
        Text(
            text = formatDepartureRowText(
                linePrefix = linePrefix,
                formattedTime = formattedTime,
                timeDifference = timeDifference,
                showRelativeTime = displayStyle.showRelativeTransitTime
            ),
            textAlign = textAlign,
            style = TextStyle(
                fontSize = (16f * scale).sp,
                color = MaterialTheme.colorScheme.onBackground
            )
        )
    }
}

fun formatDepartureTime(departureTime: String): String {
    val dateTime = ZonedDateTime.parse(departureTime)
    return dateTime.format(DateTimeFormatter.ofPattern("HH:mm"))
}

fun formatDepartureTime(
    departureTime: String,
    timeFormatMode: TimeFormatMode,
    locale: Locale = Locale.getDefault()
): String {
    val localDateTime = ZonedDateTime.parse(departureTime)
        .withZoneSameInstant(ZoneId.systemDefault())
    return formatTimeForSettings(localDateTime, timeFormatMode, locale)
}

@Composable
private fun localizedTimeDifference(departureTime: String, currentTime: Long): String {
    val departureDateTime = ZonedDateTime.parse(departureTime)
    val currentDateTime =
        ZonedDateTime.ofInstant(java.time.Instant.ofEpochMilli(currentTime), ZoneId.systemDefault())

    val duration = Duration.between(currentDateTime, departureDateTime)

    return when {
        duration.isNegative -> localizedString(R.string.transit_departed)
        duration.toMinutes() < 1 -> localizedString(R.string.transit_now)
        duration.toMinutes() < 60 -> localizedString(R.string.transit_minutes, duration.toMinutes().toInt())
        else -> localizedString(
            R.string.transit_hours_minutes,
            duration.toHours().toInt(),
            duration.toMinutesPart()
        )
    }
}

fun calculateTimeDifference(departureTime: String, currentTime: Long): String {
    val departureDateTime = ZonedDateTime.parse(departureTime)
    val currentDateTime =
        ZonedDateTime.ofInstant(java.time.Instant.ofEpochMilli(currentTime), ZoneId.systemDefault())

    val duration = Duration.between(currentDateTime, departureDateTime)

    return when {
        duration.isNegative -> "departed"
        duration.toMinutes() < 1 -> "now"
        duration.toMinutes() < 60 -> "${duration.toMinutes()} min"
        else -> "${duration.toHours()} h ${duration.toMinutesPart()} min"
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun VgnDeparturesPreview() {
    val sampleDeparture1 = Abfahrt(
        Linienname = "U1",
        Haltepunkt = "HBF:1",
        Richtung = "Richtung1",
        Richtungstext = "Fürth Hardhöhe",
        AbfahrtszeitSoll = "2026-10-18T16:17:00+02:00",
        AbfahrtszeitIst = "2026-10-18T16:18:32+02:00",
        Produkt = "UBahn"
    )

    val sampleDeparture2 = Abfahrt(
        Linienname = "U1",
        Haltepunkt = "HBF:1",
        Richtung = "Richtung1",
        Richtungstext = "Fürth Hardhöhe",
        AbfahrtszeitSoll = "2026-10-18T16:37:00+02:00",
        AbfahrtszeitIst = "2026-10-18T16:37:00+02:00",
        Produkt = "UBahn"
    )

    val mockRepository = object : VgnRepository() {
        override suspend fun getVgnData(stopId: Int, timespanMinutes: Int): VgnData {
            return VgnData(
                departures = listOf(sampleDeparture1, sampleDeparture2),
                incidents = listOf(
                    "Gleisarbeiten Plärrer: Linie U2 fährt mit Verspätung.",
                    "Wartungsarbeiten Hauptbahnhof: Auf Linie U1 Richtung Fürth Hardhöhe Verzögerungen möglich."
                )
            )
        }
    }

    val mockViewModel = VgnViewModel(repository = mockRepository)

    SmartMirrorTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            VgnDepartures(viewModel = mockViewModel)
        }
    }
}

@Preview(name = "VGN Departures Empty State", showBackground = true, backgroundColor = 0xFF000000, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun VgnDeparturesEmptyPreview() {
    val mockRepository = object : VgnRepository() {
        override suspend fun getVgnData(stopId: Int, timespanMinutes: Int): VgnData {
            return VgnData(
                departures = emptyList(),
                incidents = emptyList()
            )
        }
    }

    SmartMirrorTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            VgnDepartures(viewModel = VgnViewModel(mockRepository))
        }
    }
}
