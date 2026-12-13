import Foundation

/// GET /v1/seruven (project-knowledge/1.7-coding-plan.md, API): composers with their moments in
/// chronological order, the "Myth or fact?" items and the featured moment.
nonisolated struct SeruvenIndex: Decodable, Hashable, Sendable {
    let composers: [SeruvenComposer]
    let myths: [SeruvenSummary]
    var featured: String?

    enum CodingKeys: String, CodingKey { case composers, myths, featured }

    init(composers: [SeruvenComposer], myths: [SeruvenSummary], featured: String?) {
        self.composers = composers
        self.myths = myths
        self.featured = featured
    }

    init(from decoder: Decoder) throws {
        let c = try decoder.container(keyedBy: CodingKeys.self)
        composers = (try? c.decode(LossyList<SeruvenComposer>.self, forKey: .composers).elements) ?? []
        myths = (try? c.decode(LossyList<SeruvenSummary>.self, forKey: .myths).elements) ?? []
        featured = try c.decodeIfPresent(String.self, forKey: .featured)
    }

    /// Every moment and myth by id.
    func summary(_ id: String) -> SeruvenSummary? {
        for c in composers { if let m = c.moments.first(where: { $0.id == id }) { return m } }
        return myths.first { $0.id == id }
    }

    func composer(of momentID: String) -> SeruvenComposer? {
        composers.first { $0.moments.contains { $0.id == momentID } }
    }

    /// The moment told after `id` (the same composer's next one, chronologically; myths in order).
    func next(after id: String) -> SeruvenSummary? {
        if let c = composer(of: id), let i = c.moments.firstIndex(where: { $0.id == id }) {
            return c.moments.indices.contains(i + 1) ? c.moments[i + 1] : nil
        }
        if let i = myths.firstIndex(where: { $0.id == id }) { return myths.indices.contains(i + 1) ? myths[i + 1] : nil }
        return nil
    }

    /// Moments and myths whose "Listen now" card is `pieceID` (the piece page's bridge).
    func stories(for pieceID: String) -> [SeruvenSummary] {
        composers.flatMap(\.moments).filter { $0.piece == pieceID } + myths.filter { $0.piece == pieceID }
    }
}

nonisolated struct SeruvenComposer: Decodable, Hashable, Sendable, Identifiable {
    let id: String
    let name: String
    var shortName: String?
    var birthYear: Int?
    var deathYear: Int?
    var portrait: URL?
    let moments: [SeruvenSummary]

    enum CodingKeys: String, CodingKey { case id, name, shortName, birthYear, deathYear, portrait, moments }

    init(from decoder: Decoder) throws {
        let c = try decoder.container(keyedBy: CodingKeys.self)
        id = try c.decode(String.self, forKey: .id)
        name = try c.decode(String.self, forKey: .name)
        shortName = try? c.decodeIfPresent(String.self, forKey: .shortName)
        birthYear = try? c.decodeIfPresent(Int.self, forKey: .birthYear)
        deathYear = try? c.decodeIfPresent(Int.self, forKey: .deathYear)
        portrait = SeruvenAsset.image(c, .portrait)
        moments = (try? c.decode(LossyList<SeruvenSummary>.self, forKey: .moments).elements) ?? []
    }
}

/// A moment or myth as listed (no cards).
nonisolated struct SeruvenSummary: Decodable, Hashable, Sendable, Identifiable {
    let id: String
    let title: String
    /// "Heiligenstadt, near Vienna · 6 October 1802"; myths have none.
    var place: String?
    var year: Int?
    let free: Bool
    /// The hook illustration (9:16).
    var hook: URL?
    /// Number of cards, when the API sends it.
    var cardCount: Int?
    /// The piece of the "Listen now" card.
    var piece: String?
    /// Myths: the composer the story is about.
    var composer: Ref?

    /// The API sends the composer's id as a string (myths); fixtures and older shapes an object.
    struct Ref: Codable, Hashable, Sendable {
        let id: String
        let name: String

        init(id: String, name: String) { self.id = id; self.name = name }

        init(from decoder: Decoder) throws {
            if let id = try? decoder.singleValueContainer().decode(String.self) {
                self.init(id: id, name: "")
                return
            }
            let c = try decoder.container(keyedBy: CodingKeys.self)
            self.init(id: try c.decode(String.self, forKey: .id), name: (try? c.decode(String.self, forKey: .name)) ?? "")
        }

        private enum CodingKeys: String, CodingKey { case id, name }

        func encode(to encoder: Encoder) throws {
            var c = encoder.singleValueContainer()
            try c.encode(id)
        }
    }

    var isMyth: Bool { id.hasPrefix("myth-") }

    enum CodingKeys: String, CodingKey { case id, title, place, year, free, hook, cardCount, piece, composer }

    init(from decoder: Decoder) throws {
        let c = try decoder.container(keyedBy: CodingKeys.self)
        id = try c.decode(String.self, forKey: .id)
        title = try c.decode(String.self, forKey: .title)
        place = try c.decodeIfPresent(String.self, forKey: .place)
        year = try? c.decodeIfPresent(Int.self, forKey: .year)
        free = (try? c.decodeIfPresent(Bool.self, forKey: .free)) ?? false
        hook = SeruvenAsset.image(c, .hook)
        cardCount = try? c.decodeIfPresent(Int.self, forKey: .cardCount)
        piece = try? c.decodeIfPresent(String.self, forKey: .piece)
        composer = try? c.decodeIfPresent(Ref.self, forKey: .composer)
    }

    init(_ m: SeruvenMoment) {
        id = m.id; title = m.title; place = m.place; year = m.year; free = m.free; hook = m.hook
        cardCount = m.cards.count; piece = m.listenPiece; composer = m.composer
    }

    /// "Heiligenstadt, 1802": the first place name and the year (Discover tile, strips).
    var shortPlace: String? {
        let first = place?.components(separatedBy: " · ").first?.components(separatedBy: ",").first?
            .trimmingCharacters(in: .whitespaces)
        switch (first, year) {
        case let (p?, y?) where !p.isEmpty: return "\(p), \(y)"
        case let (p?, nil) where !p.isEmpty: return p
        case let (_, y?): return String(y)
        default: return nil
        }
    }

    /// "Heiligenstadt": the place before the date (lists).
    var placeName: String? {
        place?.components(separatedBy: " · ").first?.components(separatedBy: ",").first?.trimmingCharacters(in: .whitespaces)
    }
}

/// GET /v1/seruven/:id: a moment or myth with its cards.
nonisolated struct SeruvenMoment: Decodable, Hashable, Sendable, Identifiable {
    let id: String
    let title: String
    var place: String?
    /// `place` in display caps from the API, foreign names with a plain I in Turkish
    /// ("HEILIGENSTADT, VİYANA YAKINLARI"); older APIs don't send it.
    var placeCaps: String?
    var year: Int?
    let free: Bool
    var hook: URL?
    var composer: SeruvenSummary.Ref?
    /// The API's cards minus a "Listen now" card whose piece isn't published yet (piece null):
    /// a "listen to it" text with no button to open the piece is a dead end, so it isn't shown.
    let cards: [SeruvenCard]

    var isMyth: Bool { id.hasPrefix("myth-") }
    var listenPiece: String? { cards.first { $0.kind == .listen }?.piece }

    enum CodingKeys: String, CodingKey { case id, title, place, placeCaps, year, free, hook, composer, composerName, cards }

    init(from decoder: Decoder) throws {
        let c = try decoder.container(keyedBy: CodingKeys.self)
        id = try c.decode(String.self, forKey: .id)
        title = try c.decode(String.self, forKey: .title)
        place = try c.decodeIfPresent(String.self, forKey: .place)
        placeCaps = try? c.decodeIfPresent(String.self, forKey: .placeCaps)
        year = try? c.decodeIfPresent(Int.self, forKey: .year)
        free = (try? c.decodeIfPresent(Bool.self, forKey: .free)) ?? false
        hook = SeruvenAsset.image(c, .hook)
        let ref = try? c.decodeIfPresent(SeruvenSummary.Ref.self, forKey: .composer)
        let name = (try? c.decodeIfPresent(String.self, forKey: .composerName)) ?? ref?.name ?? ""
        composer = ref.map { SeruvenSummary.Ref(id: $0.id, name: name) }
        cards = ((try? c.decode(LossyList<SeruvenCard>.self, forKey: .cards).elements) ?? [])
            .filter { $0.kind != .listen || $0.piece != nil }
    }
}

nonisolated struct SeruvenCard: Decodable, Hashable, Sendable {
    enum Kind: String, Codable, Sendable { case hook, text, quote, archive, listen, sources, claim, verdict }

    struct Image: Codable, Hashable, Sendable {
        var url: URL?
        var credit: String?
        var licenseUrl: URL?

        enum CodingKeys: String, CodingKey { case url, credit, licenseUrl, license_url }

        init(from decoder: Decoder) throws {
            let c = try decoder.container(keyedBy: CodingKeys.self)
            url = SeruvenAsset.image(c, .url)
            credit = try c.decodeIfPresent(String.self, forKey: .credit)
            licenseUrl = (try? c.decodeIfPresent(URL.self, forKey: .licenseUrl)) ?? (try? c.decodeIfPresent(URL.self, forKey: .license_url))
        }

        func encode(to encoder: Encoder) throws {
            var c = encoder.container(keyedBy: CodingKeys.self)
            try c.encodeIfPresent(url, forKey: .url)
            try c.encodeIfPresent(credit, forKey: .credit)
            try c.encodeIfPresent(licenseUrl, forKey: .licenseUrl)
        }
    }

    let kind: Kind
    var text: String?
    /// D documented · P probable · L legend (legend cards carry a "Legend" tag).
    var status: String?
    var image: Image?
    /// Quote cards: the original-language line and who said it, where.
    var original: String?
    var attribution: String?
    /// Verdict cards: myth | fact | half | unknown, and its localized label.
    var verdict: String?
    var label: String?
    /// Listen cards: nil until the piece is published.
    var piece: String?
    /// Sources cards.
    var items: [String]?
}

/// Resolves image strings from the API and the fixtures: http(s) URLs as they are, and
/// "fixture:<path>" to a file in Resources/FeatureFixtures (previews and fixture builds).
nonisolated enum SeruvenAsset {
    private struct Object: Decodable { let url: String? }

    /// An image field: the API's `{ url, thumbUrl, width, height, placeholderColor }`, or a bare
    /// URL string (fixtures, older shapes).
    static func image<K: CodingKey>(_ c: KeyedDecodingContainer<K>, _ key: K) -> URL? {
        if let s = try? c.decodeIfPresent(String.self, forKey: key) { return url(s) }
        if let o = try? c.decodeIfPresent(Object.self, forKey: key) { return url(o.url) }
        return nil
    }

    static func url(_ string: String?) -> URL? {
        guard let string, !string.isEmpty else { return nil }
        if string.hasPrefix("fixture:") {
            let path = String(string.dropFirst("fixture:".count))
            let name = (path as NSString).deletingPathExtension
            return Bundle.main.url(forResource: (name as NSString).lastPathComponent,
                                   withExtension: (path as NSString).pathExtension,
                                   subdirectory: "FeatureFixtures/" + (name as NSString).deletingLastPathComponent)
        }
        return URL(string: string)
    }
}
