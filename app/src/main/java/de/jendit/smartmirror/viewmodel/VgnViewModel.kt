package de.jendit.smartmirror.viewmodel

import android.util.Log
import de.jendit.smartmirror.utils.debugLog
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import de.jendit.smartmirror.data.settings.DirectionFilter
import de.jendit.smartmirror.data.settings.InMemorySettingsRepository
import de.jendit.smartmirror.data.settings.MirrorSettings
import de.jendit.smartmirror.data.settings.SettingsRepository
import de.jendit.smartmirror.data.settings.TransitProvider
import de.jendit.smartmirror.data.vgn.Abfahrt
import de.jendit.smartmirror.data.vgn.TransitousRepository
import de.jendit.smartmirror.data.vgn.VgnRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class VgnDisplayConfig(
    val enabled: Boolean = true,
    val provider: TransitProvider = TransitProvider.VGN,
    val stopId: Int? = 510,
    val transitStopId: String = "",
    val stopName: String = "Hauptbahnhof",
    val selectedLines: Set<String> = setOf("U1"),
    val selectedHeadsigns: Set<String> = emptySet(),
    val directionFilter: DirectionFilter = DirectionFilter.BOTH,
    val direction1Fallback: String = "Fürth Hardhöhe",
    val direction2Fallback: String = "Langwasser Süd",
    val showStopHeader: Boolean = false,
    val refreshMinutes: Int = 1
) {
    val hasValidStop: Boolean
        get() = when (provider) {
            TransitProvider.VGN -> stopId != null
            TransitProvider.TRANSITOUS -> transitStopId.isNotBlank()
        }
}

open class VgnViewModel(
    private val repository: VgnRepository,
    private val settingsRepository: SettingsRepository = InMemorySettingsRepository(
        MirrorSettings(
            isConfigured = true,
            showVgn = true,
            transitProvider = TransitProvider.VGN,
            vgnStopId = 510,
            vgnStopName = "Hauptbahnhof",
            vgnSelectedLines = setOf("U1"),
            vgnDirectionFilter = DirectionFilter.BOTH,
            vgnDirection1Fallback = "Fürth Hardhöhe",
            vgnDirection2Fallback = "Langwasser Süd",
            vgnShowStopHeader = false
        )
    ),
    private val transitousRepository: TransitousRepository = TransitousRepository()
) : ViewModel() {

    private var rawDepartures: List<Abfahrt> = emptyList()

    private val _departures = MutableStateFlow<List<Abfahrt>>(emptyList())
    open val departures: StateFlow<List<Abfahrt>> = _departures.asStateFlow()

    private val _incidents = MutableStateFlow<List<String>>(emptyList())
    open val incidents: StateFlow<List<String>> = _incidents.asStateFlow()

    private val _displayConfig = MutableStateFlow(VgnDisplayConfig())
    open val displayConfig: StateFlow<VgnDisplayConfig> = _displayConfig.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    open val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    open val error: StateFlow<String?> = _error.asStateFlow()

    private val refreshMinutesFlow = MutableStateFlow(1)

    init {
        debugLog("VGN", "VgnViewModel initialized")
        observeSettings()
        startPeriodicUpdates()
    }

    protected open fun observeSettings() {
        viewModelScope.launch {
            settingsRepository.settingsFlow
                .map { settings ->
                    VgnDisplayConfig(
                        enabled = settings.showVgn,
                        provider = settings.transitProvider,
                        stopId = settings.vgnStopId,
                        transitStopId = settings.transitStopId,
                        stopName = settings.activeTransitStopName,
                        selectedLines = settings.activeTransitSelectedLines,
                        selectedHeadsigns = settings.transitSelectedHeadsigns,
                        directionFilter = settings.vgnDirectionFilter,
                        direction1Fallback = settings.vgnDirection1Fallback,
                        direction2Fallback = settings.vgnDirection2Fallback,
                        showStopHeader = settings.vgnShowStopHeader,
                        refreshMinutes = settings.vgnRefreshMinutes.coerceIn(1, 60)
                    )
                }
                .distinctUntilChanged()
                .collect { newConfig ->
                    val previous = _displayConfig.value
                    _displayConfig.value = newConfig
                    refreshMinutesFlow.value = newConfig.refreshMinutes

                    val stopOrProviderChanged = previous.provider != newConfig.provider ||
                        previous.stopId != newConfig.stopId ||
                        previous.transitStopId != newConfig.transitStopId

                    if (!newConfig.enabled || !newConfig.hasValidStop) {
                        if (!newConfig.hasValidStop) {
                            rawDepartures = emptyList()
                            _departures.value = emptyList()
                            _incidents.value = emptyList()
                        }
                    } else if (stopOrProviderChanged || !previous.enabled || rawDepartures.isEmpty()) {
                        if (stopOrProviderChanged) {
                            rawDepartures = emptyList()
                            _departures.value = emptyList()
                            _incidents.value = emptyList()
                        }
                        fetchDepartures()
                    } else if (previous.selectedLines != newConfig.selectedLines) {
                        _departures.value = filterDeparturesByLines(rawDepartures, newConfig.selectedLines)
                    }
                }
        }
    }

    protected open fun startPeriodicUpdates() {
        viewModelScope.launch {
            refreshMinutesFlow.collectLatest { minutes ->
                val delayMs = minutes.coerceAtLeast(1) * 60_000L
                while (isActive) {
                    delay(delayMs)
                    fetchDepartures()
                }
            }
        }
    }

    fun fetchDepartures() {
        val config = _displayConfig.value
        if (!config.enabled || !config.hasValidStop) {
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val data = when (config.provider) {
                    TransitProvider.VGN -> {
                        val vgnId = config.stopId ?: return@launch
                        debugLog("VGN", "Fetching VGN departures for stopId=$vgnId...")
                        repository.getVgnData(stopId = vgnId)
                    }
                    TransitProvider.TRANSITOUS -> {
                        debugLog("VGN", "Fetching Transitous departures for stopId=${config.transitStopId}...")
                        transitousRepository.getDepartures(stopId = config.transitStopId)
                    }
                }
                rawDepartures = data.departures
                _departures.value = filterDeparturesByLines(data.departures, _displayConfig.value.selectedLines)
                _incidents.value = data.incidents
                if (_displayConfig.value.stopName.isBlank() && data.stopName.isNotBlank()) {
                    _displayConfig.value = _displayConfig.value.copy(stopName = data.stopName)
                }
            } catch (e: Exception) {
                Log.e("VGN", "Error fetching transit departures: ${e.message}", e)
                _error.value = e.message ?: "Error fetching departures"
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun filterDeparturesByLines(
        allDepartures: List<Abfahrt>,
        selectedLines: Set<String>
    ): List<Abfahrt> {
        if (selectedLines.isEmpty()) return allDepartures
        val normalized = selectedLines.map { it.trim().lowercase() }.toSet()
        return allDepartures.filter { it.Linienname.trim().lowercase() in normalized }
    }

    class Factory(
        private val repository: VgnRepository,
        private val settingsRepository: SettingsRepository,
        private val transitousRepository: TransitousRepository = TransitousRepository()
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return VgnViewModel(repository, settingsRepository, transitousRepository) as T
        }
    }
}
