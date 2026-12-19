import SwiftUI

// Dinleme Yolları, TEST BUILD screens (design/listening-paths, boards L1, P1–P4, S1–S5, T2–T3).
// Turkish copy in place ("siz"; buttons imperative). See ListeningPaths.swift.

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

/// "Kapak: Turner, *…*, 1812. Tate Britain, Londra." from the piece's painting (library or loaded piece).
private struct PieceCredit: View {
    let pieceID: String
    var prefix: String? = nil
    @Environment(ContentStore.self) private var content
    @State private var painting: Painting?

    var body: some View {
        Group {
            if let p = painting ?? content.library.value?.first(where: { $0.id == pieceID })?.painting {
                Text((prefix.map { AttributedString("\($0): ") } ?? AttributedString()) + p.credit)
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
    @Environment(PathStore.self) private var store

    var body: some View {
        let step = path.steps[index]
        let done = store.isListened(path.id, index)
        let isNext = store.nextStep(path) == index
        Button { store.open(path.id); routerPush() } label: {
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
                            Text(verbatim: "\(index + 1). adım · \(step.minutes) dk")
                            if done {
                                HStack(spacing: 3) { Icon("checkmark", size: 12); Text(verbatim: "Dinlendi") }
                            }
                        }
                        .font(Typography.stopTime).foregroundStyle(Palette.accent)
                        Text(verbatim: step.title.text).font(Typography.rowTitle).foregroundStyle(Palette.ink)
                        if !step.tempo.isEmpty {
                            Text(verbatim: step.tempo).font(Typography.meta13).foregroundStyle(Palette.ink2)
                        }
                        if isNext, let teaser = step.teaser {
                            Text(verbatim: teaser.text).font(Typography.body15).foregroundStyle(Palette.ink2).padding(.top, 4)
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
    }

    @Environment(AppRouter.self) private var router
    private func routerPush() { router.showInPath(.step(path.id, index)) }
}

/// "Sıradaki adım · 3 / 6" card (L1, S4).
private struct NextStepCard: View {
    let path: ListeningPath
    let index: Int
    var label: String
    var showTeaser = false

    var body: some View {
        let step = path.steps[index]
        HStack(spacing: 14) {
            ThumbImage(pieceID: step.pieceId, size: 64)
            VStack(alignment: .leading, spacing: 3) {
                Text(verbatim: label).font(Typography.stopTime).foregroundStyle(Palette.accent)
                Text(verbatim: step.title.text).font(Typography.rowTitle).foregroundStyle(Palette.ink)
                Text(verbatim: showTeaser ? (step.teaser?.text ?? firstSentence(step.bridge.text)) : [step.tempo, "\(step.minutes) dk"].filter { !$0.isEmpty }.joined(separator: " · "))
                    .font(Typography.meta13).foregroundStyle(Palette.ink2).lineLimit(2)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            Icon("chevron-forward", size: 18).foregroundStyle(Palette.ink3)
        }
        .multilineTextAlignment(.leading)
        .padding(12).padding(.trailing, 4)
        .card()
    }

    private func firstSentence(_ s: String) -> String {
        guard let r = s.range(of: ". ") else { return s }
        return String(s[..<r.lowerBound]) + "."
    }
}

// MARK: - Rail card (Revizyon 1, option B: Keşfet entry and the list's "Kaldığınız yerden")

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
    let title: String
    let subtitle: String
    let path: ListeningPath
    let line: String
    var lineIsAccent = true
    @Environment(PathStore.self) private var store

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            HStack(alignment: .firstTextBaseline) {
                Text(verbatim: title).font(Typography.titleS).lineHeight(1.25, literata: 20).foregroundStyle(Palette.ink)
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

    var body: some View {
        if let c = state {
            Button { open(c) } label: {
                PathRailCard(title: "Dinleme Yolları", subtitle: c.subtitle, path: c.path, line: c.line, lineIsAccent: c.accent)
            }
            .buttonStyle(.plain)
            .accessibilityLabel(Text(verbatim: c.voice))
        }
    }

    /// Not started: the list. Running: the next step, in the cover over the list (✕ leads there).
    private func open(_ c: State) {
        router.searchPath.append(PathRoute.list)
        if let root = c.push.first { router.openPath(root, c.push.dropFirst().first) }
    }

    private struct State { let path: ListeningPath; let subtitle: String; let line: String; let accent: Bool; let push: [PathRoute]; let voice: String }

    private var state: State? {
        if let p = store.current {
            let n = p.steps.count, done = store.doneCount(p.id)
            if let next = store.nextStep(p) {
                let step = p.steps[next]
                if store.listenedToday(p.id) {
                    return State(path: p, subtitle: p.name.text, line: "Bugünkü adım dinlendi · sıradaki \(step.minutes) dk", accent: false,
                                 push: [.path(p.id), .step(p.id, next)], voice: "Dinleme Yolları, \(p.name.text), \(n) adımdan \(done)’i dinlendi")
                }
                return State(path: p, subtitle: p.name.text, line: "Devam edin: \(step.title.text) · \(step.minutes) dk", accent: true,
                             push: [.path(p.id), .step(p.id, next)], voice: "Dinleme Yolları, \(p.name.text), \(n) adımdan \(done)’i dinlendi, devam edin")
            }
            if let np = store.nextPath(after: p) {
                return State(path: p, subtitle: "\(p.name.text) · tamamlandı", line: "Sıradaki yol: \(np.name.text)", accent: true,
                             push: [.path(np.id)], voice: "Dinleme Yolları, \(p.name.text) tamamlandı, sıradaki yol \(np.name.text)")
            }
        }
        guard let first = store.path("ilk") else { return nil }
        return State(path: first, subtitle: "Sekiz yol · her adım tek bir bölüm", line: "Başlangıç yolu: İlk hafta · ücretsiz", accent: true,
                     push: [], voice: "Dinleme Yolları, sekiz yol")
    }
}

// MARK: - All paths (L1)

struct PathsListScreen: View {
    @Environment(PathStore.self) private var store
    @Environment(AppRouter.self) private var router

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 0) {
                Text(verbatim: "Dinleme Yolları").font(Typography.display).tracking(-0.34).foregroundStyle(Palette.ink)
                Text(verbatim: "Her adım tek bir bölüm: altı ile on iki dakika. Günde bir adım yeter.")
                    .font(Typography.body15).foregroundStyle(Palette.ink2).padding(.top, 8)
                if let p = store.running, let next = store.nextStep(p) {
                    // R1-L: the same rail card as Keşfet's entry.
                    SectionLabel(verbatim: "Kaldığınız yerden").padding(.top, 28).padding(.bottom, 12)
                    Button { router.openPath(.path(p.id), .step(p.id, next)) } label: {
                        PathRailCard(title: p.name.text, subtitle: "\(p.steps.count) adım · \(p.totalMinutes) dk", path: p,
                                     line: store.listenedToday(p.id) ? "Bugünkü adım dinlendi · sıradaki \(p.steps[next].minutes) dk"
                                                                     : "Devam edin: \(p.steps[next].title.text) · \(p.steps[next].minutes) dk",
                                     lineIsAccent: !store.listenedToday(p.id))
                    }
                    .buttonStyle(.plain)
                }
                SectionLabel(verbatim: "Bütün yollar").padding(.top, 30).padding(.bottom, 12)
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
                        Text(verbatim: p.name.text).font(Typography.titleS).foregroundStyle(Palette.ink)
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
        var s = "\(p.steps.count) adım · \(p.totalMinutes) dk"
        if store.isComplete(p) { s += " · Tamamlandı" } else if p.id == "ilk" { s += " · Tamamı ücretsiz" }
        return s
    }
}

// MARK: - One path (P1–P4)

struct PathScreen: View {
    let pathID: String
    @Environment(PathStore.self) private var store
    @Environment(AppRouter.self) private var router
    @State private var confirmReset = false

    var body: some View {
        if let path = store.path(pathID) { content(path) }
    }

    private func content(_ path: ListeningPath) -> some View {
        let done = store.doneCount(path.id)
        let n = path.steps.count
        let next = store.nextStep(path)
        return ScrollView {
            VStack(alignment: .leading, spacing: 0) {
                PaintingImage(url: BrowseArt.painting(path.coverPieceId))
                    .containerRelativeFrame(.vertical) { h, _ in HeroHeight.piece(in: h) }
                    .frame(maxWidth: .infinity)
                    .accessibilityHidden(true)
                VStack(alignment: .leading, spacing: 0) {
                    PieceCredit(pieceID: path.coverPieceId, prefix: "Kapak").padding(.top, 14)
                    HStack {
                        SectionLabel(verbatim: "Dinleme yolu")
                        Spacer()
                        PathDots(count: n, isDone: { store.isListened(path.id, $0) }, next: next)
                    }
                    .padding(.top, 26)
                    Text(verbatim: path.name.text).font(Typography.titleXL).lineHeight(1.15, literata: 30).tracking(-0.3)
                        .foregroundStyle(Palette.ink).padding(.top, 10).accessibilityAddTraits(.isHeader)
                    Text(verbatim: meta(path, done: done)).font(Typography.meta14).foregroundStyle(Palette.ink2).padding(.top, 10)
                    Text(verbatim: path.hook.text).font(Typography.hookL).lineHeight(1.45, literata: 19).foregroundStyle(Palette.ink).padding(.top, 16)

                    VStack(alignment: .leading, spacing: 14) {
                        SectionLabel(verbatim: "Bu yolda")
                        Text(verbatim: path.intro.text).readingStyle()
                    }
                    .padding(.top, 22)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .hairlineTop()
                    .padding(.top, 28)

                    if let learn = path.learn?.tr, !learn.isEmpty {
                        SectionLabel(verbatim: "Neler duyacaksınız").padding(.top, 30).padding(.bottom, 12)
                        VStack(alignment: .leading, spacing: 10) {
                            ForEach(Array(learn.enumerated()), id: \.offset) { i, line in
                                HStack(alignment: .firstTextBaseline, spacing: 8) {
                                    Text(verbatim: "\(i + 1)").font(Typography.reading).foregroundStyle(Palette.accent).frame(width: 24, alignment: .leading)
                                    Text(verbatim: line).readingStyle()
                                }
                            }
                        }
                    }

                    SectionLabel(verbatim: "Adımlar").padding(.top, 34).padding(.bottom, 14)
                    ForEach(path.steps.indices, id: \.self) { i in
                        PathStepRow(path: path, index: i, isLast: i == n - 1)
                    }
                    Text(verbatim: "Adımlar sıralıdır ama kilitli değildir; dilediğiniz adımı açabilirsiniz.")
                        .font(Typography.caption).lineHeight(1.4).foregroundStyle(Palette.ink3)
                        .padding(.top, 18).padding(.leading, 28)
                    if done > 0 {
                        Button { confirmReset = true } label: { Text(verbatim: "İlerlemeyi sıfırlayın") }
                            .buttonStyle(.dcTextLink)
                            // On the button itself: iOS points the question at the view it hangs on.
                            .confirmationDialog(Text(verbatim: "Bu yoldaki ilerlemeniz silinsin mi?"), isPresented: $confirmReset, titleVisibility: .visible) {
                                Button(role: .destructive) { store.reset(path.id) } label: { Text(verbatim: "İlerlemeyi sıfırlayın") }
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
                PrimaryGlassButton(title: LocalizedStringKey(primaryLabel(path, done: done, next: next))) {
                    store.open(path.id)
                    router.showInPath(.step(path.id, next ?? 0))
                }
                .padding(.bottom, 40)
            }
            .ignoresSafeArea(edges: .bottom)
        }
    }

    private func meta(_ p: ListeningPath, done: Int) -> String {
        var s = "\(p.steps.count) adım · \(p.totalMinutes) dakika"
        if done == p.steps.count {
            s += " · Tamamlandı"
        } else if done > 0 {
            s += " · \(done) / \(p.steps.count) dinlendi"
        }
        return s
    }

    private func primaryLabel(_ p: ListeningPath, done: Int, next: Int?) -> String {
        if done == 0 { return "1. adımla başlayın" }
        guard let next else { return "Yeniden dinleyin" }
        return "\(next + 1). adıma devam edin"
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
    @State private var failed = false

    var body: some View {
        Group {
            if let path = store.path(pathID), path.steps.indices.contains(index) {
                if let p = piece ?? content.cachedPiece(id: path.steps[index].pieceId) {
                    PathStepContent(path: path, index: index, piece: p)
                } else if failed {
                    EmptyStateView(icon: "offline", title: Text("state.offline.title"), message: Text("state.offline.body")) {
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
            await load(path)
        }
    }

    private func load(_ path: ListeningPath) async {
        failed = false
        do { piece = try await content.piece(id: path.steps[index].pieceId) } catch { failed = true }
    }
}

private struct PathStepContent: View {
    let path: ListeningPath
    let index: Int
    let piece: Piece
    @Environment(PathStore.self) private var store
    @Environment(AppRouter.self) private var router
    @Environment(\.openURL) private var openURL
    @State private var showGlossary = false
    @State private var endVisible = false
    @State private var position = ScrollPosition(edge: .top)

    private var step: ListeningPath.Step { path.steps[index] }
    private var movement: Movement? { piece.document.movements.first { $0.index == step.movementIndex } ?? piece.document.movements.first }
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
                        SectionLabel(verbatim: "\(path.name.text) · \(index + 1) / \(path.steps.count)")
                        Spacer(minLength: 12)
                        PathDots(count: path.steps.count, isDone: { store.isListened(path.id, $0) }, next: index)
                    }
                    .padding(.top, 24)
                    ComposerLink(name: piece.composer.name) { router.present(.composer(piece.composer)) }.padding(.top, 14)
                    Text(verbatim: step.title.text).font(Typography.titleXL).lineHeight(1.15, literata: 30).tracking(-0.3)
                        .foregroundStyle(Palette.ink).padding(.top, 10).accessibilityAddTraits(.isHeader)
                    Text(verbatim: metaLine).font(Typography.meta14).foregroundStyle(Palette.ink2).padding(.top, 10)

                    VStack(alignment: .leading, spacing: 14) {
                        SectionLabel(verbatim: "Neden şimdi bu")
                        Text(verbatim: step.bridge.text).readingStyle()
                    }
                    .padding(.top, 22)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .hairlineTop()
                    .padding(.top, 26)

                    if let m = movement {
                        if let summary = m.summary, !summary.isEmpty {
                            VStack(alignment: .leading, spacing: 14) {
                                SectionLabel(verbatim: "Bu bölümde")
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
        } else if !step.tempo.isEmpty {
            parts.append(step.tempo)
        }
        parts.append("\(step.minutes) dakika")
        return parts.joined(separator: " · ")
    }

    @ViewBuilder private var endOfStep: some View {
        let isLast = index == path.steps.count - 1
        let nextIndex = store.nextStep(path)
        VStack(alignment: .leading, spacing: 0) {
            SectionLabel(verbatim: "Adımın sonu")
            if let day = listenedDay {
                HStack(spacing: 10) {
                    Icon("checkmark", size: 20).foregroundStyle(Palette.accent)
                    Text(verbatim: "Dinlendi · \(PathCopy.dayLabel(day))").font(Typography.reading).foregroundStyle(Palette.ink)
                    Spacer()
                    Button { store.undo(path.id, index) } label: { Text(verbatim: "Geri al") }.buttonStyle(.dcTextLink)
                }
                .padding(.top, 12)
                if let next = nextIndex {
                    Button { router.showInPath(.step(path.id, next)) } label: {
                        NextStepCard(path: path, index: next, label: "Sıradaki adım · \(path.steps[next].minutes) dk", showTeaser: true)
                    }
                    .buttonStyle(.plain).padding(.top, 14)
                    Button { router.showInPath(.step(path.id, next)) } label: { Text(verbatim: "\(next + 1). adıma geçin") }
                        .buttonStyle(.dcPrimary).padding(.top, 16)
                    Button { router.closePaths() } label: { Text(verbatim: "Yarına bırakın") }
                        .buttonStyle(.dcSecondary).padding(.top, 10)
                } else {
                    Button { router.showInPath(.end(path.id)) } label: { Text(verbatim: "Yolu tamamlayın") }
                        .buttonStyle(.dcPrimary).padding(.top, 18)
                }
            } else {
                Text(verbatim: isLast && store.doneCount(path.id) == path.steps.count - 1
                     ? "Yolun son adımı. Dinlediyseniz işaretleyin."
                     : "Dinlediyseniz işaretleyin; yolunuz buradan devam eder.")
                    .font(Typography.readingItalic).lineHeight(1.45, literata: 17).foregroundStyle(Palette.ink2).padding(.top, 12)
                Button { store.markListened(path.id, index) } label: {
                    HStack(spacing: 8) { Icon("checkmark", size: 18); Text(verbatim: "Dinledim") }
                }
                .buttonStyle(.dcPrimary).padding(.top, 18)
                Button { router.openPiece(piece.id) } label: {
                    HStack(spacing: 6) { Text(verbatim: "Eserin tamamını açın"); Icon("chevron-forward-small", size: 12) }
                }
                .buttonStyle(.dcTextLink).frame(maxWidth: .infinity).padding(.top, 8)
            }
        }
    }
}

// MARK: - Path complete (S5)

struct PathEndScreen: View {
    let pathID: String
    @Environment(PathStore.self) private var store
    @Environment(AppRouter.self) private var router

    var body: some View {
        if let path = store.path(pathID) {
            let nextPath = store.nextPath(after: path)
            ScrollView {
                VStack(alignment: .leading, spacing: 0) {
                    PathPlate(path: path, height: 168).padding(.top, 12)
                    HStack {
                        SectionLabel(verbatim: "Yol tamamlandı")
                        Spacer()
                        PathDots(count: path.steps.count, isDone: { store.isListened(path.id, $0) }, next: nil)
                    }
                    .padding(.top, 26)
                    Text(verbatim: path.name.text).font(Typography.titleXL).lineHeight(1.15, literata: 30).tracking(-0.3)
                        .foregroundStyle(Palette.ink).padding(.top, 10)
                    Text(verbatim: meta(path)).font(Typography.meta14).foregroundStyle(Palette.ink2).padding(.top, 10)
                    Text(verbatim: path.closing.text).readingStyle().padding(.top, 18)
                    Button {
                        router.tab = .library
                        router.closePaths()
                    } label: {
                        HStack(spacing: 6) { Text(verbatim: "Bu yoldaki eserler Kitaplık’ta"); Icon("chevron-forward-small", size: 12) }
                    }
                    .buttonStyle(.dcTextLink).padding(.top, 6)

                    if let np = nextPath {
                        SectionLabel(verbatim: "Sıradaki yol").padding(.top, 26).padding(.bottom, 12)
                        Button { router.showInPath(.path(np.id)) } label: {
                            HStack(spacing: 14) {
                                ThumbImage(pieceID: np.coverPieceId, size: 64)
                                VStack(alignment: .leading, spacing: 3) {
                                    Text(verbatim: np.name.text).font(Typography.rowTitle).foregroundStyle(Palette.ink)
                                    Text(verbatim: "\(np.steps.count) adım · \(np.totalMinutes) dk").font(Typography.meta13).foregroundStyle(Palette.ink2)
                                }
                                .frame(maxWidth: .infinity, alignment: .leading)
                                Icon("chevron-forward", size: 18).foregroundStyle(Palette.ink3)
                            }
                            .multilineTextAlignment(.leading)
                            .padding(12).padding(.trailing, 4)
                            .card()
                        }
                        .buttonStyle(.plain)
                        if path.free {
                            // Decision 7: a small Premium line under the suggestion, after the free path.
                            Button { router.present(.paywall(.paths)) } label: {
                                Text(verbatim: "Sıradaki yolun ilk adımı ücretsiz; bütün yollar Premium’da.")
                                    .font(Typography.meta13).foregroundStyle(Palette.accent)
                            }
                            .buttonStyle(.plain).padding(.top, 10)
                        }
                    }
                    Button { router.showAllPaths() } label: { Text(verbatim: "Bütün yollar") }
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
        var s = "\(p.steps.count) adım · \(p.totalMinutes) dakika müzik"
        if let span = PathCopy.span(Array((store.listened[p.id] ?? [:]).values)) { s += " · \(span)" }
        return s
    }
}

// MARK: - Today capsule (T2, T3)

/// Under the date chip, in the birthday capsule's place: the running path's next step while today's
/// step is not listened; "İlk hafta" until a path has been started.
struct PathTodayCapsule: View {
    @Environment(PathStore.self) private var store
    @Environment(AppRouter.self) private var router

    var body: some View {
        if let c = content {
            Button(action: c.1) {
                HStack(spacing: 8) {
                    PathGlyph(size: 16)
                    Text(verbatim: c.0)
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
        }
    }

    private var content: (String, () -> Void)? {
        if let p = store.running, let next = store.nextStep(p), !store.listenedToday(p.id) {
            return ("\(p.name.text) · \(next + 1). adım", { router.openPath(.step(p.id, next)) })
        }
        if !store.hasStartedAny, let first = store.path("ilk") {
            return ("İlk hafta: 7 adımda klasik müzik", { router.openPath(.path(first.id)) })
        }
        return nil
    }
}
