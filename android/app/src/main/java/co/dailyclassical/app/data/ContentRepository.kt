package co.dailyclassical.app.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalDate
import java.util.Locale

sealed interface Load<out T> {
    data object Loading : Load<Nothing>
    data class Loaded<T>(val value: T) : Load<T>
    data class Failed(val error: ApiError) : Load<Nothing>
}

/** Today's piece and the published days (iOS: Core/Networking/ContentStore.swift). */
class ContentRepository(private val api: ApiClient) {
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

    val todayDay: String get() = LocalDate.now().toString()

    suspend fun reload() {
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
    }

    fun cached(id: String): Piece? = pieces[id]

    suspend fun piece(id: String): Piece = pieces[id] ?: api.piece(id, language).also { pieces[id] = it }
}
