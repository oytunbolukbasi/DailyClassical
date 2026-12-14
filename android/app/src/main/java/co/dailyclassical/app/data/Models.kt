package co.dailyclassical.app.data

import kotlinx.serialization.Serializable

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
    val licenseUrl: String? = null,
    val sourceUrl: String? = null,
    val width: Int? = null,
    val height: Int? = null,
    val rightsStatus: String = "public_domain",
)

@Serializable
data class Recording(
    val id: String,
    val role: String,
    val conductor: String? = null,
    val orchestra: String? = null,
    val soloists: List<Soloist> = emptyList(),
    val chorus: String? = null,
    val label: String? = null,
    val recordedYear: String? = null,
    val releaseYear: Int? = null,
    val spotifyUrl: String? = null,
) {
    @Serializable
    data class Soloist(val name: String, val role: String = "")

    /** Named before the conductor: a concerto's soloist, a sonata's player (not a symphony's quartet). */
    val leadSoloists: List<Soloist> get() = if (soloists.size <= 2) soloists else emptyList()

    /** "Teodor Currentzis, musicAeterna" */
    val performers: String get() = (leadSoloists.map { it.name } + listOfNotNull(conductor, orchestra)).joinToString(", ")

    val displayYear: String? get() = releaseYear?.toString() ?: recordedYear

    /** "Currentzis, musicAeterna (Sony Classical, 2017)"; people by surname unless [fullNames]. */
    fun citation(fullNames: Boolean = false): String {
        val name = { n: String -> if (fullNames) n else n.split(" ").last() }
        val who = (leadSoloists.map { name(it.name) } + listOfNotNull(conductor?.let(name), orchestra)).joinToString(", ")
        val meta = listOfNotNull(label, displayYear).joinToString(", ")
        return if (meta.isEmpty()) who else "$who ($meta)"
    }
}

@Serializable
data class PieceDocument(
    val bigPicture: BigPicture = BigPicture(),
    val movements: List<Movement> = emptyList(),
    val threads: List<PieceThread> = emptyList(),
) {
    @Serializable
    data class BigPicture(val facts: List<String> = emptyList(), val inOneLine: String? = null)
}

@Serializable
data class Movement(
    val index: Int,
    val numeral: String,
    val heading: String,
    val title: String? = null,
    val tempo: String? = null,
    val key: String? = null,
    val metre: String? = null,
    val durationSec: Int? = null,
    val durationApprox: Boolean = false,
    val summary: String? = null,
    val mainIdeas: List<MainIdea> = emptyList(),
    val stops: List<ListeningStop> = emptyList(),
    val notice: List<String> = emptyList(),
    val notes: List<Note> = emptyList(),
) {
    /** Its title (Berlioz, Mahler) or tempo marking. */
    val displayHeading: String get() = title ?: tempo ?: heading

    fun metaLine(includeDuration: Boolean): String {
        val parts = mutableListOf<String>()
        if (title != null && tempo != null) parts += tempo
        key?.let { parts += it }
        metre?.let { parts += it }
        if (includeDuration && durationSec != null) parts += clock(durationSec)
        return parts.joinToString(" · ")
    }
}

@Serializable
data class MainIdea(val name: String? = null, val description: String)

@Serializable
data class ListeningStop(
    val startSec: Int? = null,
    val endSec: Int? = null,
    val approximate: Boolean = true,
    val label: String? = null,
    val hear: String,
    val happening: String = "",
)

@Serializable
data class Note(val title: String, val body: String)

@Serializable
data class PieceThread(val title: String? = null, val body: String)

/** "4:30", "1:02:05" */
fun clock(seconds: Int): String {
    val h = seconds / 3600; val m = (seconds % 3600) / 60; val s = seconds % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
}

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
    val document: PieceDocument = PieceDocument(),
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

@Serializable
data class PieceSummary(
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
    val publishDate: String? = null,
)

@Serializable
data class PiecesResponse(val pieces: List<PieceSummary> = emptyList())

@Serializable
data class Composer(
    val id: String,
    val name: String,
    val shortName: String,
    val birthYear: Int? = null,
    val deathYear: Int? = null,
    val era: String? = null,
    val nationality: String? = null,
    val facts: List<Fact> = emptyList(),
    val bio: String? = null,
    val birthday: String? = null,
    /** TR "Mozart’ın", DE "Mozarts": for "… doğum günü" / "… Geburtstag". */
    val shortGenitive: String? = null,
    val portrait: Portrait? = null,
) {
    @Serializable
    data class Fact(val label: String, val value: String)

    @Serializable
    data class Portrait(
        val imageUrl: String? = null,
        val thumbUrl: String? = null,
        val fullUrl: String? = null,
        val placeholderColor: String? = null,
        val creditLine: String? = null,
        val focalY: Double? = null,
        val artist: String = "",
        val title: String = "",
        val year: String? = null,
        val collection: String? = null,
        val license: String? = null,
    )
}

@Serializable
data class ComposersResponse(val composers: List<Composer> = emptyList())

@Serializable
data class GlossaryTerm(val id: String, val term: String, val short: String? = null, val definition: String)

@Serializable
data class GlossaryResponse(val terms: List<GlossaryTerm> = emptyList())
