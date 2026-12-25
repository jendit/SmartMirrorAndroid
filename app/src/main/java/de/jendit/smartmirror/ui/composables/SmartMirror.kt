package de.jendit.smartmirror.ui.composables

import android.content.res.Configuration
import android.os.Build
import android.view.RoundedCorner
import android.view.View
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.jendit.smartmirror.R
import de.jendit.smartmirror.ui.theme.visualsForThemeMode
import de.jendit.smartmirror.utils.localizedString
import kotlinx.coroutines.delay
import kotlin.math.ceil
import kotlin.math.sqrt
import de.jendit.smartmirror.data.settings.InMemorySettingsRepository
import de.jendit.smartmirror.data.settings.MirrorModuleId
import de.jendit.smartmirror.data.settings.MirrorSettings
import de.jendit.smartmirror.data.settings.MirrorThemeMode
import de.jendit.smartmirror.data.settings.TemperatureUnit
import de.jendit.smartmirror.data.settings.WidgetZone
import de.jendit.smartmirror.data.settings.ZoneColumn
import de.jendit.smartmirror.data.settings.ZoneRow
import de.jendit.smartmirror.data.time.TimeProvider
import de.jendit.smartmirror.data.vgn.Abfahrt
import de.jendit.smartmirror.data.vgn.VgnRepository
import de.jendit.smartmirror.data.weather.WeatherItem
import de.jendit.smartmirror.data.weather.WeatherRepository
import de.jendit.smartmirror.ui.composables.settings.ConfigDialog
import de.jendit.smartmirror.ui.theme.SmartMirrorTheme
import de.jendit.smartmirror.viewmodel.DateTimeViewModel
import de.jendit.smartmirror.viewmodel.NewsViewModel
import de.jendit.smartmirror.viewmodel.SettingsViewModel
import de.jendit.smartmirror.viewmodel.VgnDisplayConfig
import de.jendit.smartmirror.viewmodel.VgnViewModel
import de.jendit.smartmirror.viewmodel.WeatherViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class RowCellPlan(
    val column: ZoneColumn,
    val modules: List<MirrorModuleId>,
    val expandFullRowWidth: Boolean
)

const val SETTINGS_BUTTON_TIMEOUT_MS = 4_000L

data class SafeEdgeInsetsPx(
    val left: Int = 0,
    val top: Int = 0,
    val right: Int = 0,
    val bottom: Int = 0
)

/**
 * Computes safe edge padding (in pixels) by taking the maximum of display cutout insets and
 * circular rounded-corner clearance per edge, then adding the configured per-edge mirror margin
 * so rectangular widgets keep the same visual breathing room from curved glass/cutouts/bezels
 * as from straight monitor edges.
 */
internal fun computeSafeEdgeInsetsPx(
    minPaddingPx: Int,
    cutoutLeftPx: Int = 0,
    cutoutTopPx: Int = 0,
    cutoutRightPx: Int = 0,
    cutoutBottomPx: Int = 0,
    topLeftRadiusPx: Int = 0,
    topRightRadiusPx: Int = 0,
    bottomLeftRadiusPx: Int = 0,
    bottomRightRadiusPx: Int = 0,
    minPaddingLeftPx: Int = minPaddingPx,
    minPaddingTopPx: Int = minPaddingPx,
    minPaddingRightPx: Int = minPaddingPx,
    minPaddingBottomPx: Int = minPaddingPx
): SafeEdgeInsetsPx {
    val cornerFactor = 1.0 - (1.0 / sqrt(2.0)) // ≈ 0.2929
    val topLeftInset = ceil(topLeftRadiusPx.coerceAtLeast(0) * cornerFactor).toInt()
    val topRightInset = ceil(topRightRadiusPx.coerceAtLeast(0) * cornerFactor).toInt()
    val bottomLeftInset = ceil(bottomLeftRadiusPx.coerceAtLeast(0) * cornerFactor).toInt()
    val bottomRightInset = ceil(bottomRightRadiusPx.coerceAtLeast(0) * cornerFactor).toInt()

    return SafeEdgeInsetsPx(
        left = maxOf(cutoutLeftPx.coerceAtLeast(0), topLeftInset, bottomLeftInset) + minPaddingLeftPx.coerceAtLeast(0),
        top = maxOf(cutoutTopPx.coerceAtLeast(0), topLeftInset, topRightInset) + minPaddingTopPx.coerceAtLeast(0),
        right = maxOf(cutoutRightPx.coerceAtLeast(0), topRightInset, bottomRightInset) + minPaddingRightPx.coerceAtLeast(0),
        bottom = maxOf(cutoutBottomPx.coerceAtLeast(0), bottomLeftInset, bottomRightInset) + minPaddingBottomPx.coerceAtLeast(0)
    )
}

@Composable
private fun rememberMirrorSafePadding(settings: MirrorSettings): PaddingValues {
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val view = LocalView.current
    var layoutTick by remember(view) { mutableIntStateOf(0) }

    DisposableEffect(view) {
        val listener = View.OnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            layoutTick++
        }
        view.addOnLayoutChangeListener(listener)
        onDispose { view.removeOnLayoutChangeListener(listener) }
    }

    val cutout = WindowInsets.displayCutout
    val cutoutLeftPx = cutout.getLeft(density, layoutDirection)
    val cutoutTopPx = cutout.getTop(density)
    val cutoutRightPx = cutout.getRight(density, layoutDirection)
    val cutoutBottomPx = cutout.getBottom(density)
    val isRtl = layoutDirection == LayoutDirection.Rtl
    val leftDp = if (isRtl) settings.customPaddingEndDp else settings.customPaddingStartDp
    val rightDp = if (isRtl) settings.customPaddingStartDp else settings.customPaddingEndDp
    val minPaddingLeftPx = with(density) { leftDp.coerceIn(MirrorSettings.MIN_SCREEN_PADDING_DP, MirrorSettings.MAX_SCREEN_PADDING_DP).dp.roundToPx() }
    val minPaddingTopPx = with(density) { settings.customPaddingTopDp.coerceIn(MirrorSettings.MIN_SCREEN_PADDING_DP, MirrorSettings.MAX_SCREEN_PADDING_DP).dp.roundToPx() }
    val minPaddingRightPx = with(density) { rightDp.coerceIn(MirrorSettings.MIN_SCREEN_PADDING_DP, MirrorSettings.MAX_SCREEN_PADDING_DP).dp.roundToPx() }
    val minPaddingBottomPx = with(density) { settings.customPaddingBottomDp.coerceIn(MirrorSettings.MIN_SCREEN_PADDING_DP, MirrorSettings.MAX_SCREEN_PADDING_DP).dp.roundToPx() }

    val safeInsetsPx = remember(
        view,
        layoutTick,
        minPaddingLeftPx,
        minPaddingTopPx,
        minPaddingRightPx,
        minPaddingBottomPx,
        cutoutLeftPx,
        cutoutTopPx,
        cutoutRightPx,
        cutoutBottomPx
    ) {
        var topLeftRadius = 0
        var topRightRadius = 0
        var bottomLeftRadius = 0
        var bottomRightRadius = 0
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            view.rootWindowInsets?.let { insets ->
                topLeftRadius = insets.getRoundedCorner(RoundedCorner.POSITION_TOP_LEFT)?.radius ?: 0
                topRightRadius = insets.getRoundedCorner(RoundedCorner.POSITION_TOP_RIGHT)?.radius ?: 0
                bottomLeftRadius = insets.getRoundedCorner(RoundedCorner.POSITION_BOTTOM_LEFT)?.radius ?: 0
                bottomRightRadius = insets.getRoundedCorner(RoundedCorner.POSITION_BOTTOM_RIGHT)?.radius ?: 0
            }
        }
        computeSafeEdgeInsetsPx(
            minPaddingPx = 0,
            cutoutLeftPx = cutoutLeftPx,
            cutoutTopPx = cutoutTopPx,
            cutoutRightPx = cutoutRightPx,
            cutoutBottomPx = cutoutBottomPx,
            topLeftRadiusPx = topLeftRadius,
            topRightRadiusPx = topRightRadius,
            bottomLeftRadiusPx = bottomLeftRadius,
            bottomRightRadiusPx = bottomRightRadius,
            minPaddingLeftPx = minPaddingLeftPx,
            minPaddingTopPx = minPaddingTopPx,
            minPaddingRightPx = minPaddingRightPx,
            minPaddingBottomPx = minPaddingBottomPx
        )
    }

    return with(density) {
        PaddingValues.Absolute(
            left = safeInsetsPx.left.toDp(),
            top = safeInsetsPx.top.toDp(),
            right = safeInsetsPx.right.toDp(),
            bottom = safeInsetsPx.bottom.toDp()
        )
    }
}

fun buildActiveZoneMap(settings: MirrorSettings): Map<WidgetZone, List<MirrorModuleId>> {
    val activeModules = MirrorModuleId.entries.filter { settings.isModuleEnabled(it) }
    return activeModules
        .groupBy { settings.zoneFor(it) }
        .mapValues { (_, list) ->
            list.sortedWith(compareBy<MirrorModuleId> { settings.orderFor(it) }.thenBy { it.ordinal })
        }
}

fun computeRowCells(
    row: ZoneRow,
    zoneMap: Map<WidgetZone, List<MirrorModuleId>>
): List<RowCellPlan> {
    val activeCols = ZoneColumn.entries.mapNotNull { col ->
        val zone = WidgetZone.fromRowAndColumn(row, col)
        val modules = zoneMap[zone].orEmpty()
        if (modules.isEmpty()) null else col to modules
    }
    if (activeCols.isEmpty()) return emptyList()

    val singleColumnRow = activeCols.size == 1
    return activeCols.map { (col, modules) ->
        val hasExpandableModule = MirrorModuleId.NEWS in modules
        RowCellPlan(
            column = col,
            modules = modules,
            expandFullRowWidth = singleColumnRow && hasExpandableModule
        )
    }
}

private fun Modifier.widgetPointerShield(tag: String): Modifier = this
    .testTag(tag)
    .pointerInput(Unit) {
        detectTapGestures(
            onTap = { /* Reserved for future widget interaction; blocks background tap */ },
            onLongPress = { /* Blocks background long-press on widget area */ }
        )
    }

@Composable
fun SmartMirror(
    modifier: Modifier = Modifier,
    dateTimeViewModel: DateTimeViewModel,
    newsViewModel: NewsViewModel,
    weatherViewModel: WeatherViewModel,
    vgnViewModel: VgnViewModel,
    settingsViewModel: SettingsViewModel? = null,
    configTimeoutMs: Long = de.jendit.smartmirror.ui.composables.settings.CONFIG_DIALOG_TIMEOUT_MS
) {
    val defaultVisibleSettings = MirrorSettings(
        isConfigured = true,
        showClock = true,
        showWeather = true,
        showVgn = true,
        showNews = true
    )

    val activeSettings = if (settingsViewModel != null) {
        val collected by settingsViewModel.savedSettings.collectAsState()
        collected
    } else {
        defaultVisibleSettings
    }

    val isDialogOpen = if (settingsViewModel != null) {
        val open by settingsViewModel.isDialogOpen.collectAsState()
        open
    } else {
        false
    }

    val uiTickMillis by dateTimeViewModel.uiTickMillis.collectAsState()

    val zoneMap = remember(activeSettings) { buildActiveZoneMap(activeSettings) }
    val topCells = remember(zoneMap) { computeRowCells(ZoneRow.TOP, zoneMap) }
    val middleCells = remember(zoneMap) { computeRowCells(ZoneRow.MIDDLE, zoneMap) }
    val bottomCells = remember(zoneMap) { computeRowCells(ZoneRow.BOTTOM, zoneMap) }

    val mirrorFocusRequester = remember { FocusRequester() }
    LaunchedEffect(isDialogOpen) {
        if (!isDialogOpen) {
            mirrorFocusRequester.requestFocus()
        }
    }

    var showSettingsButton by remember { mutableStateOf(false) }
    var pointerActivityTick by remember { mutableIntStateOf(0) }
    LaunchedEffect(showSettingsButton, pointerActivityTick, isDialogOpen) {
        if (isDialogOpen) {
            showSettingsButton = false
        } else if (showSettingsButton) {
            delay(SETTINGS_BUTTON_TIMEOUT_MS)
            showSettingsButton = false
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(isDialogOpen, settingsViewModel) {
                if (!isDialogOpen && settingsViewModel != null) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            if (event.type == PointerEventType.Press ||
                                event.type == PointerEventType.Move ||
                                event.type == PointerEventType.Enter
                            ) {
                                showSettingsButton = true
                                pointerActivityTick++
                            }
                        }
                    }
                }
            }
            .onPreviewKeyEvent { keyEvent ->
                when {
                    !isDialogOpen &&
                        keyEvent.type == KeyEventType.KeyUp &&
                        (keyEvent.key == Key.S || keyEvent.key == Key.M || keyEvent.key == Key.Menu) -> {
                        settingsViewModel?.openDialog()
                        true
                    }
                    isDialogOpen &&
                        keyEvent.type == KeyEventType.KeyUp &&
                        keyEvent.key == Key.Escape -> {
                        settingsViewModel?.cancelDialog()
                        true
                    }
                    else -> false
                }
            }
            .focusRequester(mirrorFocusRequester)
            .focusable()
    ) {
        // Bottom layer: invisible long-press target strictly for empty mirror areas
        Box(
            modifier = Modifier
                .fillMaxSize()
                .testTag("EmptyMirrorBackground")
                .pointerInput(settingsViewModel) {
                    detectTapGestures(
                        onLongPress = { settingsViewModel?.openDialog() }
                    )
                }
        )

        // Foreground layer: 3x3 responsive zone grid; non-interactive containers pass empty-space touches through
        val activeRowCount = listOf(topCells, middleCells, bottomCells).count { it.isNotEmpty() }
        val safeContentPadding = rememberMirrorSafePadding(activeSettings)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(safeContentPadding)
        ) {
            when {
                activeRowCount == 0 -> Unit

                activeRowCount == 1 && topCells.isNotEmpty() -> {
                    ZoneRowLayout(
                        row = ZoneRow.TOP,
                        cells = topCells,
                        settings = activeSettings,
                        uiTickMillis = uiTickMillis,
                        dateTimeViewModel = dateTimeViewModel,
                        newsViewModel = newsViewModel,
                        weatherViewModel = weatherViewModel,
                        vgnViewModel = vgnViewModel,
                        modifier = Modifier.align(Alignment.TopStart)
                    )
                }

                activeRowCount == 1 && middleCells.isNotEmpty() -> {
                    ZoneRowLayout(
                        row = ZoneRow.MIDDLE,
                        cells = middleCells,
                        settings = activeSettings,
                        uiTickMillis = uiTickMillis,
                        dateTimeViewModel = dateTimeViewModel,
                        newsViewModel = newsViewModel,
                        weatherViewModel = weatherViewModel,
                        vgnViewModel = vgnViewModel,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                activeRowCount == 1 && bottomCells.isNotEmpty() -> {
                    ZoneRowLayout(
                        row = ZoneRow.BOTTOM,
                        cells = bottomCells,
                        settings = activeSettings,
                        uiTickMillis = uiTickMillis,
                        dateTimeViewModel = dateTimeViewModel,
                        newsViewModel = newsViewModel,
                        weatherViewModel = weatherViewModel,
                        vgnViewModel = vgnViewModel,
                        modifier = Modifier.align(Alignment.BottomStart)
                    )
                }

                else -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (topCells.isNotEmpty()) {
                            ZoneRowLayout(
                                row = ZoneRow.TOP,
                                cells = topCells,
                                settings = activeSettings,
                                uiTickMillis = uiTickMillis,
                                dateTimeViewModel = dateTimeViewModel,
                                newsViewModel = newsViewModel,
                                weatherViewModel = weatherViewModel,
                                vgnViewModel = vgnViewModel
                            )
                        } else if (middleCells.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(0.dp))
                        }

                        if (middleCells.isNotEmpty()) {
                            ZoneRowLayout(
                                row = ZoneRow.MIDDLE,
                                cells = middleCells,
                                settings = activeSettings,
                                uiTickMillis = uiTickMillis,
                                dateTimeViewModel = dateTimeViewModel,
                                newsViewModel = newsViewModel,
                                weatherViewModel = weatherViewModel,
                                vgnViewModel = vgnViewModel
                            )
                        }

                        if (bottomCells.isNotEmpty()) {
                            ZoneRowLayout(
                                row = ZoneRow.BOTTOM,
                                cells = bottomCells,
                                settings = activeSettings,
                                uiTickMillis = uiTickMillis,
                                dateTimeViewModel = dateTimeViewModel,
                                newsViewModel = newsViewModel,
                                weatherViewModel = weatherViewModel,
                                vgnViewModel = vgnViewModel,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                        } else if (middleCells.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(0.dp))
                        }
                    }
                }
            }

            // Temporary settings button revealed on touch, tap, or pointer hover/movement (auto-hides in idle)
            val buttonVisible = showSettingsButton && !isDialogOpen && settingsViewModel != null
            val buttonPalette = remember(activeSettings.themeMode) {
                visualsForThemeMode(activeSettings.themeMode).dialogPalette
            }
            val openSettingsLabel = localizedString(R.string.action_open_settings)
            val openSettingsCd = localizedString(R.string.action_open_settings_cd)
            val settingsPill: @Composable () -> Unit = {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = buttonPalette.card,
                    border = BorderStroke(
                        width = if (buttonPalette.isHighContrastBorder) 1.5.dp else 1.dp,
                        color = buttonPalette.border
                    ),
                    modifier = Modifier
                        .padding(8.dp)
                        .testTag("FloatingSettingsButton")
                        .semantics { contentDescription = openSettingsCd }
                        .clickable {
                            showSettingsButton = false
                            settingsViewModel?.openDialog()
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_settings),
                            contentDescription = null,
                            tint = buttonPalette.primaryText,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = openSettingsLabel,
                            color = buttonPalette.primaryText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            if (activeSettings.enableAnimations) {
                AnimatedVisibility(
                    visible = buttonVisible,
                    enter = fadeIn(tween(180)),
                    exit = fadeOut(tween(300)),
                    modifier = Modifier.align(Alignment.BottomEnd)
                ) {
                    settingsPill()
                }
            } else if (buttonVisible) {
                Box(modifier = Modifier.align(Alignment.BottomEnd)) {
                    settingsPill()
                }
            }
        }

        if (isDialogOpen && settingsViewModel != null) {
            ConfigDialog(
                viewModel = settingsViewModel,
                timeoutMs = configTimeoutMs
            )
        }
    }
}

@Composable
private fun ZoneRowLayout(
    row: ZoneRow,
    cells: List<RowCellPlan>,
    settings: MirrorSettings,
    uiTickMillis: Long,
    dateTimeViewModel: DateTimeViewModel,
    newsViewModel: NewsViewModel,
    weatherViewModel: WeatherViewModel,
    vgnViewModel: VgnViewModel,
    modifier: Modifier = Modifier
) {
    val rowVerticalAlignment = when (row) {
        ZoneRow.TOP -> Alignment.Top
        ZoneRow.MIDDLE -> Alignment.CenterVertically
        ZoneRow.BOTTOM -> Alignment.Bottom
    }

    if (cells.size == 1) {
        val cell = cells.first()
        val boxAlignment = when (cell.column) {
            ZoneColumn.START -> when (row) {
                ZoneRow.TOP -> Alignment.TopStart
                ZoneRow.MIDDLE -> Alignment.CenterStart
                ZoneRow.BOTTOM -> Alignment.BottomStart
            }
            ZoneColumn.CENTER -> when (row) {
                ZoneRow.TOP -> Alignment.TopCenter
                ZoneRow.MIDDLE -> Alignment.Center
                ZoneRow.BOTTOM -> Alignment.BottomCenter
            }
            ZoneColumn.END -> when (row) {
                ZoneRow.TOP -> Alignment.TopEnd
                ZoneRow.MIDDLE -> Alignment.CenterEnd
                ZoneRow.BOTTOM -> Alignment.BottomEnd
            }
        }
        Box(
            modifier = modifier.fillMaxWidth(),
            contentAlignment = boxAlignment
        ) {
            ZoneCellStack(
                cell = cell,
                settings = settings,
                uiTickMillis = uiTickMillis,
                dateTimeViewModel = dateTimeViewModel,
                newsViewModel = newsViewModel,
                weatherViewModel = weatherViewModel,
                vgnViewModel = vgnViewModel,
                modifier = if (cell.expandFullRowWidth) Modifier.fillMaxWidth() else Modifier
            )
        }
        return
    }

    val hasCenter = cells.any { it.column == ZoneColumn.CENTER }
    val hasNews = cells.any { MirrorModuleId.NEWS in it.modules }

    if (!hasCenter && !hasNews && cells.size == 2) {
        // Classic 2-corner row (e.g. TopStart + TopEnd): hug edges, leave center open
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = rowVerticalAlignment
        ) {
            cells.forEach { cell ->
                ZoneCellStack(
                    cell = cell,
                    settings = settings,
                    uiTickMillis = uiTickMillis,
                    dateTimeViewModel = dateTimeViewModel,
                    newsViewModel = newsViewModel,
                    weatherViewModel = weatherViewModel,
                    vgnViewModel = vgnViewModel
                )
            }
        }
    } else if (!hasCenter && hasNews && cells.size == 2) {
        // 2-column row where News shares the row with a corner widget -> News gets remaining width cleanly
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = rowVerticalAlignment
        ) {
            cells.forEach { cell ->
                val isNewsColumn = MirrorModuleId.NEWS in cell.modules
                ZoneCellStack(
                    cell = cell,
                    settings = settings,
                    uiTickMillis = uiTickMillis,
                    dateTimeViewModel = dateTimeViewModel,
                    newsViewModel = newsViewModel,
                    weatherViewModel = weatherViewModel,
                    vgnViewModel = vgnViewModel,
                    forceNewsFillColumn = isNewsColumn,
                    modifier = if (isNewsColumn) Modifier.weight(1f) else Modifier
                )
            }
        }
    } else {
        // 3-slot balanced grid row when Center column is active
        val byColumn = cells.associateBy { it.column }
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = rowVerticalAlignment
        ) {
            ZoneColumn.entries.forEach { col ->
                val cell = byColumn[col]
                val colBoxAlign = when (col) {
                    ZoneColumn.START -> Alignment.TopStart
                    ZoneColumn.CENTER -> Alignment.TopCenter
                    ZoneColumn.END -> Alignment.TopEnd
                }
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = colBoxAlign
                ) {
                    if (cell != null) {
                        val isNewsCol = MirrorModuleId.NEWS in cell.modules
                        ZoneCellStack(
                            cell = cell,
                            settings = settings,
                            uiTickMillis = uiTickMillis,
                            dateTimeViewModel = dateTimeViewModel,
                            newsViewModel = newsViewModel,
                            weatherViewModel = weatherViewModel,
                            vgnViewModel = vgnViewModel,
                            forceNewsFillColumn = isNewsCol,
                            modifier = if (isNewsCol) Modifier.fillMaxWidth() else Modifier
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ZoneCellStack(
    cell: RowCellPlan,
    settings: MirrorSettings,
    uiTickMillis: Long,
    dateTimeViewModel: DateTimeViewModel,
    newsViewModel: NewsViewModel,
    weatherViewModel: WeatherViewModel,
    vgnViewModel: VgnViewModel,
    forceNewsFillColumn: Boolean = false,
    modifier: Modifier = Modifier
) {
    val horizAlignment = when (cell.column) {
        ZoneColumn.START -> Alignment.Start
        ZoneColumn.CENTER -> Alignment.CenterHorizontally
        ZoneColumn.END -> Alignment.End
    }

    Column(
        modifier = modifier,
        horizontalAlignment = horizAlignment
    ) {
        cell.modules.forEachIndexed { index, moduleId ->
            if (index > 0) {
                val spacerDp = if (cell.modules[index - 1] == MirrorModuleId.CLOCK && moduleId == MirrorModuleId.VGN) {
                    (32f * settings.normalizedGlobalFontScale).dp
                } else {
                    (20f * settings.normalizedGlobalFontScale).dp
                }
                Spacer(modifier = Modifier.height(spacerDp))
            }

            val widgetStyle = WidgetDisplayStyle(
                scaleFactor = settings.effectiveScaleFor(settings.sizeScaleFor(moduleId)),
                zoneColumn = cell.column,
                uiTickMillis = uiTickMillis,
                showRelativeTransitTime = settings.showRelativeTransitTime,
                enableAnimations = settings.enableAnimations,
                weatherForecastCount = settings.weatherForecastCount,
                newsVisibleCount = settings.newsVisibleCount,
                newsRotationSeconds = settings.newsRotationSeconds,
                newsSource = settings.newsSource,
                appLanguage = settings.appLanguage,
                temperatureUnit = settings.temperatureUnit,
                timeFormatMode = settings.timeFormatMode,
                transitProvider = settings.transitProvider,
                transitSelectedHeadsigns = settings.transitSelectedHeadsigns
            )

            CompositionLocalProvider(LocalWidgetDisplayStyle provides widgetStyle) {
                when (moduleId) {
                    MirrorModuleId.WEATHER -> {
                        Box(modifier = Modifier.widgetPointerShield("Widget_Weather")) {
                            Weather(viewModel = weatherViewModel)
                        }
                    }
                    MirrorModuleId.CLOCK -> {
                        Box(modifier = Modifier.widgetPointerShield("Widget_Clock")) {
                            DateAndTime(viewModel = dateTimeViewModel)
                        }
                    }
                    MirrorModuleId.VGN -> {
                        Box(modifier = Modifier.widgetPointerShield("Widget_Vgn")) {
                            VgnDepartures(viewModel = vgnViewModel)
                        }
                    }
                    MirrorModuleId.NEWS -> {
                        val shouldFillWidth = cell.expandFullRowWidth || forceNewsFillColumn
                        Box(
                            modifier = (if (shouldFillWidth) Modifier.fillMaxWidth() else Modifier)
                                .widgetPointerShield("Widget_News")
                        ) {
                            News(
                                viewModel = newsViewModel,
                                modifier = if (shouldFillWidth) Modifier.fillMaxWidth() else Modifier
                            )
                        }
                    }
                }
            }
        }
    }
}

val defaultMockWeatherItems = listOf(
    WeatherItem("2025-06-15 12:00:00", 28.0, 0.0, "Sonnig & heiß", "01d"),
    WeatherItem("2025-06-15 15:00:00", 21.0, 0.1, "Leicht bewölkt", "02d"),
    WeatherItem("2025-06-15 18:00:00", 14.0, 0.6, "Mäßiger Regen", "10d"),
    WeatherItem("2025-06-15 21:00:00", 5.0, 0.8, "Gewitter", "11d"),
    WeatherItem("2025-06-16 00:00:00", -3.0, 0.9, "Schneefall", "13d")
)

class MockWeatherViewModel(
    mockData: List<WeatherItem> = defaultMockWeatherItems
) : WeatherViewModel(
    repository = object : WeatherRepository() {},
    initialData = mockData
) {
    private val _mockFlow = MutableStateFlow(mockData)
    override val weather get() = _mockFlow
    override fun observeSettings() {}
    override fun startPeriodicUpdates() {}
}

class MockVgnViewModel : VgnViewModel(object : VgnRepository() {}) {
    override val departures = MutableStateFlow(
        listOf(
            Abfahrt("U1", "HBF:1", "Richtung1", "Fürth Hardhöhe", "2026-10-18T16:17:00+02:00", "2026-10-18T16:18:32+02:00", "UBahn", 11.0829, 49.4456, 2151350, "2026-10-18", 1, "277", "Schwachbesetzt", true, "1"),
            Abfahrt("U1", "HBF:1", "Richtung1", "Fürth Hardhöhe", "2026-10-18T16:37:00+02:00", "2026-10-18T16:37:00+02:00", "UBahn", 11.0829, 49.4456, 2002961, "2026-10-18", 1, "423", "Unbekannt", true, "1")
        )
    )
    override val incidents = MutableStateFlow(
        listOf(
            "Gleisarbeiten Plärrer: Linie U2 fährt mit Verspätung.",
            "Wartungsarbeiten Hauptbahnhof: Auf Linie U1 Richtung Fürth Hardhöhe Verzögerungen möglich."
        )
    )
    override val displayConfig = MutableStateFlow(
        VgnDisplayConfig(
            enabled = true,
            stopId = 510,
            stopName = "Hauptbahnhof",
            selectedLines = setOf("U1"),
            direction1Fallback = "Fürth Hardhöhe",
            direction2Fallback = "Langwasser Süd"
        )
    )
    override fun observeSettings() {}
    override fun startPeriodicUpdates() {}
}

@Preview(
    name = "Smart Mirror Screen (Dark Mode)",
    showBackground = true,
    backgroundColor = 0xFF000000,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    device = "spec:width=1080px,height=1920px,dpi=320"
)
@Composable
fun SmartMirrorPreview() {
    val mockTimeProvider = object : TimeProvider {
        override fun getCurrentDateTime(): LocalDateTime = LocalDateTime.now()
        override fun getCurrentDateTimeFormatted(pattern: String): String {
            val formatter = DateTimeFormatter.ofPattern(pattern, Locale.getDefault())
            return getCurrentDateTime().format(formatter)
        }
    }
    val previewSettingsRepo = InMemorySettingsRepository(
        MirrorSettings(
            isConfigured = true,
            showClock = true,
            showWeather = true,
            showVgn = true,
            showNews = true,
            temperatureUnit = TemperatureUnit.CELSIUS
        )
    )
    val previewSettingsVm = SettingsViewModel(
        settingsRepository = previewSettingsRepo,
        weatherRepository = object : WeatherRepository() {},
        vgnRepository = object : VgnRepository() {}
    )

    SmartMirrorTheme(themeMode = MirrorThemeMode.DARK) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            SmartMirror(
                dateTimeViewModel = DateTimeViewModel(mockTimeProvider),
                newsViewModel = MockNewsViewModel(),
                weatherViewModel = MockWeatherViewModel(),
                vgnViewModel = MockVgnViewModel(),
                settingsViewModel = previewSettingsVm
            )
        }
    }
}

@Preview(
    name = "Smart Mirror Landscape Dashboard (Light Mode)",
    showBackground = true,
    backgroundColor = 0xFFFFFFFF,
    device = "spec:width=1920px,height=1080px,dpi=320"
)
@Composable
fun SmartMirrorLandscapeLightPreview() {
    val mockTimeProvider = object : TimeProvider {
        override fun getCurrentDateTime(): LocalDateTime = LocalDateTime.now()
        override fun getCurrentDateTimeFormatted(pattern: String): String {
            val formatter = DateTimeFormatter.ofPattern(pattern, Locale.getDefault())
            return getCurrentDateTime().format(formatter)
        }
    }
    val previewSettingsRepo = InMemorySettingsRepository(
        MirrorSettings(
            isConfigured = true,
            showClock = true,
            showWeather = true,
            showVgn = true,
            showNews = true,
            themeMode = MirrorThemeMode.LIGHT,
            temperatureUnit = TemperatureUnit.CELSIUS,
            weatherZone = WidgetZone.TOP_START,
            clockZone = WidgetZone.TOP_CENTER,
            vgnZone = WidgetZone.TOP_END,
            newsZone = WidgetZone.BOTTOM_START,
            weatherForecastCount = 3,
            newsVisibleCount = 2
        )
    )
    val previewSettingsVm = SettingsViewModel(
        settingsRepository = previewSettingsRepo,
        weatherRepository = object : WeatherRepository() {},
        vgnRepository = object : VgnRepository() {}
    )

    SmartMirrorTheme(themeMode = MirrorThemeMode.LIGHT) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            SmartMirror(
                dateTimeViewModel = DateTimeViewModel(mockTimeProvider),
                newsViewModel = MockNewsViewModel(),
                weatherViewModel = MockWeatherViewModel(),
                vgnViewModel = MockVgnViewModel(),
                settingsViewModel = previewSettingsVm
            )
        }
    }
}
