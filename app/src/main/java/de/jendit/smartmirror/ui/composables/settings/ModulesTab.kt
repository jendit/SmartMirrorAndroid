package de.jendit.smartmirror.ui.composables.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.jendit.smartmirror.R
import de.jendit.smartmirror.data.settings.MirrorModuleId
import de.jendit.smartmirror.data.settings.MirrorSettings
import de.jendit.smartmirror.data.settings.WidgetSizeScale
import de.jendit.smartmirror.data.settings.WidgetZone
import de.jendit.smartmirror.data.settings.ZoneColumn
import de.jendit.smartmirror.data.settings.ZoneRow
import de.jendit.smartmirror.utils.localizedString

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ModulesTabContent(
    draft: MirrorSettings,
    isCompact: Boolean = false,
    onUpdateDraft: ((MirrorSettings) -> MirrorSettings) -> Unit,
    onSetModuleZone: (MirrorModuleId, WidgetZone) -> Unit,
    onMoveModuleOrder: (MirrorModuleId, Int) -> Unit,
    onSetModuleSizeScale: (MirrorModuleId, WidgetSizeScale) -> Unit,
    onResetLayout: () -> Unit
) {
    val palette = LocalDialogPalette.current

    Column(verticalArrangement = Arrangement.spacedBy(if (isCompact) 12.dp else 14.dp)) {
        if (isCompact) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader(
                    title = localizedString(R.string.modules_section_title),
                    subtitle = localizedString(R.string.modules_section_subtitle)
                )
                OutlinedButton(
                    onClick = onResetLayout,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    border = BorderStroke(if (palette.isHighContrastBorder) 1.5.dp else 1.dp, palette.border),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.primaryText),
                    modifier = Modifier.testTag("ResetLayoutButton")
                ) {
                    Text(localizedString(R.string.action_reset_layout), fontSize = 13.sp)
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    SectionHeader(
                        title = localizedString(R.string.modules_section_title),
                        subtitle = localizedString(R.string.modules_section_subtitle)
                    )
                }
                OutlinedButton(
                    onClick = onResetLayout,
                    border = BorderStroke(if (palette.isHighContrastBorder) 1.5.dp else 1.dp, palette.border),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.primaryText),
                    modifier = Modifier.testTag("ResetLayoutButton")
                ) {
                    Text(localizedString(R.string.action_reset_layout), fontSize = 13.sp)
                }
            }
        }

        ModuleLayoutCard(
            moduleId = MirrorModuleId.CLOCK,
            title = localizedString(R.string.module_clock_title),
            description = localizedString(R.string.module_clock_desc),
            checked = draft.showClock,
            switchTag = "Switch_Clock",
            draft = draft,
            onCheckedChange = { enabled -> onUpdateDraft { it.copy(showClock = enabled) } },
            onSelectZone = { zone -> onSetModuleZone(MirrorModuleId.CLOCK, zone) },
            onMoveOrder = { delta -> onMoveModuleOrder(MirrorModuleId.CLOCK, delta) },
            onSelectScale = { scale -> onSetModuleSizeScale(MirrorModuleId.CLOCK, scale) }
        )

        ModuleLayoutCard(
            moduleId = MirrorModuleId.WEATHER,
            title = localizedString(R.string.module_weather_title),
            description = if (draft.weatherCityName.isNotBlank()) {
                localizedString(R.string.module_weather_desc_city, draft.weatherCityName)
            } else {
                localizedString(R.string.module_weather_desc_empty)
            },
            checked = draft.showWeather,
            switchTag = "Switch_Weather",
            draft = draft,
            onCheckedChange = { enabled -> onUpdateDraft { it.copy(showWeather = enabled) } },
            onSelectZone = { zone -> onSetModuleZone(MirrorModuleId.WEATHER, zone) },
            onMoveOrder = { delta -> onMoveModuleOrder(MirrorModuleId.WEATHER, delta) },
            onSelectScale = { scale -> onSetModuleSizeScale(MirrorModuleId.WEATHER, scale) }
        )

        ModuleLayoutCard(
            moduleId = MirrorModuleId.VGN,
            title = localizedString(R.string.module_transit_title),
            description = if (draft.activeTransitStopName.isNotBlank()) {
                localizedString(
                    R.string.module_transit_desc_stop,
                    draft.transitProvider.shortName,
                    draft.activeTransitStopName
                )
            } else {
                localizedString(R.string.module_transit_desc_empty)
            },
            checked = draft.showVgn,
            switchTag = "Switch_Vgn",
            draft = draft,
            onCheckedChange = { enabled -> onUpdateDraft { it.copy(showVgn = enabled) } },
            onSelectZone = { zone -> onSetModuleZone(MirrorModuleId.VGN, zone) },
            onMoveOrder = { delta -> onMoveModuleOrder(MirrorModuleId.VGN, delta) },
            onSelectScale = { scale -> onSetModuleSizeScale(MirrorModuleId.VGN, scale) }
        )

        ModuleLayoutCard(
            moduleId = MirrorModuleId.NEWS,
            title = localizedString(R.string.module_news_title),
            description = localizedString(R.string.module_news_desc_source, draft.newsSource.shortName),
            checked = draft.showNews,
            switchTag = "Switch_News",
            draft = draft,
            onCheckedChange = { enabled -> onUpdateDraft { it.copy(showNews = enabled) } },
            onSelectZone = { zone -> onSetModuleZone(MirrorModuleId.NEWS, zone) },
            onMoveOrder = { delta -> onMoveModuleOrder(MirrorModuleId.NEWS, delta) },
            onSelectScale = { scale -> onSetModuleSizeScale(MirrorModuleId.NEWS, scale) }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ModuleLayoutCard(
    moduleId: MirrorModuleId,
    title: String,
    description: String,
    checked: Boolean,
    switchTag: String,
    draft: MirrorSettings,
    onCheckedChange: (Boolean) -> Unit,
    onSelectZone: (WidgetZone) -> Unit,
    onMoveOrder: (Int) -> Unit,
    onSelectScale: (WidgetSizeScale) -> Unit
) {
    val palette = LocalDialogPalette.current
    val currentZone = draft.zoneFor(moduleId)
    val currentZoneLabel = localizedString(currentZone.labelRes)
    val currentScale = draft.sizeScaleFor(moduleId)

    val zoneSiblings = remember(draft, currentZone) {
        MirrorModuleId.entries
            .filter { draft.zoneFor(it) == currentZone }
            .sortedWith(compareBy<MirrorModuleId> { draft.orderFor(it) }.thenBy { it.ordinal })
    }
    val indexInZone = zoneSiblings.indexOf(moduleId)

    ConfigCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onCheckedChange(!checked) },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.primaryText
                    )
                    Text(
                        text = description,
                        fontSize = 13.sp,
                        color = palette.secondaryText
                    )
                }
                Switch(
                    checked = checked,
                    onCheckedChange = onCheckedChange,
                    modifier = Modifier.testTag(switchTag),
                    colors = configSwitchColors()
                )
            }

            if (checked) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = palette.border)
                Spacer(modifier = Modifier.height(12.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column {
                        Text(
                            text = localizedString(R.string.module_position_label, currentZoneLabel),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.primaryText
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        ZoneGridPicker(
                            moduleId = moduleId,
                            selectedZone = currentZone,
                            draft = draft,
                            onSelectZone = onSelectZone
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column {
                            Text(
                                text = localizedString(R.string.module_scale_label),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.primaryText
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                WidgetSizeScale.entries.forEach { scaleOption ->
                                    ConfigFilterChip(
                                        selected = currentScale == scaleOption,
                                        label = localizedString(scaleOption.labelRes),
                                        tag = "ModuleScale_${moduleId.name}_${scaleOption.name}",
                                        onClick = { onSelectScale(scaleOption) }
                                    )
                                }
                            }
                        }

                        if (zoneSiblings.size > 1) {
                            Column {
                                Text(
                                    text = localizedString(
                                        R.string.module_order_label,
                                        currentZoneLabel,
                                        indexInZone + 1,
                                        zoneSiblings.size
                                    ),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.primaryText
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { onMoveOrder(-1) },
                                        enabled = indexInZone > 0,
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        border = BorderStroke(1.dp, palette.border),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.primaryText),
                                        modifier = Modifier.testTag("MoveUp_${moduleId.name}")
                                    ) {
                                        Text(localizedString(R.string.action_move_up), fontSize = 12.sp)
                                    }
                                    OutlinedButton(
                                        onClick = { onMoveOrder(1) },
                                        enabled = indexInZone < zoneSiblings.lastIndex,
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        border = BorderStroke(1.dp, palette.border),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.primaryText),
                                        modifier = Modifier.testTag("MoveDown_${moduleId.name}")
                                    ) {
                                        Text(localizedString(R.string.action_move_down), fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ZoneGridPicker(
    moduleId: MirrorModuleId,
    selectedZone: WidgetZone,
    draft: MirrorSettings,
    onSelectZone: (WidgetZone) -> Unit
) {
    val palette = LocalDialogPalette.current
    val borderWidth = if (palette.isHighContrastBorder) 1.5.dp else 1.dp

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        ZoneRow.entries.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                ZoneColumn.entries.forEach { col ->
                    val zone = WidgetZone.fromRowAndColumn(row, col)
                    val isSelected = zone == selectedZone
                    val hasOtherEnabledModule = MirrorModuleId.entries.any { other ->
                        other != moduleId && draft.isModuleEnabled(other) && draft.zoneFor(other) == zone
                    }
                    val shortCode = localizedString(zone.shortLabelRes)

                    val cellBg = when {
                        isSelected -> palette.accent
                        hasOtherEnabledModule -> palette.header
                        else -> palette.card
                    }
                    val cellText = if (isSelected) palette.onAccent else palette.primaryText

                    Box(
                        modifier = Modifier
                            .size(width = 44.dp, height = 34.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(cellBg)
                            .border(
                                width = borderWidth,
                                color = if (isSelected) palette.accent else palette.border,
                                shape = RoundedCornerShape(6.dp)
                            )
                            .clickable { onSelectZone(zone) }
                            .testTag("ZoneCell_${moduleId.name}_${zone.name}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (hasOtherEnabledModule && !isSelected) "$shortCode•" else shortCode,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = cellText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
