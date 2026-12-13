import Foundation
import Observation

/// What the quiz cover plays: today's quiz, a quick round, or a finished day's answers
/// ("Review answers").
enum QuizLaunch: Hashable, Identifiable {
    case daily
    case quick
    case review(String)

    var id: String {
        switch self {
        case .daily: "daily"
        case .quick: "quick"
        case .review(let d): "review-\(d)"
        }
    }

    var kind: QuizKind {
        switch self {
        case .daily: .daily
        case .quick: .quick
        case .review: .daily
        }
    }
}

/// One round in play: the questions (options shuffled, seeded by day and question so a resumed
/// quiz shows the same order), the answers given and where the reader is.
@Observable
final class QuizSession {
    enum Stage: Equatable { case loading, failed, intro, question, result }

    let launch: QuizLaunch
    private(set) var stage: Stage = .loading
    private(set) var number: Int?
    private(set) var date = APIClient.day()
    private(set) var questions: [QuizQuestion] = []
    private(set) var answers: [String: QuizGiven] = [:]
    var index = 0
    /// Portrait: wrong guesses so far on the current question (final once right or the third miss).
    private(set) var misses: [String: [Int]] = [:]
    /// Timeline: the reader's order so far (option indices, top first).
    var orders: [String: [Int]] = [:]

    init(launch: QuizLaunch) { self.launch = launch }

    var isReview: Bool { if case .review = launch { true } else { false } }
    var current: QuizQuestion? { questions.indices.contains(index) ? questions[index] : nil }

    /// `language` is the app's current language: the store may still hold (or be loading) another
    /// language's quiz right after a switch or a cold launch from a link.
    func load(store: QuizStore, language: String) async {
        stage = .loading
        let cached = store.language == language ? store.today.value : nil
        do {
            let day: QuizDay
            switch launch {
            case .daily:
                if let t = cached, t.date == APIClient.day() { day = t } else { day = try await store.source.today(language) }
            case .review(let d):
                if let t = cached, t.date == d { day = t } else { day = try await store.source.day(d, language) }
            case .quick:
                let qs = try await store.source.quick(5, language)
                day = QuizDay(number: 0, date: APIClient.day(), questions: qs)
            }
            number = launch == .quick ? nil : day.number
            date = day.date
            questions = day.questions.map { q in
                if launch == .quick {
                    var g = SystemRandomNumberGenerator()
                    return q.shuffled(using: &g)
                }
                var g = SeededGenerator(seed: "\(day.date)-\(q.id)")
                return q.shuffled(using: &g)
            }
            answers = store.given(launch.kind, date: date)
            for q in questions where q.format == .timeline && orders[q.id] == nil {
                // Never start in the right order.
                var o = Array(q.options.indices)
                if o == q.shuffledCorrectOrder { o.reverse() }
                orders[q.id] = answers[q.id]?.order ?? o
            }
            if isReview {
                index = 0
                stage = .question
            } else if let first = questions.firstIndex(where: { !isAnswered($0) }) {
                index = first
                stage = answers.isEmpty ? .intro : .question
            } else {
                // All answered but never finished (the app closed on the last answer).
                if !store.isCompleted(launch.kind, date: date) {
                    store.complete(kind: launch.kind, number: number, date: date, marks: marks, answers: answers)
                }
                stage = .result
            }
        } catch {
            stage = .failed
        }
    }

    func start() {
        Analytics.shared.quizStart(number: number, kind: launch.kind == .quick ? .quick : launch.kind)
        stage = .question
    }

    // MARK: Answering

    func isAnswered(_ q: QuizQuestion) -> Bool {
        guard let a = answers[q.id] else { return false }
        return a.choice != nil || a.order != nil || a.myth != nil
    }

    func misses(for q: QuizQuestion) -> [Int] { answers[q.id]?.misses ?? misses[q.id] ?? [] }

    /// An option tapped (four, letter, painting, portrait). A wrong portrait guess opens the
    /// picture a little more, up to three guesses.
    func choose(_ option: Int, store: QuizStore) {
        guard let q = current, !isAnswered(q) else { return }
        if q.format == .portrait, option != q.shuffledCorrectIndex {
            var m = misses[q.id] ?? []
            guard !m.contains(option) else { return }
            m.append(option)
            misses[q.id] = m
            if m.count < 3 { return }
            commit(QuizGiven(choice: option, misses: Array(m.dropLast())), for: q, store: store)
            return
        }
        commit(QuizGiven(choice: option, misses: misses[q.id] ?? []), for: q, store: store)
    }

    func answerMyth(_ isMyth: Bool, store: QuizStore) {
        guard let q = current, !isAnswered(q) else { return }
        commit(QuizGiven(myth: isMyth), for: q, store: store)
    }

    func confirmOrder(store: QuizStore) {
        guard let q = current, !isAnswered(q) else { return }
        commit(QuizGiven(order: orders[q.id] ?? Array(q.options.indices)), for: q, store: store)
    }

    func move(_ q: QuizQuestion, from: Int, to: Int) {
        guard var o = orders[q.id], o.indices.contains(from), o.indices.contains(to) else { return }
        o.swapAt(from, to)
        orders[q.id] = o
    }

    func reorder(_ q: QuizQuestion, from source: IndexSet, to destination: Int) {
        guard var o = orders[q.id] else { return }
        o.move(fromOffsets: source, toOffset: destination)
        orders[q.id] = o
    }

    private func commit(_ given: QuizGiven, for q: QuizQuestion, store: QuizStore) {
        answers[q.id] = given
        store.record(given, for: q.id, kind: launch.kind, date: date)
    }

    /// "1" right first time, "h" a portrait found on guess 2 or 3, "0" missed; nil if unanswered.
    func mark(_ q: QuizQuestion) -> Character? {
        guard let a = answers[q.id], isAnswered(q) else { return nil }
        switch q.format {
        case .myth: return a.myth == q.isMythAnswer ? "1" : "0"
        case .timeline: return a.order == q.shuffledCorrectOrder ? "1" : "0"
        case .portrait:
            guard a.choice == q.shuffledCorrectIndex else { return "0" }
            return a.misses.isEmpty ? "1" : "h"
        default: return a.choice == q.shuffledCorrectIndex ? "1" : "0"
        }
    }

    var marks: String { String(questions.map { mark($0) ?? "0" }) }
    var score: Int { marks.filter { $0 != "0" }.count }

    /// "Next question" / "See result".
    func next(store: QuizStore) {
        if index + 1 < questions.count {
            index += 1
        } else if isReview {
            stage = .result
        } else {
            store.complete(kind: launch.kind, number: number, date: date, marks: marks, answers: answers)
            stage = .result
        }
    }
}
