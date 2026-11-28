package de.jendit.smartmirror.data.news

import de.jendit.smartmirror.BuildConfig
import de.jendit.smartmirror.data.network.NetworkClient
import de.jendit.smartmirror.data.settings.GoogleNewsEdition
import de.jendit.smartmirror.data.settings.GoogleNewsTopic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.ResponseBody
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query
import retrofit2.http.Url
import java.time.Instant
import java.time.OffsetDateTime

interface NewsApiService {
    @GET("api2u/news/")
    suspend fun getNews(
        @Query("regions") regions: String? = null,
        @Query("ressort") ressort: String? = null
    ): NewsApiResponse

    @GET
    suspend fun getRawFeed(
        @Url url: String,
        @Header("User-Agent") userAgent: String = "Mozilla/5.0 (compatible; SmartMirrorAndroid/${BuildConfig.VERSION_NAME})"
    ): ResponseBody
}

fun mergeAndDeduplicateNews(batches: List<List<NewsItem>>): List<NewsItem> {
    return batches
        .flatten()
        .filter { it.title.isNotBlank() }
        .distinctBy { item -> item.shareURL.ifBlank { item.title } }
        .sortedByDescending { item ->
            runCatching { OffsetDateTime.parse(item.date).toInstant() }
                .getOrElse { Instant.EPOCH }
        }
}

open class NewsRepository {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://www.tagesschau.de/")
        .client(NetworkClient.sharedOkHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val newsService = retrofit.create(NewsApiService::class.java)

    open suspend fun getNews(
        regions: Set<Int> = emptySet(),
        ressorts: Set<String> = setOf("inland")
    ): List<NewsItem> = withContext(Dispatchers.IO) {
        val validRegions = regions.filter { it in 1..16 }.sorted()
        val validRessorts = ressorts.map { it.trim() }.filter { it.isNotEmpty() }.sorted()

        if (validRegions.isEmpty() && validRessorts.isEmpty()) {
            return@withContext mergeAndDeduplicateNews(
                listOf(newsService.getNews().news.orEmpty())
            )
        }

        val batches = coroutineScope {
            val tasks = buildList {
                if (validRegions.isNotEmpty()) {
                    val regionsParam = validRegions.joinToString(",")
                    add(async { newsService.getNews(regions = regionsParam).news.orEmpty() })
                }
                for (ressort in validRessorts) {
                    add(async { newsService.getNews(ressort = ressort).news.orEmpty() })
                }
            }
            tasks.awaitAll()
        }

        mergeAndDeduplicateNews(batches)
    }

    open suspend fun getGoogleNews(
        edition: GoogleNewsEdition = GoogleNewsEdition.DE_DE,
        topics: Set<String> = setOf(GoogleNewsTopic.TOP.apiValue)
    ): List<NewsItem> = withContext(Dispatchers.IO) {
        val effectiveTopics = topics
            .map { it.trim().uppercase() }
            .filter { it.isNotEmpty() }
            .ifEmpty { listOf(GoogleNewsTopic.TOP.apiValue) }
            .distinct()

        val batches = coroutineScope {
            effectiveTopics.map { topic ->
                async {
                    val url = buildGoogleNewsRssUrl(edition, topic)
                    val xml = newsService.getRawFeed(url).string()
                    GoogleNewsRssParser.parse(xml)
                }
            }.awaitAll()
        }

        mergeAndDeduplicateNews(batches)
    }
}
