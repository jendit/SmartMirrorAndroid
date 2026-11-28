package de.jendit.smartmirror.viewmodel

import android.util.Log
import de.jendit.smartmirror.utils.debugLog
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.jendit.smartmirror.data.news.NewsItem
import de.jendit.smartmirror.data.news.NewsRepository
import de.jendit.smartmirror.data.settings.GoogleNewsEdition
import de.jendit.smartmirror.data.settings.GoogleNewsTopic
import de.jendit.smartmirror.data.settings.InMemorySettingsRepository
import de.jendit.smartmirror.data.settings.MirrorSettings
import de.jendit.smartmirror.data.settings.NewsSourceMode
import de.jendit.smartmirror.data.settings.SettingsRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.Instant

private data class NewsConfigKey(
    val enabled: Boolean,
    val source: NewsSourceMode = NewsSourceMode.TAGESSCHAU,
    val regions: Set<Int> = emptySet(),
    val ressorts: Set<String> = setOf("inland"),
    val googleEdition: GoogleNewsEdition = GoogleNewsEdition.DE_DE,
    val googleTopics: Set<String> = setOf(GoogleNewsTopic.TOP.apiValue),
    val refreshMinutes: Int = 60
)

open class NewsViewModel(
    private val repository: NewsRepository,
    private val settingsRepository: SettingsRepository = InMemorySettingsRepository(
        MirrorSettings(
            isConfigured = true,
            showNews = true,
            newsSource = NewsSourceMode.TAGESSCHAU,
            newsRegions = emptySet(),
            newsRessorts = setOf("inland")
        )
    )
) : ViewModel() {
    private val _news = MutableStateFlow<List<NewsItem>>(emptyList())
    open val news: StateFlow<List<NewsItem>> = _news.asStateFlow()

    private var currentConfig = NewsConfigKey(
        enabled = true,
        source = NewsSourceMode.TAGESSCHAU,
        regions = emptySet(),
        ressorts = setOf("inland"),
        refreshMinutes = 60
    )
    private val refreshMinutesFlow = MutableStateFlow(60)
    private var lastUpdateTime: Instant = Instant.EPOCH

    init {
        debugLog("News", "NewsViewModel initialized")
        observeSettings()
        startPeriodicUpdates()
    }

    protected open fun observeSettings() {
        viewModelScope.launch {
            settingsRepository.settingsFlow
                .map { settings ->
                    NewsConfigKey(
                        enabled = settings.showNews,
                        source = settings.newsSource,
                        regions = settings.newsRegions,
                        ressorts = settings.newsRessorts,
                        googleEdition = settings.googleNewsEdition,
                        googleTopics = settings.googleNewsTopics,
                        refreshMinutes = settings.newsRefreshMinutes.coerceIn(15, 360)
                    )
                }
                .distinctUntilChanged()
                .collect { config ->
                    val previous = currentConfig
                    currentConfig = config
                    refreshMinutesFlow.value = config.refreshMinutes

                    val sourceChanged = previous.enabled != config.enabled ||
                        previous.source != config.source ||
                        previous.regions != config.regions ||
                        previous.ressorts != config.ressorts ||
                        previous.googleEdition != config.googleEdition ||
                        previous.googleTopics != config.googleTopics

                    if (config.enabled && (sourceChanged || lastUpdateTime == Instant.EPOCH)) {
                        refreshNews(force = true)
                    } else if (config.enabled && previous.refreshMinutes != config.refreshMinutes && shouldUpdate()) {
                        refreshNews(force = false)
                    }
                }
        }
    }

    protected open fun startPeriodicUpdates() {
        viewModelScope.launch {
            refreshMinutesFlow.collectLatest { minutes ->
                val checkDelayMs = minOf(15, minutes.coerceAtLeast(15)) * 60_000L
                while (isActive) {
                    delay(checkDelayMs)
                    refreshNews(force = false)
                }
            }
        }
    }

    fun refreshNews(force: Boolean = false) {
        val config = currentConfig
        if (!config.enabled) {
            return
        }
        viewModelScope.launch {
            if (force || shouldUpdate()) {
                try {
                    val latestNews = when (config.source) {
                        NewsSourceMode.TAGESSCHAU -> {
                            debugLog("News", "Fetching Tagesschau news for regions=${config.regions}, ressorts=${config.ressorts}...")
                            repository.getNews(
                                regions = config.regions,
                                ressorts = config.ressorts
                            )
                        }
                        NewsSourceMode.GOOGLE_NEWS_RSS -> {
                            debugLog("News", "Fetching Google News RSS for edition=${config.googleEdition}, topics=${config.googleTopics}...")
                            repository.getGoogleNews(
                                edition = config.googleEdition,
                                topics = config.googleTopics
                            )
                        }
                    }
                    if (latestNews.isNotEmpty()) {
                        _news.value = latestNews
                        lastUpdateTime = Instant.now()
                    }
                } catch (e: Exception) {
                    Log.e("News", "Error fetching news: ${e.message}", e)
                    // Keep last valid data on network errors
                }
            } else {
                debugLog("News", "News data is up to date, skipping fetch")
            }
        }
    }

    private fun shouldUpdate(): Boolean {
        val now = Instant.now()
        val maxAgeSeconds = currentConfig.refreshMinutes.coerceAtLeast(15) * 60L
        return lastUpdateTime == Instant.EPOCH ||
            now.minusSeconds(maxAgeSeconds) > lastUpdateTime
    }

    fun forceUpdate() {
        refreshNews(force = true)
    }
}
