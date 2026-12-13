package co.dailyclassical.app.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import java.time.LocalDate

/**
 * Bestecinin Serüveni (1.7), 1:1 with iOS Features/Seruven/SeruvenStore.swift: the index from
 * GET /v1/seruven, loaded moments, and which ones this reader has finished (this device only,
 * SharedPreferences "seruven"). Premium follows the plan: each composer's `free` moment and every
 * myth are open to all. State is Compose state, so screens recompose when it changes.
 */
class SeruvenStore(context: Context, private val api: ApiClient) {
    private val prefs = context.applicationContext.getSharedPreferences("seruven", Context.MODE_PRIVATE)
    private val mutex = Mutex()
    private val cache = HashMap<String, SeruvenMoment>()

    var index: Load<SeruvenIndex> by mutableStateOf(Load.Loading)
        private set
    var language: String by mutableStateOf("en")
        private set
    var read: Set<String> by mutableStateOf(prefs.getStringSet(READ_KEY, null)?.toSet() ?: emptySet())
        private set

    /**
     * Turkish genitives ("Beethoven’ın") for "Beethoven’ın tüm anları ›". The Android Composer
     * model has no `shortGenitive` yet, so they come from /v1/composers here (Turkish only).
     */
    var genitives: Map<String, String> by mutableStateOf(emptyMap())
        private set

    private var requested = false

    val loaded: SeruvenIndex? get() = (index as? Load.Loaded)?.value

    /** Loads the index unless it is already loaded in [language] (screens and the tile call this on appear). */
    suspend fun ensureLoaded(language: String) {
        if (requested && language == this.language && loaded != null) return
        mutex.withLock {
            if (requested && language == this.language && loaded != null) return
            reloadLocked(language)
        }
    }

    suspend fun reload(language: String) = mutex.withLock { reloadLocked(language) }

    private suspend fun reloadLocked(language: String) {
        if (language != this.language) genitives = emptyMap()
        this.language = language
        requested = true
        cache.clear()
        if (loaded == null) index = Load.Loading
        try {
            val text = api.getText("v1/seruven", mapOf("date" to today()), language, "seruven")
            index = Load.Loaded(decode { SeruvenIndex.parse(text, api.json) })
        } catch (e: ApiError) {
            if (loaded == null) index = Load.Failed(e)
        }
        if (language == "tr" && genitives.isEmpty()) loadGenitives(language)
    }

    private suspend fun loadGenitives(language: String) {
        try {
            val text = api.getText("v1/composers", emptyMap(), language, "seruven-composers")
            val list = (api.json.parseToJsonElement(text) as? JsonObject)?.get("composers") as? JsonArray ?: return
            genitives = list.mapNotNull { e ->
                val o = e as? JsonObject ?: return@mapNotNull null
                val id = (o["id"] as? JsonPrimitive)?.content ?: return@mapNotNull null
                val g = (o["shortGenitive"] as? JsonPrimitive)?.takeIf { it.isString }?.content ?: return@mapNotNull null
                id to g
            }.toMap()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
        }
    }

    /** [language] is the app's current language (the store may not have reloaded yet after a language switch). */
    suspend fun moment(id: String, language: String): SeruvenMoment {
        if (language == this.language) cache[id]?.let { return it }
        val text = api.getText("v1/seruven/$id", mapOf("date" to today()), language, "seruven-$id")
        val m = decode { SeruvenMoment.parse(text, api.json) }
        if (language == this.language) cache[id] = m
        return m
    }

    fun cachedMoment(id: String): SeruvenMoment? = cache[id]

    fun isLocked(s: SeruvenSummary, premium: Boolean): Boolean = !premium && !s.free && !s.isMyth
    fun isLocked(m: SeruvenMoment, premium: Boolean): Boolean = !premium && !m.free && !m.isMyth
    fun isRead(id: String): Boolean = id in read

    fun markRead(id: String) {
        if (id in read) return
        read = read + id
        prefs.edit().putStringSet(READ_KEY, read).apply()
    }

    /**
     * The Discover tile's and the home's featured moment: the API's pick (rotates weekly) while it
     * has its illustration; otherwise the first unread free moment that has one.
     */
    val featured: SeruvenSummary?
        get() {
            val index = loaded ?: return null
            val pick = index.featured?.let { index.summary(it) }
            if (pick?.hook != null) return pick
            val moments = index.composers.flatMap { it.moments }
            return moments.firstOrNull { it.free && it.hook != null && !isRead(it.id) }
                ?: moments.firstOrNull { it.hook != null }
                ?: pick ?: moments.firstOrNull()
        }

    /** Settings › reset (iOS: alongside the quiz's reset). */
    fun resetRead() {
        read = emptySet()
        prefs.edit().remove(READ_KEY).apply()
    }

    private inline fun <T> decode(block: () -> T): T =
        try { block() } catch (e: ApiError) { throw e } catch (e: Exception) { throw ApiError.Decoding }

    private companion object {
        const val READ_KEY = "read"
        fun today(): String = LocalDate.now().toString()
    }
}
