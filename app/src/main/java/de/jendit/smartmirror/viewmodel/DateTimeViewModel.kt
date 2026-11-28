package de.jendit.smartmirror.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import de.jendit.smartmirror.data.settings.AppLanguage
import de.jendit.smartmirror.data.settings.SettingsRepository
import de.jendit.smartmirror.data.settings.TimeFormatMode
import de.jendit.smartmirror.data.time.SystemTimeProvider
import de.jendit.smartmirror.data.time.TimeProvider
import de.jendit.smartmirror.utils.formatDateForLocale
import de.jendit.smartmirror.utils.formatTimeForSettings
import de.jendit.smartmirror.utils.resolveLocale
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private data class DateTimeConfig(
    val uiRefreshSeconds: Int = 15,
    val appLanguage: AppLanguage = AppLanguage.AUTO,
    val timeFormatMode: TimeFormatMode = TimeFormatMode.AUTO
)

open class DateTimeViewModel(
    private val timeProvider: TimeProvider,
    private val settingsRepository: SettingsRepository? = null
) : ViewModel() {

    private val _currentTime = MutableStateFlow("")
    val currentTime: StateFlow<String> = _currentTime.asStateFlow()

    private val _currentDay = MutableStateFlow("")
    val currentDay: StateFlow<String> = _currentDay.asStateFlow()

    private val _currentDate = MutableStateFlow("")
    val currentDate: StateFlow<String> = _currentDate.asStateFlow()

    private val _uiTickMillis = MutableStateFlow(currentEpochMillis())
    val uiTickMillis: StateFlow<Long> = _uiTickMillis.asStateFlow()

    private val uiRefreshSecondsFlow = MutableStateFlow(15)
    private var currentConfig = DateTimeConfig()

    init {
        observeRefreshSettings()
        startDateTimeUpdates()
    }

    protected open fun observeRefreshSettings() {
        val repo = settingsRepository ?: return
        viewModelScope.launch {
            repo.settingsFlow
                .map { settings ->
                    DateTimeConfig(
                        uiRefreshSeconds = settings.uiRefreshSeconds.coerceIn(5, 3600),
                        appLanguage = settings.appLanguage,
                        timeFormatMode = settings.timeFormatMode
                    )
                }
                .distinctUntilChanged()
                .collect { config ->
                    currentConfig = config
                    uiRefreshSecondsFlow.value = config.uiRefreshSeconds
                    updateDateTime()
                }
        }
    }

    protected open fun startDateTimeUpdates() {
        viewModelScope.launch {
            uiRefreshSecondsFlow.collectLatest { refreshSeconds ->
                updateDateTime()
                if (refreshSeconds < 60) {
                    var elapsedSeconds = 0
                    while (isActive) {
                        delay(1_000L)
                        elapsedSeconds++
                        updateClockFieldsOnly()
                        if (elapsedSeconds >= refreshSeconds) {
                            elapsedSeconds = 0
                            _uiTickMillis.value = currentEpochMillis()
                        }
                    }
                } else {
                    val delayMs = refreshSeconds * 1_000L
                    while (isActive) {
                        delay(delayMs)
                        updateDateTime()
                    }
                }
            }
        }
    }

    private fun updateClockFieldsOnly() {
        val config = currentConfig
        val useLegacyFormatted = config.appLanguage == AppLanguage.AUTO &&
            config.timeFormatMode == TimeFormatMode.AUTO &&
            timeProvider !is SystemTimeProvider

        if (useLegacyFormatted) {
            _currentTime.value = timeProvider.getCurrentDateTimeFormatted("HH:mm")
            _currentDay.value = timeProvider.getCurrentDateTimeFormatted("EEEE")
            _currentDate.value = timeProvider.getCurrentDateTimeFormatted("dd. MMMM yyyy")
        } else {
            val now = timeProvider.getCurrentDateTime()
            val locale = config.appLanguage.resolveLocale()
            _currentTime.value = formatTimeForSettings(now, config.timeFormatMode, locale)
            _currentDay.value = now.format(DateTimeFormatter.ofPattern("EEEE", locale))
            _currentDate.value = formatDateForLocale(now.toLocalDate(), locale)
        }
    }

    fun updateDateTime() {
        updateClockFieldsOnly()
        _uiTickMillis.value = currentEpochMillis()
    }

    private fun currentEpochMillis(): Long {
        return runCatching {
            timeProvider.getCurrentDateTime()
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        }.getOrElse { System.currentTimeMillis() }
    }
}
