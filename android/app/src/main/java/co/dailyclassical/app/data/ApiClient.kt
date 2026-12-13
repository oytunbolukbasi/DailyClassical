package co.dailyclassical.app.data

import android.content.Context
import co.dailyclassical.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

sealed class ApiError : Exception() {
    data object Offline : ApiError()
    data object NotFound : ApiError()
    data object Unauthorized : ApiError()
    data class Server(val status: Int) : ApiError()
    data object Decoding : ApiError()
}

/**
 * Thin client for the DailyClassical API, 1:1 with iOS APIClient: content requests carry the
 * language (query `locale` + Accept-Language); successful responses are cached on disk so the
 * app opens offline.
 */
class ApiClient(context: Context) {
    private val http = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()
    private val cacheDir = File(context.cacheDir, "api").apply { mkdirs() }

    val json = Json { ignoreUnknownKeys = true; coerceInputValues = true; explicitNulls = false }

    suspend fun today(day: String, language: String): TodayResponse =
        get("v1/today", mapOf("date" to day), language, "today-$day")

    suspend fun piece(id: String, language: String): Piece =
        get("v1/pieces/$id", emptyMap(), language, "piece-$id")

    suspend fun pieces(language: String): List<PieceSummary> =
        get<PiecesResponse>("v1/pieces", emptyMap(), language, "pieces").pieces

    suspend fun composers(language: String): List<Composer> =
        get<ComposersResponse>("v1/composers", emptyMap(), language, "composers").composers

    suspend fun glossary(language: String): List<GlossaryTerm> =
        get<GlossaryResponse>("v1/glossary", emptyMap(), language, "glossary").terms

    suspend fun schedule(until: String, language: String): List<ScheduledDay> =
        get<ScheduleResponse>("v1/schedule", mapOf("until" to until), language, "schedule").days

    private suspend inline fun <reified T> get(path: String, query: Map<String, String>, language: String, cacheKey: String): T =
        withContext(Dispatchers.IO) {
            val url = "${BuildConfig.API_BASE_URL}/$path".toHttpUrl().newBuilder().apply {
                (query + ("locale" to language)).forEach { (k, v) -> addQueryParameter(k, v) }
            }.build()
            val request = Request.Builder().url(url).header("Accept-Language", language).build()
            val file = File(cacheDir, "$language-$cacheKey.json")
            val body = try {
                http.newCall(request).execute().use { r ->
                    when {
                        r.isSuccessful -> r.body.string().also { file.writeText(it) }
                        r.code == 404 -> throw ApiError.NotFound
                        r.code == 401 -> throw ApiError.Unauthorized
                        else -> throw ApiError.Server(r.code)
                    }
                }
            } catch (e: IOException) {
                if (file.exists()) file.readText() else throw ApiError.Offline
            }
            try { json.decodeFromString<T>(body) } catch (e: Exception) { throw ApiError.Decoding }
        }
}
