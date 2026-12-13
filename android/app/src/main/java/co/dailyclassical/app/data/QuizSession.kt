package co.dailyclassical.app.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** What the quiz screen plays: today's quiz, a quick round, or a finished day's answers ("Review answers"). */
sealed interface QuizLaunch {
    data object Daily : QuizLaunch
    data object Quick : QuizLaunch
    data class Review(val date: String) : QuizLaunch

    val kind: QuizKind get() = if (this == Quick) QuizKind.Quick else QuizKind.Daily
}

/**
 * One round in play (iOS QuizSession): the questions (options shuffled, seeded by day and question
 * so a resumed quiz shows the same order), the answers given and where the reader is.
 */
class QuizSession(val launch: QuizLaunch) {
    enum class Stage { Loading, Failed, Intro, Question, Result }

    var stage by mutableStateOf(Stage.Loading)
        private set
    var number by mutableStateOf<Int?>(null)
        private set
    var date by mutableStateOf(java.time.LocalDate.now().toString())
        private set
    var questions by mutableStateOf<List<QuizQuestion>>(emptyList())
        private set
    private val answers = mutableStateMapOf<String, QuizGiven>()
    var index by mutableStateOf(0)
    /** Portrait: wrong guesses so far on the current question (final once right or the third miss). */
    private val missesInPlay = mutableStateMapOf<String, List<Int>>()
    /** Timeline: the reader's order so far (option indices, top first). */
    private val orders = mutableStateMapOf<String, List<Int>>()

    val isReview: Boolean get() = launch is QuizLaunch.Review
    val current: QuizQuestion? get() = questions.getOrNull(index)

    fun answer(q: QuizQuestion): QuizGiven? = answers[q.id]
    fun order(q: QuizQuestion): List<Int> = orders[q.id] ?: q.options.indices.toList()

    /**
     * `language` is the app's current language: the store may still hold (or be loading) another
     * language's quiz right after a switch or a cold launch from a link.
     */
    suspend fun load(store: QuizStore, language: String) {
        stage = Stage.Loading
        val cached = if (store.language == language) (store.today as? Load.Loaded)?.value else null
        try {
            val day: QuizDay = when (launch) {
                QuizLaunch.Daily -> cached?.takeIf { it.date == store.todayKey } ?: store.fetchToday(language)
                is QuizLaunch.Review -> cached?.takeIf { it.date == launch.date } ?: store.fetchDay(launch.date, language)
                QuizLaunch.Quick -> QuizDay(0, store.todayKey, store.fetchQuick(5, language))
            }
            number = if (launch == QuizLaunch.Quick) null else day.number
            date = day.date
            questions = day.questions.map { q ->
                if (launch == QuizLaunch.Quick) q.shuffled(SystemQuizRandom) else q.shuffled(SeededRandom("${day.date}-${q.id}"))
            }
            answers.clear()
            answers.putAll(store.given(launch.kind, date))
            for (q in questions) {
                if (q.format != QuizFormat.Timeline || orders[q.id] != null) continue
                // Never start in the right order.
                var o = q.options.indices.toList()
                if (o == q.correctOrder) o = o.reversed()
                orders[q.id] = answers[q.id]?.order ?: o
            }
            if (isReview) {
                index = 0
                stage = Stage.Question
            } else {
                val first = questions.indexOfFirst { !isAnswered(it) }
                if (first >= 0) {
                    index = first
                    stage = if (answers.isEmpty()) Stage.Intro else Stage.Question
                } else {
                    // All answered but never finished (the app closed on the last answer).
                    if (!store.isCompleted(launch.kind, date)) store.complete(launch.kind, number, date, marks, answers.toMap())
                    stage = Stage.Result
                }
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            stage = Stage.Failed
        }
    }

    fun start() { stage = Stage.Question }

    // MARK: Answering

    fun isAnswered(q: QuizQuestion): Boolean {
        val a = answers[q.id] ?: return false
        return a.choice != null || a.order != null || a.myth != null
    }

    fun misses(q: QuizQuestion): List<Int> = answers[q.id]?.misses ?: missesInPlay[q.id] ?: emptyList()

    /** An option tapped (four, letter, painting, portrait). A wrong portrait guess opens the picture a little more, up to three guesses. */
    fun choose(option: Int, store: QuizStore) {
        val q = current ?: return
        if (isAnswered(q)) return
        if (q.format == QuizFormat.Portrait && option != q.correctIndex) {
            val m = missesInPlay[q.id] ?: emptyList()
            if (option in m) return
            val next = m + option
            missesInPlay[q.id] = next
            if (next.size < 3) return
            commit(QuizGiven(choice = option, misses = next.dropLast(1)), q, store)
            return
        }
        commit(QuizGiven(choice = option, misses = missesInPlay[q.id] ?: emptyList()), q, store)
    }

    fun answerMyth(isMyth: Boolean, store: QuizStore) {
        val q = current ?: return
        if (isAnswered(q)) return
        commit(QuizGiven(myth = isMyth), q, store)
    }

    fun confirmOrder(store: QuizStore) {
        val q = current ?: return
        if (isAnswered(q)) return
        commit(QuizGiven(order = order(q)), q, store)
    }

    fun move(q: QuizQuestion, from: Int, to: Int) {
        val o = orders[q.id]?.toMutableList() ?: return
        if (from !in o.indices || to !in o.indices) return
        val t = o[from]; o[from] = o[to]; o[to] = t
        orders[q.id] = o
    }

    private fun commit(given: QuizGiven, q: QuizQuestion, store: QuizStore) {
        answers[q.id] = given
        store.record(given, q.id, launch.kind, date)
    }

    /** '1' right first time, 'h' a portrait found on guess 2 or 3, '0' missed; null if unanswered. */
    fun mark(q: QuizQuestion): Char? {
        val a = answers[q.id] ?: return null
        if (!isAnswered(q)) return null
        return when (q.format) {
            QuizFormat.Myth -> if (a.myth == q.isMythAnswer) '1' else '0'
            QuizFormat.Timeline -> if (a.order == q.correctOrder) '1' else '0'
            QuizFormat.Portrait -> if (a.choice != q.correctIndex) '0' else if (a.misses.isEmpty()) '1' else 'h'
            else -> if (a.choice == q.correctIndex) '1' else '0'
        }
    }

    val marks: String get() = questions.map { mark(it) ?: '0' }.joinToString("")
    val score: Int get() = marks.count { it != '0' }

    /** "Next question" / "See result". */
    fun next(store: QuizStore) {
        when {
            index + 1 < questions.size -> index += 1
            isReview -> stage = Stage.Result
            else -> {
                store.complete(launch.kind, number, date, marks, answers.toMap())
                stage = Stage.Result
            }
        }
    }
}
