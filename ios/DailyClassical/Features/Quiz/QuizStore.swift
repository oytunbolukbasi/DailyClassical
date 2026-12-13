import Foundation
import Observation

/// One answered question, enough to show it again ("Review answers") and to resume a quiz left
/// halfway. Indices refer to the shuffled option order, which is seeded and so the same on every open.
nonisolated struct QuizGiven: Codable, Hashable, Sendable {
    var choice: Int?
    var order: [Int]?
    var myth: Bool?
    /// Portrait questions: the wrong guesses before the last one.
    var misses: [Int] = []
}

/// How a quiz is being played: today's (counts for the streak) or a quick round (Premium; it
/// doesn't touch the streak). The archive was dropped on 13 Dec (owner: Stats is enough).
nonisolated enum QuizKind: String, Codable, Hashable, Sendable {
    case daily, quick
}

/// The reader's quiz history, on this device only (no server sync in 1.7).
nonisolated struct QuizProgress: Codable, Sendable {
    struct DayResult: Codable, Hashable, Sendable {
        var number: Int
        /// One character per question: "1" right first time, "h" portrait found on guess 2 or 3
        /// (still right), "0" missed.
        var marks: String
        var answers: [String: QuizGiven] = [:]
        var score: Int { marks.filter { $0 != "0" }.count }
    }

    /// Daily quizzes by "YYYY-MM-DD".
    var daily: [String: DayResult] = [:]
    /// Answers so far in a quiz left halfway, by "<kind>-<date>".
    var inProgress: [String: [String: QuizGiven]] = [:]
    var quickPlayed = 0
    var quickCorrect = 0

    var streak = 0
    var longest = 0
    /// The last day the streak counted (a completed daily quiz).
    var lastStreakDay: String?
}

/// Daily Quiz state for the app: today's quiz, the streak and the stats, kept in UserDefaults.
/// Streak rules: only a completed daily quiz counts, and a missed day starts it again (the freeze
/// was dropped on 13 Dec); no penalty copy anywhere.
@Observable
final class QuizStore {
    private(set) var today: Loadable<QuizDay> = .idle
    private(set) var progress: QuizProgress
    private(set) var language = "en"
    let source: QuizSource
    private static let key = "quiz.progress"

    init(source: QuizSource = .default) {
        self.source = source
        #if DEBUG
        // Screenshots / simulator runs: `defaults write … debugResetQuiz -bool YES` starts from a clean slate.
        if UserDefaults.standard.bool(forKey: "debugResetQuiz") {
            UserDefaults.standard.removeObject(forKey: Self.key)
            UserDefaults.standard.removeObject(forKey: "seruven.read")
            UserDefaults.standard.removeObject(forKey: "debugResetQuiz")
        }
        #endif
        progress = UserDefaults.standard.data(forKey: Self.key).flatMap { try? JSONDecoder().decode(QuizProgress.self, from: $0) } ?? QuizProgress()
    }

    func reload(language: String) async {
        self.language = language
        if today.value == nil { today = .loading }
        do { today = .loaded(try await source.today(language)) } catch {
            if today.value == nil { today = .failed(error as? APIError ?? .offline) }
        }
    }

    /// Reloads when the calendar day has turned since the last load.
    func refreshIfNewDay() async {
        if let t = today.value, t.date == APIClient.day() { return }
        await reload(language: language)
    }

    // MARK: Today

    var todayKey: String { APIClient.day() }
    var todayResult: QuizProgress.DayResult? { progress.daily[todayKey] }
    var isTodayDone: Bool { todayResult != nil }

    /// The streak as it stands now: alive if it counted today or yesterday.
    var currentStreak: Int {
        guard let last = progress.lastStreakDay else { return 0 }
        return Self.days(from: last, to: todayKey) <= 1 ? progress.streak : 0
    }

    /// Today's quiz still waits and the streak lives on it (Discover tile: "6-day streak · today's
    /// quiz is ready").
    var streakWaitsToday: Bool { !isTodayDone && currentStreak > 0 }

    // MARK: Answers

    func given(_ kind: QuizKind, date: String) -> [String: QuizGiven] {
        switch kind {
        case .daily: progress.daily[date]?.answers ?? progress.inProgress["daily-\(date)"] ?? [:]
        case .quick: [:]
        }
    }

    func isCompleted(_ kind: QuizKind, date: String) -> Bool {
        switch kind {
        case .daily: progress.daily[date] != nil
        case .quick: false
        }
    }

    func result(_ kind: QuizKind, date: String) -> QuizProgress.DayResult? {
        kind == .daily ? progress.daily[date] : nil
    }

    func record(_ given: QuizGiven, for questionID: String, kind: QuizKind, date: String) {
        guard kind != .quick else { return }
        progress.inProgress["\(kind.rawValue)-\(date)", default: [:]][questionID] = given
        save()
    }

    /// A finished round: the daily one counts for the streak.
    func complete(kind: QuizKind, number: Int?, date: String, marks: String, answers: [String: QuizGiven]) {
        let result = QuizProgress.DayResult(number: number ?? 0, marks: marks, answers: answers)
        switch kind {
        case .daily:
            guard progress.daily[date] == nil else { return }
            progress.daily[date] = result
            countStreak(on: date)
        case .quick:
            progress.quickPlayed += 1
            progress.quickCorrect += result.score
        }
        progress.inProgress["\(kind.rawValue)-\(date)"] = nil
        save()
        Analytics.shared.quizComplete(number: kind == .quick ? nil : number, kind: kind, score: result.score)
        if kind == .daily {
            Task { await QuizReminder.refresh(language: language, force: true) }
        }
    }

    private func countStreak(on day: String) {
        var p = progress
        if let last = p.lastStreakDay {
            let gap = Self.days(from: last, to: day)
            if gap <= 0 { return }
            p.streak = gap == 1 ? p.streak + 1 : 1
        } else {
            p.streak = 1
        }
        p.lastStreakDay = day
        p.longest = max(p.longest, p.streak)
        progress = p
    }

    // MARK: Stats (R4)

    var playedCount: Int { progress.daily.count + progress.quickPlayed }

    /// Share of questions answered right, 0–1; nil before the first quiz.
    var correctRate: Double? {
        let rounds = Array(progress.daily.values)
        let asked = rounds.reduce(0) { $0 + $1.marks.count } + progress.quickPlayed * 5
        guard asked > 0 else { return nil }
        let right = rounds.reduce(0) { $0 + $1.score } + progress.quickCorrect
        return Double(right) / Double(asked)
    }

    /// The last seven days, oldest first: a score, or nothing.
    enum DayMark: Hashable { case score(Int), none }
    func lastSevenDays() -> [(day: String, mark: DayMark)] {
        (0..<7).reversed().compactMap { back -> (String, DayMark)? in
            guard let date = Calendar.current.date(byAdding: .day, value: -back, to: .now) else { return nil }
            let key = APIClient.day(date)
            if let r = progress.daily[key] { return (key, .score(r.score)) }
            return (key, .none)
        }
    }

    // MARK: Settings › Test

    func resetToday() {
        progress.daily[todayKey] = nil
        progress.inProgress["daily-\(todayKey)"] = nil
        save()
    }

    func resetAll() {
        progress = QuizProgress()
        save()
    }

    // MARK: Plumbing

    private func save() {
        UserDefaults.standard.set(try? JSONEncoder().encode(progress), forKey: Self.key)
    }

    private static func stored() -> QuizProgress? {
        UserDefaults.standard.data(forKey: key).flatMap { try? JSONDecoder().decode(QuizProgress.self, from: $0) }
    }

    /// For the quiz reminder: whether `day`'s daily quiz is done.
    static func isDone(on day: String) -> Bool { stored()?.daily[day] != nil }

    /// For the quiz reminder: the streak still alive on `day` (before that day's quiz).
    static func storedStreak(asOf day: String) -> Int {
        guard let p = stored(), let last = p.lastStreakDay else { return 0 }
        let gap = days(from: last, to: day)
        return gap <= 1 ? p.streak : 0
    }

    nonisolated static func days(from a: String, to b: String) -> Int {
        let f = Date.ISO8601FormatStyle(timeZone: .gmt).year().month().day()
        guard let da = try? Date(a, strategy: f), let db = try? Date(b, strategy: f) else { return 0 }
        return Int((db.timeIntervalSince(da) / 86_400).rounded())
    }

    nonisolated static func add(_ days: Int, to day: String) -> String? {
        let f = Date.ISO8601FormatStyle(timeZone: .gmt).year().month().day()
        guard let d = try? Date(day, strategy: f) else { return nil }
        return d.addingTimeInterval(Double(days) * 86_400).formatted(f)
    }
}
