package de.jendit.smartmirror.ui.composables.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.jendit.smartmirror.R
import de.jendit.smartmirror.ui.theme.DarkDialogPalette
import de.jendit.smartmirror.utils.localizedString
import de.jendit.smartmirror.viewmodel.LocalizedMessage

internal val LocalDialogPalette = compositionLocalOf { DarkDialogPalette }

@Composable
internal fun resolveMessage(message: LocalizedMessage?): String? {
    if (message == null) return null
    return localizedString(message.resId, *message.args.toTypedArray())
}

@Composable
internal fun SectionHeader(title: String, subtitle: String) {
    val palette = LocalDialogPalette.current
    Column {
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.primaryText
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            fontSize = 13.sp,
            color = palette.secondaryText
        )
    }
}

@Composable
internal fun ConfigCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val palette = LocalDialogPalette.current
    val borderWidth = if (palette.isHighContrastBorder) 1.5.dp else 1.dp
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = palette.card,
        border = BorderStroke(borderWidth, palette.border),
        content = content
    )
}

@Composable
internal fun ModuleToggleCard(
    title: String,
    description: String,
    checked: Boolean,
    tag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = LocalDialogPalette.current
    ConfigCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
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
                modifier = Modifier.testTag(tag),
                colors = configSwitchColors()
            )
        }
    }
}

@Composable
internal fun configSwitchColors(): androidx.compose.material3.SwitchColors {
    val palette = LocalDialogPalette.current
    return SwitchDefaults.colors(
        checkedThumbColor = palette.onAccent,
        checkedTrackColor = palette.accent,
        checkedBorderColor = palette.accent,
        uncheckedThumbColor = palette.secondaryText,
        uncheckedTrackColor = palette.card,
        uncheckedBorderColor = palette.border
    )
}

@Composable
internal fun ConfigFilterChip(
    selected: Boolean,
    label: String,
    tag: String? = null,
    onClick: () -> Unit
) {
    val palette = LocalDialogPalette.current
    val borderWidth = if (palette.isHighContrastBorder) 1.5.dp else 1.dp
    FilterChip(
        selected = selected,
        onClick = onClick,
        modifier = if (tag != null) Modifier.testTag(tag) else Modifier,
        label = {
            Text(
                text = label,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = palette.card,
            labelColor = palette.primaryText,
            selectedContainerColor = palette.accent,
            selectedLabelColor = palette.onAccent
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = palette.border,
            selectedBorderColor = palette.accent,
            borderWidth = borderWidth,
            selectedBorderWidth = borderWidth
        )
    )
}

@Composable
internal fun DirectionOptionRow(
    selected: Boolean,
    label: String,
    onClick: () -> Unit
) {
    val palette = LocalDialogPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick,
            colors = RadioButtonDefaults.colors(
                selectedColor = palette.accent,
                unselectedColor = palette.secondaryText
            )
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = label, color = palette.primaryText, fontSize = 15.sp)
    }
}

@Composable
internal fun configTextFieldColors(): androidx.compose.material3.TextFieldColors {
    val palette = LocalDialogPalette.current
    return OutlinedTextFieldDefaults.colors(
        focusedTextColor = palette.primaryText,
        unfocusedTextColor = palette.primaryText,
        focusedContainerColor = palette.card,
        unfocusedContainerColor = palette.card,
        focusedBorderColor = palette.accent,
        unfocusedBorderColor = palette.border,
        focusedLabelColor = palette.accent,
        unfocusedLabelColor = palette.secondaryText,
        focusedPlaceholderColor = palette.secondaryText.copy(alpha = if (palette.isHighContrastBorder) 1f else 0.7f),
        unfocusedPlaceholderColor = palette.secondaryText.copy(alpha = if (palette.isHighContrastBorder) 1f else 0.7f),
        cursorColor = palette.accent
    )
}

private fun AnnotatedString.Builder.appendExternalLink(
    label: String,
    url: String,
    linkStyles: TextLinkStyles
) {
    withLink(LinkAnnotation.Url(url = url, styles = linkStyles)) {
        append(label)
    }
}

@Composable
private fun rememberAttributionLinkStyles(): TextLinkStyles {
    val palette = LocalDialogPalette.current
    return remember(palette.accent) {
        TextLinkStyles(
            style = SpanStyle(
                color = palette.accent,
                fontWeight = FontWeight.Medium,
                textDecoration = TextDecoration.Underline
            )
        )
    }
}

@Composable
internal fun OpenMeteoAttributionText() {
    val palette = LocalDialogPalette.current
    val linkStyles = rememberAttributionLinkStyles()
    val prefix = localizedString(R.string.weather_attribution_prefix)
    val licenseLabel = localizedString(R.string.weather_attribution_license)
    val scope = localizedString(R.string.weather_attribution_scope)
    val annotated = remember(prefix, licenseLabel, scope, linkStyles) {
        buildAnnotatedString {
            append(prefix.trimEnd())
            append(" ")
            appendExternalLink("Open-Meteo.com", "https://open-meteo.com/", linkStyles)
            append(" ")
            append(licenseLabel.trim())
            append(" ")
            appendExternalLink("CC BY 4.0", "https://creativecommons.org/licenses/by/4.0/", linkStyles)
            append(" ")
            append(scope.trimStart())
        }
    }
    Text(
        text = annotated,
        color = palette.secondaryText,
        fontSize = 12.sp,
        lineHeight = 17.sp
    )
}

@Composable
internal fun IconsAttributionText() {
    val palette = LocalDialogPalette.current
    val linkStyles = rememberAttributionLinkStyles()
    val weatherPrefix = localizedString(R.string.display_sources_icons_prefix)
    val transitPrefix = localizedString(R.string.display_sources_icons_transit_prefix)
    val annotated = remember(weatherPrefix, transitPrefix, linkStyles) {
        buildAnnotatedString {
            append(weatherPrefix.trimEnd())
            append(" ")
            appendExternalLink("Dovora Interactive", "https://www.dovora.com/", linkStyles)
            append(" (")
            appendExternalLink("CC BY-SA 4.0", "https://creativecommons.org/licenses/by-sa/4.0/", linkStyles)
            append(")")
            append(transitPrefix)
            appendExternalLink("Material Icons", "https://fonts.google.com/icons", linkStyles)
            append(" (")
            appendExternalLink("Apache 2.0", "https://www.apache.org/licenses/LICENSE-2.0", linkStyles)
            append(")")
        }
    }
    Text(
        text = annotated,
        color = palette.secondaryText,
        fontSize = 12.sp,
        lineHeight = 17.sp
    )
}

@Composable
internal fun TransitAttributionText(isTransitous: Boolean) {
    val palette = LocalDialogPalette.current
    if (!isTransitous) {
        Text(
            text = localizedString(R.string.transit_attribution_vgn),
            color = palette.secondaryText,
            fontSize = 12.sp,
            lineHeight = 17.sp
        )
        return
    }
    val linkStyles = rememberAttributionLinkStyles()
    val prefix = localizedString(R.string.transit_attribution_prefix)
    val sourcesLink = localizedString(R.string.transit_attribution_sources_link)
    val osmPrefix = localizedString(R.string.transit_attribution_osm_prefix)
    val osmLink = localizedString(R.string.transit_attribution_osm_link)
    val gtfsSuffix = localizedString(R.string.transit_attribution_gtfs_suffix)
    val annotated = remember(prefix, sourcesLink, osmPrefix, osmLink, gtfsSuffix, linkStyles) {
        buildAnnotatedString {
            append(prefix.trimEnd())
            append(" ")
            appendExternalLink(sourcesLink, "https://transitous.org/sources/", linkStyles)
            append(" ")
            append(osmPrefix.trim())
            append(" ")
            appendExternalLink(osmLink, "https://www.openstreetmap.org/copyright", linkStyles)
            append(" ")
            append(gtfsSuffix.trimStart())
        }
    }
    Text(
        text = annotated,
        color = palette.secondaryText,
        fontSize = 12.sp,
        lineHeight = 17.sp
    )
}

@Composable
internal fun ProjectPrivacyAttributionText() {
    val palette = LocalDialogPalette.current
    val linkStyles = rememberAttributionLinkStyles()
    val projectPrefix = localizedString(R.string.display_sources_project_prefix)
    val privacyLink = localizedString(R.string.display_sources_privacy_link)
    val contactPrefix = localizedString(R.string.display_sources_contact_prefix)
    val annotated = remember(projectPrefix, privacyLink, contactPrefix, linkStyles) {
        buildAnnotatedString {
            append(projectPrefix.trimEnd())
            append(" ")
            appendExternalLink("GitHub (Apache 2.0)", "https://github.com/jendit/SmartMirrorAndroid", linkStyles)
            append(" · ")
            appendExternalLink(privacyLink, "https://github.com/jendit/SmartMirrorAndroid/blob/main/PRIVACY.md", linkStyles)
            append(contactPrefix)
            appendExternalLink("dev@jendit.de", "mailto:dev@jendit.de", linkStyles)
        }
    }
    Text(
        text = annotated,
        color = palette.secondaryText,
        fontSize = 12.sp,
        lineHeight = 17.sp
    )
}
