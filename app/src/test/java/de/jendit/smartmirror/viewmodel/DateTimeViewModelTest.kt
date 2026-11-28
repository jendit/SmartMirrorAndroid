package de.jendit.smartmirror.viewmodel

import de.jendit.smartmirror.data.settings.InMemorySettingsRepository
import de.jendit.smartmirror.data.settings.MirrorSettings
import de.jendit.smartmirror.data.time.TimeProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import androidx.lifecycle.viewModelScope
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
class DateTimeViewModelTest {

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
    fun `initial state and periodic updates emit formatted date and time`() = runTest(testDispatcher) {
        var currentDateTime = LocalDateTime.of(2026, 10, 24, 8, 30, 0)
        val fakeTimeProvider = object : TimeProvider {
            override fun getCurrentDateTime(): LocalDateTime = currentDateTime
            override fun getCurrentDateTimeFormatted(pattern: String): String {
                return currentDateTime.format(DateTimeFormatter.ofPattern(pattern, Locale.GERMAN))
            }
        }

        val viewModel = object : DateTimeViewModel(fakeTimeProvider) {
            override fun startDateTimeUpdates() {
                updateDateTime()
            }
        }
        runCurrent()

        assertEquals("08:30", viewModel.currentTime.value)
        assertEquals("Samstag", viewModel.currentDay.value)
        assertEquals("24. Oktober 2026", viewModel.currentDate.value)

        // Advance time by 1 minute and trigger update
        currentDateTime = LocalDateTime.of(2026, 10, 24, 8, 31, 0)
        viewModel.updateDateTime()

        assertEquals("08:31", viewModel.currentTime.value)
    }

    @Test
    fun `eInk slow refresh interval only updates DateTime after configured uiRefreshSeconds`() = runTest(testDispatcher) {
        var currentDateTime = LocalDateTime.of(2026, 11, 7, 12, 0, 0)
        val fakeTimeProvider = object : TimeProvider {
            override fun getCurrentDateTime(): LocalDateTime = currentDateTime
            override fun getCurrentDateTimeFormatted(pattern: String): String {
                return currentDateTime.format(DateTimeFormatter.ofPattern(pattern, Locale.GERMAN))
            }
        }

        val settingsRepo = InMemorySettingsRepository(
            MirrorSettings(isConfigured = true, uiRefreshSeconds = 300) // 5 minutes
        )

        val viewModel = DateTimeViewModel(fakeTimeProvider, settingsRepo)
        runCurrent()
        assertEquals("12:00", viewModel.currentTime.value)

        // 2 minutes later: E-Ink clock must NOT wake up or redraw yet
        currentDateTime = LocalDateTime.of(2026, 11, 7, 12, 2, 0)
        advanceTimeBy(120_000L)
        runCurrent()
        assertEquals("12:00", viewModel.currentTime.value)

        // At 5 minutes (300s total): clock updates cleanly
        currentDateTime = LocalDateTime.of(2026, 11, 7, 12, 5, 0)
        advanceTimeBy(180_000L)
        runCurrent()
        assertEquals("12:05", viewModel.currentTime.value)

        viewModel.viewModelScope.coroutineContext.cancelChildren()
    }
}
