package de.jendit.smartmirror.data.settings

import androidx.annotation.StringRes
import de.jendit.smartmirror.BuildConfig
import de.jendit.smartmirror.R
import kotlin.math.roundToInt

enum class AppLanguage(@StringRes val labelRes: Int) {
    AUTO(R.string.lang_auto),
    DE(R.string.lang_de),
    EN(R.string.lang_en)
}

enum class TemperatureUnit(@StringRes val labelRes: Int) {
    AUTO(R.string.temp_unit_auto),
    CELSIUS(R.string.temp_unit_celsius),
    FAHRENHEIT(R.string.temp_unit_fahrenheit)
}

enum class TimeFormatMode(@StringRes val labelRes: Int) {
    AUTO(R.string.time_format_auto),
    HOUR_24(R.string.time_format_24h),
    HOUR_12(R.string.time_format_12h)
}

enum class WeatherForecastInterval(val stepHours: Int, @StringRes val labelRes: Int) {
    THREE_HOURLY(3, R.string.weather_interval_3h),
    HOURLY(1, R.string.weather_interval_1h)
}

enum class TransitProvider(@StringRes val labelRes: Int, val shortName: String) {
    TRANSITOUS(R.string.transit_provider_transitous, "Transitous"),
    VGN(R.string.transit_provider_vgn, "VGN")
}

enum class NewsSourceMode(@StringRes val labelRes: Int, val shortName: String) {
    TAGESSCHAU(R.string.news_source_tagesschau, "Tagesschau"),
    GOOGLE_NEWS_RSS(R.string.news_source_google_rss, "Google News")
}

enum class GoogleNewsEdition(
    val hl: String,
    val gl: String,
    val ceid: String,
    val label: String
) {
    DE_DE("de", "DE", "DE:de", "Deutschland (DE)"),
    AT_DE("de", "AT", "AT:de", "Österreich (DE)"),
    CH_DE("de", "CH", "CH:de", "Schweiz (DE)"),
    US_EN("en-US", "US", "US:en", "USA (EN)"),
    GB_EN("en-GB", "GB", "GB:en", "UK (EN)"),
    CA_EN("en-CA", "CA", "CA:en", "Canada (EN)"),
    AU_EN("en-AU", "AU", "AU:en", "Australia (EN)"),
    FR_FR("fr", "FR", "FR:fr", "France (FR)"),
    ES_ES("es", "ES", "ES:es", "España (ES)"),
    IT_IT("it", "IT", "IT:it", "Italia (IT)")
}

enum class GoogleNewsTopic(val apiValue: String, @StringRes val labelRes: Int) {
    TOP("TOP", R.string.gnews_topic_top),
    WORLD("WORLD", R.string.gnews_topic_world),
    NATION("NATION", R.string.gnews_topic_nation),
    BUSINESS("BUSINESS", R.string.gnews_topic_business),
    TECHNOLOGY("TECHNOLOGY", R.string.gnews_topic_technology),
    SCIENCE("SCIENCE", R.string.gnews_topic_science),
    SPORTS("SPORTS", R.string.gnews_topic_sports),
    ENTERTAINMENT("ENTERTAINMENT", R.string.gnews_topic_entertainment),
    HEALTH("HEALTH", R.string.gnews_topic_health)
}

enum class DirectionFilter {
    BOTH,
    DIRECTION_1,
    DIRECTION_2
}

enum class TagesschauRegion(val id: Int, val label: String) {
    BADEN_WUERTTEMBERG(1, "Baden-Württemberg"),
    BAYERN(2, "Bayern"),
    BERLIN(3, "Berlin"),
    BRANDENBURG(4, "Brandenburg"),
    BREMEN(5, "Bremen"),
    HAMBURG(6, "Hamburg"),
    HESSEN(7, "Hessen"),
    MECKLENBURG_VORPOMMERN(8, "Mecklenburg-Vorpommern"),
    NIEDERSACHSEN(9, "Niedersachsen"),
    NORDRHEIN_WESTFALEN(10, "Nordrhein-Westfalen"),
    RHEINLAND_PFALZ(11, "Rheinland-Pfalz"),
    SAARLAND(12, "Saarland"),
    SACHSEN(13, "Sachsen"),
    SACHSEN_ANHALT(14, "Sachsen-Anhalt"),
    SCHLESWIG_HOLSTEIN(15, "Schleswig-Holstein"),
    THUERINGEN(16, "Thüringen")
}

enum class TagesschauRessort(val apiValue: String, val label: String) {
    INLAND("inland", "Inland"),
    AUSLAND("ausland", "Ausland"),
    WIRTSCHAFT("wirtschaft", "Wirtschaft"),
    WISSEN("wissen", "Wissen"),
    SPORT("sport", "Sport"),
    INVESTIGATIV("investigativ", "Investigativ")
}

enum class MirrorThemeMode(val label: String, @StringRes val labelRes: Int) {
    DARK("Dark (Spiegel)", R.string.theme_dark),
    LIGHT("Light (Dashboard)", R.string.theme_light),
    E_INK("E-Ink (Kontrast)", R.string.theme_eink)
}

enum class ScreenOrientationMode(val label: String, @StringRes val labelRes: Int) {
    SYSTEM("System (Auto)", R.string.orientation_system),
    PORTRAIT("Hochformat", R.string.orientation_portrait),
    LANDSCAPE("Querformat", R.string.orientation_landscape),
    REVERSE_PORTRAIT("Hochformat (180°)", R.string.orientation_reverse_portrait),
    REVERSE_LANDSCAPE("Querformat (180°)", R.string.orientation_reverse_landscape)
}

enum class ZoneRow {
    TOP,
    MIDDLE,
    BOTTOM
}

enum class ZoneColumn {
    START,
    CENTER,
    END
}

enum class WidgetZone(
    val row: ZoneRow,
    val column: ZoneColumn,
    val label: String,
    val shortLabel: String,
    @StringRes val labelRes: Int,
    @StringRes val shortLabelRes: Int
) {
    TOP_START(ZoneRow.TOP, ZoneColumn.START, "Oben links", "OL", R.string.zone_top_start, R.string.zone_short_top_start),
    TOP_CENTER(ZoneRow.TOP, ZoneColumn.CENTER, "Oben Mitte", "OM", R.string.zone_top_center, R.string.zone_short_top_center),
    TOP_END(ZoneRow.TOP, ZoneColumn.END, "Oben rechts", "OR", R.string.zone_top_end, R.string.zone_short_top_end),
    MIDDLE_START(ZoneRow.MIDDLE, ZoneColumn.START, "Mitte links", "ML", R.string.zone_middle_start, R.string.zone_short_middle_start),
    MIDDLE_CENTER(ZoneRow.MIDDLE, ZoneColumn.CENTER, "Zentrum", "MM", R.string.zone_middle_center, R.string.zone_short_middle_center),
    MIDDLE_END(ZoneRow.MIDDLE, ZoneColumn.END, "Mitte rechts", "MR", R.string.zone_middle_end, R.string.zone_short_middle_end),
    BOTTOM_START(ZoneRow.BOTTOM, ZoneColumn.START, "Unten links", "UL", R.string.zone_bottom_start, R.string.zone_short_bottom_start),
    BOTTOM_CENTER(ZoneRow.BOTTOM, ZoneColumn.CENTER, "Unten Mitte", "UM", R.string.zone_bottom_center, R.string.zone_short_bottom_center),
    BOTTOM_END(ZoneRow.BOTTOM, ZoneColumn.END, "Unten rechts", "UR", R.string.zone_bottom_end, R.string.zone_short_bottom_end);

    companion object {
        fun fromRowAndColumn(row: ZoneRow, column: ZoneColumn): WidgetZone {
            return entries.first { it.row == row && it.column == column }
        }
    }
}

enum class WidgetSizeScale(val factor: Float, val label: String, @StringRes val labelRes: Int) {
    SMALL(0.85f, "Klein", R.string.size_small),
    NORMAL(1.0f, "Normal", R.string.size_normal),
    LARGE(1.20f, "Groß", R.string.size_large)
}

enum class RefreshProfile(val label: String, @StringRes val labelRes: Int) {
    LIVE("Live (Standard)", R.string.refresh_live),
    E_INK("E-Ink / Energiesparen", R.string.refresh_eink),
    CUSTOM("Benutzerdefiniert", R.string.refresh_custom)
}

enum class MirrorModuleId {
    WEATHER,
    CLOCK,
    VGN,
    NEWS
}

data class MirrorSettings(
    val isConfigured: Boolean = false,
    val showClock: Boolean = true,
    val showWeather: Boolean = true,
    val showVgn: Boolean = false,
    val showNews: Boolean = true,

    // Localization & Formats
    val appLanguage: AppLanguage = AppLanguage.AUTO,
    val temperatureUnit: TemperatureUnit = TemperatureUnit.AUTO,
    val timeFormatMode: TimeFormatMode = TimeFormatMode.AUTO,

    // Weather (Open-Meteo, no API key required)
    val weatherCityName: String = "",
    val weatherLat: Double? = null,
    val weatherLon: Double? = null,
    val weatherForecastCount: Int = 5,
    val weatherForecastInterval: WeatherForecastInterval = WeatherForecastInterval.THREE_HOURLY,

    // Public Transit (Transitous worldwide or VGN Nuremberg regional)
    val transitProvider: TransitProvider = TransitProvider.TRANSITOUS,
    val transitStopId: String = "",
    val transitStopName: String = "",
    val transitSelectedLines: Set<String> = emptySet(),
    val transitSelectedHeadsigns: Set<String> = emptySet(),

    // VGN Public Transit (Regional)
    val vgnStopId: Int? = null,
    val vgnStopName: String = "",
    val vgnSelectedLines: Set<String> = emptySet(),
    val vgnDirectionFilter: DirectionFilter = DirectionFilter.BOTH,
    val vgnDirection1Fallback: String = "Richtung 1",
    val vgnDirection2Fallback: String = "Richtung 2",
    val vgnShowStopHeader: Boolean = false,

    // News (Tagesschau or Google News RSS)
    val newsSource: NewsSourceMode = NewsSourceMode.TAGESSCHAU,
    val newsRegions: Set<Int> = emptySet(),
    val newsRessorts: Set<String> = setOf("inland"),
    val googleNewsEdition: GoogleNewsEdition = GoogleNewsEdition.DE_DE,
    val googleNewsTopics: Set<String> = setOf(GoogleNewsTopic.TOP.apiValue),
    val newsVisibleCount: Int = 5,

    // Display, Theme & Orientation
    val themeMode: MirrorThemeMode = MirrorThemeMode.DARK,
    val screenOrientation: ScreenOrientationMode = ScreenOrientationMode.SYSTEM,

    // Custom Screen Edge Padding / Overscan (dp, added on top of automatic cutout/rounded-corner clearance)
    val customPaddingTopDp: Int = DEFAULT_SCREEN_PADDING_DP,
    val customPaddingBottomDp: Int = DEFAULT_SCREEN_PADDING_DP,
    val customPaddingStartDp: Int = DEFAULT_SCREEN_PADDING_DP,
    val customPaddingEndDp: Int = DEFAULT_SCREEN_PADDING_DP,

    // 3x3 Widget Positioning & Stacking Order (Defaults match original SmartMirror layout 1:1)
    val weatherZone: WidgetZone = WidgetZone.TOP_START,
    val weatherOrder: Int = 0,
    val clockZone: WidgetZone = WidgetZone.TOP_END,
    val clockOrder: Int = 0,
    val vgnZone: WidgetZone = WidgetZone.TOP_END,
    val vgnOrder: Int = 1,
    val newsZone: WidgetZone = WidgetZone.BOTTOM_START,
    val newsOrder: Int = 0,

    // Typography & Icon Scaling
    val globalFontScale: Float = 1.0f,
    val weatherSizeScale: WidgetSizeScale = WidgetSizeScale.NORMAL,
    val clockSizeScale: WidgetSizeScale = WidgetSizeScale.NORMAL,
    val vgnSizeScale: WidgetSizeScale = WidgetSizeScale.NORMAL,
    val newsSizeScale: WidgetSizeScale = WidgetSizeScale.NORMAL,

    // Refresh Rates & E-Ink Behavior
    val refreshProfile: RefreshProfile = RefreshProfile.LIVE,
    val uiRefreshSeconds: Int = 15,
    val newsRotationSeconds: Int = 60,
    val enableAnimations: Boolean = true,
    val vgnRefreshMinutes: Int = 1,
    val weatherRefreshMinutes: Int = 60,
    val newsRefreshMinutes: Int = 60
) {
    val hasValidWeatherConfig: Boolean
        get() = weatherLat != null && weatherLon != null

    val hasValidTransitConfig: Boolean
        get() = when (transitProvider) {
            TransitProvider.TRANSITOUS -> transitStopId.isNotBlank()
            TransitProvider.VGN -> vgnStopId != null
        }

    val hasValidVgnConfig: Boolean
        get() = hasValidTransitConfig

    val activeTransitStopName: String
        get() = when (transitProvider) {
            TransitProvider.TRANSITOUS -> transitStopName
            TransitProvider.VGN -> vgnStopName
        }

    val activeTransitSelectedLines: Set<String>
        get() = when (transitProvider) {
            TransitProvider.TRANSITOUS -> transitSelectedLines
            TransitProvider.VGN -> vgnSelectedLines
        }

    val showRelativeTransitTime: Boolean
        get() = uiRefreshSeconds <= 60

    val normalizedGlobalFontScale: Float
        get() = ((globalFontScale * 20f).roundToInt() / 20f).coerceIn(MIN_FONT_SCALE, MAX_FONT_SCALE)

    val hasUniformScreenPadding: Boolean
        get() = customPaddingTopDp == customPaddingBottomDp &&
            customPaddingTopDp == customPaddingStartDp &&
            customPaddingTopDp == customPaddingEndDp

    fun withUniformScreenPadding(dp: Int): MirrorSettings {
        val clamped = dp.coerceIn(MIN_SCREEN_PADDING_DP, MAX_SCREEN_PADDING_DP)
        return copy(
            customPaddingTopDp = clamped,
            customPaddingBottomDp = clamped,
            customPaddingStartDp = clamped,
            customPaddingEndDp = clamped
        )
    }

    fun effectiveScaleFor(widgetScale: WidgetSizeScale): Float {
        return (normalizedGlobalFontScale * widgetScale.factor).coerceIn(0.65f, 1.85f)
    }

    fun zoneFor(module: MirrorModuleId): WidgetZone = when (module) {
        MirrorModuleId.WEATHER -> weatherZone
        MirrorModuleId.CLOCK -> clockZone
        MirrorModuleId.VGN -> vgnZone
        MirrorModuleId.NEWS -> newsZone
    }

    fun orderFor(module: MirrorModuleId): Int = when (module) {
        MirrorModuleId.WEATHER -> weatherOrder
        MirrorModuleId.CLOCK -> clockOrder
        MirrorModuleId.VGN -> vgnOrder
        MirrorModuleId.NEWS -> newsOrder
    }

    fun sizeScaleFor(module: MirrorModuleId): WidgetSizeScale = when (module) {
        MirrorModuleId.WEATHER -> weatherSizeScale
        MirrorModuleId.CLOCK -> clockSizeScale
        MirrorModuleId.VGN -> vgnSizeScale
        MirrorModuleId.NEWS -> newsSizeScale
    }

    fun isModuleEnabled(module: MirrorModuleId): Boolean = when (module) {
        MirrorModuleId.WEATHER -> showWeather
        MirrorModuleId.CLOCK -> showClock
        MirrorModuleId.VGN -> showVgn
        MirrorModuleId.NEWS -> showNews
    }

    fun applyRefreshProfile(profile: RefreshProfile): MirrorSettings = when (profile) {
        RefreshProfile.LIVE -> copy(
            refreshProfile = RefreshProfile.LIVE,
            uiRefreshSeconds = 15,
            newsRotationSeconds = 60,
            enableAnimations = true,
            vgnRefreshMinutes = 1,
            weatherRefreshMinutes = 60,
            newsRefreshMinutes = 60
        )
        RefreshProfile.E_INK -> copy(
            refreshProfile = RefreshProfile.E_INK,
            uiRefreshSeconds = 300,
            newsRotationSeconds = 300,
            enableAnimations = false,
            vgnRefreshMinutes = 5,
            weatherRefreshMinutes = 60,
            newsRefreshMinutes = 60
        )
        RefreshProfile.CUSTOM -> copy(refreshProfile = RefreshProfile.CUSTOM)
    }

    fun withAutoResolvedRefreshProfile(): MirrorSettings {
        val detected = when {
            uiRefreshSeconds == 15 &&
                newsRotationSeconds == 60 &&
                enableAnimations &&
                vgnRefreshMinutes == 1 &&
                weatherRefreshMinutes == 60 &&
                newsRefreshMinutes == 60 -> RefreshProfile.LIVE

            uiRefreshSeconds == 300 &&
                newsRotationSeconds == 300 &&
                !enableAnimations &&
                vgnRefreshMinutes == 5 &&
                weatherRefreshMinutes == 60 &&
                newsRefreshMinutes == 60 -> RefreshProfile.E_INK

            else -> RefreshProfile.CUSTOM
        }
        return copy(refreshProfile = detected)
    }

    fun resetWidgetLayout(): MirrorSettings = copy(
        weatherZone = WidgetZone.TOP_START,
        weatherOrder = 0,
        clockZone = WidgetZone.TOP_END,
        clockOrder = 0,
        vgnZone = WidgetZone.TOP_END,
        vgnOrder = 1,
        newsZone = WidgetZone.BOTTOM_START,
        newsOrder = 0,
        weatherSizeScale = WidgetSizeScale.NORMAL,
        clockSizeScale = WidgetSizeScale.NORMAL,
        vgnSizeScale = WidgetSizeScale.NORMAL,
        newsSizeScale = WidgetSizeScale.NORMAL
    )

    companion object {
        const val MIN_FONT_SCALE = 0.75f
        const val MAX_FONT_SCALE = 1.50f
        const val MIN_SCREEN_PADDING_DP = 0
        const val MAX_SCREEN_PADDING_DP = 64
        const val DEFAULT_SCREEN_PADDING_DP = 5

        private const val DEV_DEFAULT_WEATHER_CITY = "Nürnberg, Bayern, DE"
        private const val DEV_DEFAULT_WEATHER_LAT = 49.4521
        private const val DEV_DEFAULT_WEATHER_LON = 11.0767

        fun defaultForCurrentBuild(isDebug: Boolean = BuildConfig.DEBUG): MirrorSettings {
            return if (isDebug) {
                MirrorSettings(
                    isConfigured = false,
                    weatherCityName = DEV_DEFAULT_WEATHER_CITY,
                    weatherLat = DEV_DEFAULT_WEATHER_LAT,
                    weatherLon = DEV_DEFAULT_WEATHER_LON
                )
            } else {
                MirrorSettings()
            }
        }
    }
}
