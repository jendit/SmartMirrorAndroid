package de.jendit.smartmirror.ui.composables.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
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
import de.jendit.smartmirror.data.settings.DirectionFilter
import de.jendit.smartmirror.data.settings.MirrorSettings
import de.jendit.smartmirror.data.settings.TransitProvider
import de.jendit.smartmirror.data.vgn.TransitousStop
import de.jendit.smartmirror.data.vgn.VgnStop
import de.jendit.smartmirror.utils.localizedString
import de.jendit.smartmirror.viewmodel.VgnLineOption
import kotlinx.coroutines.delay

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
internal fun TransitTabContent(
    draft: MirrorSettings,
    searchQuery: String,
    vgnResults: List<VgnStop>,
    transitousResults: List<TransitousStop>,
    isSearching: Boolean,
    errorMessage: String?,
    availableLines: List<VgnLineOption>,
    availableHeadsigns: List<String>,
    isLoadingStopDetails: Boolean,
    onUpdateDraft: ((MirrorSettings) -> MirrorSettings) -> Unit,
    onSelectProvider: (TransitProvider) -> Unit,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onSelectVgnStop: (VgnStop) -> Unit,
    onSelectTransitousStop: (TransitousStop) -> Unit,
    onSelectAllLines: () -> Unit,
    onToggleLine: (String) -> Unit,
    onSelectAllHeadsigns: () -> Unit,
    onToggleHeadsign: (String) -> Unit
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
    var manualLineInput by remember { mutableStateOf("") }
    val isTransitous = draft.transitProvider == TransitProvider.TRANSITOUS
    val hasSearchResults = (isTransitous && transitousResults.isNotEmpty()) || (!isTransitous && vgnResults.isNotEmpty())

    LaunchedEffect(scrollToResultsPending, isSearching, hasSearchResults, transitousResults, vgnResults, errorMessage) {
        if (!scrollToResultsPending || isSearching) return@LaunchedEffect
        if (hasSearchResults || !errorMessage.isNullOrBlank()) {
            delay(200)
            resultsRequester.bringIntoView()
            scrollToResultsPending = false
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeader(
            title = localizedString(R.string.transit_provider_title),
            subtitle = localizedString(R.string.transit_provider_subtitle)
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TransitProvider.entries.forEach { provider ->
                ConfigFilterChip(
                    selected = draft.transitProvider == provider,
                    label = localizedString(provider.labelRes),
                    tag = "TransitProvider_${provider.name}",
                    onClick = { onSelectProvider(provider) }
                )
            }
        }

        ConfigCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("TransitAttributionCard")
        ) {
            Box(modifier = Modifier.padding(14.dp)) {
                TransitAttributionText(isTransitous = isTransitous)
            }
        }

        HorizontalDivider(color = palette.border)

        val stopSubtitle = when {
            isTransitous && draft.transitStopId.isNotBlank() ->
                localizedString(R.string.transit_stop_active, draft.transitStopName, draft.transitStopId)
            !isTransitous && draft.vgnStopId != null ->
                localizedString(R.string.transit_stop_active, draft.vgnStopName, "VGN #${draft.vgnStopId}")
            isTransitous ->
                localizedString(R.string.transit_stop_empty_transitous)
            else ->
                localizedString(R.string.transit_stop_empty_vgn)
        }

        SectionHeader(
            title = localizedString(R.string.transit_stop_title),
            subtitle = stopSubtitle
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onQueryChange,
                label = { Text(localizedString(R.string.transit_stop_label)) },
                placeholder = {
                    Text(
                        localizedString(
                            if (isTransitous) R.string.transit_stop_hint_transitous
                            else R.string.transit_stop_hint_vgn
                        )
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { triggerSearch() }),
                colors = configTextFieldColors(),
                modifier = Modifier
                    .weight(1f)
                    .testTag("VgnStopQueryInput")
            )
            Button(
                onClick = triggerSearch,
                enabled = !isSearching,
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accent,
                    contentColor = palette.onAccent
                ),
                modifier = Modifier.testTag("VgnSearchButton")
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

        if (!errorMessage.isNullOrBlank() || hasSearchResults) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .bringIntoViewRequester(resultsRequester),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!errorMessage.isNullOrBlank()) {
                    Text(text = errorMessage, color = palette.errorText, fontSize = 14.sp)
                }

                if (isTransitous && transitousResults.isNotEmpty()) {
                    Text(
                        text = localizedString(R.string.transit_results_label),
                        color = palette.secondaryText,
                        fontSize = 13.sp
                    )
                    transitousResults.take(10).forEach { stop ->
                        ConfigCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    dismissKeyboard()
                                    onSelectTransitousStop(stop)
                                }
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = stop.name,
                                    color = palette.primaryText,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                if (stop.subtitle.isNotBlank()) {
                                    Text(
                                        text = stop.subtitle,
                                        color = palette.secondaryText,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                } else if (!isTransitous && vgnResults.isNotEmpty()) {
                    Text(
                        text = localizedString(R.string.transit_results_label),
                        color = palette.secondaryText,
                        fontSize = 13.sp
                    )
                    vgnResults.take(10).forEach { stop ->
                        ConfigCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    dismissKeyboard()
                                    onSelectVgnStop(stop)
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stop.Haltestellenname,
                                        color = palette.primaryText,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    val subtitleParts = buildList {
                                        add("VGN #${stop.VGNKennung}")
                                        if (!stop.Produkte.isNullOrBlank()) add(stop.Produkte)
                                    }
                                    Text(
                                        text = subtitleParts.joinToString(" · "),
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

        val hasActiveStop = if (isTransitous) draft.transitStopId.isNotBlank() else draft.vgnStopId != null
        val selectedLines = draft.activeTransitSelectedLines

        if (hasActiveStop) {
            HorizontalDivider(color = palette.border)

            SectionHeader(
                title = localizedString(R.string.transit_lines_title),
                subtitle = localizedString(R.string.transit_lines_subtitle)
            )

            if (isLoadingStopDetails) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = palette.accent
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        localizedString(R.string.transit_lines_loading),
                        color = palette.secondaryText,
                        fontSize = 13.sp
                    )
                }
            }

            val allKnownLineNames = remember(availableLines, selectedLines) {
                val discovered = availableLines.associateBy { it.lineName }
                val combined = (availableLines.map { it.lineName } + selectedLines).distinct().sorted()
                combined.map { name -> discovered[name] ?: VgnLineOption(name, "") }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ConfigFilterChip(
                    selected = selectedLines.isEmpty(),
                    label = localizedString(R.string.transit_lines_all),
                    onClick = onSelectAllLines
                )
                allKnownLineNames.forEach { option ->
                    val label = if (option.product.isNotBlank()) {
                        "${option.lineName} (${option.product})"
                    } else {
                        option.lineName
                    }
                    ConfigFilterChip(
                        selected = option.lineName in selectedLines,
                        label = label,
                        onClick = { onToggleLine(option.lineName) }
                    )
                }
            }

            val addManualLine: () -> Unit = {
                val cleaned = manualLineInput.trim()
                if (cleaned.isNotEmpty()) {
                    if (cleaned !in selectedLines) {
                        onToggleLine(cleaned)
                    }
                    manualLineInput = ""
                }
                dismissKeyboard()
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = manualLineInput,
                    onValueChange = { manualLineInput = it },
                    label = { Text(localizedString(R.string.transit_line_manual_label)) },
                    placeholder = { Text(localizedString(R.string.transit_line_manual_hint)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { addManualLine() }),
                    colors = configTextFieldColors(),
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = addManualLine,
                    border = BorderStroke(1.dp, palette.border),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.primaryText)
                ) {
                    Text(localizedString(R.string.action_add))
                }
            }

            HorizontalDivider(color = palette.border)

            if (isTransitous) {
                SectionHeader(
                    title = localizedString(R.string.transit_directions_title),
                    subtitle = localizedString(R.string.transit_directions_subtitle_transitous)
                )

                val knownHeadsigns = remember(availableHeadsigns, draft.transitSelectedHeadsigns) {
                    (availableHeadsigns + draft.transitSelectedHeadsigns).distinct()
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ConfigFilterChip(
                        selected = draft.transitSelectedHeadsigns.isEmpty(),
                        label = localizedString(R.string.transit_headsigns_auto),
                        onClick = onSelectAllHeadsigns
                    )
                    knownHeadsigns.forEach { headsign ->
                        ConfigFilterChip(
                            selected = headsign in draft.transitSelectedHeadsigns,
                            label = headsign,
                            onClick = { onToggleHeadsign(headsign) }
                        )
                    }
                }
            } else {
                SectionHeader(
                    title = localizedString(R.string.transit_directions_title),
                    subtitle = localizedString(R.string.transit_directions_subtitle_vgn)
                )

                DirectionOptionRow(
                    selected = draft.vgnDirectionFilter == DirectionFilter.BOTH,
                    label = localizedString(R.string.transit_dir_both),
                    onClick = { onUpdateDraft { it.copy(vgnDirectionFilter = DirectionFilter.BOTH) } }
                )
                DirectionOptionRow(
                    selected = draft.vgnDirectionFilter == DirectionFilter.DIRECTION_1,
                    label = localizedString(R.string.transit_dir_one, draft.vgnDirection1Fallback),
                    onClick = { onUpdateDraft { it.copy(vgnDirectionFilter = DirectionFilter.DIRECTION_1) } }
                )
                DirectionOptionRow(
                    selected = draft.vgnDirectionFilter == DirectionFilter.DIRECTION_2,
                    label = localizedString(R.string.transit_dir_two, draft.vgnDirection2Fallback),
                    onClick = { onUpdateDraft { it.copy(vgnDirectionFilter = DirectionFilter.DIRECTION_2) } }
                )
            }

            ModuleToggleCard(
                title = localizedString(R.string.transit_header_toggle_title),
                description = localizedString(R.string.transit_header_toggle_desc),
                checked = draft.vgnShowStopHeader,
                tag = "Switch_VgnHeader",
                onCheckedChange = { show -> onUpdateDraft { it.copy(vgnShowStopHeader = show) } }
            )
        }
    }
}
