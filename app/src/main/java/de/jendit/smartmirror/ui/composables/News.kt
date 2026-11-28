package de.jendit.smartmirror.ui.composables

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.jendit.smartmirror.R
import de.jendit.smartmirror.data.news.NewsItem
import de.jendit.smartmirror.data.news.NewsRepository
import de.jendit.smartmirror.data.settings.NewsSourceMode
import de.jendit.smartmirror.ui.theme.SmartMirrorTheme
import de.jendit.smartmirror.utils.localizedString
import de.jendit.smartmirror.viewmodel.NewsViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow

@Composable
fun News(viewModel: NewsViewModel, modifier: Modifier = Modifier) {
    val newsItems by viewModel.news.collectAsState()

    val displayStyle = LocalWidgetDisplayStyle.current
    val scale = displayStyle.scaleFactor
    val horizAlign = displayStyle.horizontalAlignment(defaultAlignment = Alignment.Start)
    val textAlign = displayStyle.textAlign(defaultTextAlign = TextAlign.Start)
    val visibleCount = displayStyle.newsVisibleCount.coerceIn(1, 5)
    val rotationSeconds = displayStyle.newsRotationSeconds
    val enableAnimations = displayStyle.enableAnimations

    val itemHeight = if (displayStyle.newsSource == NewsSourceMode.GOOGLE_NEWS_RSS) {
        (66f * scale).dp
    } else {
        (60f * scale).dp
    }
    val listHeight = itemHeight * visibleCount

    Column(
        modifier = modifier,
        horizontalAlignment = horizAlign
    ) {
        Text(
            text = localizedString(R.string.news_header),
            textAlign = textAlign,
            style = TextStyle(
                fontSize = (24f * scale).sp,
                color = MaterialTheme.colorScheme.onBackground
            ),
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        Spacer(modifier = Modifier.height((8f * scale).dp))
        if (newsItems.isEmpty()) {
            Text(
                text = localizedString(R.string.news_no_data),
                textAlign = textAlign,
                style = TextStyle(
                    fontSize = (16f * scale).sp,
                    color = MaterialTheme.colorScheme.onBackground
                ),
                modifier = Modifier.padding(16.dp)
            )
        } else {
            val listState = rememberLazyListState()

            LaunchedEffect(newsItems, rotationSeconds, enableAnimations) {
                if (newsItems.size > 1 && rotationSeconds > 0) {
                    val delayMs = rotationSeconds * 1_000L
                    while (true) {
                        delay(delayMs)
                        val nextIndex = listState.firstVisibleItemIndex + 1
                        if (nextIndex < Int.MAX_VALUE) {
                            if (enableAnimations) {
                                listState.animateScrollToItem(nextIndex)
                            } else {
                                listState.scrollToItem(nextIndex)
                            }
                        } else {
                            listState.scrollToItem(0)
                        }
                    }
                }
            }

            LazyColumn(
                state = listState,
                userScrollEnabled = false,
                modifier = Modifier
                    .height(listHeight)
                    .fillMaxWidth()
            ) {
                items(
                    count = Int.MAX_VALUE,
                    key = { index -> index }
                ) { index ->
                    val actualIndex = index % newsItems.size
                    NewsItem(
                        newsItem = newsItems[actualIndex],
                        modifier = Modifier.height(itemHeight)
                    )
                }
            }
        }
    }
}

class MockNewsViewModel : NewsViewModel(MockNewsRepository()) {
    override val news = MutableStateFlow(
        listOf(
            NewsItem("Breaking News 1", "This is the first sentence of breaking news 1.", "2023-05-20T10:00:00Z", "https://example.com/news1"),
            NewsItem("Technology Update", "A new breakthrough in AI has been announced.", "2023-05-20T11:00:00Z", "https://example.com/news2"),
            NewsItem("Sports Results", "The local team won the championship last night. he local team won the championship last night. he local team won the championship last night. he local team won the championship last night.", "2023-05-20T12:00:00Z", "https://example.com/news3"),
            NewsItem("Weather Forecast", "Expect sunny skies and warm temperatures tomorrow.", "2023-05-20T13:00:00Z", "https://example.com/news4"),
            NewsItem("Business Report", "Stock markets show positive trends this week. Stock markets show positive trends this week. Stock markets show positive trends this week.", "2023-05-20T14:00:00Z", "https://example.com/news5")
        )
    )
    override fun observeSettings() {}
    override fun startPeriodicUpdates() {}
}

class MockNewsRepository : NewsRepository() {
    override suspend fun getNews(
        regions: Set<Int>,
        ressorts: Set<String>
    ): List<NewsItem> {
        return emptyList()
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true, backgroundColor = 0xFF000000)
@Composable
fun NewsPreview() {
    SmartMirrorTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            News(viewModel = MockNewsViewModel(), modifier = Modifier.fillMaxWidth())
        }
    }
}
