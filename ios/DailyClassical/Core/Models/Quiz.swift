import Foundation

/// GET /v1/quiz/today and /v1/quiz/day/:date (project-knowledge/1.7-coding-plan.md, API): five questions
/// for one day. Quick quizzes (GET /v1/quiz/quick) come as a bare question list and get no number.
nonisolated struct QuizDay: Codable, Hashable, Sendable {
    /// Days since the quiz launched, + 1 (the day of release is #1).
    let number: Int
    /// "YYYY-MM-DD".
    let date: String
    let questions: [QuizQuestion]
}


nonisolated struct QuizQuestion: Codable, Hashable, Sendable, Identifiable {
    enum Format: String, Codable, Sendable {
        case four, myth, timeline, portrait, painting, letter
    }

    struct Option: Codable, Hashable, Sendable {
        let text: String
        var image: URL?
        /// The piece an option names (painting and timeline questions).
        var piece: String?
        /// Timeline items: the year shown once the order is revealed.
        var year: Int?
    }

    /// `answer` in the contract: an option index, "myth" / "fact", or the correct order (option
    /// indices, earliest first) for a timeline.
    enum Answer: Codable, Hashable, Sendable {
        case index(Int)
        case myth(Bool)
        case order([Int])

        init(from decoder: Decoder) throws {
            let c = try decoder.singleValueContainer()
            if let i = try? c.decode(Int.self) { self = .index(i); return }
            if let s = try? c.decode(String.self) { self = .myth(s.lowercased() != "fact"); return }
            self = .order(try c.decode([Int].self))
        }

        func encode(to encoder: Encoder) throws {
            var c = encoder.singleValueContainer()
            switch self {
            case .index(let i): try c.encode(i)
            case .myth(let isMyth): try c.encode(isMyth ? "myth" : "fact")
            case .order(let o): try c.encode(o)
            }
        }
    }

    let id: String
    let format: Format
    var difficulty: String?
    let prompt: String
    var options: [Option]
    let answer: Answer
    /// The one-sentence "did you know" shown after answering.
    var fact: String?
    /// Myth questions: the verdict sentence ("Myth. The nickname is not his…").
    var verdict: String?
    /// Portrait or painting.
    var image: URL?
    /// Portrait questions: the hint under "Name the composer."
    var clue: String?
    /// Letter questions: the quoted line.
    var quote: String?
    /// Piece ids the question is about; the first one is the answer's "Open piece" link.
    var links: [String] = []
    /// The scheduled piece the question was drawn from (questions 1–2 of the daily quiz), if any.
    var piece: String?
    /// A Serüven myth that tells the whole story (myth questions), if any.
    var story: String?

    enum CodingKeys: String, CodingKey {
        case id, format, difficulty, prompt, options, answer, fact, verdict, image, clue, quote, links, piece, story
    }

    init(from decoder: Decoder) throws {
        let c = try decoder.container(keyedBy: CodingKeys.self)
        id = try c.decode(String.self, forKey: .id)
        format = try c.decode(Format.self, forKey: .format)
        difficulty = try c.decodeIfPresent(String.self, forKey: .difficulty)
        prompt = try c.decode(String.self, forKey: .prompt)
        options = try c.decodeIfPresent([Option].self, forKey: .options) ?? []
        answer = try c.decode(Answer.self, forKey: .answer)
        fact = try c.decodeIfPresent(String.self, forKey: .fact)
        verdict = try c.decodeIfPresent(String.self, forKey: .verdict)
        image = try? c.decodeIfPresent(URL.self, forKey: .image)
        clue = try c.decodeIfPresent(String.self, forKey: .clue)
        quote = try c.decodeIfPresent(String.self, forKey: .quote)
        links = (try? c.decodeIfPresent([String].self, forKey: .links)) ?? []
        piece = try c.decodeIfPresent(String.self, forKey: .piece)
        story = try c.decodeIfPresent(String.self, forKey: .story)
    }

    /// The option index that is right (four, letter, portrait, painting).
    var correctIndex: Int? { if case .index(let i) = answer { i } else { nil } }
    var isMythAnswer: Bool? { if case .myth(let m) = answer { m } else { nil } }
    /// Timeline: option indices in the correct order.
    var correctOrder: [Int] {
        if case .order(let o) = answer, o.count == options.count { return o }
        return Array(options.indices)
    }

    /// The options in a random order. Sources put most answers first, so the client shuffles;
    /// the answer is remapped to the new positions.
    func shuffled<G: RandomNumberGenerator>(using rng: inout G) -> QuizQuestion {
        guard options.count > 1 else { return self }
        let perm = Array(options.indices).shuffled(using: &rng)  // new position → old index
        var copy = self
        copy.options = perm.map { options[$0] }
        let newIndex = Dictionary(uniqueKeysWithValues: perm.enumerated().map { ($1, $0) })
        switch answer {
        case .index(let i): copy.answerOverride = .index(newIndex[i] ?? i)
        case .order(let o): copy.answerOverride = .order(o.map { newIndex[$0] ?? $0 })
        case .myth: break
        }
        return copy
    }

    /// Set by `shuffled`: the answer in the shuffled option order.
    private var answerOverride: Answer?
    var resolvedAnswer: Answer { answerOverride ?? answer }
}

extension QuizQuestion {
    var shuffledCorrectIndex: Int? { if case .index(let i) = resolvedAnswer { i } else { nil } }
    var shuffledCorrectOrder: [Int] {
        if case .order(let o) = resolvedAnswer, o.count == options.count { return o }
        return Array(options.indices)
    }
}

/// A seeded generator, so the same day shuffles the same way on every open (answers come back in
/// the order they were given).
nonisolated struct SeededGenerator: RandomNumberGenerator {
    private var state: UInt64
    init(seed: String) {
        var h: UInt64 = 1469598103934665603  // FNV-1a
        for b in seed.utf8 { h = (h ^ UInt64(b)) &* 1099511628211 }
        state = h == 0 ? 0x9E3779B97F4A7C15 : h
    }
    mutating func next() -> UInt64 {
        state &+= 0x9E3779B97F4A7C15
        var z = state
        z = (z ^ (z >> 30)) &* 0xBF58476D1CE4E5B9
        z = (z ^ (z >> 27)) &* 0x94D049BB133111EB
        return z ^ (z >> 31)
    }
}
