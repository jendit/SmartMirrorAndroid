package de.jendit.smartmirror.viewmodel

import de.jendit.smartmirror.data.news.NewsItem
import de.jendit.smartmirror.data.news.NewsRepository
import de.jendit.smartmirror.data.news.mergeAndDeduplicateNews
import de.jendit.smartmirror.data.settings.InMemorySettingsRepository
import de.jendit.smartmirror.data.settings.MirrorSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class NewsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `refreshNews updates state and retains previous news on network failure`() = runTest(testDispatcher) {
        val initialNews = listOf(
            NewsItem("Titel 1", "Erster Satz 1", "2026-10-24T08:00:00Z", "https://example.com/1")
        )
        var shouldFail = false

        val fakeRepository = object : NewsRepository() {
            override suspend fun getNews(
                regions: Set<Int>,
                ressorts: Set<String>
            ): List<NewsItem> {
                if (shouldFail) throw IOException("Connection reset")
                return initialNews
            }
        }

        val viewModel = object : NewsViewModel(fakeRepository) {
            override fun startPeriodicUpdates() {}
        }
        runCurrent()

        assertEquals(initialNews, viewModel.news.value)

        // When network fails, cached news must remain visible on the mirror
        shouldFail = true
        viewModel.forceUpdate()
        runCurrent()

        assertEquals(initialNews, viewModel.news.value)
    }

    @Test
    fun `forceUpdate refreshes news even within the one hour window`() = runTest(testDispatcher) {
        var fetchCounter = 0
        val fakeRepository = object : NewsRepository() {
            override suspend fun getNews(
                regions: Set<Int>,
                ressorts: Set<String>
            ): List<NewsItem> {
                fetchCounter++
                return listOf(
                    NewsItem("News #$fetchCounter", "Inhalt", "2026-10-24T08:00:00Z", "https://example.com")
                )
            }
        }

        val viewModel = object : NewsViewModel(fakeRepository) {
            override fun startPeriodicUpdates() {}
        }
        runCurrent()
        assertEquals(1, fetchCounter)
        assertEquals("News #1", viewModel.news.value.first().title)

        // Non-forced refresh within 1h is skipped
        viewModel.refreshNews(force = false)
        runCurrent()
        assertEquals(1, fetchCounter)

        // Forced refresh updates immediately
        viewModel.forceUpdate()
        runCurrent()
        assertEquals(2, fetchCounter)
        assertEquals("News #2", viewModel.news.value.first().title)
    }

    @Test
    fun `changing regions or ressorts in SettingsRepository immediately reloads news`() = runTest(testDispatcher) {
        val recordedCalls = mutableListOf<Pair<Set<Int>, Set<String>>>()
        val fakeRepository = object : NewsRepository() {
            override suspend fun getNews(
                regions: Set<Int>,
                ressorts: Set<String>
            ): List<NewsItem> {
                recordedCalls.add(regions to ressorts)
                return listOf(NewsItem("Region $regions", "Satz", "2026-10-24T10:00:00Z", "https://example.com/$regions"))
            }
        }

        val settingsRepo = InMemorySettingsRepository(
            MirrorSettings(isConfigured = true, showNews = true, newsRegions = emptySet(), newsRessorts = setOf("inland"))
        )

        val viewModel = object : NewsViewModel(fakeRepository, settingsRepo) {
            override fun startPeriodicUpdates() {}
        }
        runCurrent()
        assertEquals(listOf(emptySet<Int>() to setOf("inland")), recordedCalls)

        settingsRepo.updateSettings(
            settingsRepo.state.value.copy(newsRegions = setOf(2, 3), newsRessorts = setOf("wirtschaft"))
        )
        runCurrent()
        assertEquals(2, recordedCalls.size)
        assertEquals(setOf(2, 3) to setOf("wirtschaft"), recordedCalls.last())
    }

    @Test
    fun `mergeAndDeduplicateNews removes duplicates by shareURL and sorts newest first`() {
        val older = NewsItem("Älter", "Satz", "2026-10-24T08:00:00+02:00", "https://tagesschau.de/1")
        val duplicateOlder = NewsItem("Älter Duplikat", "Satz", "2026-10-24T08:00:00+02:00", "https://tagesschau.de/1")
        val newer = NewsItem("Neuer", "Satz", "2026-10-24T11:30:00+02:00", "https://tagesschau.de/2")

        val merged = mergeAndDeduplicateNews(listOf(listOf(older), listOf(duplicateOlder, newer)))
        assertEquals(listOf(newer, older), merged)
    }
}
