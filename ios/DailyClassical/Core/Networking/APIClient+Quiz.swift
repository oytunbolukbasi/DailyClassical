import Foundation

/// Daily Quiz and Serüven (1.7): GET /v1/quiz/… and /v1/seruven/… (backend/src/routes/quiz.ts,
/// seruven.ts; contract in project-knowledge/1.7-coding-plan.md). Content responses are cached like
/// the other content routes, so a quiz already loaded opens offline.
extension APIClient {
    func quizToday(language: String, date: Date = .now) async throws -> QuizDay {
        let day = Self.day(date)
        return try await get("v1/quiz/today", query: ["date": day], language: language, cacheKey: "quiz-\(day)")
    }

    /// One day's quiz ("Review answers").
    func quizDay(_ day: String, language: String) async throws -> QuizDay {
        try await get("v1/quiz/day/\(day)", language: language, cacheKey: "quiz-\(day)")
    }


    /// Random pool questions for a quick quiz (Premium). Never cached: each round is new.
    func quizQuick(count: Int, language: String) async throws -> [QuizQuestion] {
        struct R: Decodable { let questions: LossyList<QuizQuestion> }
        if let r: R = try? await get("v1/quiz/quick", query: ["count": String(count)], language: language, cacheKey: "quiz-quick") {
            return r.questions.elements
        }
        let list: LossyList<QuizQuestion> = try await get("v1/quiz/quick", query: ["count": String(count)], language: language,
                                                                  cacheKey: "quiz-quick")
        return list.elements
    }

    func seruven(language: String) async throws -> SeruvenIndex {
        try await get("v1/seruven", query: ["date": Self.day()], language: language, cacheKey: "seruven")
    }

    func seruvenMoment(id: String, language: String) async throws -> SeruvenMoment {
        try await get("v1/seruven/\(id)", language: language, cacheKey: "seruven-\(id)")
    }
}

/// Where quiz and Serüven content comes from: the API, or the bundled fixtures
/// (Resources/FeatureFixtures) in debug builds that read fixtures and in previews.
struct QuizSource: Sendable {
    var today: @Sendable (_ language: String) async throws -> QuizDay
    var day: @Sendable (_ date: String, _ language: String) async throws -> QuizDay
    var quick: @Sendable (_ count: Int, _ language: String) async throws -> [QuizQuestion]
    var seruven: @Sendable (_ language: String) async throws -> SeruvenIndex
    var moment: @Sendable (_ id: String, _ language: String) async throws -> SeruvenMoment

    static let api = QuizSource(
        today: { try await APIClient.shared.quizToday(language: $0) },
        day: { try await APIClient.shared.quizDay($0, language: $1) },
        quick: { try await APIClient.shared.quizQuick(count: $0, language: $1) },
        seruven: { try await APIClient.shared.seruven(language: $0) },
        moment: { try await APIClient.shared.seruvenMoment(id: $0, language: $1) }
    )

    static let bundled = QuizSource(
        today: { language in
            // Settings › Test / screenshots: the pilot quiz with one question of each format.
            if UserDefaults.standard.bool(forKey: "debugQuizFixture") {
                let pilot = try FeatureFixtures.load(QuizDay.self, "quiz-today", language)
                return QuizDay(number: pilot.number, date: APIClient.day(), questions: pilot.questions)
            }
            return try FeatureFixtures.quiz(for: APIClient.day(), language: language)
        },
        day: { try FeatureFixtures.quiz(for: $0, language: $1) },
        quick: { count, language in
            let pool = try FeatureFixtures.pool(language)
            return Array(pool.general.shuffled().prefix(count))
        },
        seruven: { try FeatureFixtures.load(SeruvenIndex.self, "seruven", $0) },
        moment: { try FeatureFixtures.load(SeruvenMoment.self, "seruven-\($0)", $1) }
    )

    static var `default`: QuizSource { ContentSource.isAPI ? .api : .bundled }
}

/// Resources/FeatureFixtures/<locale>/*.json, written from content/drafts/quiz and content/seruven
/// in the API's shape. The bundled quiz is composed like the server's: questions 1–2 from the day's
/// scheduled piece, 3–5 from the general pool, seeded by the date.
nonisolated enum FeatureFixtures {
    struct Pool: Decodable, Sendable {
        let general: [QuizQuestion]
        let pieces: [String: [QuizQuestion]]
    }

    /// The fixtures' stand-in for QUIZ_LAUNCH_DATE.
    static let launchDay = "2026-11-05"

    static func load<T: Decodable>(_ type: T.Type, _ name: String, _ language: String) throws -> T {
        guard let url = Bundle.main.url(forResource: name, withExtension: "json", subdirectory: "FeatureFixtures/\(language)")
            ?? Bundle.main.url(forResource: name, withExtension: "json", subdirectory: "FeatureFixtures/en")
        else { throw APIError.notFound }
        return try APIClient.decode(T.self, from: Data(contentsOf: url))
    }

    static func pool(_ language: String) throws -> Pool { try load(Pool.self, "quiz-pool", language) }

    static func number(for day: String) -> Int {
        let f = Date.ISO8601FormatStyle(timeZone: .gmt).year().month().day()
        guard let a = try? Date(launchDay, strategy: f), let b = try? Date(day, strategy: f) else { return 1 }
        return max(1, Int((b.timeIntervalSince(a) / 86_400).rounded()) + 1)
    }

    static func quiz(for day: String, language: String) throws -> QuizDay {
        let pool = try pool(language)
        var rng = SeededGenerator(seed: "quiz-\(day)")
        let schedule = try? Fixtures.load(Fixtures.Schedule.self, "schedule", language)
        let pieceID = schedule?.days[day]
        var questions: [QuizQuestion] = []
        if let pieceID, let own = pool.pieces[pieceID] {
            let easy = own.filter { $0.difficulty != "hard" && $0.format != .timeline && $0.format != .portrait }
            for var q in Array(easy.shuffled(using: &rng).prefix(2)) { q.piece = pieceID; questions.append(q) }
        }
        // At most one of each format but "four" (one portrait, one timeline, as the server does).
        var used = Set(questions.map(\.format))
        for q in pool.general.shuffled(using: &rng) where questions.count < 5 {
            if q.format != .four, used.contains(q.format) { continue }
            used.insert(q.format)
            questions.append(q)
        }
        return QuizDay(number: number(for: day), date: day, questions: questions)
    }

}
