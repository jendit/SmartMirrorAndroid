package de.jendit.smartmirror.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import de.jendit.smartmirror.R
import de.jendit.smartmirror.data.settings.DirectionFilter
import de.jendit.smartmirror.data.settings.MirrorModuleId
import de.jendit.smartmirror.data.settings.MirrorSettings
import de.jendit.smartmirror.data.settings.RefreshProfile
import de.jendit.smartmirror.data.settings.SettingsRepository
import de.jendit.smartmirror.data.settings.TransitProvider
import de.jendit.smartmirror.data.settings.WidgetSizeScale
import de.jendit.smartmirror.data.settings.WidgetZone
import de.jendit.smartmirror.data.vgn.Abfahrt
import de.jendit.smartmirror.data.vgn.TransitousRepository
import de.jendit.smartmirror.data.vgn.TransitousStop
import de.jendit.smartmirror.data.vgn.VgnRepository
import de.jendit.smartmirror.data.vgn.VgnStop
import de.jendit.smartmirror.data.weather.GeocodingItem
import de.jendit.smartmirror.data.weather.WeatherRepository
import de.jendit.smartmirror.utils.resolveLocale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class VgnLineOption(
    val lineName: String,
    val product: String
)

data class LocalizedMessage(
    @StringRes val resId: Int,
    val args: List<Any> = emptyList()
)

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val weatherRepository: WeatherRepository,
    private val vgnRepository: VgnRepository,
    private val transitousRepository: TransitousRepository = TransitousRepository()
) : ViewModel() {

    private val _isLoaded = MutableStateFlow(false)
    val isLoaded: StateFlow<Boolean> = _isLoaded.asStateFlow()

    private val _savedSettings = MutableStateFlow(MirrorSettings())
    val savedSettings: StateFlow<MirrorSettings> = _savedSettings.asStateFlow()

    private val _isDialogOpen = MutableStateFlow(false)
    val isDialogOpen: StateFlow<Boolean> = _isDialogOpen.asStateFlow()

    private val _draftSettings = MutableStateFlow(MirrorSettings())
    val draftSettings: StateFlow<MirrorSettings> = _draftSettings.asStateFlow()

    // Weather location search state
    private val _weatherSearchQuery = MutableStateFlow("")
    val weatherSearchQuery: StateFlow<String> = _weatherSearchQuery.asStateFlow()

    private val _weatherSearchResults = MutableStateFlow<List<GeocodingItem>>(emptyList())
    val weatherSearchResults: StateFlow<List<GeocodingItem>> = _weatherSearchResults.asStateFlow()

    private val _isSearchingWeather = MutableStateFlow(false)
    val isSearchingWeather: StateFlow<Boolean> = _isSearchingWeather.asStateFlow()

    private val _weatherSearchError = MutableStateFlow<LocalizedMessage?>(null)
    val weatherSearchError: StateFlow<LocalizedMessage?> = _weatherSearchError.asStateFlow()

    // Public transit stop & line discovery state (VGN + Transitous)
    private val _vgnSearchQuery = MutableStateFlow("")
    val vgnSearchQuery: StateFlow<String> = _vgnSearchQuery.asStateFlow()

    private val _vgnStopResults = MutableStateFlow<List<VgnStop>>(emptyList())
    val vgnStopResults: StateFlow<List<VgnStop>> = _vgnStopResults.asStateFlow()

    private val _transitousStopResults = MutableStateFlow<List<TransitousStop>>(emptyList())
    val transitousStopResults: StateFlow<List<TransitousStop>> = _transitousStopResults.asStateFlow()

    private val _isSearchingVgnStops = MutableStateFlow(false)
    val isSearchingVgnStops: StateFlow<Boolean> = _isSearchingVgnStops.asStateFlow()

    private val _vgnSearchError = MutableStateFlow<LocalizedMessage?>(null)
    val vgnSearchError: StateFlow<LocalizedMessage?> = _vgnSearchError.asStateFlow()

    private val _availableLinesAtStop = MutableStateFlow<List<VgnLineOption>>(emptyList())
    val availableLinesAtStop: StateFlow<List<VgnLineOption>> = _availableLinesAtStop.asStateFlow()

    private val _availableHeadsignsAtStop = MutableStateFlow<List<String>>(emptyList())
    val availableHeadsignsAtStop: StateFlow<List<String>> = _availableHeadsignsAtStop.asStateFlow()

    private val _isLoadingStopDetails = MutableStateFlow(false)
    val isLoadingStopDetails: StateFlow<Boolean> = _isLoadingStopDetails.asStateFlow()

    private var cachedStopDepartures: List<Abfahrt> = emptyList()
    private var initialAutoOpenHandled = false

    init {
        viewModelScope.launch {
            settingsRepository.settingsFlow.collect { loaded ->
                _savedSettings.value = loaded
                if (!_isLoaded.value) {
                    _isLoaded.value = true
                    if (!loaded.isConfigured && !initialAutoOpenHandled) {
                        initialAutoOpenHandled = true
                        openDialog(fromSettings = loaded)
                    }
                }
            }
        }
    }

    fun openDialog(fromSettings: MirrorSettings = _savedSettings.value) {
        _draftSettings.value = fromSettings
        _weatherSearchQuery.value = fromSettings.weatherCityName
        _weatherSearchResults.value = emptyList()
        _weatherSearchError.value = null

        _vgnSearchQuery.value = fromSettings.activeTransitStopName
        _vgnStopResults.value = emptyList()
        _transitousStopResults.value = emptyList()
        _vgnSearchError.value = null

        _isDialogOpen.value = true
        loadActiveStopDetails(fromSettings, updateDirectionFallbacks = false)
    }

    private fun loadActiveStopDetails(settings: MirrorSettings, updateDirectionFallbacks: Boolean) {
        when (settings.transitProvider) {
            TransitProvider.VGN -> {
                val existingStopId = settings.vgnStopId
                if (existingStopId != null) {
                    loadVgnStopDetails(existingStopId, updateDirectionFallbacks = updateDirectionFallbacks)
                } else {
                    clearStopDetailsCache()
                }
            }
            TransitProvider.TRANSITOUS -> {
                if (settings.transitStopId.isNotBlank()) {
                    loadTransitousStopDetails(settings.transitStopId)
                } else {
                    clearStopDetailsCache()
                }
            }
        }
    }

    private fun clearStopDetailsCache() {
        _availableLinesAtStop.value = emptyList()
        _availableHeadsignsAtStop.value = emptyList()
        cachedStopDepartures = emptyList()
    }

    fun updateDraft(transform: (MirrorSettings) -> MirrorSettings) {
        _draftSettings.value = transform(_draftSettings.value)
    }

    fun selectTransitProvider(provider: TransitProvider) {
        if (_draftSettings.value.transitProvider == provider) return
        val updated = _draftSettings.value.copy(transitProvider = provider)
        _draftSettings.value = updated
        _vgnSearchQuery.value = updated.activeTransitStopName
        _vgnStopResults.value = emptyList()
        _transitousStopResults.value = emptyList()
        _vgnSearchError.value = null
        loadActiveStopDetails(updated, updateDirectionFallbacks = false)
    }

    // Layout, Scaling & Refresh Helpers
    fun setModuleZone(module: MirrorModuleId, targetZone: WidgetZone) {
        val current = _draftSettings.value
        if (current.zoneFor(module) == targetZone) return

        val zones = MirrorModuleId.entries.associateWith { id ->
            if (id == module) targetZone else current.zoneFor(id)
        }
        val orders = MirrorModuleId.entries.associateWith { id ->
            if (id == module) Int.MAX_VALUE else current.orderFor(id)
        }.toMutableMap()

        WidgetZone.entries.forEach { zone ->
            val inZone = MirrorModuleId.entries
                .filter { zones[it] == zone }
                .sortedWith(compareBy<MirrorModuleId> { orders[it] ?: 0 }.thenBy { it.ordinal })
            inZone.forEachIndexed { index, id ->
                orders[id] = index
            }
        }

        _draftSettings.value = current.copy(
            weatherZone = zones.getValue(MirrorModuleId.WEATHER),
            weatherOrder = orders.getValue(MirrorModuleId.WEATHER),
            clockZone = zones.getValue(MirrorModuleId.CLOCK),
            clockOrder = orders.getValue(MirrorModuleId.CLOCK),
            vgnZone = zones.getValue(MirrorModuleId.VGN),
            vgnOrder = orders.getValue(MirrorModuleId.VGN),
            newsZone = zones.getValue(MirrorModuleId.NEWS),
            newsOrder = orders.getValue(MirrorModuleId.NEWS)
        )
    }

    fun moveModuleOrderInZone(module: MirrorModuleId, delta: Int) {
        val current = _draftSettings.value
        val zone = current.zoneFor(module)
        val siblings = MirrorModuleId.entries
            .filter { current.zoneFor(it) == zone }
            .sortedWith(compareBy<MirrorModuleId> { current.orderFor(it) }.thenBy { it.ordinal })
            .toMutableList()

        val index = siblings.indexOf(module)
        val targetIndex = (index + delta).coerceIn(0, siblings.lastIndex)
        if (index == -1 || index == targetIndex) return

        siblings.removeAt(index)
        siblings.add(targetIndex, module)

        val orders = MirrorModuleId.entries.associateWith { current.orderFor(it) }.toMutableMap()
        siblings.forEachIndexed { idx, id ->
            orders[id] = idx
        }

        _draftSettings.value = current.copy(
            weatherOrder = orders.getValue(MirrorModuleId.WEATHER),
            clockOrder = orders.getValue(MirrorModuleId.CLOCK),
            vgnOrder = orders.getValue(MirrorModuleId.VGN),
            newsOrder = orders.getValue(MirrorModuleId.NEWS)
        )
    }

    fun setModuleSizeScale(module: MirrorModuleId, scale: WidgetSizeScale) {
        _draftSettings.value = when (module) {
            MirrorModuleId.WEATHER -> _draftSettings.value.copy(weatherSizeScale = scale)
            MirrorModuleId.CLOCK -> _draftSettings.value.copy(clockSizeScale = scale)
            MirrorModuleId.VGN -> _draftSettings.value.copy(vgnSizeScale = scale)
            MirrorModuleId.NEWS -> _draftSettings.value.copy(newsSizeScale = scale)
        }
    }

    fun setGlobalFontScale(scale: Float) {
        val stepped = ((scale * 20f).roundToInt() / 20f)
            .coerceIn(MirrorSettings.MIN_FONT_SCALE, MirrorSettings.MAX_FONT_SCALE)
        _draftSettings.value = _draftSettings.value.copy(globalFontScale = stepped)
    }

    fun adjustGlobalFontScale(delta: Float) {
        setGlobalFontScale(_draftSettings.value.normalizedGlobalFontScale + delta)
    }

    fun selectRefreshProfile(profile: RefreshProfile) {
        _draftSettings.value = _draftSettings.value.applyRefreshProfile(profile)
    }

    fun updateRefreshParameter(transform: (MirrorSettings) -> MirrorSettings) {
        _draftSettings.value = transform(_draftSettings.value).withAutoResolvedRefreshProfile()
    }

    fun resetLayoutToDefaults() {
        _draftSettings.value = _draftSettings.value.resetWidgetLayout()
    }

    // Weather search actions (Open-Meteo, no API key required)
    fun onWeatherSearchQueryChange(query: String) {
        _weatherSearchQuery.value = query
        _weatherSearchError.value = null
    }

    fun searchWeatherLocations() {
        val query = _weatherSearchQuery.value.trim()
        if (query.isEmpty()) {
            _weatherSearchError.value = LocalizedMessage(R.string.weather_error_empty_query)
            return
        }
        val language = _draftSettings.value.appLanguage.resolveLocale().language.ifBlank { "en" }

        viewModelScope.launch {
            _isSearchingWeather.value = true
            _weatherSearchError.value = null
            try {
                val results = weatherRepository.searchLocations(query = query, language = language)
                _weatherSearchResults.value = results
                if (results.isEmpty()) {
                    _weatherSearchError.value = LocalizedMessage(R.string.weather_error_no_results, listOf(query))
                }
            } catch (_: Exception) {
                _weatherSearchError.value = LocalizedMessage(R.string.weather_error_failed)
                _weatherSearchResults.value = emptyList()
            } finally {
                _isSearchingWeather.value = false
            }
        }
    }

    fun selectWeatherLocation(item: GeocodingItem) {
        val label = item.displayLabel
        _draftSettings.value = _draftSettings.value.copy(
            weatherCityName = label,
            weatherLat = item.lat,
            weatherLon = item.lon,
            showWeather = true
        )
        _weatherSearchQuery.value = label
        _weatherSearchResults.value = emptyList()
        _weatherSearchError.value = null
    }

    // Transit search & selection actions (VGN + Transitous)
    fun onVgnSearchQueryChange(query: String) {
        _vgnSearchQuery.value = query
        _vgnSearchError.value = null
    }

    fun searchVgnStops() {
        val query = _vgnSearchQuery.value.trim()
        if (query.isEmpty()) {
            _vgnSearchError.value = LocalizedMessage(R.string.transit_error_empty_query)
            return
        }

        val provider = _draftSettings.value.transitProvider
        viewModelScope.launch {
            _isSearchingVgnStops.value = true
            _vgnSearchError.value = null
            try {
                when (provider) {
                    TransitProvider.VGN -> {
                        val stops = vgnRepository.searchStops(query)
                        _vgnStopResults.value = stops
                        _transitousStopResults.value = emptyList()
                        if (stops.isEmpty()) {
                            _vgnSearchError.value = LocalizedMessage(R.string.transit_error_no_results, listOf(query))
                        }
                    }
                    TransitProvider.TRANSITOUS -> {
                        val stops = transitousRepository.searchStops(query)
                        _transitousStopResults.value = stops
                        _vgnStopResults.value = emptyList()
                        if (stops.isEmpty()) {
                            _vgnSearchError.value = LocalizedMessage(R.string.transit_error_no_results, listOf(query))
                        }
                    }
                }
            } catch (e: Exception) {
                _vgnSearchError.value = LocalizedMessage(
                    R.string.transit_error_failed,
                    listOf(e.message ?: "Network error")
                )
                _vgnStopResults.value = emptyList()
                _transitousStopResults.value = emptyList()
            } finally {
                _isSearchingVgnStops.value = false
            }
        }
    }

    fun selectVgnStop(stop: VgnStop) {
        _draftSettings.value = _draftSettings.value.copy(
            transitProvider = TransitProvider.VGN,
            vgnStopId = stop.VGNKennung,
            vgnStopName = stop.Haltestellenname,
            vgnSelectedLines = emptySet(),
            vgnDirectionFilter = DirectionFilter.BOTH,
            vgnDirection1Fallback = "Richtung 1",
            vgnDirection2Fallback = "Richtung 2",
            showVgn = true
        )
        _vgnSearchQuery.value = stop.Haltestellenname
        _vgnStopResults.value = emptyList()
        _vgnSearchError.value = null
        loadVgnStopDetails(stop.VGNKennung, updateDirectionFallbacks = true)
    }

    fun selectTransitousStop(stop: TransitousStop) {
        _draftSettings.value = _draftSettings.value.copy(
            transitProvider = TransitProvider.TRANSITOUS,
            transitStopId = stop.id,
            transitStopName = stop.name,
            transitSelectedLines = emptySet(),
            transitSelectedHeadsigns = emptySet(),
            showVgn = true
        )
        _vgnSearchQuery.value = stop.name
        _transitousStopResults.value = emptyList()
        _vgnSearchError.value = null
        loadTransitousStopDetails(stop.id)
    }

    private fun loadVgnStopDetails(stopId: Int, updateDirectionFallbacks: Boolean) {
        viewModelScope.launch {
            _isLoadingStopDetails.value = true
            try {
                val data = vgnRepository.getVgnData(stopId = stopId, timespanMinutes = 180)
                cachedStopDepartures = data.departures
                updateDiscoveredLinesFromCache()

                if (updateDirectionFallbacks) {
                    refreshDirectionFallbacksFromCache(_draftSettings.value.vgnSelectedLines)
                }
            } catch (_: Exception) {
                _availableLinesAtStop.value = emptyList()
            } finally {
                _isLoadingStopDetails.value = false
            }
        }
    }

    private fun loadTransitousStopDetails(stopId: String) {
        viewModelScope.launch {
            _isLoadingStopDetails.value = true
            try {
                val data = transitousRepository.getDepartures(stopId = stopId, count = 60)
                cachedStopDepartures = data.departures
                updateDiscoveredLinesFromCache()
                refreshHeadsignsFromCache(_draftSettings.value.transitSelectedLines)
            } catch (_: Exception) {
                _availableLinesAtStop.value = emptyList()
                _availableHeadsignsAtStop.value = emptyList()
            } finally {
                _isLoadingStopDetails.value = false
            }
        }
    }

    private fun updateDiscoveredLinesFromCache() {
        val lines = cachedStopDepartures
            .filter { it.Linienname.isNotBlank() }
            .map { VgnLineOption(lineName = it.Linienname, product = it.Produkt) }
            .distinctBy { it.lineName }
            .sortedBy { it.lineName }
        _availableLinesAtStop.value = lines
    }

    fun selectAllVgnLines() {
        when (_draftSettings.value.transitProvider) {
            TransitProvider.VGN -> {
                _draftSettings.value = _draftSettings.value.copy(vgnSelectedLines = emptySet())
                refreshDirectionFallbacksFromCache(emptySet())
            }
            TransitProvider.TRANSITOUS -> {
                _draftSettings.value = _draftSettings.value.copy(transitSelectedLines = emptySet())
                refreshHeadsignsFromCache(emptySet())
            }
        }
    }

    fun toggleVgnLine(lineName: String) {
        when (_draftSettings.value.transitProvider) {
            TransitProvider.VGN -> {
                val current = _draftSettings.value.vgnSelectedLines
                val next = if (current.contains(lineName)) current - lineName else current + lineName
                _draftSettings.value = _draftSettings.value.copy(vgnSelectedLines = next)
                refreshDirectionFallbacksFromCache(next)
            }
            TransitProvider.TRANSITOUS -> {
                val current = _draftSettings.value.transitSelectedLines
                val next = if (current.contains(lineName)) current - lineName else current + lineName
                _draftSettings.value = _draftSettings.value.copy(transitSelectedLines = next)
                refreshHeadsignsFromCache(next)
            }
        }
    }

    fun selectAllTransitHeadsigns() {
        _draftSettings.value = _draftSettings.value.copy(transitSelectedHeadsigns = emptySet())
    }

    fun toggleTransitHeadsign(headsign: String) {
        val current = _draftSettings.value.transitSelectedHeadsigns
        val next = if (current.contains(headsign)) current - headsign else current + headsign
        _draftSettings.value = _draftSettings.value.copy(transitSelectedHeadsigns = next)
    }

    private fun refreshDirectionFallbacksFromCache(selectedLines: Set<String>) {
        if (cachedStopDepartures.isEmpty()) return
        val relevant = if (selectedLines.isEmpty()) {
            cachedStopDepartures
        } else {
            cachedStopDepartures.filter { it.Linienname in selectedLines }
        }
        val r1 = relevant.firstOrNull { it.Richtung == "Richtung1" }?.Richtungstext
            ?: _draftSettings.value.vgnDirection1Fallback
        val r2 = relevant.firstOrNull { it.Richtung == "Richtung2" }?.Richtungstext
            ?: _draftSettings.value.vgnDirection2Fallback

        _draftSettings.value = _draftSettings.value.copy(
            vgnDirection1Fallback = r1,
            vgnDirection2Fallback = r2
        )
    }

    private fun refreshHeadsignsFromCache(selectedLines: Set<String>) {
        if (cachedStopDepartures.isEmpty()) {
            _availableHeadsignsAtStop.value = emptyList()
            return
        }
        val relevant = if (selectedLines.isEmpty()) {
            cachedStopDepartures
        } else {
            cachedStopDepartures.filter { it.Linienname in selectedLines }
        }
        _availableHeadsignsAtStop.value = relevant
            .map { it.Richtungstext.trim() }
            .filter { it.isNotBlank() }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { it.key }
    }

    fun toggleNewsRegion(regionId: Int) {
        val current = _draftSettings.value.newsRegions
        val next = if (current.contains(regionId)) current - regionId else current + regionId
        _draftSettings.value = _draftSettings.value.copy(newsRegions = next)
    }

    fun toggleNewsRessort(ressort: String) {
        val current = _draftSettings.value.newsRessorts
        val next = if (current.contains(ressort)) current - ressort else current + ressort
        _draftSettings.value = _draftSettings.value.copy(newsRessorts = next)
    }

    fun toggleGoogleNewsTopic(topic: String) {
        val current = _draftSettings.value.googleNewsTopics
        val next = if (current.contains(topic)) current - topic else current + topic
        _draftSettings.value = _draftSettings.value.copy(googleNewsTopics = next)
    }

    fun saveAndClose() {
        val toSave = _draftSettings.value.copy(isConfigured = true)
        viewModelScope.launch {
            settingsRepository.updateSettings(toSave)
            _isDialogOpen.value = false
        }
    }

    fun cancelDialog() {
        viewModelScope.launch {
            if (!_savedSettings.value.isConfigured) {
                settingsRepository.updateSettings(_savedSettings.value.copy(isConfigured = true))
            }
            _isDialogOpen.value = false
        }
    }

    fun onInactivityTimeout() {
        if (_savedSettings.value.isConfigured) {
            _isDialogOpen.value = false
        }
    }

    class Factory(
        private val settingsRepository: SettingsRepository,
        private val weatherRepository: WeatherRepository,
        private val vgnRepository: VgnRepository,
        private val transitousRepository: TransitousRepository = TransitousRepository()
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SettingsViewModel(
                settingsRepository,
                weatherRepository,
                vgnRepository,
                transitousRepository
            ) as T
        }
    }
}
