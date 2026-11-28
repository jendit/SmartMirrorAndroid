package de.jendit.smartmirror.data.vgn

import de.jendit.smartmirror.BuildConfig
import de.jendit.smartmirror.data.network.NetworkClient
import de.jendit.smartmirror.utils.debugLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Query

data class TransitousArea(
    val name: String? = null,
    val adminLevel: Double? = null,
    val unique: Boolean? = null
)

data class TransitousGeocodeItem(
    val type: String? = null,
    val name: String = "",
    val id: String = "",
    val lat: Double = 0.0,
    val lon: Double = 0.0,
    val country: String? = null,
    val areas: List<TransitousArea>? = null,
    val modes: List<String>? = null
) {
    val areaLabel: String
        get() {
            val city = areas.orEmpty()
                .firstOrNull { it.unique == true && !it.name.isNullOrBlank() }
                ?.name
                ?: areas.orEmpty()
                    .lastOrNull { (it.adminLevel ?: 99.0) <= 8.0 && !it.name.isNullOrBlank() }
                    ?.name
            return listOfNotNull(
                city?.takeIf { !it.equals(name, ignoreCase = true) },
                country?.takeIf { it.isNotBlank() }
            ).joinToString(", ")
        }
}

data class TransitousPlace(
    val name: String? = null,
    val stopId: String? = null,
    val departure: String? = null,
    val scheduledDeparture: String? = null,
    val cancelled: Boolean? = null,
    val track: String? = null
)

data class TransitousStopTime(
    val place: TransitousPlace? = null,
    val mode: String? = null,
    val realTime: Boolean? = null,
    val headsign: String? = null,
    val tripTo: TransitousPlace? = null,
    val directionId: String? = null,
    val routeShortName: String? = null,
    val displayName: String? = null,
    val cancelled: Boolean? = null
)

data class TransitousStopTimesResponse(
    val stopTimes: List<TransitousStopTime>? = null,
    val place: TransitousPlace? = null
)

data class TransitousStop(
    val id: String,
    val name: String,
    val subtitle: String = "",
    val modes: List<String> = emptyList()
)

interface TransitousApiService {
    @Headers("Accept: application/json")
    @GET("api/v1/geocode")
    suspend fun searchStops(
        @Query("text") text: String,
        @Query("type") type: String = "STOP"
    ): List<TransitousGeocodeItem>

    @Headers("Accept: application/json")
    @GET("api/v1/stoptimes")
    suspend fun getStopTimes(
        @Query("stopId") stopId: String,
        @Query("n") count: Int = 60
    ): TransitousStopTimesResponse
}

internal fun transitousUserAgent(versionName: String = BuildConfig.VERSION_NAME): String =
    "SmartMirrorAndroid/$versionName (+https://github.com/jendit/SmartMirrorAndroid)"

internal fun buildTransitousOkHttpClient(
    versionName: String = BuildConfig.VERSION_NAME
): OkHttpClient {
    val userAgent = transitousUserAgent(versionName)
    return NetworkClient.sharedOkHttpClient.newBuilder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .header("User-Agent", userAgent)
                .build()
            chain.proceed(request)
        }
        .build()
}

fun mapTransitousModeToProduct(mode: String?): String {
    return when (mode?.trim()?.uppercase()) {
        "BUS", "COACH" -> "Bus"
        "TRAM" -> "Tram"
        "SUBWAY" -> "UBahn"
        "SUBURBAN" -> "SBahn"
        "REGIONAL_RAIL", "REGIONAL_FAST_RAIL", "RAIL",
        "HIGHSPEED_RAIL", "LONG_DISTANCE", "NIGHT_RAIL" -> "Bahn"
        else -> mode.orEmpty().ifBlank { "Transit" }
    }
}

fun mapTransitousStopTimesToVgnData(response: TransitousStopTimesResponse): VgnData {
    val departures = response.stopTimes.orEmpty().mapNotNull { st ->
        if (st.cancelled == true || st.place?.cancelled == true) {
            return@mapNotNull null
        }
        val ist = st.place?.departure?.takeIf { it.isNotBlank() }
            ?: st.place?.scheduledDeparture?.takeIf { it.isNotBlank() }
            ?: return@mapNotNull null
        val soll = st.place?.scheduledDeparture?.takeIf { it.isNotBlank() } ?: ist
        val lineName = st.routeShortName?.takeIf { it.isNotBlank() }
            ?: st.displayName?.takeIf { it.isNotBlank() }
            ?: ""
        val headsign = st.headsign?.takeIf { it.isNotBlank() }
            ?: st.tripTo?.name?.takeIf { it.isNotBlank() }
            ?: ""

        Abfahrt(
            Linienname = lineName,
            Haltepunkt = st.place?.track.orEmpty(),
            Richtung = st.directionId?.takeIf { it.isNotBlank() } ?: headsign,
            Richtungstext = headsign,
            AbfahrtszeitSoll = soll,
            AbfahrtszeitIst = ist,
            Produkt = mapTransitousModeToProduct(st.mode),
            Prognose = st.realTime == true
        )
    }
    return VgnData(
        stopName = response.place?.name.orEmpty(),
        departures = departures,
        incidents = emptyList()
    )
}

open class TransitousRepository {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://api.transitous.org/")
        .client(buildTransitousOkHttpClient())
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val apiService = retrofit.create(TransitousApiService::class.java)

    open suspend fun searchStops(query: String): List<TransitousStop> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return@withContext emptyList()
        apiService.searchStops(text = trimmed)
            .filter { it.id.isNotBlank() && it.name.isNotBlank() }
            .distinctBy { it.id }
            .map { item ->
                val modesText = item.modes.orEmpty()
                    .map { mapTransitousModeToProduct(it) }
                    .distinct()
                    .joinToString(", ")
                val subtitle = listOf(item.areaLabel, modesText)
                    .filter { it.isNotBlank() }
                    .joinToString(" · ")
                TransitousStop(
                    id = item.id,
                    name = item.name,
                    subtitle = subtitle,
                    modes = item.modes.orEmpty()
                )
            }
    }

    open suspend fun getDepartures(stopId: String, count: Int = 60): VgnData = withContext(Dispatchers.IO) {
        val trimmed = stopId.trim()
        if (trimmed.isEmpty()) return@withContext VgnData()
        debugLog("Transitous", "Fetching stoptimes for stopId=$trimmed")
        val response = apiService.getStopTimes(stopId = trimmed, count = count)
        val mapped = mapTransitousStopTimesToVgnData(response)
        debugLog("Transitous", "Received departures: ${mapped.departures.size}")
        mapped
    }
}
