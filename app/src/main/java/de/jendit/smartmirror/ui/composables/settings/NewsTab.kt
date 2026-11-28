package de.jendit.smartmirror.ui.composables.settings

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import de.jendit.smartmirror.R
import de.jendit.smartmirror.data.settings.GoogleNewsEdition
import de.jendit.smartmirror.data.settings.GoogleNewsTopic
import de.jendit.smartmirror.data.settings.MirrorSettings
import de.jendit.smartmirror.data.settings.NewsSourceMode
import de.jendit.smartmirror.data.settings.TagesschauRegion
import de.jendit.smartmirror.data.settings.TagesschauRessort
import de.jendit.smartmirror.utils.localizedString

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun NewsTabContent(
    draft: MirrorSettings,
    onUpdateDraft: ((MirrorSettings) -> MirrorSettings) -> Unit,
    onUpdateRefreshParameter: (((MirrorSettings) -> MirrorSettings) -> Unit),
    onToggleRegion: (Int) -> Unit,
    onToggleRessort: (String) -> Unit,
    onToggleGoogleTopic: (String) -> Unit
) {
    val palette = LocalDialogPalette.current
    val rotationOptions = listOf(
        0 to localizedString(R.string.news_rotation_static),
        30 to localizedString(R.string.unit_seconds_short, 30),
        60 to localizedString(R.string.unit_minutes_short, 1),
        120 to localizedString(R.string.unit_minutes_short, 2),
        300 to localizedString(R.string.unit_minutes_short, 5),
        900 to localizedString(R.string.unit_minutes_short, 15),
        1800 to localizedString(R.string.unit_minutes_short, 30)
    )

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        SectionHeader(
            title = localizedString(R.string.news_source_title),
            subtitle = localizedString(R.string.news_source_subtitle)
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NewsSourceMode.entries.forEach { source ->
                ConfigFilterChip(
                    selected = draft.newsSource == source,
                    label = localizedString(source.labelRes),
                    tag = "NewsSource_${source.name}",
                    onClick = { onUpdateDraft { it.copy(newsSource = source) } }
                )
            }
        }

        HorizontalDivider(color = palette.border)

        SectionHeader(
            title = localizedString(R.string.news_layout_title),
            subtitle = localizedString(R.string.news_layout_subtitle)
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            (1..5).forEach { count ->
                ConfigFilterChip(
                    selected = draft.newsVisibleCount == count,
                    label = if (count == 1) {
                        localizedString(R.string.news_count_one)
                    } else {
                        localizedString(R.string.news_count_many, count)
                    },
                    tag = "NewsCount_$count",
                    onClick = { onUpdateDraft { it.copy(newsVisibleCount = count) } }
                )
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            rotationOptions.forEach { (seconds, label) ->
                ConfigFilterChip(
                    selected = draft.newsRotationSeconds == seconds,
                    label = label,
                    tag = "NewsRotation_$seconds",
                    onClick = {
                        onUpdateRefreshParameter { it.copy(newsRotationSeconds = seconds) }
                    }
                )
            }
        }

        HorizontalDivider(color = palette.border)

        if (draft.newsSource == NewsSourceMode.GOOGLE_NEWS_RSS) {
            SectionHeader(
                title = localizedString(R.string.news_google_edition_title),
                subtitle = localizedString(R.string.news_google_edition_subtitle)
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GoogleNewsEdition.entries.forEach { edition ->
                    ConfigFilterChip(
                        selected = draft.googleNewsEdition == edition,
                        label = edition.label,
                        tag = "GoogleEdition_${edition.name}",
                        onClick = { onUpdateDraft { it.copy(googleNewsEdition = edition) } }
                    )
                }
            }

            HorizontalDivider(color = palette.border)

            SectionHeader(
                title = localizedString(R.string.news_google_topics_title),
                subtitle = localizedString(R.string.news_google_topics_subtitle)
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GoogleNewsTopic.entries.forEach { topic ->
                    ConfigFilterChip(
                        selected = topic.apiValue in draft.googleNewsTopics,
                        label = localizedString(topic.labelRes),
                        tag = "GoogleTopic_${topic.name}",
                        onClick = { onToggleGoogleTopic(topic.apiValue) }
                    )
                }
            }
        } else {
            SectionHeader(
                title = localizedString(R.string.news_tagesschau_ressorts_title),
                subtitle = localizedString(R.string.news_tagesschau_ressorts_subtitle)
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TagesschauRessort.entries.forEach { ressort ->
                    ConfigFilterChip(
                        selected = ressort.apiValue in draft.newsRessorts,
                        label = ressort.label,
                        onClick = { onToggleRessort(ressort.apiValue) }
                    )
                }
            }

            HorizontalDivider(color = palette.border)

            SectionHeader(
                title = localizedString(R.string.news_tagesschau_regions_title),
                subtitle = localizedString(R.string.news_tagesschau_regions_subtitle)
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TagesschauRegion.entries.forEach { region ->
                    ConfigFilterChip(
                        selected = region.id in draft.newsRegions,
                        label = region.label,
                        onClick = { onToggleRegion(region.id) }
                    )
                }
            }
        }
    }
}
