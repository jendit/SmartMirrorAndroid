package de.jendit.smartmirror.ui.composables.settings

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.jendit.smartmirror.R
import de.jendit.smartmirror.data.settings.MirrorSettings
import de.jendit.smartmirror.data.settings.WeatherForecastInterval
import de.jendit.smartmirror.data.weather.GeocodingItem
import de.jendit.smartmirror.utils.localizedString
import kotlinx.coroutines.delay

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
internal fun WeatherTabContent(
    draft: MirrorSettings,
    searchQuery: String,
    searchResults: List<GeocodingItem>,
    isSearching: Boolean,
    errorMessage: String?,
    onUpdateDraft: ((MirrorSettings) -> MirrorSettings) -> Unit,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onSelectLocation: (GeocodingItem) -> Unit
) {
    val palette = LocalDialogPalette.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val resultsRequester = remember { BringIntoViewRequester() }
    var scrollToResultsPending by remember { mutableStateOf(false) }
    val dismissKeyboard: () -> Unit = {
        focusManager.clearFocus()
        keyboardController?.hide()
    }
    val triggerSearch: () -> Unit = {
        dismissKeyboard()
        scrollToResultsPending = true
        onSearch()
    }

    LaunchedEffect(scrollToResultsPending, isSearching, searchResults, errorMessage) {
        if (!scrollToResultsPending || isSearching) return@LaunchedEffect
        if (searchResults.isNotEmpty() || !errorMessage.isNullOrBlank()) {
            delay(200)
            resultsRequester.bringIntoView()
            scrollToResultsPending = false
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeader(
            title = localizedString(R.string.weather_count_title),
            subtitle = localizedString(R.string.weather_count_subtitle)
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            (1..5).forEach { count ->
                ConfigFilterChip(
                    selected = draft.weatherForecastCount == count,
                    label = if (count == 1) {
                        localizedString(R.string.weather_count_one)
                    } else {
                        localizedString(R.string.weather_count_many, count)
                    },
                    tag = "WeatherCount_$count",
                    onClick = { onUpdateDraft { it.copy(weatherForecastCount = count) } }
                )
            }
        }

        HorizontalDivider(color = palette.border)

        SectionHeader(
            title = localizedString(R.string.weather_interval_title),
            subtitle = localizedString(R.string.weather_interval_subtitle)
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WeatherForecastInterval.entries.forEach { interval ->
                ConfigFilterChip(
                    selected = draft.weatherForecastInterval == interval,
                    label = localizedString(interval.labelRes),
                    tag = "WeatherInterval_${interval.name}",
                    onClick = { onUpdateDraft { it.copy(weatherForecastInterval = interval) } }
                )
            }
        }

        ConfigCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("WeatherAttributionCard")
        ) {
            Box(modifier = Modifier.padding(14.dp)) {
                OpenMeteoAttributionText()
            }
        }

        HorizontalDivider(color = palette.border)

        SectionHeader(
            title = localizedString(R.string.weather_location_title),
            subtitle = if (draft.weatherLat != null && draft.weatherLon != null) {
                localizedString(
                    R.string.weather_location_selected,
                    draft.weatherCityName.ifBlank { localizedString(R.string.weather_location_custom) },
                    draft.weatherLat,
                    draft.weatherLon
                )
            } else {
                localizedString(R.string.weather_location_empty)
            }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onQueryChange,
                label = { Text(localizedString(R.string.weather_search_label)) },
                placeholder = { Text(localizedString(R.string.weather_search_hint)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { triggerSearch() }),
                colors = configTextFieldColors(),
                modifier = Modifier
                    .weight(1f)
                    .testTag("WeatherCityQueryInput")
            )
            Button(
                onClick = triggerSearch,
                enabled = !isSearching,
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accent,
                    contentColor = palette.onAccent
                ),
                modifier = Modifier.testTag("WeatherSearchButton")
            ) {
                if (isSearching) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = palette.onAccent
                    )
                } else {
                    Text(localizedString(R.string.action_search), fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (!errorMessage.isNullOrBlank() || searchResults.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .bringIntoViewRequester(resultsRequester),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!errorMessage.isNullOrBlank()) {
                    Text(text = errorMessage, color = palette.errorText, fontSize = 14.sp)
                }

                if (searchResults.isNotEmpty()) {
                    Text(
                        text = localizedString(R.string.weather_results_label),
                        color = palette.secondaryText,
                        fontSize = 13.sp
                    )
                    searchResults.forEach { item ->
                        ConfigCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    dismissKeyboard()
                                    onSelectLocation(item)
                                }
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = item.displayLabel,
                                    color = palette.primaryText,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = localizedString(R.string.weather_coords_label, item.lat, item.lon),
                                    color = palette.secondaryText,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
