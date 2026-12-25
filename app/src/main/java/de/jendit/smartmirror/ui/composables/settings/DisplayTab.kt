package de.jendit.smartmirror.ui.composables.settings

import de.jendit.smartmirror.BuildConfig
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.jendit.smartmirror.R
import de.jendit.smartmirror.data.settings.AppLanguage
import de.jendit.smartmirror.data.settings.MirrorSettings
import de.jendit.smartmirror.data.settings.MirrorThemeMode
import de.jendit.smartmirror.data.settings.RefreshProfile
import de.jendit.smartmirror.data.settings.ScreenOrientationMode
import de.jendit.smartmirror.data.settings.TemperatureUnit
import de.jendit.smartmirror.data.settings.TimeFormatMode
import de.jendit.smartmirror.utils.localizedString
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun DisplayTabContent(
    draft: MirrorSettings,
    onUpdateDraft: ((MirrorSettings) -> MirrorSettings) -> Unit,
    onSetGlobalFontScale: (Float) -> Unit,
    onAdjustGlobalFontScale: (Float) -> Unit,
    onSelectRefreshProfile: (RefreshProfile) -> Unit,
    onUpdateRefreshParameter: (((MirrorSettings) -> MirrorSettings) -> Unit)
) {
    val palette = LocalDialogPalette.current
    val fontScalePercent = (draft.normalizedGlobalFontScale * 100f).roundToInt()

    val uiRefreshOptions = listOf(
        15 to localizedString(R.string.display_ui_refresh_15s),
        60 to localizedString(R.string.unit_minutes_short, 1),
        300 to localizedString(R.string.unit_minutes_short, 5),
        900 to localizedString(R.string.unit_minutes_short, 15),
        1800 to localizedString(R.string.unit_minutes_short, 30),
        3600 to localizedString(R.string.unit_minutes_short, 60)
    )
    val vgnRefreshOptions = listOf(1, 2, 5, 10, 15, 30)
    val weatherAndNewsRefreshOptions = listOf(15, 30, 60, 120, 180)

    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        // 0. Language & Regional Formats
        SectionHeader(
            title = localizedString(R.string.display_language_title),
            subtitle = localizedString(R.string.display_language_subtitle)
        )
        ConfigCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = localizedString(R.string.display_language_label),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.primaryText
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppLanguage.entries.forEach { lang ->
                            ConfigFilterChip(
                                selected = draft.appLanguage == lang,
                                label = localizedString(lang.labelRes),
                                tag = "LanguageChip_${lang.name}",
                                onClick = { onUpdateDraft { it.copy(appLanguage = lang) } }
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = localizedString(R.string.display_time_format_label),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.primaryText
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TimeFormatMode.entries.forEach { mode ->
                            ConfigFilterChip(
                                selected = draft.timeFormatMode == mode,
                                label = localizedString(mode.labelRes),
                                tag = "TimeFormatChip_${mode.name}",
                                onClick = { onUpdateDraft { it.copy(timeFormatMode = mode) } }
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = localizedString(R.string.display_temp_unit_label),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.primaryText
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TemperatureUnit.entries.forEach { unit ->
                            ConfigFilterChip(
                                selected = draft.temperatureUnit == unit,
                                label = localizedString(unit.labelRes),
                                tag = "TempUnitChip_${unit.name}",
                                onClick = { onUpdateDraft { it.copy(temperatureUnit = unit) } }
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = palette.border)

        // 1. Theme Mode
        SectionHeader(
            title = localizedString(R.string.display_theme_title),
            subtitle = localizedString(R.string.display_theme_subtitle)
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MirrorThemeMode.entries.forEach { mode ->
                ConfigFilterChip(
                    selected = draft.themeMode == mode,
                    label = localizedString(mode.labelRes),
                    tag = "ThemeChip_${mode.name}",
                    onClick = { onUpdateDraft { it.copy(themeMode = mode) } }
                )
            }
        }

        HorizontalDivider(color = palette.border)

        // 2. Screen Orientation
        SectionHeader(
            title = localizedString(R.string.display_orientation_title),
            subtitle = localizedString(R.string.display_orientation_subtitle)
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ScreenOrientationMode.entries.forEach { mode ->
                ConfigFilterChip(
                    selected = draft.screenOrientation == mode,
                    label = localizedString(mode.labelRes),
                    tag = "OrientationChip_${mode.name}",
                    onClick = { onUpdateDraft { it.copy(screenOrientation = mode) } }
                )
            }
        }

        HorizontalDivider(color = palette.border)

        // 3. Global Font Scale
        SectionHeader(
            title = localizedString(R.string.display_font_scale_title),
            subtitle = localizedString(R.string.display_font_scale_subtitle)
        )
        ConfigCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onAdjustGlobalFontScale(-0.05f) },
                            enabled = draft.normalizedGlobalFontScale > MirrorSettings.MIN_FONT_SCALE,
                            border = BorderStroke(1.dp, palette.border),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.primaryText),
                            modifier = Modifier.testTag("FontScaleDecrease")
                        ) {
                            Text("− 5 %", fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = "$fontScalePercent %",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.primaryText,
                            modifier = Modifier
                                .width(72.dp)
                                .testTag("FontScaleValueText"),
                            textAlign = TextAlign.Center
                        )
                        OutlinedButton(
                            onClick = { onAdjustGlobalFontScale(0.05f) },
                            enabled = draft.normalizedGlobalFontScale < MirrorSettings.MAX_FONT_SCALE,
                            border = BorderStroke(1.dp, palette.border),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.primaryText),
                            modifier = Modifier.testTag("FontScaleIncrease")
                        ) {
                            Text("+ 5 %", fontWeight = FontWeight.Bold)
                        }
                    }

                    if (fontScalePercent != 100) {
                        OutlinedButton(
                            onClick = { onSetGlobalFontScale(1.0f) },
                            border = BorderStroke(1.dp, palette.border),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.primaryText),
                            modifier = Modifier.testTag("FontScaleReset")
                        ) {
                            Text(localizedString(R.string.action_reset_100), fontSize = 13.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Slider(
                    value = draft.normalizedGlobalFontScale,
                    onValueChange = { onSetGlobalFontScale(it) },
                    valueRange = MirrorSettings.MIN_FONT_SCALE..MirrorSettings.MAX_FONT_SCALE,
                    steps = 14,
                    colors = SliderDefaults.colors(
                        thumbColor = palette.accent,
                        activeTrackColor = palette.accent,
                        inactiveTrackColor = palette.border
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("FontScaleSlider")
                )
            }
        }

        HorizontalDivider(color = palette.border)

        // 3b. Custom Screen Edge Padding (Overscan)
        val isDefaultPadding = draft.hasUniformScreenPadding &&
            draft.customPaddingTopDp == MirrorSettings.DEFAULT_SCREEN_PADDING_DP
        var showPerEdgePadding by remember { mutableStateOf(!draft.hasUniformScreenPadding) }
        val paddingSummaryText = if (draft.hasUniformScreenPadding) {
            "${draft.customPaddingTopDp} dp"
        } else {
            "${draft.customPaddingTopDp} / ${draft.customPaddingEndDp} / ${draft.customPaddingBottomDp} / ${draft.customPaddingStartDp} dp"
        }

        SectionHeader(
            title = localizedString(R.string.display_padding_title),
            subtitle = localizedString(R.string.display_padding_subtitle)
        )
        ConfigCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (!showPerEdgePadding) {
                            OutlinedButton(
                                onClick = {
                                    onUpdateDraft {
                                        it.withUniformScreenPadding(it.customPaddingTopDp - 2)
                                    }
                                },
                                enabled = draft.customPaddingTopDp > MirrorSettings.MIN_SCREEN_PADDING_DP,
                                border = BorderStroke(1.dp, palette.border),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.primaryText),
                                modifier = Modifier.testTag("EdgePaddingDecrease")
                            ) {
                                Text("− 2 dp", fontWeight = FontWeight.Bold)
                            }
                        }
                        Text(
                            text = paddingSummaryText,
                            fontSize = if (draft.hasUniformScreenPadding) 19.sp else 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.primaryText,
                            modifier = Modifier.testTag("EdgePaddingValueText")
                        )
                        if (!showPerEdgePadding) {
                            OutlinedButton(
                                onClick = {
                                    onUpdateDraft {
                                        it.withUniformScreenPadding(it.customPaddingTopDp + 2)
                                    }
                                },
                                enabled = draft.customPaddingTopDp < MirrorSettings.MAX_SCREEN_PADDING_DP,
                                border = BorderStroke(1.dp, palette.border),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.primaryText),
                                modifier = Modifier.testTag("EdgePaddingIncrease")
                            ) {
                                Text("+ 2 dp", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (!isDefaultPadding) {
                        OutlinedButton(
                            onClick = {
                                onUpdateDraft {
                                    it.withUniformScreenPadding(MirrorSettings.DEFAULT_SCREEN_PADDING_DP)
                                }
                            },
                            border = BorderStroke(1.dp, palette.border),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.primaryText),
                            modifier = Modifier.testTag("EdgePaddingReset")
                        ) {
                            Text(localizedString(R.string.display_padding_reset), fontSize = 13.sp)
                        }
                    }
                }

                if (!showPerEdgePadding) {
                    Slider(
                        value = draft.customPaddingTopDp.toFloat(),
                        onValueChange = { value ->
                            onUpdateDraft { it.withUniformScreenPadding(value.roundToInt()) }
                        },
                        valueRange = MirrorSettings.MIN_SCREEN_PADDING_DP.toFloat()..MirrorSettings.MAX_SCREEN_PADDING_DP.toFloat(),
                        colors = SliderDefaults.colors(
                            thumbColor = palette.accent,
                            activeTrackColor = palette.accent,
                            inactiveTrackColor = palette.border
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("EdgePaddingSlider")
                    )
                }

                ConfigFilterChip(
                    selected = showPerEdgePadding,
                    label = localizedString(R.string.display_padding_per_edge),
                    tag = "EdgePaddingPerEdgeToggle",
                    onClick = { showPerEdgePadding = !showPerEdgePadding }
                )

                if (showPerEdgePadding) {
                    val edgeItems = listOf(
                        Triple(
                            localizedString(R.string.display_padding_top, draft.customPaddingTopDp),
                            draft.customPaddingTopDp,
                            "EdgePaddingTopSlider"
                        ) to { dp: Int -> onUpdateDraft { it.copy(customPaddingTopDp = dp) } },
                        Triple(
                            localizedString(R.string.display_padding_bottom, draft.customPaddingBottomDp),
                            draft.customPaddingBottomDp,
                            "EdgePaddingBottomSlider"
                        ) to { dp: Int -> onUpdateDraft { it.copy(customPaddingBottomDp = dp) } },
                        Triple(
                            localizedString(R.string.display_padding_start, draft.customPaddingStartDp),
                            draft.customPaddingStartDp,
                            "EdgePaddingStartSlider"
                        ) to { dp: Int -> onUpdateDraft { it.copy(customPaddingStartDp = dp) } },
                        Triple(
                            localizedString(R.string.display_padding_end, draft.customPaddingEndDp),
                            draft.customPaddingEndDp,
                            "EdgePaddingEndSlider"
                        ) to { dp: Int -> onUpdateDraft { it.copy(customPaddingEndDp = dp) } }
                    )
                    edgeItems.forEach { (meta, onChange) ->
                        val (label, currentDp, tag) = meta
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(text = label, fontSize = 13.sp, color = palette.secondaryText)
                            Slider(
                                value = currentDp.toFloat(),
                                onValueChange = { onChange(it.roundToInt()) },
                                valueRange = MirrorSettings.MIN_SCREEN_PADDING_DP.toFloat()..MirrorSettings.MAX_SCREEN_PADDING_DP.toFloat(),
                                colors = SliderDefaults.colors(
                                    thumbColor = palette.accent,
                                    activeTrackColor = palette.accent,
                                    inactiveTrackColor = palette.border
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag(tag)
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = palette.border)

        // 4. Refresh Rates & E-Ink Optimization
        SectionHeader(
            title = localizedString(R.string.display_refresh_title),
            subtitle = localizedString(R.string.display_refresh_subtitle)
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RefreshProfile.entries.forEach { profile ->
                ConfigFilterChip(
                    selected = draft.refreshProfile == profile,
                    label = localizedString(profile.labelRes),
                    tag = "RefreshProfile_${profile.name}",
                    onClick = { onSelectRefreshProfile(profile) }
                )
            }
        }

        ConfigCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = localizedString(R.string.display_ui_refresh_title),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.primaryText
                )
                Text(
                    text = if (draft.showRelativeTransitTime) {
                        localizedString(R.string.display_ui_refresh_live_desc)
                    } else {
                        localizedString(R.string.display_ui_refresh_calm_desc)
                    },
                    fontSize = 13.sp,
                    color = palette.secondaryText
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    uiRefreshOptions.forEach { (seconds, label) ->
                        ConfigFilterChip(
                            selected = draft.uiRefreshSeconds == seconds,
                            label = label,
                            tag = "UiRefresh_$seconds",
                            onClick = {
                                onUpdateRefreshParameter { it.copy(uiRefreshSeconds = seconds) }
                            }
                        )
                    }
                }
            }
        }

        ModuleToggleCard(
            title = localizedString(R.string.display_animations_title),
            description = localizedString(R.string.display_animations_desc),
            checked = draft.enableAnimations,
            tag = "Switch_Animations",
            onCheckedChange = { enabled ->
                onUpdateRefreshParameter { it.copy(enableAnimations = enabled) }
            }
        )

        ConfigCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = localizedString(R.string.display_network_title),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.primaryText
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = localizedString(R.string.display_network_transit, draft.vgnRefreshMinutes),
                        fontSize = 13.sp,
                        color = palette.secondaryText
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        vgnRefreshOptions.forEach { mins ->
                            ConfigFilterChip(
                                selected = draft.vgnRefreshMinutes == mins,
                                label = localizedString(R.string.unit_minutes_short, mins),
                                tag = "VgnRefresh_$mins",
                                onClick = {
                                    onUpdateRefreshParameter { it.copy(vgnRefreshMinutes = mins) }
                                }
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = localizedString(R.string.display_network_weather, draft.weatherRefreshMinutes),
                        fontSize = 13.sp,
                        color = palette.secondaryText
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        weatherAndNewsRefreshOptions.forEach { mins ->
                            ConfigFilterChip(
                                selected = draft.weatherRefreshMinutes == mins,
                                label = localizedString(R.string.unit_minutes_short, mins),
                                tag = "WeatherRefresh_$mins",
                                onClick = {
                                    onUpdateRefreshParameter { it.copy(weatherRefreshMinutes = mins) }
                                }
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = localizedString(R.string.display_network_news, draft.newsRefreshMinutes),
                        fontSize = 13.sp,
                        color = palette.secondaryText
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        weatherAndNewsRefreshOptions.forEach { mins ->
                            ConfigFilterChip(
                                selected = draft.newsRefreshMinutes == mins,
                                label = localizedString(R.string.unit_minutes_short, mins),
                                tag = "NewsRefresh_$mins",
                                onClick = {
                                    onUpdateRefreshParameter { it.copy(newsRefreshMinutes = mins) }
                                }
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = palette.border)

        SectionHeader(
            title = localizedString(R.string.display_sources_title),
            subtitle = localizedString(R.string.display_sources_subtitle)
        )
        ConfigCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("DisplaySourcesAttributionCard")
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OpenMeteoAttributionText()
                TransitAttributionText(isTransitous = true)
                Text(
                    text = localizedString(R.string.display_sources_news_label).trimEnd() +
                        " " +
                        localizedString(R.string.display_sources_news_value),
                    color = palette.secondaryText,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
                IconsAttributionText()
                ProjectPrivacyAttributionText()
                Text(
                    text = localizedString(
                        R.string.display_sources_app_version,
                        BuildConfig.VERSION_NAME,
                        BuildConfig.VERSION_CODE
                    ),
                    color = palette.secondaryText,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    modifier = Modifier.testTag("DisplaySourcesVersionText")
                )
            }
        }
    }
}
