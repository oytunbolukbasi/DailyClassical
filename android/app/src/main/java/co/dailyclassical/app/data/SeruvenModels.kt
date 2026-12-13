package co.dailyclassical.app.data

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull

// Bestecinin Serüveni / The Composer's Journey / Lebenswege (1.7), 1:1 with iOS
// Core/Models/Seruven.swift. Decoding is lossy like iOS: a broken moment, myth or card is
// dropped, not the whole response; image fields may be the API's object or a bare URL string.

/** An image from the API: `{ url, thumbUrl, width, height, placeholderColor }` (+ credit on card images). */
data class SeruvenImage(
    val url: String,
    val thumbUrl: String? = null,
    val placeholderColor: String? = null,
    val credit: String? = null,
    val licenseUrl: String? = null,
)

/** A myth's composer: the API sends the id as a string; older shapes an object. */
data class SeruvenRef(val id: String, val name: String)

/** GET /v1/seruven: composers with their moments in chronological order, the myths and the featured moment. */
data class SeruvenIndex(
    val composers: List<SeruvenComposer>,
    val myths: List<SeruvenSummary>,
    val featured: String?,
) {
    /** Every moment and myth by id. */
    fun summary(id: String): SeruvenSummary? {
        for (c in composers) c.moments.firstOrNull { it.id == id }?.let { return it }
        return myths.firstOrNull { it.id == id }
    }

    fun composerOf(momentId: String): SeruvenComposer? = composers.firstOrNull { c -> c.moments.any { it.id == momentId } }

    /** The moment told after [id] (the same composer's next one, chronologically; myths in order). */
    fun next(after: String): SeruvenSummary? {
        composerOf(after)?.let { c ->
            val i = c.moments.indexOfFirst { it.id == after }
            return c.moments.getOrNull(i + 1)
        }
        val i = myths.indexOfFirst { it.id == after }
        return if (i >= 0) myths.getOrNull(i + 1) else null
    }

    /** Moments and myths whose "Listen now" card is [pieceId] (the piece page's bridge). */
    fun stories(pieceId: String): List<SeruvenSummary> =
        composers.flatMap { it.moments }.filter { it.piece == pieceId } + myths.filter { it.piece == pieceId }

    companion object {
        fun parse(text: String, json: Json): SeruvenIndex {
            val o = json.parseToJsonElement(text) as? JsonObject ?: throw ApiError.Decoding
            return SeruvenIndex(
                composers = o.lossy("composers") { SeruvenComposer.from(it) },
                myths = o.lossy("myths") { SeruvenSummary.from(it) },
                featured = o.str("featured"),
            )
        }
    }
}

data class SeruvenComposer(
    val id: String,
    val name: String,
    val shortName: String?,
    val birthYear: Int?,
    val deathYear: Int?,
    val portrait: SeruvenImage?,
    val moments: List<SeruvenSummary>,
) {
    companion object {
        internal fun from(e: JsonElement): SeruvenComposer {
            val o = e as JsonObject
            return SeruvenComposer(
                id = o.req("id"), name = o.req("name"), shortName = o.str("shortName"),
                birthYear = o.int("birthYear"), deathYear = o.int("deathYear"),
                portrait = seruvenImage(o["portrait"]),
                moments = o.lossy("moments") { SeruvenSummary.from(it) },
            )
        }
    }
}

/** A moment or myth as listed (no cards). */
data class SeruvenSummary(
    val id: String,
    val title: String,
    /** "Heiligenstadt, near Vienna · 6 October 1802"; myths have none. */
    val place: String?,
    val year: Int?,
    val free: Boolean,
    /** The hook illustration (9:16). */
    val hook: SeruvenImage?,
    val cardCount: Int?,
    /** The piece of the "Listen now" card (null until published). */
    val piece: String?,
    /** Myths: the composer the story is about. */
    val composer: SeruvenRef?,
) {
    val isMyth: Boolean get() = id.startsWith("myth-")

    /** "Heiligenstadt, 1802": the first place name and the year (Discover tile, strips, next row). */
    val shortPlace: String?
        get() {
            val first = placeName
            return when {
                !first.isNullOrEmpty() && year != null -> "$first, $year"
                !first.isNullOrEmpty() -> first
                year != null -> year.toString()
                else -> null
            }
        }

    /** "Heiligenstadt": the place before the date (lists). */
    val placeName: String? get() = place?.split(" · ")?.first()?.split(",")?.first()?.trim()

    companion object {
        internal fun from(e: JsonElement): SeruvenSummary {
            val o = e as JsonObject
            return SeruvenSummary(
                id = o.req("id"), title = o.req("title"), place = o.str("place"), year = o.int("year"),
                free = o.bool("free") ?: false, hook = seruvenImage(o["hook"]), cardCount = o.int("cardCount"),
                piece = o.str("piece"), composer = seruvenRef(o["composer"], null),
            )
        }

        fun of(m: SeruvenMoment) = SeruvenSummary(
            id = m.id, title = m.title, place = m.place, year = m.year, free = m.free, hook = m.hook,
            cardCount = m.cards.size, piece = m.listenPiece, composer = m.composer,
        )
    }
}

/** GET /v1/seruven/:id: a moment or myth with its cards. */
data class SeruvenMoment(
    val id: String,
    val title: String,
    val place: String?,
    /** [place] in display caps from the API, foreign names with a plain I in Turkish. */
    val placeCaps: String?,
    val year: Int?,
    val free: Boolean,
    val hook: SeruvenImage?,
    val composer: SeruvenRef?,
    /** The API's cards minus a "Listen now" card whose piece isn't published yet (a dead end). */
    val cards: List<SeruvenCard>,
) {
    val isMyth: Boolean get() = id.startsWith("myth-")
    val listenPiece: String? get() = cards.firstOrNull { it.kind == SeruvenCard.Kind.Listen }?.piece

    companion object {
        fun parse(text: String, json: Json): SeruvenMoment {
            val o = json.parseToJsonElement(text) as? JsonObject ?: throw ApiError.Decoding
            return SeruvenMoment(
                id = o.req("id"), title = o.req("title"), place = o.str("place"), placeCaps = o.str("placeCaps"),
                year = o.int("year"), free = o.bool("free") ?: false, hook = seruvenImage(o["hook"]),
                composer = seruvenRef(o["composer"], o.str("composerName")),
                cards = o.lossy("cards") { SeruvenCard.from(it) }
                    .filter { it.kind != SeruvenCard.Kind.Listen || it.piece != null },
            )
        }
    }
}

data class SeruvenCard(
    val kind: Kind,
    val text: String? = null,
    /** D documented · P probable · L legend (legend cards carry a "Legend" tag). */
    val status: String? = null,
    val image: SeruvenImage? = null,
    /** Quote cards: the original-language line and who said it, where. */
    val original: String? = null,
    val attribution: String? = null,
    /** Verdict cards: myth | fact | half | unknown, and its localized label. */
    val verdict: String? = null,
    val label: String? = null,
    /** Listen cards: null until the piece is published. */
    val piece: String? = null,
    /** Sources cards. */
    val items: List<String>? = null,
) {
    enum class Kind(val key: String) {
        Hook("hook"), Text("text"), Quote("quote"), Archive("archive"),
        Listen("listen"), Sources("sources"), Claim("claim"), Verdict("verdict");

        companion object {
            fun of(key: String?): Kind? = entries.firstOrNull { it.key == key }
        }
    }

    companion object {
        internal fun from(e: JsonElement): SeruvenCard {
            val o = e as JsonObject
            return SeruvenCard(
                kind = Kind.of(o.str("kind")) ?: throw ApiError.Decoding,
                text = o.str("text"), status = o.str("status"), image = seruvenImage(o["image"]),
                original = o.str("original"), attribution = o.str("attribution"),
                verdict = o.str("verdict"), label = o.str("label"), piece = o.str("piece"),
                items = (o["items"] as? JsonArray)?.mapNotNull { (it as? JsonPrimitive)?.takeIf { p -> p.isString }?.content },
            )
        }
    }
}

// MARK: - Lenient JSON helpers

private fun JsonObject.str(key: String): String? = (this[key] as? JsonPrimitive)?.takeIf { it.isString }?.contentOrNull
private fun JsonObject.req(key: String): String = str(key) ?: throw ApiError.Decoding
private fun JsonObject.int(key: String): Int? = (this[key] as? JsonPrimitive)?.intOrNull
private fun JsonObject.bool(key: String): Boolean? = (this[key] as? JsonPrimitive)?.booleanOrNull

private fun <T> JsonObject.lossy(key: String, decode: (JsonElement) -> T): List<T> =
    (this[key] as? JsonArray)?.mapNotNull { runCatching { decode(it) }.getOrNull() } ?: emptyList()

private fun seruvenImage(e: JsonElement?): SeruvenImage? = when (e) {
    is JsonObject -> e.str("url")?.takeIf { it.startsWith("http") }?.let {
        SeruvenImage(it, e.str("thumbUrl"), e.str("placeholderColor"), e.str("credit"), e.str("licenseUrl") ?: e.str("license_url"))
    }
    is JsonPrimitive -> e.takeIf { it.isString }?.content?.takeIf { it.startsWith("http") }?.let { SeruvenImage(it) }
    else -> null
}

private fun seruvenRef(e: JsonElement?, name: String?): SeruvenRef? = when (e) {
    is JsonObject -> e.str("id")?.let { SeruvenRef(it, name ?: e.str("name") ?: "") }
    is JsonPrimitive -> e.takeIf { it.isString }?.content?.let { SeruvenRef(it, name ?: "") }
    else -> null
}
