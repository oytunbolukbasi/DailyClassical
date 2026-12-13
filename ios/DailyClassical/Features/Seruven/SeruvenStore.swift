import Foundation
import Observation

/// Bestecinin Serüveni / The Composer's Journey / Lebenswege (1.7): the index from GET /v1/seruven,
/// loaded moments, and which ones this reader has finished (on this device only). Premium follows
/// the plan: each composer's `free` moment and every myth are open to all.
@Observable
final class SeruvenStore {
    private(set) var index: Loadable<SeruvenIndex> = .idle
    private(set) var read: Set<String>
    private(set) var language = "en"
    @ObservationIgnored private var cache: [String: SeruvenMoment] = [:]
    let source: QuizSource
    private static let readKey = "seruven.read"

    init(source: QuizSource = .default) {
        self.source = source
        read = Set(UserDefaults.standard.stringArray(forKey: Self.readKey) ?? [])
    }

    func reload(language: String) async {
        self.language = language
        cache = [:]
        if index.value == nil { index = .loading }
        do {
            let value = try await source.seruven(language)
            index = .loaded(value)
        } catch {
            if index.value == nil { index = .failed(error as? APIError ?? .offline) }
        }
    }

    /// `language` is the app's current language (the store may not have reloaded yet after a cold
    /// launch from a link or a language switch).
    func moment(_ id: String, language: String) async throws -> SeruvenMoment {
        if language == self.language, let m = cache[id] { return m }
        let m = try await source.moment(id, language)
        if language == self.language { cache[id] = m }
        return m
    }

    func cachedMoment(_ id: String) -> SeruvenMoment? { cache[id] }

    func isLocked(_ s: SeruvenSummary, premium: Bool) -> Bool { !premium && !s.free && !s.isMyth }
    func isRead(_ id: String) -> Bool { read.contains(id) }

    func markRead(_ id: String) {
        guard !read.contains(id) else { return }
        read.insert(id)
        UserDefaults.standard.set(Array(read), forKey: Self.readKey)
    }

    /// The Discover tile's and the home's featured moment: the API's pick (rotates weekly) while it
    /// has its illustration; otherwise the first unread free moment that has one (the tile and the
    /// featured block are built around the scene).
    var featured: SeruvenSummary? {
        guard let index = index.value else { return nil }
        let pick = index.featured.flatMap { index.summary($0) }
        if let pick, pick.hook != nil { return pick }
        let moments = index.composers.flatMap(\.moments)
        return moments.first { $0.free && $0.hook != nil && !isRead($0.id) }
            ?? moments.first { $0.hook != nil }
            ?? pick ?? moments.first
    }

    func resetRead() {
        read = []
        UserDefaults.standard.removeObject(forKey: Self.readKey)
    }
}
