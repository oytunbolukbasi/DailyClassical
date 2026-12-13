package co.dailyclassical.app.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

// Mirrors the API responses in backend/src/content/repository.ts (iOS: Core/Models/Piece.swift).
// Decoding is lenient: unknown keys are ignored and optional blocks default to null.

@Serializable
data class ComposerRef(val id: String, val name: String, val shortName: String)

@Serializable
data class Painting(
    val artist: String,
    val title: String,
    val yearLabel: String,
    val collection: String,
    val pairingNote: String? = null,
    val medium: String? = null,
    val imageUrl: String? = null,
    val thumbUrl: String? = null,
    val fullUrl: String? = null,
    val placeholderColor: String? = null,
    val creditLine: String? = null,
    val sourceUrl: String? = null,
    val width: Int? = null,
    val height: Int? = null,
)

@Serializable
data class Recording(
    val id: String,
    val role: String,
    val conductor: String? = null,
    val orchestra: String? = null,
    val label: String? = null,
    val recordedYear: String? = null,
    val releaseYear: Int? = null,
    val spotifyUrl: String? = null,
)

@Serializable
data class Piece(
    val id: String,
    val contentLocale: String,
    val composer: ComposerRef,
    val title: String,
    val catalogue: String? = null,
    val keyLabel: String? = null,
    val year: Int,
    val era: String,
    val form: String? = null,
    val durationMin: Int,
    val movementCount: Int,
    val hook: String,
    val painting: Painting? = null,
    /** The listening guide; decoded properly with the piece screen (phase 1, step 3). */
    val document: JsonObject? = null,
    val recordings: List<Recording> = emptyList(),
) {
    val referenceRecording: Recording? get() = recordings.firstOrNull { it.role == "reference" }

    /** Title with the catalogue number, as on iOS (Core/Text/Formatting.swift `headerTitle`). */
    val headerTitle: String
        get() {
            val c = catalogue ?: return title
            if (title.contains(c)) return title
            val i = title.indexOf(", “")
            return if (i >= 0) title.substring(0, i) + ", $c" + title.substring(i) else "$title, $c"
        }
}

@Serializable
data class TodayResponse(val date: String, val piece: Piece)

@Serializable
data class ScheduledDay(val day: String, val pieceId: String)

@Serializable
data class ScheduleResponse(val days: List<ScheduledDay> = emptyList())
