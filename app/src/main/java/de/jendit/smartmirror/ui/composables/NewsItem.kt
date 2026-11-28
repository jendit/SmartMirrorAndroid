package de.jendit.smartmirror.ui.composables

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.jendit.smartmirror.data.news.NewsItem
import de.jendit.smartmirror.data.settings.NewsSourceMode
import de.jendit.smartmirror.ui.theme.LocalMirrorVisuals
import de.jendit.smartmirror.ui.theme.SmartMirrorTheme

@Composable
fun NewsItem(newsItem: NewsItem, modifier: Modifier = Modifier) {
    val displayStyle = LocalWidgetDisplayStyle.current
    val visuals = LocalMirrorVisuals.current
    val scale = displayStyle.scaleFactor
    val horizAlign = displayStyle.horizontalAlignment(defaultAlignment = Alignment.Start)
    val textAlign = displayStyle.textAlign(defaultTextAlign = TextAlign.Start)
    val isGoogleNews = displayStyle.newsSource == NewsSourceMode.GOOGLE_NEWS_RSS

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 8.dp, end = 8.dp),
        horizontalAlignment = horizAlign
    ) {
        if (isGoogleNews) {
            Text(
                text = newsItem.title,
                textAlign = textAlign,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontSize = (15f * scale).sp,
                    lineHeight = (19f * scale).sp,
                    fontWeight = FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onBackground
                ),
                modifier = Modifier.fillMaxWidth()
            )
            if (newsItem.firstSentence.isNotBlank()) {
                Spacer(modifier = Modifier.height((2f * scale).dp))
                Text(
                    text = newsItem.firstSentence,
                    textAlign = textAlign,
                    style = TextStyle(
                        fontSize = (12f * scale).sp,
                        lineHeight = (15f * scale).sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(
                            alpha = visuals.effectiveAlpha(0.75f)
                        )
                    ),
                    minLines = 1,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            Text(
                text = newsItem.title,
                textAlign = textAlign,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontSize = (16f * scale).sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = newsItem.firstSentence,
                textAlign = textAlign,
                style = TextStyle(
                    fontSize = (12f * scale).sp,
                    lineHeight = (16f * scale).sp,
                    color = MaterialTheme.colorScheme.onBackground
                ),
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun NewsItemPreview() {
    SmartMirrorTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            NewsItem(
                newsItem = NewsItem(
                    title = "Sample News Title",
                    firstSentence = "This is the first sentence of the sample news item.",
                    date = "2025-02-09T12:04:34.983+01:00",
                    shareURL = "https://example.com"
                )
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun NewsItemPreviewWithTwoLinesOfText() {
    SmartMirrorTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            NewsItem(
                newsItem = NewsItem(
                    title = "Sample News Title",
                    firstSentence = "This is the first sentence of the sample news item, but this one is a lot longer, so it will be displayed in two lines.",
                    date = "2025-02-09T12:04:34.983+01:00",
                    shareURL = "https://example.com"
                )
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun GoogleNewsItemPreview() {
    SmartMirrorTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            CompositionLocalProvider(
                LocalWidgetDisplayStyle provides WidgetDisplayStyle(newsSource = NewsSourceMode.GOOGLE_NEWS_RSS)
            ) {
                NewsItem(
                    newsItem = NewsItem(
                        title = "Bowen Yang Crashes 'SNL' Cold Open as Jensen Huang with John Mulaney",
                        firstSentence = "Variety · 15.11. 05:51",
                        date = "2025-11-15T05:51:00Z",
                        shareURL = "https://example.com"
                    )
                )
            }
        }
    }
}
