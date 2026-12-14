package co.dailyclassical.app.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalDate
import java.util.Locale

sealed interface Load<out T> {
    data object Loading : Load<Nothing>
    data class Loaded<T>(val value: T) : Load<T>
    data class Failed(val error: ApiError) : Load<Nothing>
}

/** Today's piece and the published days (iOS: Core/Networking/ContentStore.swift). */
class ContentRepository(val api: ApiClient) {
    private val _today = MutableStateFlow<Load<Piece>>(Load.Loading)
    val today: StateFlow<Load<Piece>> = _today
    private val _days = MutableStateFlow<List<ScheduledDay>>(emptyList())
    val days: StateFlow<List<ScheduledDay>> = _days
    private val pieces = mutableMapOf<String, Piece>()

    /** The content language: the app's language if we have content in it, else English. */
    val language: String
        get() {
            val l = Locale.getDefault().language
            return if (l in setOf("en", "tr", "de")) l else "en"
        }

    val todayDay: String get() = dayOverride ?: LocalDate.now().toString()

    /** Debug builds only: the day Today shows, for store screenshots (`adb shell am start … --es shotDay 2026-10-08`). */
    var dayOverride: String? = null

    private var loadedLanguage: String? = null

    /** After a language change (the activity is recreated), drop content in the old language. */
    suspend fun ensureLanguage() {
        if (loadedLanguage == null || loadedLanguage == language) return
        pieces.clear()
        _library.value = Load.Loading
        reload()
    }

    suspend fun reload() {
        loadedLanguage = language
        _today.value = Load.Loading
        try {
            val r = api.today(todayDay, language)
            pieces[r.piece.id] = r.piece
            _today.value = Load.Loaded(r.piece)
        } catch (e: ApiError) {
            _today.value = Load.Failed(e)
            return
        }
        try { _days.value = api.schedule(todayDay, language) } catch (_: ApiError) {}
        loadCatalog()
    }

    private val _library = MutableStateFlow<Load<List<PieceSummary>>>(Load.Loading)
    /** Published pieces, newest first (the Library). */
    val library: StateFlow<Load<List<PieceSummary>>> = _library
    private val _composers = MutableStateFlow<Map<String, Composer>>(emptyMap())
    val composers: StateFlow<Map<String, Composer>> = _composers
    private val _glossary = MutableStateFlow<Map<String, GlossaryTerm>>(emptyMap())
    val glossary: StateFlow<Map<String, GlossaryTerm>> = _glossary

    /** Library, composers and glossary: loaded once after Today, refreshed by [loadCatalog]. */
    suspend fun loadCatalog() = kotlinx.coroutines.coroutineScope {
        launch { try { _library.value = Load.Loaded(api.pieces(language)) } catch (e: ApiError) { if (_library.value !is Load.Loaded) _library.value = Load.Failed(e) } }
        launch { try { _composers.value = api.composers(language).associateBy { it.id } } catch (_: ApiError) {} }
        launch { try { _glossary.value = api.glossary(language).associateBy { it.id } } catch (_: ApiError) {} }
    }

    fun cached(id: String): Piece? = pieces[id]

    suspend fun piece(id: String): Piece = pieces[id] ?: api.piece(id, language).also { pieces[id] = it }
}
