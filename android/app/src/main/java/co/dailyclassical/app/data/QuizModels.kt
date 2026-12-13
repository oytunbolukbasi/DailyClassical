package co.dailyclassical.app.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.intOrNull

/**
 * GET /v1/quiz/today and /v1/quiz/day/:date (iOS Core/Models/Quiz.swift): five questions for one
 * day. Quick quizzes (GET /v1/quiz/quick) come as a bare question list and get no number.
 */
data class QuizDay(
    /** Days since the quiz launched, + 1 (the day of release is #1). */
    val number: Int,
    /** "YYYY-MM-DD". */
    val date: String,
    val questions: List<QuizQuestion>,
)

enum class QuizFormat { Four, Myth, Timeline, Portrait, Painting, Letter;
    companion object {
        fun of(raw: String): QuizFormat? = entries.firstOrNull { it.name.equals(raw, ignoreCase = true) }
    }
}

@Serializable
data class QuizOption(
    val text: String,
    val image: String? = null,
    /** The piece an option names (painting and timeline questions). */
    val piece: String? = null,
    /** Timeline items: the year shown once the order is revealed. */
    val year: Int? = null,
)

/** `answer` in the contract: an option index, "myth" / "fact", or the correct order (option indices, earliest first). */
sealed interface QuizAnswer {
    data class Index(val index: Int) : QuizAnswer
    data class Myth(val isMyth: Boolean) : QuizAnswer
    data class Order(val order: List<Int>) : QuizAnswer

    companion object {
        fun of(e: JsonElement): QuizAnswer? = when (e) {
            is JsonArray -> Order(e.mapNotNull { (it as? JsonPrimitive)?.intOrNull })
            is JsonPrimitive -> e.intOrNull?.let { Index(it) } ?: if (e.isString) Myth(e.content.lowercase() != "fact") else null
            else -> null
        }
    }
}

@Serializable
private data class QuizQuestionDto(
    val id: String,
    val format: String,
    val difficulty: String? = null,
    val prompt: String,
    val options: List<QuizOption> = emptyList(),
    val answer: JsonElement,
    val fact: String? = null,
    val verdict: String? = null,
    val image: String? = null,
    val clue: String? = null,
    val quote: String? = null,
    val links: List<String> = emptyList(),
    val piece: String? = null,
    val story: String? = null,
)

@Serializable
private data class QuizDayDto(val number: Int, val date: String, val questions: List<JsonElement> = emptyList())

data class QuizQuestion(
    val id: String,
    val format: QuizFormat,
    val difficulty: String?,
    val prompt: String,
    val options: List<QuizOption>,
    /** The answer in this copy's option order (remapped by [shuffled]). */
    val answer: QuizAnswer,
    /** The one-sentence "did you know" shown after answering. */
    val fact: String?,
    /** Myth questions: the verdict sentence ("Myth. The nickname is not his…"). */
    val verdict: String?,
    /** Portrait or painting. */
    val image: String?,
    /** Portrait questions: the hint under "Name the composer." */
    val clue: String?,
    /** Letter questions: the quoted line. */
    val quote: String?,
    /** Piece ids the question is about; the first one is the answer's "Open piece" link. */
    val links: List<String>,
    /** The scheduled piece the question was drawn from (questions 1–2 of the daily quiz), if any. */
    val piece: String?,
    /** A Serüven myth that tells the whole story (myth questions), if any. */
    val story: String?,
) {
    /** The option index that is right (four, letter, portrait, painting). */
    val correctIndex: Int? get() = (answer as? QuizAnswer.Index)?.index
    val isMythAnswer: Boolean? get() = (answer as? QuizAnswer.Myth)?.isMyth
    /** Timeline: option indices in the correct order. */
    val correctOrder: List<Int>
        get() = (answer as? QuizAnswer.Order)?.order?.takeIf { it.size == options.size } ?: options.indices.toList()

    /**
     * The options in a random order. Sources put most answers first, so the client shuffles; the
     * answer is remapped to the new positions.
     */
    fun shuffled(rng: QuizRandom): QuizQuestion {
        if (options.size <= 1) return this
        val perm = rng.shuffle(options.indices.toList())  // new position → old index
        val newIndex = perm.withIndex().associate { (new, old) -> old to new }
        val remapped = when (val a = answer) {
            is QuizAnswer.Index -> QuizAnswer.Index(newIndex[a.index] ?: a.index)
            is QuizAnswer.Order -> QuizAnswer.Order(a.order.map { newIndex[it] ?: it })
            is QuizAnswer.Myth -> a
        }
        return copy(options = perm.map { options[it] }, answer = remapped)
    }

    companion object {
        /** One question, or null if it doesn't decode or its format is unknown (lossy, like iOS LossyList). */
        fun decode(json: Json, e: JsonElement): QuizQuestion? = runCatching {
            val d = json.decodeFromJsonElement<QuizQuestionDto>(e)
            val format = QuizFormat.of(d.format) ?: return null
            val answer = QuizAnswer.of(d.answer) ?: return null
            QuizQuestion(d.id, format, d.difficulty, d.prompt, d.options, answer, d.fact, d.verdict, d.image, d.clue, d.quote,
                d.links, d.piece, d.story)
        }.getOrNull()
    }
}

object QuizDecoding {
    fun day(json: Json, text: String): QuizDay {
        val d = json.decodeFromString<QuizDayDto>(text)
        return QuizDay(d.number, d.date, d.questions.mapNotNull { QuizQuestion.decode(json, it) })
    }

    /** `{"questions": [...]}` or a bare list. */
    fun questions(json: Json, text: String): List<QuizQuestion> {
        val root = json.parseToJsonElement(text)
        val list = (root as? JsonObject)?.get("questions") as? JsonArray ?: root as? JsonArray ?: JsonArray(emptyList())
        return list.mapNotNull { QuizQuestion.decode(json, it) }
    }
}

/** Shuffling for quiz options: seeded per day and question, or random for quick rounds. */
interface QuizRandom {
    fun next(): ULong

    /** Uniform in 0 until [bound] (Swift's `next(upperBound:)`, Lemire's method). */
    fun next(bound: Int): Int {
        val ub = bound.toULong()
        var r = next()
        var (high, low) = mulFull(r, ub)
        if (low < ub) {
            val t = (0uL - ub) % ub
            while (low < t) {
                r = next()
                val m = mulFull(r, ub); high = m.first; low = m.second
            }
        }
        return high.toInt()
    }

    /** Fisher–Yates as Swift's `shuffled(using:)`, so a seed gives the same order as on iOS. */
    fun <T> shuffle(list: List<T>): List<T> {
        val a = list.toMutableList()
        var amount = a.size
        var current = 0
        while (amount > 1) {
            val random = next(amount)
            amount -= 1
            val j = current + random
            val tmp = a[current]; a[current] = a[j]; a[j] = tmp
            current += 1
        }
        return a
    }

    private fun mulFull(a: ULong, b: ULong): Pair<ULong, ULong> {
        val aLo = a and 0xFFFFFFFFuL; val aHi = a shr 32
        val bLo = b and 0xFFFFFFFFuL; val bHi = b shr 32
        val lolo = aLo * bLo
        val hilo = aHi * bLo
        val lohi = aLo * bHi
        val hihi = aHi * bHi
        val cross = (lolo shr 32) + (hilo and 0xFFFFFFFFuL) + lohi
        val high = hihi + (hilo shr 32) + (cross shr 32)
        val low = (cross shl 32) or (lolo and 0xFFFFFFFFuL)
        return high to low
    }
}

/** FNV-1a seeded splitmix64, 1:1 with iOS SeededGenerator: the same day shuffles the same way on every open. */
class SeededRandom(seed: String) : QuizRandom {
    private var state: ULong

    init {
        var h = 1469598103934665603uL
        for (b in seed.toByteArray(Charsets.UTF_8)) h = (h xor (b.toUByte().toULong())) * 1099511628211uL
        state = if (h == 0uL) 0x9E3779B97F4A7C15uL else h
    }

    override fun next(): ULong {
        state += 0x9E3779B97F4A7C15uL
        var z = state
        z = (z xor (z shr 30)) * 0xBF58476D1CE4E5B9uL
        z = (z xor (z shr 27)) * 0x94D049BB133111EBuL
        return z xor (z shr 31)
    }
}

object SystemQuizRandom : QuizRandom {
    private val r = java.security.SecureRandom()
    override fun next(): ULong = r.nextLong().toULong()
}

