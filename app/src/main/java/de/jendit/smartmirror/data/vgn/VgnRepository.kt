package de.jendit.smartmirror.data.vgn

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import de.jendit.smartmirror.data.network.NetworkClient
import de.jendit.smartmirror.utils.debugLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Path
import retrofit2.http.Query
import java.lang.reflect.Type
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

interface VgnApiService {
    @Headers("Accept: application/json")
    @GET("dm/api/v1/haltestellen/VGN")
    suspend fun searchStops(
        @Query("name") query: String
    ): VgnStopsResponse

    @Headers("Accept: application/json")
    @GET("dm/api/v1/abfahrten/VGN/{stopId}")
    suspend fun getDepartures(
        @Path("stopId") stopId: Int,
        @Query("timespan") timespan: Int = 120
    ): VgnApiResponse
}

data class VgnData(
    val stopName: String = "",
    val departures: List<Abfahrt> = emptyList(),
    val incidents: List<String> = emptyList()
)

open class VgnRepository {
    private val gson: Gson = GsonBuilder()
        .registerTypeAdapter(ZonedDateTime::class.java, object : JsonDeserializer<ZonedDateTime?> {
            override fun deserialize(
                json: JsonElement?,
                typeOfT: Type?,
                context: JsonDeserializationContext?
            ): ZonedDateTime? {
                val raw = json?.takeIf { !it.isJsonNull }?.asString ?: return null
                return runCatching {
                    ZonedDateTime.parse(raw, DateTimeFormatter.ISO_OFFSET_DATE_TIME)
                }.getOrNull()
            }
        })
        .create()

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://start.vag.de/")
        .client(NetworkClient.sharedOkHttpClient)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()

    private val vgaService = retrofit.create(VgnApiService::class.java)

    open suspend fun searchStops(query: String): List<VgnStop> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return@withContext emptyList()
        val response = vgaService.searchStops(trimmed)
        response.Haltestellen.orEmpty()
            .filter { it.VGNKennung > 0 && it.Haltestellenname.isNotBlank() }
    }

    open suspend fun getVgnData(stopId: Int, timespanMinutes: Int = 120): VgnData = withContext(Dispatchers.IO) {
        debugLog("VGN", "Attempting to fetch departures for stopId=$stopId")
        val response = vgaService.getDepartures(stopId = stopId, timespan = timespanMinutes)
        val departures = response.Abfahrten.orEmpty()
        val incidents = response.Sonderinformationen.orEmpty()

        debugLog("VGN", "Received departures: ${departures.size}, incidents: ${incidents.size}")
        VgnData(
            stopName = response.Haltestellenname.orEmpty(),
            departures = departures,
            incidents = incidents
        )
    }
}
