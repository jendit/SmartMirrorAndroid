package de.jendit.smartmirror.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

val Context.mirrorDataStore: DataStore<Preferences> by preferencesDataStore(name = "smart_mirror_settings")

interface SettingsRepository {
    val settingsFlow: Flow<MirrorSettings>
    suspend fun updateSettings(settings: MirrorSettings)
}

object MirrorPreferenceKeys {
    val IS_CONFIGURED = booleanPreferencesKey("is_configured")
    val SHOW_CLOCK = booleanPreferencesKey("show_clock")
    val SHOW_WEATHER = booleanPreferencesKey("show_weather")
    val SHOW_VGN = booleanPreferencesKey("show_vgn")
    val SHOW_NEWS = booleanPreferencesKey("show_news")

    val APP_LANGUAGE = stringPreferencesKey("app_language")
    val TEMPERATURE_UNIT = stringPreferencesKey("temperature_unit")
    val TIME_FORMAT_MODE = stringPreferencesKey("time_format_mode")

    val WEATHER_CITY_NAME = stringPreferencesKey("weather_city_name")
    val WEATHER_LAT = doublePreferencesKey("weather_lat")
    val WEATHER_LON = doublePreferencesKey("weather_lon")
    val WEATHER_FORECAST_COUNT = intPreferencesKey("weather_forecast_count")
    val WEATHER_FORECAST_INTERVAL = stringPreferencesKey("weather_forecast_interval")

    val TRANSIT_PROVIDER = stringPreferencesKey("transit_provider")
    val TRANSIT_STOP_ID = stringPreferencesKey("transit_stop_id")
    val TRANSIT_STOP_NAME = stringPreferencesKey("transit_stop_name")
    val TRANSIT_SELECTED_LINES = stringSetPreferencesKey("transit_selected_lines")
    val TRANSIT_SELECTED_HEADSIGNS = stringSetPreferencesKey("transit_selected_headsigns")

    val VGN_STOP_ID = intPreferencesKey("vgn_stop_id")
    val VGN_STOP_NAME = stringPreferencesKey("vgn_stop_name")
    val VGN_SELECTED_LINES = stringSetPreferencesKey("vgn_selected_lines")
    val VGN_DIRECTION_FILTER = stringPreferencesKey("vgn_direction_filter")
    val VGN_DIRECTION_1_FALLBACK = stringPreferencesKey("vgn_direction_1_fallback")
    val VGN_DIRECTION_2_FALLBACK = stringPreferencesKey("vgn_direction_2_fallback")
    val VGN_SHOW_STOP_HEADER = booleanPreferencesKey("vgn_show_stop_header")

    val NEWS_SOURCE = stringPreferencesKey("news_source")
    val NEWS_REGIONS = stringSetPreferencesKey("news_regions")
    val NEWS_RESSORTS = stringSetPreferencesKey("news_ressorts")
    val GOOGLE_NEWS_EDITION = stringPreferencesKey("google_news_edition")
    val GOOGLE_NEWS_TOPICS = stringSetPreferencesKey("google_news_topics")
    val NEWS_VISIBLE_COUNT = intPreferencesKey("news_visible_count")

    val THEME_MODE = stringPreferencesKey("theme_mode")
    val SCREEN_ORIENTATION = stringPreferencesKey("screen_orientation")
    val CUSTOM_PADDING_TOP_DP = intPreferencesKey("custom_padding_top_dp")
    val CUSTOM_PADDING_BOTTOM_DP = intPreferencesKey("custom_padding_bottom_dp")
    val CUSTOM_PADDING_START_DP = intPreferencesKey("custom_padding_start_dp")
    val CUSTOM_PADDING_END_DP = intPreferencesKey("custom_padding_end_dp")

    val WEATHER_ZONE = stringPreferencesKey("weather_zone")
    val WEATHER_ORDER = intPreferencesKey("weather_order")
    val CLOCK_ZONE = stringPreferencesKey("clock_zone")
    val CLOCK_ORDER = intPreferencesKey("clock_order")
    val VGN_ZONE = stringPreferencesKey("vgn_zone")
    val VGN_ORDER = intPreferencesKey("vgn_order")
    val NEWS_ZONE = stringPreferencesKey("news_zone")
    val NEWS_ORDER = intPreferencesKey("news_order")

    val GLOBAL_FONT_SCALE = floatPreferencesKey("global_font_scale")
    val WEATHER_SIZE_SCALE = stringPreferencesKey("weather_size_scale")
    val CLOCK_SIZE_SCALE = stringPreferencesKey("clock_size_scale")
    val VGN_SIZE_SCALE = stringPreferencesKey("vgn_size_scale")
    val NEWS_SIZE_SCALE = stringPreferencesKey("news_size_scale")

    val REFRESH_PROFILE = stringPreferencesKey("refresh_profile")
    val UI_REFRESH_SECONDS = intPreferencesKey("ui_refresh_seconds")
    val NEWS_ROTATION_SECONDS = intPreferencesKey("news_rotation_seconds")
    val ENABLE_ANIMATIONS = booleanPreferencesKey("enable_animations")
    val VGN_REFRESH_MINUTES = intPreferencesKey("vgn_refresh_minutes")
    val WEATHER_REFRESH_MINUTES = intPreferencesKey("weather_refresh_minutes")
    val NEWS_REFRESH_MINUTES = intPreferencesKey("news_refresh_minutes")
}

private inline fun <reified E : Enum<E>> Preferences.enumOrDefault(
    key: Preferences.Key<String>,
    default: E
): E {
    val raw = this[key] ?: return default
    return runCatching { enumValueOf<E>(raw) }.getOrDefault(default)
}

fun Preferences.toMirrorSettings(
    unconfiguredDefaults: MirrorSettings = MirrorSettings.defaultForCurrentBuild()
): MirrorSettings {
    if (this[MirrorPreferenceKeys.IS_CONFIGURED] == null && this.asMap().isEmpty()) {
        return unconfiguredDefaults
    }
    val defaults = unconfiguredDefaults
    val directionFilter = enumOrDefault(MirrorPreferenceKeys.VGN_DIRECTION_FILTER, defaults.vgnDirectionFilter)

    val parsedRegions = this[MirrorPreferenceKeys.NEWS_REGIONS]
        ?.mapNotNull { it.toIntOrNull() }
        ?.filter { it in 1..16 }
        ?.toSet()
        ?: defaults.newsRegions

    val parsedRessorts = this[MirrorPreferenceKeys.NEWS_RESSORTS] ?: defaults.newsRessorts
    val hasExplicitSave = this[MirrorPreferenceKeys.IS_CONFIGURED] != null
    val savedVgnStopId = this[MirrorPreferenceKeys.VGN_STOP_ID] ?: if (hasExplicitSave) null else defaults.vgnStopId

    // Seamless migration: legacy VGN setups without explicit TRANSIT_PROVIDER keep using VGN
    val resolvedTransitProvider = if (this[MirrorPreferenceKeys.TRANSIT_PROVIDER] != null) {
        enumOrDefault(MirrorPreferenceKeys.TRANSIT_PROVIDER, defaults.transitProvider)
    } else if (savedVgnStopId != null) {
        TransitProvider.VGN
    } else {
        defaults.transitProvider
    }

    return MirrorSettings(
        isConfigured = this[MirrorPreferenceKeys.IS_CONFIGURED] ?: defaults.isConfigured,
        showClock = this[MirrorPreferenceKeys.SHOW_CLOCK] ?: defaults.showClock,
        showWeather = this[MirrorPreferenceKeys.SHOW_WEATHER] ?: defaults.showWeather,
        showVgn = this[MirrorPreferenceKeys.SHOW_VGN] ?: defaults.showVgn,
        showNews = this[MirrorPreferenceKeys.SHOW_NEWS] ?: defaults.showNews,
        appLanguage = enumOrDefault(MirrorPreferenceKeys.APP_LANGUAGE, defaults.appLanguage),
        temperatureUnit = enumOrDefault(MirrorPreferenceKeys.TEMPERATURE_UNIT, defaults.temperatureUnit),
        timeFormatMode = enumOrDefault(MirrorPreferenceKeys.TIME_FORMAT_MODE, defaults.timeFormatMode),
        weatherCityName = this[MirrorPreferenceKeys.WEATHER_CITY_NAME] ?: defaults.weatherCityName,
        weatherLat = this[MirrorPreferenceKeys.WEATHER_LAT] ?: if (hasExplicitSave) null else defaults.weatherLat,
        weatherLon = this[MirrorPreferenceKeys.WEATHER_LON] ?: if (hasExplicitSave) null else defaults.weatherLon,
        weatherForecastCount = (this[MirrorPreferenceKeys.WEATHER_FORECAST_COUNT] ?: defaults.weatherForecastCount)
            .coerceIn(1, 5),
        weatherForecastInterval = enumOrDefault(
            MirrorPreferenceKeys.WEATHER_FORECAST_INTERVAL,
            defaults.weatherForecastInterval
        ),
        transitProvider = resolvedTransitProvider,
        transitStopId = this[MirrorPreferenceKeys.TRANSIT_STOP_ID] ?: defaults.transitStopId,
        transitStopName = this[MirrorPreferenceKeys.TRANSIT_STOP_NAME] ?: defaults.transitStopName,
        transitSelectedLines = this[MirrorPreferenceKeys.TRANSIT_SELECTED_LINES] ?: defaults.transitSelectedLines,
        transitSelectedHeadsigns = this[MirrorPreferenceKeys.TRANSIT_SELECTED_HEADSIGNS]
            ?: defaults.transitSelectedHeadsigns,
        vgnStopId = savedVgnStopId,
        vgnStopName = this[MirrorPreferenceKeys.VGN_STOP_NAME] ?: defaults.vgnStopName,
        vgnSelectedLines = this[MirrorPreferenceKeys.VGN_SELECTED_LINES] ?: defaults.vgnSelectedLines,
        vgnDirectionFilter = directionFilter,
        vgnDirection1Fallback = this[MirrorPreferenceKeys.VGN_DIRECTION_1_FALLBACK] ?: defaults.vgnDirection1Fallback,
        vgnDirection2Fallback = this[MirrorPreferenceKeys.VGN_DIRECTION_2_FALLBACK] ?: defaults.vgnDirection2Fallback,
        vgnShowStopHeader = this[MirrorPreferenceKeys.VGN_SHOW_STOP_HEADER] ?: defaults.vgnShowStopHeader,
        newsSource = enumOrDefault(MirrorPreferenceKeys.NEWS_SOURCE, defaults.newsSource),
        newsRegions = parsedRegions,
        newsRessorts = parsedRessorts,
        googleNewsEdition = enumOrDefault(MirrorPreferenceKeys.GOOGLE_NEWS_EDITION, defaults.googleNewsEdition),
        googleNewsTopics = this[MirrorPreferenceKeys.GOOGLE_NEWS_TOPICS] ?: defaults.googleNewsTopics,
        newsVisibleCount = (this[MirrorPreferenceKeys.NEWS_VISIBLE_COUNT] ?: defaults.newsVisibleCount)
            .coerceIn(1, 5),
        themeMode = enumOrDefault(MirrorPreferenceKeys.THEME_MODE, defaults.themeMode),
        screenOrientation = enumOrDefault(MirrorPreferenceKeys.SCREEN_ORIENTATION, defaults.screenOrientation),
        customPaddingTopDp = (this[MirrorPreferenceKeys.CUSTOM_PADDING_TOP_DP] ?: defaults.customPaddingTopDp)
            .coerceIn(MirrorSettings.MIN_SCREEN_PADDING_DP, MirrorSettings.MAX_SCREEN_PADDING_DP),
        customPaddingBottomDp = (this[MirrorPreferenceKeys.CUSTOM_PADDING_BOTTOM_DP] ?: defaults.customPaddingBottomDp)
            .coerceIn(MirrorSettings.MIN_SCREEN_PADDING_DP, MirrorSettings.MAX_SCREEN_PADDING_DP),
        customPaddingStartDp = (this[MirrorPreferenceKeys.CUSTOM_PADDING_START_DP] ?: defaults.customPaddingStartDp)
            .coerceIn(MirrorSettings.MIN_SCREEN_PADDING_DP, MirrorSettings.MAX_SCREEN_PADDING_DP),
        customPaddingEndDp = (this[MirrorPreferenceKeys.CUSTOM_PADDING_END_DP] ?: defaults.customPaddingEndDp)
            .coerceIn(MirrorSettings.MIN_SCREEN_PADDING_DP, MirrorSettings.MAX_SCREEN_PADDING_DP),
        weatherZone = enumOrDefault(MirrorPreferenceKeys.WEATHER_ZONE, defaults.weatherZone),
        weatherOrder = (this[MirrorPreferenceKeys.WEATHER_ORDER] ?: defaults.weatherOrder).coerceIn(0, 10),
        clockZone = enumOrDefault(MirrorPreferenceKeys.CLOCK_ZONE, defaults.clockZone),
        clockOrder = (this[MirrorPreferenceKeys.CLOCK_ORDER] ?: defaults.clockOrder).coerceIn(0, 10),
        vgnZone = enumOrDefault(MirrorPreferenceKeys.VGN_ZONE, defaults.vgnZone),
        vgnOrder = (this[MirrorPreferenceKeys.VGN_ORDER] ?: defaults.vgnOrder).coerceIn(0, 10),
        newsZone = enumOrDefault(MirrorPreferenceKeys.NEWS_ZONE, defaults.newsZone),
        newsOrder = (this[MirrorPreferenceKeys.NEWS_ORDER] ?: defaults.newsOrder).coerceIn(0, 10),
        globalFontScale = (this[MirrorPreferenceKeys.GLOBAL_FONT_SCALE] ?: defaults.globalFontScale)
            .coerceIn(MirrorSettings.MIN_FONT_SCALE, MirrorSettings.MAX_FONT_SCALE),
        weatherSizeScale = enumOrDefault(MirrorPreferenceKeys.WEATHER_SIZE_SCALE, defaults.weatherSizeScale),
        clockSizeScale = enumOrDefault(MirrorPreferenceKeys.CLOCK_SIZE_SCALE, defaults.clockSizeScale),
        vgnSizeScale = enumOrDefault(MirrorPreferenceKeys.VGN_SIZE_SCALE, defaults.vgnSizeScale),
        newsSizeScale = enumOrDefault(MirrorPreferenceKeys.NEWS_SIZE_SCALE, defaults.newsSizeScale),
        refreshProfile = enumOrDefault(MirrorPreferenceKeys.REFRESH_PROFILE, defaults.refreshProfile),
        uiRefreshSeconds = (this[MirrorPreferenceKeys.UI_REFRESH_SECONDS] ?: defaults.uiRefreshSeconds)
            .coerceIn(5, 3600),
        newsRotationSeconds = (this[MirrorPreferenceKeys.NEWS_ROTATION_SECONDS] ?: defaults.newsRotationSeconds)
            .coerceIn(0, 3600),
        enableAnimations = this[MirrorPreferenceKeys.ENABLE_ANIMATIONS] ?: defaults.enableAnimations,
        vgnRefreshMinutes = (this[MirrorPreferenceKeys.VGN_REFRESH_MINUTES] ?: defaults.vgnRefreshMinutes)
            .coerceIn(1, 60),
        weatherRefreshMinutes = (this[MirrorPreferenceKeys.WEATHER_REFRESH_MINUTES] ?: defaults.weatherRefreshMinutes)
            .coerceIn(15, 360),
        newsRefreshMinutes = (this[MirrorPreferenceKeys.NEWS_REFRESH_MINUTES] ?: defaults.newsRefreshMinutes)
            .coerceIn(15, 360)
    )
}

fun MutablePreferences.writeMirrorSettings(settings: MirrorSettings) {
    this[MirrorPreferenceKeys.IS_CONFIGURED] = settings.isConfigured
    this[MirrorPreferenceKeys.SHOW_CLOCK] = settings.showClock
    this[MirrorPreferenceKeys.SHOW_WEATHER] = settings.showWeather
    this[MirrorPreferenceKeys.SHOW_VGN] = settings.showVgn
    this[MirrorPreferenceKeys.SHOW_NEWS] = settings.showNews

    this[MirrorPreferenceKeys.APP_LANGUAGE] = settings.appLanguage.name
    this[MirrorPreferenceKeys.TEMPERATURE_UNIT] = settings.temperatureUnit.name
    this[MirrorPreferenceKeys.TIME_FORMAT_MODE] = settings.timeFormatMode.name

    this[MirrorPreferenceKeys.WEATHER_CITY_NAME] = settings.weatherCityName
    if (settings.weatherLat != null) {
        this[MirrorPreferenceKeys.WEATHER_LAT] = settings.weatherLat
    } else {
        this.remove(MirrorPreferenceKeys.WEATHER_LAT)
    }
    if (settings.weatherLon != null) {
        this[MirrorPreferenceKeys.WEATHER_LON] = settings.weatherLon
    } else {
        this.remove(MirrorPreferenceKeys.WEATHER_LON)
    }
    this[MirrorPreferenceKeys.WEATHER_FORECAST_COUNT] = settings.weatherForecastCount.coerceIn(1, 5)
    this[MirrorPreferenceKeys.WEATHER_FORECAST_INTERVAL] = settings.weatherForecastInterval.name

    this[MirrorPreferenceKeys.TRANSIT_PROVIDER] = settings.transitProvider.name
    this[MirrorPreferenceKeys.TRANSIT_STOP_ID] = settings.transitStopId
    this[MirrorPreferenceKeys.TRANSIT_STOP_NAME] = settings.transitStopName
    this[MirrorPreferenceKeys.TRANSIT_SELECTED_LINES] = settings.transitSelectedLines
    this[MirrorPreferenceKeys.TRANSIT_SELECTED_HEADSIGNS] = settings.transitSelectedHeadsigns

    if (settings.vgnStopId != null) {
        this[MirrorPreferenceKeys.VGN_STOP_ID] = settings.vgnStopId
    } else {
        this.remove(MirrorPreferenceKeys.VGN_STOP_ID)
    }
    this[MirrorPreferenceKeys.VGN_STOP_NAME] = settings.vgnStopName
    this[MirrorPreferenceKeys.VGN_SELECTED_LINES] = settings.vgnSelectedLines
    this[MirrorPreferenceKeys.VGN_DIRECTION_FILTER] = settings.vgnDirectionFilter.name
    this[MirrorPreferenceKeys.VGN_DIRECTION_1_FALLBACK] = settings.vgnDirection1Fallback
    this[MirrorPreferenceKeys.VGN_DIRECTION_2_FALLBACK] = settings.vgnDirection2Fallback
    this[MirrorPreferenceKeys.VGN_SHOW_STOP_HEADER] = settings.vgnShowStopHeader

    this[MirrorPreferenceKeys.NEWS_SOURCE] = settings.newsSource.name
    this[MirrorPreferenceKeys.NEWS_REGIONS] = settings.newsRegions.map { it.toString() }.toSet()
    this[MirrorPreferenceKeys.NEWS_RESSORTS] = settings.newsRessorts
    this[MirrorPreferenceKeys.GOOGLE_NEWS_EDITION] = settings.googleNewsEdition.name
    this[MirrorPreferenceKeys.GOOGLE_NEWS_TOPICS] = settings.googleNewsTopics
    this[MirrorPreferenceKeys.NEWS_VISIBLE_COUNT] = settings.newsVisibleCount.coerceIn(1, 5)

    this[MirrorPreferenceKeys.THEME_MODE] = settings.themeMode.name
    this[MirrorPreferenceKeys.SCREEN_ORIENTATION] = settings.screenOrientation.name
    this[MirrorPreferenceKeys.CUSTOM_PADDING_TOP_DP] = settings.customPaddingTopDp
        .coerceIn(MirrorSettings.MIN_SCREEN_PADDING_DP, MirrorSettings.MAX_SCREEN_PADDING_DP)
    this[MirrorPreferenceKeys.CUSTOM_PADDING_BOTTOM_DP] = settings.customPaddingBottomDp
        .coerceIn(MirrorSettings.MIN_SCREEN_PADDING_DP, MirrorSettings.MAX_SCREEN_PADDING_DP)
    this[MirrorPreferenceKeys.CUSTOM_PADDING_START_DP] = settings.customPaddingStartDp
        .coerceIn(MirrorSettings.MIN_SCREEN_PADDING_DP, MirrorSettings.MAX_SCREEN_PADDING_DP)
    this[MirrorPreferenceKeys.CUSTOM_PADDING_END_DP] = settings.customPaddingEndDp
        .coerceIn(MirrorSettings.MIN_SCREEN_PADDING_DP, MirrorSettings.MAX_SCREEN_PADDING_DP)

    this[MirrorPreferenceKeys.WEATHER_ZONE] = settings.weatherZone.name
    this[MirrorPreferenceKeys.WEATHER_ORDER] = settings.weatherOrder
    this[MirrorPreferenceKeys.CLOCK_ZONE] = settings.clockZone.name
    this[MirrorPreferenceKeys.CLOCK_ORDER] = settings.clockOrder
    this[MirrorPreferenceKeys.VGN_ZONE] = settings.vgnZone.name
    this[MirrorPreferenceKeys.VGN_ORDER] = settings.vgnOrder
    this[MirrorPreferenceKeys.NEWS_ZONE] = settings.newsZone.name
    this[MirrorPreferenceKeys.NEWS_ORDER] = settings.newsOrder

    this[MirrorPreferenceKeys.GLOBAL_FONT_SCALE] = settings.normalizedGlobalFontScale
    this[MirrorPreferenceKeys.WEATHER_SIZE_SCALE] = settings.weatherSizeScale.name
    this[MirrorPreferenceKeys.CLOCK_SIZE_SCALE] = settings.clockSizeScale.name
    this[MirrorPreferenceKeys.VGN_SIZE_SCALE] = settings.vgnSizeScale.name
    this[MirrorPreferenceKeys.NEWS_SIZE_SCALE] = settings.newsSizeScale.name

    this[MirrorPreferenceKeys.REFRESH_PROFILE] = settings.refreshProfile.name
    this[MirrorPreferenceKeys.UI_REFRESH_SECONDS] = settings.uiRefreshSeconds
    this[MirrorPreferenceKeys.NEWS_ROTATION_SECONDS] = settings.newsRotationSeconds
    this[MirrorPreferenceKeys.ENABLE_ANIMATIONS] = settings.enableAnimations
    this[MirrorPreferenceKeys.VGN_REFRESH_MINUTES] = settings.vgnRefreshMinutes
    this[MirrorPreferenceKeys.WEATHER_REFRESH_MINUTES] = settings.weatherRefreshMinutes
    this[MirrorPreferenceKeys.NEWS_REFRESH_MINUTES] = settings.newsRefreshMinutes
}

class DataStoreSettingsRepository(
    private val dataStore: DataStore<Preferences>
) : SettingsRepository {

    override val settingsFlow: Flow<MirrorSettings> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences -> preferences.toMirrorSettings() }

    override suspend fun updateSettings(settings: MirrorSettings) {
        dataStore.edit { preferences ->
            preferences.writeMirrorSettings(settings)
        }
    }
}

class InMemorySettingsRepository(
    initialSettings: MirrorSettings = MirrorSettings(isConfigured = true)
) : SettingsRepository {
    private val _state = MutableStateFlow(initialSettings)
    val state: StateFlow<MirrorSettings> = _state.asStateFlow()

    override val settingsFlow: Flow<MirrorSettings> = _state.asStateFlow()

    override suspend fun updateSettings(settings: MirrorSettings) {
        _state.value = settings
    }
}
