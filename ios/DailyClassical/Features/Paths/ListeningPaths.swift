import Foundation
import Observation
import SwiftUI

// Dinleme Yolları, TEST BUILD (branch proto/listening-paths, 13 Dec 2026). The eight draft paths of
// Fable's canvas (design/listening-paths) with the decisions of 13 Dec, bundled as
// Resources/ListeningPaths.json (ios/scripts/listening-paths/build.py). Progress lives on the device
// only (UserDefaults); no Premium gate, no notifications. Copy is Turkish only, written in place.

nonisolated struct ListeningPath: Codable, Hashable, Identifiable, Sendable {
    struct Localized: Codable, Hashable, Sendable {
        let tr: String
        var en: String? = nil
        var de: String? = nil
        var text: String { tr }
    }
    struct LocalizedList: Codable, Hashable, Sendable { let tr: [String] }

    struct Step: Codable, Hashable, Sendable {
        let pieceId: String
        let numeral: String
        let movementIndex: Int
        let title: Localized
        let tempo: String
        let durationSec: Int
        let bridge: Localized
        let spotifyUrl: URL?
        var teaser: Localized? = nil

        var minutes: Int { max(1, Int((Double(durationSec) / 60).rounded())) }
    }

    let id: String
    let free: Bool
    let name: Localized
    let hook: Localized
    let intro: Localized
    let learn: LocalizedList?
    let closing: Localized
    let coverPieceId: String
    let steps: [Step]

    var totalMinutes: Int { Int((Double(steps.reduce(0) { $0 + $1.durationSec }) / 60).rounded()) }
}

/// Pushed on the Today and Keşfet stacks.
enum PathRoute: Hashable {
    case list
    case path(String)
    case step(String, Int)  // path id, step index (0-based)
    case end(String)
    /// "Eserin tamamını açın": the whole piece on the same stack.
    case piece(String)
}

@MainActor
@Observable
final class PathStore {
    static let shared = PathStore()

    let paths: [ListeningPath]
    /// path id → step index → day listened ("yyyy-MM-dd").
    private(set) var listened: [String: [Int: String]]
    /// The path last opened or listened to, for "Kaldığınız yerden" and the Today capsule.
    private(set) var currentPathID: String?
    /// Paths the reader has started (opened a step of); a path with no step listened still counts.
    private(set) var started: Set<String>

    private static let listenedKey = "paths.listened"
    private static let currentKey = "paths.current"
    private static let startedKey = "paths.started"

    private init() {
        let url = Bundle.main.url(forResource: "ListeningPaths", withExtension: "json")
        struct File: Decodable { let paths: [ListeningPath] }
        paths = url.flatMap { try? Data(contentsOf: $0) }.flatMap { try? JSONDecoder().decode(File.self, from: $0) }?.paths ?? []
        let d = UserDefaults.standard
        let raw = d.dictionary(forKey: Self.listenedKey) as? [String: [String: String]] ?? [:]
        listened = raw.mapValues { Dictionary(uniqueKeysWithValues: $0.compactMap { k, v in Int(k).map { ($0, v) } }) }
        currentPathID = d.string(forKey: Self.currentKey)
        started = Set(d.stringArray(forKey: Self.startedKey) ?? [])
        #if DEBUG
        // -pathsSeed beethoven:2 → the Beethoven path with its first two steps listened (screenshots).
        if let seed = d.string(forKey: "pathsSeed") {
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

    func path(_ id: String) -> ListeningPath? { paths.first { $0.id == id } }

    func isListened(_ pathID: String, _ step: Int) -> Bool { listened[pathID]?[step] != nil }
    func listenedDay(_ pathID: String, _ step: Int) -> String? { listened[pathID]?[step] }
    func doneCount(_ pathID: String) -> Int { listened[pathID]?.count ?? 0 }
    func isComplete(_ path: ListeningPath) -> Bool { doneCount(path.id) >= path.steps.count }

    /// The first step not yet listened (the "next" step), or nil when the path is complete.
    func nextStep(_ path: ListeningPath) -> Int? { path.steps.indices.first { !isListened(path.id, $0) } }

    /// The path in progress: the current one if started and not complete.
    var running: ListeningPath? {
        guard let id = currentPathID, let p = path(id), started.contains(id), !isComplete(p) else { return nil }
        return p
    }

    /// The path last opened or listened to, finished or not.
    var current: ListeningPath? { currentPathID.flatMap { id in started.contains(id) ? path(id) : nil } }

    /// The first path after `p` (in list order, wrapping) that is not complete.
    func nextPath(after p: ListeningPath) -> ListeningPath? {
        guard let i = paths.firstIndex(of: p) else { return nil }
        return (paths[(i + 1)...] + paths[..<i]).first { !isComplete($0) }
    }

    var hasStartedAny: Bool { !started.isEmpty }

    /// Today's step is done when any step of the running path was listened today.
    func listenedToday(_ pathID: String) -> Bool { listened[pathID]?.values.contains(APIClient.day()) ?? false }

    func open(_ pathID: String) {
        currentPathID = pathID
        started.insert(pathID)
        save()
    }

    func markListened(_ pathID: String, _ step: Int) {
        listened[pathID, default: [:]][step] = APIClient.day()
        currentPathID = pathID
        started.insert(pathID)
        save()
    }

    func undo(_ pathID: String, _ step: Int) {
        listened[pathID]?[step] = nil
        save()
    }

    func reset(_ pathID: String) {
        listened[pathID] = nil
        started.remove(pathID)
        if currentPathID == pathID { currentPathID = nil }
        save()
    }

    private func save() {
        let d = UserDefaults.standard
        d.set(listened.mapValues { Dictionary(uniqueKeysWithValues: $0.map { (String($0.key), $0.value) }) }, forKey: Self.listenedKey)
        d.set(currentPathID, forKey: Self.currentKey)
        d.set(Array(started), forKey: Self.startedKey)
    }
}

enum PathCopy {
    static func dayLabel(_ day: String) -> String {
        let f = DateFormatter()
        f.dateFormat = "yyyy-MM-dd"
        guard let date = f.date(from: day) else { return day }
        return date.formatted(.dateTime.day().month(.wide).locale(Locale(identifier: "tr")))
    }

    /// "12–24 Ocak" from the first and last listened days.
    static func span(_ days: [String]) -> String? {
        let sorted = days.sorted()
        guard let a = sorted.first, let b = sorted.last else { return nil }
        if a == b { return dayLabel(a) }
        let f = DateFormatter(); f.dateFormat = "yyyy-MM-dd"
        guard let da = f.date(from: a), let db = f.date(from: b) else { return nil }
        let tr = Locale(identifier: "tr")
        if Calendar.current.isDate(da, equalTo: db, toGranularity: .month) {
            return "\(da.formatted(.dateTime.day().locale(tr)))–\(db.formatted(.dateTime.day().month(.wide).locale(tr)))"
        }
        return "\(dayLabel(a)) – \(dayLabel(b))"
    }
}

extension AppRouter {
    /// Pushes on the stack of the tab on screen (Today or Keşfet; anything else goes to Keşfet).
    func pushPath(_ route: PathRoute) {
        switch tab {
        case .today: todayPath.append(route)
        case .search: searchPath.append(route)
        default:
            tab = .search
            searchPath.append(route)
        }
    }

    /// Back to the root of the tab on screen.
    func popPathsToRoot() {
        switch tab {
        case .today: todayPath = NavigationPath()
        default: searchPath = NavigationPath()
        }
    }

    func popPath(_ count: Int = 1) {
        switch tab {
        case .today: if todayPath.count >= count { todayPath.removeLast(count) }
        default: if searchPath.count >= count { searchPath.removeLast(count) }
        }
    }
}
