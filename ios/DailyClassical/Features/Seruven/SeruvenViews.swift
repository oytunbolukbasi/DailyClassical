import SwiftUI

// Bestecinin Serüveni / The Composer's Journey / Lebenswege (1.7): S1 home, S2 composer, the myth
// list, S3 (composer sheet section) and S4 (the piece page's bridge). Copy stays polite.

/// Keşfet-style page: the system back button (glass), the app's gutter and background.
private struct SeruvenPage<Content: View>: View {
    let navTitle: Text
    @ViewBuilder let content: Content

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 0) { content }
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding(.top, 12)
                .padding(.bottom, 40)
        }
        .background(Palette.background)
        .navigationTitle(navTitle)
        .navigationBarTitleDisplayMode(.inline)
        .toolbar(removing: .title)
    }
}

// MARK: - S1 home

struct SeruvenHomeScreen: View {
    @Environment(SeruvenStore.self) private var store
    @Environment(ContentStore.self) private var content
    @Environment(EntitlementStore.self) private var entitlements
    @Environment(AppRouter.self) private var router
    @State private var expanded: String?
    @State private var showsAllComposers = false
    /// The home lists the first eight composers (the server's order), then "All composers (59) ›".
    private let composerLimit = 8

    var body: some View {
        SeruvenPage(navTitle: Text("seruven.name")) {
            VStack(alignment: .leading, spacing: 0) {
                Text("seruven.name")
                    .font(Typography.display)
                    .lineHeight(1.1, literata: 34)
                    .tracking(-0.34)
                    .foregroundStyle(Palette.ink)
                    .fixedSize(horizontal: false, vertical: true)
                    .accessibilityAddTraits(.isHeader)
                Text("seruven.intro")
                    .font(Typography.body15)
                    .lineHeight(1.5)
                    .foregroundStyle(Palette.ink2)
                    .fixedSize(horizontal: false, vertical: true)
                    .padding(.top, 10)
                if let featured = store.featured { featuredBlock(featured) }
            }
            .padding(.horizontal, Spacing.pageGutter)

            if let index = store.index.value {
                if !index.myths.isEmpty {
                    sectionHeader("seruven.myths.title") { router.searchPath.append(BrowseRoute.seruvenMyths) }
                        .padding(.top, 34)
                    MomentStrip(items: index.myths).padding(.top, 14)
                }
                Text("seruven.composers")
                    .font(Typography.titleS)
                    .foregroundStyle(Palette.ink)
                    .padding(.horizontal, Spacing.pageGutter)
                    .padding(.top, 34)
                    .accessibilityAddTraits(.isHeader)
                let shown = showsAllComposers ? index.composers : Array(index.composers.prefix(composerLimit))
                VStack(spacing: 0) {
                    ForEach(Array(shown.enumerated()), id: \.element.id) { i, composer in
                        composerRow(composer, isExpanded: (expanded ?? index.composers.first?.id) == composer.id, first: i == 0)
                    }
                    if shown.count < index.composers.count {
                        Button { withAnimation(.easeOut(duration: 0.25)) { showsAllComposers = true } } label: {
                            Text("seruven.composers.all \(index.composers.count)")
                                .font(Typography.body15)
                                .foregroundStyle(Palette.accent)
                                .padding(.vertical, 18)
                                .frame(maxWidth: .infinity, alignment: .leading)
                                .contentShape(.rect)
                        }
                        .buttonStyle(.plain)
                        .overlay(alignment: .top) { Rectangle().fill(Palette.rule).frame(height: 1) }
                        .padding(.horizontal, Spacing.pageGutter)
                    }
                }
                .padding(.top, 10)
            } else if case .failed = store.index {
                EmptyStateView(title: Text("seruven.error.title"), message: Text("seruven.error.message")) {
                    Button("state.retry") { Task { await store.reload(language: store.language) } }.buttonStyle(.retry)
                }
                .padding(.top, 60)
            }
        }
        .task { if store.index.value == nil { await store.reload(language: content.language) } }
    }

    private func featuredBlock(_ m: SeruvenSummary) -> some View {
        Button { router.story = m.id } label: {
            VStack(alignment: .leading, spacing: 0) {
                let crop = SceneCrop.thumb(for: m.id)
                Group {
                    if m.hook == nil { SeruvenThumb(summary: m, radius: 16) } else { SceneImage(url: m.hook, zoom: crop.zoom, cx: crop.cx, cy: crop.cy) }
                }
                    .frame(height: 236)
                    .clipShape(.rect(cornerRadius: 16, style: .continuous))
                    .overlay(RoundedRectangle(cornerRadius: 16, style: .continuous).strokeBorder(Palette.rule, lineWidth: 0.5))
                SectionLabel("seruven.featured", color: Palette.accent).padding(.top, 12)
                Text(verbatim: m.title)
                    .font(Typography.titleM)
                    .lineHeight(1.25, literata: 24)
                    .foregroundStyle(Palette.ink)
                    .multilineTextAlignment(.leading)
                    .padding(.top, 4)
                SeruvenMeta(summary: m, showsComposer: true).padding(.top, 2)
            }
            .contentShape(.rect)
        }
        .buttonStyle(.plain)
        .padding(.top, 22)
    }

    private func sectionHeader(_ key: LocalizedStringKey, all: @escaping () -> Void) -> some View {
        HStack(alignment: .firstTextBaseline) {
            Text(key)
                .font(Typography.titleS)
                .foregroundStyle(Palette.ink)
                .accessibilityAddTraits(.isHeader)
            Spacer()
            Button(action: all) {
                Text("seruven.all").font(Typography.body15).foregroundStyle(Palette.accent)
            }
            .buttonStyle(.plain)
        }
        .padding(.horizontal, Spacing.pageGutter)
    }

    @ViewBuilder
    private func composerRow(_ c: SeruvenComposer, isExpanded: Bool, first: Bool) -> some View {
        let read = c.moments.filter { store.isRead($0.id) }.count
        Button {
            withAnimation(.easeOut(duration: 0.25)) { expanded = isExpanded ? "" : c.id }
        } label: {
            HStack(spacing: 14) {
                composerPortrait(c)
                VStack(alignment: .leading, spacing: 2) {
                    Text(verbatim: c.name)
                        .font(Typography.literata(18, .medium, relativeTo: .body))
                        .foregroundStyle(Palette.ink)
                    Text(read > 0 ? "seruven.composer.metaRead \(c.moments.count) \(read)" : "seruven.composer.meta \(c.moments.count)")
                        .font(Typography.meta13)
                        .foregroundStyle(Palette.ink2)
                }
                Spacer()
                Image("chevron-down").renderingMode(.template).resizable().scaledToFit()
                    .frame(width: 14, height: 14)
                    .foregroundStyle(Palette.ink2)
                    .rotationEffect(.degrees(isExpanded ? 180 : 0))
                    .accessibilityHidden(true)
            }
            .padding(.vertical, 12)
            .contentShape(.rect)
        }
        .buttonStyle(.plain)
        .overlay(alignment: .top) { if !first { Rectangle().fill(Palette.rule).frame(height: 1) } }
        .padding(.horizontal, Spacing.pageGutter)
        .accessibilityValue(Text(isExpanded ? "seruven.expanded" : "seruven.collapsed"))
        if isExpanded {
            MomentStrip(items: c.moments)
            Button { router.searchPath.append(BrowseRoute.seruvenComposer(c.id)) } label: {
                Text(allMomentsKey(c))
                    .font(Typography.body15)
                    .foregroundStyle(Palette.accent)
                    .padding(.top, 8)
                    .padding(.bottom, 16)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .contentShape(.rect)
            }
            .buttonStyle(.plain)
            .padding(.horizontal, Spacing.pageGutter)
        }
    }

    private func allMomentsKey(_ c: SeruvenComposer) -> LocalizedStringKey {
        let short = content.composers[c.id]?.shortName ?? c.name.components(separatedBy: " ").last ?? c.name
        let possessive = content.composers[c.id].map { BirthdayCopy.possessive($0, code: content.language) } ?? short
        return "seruven.composer.all \(possessive) \(short)"
    }

    private func composerPortrait(_ c: SeruvenComposer) -> some View {
        let p = content.composers[c.id]?.portrait
        return PaintingImage(url: p?.thumbUrl ?? p?.imageUrl ?? c.portrait, focus: UnitPoint(x: 0.5, y: p?.focalY ?? 0.25), variant: .thumb)
            .frame(width: 52, height: 52)
            .clipShape(.rect(cornerRadius: 8, style: .continuous))
            .accessibilityHidden(true)
    }
}

/// "Ludwig van Beethoven · 1802 · 9 kart · Ücretsiz", "🔒 9 kart", "Okundu".
struct SeruvenMeta: View {
    let summary: SeruvenSummary
    var showsComposer = false
    var font: Font = Typography.meta13
    @Environment(SeruvenStore.self) private var store
    @Environment(ContentStore.self) private var content
    @Environment(EntitlementStore.self) private var entitlements

    var body: some View {
        let locked = store.isLocked(summary, premium: entitlements.isPremium)
        HStack(spacing: 4) {
            if locked && !store.isRead(summary.id) { Icon("lock", size: 13, relativeTo: .footnote) }
            text
        }
        .font(font)
        .foregroundStyle(Palette.ink2)
    }

    private var text: Text {
        var parts: [Text] = []
        if showsComposer {
            if let name = store.index.value?.composer(of: summary.id)?.name
                ?? summary.composer.flatMap({ content.composers[$0.id]?.name ?? ($0.name.isEmpty ? nil : $0.name) }) {
                parts.append(Text(verbatim: name))
            }
            if let y = summary.year, !summary.isMyth { parts.append(Text(verbatim: String(y))) }
        }
        if store.isRead(summary.id) {
            parts.append(Text("seruven.read"))
            return joined(parts)
        }
        if let n = summary.cardCount { parts.append(Text("seruven.cards \(n)")) }
        if summary.free || summary.isMyth, !entitlements.isPremium { parts.append(Text("seruven.free")) }
        return joined(parts)
    }
}

// MARK: - Strip of moment cards

/// A horizontal strip of cards (S1, S3): the hook at 132 × 176, the year (or the myth's composer)
/// in accent, the title and a meta line. On some widths the cards are a little larger or smaller,
/// so that a strip that scrolls never looks complete: about half of a card shows at the edge.
struct MomentStrip: View {
    let items: [SeruvenSummary]
    @Environment(AppRouter.self) private var router

    private static let spacing: CGFloat = 12

    /// The card width nearest the design's 132 pt that leaves 40–60 % of a card at the edge. The
    /// margins are equal, so the first card is cut the same way at the end of the strip.
    static func cardWidth(in width: CGFloat) -> CGFloat {
        let design: CGFloat = 132
        let room = width - Spacing.pageGutter
        let widths = (1...12).compactMap { (whole: Int) -> CGFloat? in
            let cards = room - CGFloat(whole) * spacing
            guard cards > 0 else { return nil }
            return min(max(design, cards / (CGFloat(whole) + 0.6)), cards / (CGFloat(whole) + 0.4))
        }
        return widths.min { abs($0 - design) < abs($1 - design) } ?? design
    }

    var body: some View {
        ScrollView(.horizontal) {
            HStack(alignment: .top, spacing: Self.spacing) {
                ForEach(items) { item in
                    Button { router.story = item.id } label: { MomentCard(summary: item) }
                        .buttonStyle(.plain)
                }
            }
            .padding(.horizontal, Spacing.pageGutter)
        }
        .scrollIndicators(.hidden)
    }
}

struct MomentCard: View {
    let summary: SeruvenSummary
    @Environment(SeruvenStore.self) private var store
    @Environment(ContentStore.self) private var content
    @Environment(EntitlementStore.self) private var entitlements

    /// The API sends a myth's composer as an id: the short name comes from the composer list.
    private var mythComposer: String {
        guard let ref = summary.composer else { return "" }
        return content.composers[ref.id]?.shortName ?? (ref.name.isEmpty ? ref.id.capitalized : ref.name)
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            Color.clear
                .aspectRatio(132 / 176, contentMode: .fit)
                .overlay { SeruvenThumb(summary: summary) }
                .clipShape(.rect(cornerRadius: 12, style: .continuous))
                .overlay(alignment: .topTrailing) {
                    if store.isRead(summary.id) {
                        Icon("checkmark", size: 16)
                            .foregroundStyle(Palette.accent)
                            .frame(width: 28, height: 28)
                            .background(Palette.background, in: .circle)
                            .overlay(Circle().strokeBorder(Palette.rule, lineWidth: 0.5))
                            .padding(8)
                    }
                }
            Text(verbatim: summary.isMyth ? mythComposer : summary.year.map(String.init) ?? "")
                .font(Typography.stopTime)
                .foregroundStyle(Palette.accent)
                .padding(.top, 9)
            Text(quizMarkdown(summary.title))
                .font(Typography.rowTitleXS)
                .lineHeight(1.25, literata: 15)
                .foregroundStyle(Palette.ink)
                .lineLimit(3)
                .multilineTextAlignment(.leading)
                .fixedSize(horizontal: false, vertical: true)
                .padding(.top, 2)
            SeruvenMeta(summary: summary, font: Typography.caption).padding(.top, 3)
        }
        .containerRelativeFrame(.horizontal, alignment: .leading) { width, _ in MomentStrip.cardWidth(in: width) }
        .contentShape(.rect)
        .accessibilityElement(children: .combine)
        .accessibilityAddTraits(.isButton)
    }
}

/// A moment's hook as a thumbnail; a dashed paper card with the myth mark when it has none yet.
struct SeruvenThumb: View {
    let summary: SeruvenSummary
    var radius: CGFloat = 12

    var body: some View {
        if let hook = summary.hook {
            let crop = SceneCrop.thumb(for: summary.id)
            SceneImage(url: hook, zoom: crop.zoom, cx: crop.cx, cy: crop.cy)
        } else {
            ZStack {
                Palette.surface
                Icon(summary.isMyth ? "myth" : "doc", size: 22).foregroundStyle(Palette.ink3)
            }
            .overlay(RoundedRectangle(cornerRadius: radius, style: .continuous)
                .strokeBorder(Palette.ink3.opacity(0.6), style: StrokeStyle(lineWidth: 1, dash: [4, 3])))
        }
    }
}

// MARK: - S2 composer

struct SeruvenComposerScreen: View {
    let composerID: String
    @Environment(SeruvenStore.self) private var store
    @Environment(ContentStore.self) private var content
    @Environment(AppRouter.self) private var router

    var body: some View {
        let composer = store.index.value?.composers.first { $0.id == composerID }
        let myths = store.index.value?.myths.filter { $0.composer?.id == composerID } ?? []
        SeruvenPage(navTitle: Text(verbatim: composer?.name ?? "")) {
            VStack(alignment: .leading, spacing: 0) {
                SectionLabel("seruven.name", color: Palette.accent)
                Text(verbatim: composer?.name ?? "")
                    .font(Typography.titleXL)
                    .tracking(-0.3)
                    .foregroundStyle(Palette.ink)
                    .fixedSize(horizontal: false, vertical: true)
                    .padding(.top, 6)
                    .accessibilityAddTraits(.isHeader)
                if let composer { meta(composer).padding(.top, 4) }
                VStack(spacing: 0) {
                    ForEach(composer?.moments ?? []) { SeruvenRow(summary: $0) }
                }
                .padding(.top, 18)
                if !myths.isEmpty {
                    Text("seruven.myths.title")
                        .font(Typography.titleS)
                        .foregroundStyle(Palette.ink)
                        .padding(.top, 34)
                        .padding(.bottom, 10)
                        .accessibilityAddTraits(.isHeader)
                    VStack(spacing: 0) {
                        ForEach(myths) { SeruvenRow(summary: $0) }
                    }
                }
            }
            .padding(.horizontal, Spacing.pageGutter)
        }
    }

    private func meta(_ c: SeruvenComposer) -> some View {
        let read = c.moments.filter { store.isRead($0.id) }.count
        var parts: [Text] = []
        if let b = c.birthYear ?? content.composers[c.id]?.birthYear, let d = c.deathYear ?? content.composers[c.id]?.deathYear {
            parts.append(Text(verbatim: "\(b) – \(d)"))
        }
        parts.append(Text("seruven.moments \(c.moments.count)"))
        if read > 0 { parts.append(Text("seruven.readCount \(read)")) }
        return joined(parts)
            .font(Typography.meta14)
            .foregroundStyle(Palette.ink2)
    }
}

/// S2 row: 66 × 88 thumbnail, the year (accent), the title (Literata 18), place and cards, a check
/// once read, a lock when Premium; myths end with a chevron.
struct SeruvenRow: View {
    let summary: SeruvenSummary
    @Environment(SeruvenStore.self) private var store
    @Environment(EntitlementStore.self) private var entitlements
    @Environment(AppRouter.self) private var router

    var body: some View {
        let locked = store.isLocked(summary, premium: entitlements.isPremium)
        let read = store.isRead(summary.id)
        Button { router.story = summary.id } label: {
            HStack(spacing: 14) {
                SeruvenThumb(summary: summary, radius: 8)
                    .frame(width: 66, height: 88)
                    .clipShape(.rect(cornerRadius: 8, style: .continuous))
                VStack(alignment: .leading, spacing: 2) {
                    if let y = summary.year, !summary.isMyth {
                        Text(verbatim: String(y)).font(Typography.stopTime).foregroundStyle(Palette.accent)
                    }
                    Text(quizMarkdown(summary.title))
                        .font(Typography.literata(18, .medium, relativeTo: .body))
                        .lineHeight(1.25, literata: 18)
                        .foregroundStyle(Palette.ink)
                        .multilineTextAlignment(.leading)
                        .fixedSize(horizontal: false, vertical: true)
                    rowMeta.font(Typography.meta13).foregroundStyle(Palette.ink2)
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                if summary.isMyth {
                    Image("chevron-forward-small").renderingMode(.template).resizable().scaledToFit()
                        .frame(width: 8, height: 14).foregroundStyle(Palette.ink3)
                } else if read {
                    Icon("checkmark", size: 18).foregroundStyle(Palette.accent)
                } else if locked {
                    Icon("lock", size: 18).foregroundStyle(Palette.ink3)
                }
            }
            .padding(.vertical, 12)
            .contentShape(.rect)
        }
        .buttonStyle(.plain)
        .hairlineTop()
        .accessibilityValue(read ? Text("seruven.read") : locked ? Text("common.locked.accessibilityLabel") : Text(verbatim: ""))
    }

    private var rowMeta: Text {
        var parts: [Text] = []
        if let p = summary.placeName { parts.append(Text(verbatim: p)) }
        if let n = summary.cardCount { parts.append(Text("seruven.cards \(n)")) }
        if summary.isMyth, !entitlements.isPremium { parts.append(Text("seruven.free")) }
        return joined(parts)
    }
}

// MARK: - All myths

struct SeruvenMythsScreen: View {
    @Environment(SeruvenStore.self) private var store

    var body: some View {
        SeruvenPage(navTitle: Text("seruven.myths.title")) {
            VStack(alignment: .leading, spacing: 0) {
                Text("seruven.myths.title")
                    .font(Typography.display)
                    .lineHeight(1.1, literata: 34)
                    .tracking(-0.34)
                    .foregroundStyle(Palette.ink)
                    .fixedSize(horizontal: false, vertical: true)
                    .accessibilityAddTraits(.isHeader)
                Text("seruven.myths.intro")
                    .font(Typography.body15)
                    .lineHeight(1.5)
                    .foregroundStyle(Palette.ink2)
                    .padding(.top, 10)
                VStack(spacing: 0) {
                    ForEach(store.index.value?.myths ?? []) { SeruvenRow(summary: $0) }
                }
                .padding(.top, 18)
            }
            .padding(.horizontal, Spacing.pageGutter)
        }
    }
}

// MARK: - S3 composer sheet section

/// In the composer sheet, after the bio: "BESTECİNİN SERÜVENİ" with "7 moments ›" and the strip.
struct SeruvenComposerSection: View {
    let composerID: String
    @Environment(SeruvenStore.self) private var store
    @Environment(AppRouter.self) private var router

    var body: some View {
        if let composer = store.index.value?.composers.first(where: { $0.id == composerID }), !composer.moments.isEmpty {
            VStack(alignment: .leading, spacing: 0) {
                HStack(alignment: .firstTextBaseline) {
                    SectionLabel("seruven.name")
                    Spacer()
                    Button {
                        router.sheet = nil
                        router.pathRoot = nil
                        router.tab = .search
                        router.searchQuery = ""
                        var path = NavigationPath()
                        path.append(BrowseRoute.seruven)
                        path.append(BrowseRoute.seruvenComposer(composerID))
                        router.searchPath = path
                    } label: {
                        Text("seruven.momentsLink \(composer.moments.count)")
                            .font(Typography.body15)
                            .foregroundStyle(Palette.accent)
                    }
                    .buttonStyle(.plain)
                }
                .padding(.horizontal, Spacing.pageGutter)
                MomentStrip(items: composer.moments)
                    .padding(.top, 12)
            }
            .padding(.top, 30)
        }
    }
}

// MARK: - S4 piece bridge

/// At the end of a piece page: "THIS PIECE'S STORY" and a card to the moment (or myth) whose
/// "Listen now" card is this piece. Shown only when there is one.
struct SeruvenPieceBridge: View {
    let pieceID: String
    @Environment(SeruvenStore.self) private var store
    @Environment(EntitlementStore.self) private var entitlements
    @Environment(AppRouter.self) private var router

    var body: some View {
        if let story = store.index.value?.stories(for: pieceID).first {
            let locked = store.isLocked(story, premium: entitlements.isPremium)
            VStack(alignment: .leading, spacing: 0) {
                SectionLabel("seruven.bridge.title")
                Button { router.story = story.id } label: {
                    HStack(spacing: 16) {
                        SeruvenThumb(summary: story, radius: 8)
                            .frame(width: 84, height: 112)
                            .clipShape(.rect(cornerRadius: 8, style: .continuous))
                        VStack(alignment: .leading, spacing: 0) {
                            Text(story.isMyth ? "seruven.myths.title" : "seruven.name")
                                .font(Typography.stopTime)
                                .foregroundStyle(Palette.accent)
                            Text(quizMarkdown(story.title))
                                .font(Typography.titleS)
                                .lineHeight(1.25, literata: 20)
                                .foregroundStyle(Palette.ink)
                                .multilineTextAlignment(.leading)
                                .fixedSize(horizontal: false, vertical: true)
                                .padding(.top, 3)
                            if let place = story.place {
                                Text(verbatim: place)
                                    .font(Typography.meta13)
                                    .foregroundStyle(Palette.ink2)
                                    .padding(.top, 3)
                            }
                            HStack(spacing: 4) {
                                if locked { Icon("lock", size: 13, relativeTo: .footnote) }
                                if let n = story.cardCount {
                                    Text("seruven.bridge.meta \(n) \(max(1, (n + 3) / 4))")
                                }
                            }
                            .font(Typography.meta13)
                            .foregroundStyle(Palette.ink2)
                            .padding(.top, 2)
                        }
                        .frame(maxWidth: .infinity, alignment: .leading)
                        Image("chevron-forward-small").renderingMode(.template).resizable().scaledToFit()
                            .frame(width: 8, height: 14).foregroundStyle(Palette.ink3)
                            .accessibilityHidden(true)
                    }
                    .padding(14)
                    .card()
                    .contentShape(.rect)
                }
                .buttonStyle(.plain)
                .padding(.top, 12)
                .accessibilityValue(locked ? Text("common.locked.accessibilityLabel") : Text(verbatim: ""))
            }
            .padding(.top, 36)
        }
    }
}
