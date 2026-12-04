import Foundation

nonisolated enum APIError: Error, Equatable {
    case offline
    case unauthorized
    case notFound
    case server(status: Int, code: String?)
    case decoding

    /// No connection and nothing cached: the only failure that says "You're offline". Server
    /// and decoding errors show the generic message instead (SPEC §4.26).
    var isOffline: Bool { self == .offline }

    /// GET /v1/catalogue refused this install: the server doesn't know it as a test device (no
    /// verified invite from the admin page).
    var isNotTestDevice: Bool { self == .server(status: 403, code: "not_test_device") }
}

/// Thin async client for the DailyClassical API. Content requests carry the active
/// language; successful content responses are cached so the app can open offline.
nonisolated struct APIClient: Sendable {
    let baseURL: URL
    let session: URLSession
    let cache: ResponseCache

    static let shared = APIClient(
        baseURL: URL(string: Bundle.main.object(forInfoDictionaryKey: "API_BASE_URL") as? String ?? "")
            ?? URL(string: "https://api.dailyclassical.co")!,
        session: .shared,
        cache: ResponseCache()
    )

    static let decoder: JSONDecoder = {
        let d = JSONDecoder()
        // The API sends JavaScript ISO dates with milliseconds ("2026-10-07T18:48:07.758Z"), which
        // `.iso8601` rejects; accept both forms.
        d.dateDecodingStrategy = .custom { decoder in
            let c = try decoder.singleValueContainer()
            let s = try c.decode(String.self)
            if let date = try? Date(s, strategy: .iso8601.year().month().day().time(includingFractionalSeconds: true)) { return date }
            if let date = try? Date(s, strategy: .iso8601) { return date }
            throw DecodingError.dataCorruptedError(in: c, debugDescription: "Not an ISO 8601 date: \(s)")
        }
        return d
    }()

    // MARK: Content

    /// "YYYY-MM-DD" for the user's calendar day containing `date`.
    static func day(_ date: Date = .now) -> String {
        date.formatted(Date.ISO8601FormatStyle(timeZone: .current).year().month().day())
    }

    func today(date: Date = .now, language: String) async throws -> TodayResponse {
        let day = Self.day(date)
        return try await get("v1/today", query: ["date": day], language: language, cacheKey: "today-\(day)")
    }

    /// Pieces published on or before `day`, newest first, each with its `publishDate`.
    func pieces(day: String, language: String) async throws -> [PieceSummary] {
        struct R: Decodable { let pieces: LossyList<PieceSummary> }
        let r: R = try await get("v1/pieces", query: ["date": day], language: language, cacheKey: "pieces")
        return r.pieces.elements
    }

    /// Scheduled days up to and including `until`, oldest first.
    func schedule(until day: String, language: String) async throws -> [ScheduledDay] {
        struct R: Decodable { let days: LossyList<ScheduledDay> }
        let r: R = try await get("v1/schedule", query: ["until": day], language: language, cacheKey: "schedule")
        return r.days.elements
    }

    /// Upcoming days from `day` (GET /v1/widget): each day's piece with its hook and painting JPEG.
    /// Used by the daily reminder (Core/Services/ReminderScheduler.swift).
    func upcoming(from day: String, days: Int, language: String) async throws -> [UpcomingDay] {
        struct R: Decodable { let days: LossyList<UpcomingDay> }
        let r: R = try await get("v1/widget", query: ["date": day, "days": String(days)], language: language, cacheKey: "upcoming")
        return r.days.elements
    }

    func piece(id: String, language: String) async throws -> Piece {
        try await get("v1/pieces/\(id)", language: language, cacheKey: "piece-\(id)")
    }

    /// Settings › Test › whole catalogue (GET /v1/catalogue): every piece on the server, the published
    /// ones first with their `publishDate`, then the unscheduled ones without. Only answered for a
    /// verified test device (403 `not_test_device` otherwise, see `isNotTestDevice`).
    func catalogue(day: String, language: String, installId: String) async throws -> [PieceSummary] {
        struct R: Decodable { let pieces: LossyList<PieceSummary> }
        let r: R = try await get("v1/catalogue", query: ["date": day], language: language, cacheKey: "catalogue",
                                 headers: ["X-Install-Id": installId])
        return r.pieces.elements
    }

    /// One piece of the whole catalogue, scheduled or not (GET /v1/catalogue/:id). Shares the cache
    /// with `piece(id:)`: same answer, so either can open the page offline.
    func cataloguePiece(id: String, language: String, installId: String) async throws -> Piece {
        try await get("v1/catalogue/\(id)", language: language, cacheKey: "piece-\(id)", headers: ["X-Install-Id": installId])
    }

    func glossary(language: String) async throws -> [GlossaryTerm] {
        struct R: Decodable { let terms: LossyList<GlossaryTerm> }
        let r: R = try await get("v1/glossary", language: language, cacheKey: "glossary")
        return r.terms.elements
    }

    func composers(language: String) async throws -> [Composer] {
        struct R: Decodable { let composers: LossyList<Composer> }
        let r: R = try await get("v1/composers", language: language, cacheKey: "composers")
        return r.composers.elements
    }

    /// Remote app configuration (update prompts). See backend/src/routes/config.ts.
    func config() async throws -> AppConfig {
        try await get("v1/config", language: "en", cacheKey: "config")
    }

    // MARK: Plumbing

    private func get<T: Decodable>(
        _ path: String, query: [String: String] = [:], language: String, cacheKey: String, token: String? = nil,
        headers: [String: String] = [:]
    ) async throws -> T {
        var components = URLComponents(url: baseURL.appending(path: path), resolvingAgainstBaseURL: false)!
        components.queryItems = (query.merging(["locale": language]) { a, _ in a }).map { URLQueryItem(name: $0, value: $1) }
        var request = URLRequest(url: components.url!)
        request.setValue(language, forHTTPHeaderField: "Accept-Language")
        if let token { request.setValue("Bearer \(token)", forHTTPHeaderField: "Authorization") }
        for (name, value) in headers { request.setValue(value, forHTTPHeaderField: name) }
        let key = "\(language)/\(cacheKey)"

        do {
            let (data, response) = try await session.data(for: request)
            try Self.check(response, data: data)
            let value = try Self.decode(T.self, from: data)
            await cache.store(data, for: key)
            return value
        } catch let error as URLError where error.isConnectivity {
            guard let cached = await cache.data(for: key) else { throw APIError.offline }
            return try Self.decode(T.self, from: cached)
        }
    }

    static func check(_ response: URLResponse, data: Data) throws {
        guard let http = response as? HTTPURLResponse else { return }
        switch http.statusCode {
        case 200..<300: return
        case 401: throw APIError.unauthorized
        case 404: throw APIError.notFound
        default:
            struct E: Decodable { let error: String }
            throw APIError.server(status: http.statusCode, code: try? JSONDecoder().decode(E.self, from: data).error)
        }
    }

    static func decode<T: Decodable>(_ type: T.Type, from data: Data) throws -> T {
        do { return try decoder.decode(T.self, from: data) } catch { throw APIError.decoding }
    }
}

private extension URLError {
    var isConnectivity: Bool {
        [.notConnectedToInternet, .networkConnectionLost, .timedOut, .cannotFindHost, .cannotConnectToHost, .dataNotAllowed]
            .contains(code)
    }
}
