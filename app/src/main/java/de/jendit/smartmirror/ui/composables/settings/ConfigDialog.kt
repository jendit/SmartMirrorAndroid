package de.jendit.smartmirror.ui.composables.settings

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import de.jendit.smartmirror.BuildConfig
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.jendit.smartmirror.R
import de.jendit.smartmirror.data.settings.MirrorModuleId
import de.jendit.smartmirror.data.settings.MirrorSettings
import de.jendit.smartmirror.data.settings.RefreshProfile
import de.jendit.smartmirror.data.settings.TransitProvider
import de.jendit.smartmirror.data.settings.WidgetSizeScale
import de.jendit.smartmirror.data.settings.WidgetZone
import de.jendit.smartmirror.data.vgn.TransitousStop
import de.jendit.smartmirror.data.vgn.VgnStop
import de.jendit.smartmirror.data.weather.GeocodingItem
import de.jendit.smartmirror.ui.theme.visualsForThemeMode
import de.jendit.smartmirror.utils.LocalAppLanguage
import de.jendit.smartmirror.utils.LocalAppResources
import de.jendit.smartmirror.utils.localizedString
import de.jendit.smartmirror.utils.rememberLocalizedResources
import de.jendit.smartmirror.viewmodel.SettingsViewModel
import de.jendit.smartmirror.viewmodel.VgnLineOption
import kotlinx.coroutines.delay

const val CONFIG_DIALOG_TIMEOUT_MS = 5 * 60 * 1000L // 5 minutes

private enum class ConfigTab(@StringRes val titleRes: Int) {
    MODULES(R.string.tab_modules),
    DISPLAY(R.string.tab_display),
    WEATHER(R.string.tab_weather),
    VGN(R.string.tab_transit),
    NEWS(R.string.tab_news)
}

@Composable
fun ConfigDialog(
    viewModel: SettingsViewModel,
    timeoutMs: Long = CONFIG_DIALOG_TIMEOUT_MS
) {
    val draft by viewModel.draftSettings.collectAsState()
    val saved by viewModel.savedSettings.collectAsState()

    val weatherQuery by viewModel.weatherSearchQuery.collectAsState()
    val weatherResults by viewModel.weatherSearchResults.collectAsState()
    val isSearchingWeather by viewModel.isSearchingWeather.collectAsState()
    val weatherErrorMsg by viewModel.weatherSearchError.collectAsState()

    val vgnQuery by viewModel.vgnSearchQuery.collectAsState()
    val vgnResults by viewModel.vgnStopResults.collectAsState()
    val transitousResults by viewModel.transitousStopResults.collectAsState()
    val isSearchingVgn by viewModel.isSearchingVgnStops.collectAsState()
    val vgnErrorMsg by viewModel.vgnSearchError.collectAsState()
    val availableLines by viewModel.availableLinesAtStop.collectAsState()
    val availableHeadsigns by viewModel.availableHeadsignsAtStop.collectAsState()
    val isLoadingStopDetails by viewModel.isLoadingStopDetails.collectAsState()

    var interactionCounter by remember { mutableIntStateOf(0) }

    LaunchedEffect(interactionCounter, saved.isConfigured) {
        if (saved.isConfigured) {
            delay(timeoutMs)
            viewModel.onInactivityTimeout()
        }
    }

    val palette = remember(draft.themeMode) {
        visualsForThemeMode(draft.themeMode).dialogPalette
    }
    val draftResources = rememberLocalizedResources(draft.appLanguage)

    BackHandler {
        viewModel.cancelDialog()
    }

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    // Render as an in-window fullscreen overlay inside the Activity window rather than a separate
    // Android Dialog window. In desktop/freeform windowing modes (e.g. Android Laptop), a separate
    // Dialog window with usePlatformDefaultWidth=false + decorFitsSystemWindows=false measures
    // against full task bounds (including the caption bar) while its Surface is inset below the
    // caption bar, clipping the bottom action buttons off-screen.
    CompositionLocalProvider(
        LocalDialogPalette provides palette,
        LocalAppResources provides draftResources,
        LocalAppLanguage provides draft.appLanguage
    ) {
        val weatherErrorText = resolveMessage(weatherErrorMsg)
        val vgnErrorText = resolveMessage(vgnErrorMsg)

        Surface(
            modifier = Modifier
                .fillMaxSize()
                .testTag("ConfigDialogRoot")
                .onPreviewKeyEvent { keyEvent ->
                    interactionCounter++
                    if (keyEvent.type == KeyEventType.KeyUp && keyEvent.key == Key.Escape) {
                        viewModel.cancelDialog()
                        true
                    } else {
                        false
                    }
                }
                .focusRequester(focusRequester)
                .focusable()
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            awaitPointerEvent(PointerEventPass.Initial)
                            interactionCounter++
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { /* Shield underlying mirror background */ },
                        onLongPress = { /* Shield underlying mirror background */ }
                    )
                },
            color = palette.background
        ) {
                ConfigDialogContent(
                    draft = draft,
                    isFirstSetup = !saved.isConfigured,
                    weatherQuery = weatherQuery,
                    weatherResults = weatherResults,
                    isSearchingWeather = isSearchingWeather,
                    weatherError = weatherErrorText,
                    vgnQuery = vgnQuery,
                    vgnResults = vgnResults,
                    isSearchingVgn = isSearchingVgn,
                    vgnError = vgnErrorText,
                    availableLines = availableLines,
                    isLoadingStopDetails = isLoadingStopDetails,
                    onUpdateDraft = viewModel::updateDraft,
                    onSetModuleZone = viewModel::setModuleZone,
                    onMoveModuleOrder = viewModel::moveModuleOrderInZone,
                    onSetModuleSizeScale = viewModel::setModuleSizeScale,
                    onResetLayout = viewModel::resetLayoutToDefaults,
                    onSetGlobalFontScale = viewModel::setGlobalFontScale,
                    onAdjustGlobalFontScale = viewModel::adjustGlobalFontScale,
                    onSelectRefreshProfile = viewModel::selectRefreshProfile,
                    onUpdateRefreshParameter = viewModel::updateRefreshParameter,
                    onWeatherQueryChange = viewModel::onWeatherSearchQueryChange,
                    onSearchWeather = viewModel::searchWeatherLocations,
                    onSelectWeatherLocation = viewModel::selectWeatherLocation,
                    onVgnQueryChange = viewModel::onVgnSearchQueryChange,
                    onSearchVgnStops = viewModel::searchVgnStops,
                    onSelectVgnStop = viewModel::selectVgnStop,
                    onSelectAllVgnLines = viewModel::selectAllVgnLines,
                    onToggleVgnLine = viewModel::toggleVgnLine,
                    onToggleNewsRegion = viewModel::toggleNewsRegion,
                    onToggleNewsRessort = viewModel::toggleNewsRessort,
                    onCancel = viewModel::cancelDialog,
                    onSave = viewModel::saveAndClose,
                    transitousResults = transitousResults,
                    availableHeadsigns = availableHeadsigns,
                    onSelectTransitProvider = viewModel::selectTransitProvider,
                    onSelectTransitousStop = viewModel::selectTransitousStop,
                    onSelectAllTransitHeadsigns = viewModel::selectAllTransitHeadsigns,
                    onToggleTransitHeadsign = viewModel::toggleTransitHeadsign,
                    onToggleGoogleNewsTopic = viewModel::toggleGoogleNewsTopic
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ConfigDialogContent(
    draft: MirrorSettings,
    isFirstSetup: Boolean,
    weatherQuery: String,
    weatherResults: List<GeocodingItem>,
    isSearchingWeather: Boolean,
    weatherError: String?,
    vgnQuery: String,
    vgnResults: List<VgnStop>,
    isSearchingVgn: Boolean,
    vgnError: String?,
    availableLines: List<VgnLineOption>,
    isLoadingStopDetails: Boolean,
    onUpdateDraft: ((MirrorSettings) -> MirrorSettings) -> Unit,
    onSetModuleZone: (MirrorModuleId, WidgetZone) -> Unit = { _, _ -> },
    onMoveModuleOrder: (MirrorModuleId, Int) -> Unit = { _, _ -> },
    onSetModuleSizeScale: (MirrorModuleId, WidgetSizeScale) -> Unit = { _, _ -> },
    onResetLayout: () -> Unit = {},
    onSetGlobalFontScale: (Float) -> Unit = {},
    onAdjustGlobalFontScale: (Float) -> Unit = {},
    onSelectRefreshProfile: (RefreshProfile) -> Unit = {},
    onUpdateRefreshParameter: (((MirrorSettings) -> MirrorSettings) -> Unit) = onUpdateDraft,
    onWeatherQueryChange: (String) -> Unit,
    onSearchWeather: () -> Unit,
    onSelectWeatherLocation: (GeocodingItem) -> Unit,
    onVgnQueryChange: (String) -> Unit,
    onSearchVgnStops: () -> Unit,
    onSelectVgnStop: (VgnStop) -> Unit,
    onSelectAllVgnLines: () -> Unit,
    onToggleVgnLine: (String) -> Unit,
    onToggleNewsRegion: (Int) -> Unit,
    onToggleNewsRessort: (String) -> Unit,
    onCancel: () -> Unit,
    onSave: () -> Unit,
    transitousResults: List<TransitousStop> = emptyList(),
    availableHeadsigns: List<String> = emptyList(),
    onSelectTransitProvider: (TransitProvider) -> Unit = { provider ->
        onUpdateDraft { it.copy(transitProvider = provider) }
    },
    onSelectTransitousStop: (TransitousStop) -> Unit = {},
    onSelectAllTransitHeadsigns: () -> Unit = {},
    onToggleTransitHeadsign: (String) -> Unit = {},
    onToggleGoogleNewsTopic: (String) -> Unit = {}
) {
    val palette = LocalDialogPalette.current
    var selectedTab by rememberSaveable { mutableStateOf(ConfigTab.MODULES) }
    val dividerThickness = if (palette.isHighContrastBorder) 1.5.dp else 1.dp
    // Separate system-bar/cutout insets from IME so edge-to-edge layouts never double-offset the
    // footer above the keyboard while the scrollable form expands flush to the IME top edge.
    val barAndCutoutInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout)
    val isImeVisible = WindowInsets.isImeVisible

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        val isCompactWidth = maxWidth < 500.dp
        val isCompactHeight = maxHeight < 480.dp
        val isCompact = isCompactWidth || isCompactHeight
        val useScrollableTabs = maxWidth < 680.dp

        val horizontalPadding = if (isCompact) 16.dp else 24.dp
        val headerVerticalPadding = when {
            isCompactHeight -> 8.dp
            isCompactWidth -> 12.dp
            else -> 18.dp
        }
        val headerTitleSize = when {
            isCompactHeight -> 18.sp
            isCompactWidth -> 21.sp
            else -> 26.sp
        }
        val contentPadding = when {
            isCompactHeight -> PaddingValues(horizontal = 16.dp, vertical = 12.dp)
            isCompactWidth -> PaddingValues(horizontal = 16.dp, vertical = 16.dp)
            else -> PaddingValues(24.dp)
        }
        val footerVerticalPadding = when {
            isCompactHeight -> 8.dp
            isCompactWidth -> 12.dp
            else -> 16.dp
        }
        val buttonFontSize = if (isCompact) 14.sp else 15.sp
        val buttonContentPadding = if (isCompact) {
            PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        } else {
            ButtonDefaults.ContentPadding
        }

        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.header)
                    .windowInsetsPadding(
                        barAndCutoutInsets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                    )
                    .padding(horizontal = horizontalPadding, vertical = headerVerticalPadding)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = localizedString(R.string.config_title),
                        fontSize = headerTitleSize,
                        fontWeight = FontWeight.Bold,
                        color = palette.primaryText,
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .testTag("ConfigDialogTitle")
                    )
                    Surface(
                        color = palette.card,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, palette.border)
                    ) {
                        Text(
                            text = localizedString(R.string.config_version_badge, BuildConfig.VERSION_NAME),
                            fontSize = if (isCompact) 11.sp else 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = palette.secondaryText,
                            modifier = Modifier
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                .testTag("ConfigVersionBadge")
                        )
                    }
                }
                if (!isCompactHeight) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isFirstSetup) {
                            localizedString(R.string.config_subtitle_first_setup)
                        } else {
                            localizedString(R.string.config_subtitle_edit)
                        },
                        fontSize = if (isCompactWidth) 13.sp else 14.sp,
                        color = palette.secondaryText
                    )
                }
            }

            // Tabs
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.header)
                    .windowInsetsPadding(barAndCutoutInsets.only(WindowInsetsSides.Horizontal))
            ) {
                val tabsContent: @Composable () -> Unit = {
                    ConfigTab.entries.forEach { tab ->
                        val isSelected = selectedTab == tab
                        val tabModifier = if (isCompactHeight) {
                            Modifier
                                .height(38.dp)
                                .testTag("ConfigTab_${tab.name}")
                        } else {
                            Modifier.testTag("ConfigTab_${tab.name}")
                        }
                        Tab(
                            selected = isSelected,
                            onClick = { selectedTab = tab },
                            modifier = tabModifier,
                            text = {
                                Text(
                                    text = localizedString(tab.titleRes),
                                    fontSize = if (isCompact) 14.sp else 15.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) palette.accent else palette.secondaryText
                                )
                            }
                        )
                    }
                }

                if (useScrollableTabs) {
                    ScrollableTabRow(
                        selectedTabIndex = selectedTab.ordinal,
                        edgePadding = if (isCompactWidth) 12.dp else 16.dp,
                        containerColor = palette.header,
                        contentColor = palette.primaryText,
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab.ordinal]),
                                height = if (palette.isHighContrastBorder) 3.dp else 2.dp,
                                color = palette.accent
                            )
                        },
                        divider = { HorizontalDivider(thickness = dividerThickness, color = palette.border) },
                        tabs = tabsContent
                    )
                } else {
                    TabRow(
                        selectedTabIndex = selectedTab.ordinal,
                        containerColor = palette.header,
                        contentColor = palette.primaryText,
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab.ordinal]),
                                height = if (palette.isHighContrastBorder) 3.dp else 2.dp,
                                color = palette.accent
                            )
                        },
                        divider = { HorizontalDivider(thickness = dividerThickness, color = palette.border) },
                        tabs = tabsContent
                    )
                }
            }

            // Scrollable Content Area (fresh ScrollState per tab so switching tabs always starts at the top)
            val tabScrollState = remember(selectedTab) { ScrollState(0) }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .windowInsetsPadding(barAndCutoutInsets.only(WindowInsetsSides.Horizontal))
                    .verticalScroll(tabScrollState)
                    .testTag("ConfigTabScrollContainer")
                    .padding(contentPadding)
            ) {
                when (selectedTab) {
                    ConfigTab.MODULES -> ModulesTabContent(
                        draft = draft,
                        isCompact = isCompact,
                        onUpdateDraft = onUpdateDraft,
                        onSetModuleZone = onSetModuleZone,
                        onMoveModuleOrder = onMoveModuleOrder,
                        onSetModuleSizeScale = onSetModuleSizeScale,
                        onResetLayout = onResetLayout
                    )
                    ConfigTab.DISPLAY -> DisplayTabContent(
                        draft = draft,
                        onUpdateDraft = onUpdateDraft,
                        onSetGlobalFontScale = onSetGlobalFontScale,
                        onAdjustGlobalFontScale = onAdjustGlobalFontScale,
                        onSelectRefreshProfile = onSelectRefreshProfile,
                        onUpdateRefreshParameter = onUpdateRefreshParameter
                    )
                    ConfigTab.WEATHER -> WeatherTabContent(
                        draft = draft,
                        searchQuery = weatherQuery,
                        searchResults = weatherResults,
                        isSearching = isSearchingWeather,
                        errorMessage = weatherError,
                        onUpdateDraft = onUpdateDraft,
                        onQueryChange = onWeatherQueryChange,
                        onSearch = onSearchWeather,
                        onSelectLocation = onSelectWeatherLocation
                    )
                    ConfigTab.VGN -> TransitTabContent(
                        draft = draft,
                        searchQuery = vgnQuery,
                        vgnResults = vgnResults,
                        transitousResults = transitousResults,
                        isSearching = isSearchingVgn,
                        errorMessage = vgnError,
                        availableLines = availableLines,
                        availableHeadsigns = availableHeadsigns,
                        isLoadingStopDetails = isLoadingStopDetails,
                        onUpdateDraft = onUpdateDraft,
                        onSelectProvider = onSelectTransitProvider,
                        onQueryChange = onVgnQueryChange,
                        onSearch = onSearchVgnStops,
                        onSelectVgnStop = onSelectVgnStop,
                        onSelectTransitousStop = onSelectTransitousStop,
                        onSelectAllLines = onSelectAllVgnLines,
                        onToggleLine = onToggleVgnLine,
                        onSelectAllHeadsigns = onSelectAllTransitHeadsigns,
                        onToggleHeadsign = onToggleTransitHeadsign
                    )
                    ConfigTab.NEWS -> NewsTabContent(
                        draft = draft,
                        onUpdateDraft = onUpdateDraft,
                        onUpdateRefreshParameter = onUpdateRefreshParameter,
                        onToggleRegion = onToggleNewsRegion,
                        onToggleRessort = onToggleNewsRessort,
                        onToggleGoogleTopic = onToggleGoogleNewsTopic
                    )
                }
            }

            // Footer Actions (hidden while soft keyboard is visible to maximize input/result space)
            if (!isImeVisible) {
                HorizontalDivider(thickness = dividerThickness, color = palette.border)
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.header)
                        .windowInsetsPadding(
                            barAndCutoutInsets.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
                        )
                        .padding(
                            horizontal = horizontalPadding.coerceAtLeast(20.dp),
                            vertical = footerVerticalPadding
                        ),
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onCancel,
                        contentPadding = buttonContentPadding,
                        border = BorderStroke(dividerThickness, palette.border),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.primaryText),
                        modifier = Modifier.testTag("ConfigCancelButton")
                    ) {
                        Text(
                            text = if (isFirstSetup) {
                                localizedString(R.string.action_skip)
                            } else {
                                localizedString(R.string.action_cancel)
                            },
                            fontSize = buttonFontSize
                        )
                    }
                    Button(
                        onClick = onSave,
                        contentPadding = buttonContentPadding,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = palette.onAccent
                        ),
                        modifier = Modifier.testTag("ConfigSaveButton")
                    ) {
                        Text(
                            text = localizedString(R.string.action_save_apply),
                            fontSize = buttonFontSize,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
