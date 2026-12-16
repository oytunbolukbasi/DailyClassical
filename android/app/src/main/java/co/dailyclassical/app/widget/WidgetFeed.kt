package co.dailyclassical.app.widget

import android.content.Context
import co.dailyclassical.app.BuildConfig
import co.dailyclassical.app.data.AppJson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.time.LocalDate
import java.util.concurrent.TimeUnit

/**
 * The widget's own copy of upcoming days (GET /v1/widget; iOS DailyClassicalWidget/WidgetFeed.swift),
 * so it rolls over at midnight and works offline for a few days without the app being opened.
 * Stored with its paintings in no-backup storage, per language.
 */
@Serializable
data class WidgetFeed(val days: List<Day> = emptyList()) {
    @Serializable
    data class Day(val day: String, val piece: Piece, val birthdays: List<Birthday> = emptyList())

    @Serializable
    data class Birthday(val id: String, val shortName: String, val years: Int? = null)

    @Serializable
    data class Composer(val name: String, val shortName: String)

    @Serializable
    data class Piece(
        val id: String,
        val composer: Composer,
        val title: String,
        val hook: String,
        val year: Int,
        val durationMin: Int,
        val movementCount: Int,
        val inOneLine: String? = null,
        val widgetImageUrl: String? = null,
    )

    fun day(date: LocalDate): Day? = days.firstOrNull { it.day == date.toString() }

    companion object {
        private const val DAYS = 4
        private val http by lazy {
            OkHttpClient.Builder().connectTimeout(8, TimeUnit.SECONDS).callTimeout(15, TimeUnit.SECONDS).build()
        }

        private fun dir(context: Context) = File(context.noBackupFilesDir, "widget")
        private fun feedFile(context: Context, language: String) = File(dir(context), "feed-$language.json")

        /** The painting for [piece] at the feed's version (`?v=` hash), downloaded or not. */
        fun imageFile(context: Context, piece: Piece): File? {
            val version = piece.widgetImageUrl?.toHttpUrl()?.queryParameter("v") ?: return null
            return File(dir(context), "art/${piece.id}-$version.jpg")
        }

        fun cached(context: Context, language: String): WidgetFeed? =
            runCatching { AppJson.decodeFromString<WidgetFeed>(feedFile(context, language).readText()) }.getOrNull()

        /** Fetches the next days and their paintings and stores them; false when offline or on an error. */
        suspend fun refresh(context: Context, language: String, from: LocalDate): Boolean = withContext(Dispatchers.IO) {
            try {
                val url = "${BuildConfig.API_BASE_URL}/v1/widget".toHttpUrl().newBuilder()
                    .addQueryParameter("date", from.toString()).addQueryParameter("days", DAYS.toString())
                    .addQueryParameter("locale", language).build()
                val body = bytes(Request.Builder().url(url).header("Accept-Language", language).build())
                val feed = AppJson.decodeFromString<WidgetFeed>(body.decodeToString())
                val art = File(dir(context), "art").apply { mkdirs() }
                // Today's painting first: it is the one on screen.
                feed.days.forEach { day ->
                    val file = imageFile(context, day.piece) ?: return@forEach
                    if (!file.exists()) runCatching { write(file, bytes(Request.Builder().url(day.piece.widgetImageUrl!!).build())) }
                }
                write(feedFile(context, language), body)
                val keep = feed.days.mapNotNull { imageFile(context, it.piece)?.name }.toSet()
                art.listFiles()?.forEach { if (it.name !in keep) it.delete() }
                true
            } catch (_: IOException) {
                false
            } catch (_: kotlinx.serialization.SerializationException) {
                false
            }
        }

        private fun bytes(request: Request): ByteArray = http.newCall(request).execute().use { r ->
            if (!r.isSuccessful) throw IOException("HTTP ${r.code}")
            r.body.bytes()
        }

        /** Whole or not at all: the widget may read while we write. */
        private fun write(file: File, bytes: ByteArray) {
            val tmp = File(file.parentFile, "${file.name}.tmp")
            tmp.writeBytes(bytes)
            if (!tmp.renameTo(file)) throw IOException("rename")
        }
    }
}
