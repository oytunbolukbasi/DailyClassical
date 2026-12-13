package co.dailyclassical.app.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * One answered question, enough to show it again ("Review answers") and to resume a quiz left
 * halfway. Indices refer to the shuffled option order, which is seeded and so the same on every open.
 */
@Serializable
data class QuizGiven(
    val choice: Int? = null,
    val order: List<Int>? = null,
    val myth: Boolean? = null,
    /** Portrait questions: the wrong guesses before the last one. */
    val misses: List<Int> = emptyList(),
)

/**
 * How a quiz is being played: today's (counts for the streak) or a quick round (Premium; it doesn't
 * touch the streak). The archive was dropped on iOS on 13 Dec.
 */
enum class QuizKind(val raw: String) { Daily("daily"), Quick("quick") }

@Serializable
data class QuizDayResult(
    val number: Int,
    /** One character per question: "1" right first time, "h" portrait found on guess 2 or 3 (still right), "0" missed. */
    val marks: String,
    val answers: Map<String, QuizGiven> = emptyMap(),
) {
    val score: Int get() = marks.count { it != '0' }
}

/** The reader's quiz history, on this device only (no server sync, as on iOS 1.7). */
@Serializable
data class QuizProgress(
    /** Daily quizzes by "YYYY-MM-DD". */
    val daily: Map<String, QuizDayResult> = emptyMap(),
    /** Answers so far in a quiz left halfway, by "<kind>-<date>". */
    val inProgress: Map<String, Map<String, QuizGiven>> = emptyMap(),
    val quickPlayed: Int = 0,
    val quickCorrect: Int = 0,
    val streak: Int = 0,
    val longest: Int = 0,
    /** The last day the streak counted (a completed daily quiz). */
    val lastStreakDay: String? = null,
)

/**
 * Daily Quiz state for the app (iOS QuizStore): today's quiz, the streak and the stats, kept in the
 * "quiz" SharedPreferences. Streak rules: only a completed daily quiz counts, and a missed day
 * starts it again; no penalty copy anywhere. Observable from Compose.
 */
class QuizStore(context: Context, val api: ApiClient) {
    private val sp = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Today's quiz; null before the first [reload]. */
    var today by mutableStateOf<Load<QuizDay>?>(null)
        private set
    var progress by mutableStateOf(read(sp) ?: QuizProgress())
        private set
    var language = "en"
        private set

    suspend fun reload(language: String) {
        this.language = language
        val current = (today as? Load.Loaded)?.value
        if (current == null) today = Load.Loading
        today = try {
            Load.Loaded(fetchToday(language))
        } catch (e: ApiError) {
            if (current == null) Load.Failed(e) else Load.Loaded(current)
        }
    }

    /** Reloads when the calendar day has turned since the last load (call on resume). */
    suspend fun refreshIfNewDay(language: String = this.language) {
        val t = (today as? Load.Loaded)?.value
        if (t != null && t.date == todayKey && language == this.language) return
        reload(language)
    }

    // MARK: Fetching (GET /v1/quiz/…; cached like the other content routes, so a loaded quiz opens offline)

    suspend fun fetchToday(language: String): QuizDay {
        val day = todayKey
        return decode { QuizDecoding.day(api.json, api.getText("v1/quiz/today", mapOf("date" to day), language, "quiz-$day")) }
    }

    /** One day's quiz ("Review answers"). */
    suspend fun fetchDay(day: String, language: String): QuizDay =
        decode { QuizDecoding.day(api.json, api.getText("v1/quiz/day/$day", emptyMap(), language, "quiz-$day")) }

    /** Random pool questions for a quick quiz (Premium). */
    suspend fun fetchQuick(count: Int, language: String): List<QuizQuestion> =
        decode { QuizDecoding.questions(api.json, api.getText("v1/quiz/quick", mapOf("count" to count.toString()), language, "quiz-quick")) }

    private inline fun <T> decode(block: () -> T): T = try { block() }
        catch (e: ApiError) { throw e } catch (e: kotlinx.coroutines.CancellationException) { throw e } catch (e: Exception) { throw ApiError.Decoding }

    // MARK: Today

    val todayKey: String get() = LocalDate.now().toString()
    val todayResult: QuizDayResult? get() = progress.daily[todayKey]
    val isTodayDone: Boolean get() = todayResult != null

    /** The streak as it stands now: alive if it counted today or yesterday. */
    val currentStreak: Int
        get() {
            val last = progress.lastStreakDay ?: return 0
            return if (days(last, todayKey) <= 1) progress.streak else 0
        }

    /** Today's quiz still waits and the streak lives on it. */
    val streakWaitsToday: Boolean get() = !isTodayDone && currentStreak > 0

    // MARK: Answers

    fun given(kind: QuizKind, date: String): Map<String, QuizGiven> = when (kind) {
        QuizKind.Daily -> progress.daily[date]?.answers ?: progress.inProgress["daily-$date"] ?: emptyMap()
        QuizKind.Quick -> emptyMap()
    }

    fun isCompleted(kind: QuizKind, date: String): Boolean = kind == QuizKind.Daily && progress.daily[date] != null

    fun result(kind: QuizKind, date: String): QuizDayResult? = if (kind == QuizKind.Daily) progress.daily[date] else null

    fun record(given: QuizGiven, questionId: String, kind: QuizKind, date: String) {
        if (kind == QuizKind.Quick) return
        val key = "${kind.raw}-$date"
        val answers = (progress.inProgress[key] ?: emptyMap()) + (questionId to given)
        progress = progress.copy(inProgress = progress.inProgress + (key to answers))
        save()
    }

    /** A finished round: the daily one counts for the streak. */
    fun complete(kind: QuizKind, number: Int?, date: String, marks: String, answers: Map<String, QuizGiven>) {
        val result = QuizDayResult(number ?: 0, marks, answers)
        var p = progress
        when (kind) {
            QuizKind.Daily -> {
                if (p.daily[date] != null) return
                p = countStreak(p.copy(daily = p.daily + (date to result)), date)
            }
            QuizKind.Quick -> p = p.copy(quickPlayed = p.quickPlayed + 1, quickCorrect = p.quickCorrect + result.score)
        }
        progress = p.copy(inProgress = p.inProgress - "${kind.raw}-$date")
        save()
    }

    private fun countStreak(p: QuizProgress, day: String): QuizProgress {
        val last = p.lastStreakDay
        val streak = if (last != null) {
            val gap = days(last, day)
            if (gap <= 0) return p
            if (gap == 1L) p.streak + 1 else 1
        } else 1
        return p.copy(streak = streak, lastStreakDay = day, longest = maxOf(p.longest, streak))
    }

    // MARK: Stats (R4)

    val playedCount: Int get() = progress.daily.size + progress.quickPlayed

    /** Share of questions answered right, 0–1; null before the first quiz. */
    val correctRate: Double?
        get() {
            val rounds = progress.daily.values
            val asked = rounds.sumOf { it.marks.length } + progress.quickPlayed * 5
            if (asked == 0) return null
            val right = rounds.sumOf { it.score } + progress.quickCorrect
            return right.toDouble() / asked
        }

    /** The last seven days, oldest first: the day and its score, or null for no quiz. */
    fun lastSevenDays(): List<Pair<String, Int?>> {
        val today = LocalDate.now()
        return (6 downTo 0).map { back ->
            val key = today.minusDays(back.toLong()).toString()
            key to progress.daily[key]?.score
        }
    }

    // MARK: Test builds

    fun resetToday() {
        progress = progress.copy(daily = progress.daily - todayKey, inProgress = progress.inProgress - "daily-$todayKey")
        save()
    }

    fun resetAll() {
        progress = QuizProgress()
        save()
    }

    // MARK: Plumbing

    private fun save() {
        sp.edit().putString(KEY, JSON.encodeToString(QuizProgress.serializer(), progress)).apply()
    }

    companion object {
        /** SharedPreferences file shared with [co.dailyclassical.app.reminder.QuizReminder]. */
        const val PREFS = "quiz"
        private const val KEY = "progress"
        private val JSON = Json { ignoreUnknownKeys = true }

        private fun read(sp: android.content.SharedPreferences): QuizProgress? =
            sp.getString(KEY, null)?.let { runCatching { JSON.decodeFromString(QuizProgress.serializer(), it) }.getOrNull() }

        private fun stored(context: Context) = read(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE))

        /** For the quiz reminder and the deep link: whether `day`'s daily quiz is done. */
        fun isDone(context: Context, day: String): Boolean = stored(context)?.daily?.get(day) != null

        /** For the quiz reminder: the streak still alive on `day` (before that day's quiz). */
        fun storedStreak(context: Context, day: String): Int {
            val p = stored(context) ?: return 0
            val last = p.lastStreakDay ?: return 0
            return if (days(last, day) <= 1) p.streak else 0
        }

        fun days(from: String, to: String): Long = runCatching {
            ChronoUnit.DAYS.between(LocalDate.parse(from), LocalDate.parse(to))
        }.getOrDefault(0)
    }
}
