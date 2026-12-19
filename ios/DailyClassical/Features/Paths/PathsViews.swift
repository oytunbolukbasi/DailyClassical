import SwiftUI

// Dinleme Yolları / Listening Paths (1.8): the screens (design/listening-paths, boards L1, P1–P4,
// S1–S5, T2–T3, G1). Strings: ios/strings/paths.json; the paths' own texts come from the server.

// MARK: - Small parts

/// Rail dots (8 pt, 6 apart): filled = listened, ringed with a halo = next, hollow = ahead.
struct PathDots: View {
    let count: Int
    let isDone: (Int) -> Bool
    let next: Int?

    var body: some View {
        HStack(spacing: 6) {
            ForEach(0..<count, id: \.self) { i in
                ZStack {
                    if i == next { Circle().fill(Palette.accent.opacity(0.18)).frame(width: 15, height: 15) }
                    if isDone(i) {
                        Circle().fill(Palette.accent).frame(width: 8, height: 8)
                    } else {
                        Circle().strokeBorder(i == next ? Palette.accent : Palette.ink3, lineWidth: 1.5).frame(width: 8, height: 8)
                    }
                }
                .frame(width: 8, height: 8)
            }
        }
        .accessibilityHidden(true)
    }
}

/// The path icon (three dots, two links), drawn: the icon set has none yet.
struct PathGlyph: View {
    var size: CGFloat = 16
    var body: some View {
        Canvas { ctx, s in
            let pts = [CGPoint(x: s.width * 0.18, y: s.height * 0.78), CGPoint(x: s.width * 0.5, y: s.height * 0.5), CGPoint(x: s.width * 0.82, y: s.height * 0.22)]
            var line = Path(); line.move(to: pts[0]); line.addLine(to: pts[1]); line.addLine(to: pts[2])
            ctx.stroke(line, with: .foreground, lineWidth: 1.4)
            for p in pts { ctx.fill(Path(ellipseIn: CGRect(x: p.x - 2.2, y: p.y - 2.2, width: 4.4, height: 4.4)), with: .foreground) }
        }
        .frame(width: size, height: size)
        .accessibilityHidden(true)
    }
}

private struct ThumbImage: View {
    let pieceID: String
    var size: CGFloat = 52
    var body: some View {
        // The hero rendition: some bundled thumbs never drew in these frames (blank tiles).
        PaintingImage(url: BrowseArt.painting(pieceID))
            .frame(width: size, height: size)
            .clipShape(.rect(cornerRadius: Radius.thumbM, style: .continuous))
            .overlay(RoundedRectangle(cornerRadius: Radius.thumbM, style: .continuous).strokeBorder(Palette.rule, lineWidth: 0.5))
            .accessibilityHidden(true)
    }
}

/// A row of the path's step paintings (the "levha").
private struct PathPlate: View {
    let path: ListeningPath
    var height: CGFloat = 88
    var body: some View {
        BrowseStrip(images: path.steps.map { (BrowseArt.painting($0.pieceId), UnitPoint(x: 0.5, y: 0.35)) }, height: height)
    }
}

/// "Cover: Turner, *…*, 1812. Tate Britain, Londra." from the piece's painting (library or loaded piece).
private struct PieceCredit: View {
    let pieceID: String
    var isCover = false
    @Environment(ContentStore.self) private var content
    @Environment(\.locale) private var locale
    @State private var painting: Painting?

    var body: some View {
        Group {
            if let p = painting ?? content.library.value?.first(where: { $0.id == pieceID })?.painting {
                Text((isCover ? AttributedString(locale.string("paths.cover") + ": ") : AttributedString()) + p.credit)
                    .font(Typography.caption).lineHeight(1.4).foregroundStyle(Palette.ink3)
                    .fixedSize(horizontal: false, vertical: true)
            } else {
                Color.clear.frame(height: 16)
            }
        }
        .task(id: pieceID) {
            if content.library.value?.first(where: { $0.id == pieceID })?.painting == nil {
                painting = try? await content.piece(id: pieceID).painting
            }
        }
    }
}

/// Step row on the path page: rail dot + card (board P2).
private struct PathStepRow: View {
    let path: ListeningPath
    let index: Int
    let isLast: Bool
    /// Needs Premium (G1): says so, never dimmed; a tap asks first.
    let locked: Bool
    let open: () -> Void
    @Environment(PathStore.self) private var store

    var body: some View {
        let step = path.steps[index]
        let done = store.isListened(path.id, index)
        let isNext = store.nextStep(path) == index
        Button(action: open) {
            HStack(alignment: .top, spacing: 14) {
                VStack(spacing: 6) {
                    ZStack {
                        if isNext { Circle().fill(Palette.accent.opacity(0.18)).frame(width: 15, height: 15) }
                        if done { Circle().fill(Palette.accent).frame(width: 8, height: 8) }
                        else { Circle().strokeBorder(isNext ? Palette.accent : Palette.ink3, lineWidth: 1.5).frame(width: 8, height: 8) }
                    }
                    .frame(width: 14, height: 8)
                    if !isLast { Rectangle().fill(Palette.rule).frame(width: 1).frame(maxHeight: .infinity) }
                }
                .frame(width: 14)
                .padding(.top, 22)
                HStack(alignment: .top, spacing: 12) {
                    VStack(alignment: .leading, spacing: 4) {
                        HStack(spacing: 6) {
                            Text("paths.step \(index + 1) \(step.minutes)")
                            if done {
                                HStack(spacing: 3) { Icon("checkmark", size: 12); Text("paths.listened") }
                            } else if locked {
                                HStack(spacing: 3) { Icon("lock", size: 12); Text(verbatim: "Premium") }.foregroundStyle(Palette.ink2)
                            }
                        }
                        .font(Typography.stopTime).foregroundStyle(Palette.accent)
                        Text(verbatim: step.title).font(Typography.rowTitle).foregroundStyle(Palette.ink)
                        if let tempo = step.tempo {
                            Text(verbatim: tempo).font(Typography.meta13).foregroundStyle(Palette.ink2)
                        }
                        if isNext {
                            Text(verbatim: step.teaser).font(Typography.body15).foregroundStyle(Palette.ink2).padding(.top, 4)
                        }
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                    ThumbImage(pieceID: step.pieceId)
                }
                .multilineTextAlignment(.leading)
                .padding(.vertical, 14).padding(.leading, 18).padding(.trailing, 14)
                .card()
                .shadow(color: .black.opacity(isNext ? 0.07 : 0), radius: 12, y: 6)
                .padding(.bottom, isLast ? 0 : 12)
            }
            .contentShape(.rect)
        }
        .buttonStyle(.plain)
        .accessibilityElement(children: .combine)
        .accessibilityAddTraits(.isButton)
    }
}

/// The next step at the end of a step (S4).
private struct NextStepCard: View {
    let path: ListeningPath
    let index: Int
    var locked = false

    var body: some View {
        let step = path.steps[index]
        HStack(spacing: 14) {
            ThumbImage(pieceID: step.pieceId, size: 64)
            VStack(alignment: .leading, spacing: 3) {
                Text("paths.step.next \(step.minutes)").font(Typography.stopTime).foregroundStyle(Palette.accent)
                Text(verbatim: step.title).font(Typography.rowTitle).foregroundStyle(Palette.ink)
                Text(verbatim: step.teaser)
                    .font(Typography.meta13).foregroundStyle(Palette.ink2).lineLimit(2)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            Icon(locked ? "lock" : "chevron-forward", size: 18).foregroundStyle(Palette.ink3)
        }
        .multilineTextAlignment(.leading)
        .padding(12).padding(.trailing, 4)
        .card()
        .accessibilityElement(children: .combine)
        .accessibilityValue(locked ? Text("common.locked.accessibilityLabel") : Text(verbatim: ""))
    }
}

// MARK: - Rail card (R1-B: Keşfet's entry and the list's "Where you left off")

/// The path's steps laid flat across the card: filled = listened, ring = next, empty = ahead; the
/// line is accent up to the next step.
struct PathRail: View {
    let count: Int
    let isDone: (Int) -> Bool
    let next: Int?

    var body: some View {
        GeometryReader { geo in
            let w = geo.size.width - 8
            let x: (Int) -> CGFloat = { count > 1 ? 4 + w * CGFloat($0) / CGFloat(count - 1) : geo.size.width / 2 }
            let reach = next ?? (count - 1)
            ZStack(alignment: .topLeading) {
                Rectangle().fill(Palette.rule).frame(width: max(0, x(count - 1) - x(0)), height: 1).offset(x: x(0), y: 7.5)
                Rectangle().fill(Palette.accent).frame(width: max(0, x(reach) - x(0)), height: 1).offset(x: x(0), y: 7.5)
                ForEach(0..<count, id: \.self) { i in
                    ZStack {
                        if i == next { Circle().fill(Palette.accent.opacity(0.18)).frame(width: 15, height: 15) }
                        if isDone(i) {
                            Circle().fill(Palette.accent).frame(width: 8, height: 8)
                        } else {
                            Circle().fill(Palette.surface).frame(width: 8, height: 8)
                            Circle().strokeBorder(i == next ? Palette.accent : Palette.ink3, lineWidth: 1.5).frame(width: 8, height: 8)
                        }
                    }
                    .frame(width: 16, height: 16)
                    .position(x: x(i), y: 8)
                }
            }
        }
        .frame(height: 16)
        .accessibilityHidden(true)
    }
}

/// One paper card (136 pt): title + chevron, a subtitle, the rail, one line.
struct PathRailCard: View {
    let title: Text
    let subtitle: String
    let path: ListeningPath
    let line: String
    var lineIsAccent = true
    @Environment(PathStore.self) private var store

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            HStack(alignment: .firstTextBaseline) {
                title.font(Typography.titleS).lineHeight(1.25, literata: 20).foregroundStyle(Palette.ink)
                Spacer()
                Icon("chevron-forward", size: 18).foregroundStyle(Palette.ink3)
            }
            Text(verbatim: subtitle).font(Typography.meta13).foregroundStyle(Palette.ink2).padding(.top, 2)
            PathRail(count: path.steps.count, isDone: { store.isListened(path.id, $0) }, next: store.nextStep(path))
                .padding(.top, 15)
            Text(verbatim: line).font(Typography.meta13.weight(.medium)).foregroundStyle(lineIsAccent ? Palette.accent : Palette.ink2)
                .lineLimit(2).padding(.top, 13)
        }
        .multilineTextAlignment(.leading)
        .padding(.vertical, 16).padding(.horizontal, 18)
        .frame(maxWidth: .infinity, alignment: .leading)
        .card()
        .contentShape(.rect)
    }
}

/// Keşfet's way into the paths (R1-B): not started → the list; in progress → the next step directly
/// (back goes to the path page, then the list); just finished → the next path.
struct PathsDiscoverEntry: View {
    @Environment(PathStore.self) private var store
    @Environment(AppRouter.self) private var router
    @Environment(ContentStore.self) private var content
    @Environment(EntitlementStore.self) private var entitlements
    @Environment(\.locale) private var locale

    var body: some View {
        if let c = card {
            Button { open(c) } label: {
                PathRailCard(title: Text("paths.title"), subtitle: c.subtitle, path: c.path, line: c.line, lineIsAccent: c.accent)
            }
            .buttonStyle(.plain)
            .accessibilityElement(children: .ignore)
            .accessibilityAddTraits(.isButton)
            .accessibilityLabel(Text(verbatim: [locale.string("paths.title"), c.voice, c.line].joined(separator: ", ")))
        }
    }

    /// Not started: the list. Running: the next step, in the cover over the list (✕ leads there).
    private func open(_ c: Card) {
        router.searchPath.append(PathRoute.list)
        if let root = c.opens.first { router.openPath(root, c.opens.dropFirst().first) }
    }

    private struct Card {
        let path: ListeningPath
        let subtitle: String
        var voice: String
        let line: String
        var accent = true
        var opens: [PathRoute] = []
    }

    private var card: Card? {
        let free = store.freePath
        let current = store.current ?? store.paths.first { store.doneCount($0.id) > 0 && !store.isComplete($0) }
            ?? free.flatMap { store.isComplete($0) ? $0 : nil }
        if let p = current {
            if let next = store.nextStep(p) {
                let line = PathCopy.nextLine(p, next, store: store, locked: store.isLocked(p, next, premium: entitlements.isPremium, content: content), locale: locale)
                return Card(path: p, subtitle: p.name,
                            voice: locale.string("paths.voice.progress \(p.name) \(store.doneCount(p.id)) \(p.steps.count)"),
                            line: line.text, accent: line.accent, opens: line.locked ? [.path(p.id)] : [.path(p.id), .step(p.id, next)])
            }
            let subtitle = locale.string("paths.completedName \(p.label)")
            if let np = store.nextPath(after: p) {
                return Card(path: p, subtitle: subtitle, voice: subtitle, line: locale.string("paths.nextPathName \(np.label)"), opens: [.path(np.id)])
            }
            return Card(path: p, subtitle: subtitle, voice: subtitle, line: locale.string("paths.all"))
        }
        guard let free else { return nil }
        let subtitle = locale.string("paths.discover.subtitle \(store.paths.count)")
        return Card(path: free, subtitle: subtitle, voice: subtitle, line: locale.string("paths.discover.start \(free.label)"))
    }
}

// MARK: - All paths (L1)

struct PathsListScreen: View {
    @Environment(PathStore.self) private var store
    @Environment(AppRouter.self) private var router
    @Environment(ContentStore.self) private var content
    @Environment(EntitlementStore.self) private var entitlements
    @Environment(\.locale) private var locale

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 0) {
                Text("paths.title").font(Typography.display).tracking(-0.34).foregroundStyle(Palette.ink)
                    .accessibilityAddTraits(.isHeader)
                Text("paths.list.intro")
                    .font(Typography.body15).lineHeight(1.45).foregroundStyle(Palette.ink2).padding(.top, 8)
                if let p = store.running, let next = store.nextStep(p) {
                    // R1-L: the same rail card as Keşfet's entry.
                    SectionLabel("paths.list.continue").padding(.top, 28).padding(.bottom, 12)
                    let line = PathCopy.nextLine(p, next, store: store, locked: store.isLocked(p, next, premium: entitlements.isPremium, content: content), locale: locale)
                    Button { router.openPath(.path(p.id), line.locked ? nil : .step(p.id, next)) } label: {
                        PathRailCard(title: Text(verbatim: p.name), subtitle: locale.string("paths.meta \(p.steps.count) \(p.totalMinutes)"), path: p,
                                     line: line.text, lineIsAccent: line.accent)
                    }
                    .buttonStyle(.plain)
                }
                SectionLabel("paths.all").padding(.top, 30).padding(.bottom, 12)
                VStack(spacing: 24) {
                    ForEach(store.paths.filter { $0.id != store.running?.id }) { pathItem($0) }
                }
            }
            .padding(.top, 8)
            .gutter()
            .padding(.bottom, 120)
        }
        .background(Palette.background)
        .navigationBarTitleDisplayMode(.inline)
    }

    private func pathItem(_ p: ListeningPath) -> some View {
        Button { router.openPath(.path(p.id)) } label: {
            VStack(alignment: .leading, spacing: 6) {
                PathPlate(path: p)
                HStack(alignment: .center, spacing: 12) {
                    VStack(alignment: .leading, spacing: 1) {
                        Text(verbatim: p.name).font(Typography.titleS).foregroundStyle(Palette.ink)
                        Text(verbatim: meta(p)).font(Typography.meta13).foregroundStyle(Palette.ink2)
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                    if store.doneCount(p.id) > 0 {
                        PathDots(count: p.steps.count, isDone: { store.isListened(p.id, $0) }, next: store.nextStep(p))
                    } else {
                        Icon("chevron-forward", size: 18).foregroundStyle(Palette.ink3)
                    }
                }
                .multilineTextAlignment(.leading)
            }
            .contentShape(.rect)
        }
        .buttonStyle(.plain)
    }

    private func meta(_ p: ListeningPath) -> String {
        var s = locale.string("paths.meta \(p.steps.count) \(p.totalMinutes)")
        if store.isComplete(p) { s += " · " + locale.string("paths.completed") } else if p.free { s += " · " + locale.string("paths.allFree") }
        return s
    }
}

// MARK: - One path (P1–P4)

struct PathScreen: View {
    let pathID: String
    @Environment(PathStore.self) private var store
    @Environment(AppRouter.self) private var router
    @Environment(ContentStore.self) private var content
    @Environment(EntitlementStore.self) private var entitlements
    @Environment(\.locale) private var locale
    @State private var confirmReset = false
    @State private var showLock = false
    @State private var counted = false

    var body: some View {
        if let path = store.path(pathID) {
            page(path)
                .pathLock(isPresented: $showLock)
                .onAppear {
                    guard !counted else { return }
                    counted = true
                    Analytics.shared.pathOpened(path.id)
                }
        }
    }

    private func isLocked(_ path: ListeningPath, _ step: Int) -> Bool {
        store.isLocked(path, step, premium: entitlements.isPremium, content: content)
    }

    private func openStep(_ path: ListeningPath, _ step: Int) {
        if isLocked(path, step) { showLock = true; return }
        store.open(path.id)
        router.showInPath(.step(path.id, step))
    }

    private func page(_ path: ListeningPath) -> some View {
        let done = store.doneCount(path.id)
        let n = path.steps.count
        let next = store.nextStep(path)
        return ScrollView {
            VStack(alignment: .leading, spacing: 0) {
                PaintingImage(url: BrowseArt.painting(path.cover))
                    .containerRelativeFrame(.vertical) { h, _ in HeroHeight.piece(in: h) }
                    .frame(maxWidth: .infinity)
                    .accessibilityHidden(true)
                VStack(alignment: .leading, spacing: 0) {
                    PieceCredit(pieceID: path.cover, isCover: true).padding(.top, 14)
                    HStack {
                        SectionLabel("paths.path")
                        Spacer()
                        PathDots(count: n, isDone: { store.isListened(path.id, $0) }, next: next)
                    }
                    .padding(.top, 26)
                    Text(verbatim: path.name).font(Typography.titleXL).lineHeight(1.15, literata: 30).tracking(-0.3)
                        .foregroundStyle(Palette.ink).padding(.top, 10).accessibilityAddTraits(.isHeader)
                    Text(verbatim: meta(path, done: done)).font(Typography.meta14).foregroundStyle(Palette.ink2).padding(.top, 10)
                    Text(verbatim: path.hook).font(Typography.hookL).lineHeight(1.45, literata: 19).foregroundStyle(Palette.ink).padding(.top, 16)

                    VStack(alignment: .leading, spacing: 14) {
                        SectionLabel("paths.section.about")
                        Text(verbatim: path.intro).readingStyle()
                    }
                    .padding(.top, 22)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .hairlineTop()
                    .padding(.top, 28)

                    if !path.learn.isEmpty {
                        SectionLabel("paths.section.learn").padding(.top, 30).padding(.bottom, 12)
                        VStack(alignment: .leading, spacing: 10) {
                            ForEach(Array(path.learn.enumerated()), id: \.offset) { i, line in
                                HStack(alignment: .firstTextBaseline, spacing: 8) {
                                    Text(verbatim: "\(i + 1)").font(Typography.reading).foregroundStyle(Palette.accent).frame(width: 24, alignment: .leading)
                                    Text(verbatim: line).readingStyle()
                                }
                            }
                        }
                    }

                    SectionLabel("paths.section.steps").padding(.top, 34).padding(.bottom, 14)
                    ForEach(path.steps.indices, id: \.self) { i in
                        PathStepRow(path: path, index: i, isLast: i == n - 1, locked: isLocked(path, i)) { openStep(path, i) }
                    }
                    Text(path.free || entitlements.isPremium ? "paths.note.open" : "paths.note.premium")
                        .font(Typography.caption).lineHeight(1.4).foregroundStyle(Palette.ink3)
                        .padding(.top, 18).padding(.leading, 28)
                    if done > 0 {
                        Button { confirmReset = true } label: { Text("paths.reset") }
                            .buttonStyle(.dcTextLink)
                            // On the button itself: iOS points the question at the view it hangs on.
                            .confirmationDialog(Text("paths.reset.confirm"), isPresented: $confirmReset, titleVisibility: .visible) {
                                Button(role: .destructive) { store.reset(path.id) } label: { Text("paths.reset") }
                            }
                            .padding(.top, 10).padding(.leading, 28)
                    }
                    Color.clear.frame(height: 130)
                }
                .gutter()
            }
        }
        .scrollEdgeEffectStyle(.soft, for: .top)
        .ignoresSafeArea(edges: .top)
        .background(Palette.background)
        .navigationBarTitleDisplayMode(.inline)
        .hidesTabBar()
        .overlay(alignment: .bottom) {
            ZStack(alignment: .bottom) {
                BottomFade()
                let locked = isLocked(path, next ?? 0)
                PrimaryGlassButton(title: primaryLabel(done: done, next: next, locked: locked), locked: locked) { openStep(path, next ?? 0) }
                .padding(.bottom, 40)
            }
            .ignoresSafeArea(edges: .bottom)
        }
    }

    private func meta(_ p: ListeningPath, done: Int) -> String {
        var s = locale.string("paths.metaLong \(p.steps.count) \(p.totalMinutes)")
        if done == p.steps.count {
            s += " · " + locale.string("paths.completed")
        } else if done > 0 {
            s += " · " + locale.string("paths.listenedOf \(done) \(p.steps.count)")
        }
        return s
    }

    private func primaryLabel(done: Int, next: Int?, locked: Bool) -> LocalizedStringKey {
        if locked { return "paths.continuePremium" }
        guard let next else { return "paths.again" }
        return done == 0 ? "paths.begin" : "paths.continueStep \(next + 1)"
    }
}

// MARK: - One step (S1–S4)

struct PathStepScreen: View {
    let pathID: String
    let index: Int
    @Environment(PathStore.self) private var store
    @Environment(ContentStore.self) private var content
    @Environment(LanguageSettings.self) private var language
    @State private var piece: Piece?
    @State private var failure: APIError?
    @State private var counted = false

    var body: some View {
        Group {
            if let path = store.path(pathID), path.steps.indices.contains(index) {
                if let p = piece ?? content.cachedPiece(id: path.steps[index].pieceId) {
                    PathStepContent(path: path, index: index, piece: p)
                } else if let failure {
                    EmptyStateView(icon: failure.isOffline ? "offline" : nil,
                                   title: failure.isOffline ? Text("state.offline.title") : Text("state.error.generic"),
                                   message: failure.isOffline ? Text("state.offline.body") : Text("state.error.body")) {
                        Button("state.retry") { Task { await load(path) } }.buttonStyle(.retry)
                    }
                } else {
                    PieceSkeleton()
                }
            }
        }
        .background(Palette.background)
        .hidesTabBar()
        .task(id: "\(pathID)/\(index)/\(language.code)") {
            guard let path = store.path(pathID), path.steps.indices.contains(index) else { return }
            store.open(pathID)
            if !counted { counted = true; Analytics.shared.pathStepOpened(pathID, step: index) }
            await load(path)
        }
    }

    private func load(_ path: ListeningPath) async {
        failure = nil
        do { piece = try await content.piece(id: path.steps[index].pieceId) } catch {
            if !Task.isCancelled { failure = error as? APIError ?? .offline }
        }
    }
}

private struct PathStepContent: View {
    let path: ListeningPath
    let index: Int
    let piece: Piece
    @Environment(PathStore.self) private var store
    @Environment(AppRouter.self) private var router
    @Environment(ContentStore.self) private var content
    @Environment(EntitlementStore.self) private var entitlements
    @Environment(\.openURL) private var openURL
    @Environment(\.locale) private var locale
    @State private var showLock = false
    /// "Shall we remind you tomorrow?", asked once, after the first "I've listened" ever.
    @State private var asksReminder = false
    @State private var showGlossary = false
    @State private var endVisible = false
    @State private var position = ScrollPosition(edge: .top)

    private var step: ListeningPath.Step { path.steps[index] }
    private var movement: Movement? { piece.document.movements.first { $0.index == step.movement } ?? piece.document.movements.first }
    private var listenedDay: String? { store.listenedDay(path.id, index) }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 0) {
                PaintingImage(url: piece.painting?.imageUrl ?? BrowseArt.painting(piece.id))
                    .frame(height: 232)
                    .frame(maxWidth: .infinity)
                    .accessibilityHidden(true)
                VStack(alignment: .leading, spacing: 0) {
                    if let painting = piece.painting { PaintingCaption(painting: painting).padding(.top, 14) }
                    HStack {
                        SectionLabel("paths.step.header \(path.label) \(index + 1) \(path.steps.count)")
                        Spacer(minLength: 12)
                        PathDots(count: path.steps.count, isDone: { store.isListened(path.id, $0) }, next: index)
                    }
                    .padding(.top, 24)
                    ComposerLink(name: piece.composer.name) { router.present(.composer(piece.composer)) }.padding(.top, 14)
                    Text(verbatim: step.title).font(Typography.titleXL).lineHeight(1.15, literata: 30).tracking(-0.3)
                        .foregroundStyle(Palette.ink).padding(.top, 10).accessibilityAddTraits(.isHeader)
                    Text(verbatim: metaLine).font(Typography.meta14).foregroundStyle(Palette.ink2).padding(.top, 10)

                    VStack(alignment: .leading, spacing: 14) {
                        SectionLabel("paths.step.why")
                        Text(verbatim: step.bridge).readingStyle()
                    }
                    .padding(.top, 22)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .hairlineTop()
                    .padding(.top, 26)

                    if let m = movement {
                        if let summary = m.summary, !summary.isEmpty {
                            VStack(alignment: .leading, spacing: 14) {
                                SectionLabel("paths.step.inMovement")
                                RichTextView(source: summary)
                            }
                            .padding(.top, 30)
                        }
                        if !m.stops.isEmpty {
                            VStack(alignment: .leading, spacing: 8) {
                                SectionLabel("piece.section.listeningStops")
                                if let reference = piece.referenceRecording {
                                    Text("piece.listeningStops.note \(reference.citation())")
                                        .font(Typography.meta13).lineHeight(1.45).foregroundStyle(Palette.ink2)
                                }
                            }
                            .padding(.top, 34).padding(.bottom, 14)
                            ForEach(Array(m.stops.enumerated()), id: \.offset) { i, stop in
                                ListeningStopRow(stop: stop, isLast: i == m.stops.count - 1).padding(.top, i == 0 ? 0 : 14)
                            }
                        }
                        if !m.notice.isEmpty {
                            VStack(alignment: .leading, spacing: 12) {
                                SectionLabel("piece.section.thingsToNotice")
                                VStack(alignment: .leading, spacing: 10) {
                                    ForEach(Array(m.notice.enumerated()), id: \.offset) { i, tip in
                                        HStack(alignment: .firstTextBaseline, spacing: 8) {
                                            Text(verbatim: "\(i + 1)").font(Typography.reading).foregroundStyle(Palette.accent).frame(width: 24, alignment: .leading)
                                            RichTextView(source: tip)
                                        }
                                    }
                                }
                            }
                            .padding(.top, 34)
                        }
                    }

                    endOfStep
                        .padding(.top, 22)
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .hairlineTop()
                        .padding(.top, 34)
                        .onScrollVisibilityChange(threshold: 0.05) { endVisible = $0 }
                    Color.clear.frame(height: 60)
                }
                .gutter()
            }
        }
        .scrollPosition($position)
        .scrollEdgeEffectStyle(.soft, for: .top)
        .ignoresSafeArea(edges: .top)
        #if DEBUG
        .task {  // -shotScroll <any>: the end of the step (screenshots)
            guard ScreenshotScene.scroll != nil else { return }
            try? await Task.sleep(for: .seconds(2))
            position.scrollTo(edge: .bottom)
        }
        #endif
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            ToolbarItem(placement: .topBarTrailing) {
                Button { showGlossary = true } label: { Icon("glossary-book", size: 22).foregroundStyle(Palette.glassInk) }
                    .accessibilityLabel(Text("piece.nav.glossary.accessibilityLabel"))
            }
        }
        .overlay(alignment: .bottom) {
            if !endVisible {
                ZStack(alignment: .bottom) {
                    BottomFade()
                    PrimaryGlassButton(title: "piece.openInSpotify") {
                        if let url = step.spotifyUrl ?? piece.referenceRecording?.spotifyUrl {
                            Analytics.shared.spotifyTapped(piece.id)
                            openURL(url)
                        }
                    }
                    .padding(.bottom, 40)
                }
                .ignoresSafeArea(edges: .bottom)
                .transition(.opacity)
            }
        }
        .animation(.easeOut(duration: 0.2), value: endVisible)
        .animation(.easeOut(duration: 0.25), value: listenedDay)
        .onGlossaryTap { router.present(.glossaryTerm($0)) }
        .pathLock(isPresented: $showLock)
        .sheet(isPresented: $showGlossary) { PieceGlossarySheet(document: piece.document) }
        .onAppear { UIApplication.shared.isIdleTimerDisabled = true }
        .onDisappear {
            // Going on to the next step: that one is already on screen and keeps the display awake.
            if router.pathRoot != nil, let top = router.pathStack.last, case .step = router.pathRoute(top) { return }
            UIApplication.shared.isIdleTimerDisabled = false
        }
    }

    private var metaLine: String {
        var parts: [String] = []
        if let m = movement {
            if let t = m.tempo ?? m.title { parts.append(t) }
            if let k = m.key { parts.append(k) }
        } else if let tempo = step.tempo {
            parts.append(tempo)
        }
        parts.append(locale.string("paths.step.minutes \(step.minutes)"))
        return parts.joined(separator: " · ")
    }

    @ViewBuilder private var endOfStep: some View {
        let nextIndex = store.nextStep(path)
        VStack(alignment: .leading, spacing: 0) {
            SectionLabel("paths.step.end")
            if let day = listenedDay {
                HStack(spacing: 10) {
                    Icon("checkmark", size: 20).foregroundStyle(Palette.accent)
                    Text("paths.listenedOn \(PathCopy.dayLabel(day, locale: locale))").font(Typography.reading).foregroundStyle(Palette.ink)
                    Spacer()
                    Button("paths.step.undo") { asksReminder = false; store.undo(path.id, index) }.buttonStyle(.dcTextLink)
                }
                .padding(.top, 12)
                if asksReminder { PathReminderCard { asksReminder = false }.padding(.top, 14) }
                if let next = nextIndex {
                    let locked = store.isLocked(path, next, premium: entitlements.isPremium, content: content)
                    let go = { if locked { showLock = true } else { router.showInPath(.step(path.id, next)) } }
                    Button(action: go) { NextStepCard(path: path, index: next, locked: locked) }
                        .buttonStyle(.plain).padding(.top, 14)
                    Button(action: go) { Text(locked ? "paths.continuePremium" : "paths.step.go \(next + 1)") }
                        .buttonStyle(.dcPrimary).padding(.top, 16)
                    Button { router.closePaths() } label: { Text(locked ? "paths.lock.notNow" : "paths.step.tomorrow") }
                        .buttonStyle(.dcSecondary).padding(.top, 10)
                } else {
                    Button("paths.step.finish") { router.showInPath(.end(path.id)) }
                        .buttonStyle(.dcPrimary).padding(.top, 18)
                }
            } else {
                Text(store.doneCount(path.id) == path.steps.count - 1 ? "paths.step.hintLast" : "paths.step.hint")
                    .font(Typography.readingItalic).lineHeight(1.45, literata: 17).foregroundStyle(Palette.ink2).padding(.top, 12)
                Button(action: markListened) {
                    HStack(spacing: 8) { Icon("checkmark", size: 18); Text("paths.step.mark") }
                }
                .buttonStyle(.dcPrimary).padding(.top, 18)
                let locked = content.isLocked(piece.id, premium: entitlements.isPremium)
                Button { locked ? router.present(.paywall(.paths)) : router.openPiece(piece.id) } label: {
                    HStack(spacing: 6) {
                        if locked { Icon("lock", size: 14).accessibilityHidden(true) }
                        Text("paths.step.openPiece")
                        Icon("chevron-forward-small", size: 12)
                    }
                }
                .accessibilityValue(locked ? Text("common.locked.accessibilityLabel") : Text(verbatim: ""))
                .buttonStyle(.dcTextLink).frame(maxWidth: .infinity).padding(.top, 8)
            }
        }
    }

    private func markListened() {
        let completed = store.markListened(path.id, index)
        Analytics.shared.pathStepDone(path.id, step: index)
        if completed { Analytics.shared.pathCompleted(path.id) }
        // Only when there is a step to remind of, and never again once answered or passed by.
        if !PathReminder.wasAsked, let next = store.nextStep(path), entitlements.isPremium || path.free || next == 0 {
            PathReminder.wasAsked = true
            asksReminder = PathReminder.savedTime == nil
        }
    }
}

/// "Shall we remind you tomorrow?" (20:00): yes asks iOS for permission; a no is final (Settings ›
/// Reminders has the switch).
private struct PathReminderCard: View {
    let dismiss: () -> Void
    @Environment(\.openURL) private var openURL
    @State private var answer: Answer?
    private enum Answer { case on, denied }

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            switch answer {
            case .on:
                Text("paths.remind.on").font(Typography.body15).lineHeight(1.45).foregroundStyle(Palette.ink2)
            case .denied:
                Text("settings.reminder.denied").font(Typography.body15).lineHeight(1.45).foregroundStyle(Palette.ink2)
                Button("settings.reminder.openSettings") {
                    if let url = URL(string: UIApplication.openSettingsURLString) { openURL(url) }
                }
                .buttonStyle(.dcTextLink).padding(.top, 4)
            case nil:
                Text("paths.remind.title").font(Typography.rowTitle).foregroundStyle(Palette.ink)
                Text("paths.remind.body \(DailyReminder.label(hour: PathReminder.defaultHour, minute: PathReminder.defaultMinute))")
                    .font(Typography.body15).lineHeight(1.45).foregroundStyle(Palette.ink2)
                    .fixedSize(horizontal: false, vertical: true).padding(.top, 4)
                HStack(spacing: 24) {
                    Button("paths.remind.yes") {
                        Task { answer = await PathReminder.schedule(hour: PathReminder.defaultHour, minute: PathReminder.defaultMinute) ? .on : .denied }
                    }
                    Button("paths.remind.no", action: dismiss)
                }
                .buttonStyle(.dcTextLink).padding(.top, 6)
            }
        }
        .padding(.vertical, 14).padding(.horizontal, 18)
        .frame(maxWidth: .infinity, alignment: .leading)
        .card()
        .animation(.easeOut(duration: 0.2), value: answer)
    }
}

// MARK: - Path complete (S5)

struct PathEndScreen: View {
    let pathID: String
    @Environment(PathStore.self) private var store
    @Environment(AppRouter.self) private var router
    @Environment(ContentStore.self) private var content
    @Environment(EntitlementStore.self) private var entitlements
    @Environment(\.locale) private var locale

    var body: some View {
        if let path = store.path(pathID) {
            let nextPath = store.nextPath(after: path)
            ScrollView {
                VStack(alignment: .leading, spacing: 0) {
                    PathPlate(path: path, height: 168).padding(.top, 12)
                    HStack {
                        SectionLabel("paths.end.title")
                        Spacer()
                        PathDots(count: path.steps.count, isDone: { store.isListened(path.id, $0) }, next: nil)
                    }
                    .padding(.top, 26)
                    Text(verbatim: path.name).font(Typography.titleXL).lineHeight(1.15, literata: 30).tracking(-0.3)
                        .foregroundStyle(Palette.ink).padding(.top, 10)
                    Text(verbatim: meta(path)).font(Typography.meta14).foregroundStyle(Palette.ink2).padding(.top, 10)
                    Text(verbatim: path.closing).readingStyle().padding(.top, 18)
                    if inLibrary(path) {
                        Button {
                            router.tab = .library
                            router.closePaths()
                        } label: {
                            HStack(spacing: 6) { Text("paths.end.library"); Icon("chevron-forward-small", size: 12) }
                        }
                        .buttonStyle(.dcTextLink).padding(.top, 6)
                    }

                    if let np = nextPath {
                        SectionLabel("paths.nextPath").padding(.top, 26).padding(.bottom, 12)
                        Button { router.showInPath(.path(np.id)) } label: {
                            HStack(spacing: 14) {
                                ThumbImage(pieceID: np.cover, size: 64)
                                VStack(alignment: .leading, spacing: 3) {
                                    Text(verbatim: np.name).font(Typography.rowTitle).foregroundStyle(Palette.ink)
                                    Text("paths.meta \(np.steps.count) \(np.totalMinutes)").font(Typography.meta13).foregroundStyle(Palette.ink2)
                                }
                                .frame(maxWidth: .infinity, alignment: .leading)
                                Icon("chevron-forward", size: 18).foregroundStyle(Palette.ink3)
                            }
                            .multilineTextAlignment(.leading)
                            .padding(12).padding(.trailing, 4)
                            .card()
                        }
                        .buttonStyle(.plain)
                        if path.free, !entitlements.isPremium {
                            // Decision 7 (13 Dec): a small Premium line under the suggestion, after the free path.
                            Button { router.present(.paywall(.paths)) } label: {
                                Text("paths.end.premium").multilineTextAlignment(.leading)
                                    .font(Typography.meta13).foregroundStyle(Palette.accent)
                            }
                            .buttonStyle(.plain).padding(.top, 10)
                        }
                    }
                    Button { router.showAllPaths() } label: { Text("paths.all") }
                        .buttonStyle(.dcSecondary).padding(.top, 30)
                    Color.clear.frame(height: 60)
                }
                .gutter()
            }
            .background(Palette.background)
            .navigationBarTitleDisplayMode(.inline)
            .hidesTabBar()
        }
    }

    private func meta(_ p: ListeningPath) -> String {
        var s = locale.string("paths.metaMusic \(p.steps.count) \(p.totalMinutes)")
        if let span = PathCopy.span(Array((store.listened[p.id] ?? [:]).values), locale: locale) { s += " · \(span)" }
        return s
    }

    /// The Library holds published pieces only; a path may have one that is still to come.
    private func inLibrary(_ p: ListeningPath) -> Bool {
        let ids = Set((content.library.value ?? []).map(\.id))
        return p.steps.allSatisfy { ids.contains($0.pieceId) }
    }
}

// MARK: - Premium (G1)

extension View {
    /// A tap on a step that needs Premium: a short sheet first, like the quiz's, then the paywall.
    func pathLock(isPresented: Binding<Bool>) -> some View {
        modifier(PathLock(isPresented: isPresented))
    }
}

private struct PathLock: ViewModifier {
    @Binding var isPresented: Bool
    @Environment(AppRouter.self) private var router
    @Environment(PathStore.self) private var store

    func body(content: Content) -> some View {
        content.sheet(isPresented: $isPresented) {
            PathLockSheet(freePath: store.freePath?.label ?? "") {
                isPresented = false
                Task {
                    try? await Task.sleep(for: .milliseconds(400))
                    router.present(.paywall(.paths))
                }
            }
        }
    }
}

private struct PathLockSheet: View {
    let freePath: String
    let seePremium: () -> Void
    @Environment(\.dismiss) private var dismiss
    /// The copy's length differs by language: the sheet is as tall as it needs.
    @State private var height: CGFloat = 450

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            BrandMedallion(diameter: 132)
            Text("paths.lock.title")
                .font(Typography.titleM)
                .lineHeight(1.25, literata: 24)
                .foregroundStyle(Palette.ink)
                .fixedSize(horizontal: false, vertical: true)
                .padding(.top, 14)
                .accessibilityAddTraits(.isHeader)
            Text("paths.lock.message \(freePath)")
                .font(Typography.system(16, relativeTo: .callout))
                .lineHeight(1.5)
                .foregroundStyle(Palette.ink2)
                .fixedSize(horizontal: false, vertical: true)
                .padding(.top, 8)
            Button("paths.lock.seePremium", action: seePremium)
                .buttonStyle(.dcPrimary)
                .padding(.top, 24)
            Button("paths.lock.notNow") { dismiss() }
                .buttonStyle(.dcSecondary)
                .padding(.top, 10)
        }
        .padding(.horizontal, Spacing.pageGutter)
        .padding(.top, 34)
        .padding(.bottom, 16)
        .fixedSize(horizontal: false, vertical: true)
        .onGeometryChange(for: CGFloat.self) { $0.size.height } action: { height = $0 }
        .frame(maxHeight: .infinity, alignment: .top)
        .presentationDetents([.height(height)])
        .presentationDragIndicator(.visible)
        .presentationCornerRadius(Radius.sheet)
        .presentationBackground(Palette.background)
    }
}

// MARK: - Today capsule (T2, T3)

/// Under the date chip, in the birthday capsule's place: the running path's next step while today's
/// step is not listened. Before any path is started, the free path: 7 days for a new reader, 3 for
/// one who updated (PathStore.showsIntro). A step that needs Premium never shows up on Today.
struct PathTodayCapsule: View {
    @Environment(PathStore.self) private var store
    @Environment(AppRouter.self) private var router
    @Environment(ContentStore.self) private var content
    @Environment(EntitlementStore.self) private var entitlements

    var body: some View {
        if let p = store.running, let next = store.nextStep(p), !store.listenedToday(p.id),
           !store.isLocked(p, next, premium: entitlements.isPremium, content: content) {
            capsule(Text("paths.capsule.step \(p.label) \(next + 1)")) { router.openPath(.step(p.id, next)) }
        } else if store.showsIntro(), let first = store.freePath {
            capsule(Text(verbatim: first.name)) { router.openPath(.path(first.id)) }
        }
    }

    private func capsule(_ text: Text, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            HStack(spacing: 8) {
                PathGlyph(size: 16)
                text.lineLimit(1)
                Icon("chevron-forward-small", size: 12)
            }
            .font(Typography.chip)
            .foregroundStyle(Palette.glassInk)
            .padding(.horizontal, 16)
            .frame(height: 34)
            .contentShape(.capsule)
        }
        .buttonStyle(.plain)
        .glassEffect(.regular.interactive(), in: .capsule)
        .padding(.horizontal, 16)
    }
}
