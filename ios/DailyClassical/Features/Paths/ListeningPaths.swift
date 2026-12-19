import Foundation
import Observation

// Dinleme Yolları / Listening Paths / Hörwege (1.8): the model, the store and the reader's progress.
// Content: content/paths/*.yaml → GET /v1/paths, with the same files bundled (FeatureFixtures/<locale>/
// paths.json) so the paths open offline on the first launch. Decisions: design/listening-paths.

nonisolated struct ListeningPath: Codable, Hashable, Identifiable, Sendable {
    struct Step: Codable, Hashable, Sendable {
        let pieceId: String
        /// Movement number in the piece, from 1.
        let movement: Int
        let numeral: String
        let title: String
        let tempo: String?
        let durationSec: Int
        /// "Why this, now".
        let bridge: String
        let teaser: String
        let spotifyUrl: URL?

        var minutes: Int { max(1, Int((Double(durationSec) / 60).rounded())) }
    }

    let id: String
    /// Every step is open to all; in the other paths only the first one.
    let free: Bool
    let name: String
    let shortName: String?
    let hook: String
    let intro: String
    let learn: [String]
    let closing: String
    let cover: String
    let steps: [Step]

    /// For narrow places: cards, the Today capsule, notifications.
    var label: String { shortName ?? name }
    var totalMinutes: Int { Int((Double(steps.reduce(0) { $0 + $1.durationSec }) / 60).rounded()) }
}

nonisolated struct PathsResponse: Codable, Sendable { let paths: [ListeningPath] }

extension APIClient {
    func paths(language: String) async throws -> [ListeningPath] {
        let r: PathsResponse = try await get("v1/paths", language: language, cacheKey: "paths")
        return r.paths
    }
}

/// The list is a page on Keşfet; the rest are pages of the paths cover (PathFlowView).
enum PathRoute: Hashable {
    case list
    case path(String)
    case step(String, Int)  // path id, step index (0-based)
    case end(String)
    /// "Open the whole piece": the piece on the same stack.
    case piece(String)
}

/// One step of one path, as kept for the account (`step` counts from 1 there).
nonisolated struct PathStepDTO: Codable, Hashable, Sendable {
    let pathId: String
    let step: Int
    let day: String
}

/// The paths in the app's language and how far the reader is. Progress is kept on the device; with an
/// account it is also kept there, like favourites (SessionStore.syncPaths).
@MainActor
@Observable
final class PathStore {
    static let shared = PathStore()

    private(set) var paths: [ListeningPath] = []
    /// path id → step index → day listened ("yyyy-MM-dd").
    private(set) var listened: [String: [Int: String]]
    /// The path last opened or listened to, for "Where you left off" and the Today capsule.
    private(set) var currentPathID: String?
    /// Paths the reader has started (opened a step of); a path with no step listened still counts.
    private(set) var started: Set<String>
    /// Goes up with every change the reader makes: the app then syncs and replans the reminder.
    private(set) var revision = 0

    // What the account doesn't know yet.
    @ObservationIgnored private var unsynced: Set<StepKey>
    @ObservationIgnored private var removed: [String]  // "path" or "path/step" (from 1), in order
    @ObservationIgnored private var owner: String?     // the account the synced steps belong to

    private struct StepKey: Hashable {
        let path: String, index: Int
        var string: String { "\(path)/\(index + 1)" }
        init(path: String, index: Int) { self.path = path; self.index = index }
        init?(_ string: String) {
            let parts = string.split(separator: "/")
            guard parts.count == 2, let n = Int(parts[1]), n > 0 else { return nil }
            path = String(parts[0]); index = n - 1
        }
    }

    private enum Key {
        static let listened = "paths.listened", current = "paths.current", started = "paths.started"
        static let unsynced = "paths.unsynced", removed = "paths.removed", owner = "paths.owner"
        static let introUntil = "paths.introUntil"
    }

    @ObservationIgnored private let defaults: UserDefaults

    init(defaults: UserDefaults = .standard) {
        self.defaults = defaults
        let raw = defaults.dictionary(forKey: Key.listened) as? [String: [String: String]] ?? [:]
        let saved = raw.mapValues { Dictionary(uniqueKeysWithValues: $0.compactMap { k, v in Int(k).map { ($0, v) } }) }
        listened = saved
        currentPathID = defaults.string(forKey: Key.current)
        started = Set(defaults.stringArray(forKey: Key.started) ?? [])
        // Steps listened before there was an account to keep them all count as new to it.
        unsynced = defaults.stringArray(forKey: Key.unsynced).map { Set($0.compactMap(StepKey.init)) }
            ?? Set(saved.flatMap { id, steps in steps.keys.map { StepKey(path: id, index: $0) } })
        removed = defaults.stringArray(forKey: Key.removed) ?? []
        owner = defaults.string(forKey: Key.owner)
        paths = (try? FeatureFixtures.load(PathsResponse.self, "paths", Locale.current.language.languageCode?.identifier ?? "en"))?.paths ?? []
        if defaults.object(forKey: Key.introUntil) == nil {
            defaults.set(Self.introEnd(existingReader: defaults.bool(forKey: "hasCompletedOnboarding")), forKey: Key.introUntil)
        }
        #if DEBUG
        // -pathsSeed beethoven:2 → the Beethoven path with its first two steps listened (screenshots).
        if let seed = defaults.string(forKey: "pathsSeed") {
            let parts = seed.split(separator: ":")
            if parts.count == 2, let n = Int(parts[1]) {
                let id = String(parts[0])
                listened = [id: Dictionary(uniqueKeysWithValues: (0..<n).map { ($0, APIClient.day(Date(timeIntervalSinceNow: Double($0 - n) * 86_400))) })]
                currentPathID = id
                started = [id]
            } else if seed == "none" {
                listened = [:]; currentPathID = nil; started = []
            }
        }
        #endif
    }

    /// The bundled paths at once, then the server's (texts may have changed since the release).
    func reload(language: String) async {
        if let bundled = try? FeatureFixtures.load(PathsResponse.self, "paths", language) { paths = bundled.paths }
        guard ContentSource.isAPI, let list = try? await APIClient.shared.paths(language: language),
              !list.isEmpty, !Task.isCancelled else { return }
        paths = list
    }

    // MARK: Reading

    func path(_ id: String) -> ListeningPath? { paths.first { $0.id == id } }
    /// The path that is free from end to end ("Your first week").
    var freePath: ListeningPath? { paths.first(where: \.free) }

    func isListened(_ pathID: String, _ step: Int) -> Bool { listened[pathID]?[step] != nil }
    func listenedDay(_ pathID: String, _ step: Int) -> String? { listened[pathID]?[step] }
    func doneCount(_ pathID: String) -> Int { listened[pathID]?.count ?? 0 }
    func isComplete(_ path: ListeningPath) -> Bool { nextStep(path) == nil }

    /// The first step not yet listened (the "next" step), or nil when the path is complete.
    func nextStep(_ path: ListeningPath) -> Int? { path.steps.indices.first { !isListened(path.id, $0) } }

    /// The path in progress: the current one if started and not complete.
    var running: ListeningPath? { current.flatMap { isComplete($0) ? nil : $0 } }

    /// The path last opened or listened to, finished or not.
    var current: ListeningPath? { currentPathID.flatMap { id in started.contains(id) ? path(id) : nil } }

    /// The first path after `p` (in list order, wrapping) that is not complete.
    func nextPath(after p: ListeningPath) -> ListeningPath? {
        guard let i = paths.firstIndex(where: { $0.id == p.id }) else { return nil }
        return (paths[(i + 1)...] + paths[..<i]).first { !isComplete($0) }
    }

    var hasStartedAny: Bool { !started.isEmpty }

    /// Today's step is done when any step of the running path was listened today.
    func listenedToday(_ pathID: String) -> Bool { listened[pathID]?.values.contains(APIClient.day()) ?? false }

    /// Premium: the free path is open to all, in the others the first step; a step whose piece is open
    /// to everyone today (today's piece, a birthday gift) is open too.
    func isLocked(_ path: ListeningPath, _ step: Int, premium: Bool, content: ContentStore) -> Bool {
        guard !premium, !path.free, step > 0, path.steps.indices.contains(step) else { return false }
        return content.isLocked(path.steps[step].pieceId, premium: false)
    }

    // MARK: The Today capsule for someone who has started none

    /// A new reader sees it for the first 7 days, one who updates to 1.8 for 3 (founder, 19 Dec).
    static func introEnd(existingReader: Bool, now: Date = .now) -> Date {
        let calendar = Calendar.current
        return calendar.date(byAdding: .day, value: existingReader ? 3 : 7, to: calendar.startOfDay(for: now)) ?? now
    }

    func showsIntro(now: Date = .now) -> Bool {
        guard !hasStartedAny, let until = defaults.object(forKey: Key.introUntil) as? Date else { return false }
        return now < until
    }

    // MARK: Changes by the reader

    func open(_ pathID: String) {
        guard currentPathID != pathID || !started.contains(pathID) else { return }
        currentPathID = pathID
        started.insert(pathID)
        changed()
    }

    /// Returns true when this step completed the path.
    @discardableResult
    func markListened(_ pathID: String, _ step: Int) -> Bool {
        guard !isListened(pathID, step) else { return false }
        listened[pathID, default: [:]][step] = APIClient.day()
        currentPathID = pathID
        started.insert(pathID)
        let key = StepKey(path: pathID, index: step)
        unsynced.insert(key)
        removed.removeAll { $0 == key.string }
        changed()
        return path(pathID).map(isComplete) ?? false
    }

    func undo(_ pathID: String, _ step: Int) {
        listened[pathID]?[step] = nil
        let key = StepKey(path: pathID, index: step)
        if unsynced.remove(key) == nil, !removed.contains(key.string) { removed.append(key.string) }
        changed()
    }

    func reset(_ pathID: String) {
        listened[pathID] = nil
        started.remove(pathID)
        if currentPathID == pathID { currentPathID = nil }
        unsynced = unsynced.filter { $0.path != pathID }
        removed.removeAll { $0.hasPrefix(pathID + "/") }
        if !removed.contains(pathID) { removed.append(pathID) }
        changed()
    }

    /// The reminder's time was set: the app plans it (DailyClassicalApp watches `revision`).
    func remindersChanged() { revision += 1 }

    private func changed() {
        save()
        revision += 1
    }

    private func save() {
        defaults.set(listened.mapValues { Dictionary(uniqueKeysWithValues: $0.map { (String($0.key), $0.value) }) }, forKey: Key.listened)
        defaults.set(currentPathID, forKey: Key.current)
        defaults.set(Array(started), forKey: Key.started)
        defaults.set(unsynced.map(\.string), forKey: Key.unsynced)
        defaults.set(removed, forKey: Key.removed)
        defaults.set(owner, forKey: Key.owner)
    }

    // MARK: Account (SessionStore.syncPaths)

    /// Someone else's account on this device: the steps kept for the last one leave with it.
    func prepareSync(for userID: String) {
        guard let owner, owner != userID else { owner = userID; save(); return }
        listened = Dictionary(grouping: unsynced, by: \.path).mapValues { keys in
            Dictionary(uniqueKeysWithValues: keys.compactMap { k in listened[k.path]?[k.index].map { (k.index, $0) } })
        }
        started = started.intersection(listened.keys)
        if let id = currentPathID, !started.contains(id) { currentPathID = nil }
        removed = []
        self.owner = userID
        save()
    }

    /// The account is gone; the progress on this device stays the reader's, for a next account.
    func accountDeleted() {
        owner = nil
        removed = []
        unsynced = Set(listened.flatMap { id, steps in steps.keys.map { StepKey(path: id, index: $0) } })
        save()
    }

    var pendingRemovals: [String] { removed }
    var pendingSteps: [PathStepDTO] {
        unsynced.compactMap { k in listened[k.path]?[k.index].map { PathStepDTO(pathId: k.path, step: k.index + 1, day: $0) } }
    }

    func didRemove(_ item: String) {
        removed.removeAll { $0 == item }
        save()
    }

    /// The account's steps after ours were sent. A step marked or taken back while the request was on
    /// its way stays as the reader left it, for the next sync.
    func apply(remote: [PathStepDTO], sent: [PathStepDTO]) {
        for s in sent {
            let key = StepKey(path: s.pathId, index: s.step - 1)
            unsynced.remove(key)
            // Taken back while it was on its way: the account has it now, so it has to go there too.
            if listened[key.path]?[key.index] == nil, !removed.contains(key.path), !removed.contains(key.string) { removed.append(key.string) }
        }
        var merged: [String: [Int: String]] = [:]
        for s in remote where s.step > 0 && !removed.contains("\(s.pathId)/\(s.step)") && !removed.contains(s.pathId) {
            merged[s.pathId, default: [:]][s.step - 1] = s.day
        }
        for k in unsynced { if let day = listened[k.path]?[k.index] { merged[k.path, default: [:]][k.index] = day } }
        if merged != listened {
            // A path reset on another device is no longer started here either.
            let gone = Set(listened.filter { !$0.value.isEmpty }.keys).subtracting(merged.keys)
            started.subtract(gone)
            if let id = currentPathID, gone.contains(id) { currentPathID = nil }
            listened = merged
        }
        started.formUnion(merged.keys)
        if currentPathID == nil {
            // A new device: go on with the path listened to last.
            currentPathID = merged.max { ($0.value.values.max() ?? "", $1.key) < ($1.value.values.max() ?? "", $0.key) }?.key
        }
        save()
    }
}

enum PathCopy {
    /// The line under a running path: what to listen to next, that today's step is done, or that
    /// the rest needs Premium.
    static func nextLine(_ p: ListeningPath, _ next: Int, store: PathStore, locked: Bool, locale: Locale) -> (text: String, accent: Bool, locked: Bool) {
        let step = p.steps[next]
        if locked { return (locale.string("paths.lockedNext \(next + 1) \(step.minutes)"), true, true) }
        if store.listenedToday(p.id) { return (locale.string("paths.todayDone \(step.minutes)"), false, false) }
        return (locale.string("paths.continue \(step.title) \(step.minutes)"), true, false)
    }

    private static func date(_ day: String) -> Date? {
        try? Date(day, strategy: Date.ISO8601FormatStyle(timeZone: .current).year().month().day())
    }

    /// "18 Ocak", "18 January", "18. Januar".
    static func dayLabel(_ day: String, locale: Locale) -> String {
        date(day)?.formatted(.dateTime.day().month(.wide).locale(locale)) ?? day
    }

    /// "12–24 Ocak", "12.–24. Januar": from the first to the last listened day.
    static func span(_ days: some Collection<String>, locale: Locale) -> String? {
        guard let first = days.min(), let last = days.max(), let a = date(first), let b = date(last) else { return nil }
        if first == last { return dayLabel(first, locale: locale) }
        let f = DateIntervalFormatter()
        f.locale = locale
        f.dateTemplate = "dMMMM"
        return f.string(from: a, to: b)
    }
}

extension Locale {
    /// A catalogue string in this locale's language, for text put together from several parts.
    func string(_ key: String.LocalizationValue) -> String {
        L10n.string(key, code: language.languageCode?.identifier ?? "en")
    }
}
