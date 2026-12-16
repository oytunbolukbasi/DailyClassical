package co.dailyclassical.app.data

import android.content.Context
import co.dailyclassical.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

sealed class ApiError : Exception() {
    data object Offline : ApiError()
    data object NotFound : ApiError()
    data object Unauthorized : ApiError()
    data class Server(val status: Int, val code: String? = null) : ApiError()
    data object Decoding : ApiError()
}

internal val AppJson = Json { ignoreUnknownKeys = true; coerceInputValues = true; explicitNulls = false }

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

    val json = AppJson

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

    /** Raw JSON for feature modules (Quiz, Serüven) that decode their own types; same cache/offline rules. */
    suspend fun getText(path: String, query: Map<String, String>, language: String, cacheKey: String): String =
        get<kotlinx.serialization.json.JsonElement>(path, query, language, cacheKey).toString()

    /** Account calls: JSON body, optional bearer token, error code from `{"error": "..."}`. Never cached. */
    internal suspend fun send(path: String, method: String, body: Map<String, String>? = null, language: String = "en", token: String? = null): String =
        withContext(Dispatchers.IO) {
            val payload = body?.let {
                kotlinx.serialization.json.JsonObject(it.mapValues { (_, v) -> kotlinx.serialization.json.JsonPrimitive(v) }).toString()
                    .toRequestBody("application/json".toMediaType())
            }
            val request = Request.Builder().url("${BuildConfig.API_BASE_URL}/$path")
                .header("Accept-Language", language)
                .apply { token?.let { header("Authorization", "Bearer $it") } }
                .method(method, payload ?: if (method == "GET" || method == "DELETE") null else "".toRequestBody(null))
                .build()
            try {
                http.newCall(request).execute().use { r ->
                    val text = r.body.string()
                    when {
                        r.isSuccessful -> text
                        r.code == 401 -> throw ApiError.Unauthorized
                        r.code == 404 -> throw ApiError.NotFound
                        else -> throw ApiError.Server(r.code, runCatching {
                            json.parseToJsonElement(text).let { (it as kotlinx.serialization.json.JsonObject)["error"]?.let { e -> (e as kotlinx.serialization.json.JsonPrimitive).content } }
                        }.getOrNull())
                    }
                }
            } catch (e: IOException) { throw ApiError.Offline }
        }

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
