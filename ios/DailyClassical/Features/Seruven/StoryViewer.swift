import SwiftUI

/// The Serüven story viewer (V1–V7): one card at a time, tapped through like stories (right two
/// thirds forward, left third back), thin segments at the top and the close button on glass.
/// A Premium moment shows its hook, then the lock sheet (V7). Reaching the last card marks the
/// moment as read. Like Instagram stories each card advances on its own after `cardDuration`
/// (the current segment fills as a progress bar); touching and holding pauses, and so do the
/// paywall, the app going to the background and VoiceOver. The last card stays until closed.
/// Closes with the X or by swiping down (the viewer follows the finger, scaled, over a dimmed app).
struct StoryViewer: View {
    let id: String
    @Environment(SeruvenStore.self) private var store
    @Environment(ContentStore.self) private var content
    @Environment(EntitlementStore.self) private var entitlements
    @Environment(LanguageSettings.self) private var language
    @Environment(\.dismiss) private var dismiss
    @State private var currentID: String
    @State private var moment: SeruvenMoment?
    @State private var failed = false
    @State private var index = 0
    @State private var paywall = false
    /// 0…1 fill of the current card's segment.
    @State private var progress: Double = 0
    @State private var holding = false
    /// Downward drag of the whole viewer (swipe down to close, like Photos/Instagram).
    @State private var dragY: CGFloat = 0
    @Environment(\.scenePhase) private var scenePhase
    private let cardDuration: Double = 6

    init(id: String) {
        self.id = id
        _currentID = State(initialValue: id)
    }

    private var locked: Bool {
        guard let moment else { return false }
        return !entitlements.isPremium && !moment.free && !moment.isMyth
    }

    var body: some View {
        GeometryReader { geo in
            let safeTop = max(geo.safeAreaInsets.top, 20)
            ZStack(alignment: .top) {
                Palette.background.ignoresSafeArea()
                if let moment {
                    let card = moment.cards.indices.contains(index) ? moment.cards[index] : nil
                    if let card {
                        cardView(card, moment: moment, safeTop: safeTop)
                            .id("\(moment.id)-\(index)")
                            .transition(.opacity)
                    }
                    segments(count: moment.cards.count)
                        .padding(.top, safeTop)
                        .padding(.horizontal, 16)
                        .ignoresSafeArea(edges: .top)
                } else if failed {
                    EmptyStateView(title: Text("seruven.error.title"), message: Text("seruven.error.message")) {
                        Button("state.retry") { Task { await load() } }.buttonStyle(.retry)
                    }
                }
                closeButton
                    .padding(.top, safeTop + 12)
                    .padding(.trailing, 12)
                    .frame(maxWidth: .infinity, alignment: .trailing)
                    .ignoresSafeArea(edges: .top)
                if locked { lockSheet.transition(.move(edge: .bottom)) }
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .top)
            .contentShape(.rect)
            .onTapGesture { location in
                guard !locked, let moment else { return }
                if location.x < geo.size.width / 3 { go(index - 1, in: moment) } else { go(index + 1, in: moment) }
            }
            .simultaneousGesture(
                DragGesture(minimumDistance: 0)
                    .onChanged { v in
                        holding = true
                        let t = v.translation
                        if dragY > 0 || (t.height > 12 && t.height > abs(t.width)) { dragY = max(0, t.height) }
                    }
                    .onEnded { v in
                        holding = false
                        guard dragY > 0 else { return }
                        if v.translation.height > 140 || v.predictedEndTranslation.height > 420 {
                            dismiss()
                        } else {
                            withAnimation(.spring(response: 0.3, dampingFraction: 0.85)) { dragY = 0 }
                        }
                    }
            )
        }
        // A mask that ignores the safe areas: a plain clipShape cut the viewer at the status bar and
        // home indicator (the app showed through there, and the segments looked cut off).
        .mask { RoundedRectangle(cornerRadius: dragY > 0 ? 28 : 0, style: .continuous).ignoresSafeArea() }
        .scaleEffect(1 - min(dragY, 500) / 2500, anchor: .top)
        .offset(y: dragY)
        .background { Color.black.opacity(0.5 * max(0, 1 - dragY / 500)).ignoresSafeArea() }
        .task(id: "\(moment?.id ?? "")-\(index)-\(locked)") { await runTimer() }
        .statusBarHidden(false)
        .task(id: currentID) { await load() }
        .fullScreenCover(isPresented: $paywall) { PaywallScreen(source: .seruven) }
        .onChange(of: entitlements.isPremium) { if entitlements.isPremium, let m = moment { Analytics.shared.storyOpened(m.id) } }
        .accessibilityAction(named: Text("seruven.next")) { if let m = moment { go(index + 1, in: m) } }
        .accessibilityAction(named: Text("seruven.previous")) { if let m = moment { go(index - 1, in: m) } }
    }

    private func load() async {
        failed = false
        do {
            let m = try await store.moment(currentID, language: language.code)
            moment = m
            index = 0
            if !(!entitlements.isPremium && !m.free && !m.isMyth) { Analytics.shared.storyOpened(m.id) }
            if m.cards.count == 1 { finish(m) }
        } catch {
            failed = true
        }
    }

    private func go(_ i: Int, in m: SeruvenMoment) {
        guard i >= 0 else { return }
        guard i < m.cards.count else { dismiss(); return }
        withAnimation(.easeOut(duration: 0.18)) { index = i }
        if i == m.cards.count - 1 { finish(m) }
    }

    /// Fills the current segment over `cardDuration`, then moves to the next card.
    private func runTimer() async {
        progress = 0
        guard let m = moment, !locked, !UIAccessibility.isVoiceOverRunning else { return }
        let tick = 1.0 / 30
        while !Task.isCancelled {
            try? await Task.sleep(for: .seconds(tick))
            if Task.isCancelled { return }
            if holding || paywall || scenePhase != .active { continue }
            progress = min(1, progress + tick / cardDuration)
            if progress >= 1 {
                if index < m.cards.count - 1 { go(index + 1, in: m) }
                return
            }
        }
    }

    private func finish(_ m: SeruvenMoment) {
        guard !store.isRead(m.id) else { return }
        store.markRead(m.id)
        Analytics.shared.storyCompleted(m.id)
    }

    // MARK: Chrome

    private func segments(count: Int) -> some View {
        HStack(spacing: 4) {
            ForEach(0..<count, id: \.self) { i in
                Capsule()
                    .fill(Palette.ink.opacity(0.22))
                    .overlay(alignment: .leading) {
                        GeometryReader { g in
                            Capsule()
                                .fill(Palette.ink)
                                .frame(width: g.size.width * (i < index ? 1 : i == index ? progress : 0))
                        }
                    }
                    .frame(height: 2.5)
            }
        }
        .accessibilityElement()
        .accessibilityLabel(Text("seruven.progress \(index + 1) \(count)"))
    }

    private var closeButton: some View {
        GlassIconButton(icon: "close", iconSize: 20, label: "common.close.accessibilityLabel") { dismiss() }
    }

    // MARK: Cards

    @ViewBuilder
    private func cardView(_ card: SeruvenCard, moment: SeruvenMoment, safeTop: CGFloat) -> some View {
        switch card.kind {
        case .hook:
            HookCard(card: card, moment: moment, safeTop: safeTop, locked: locked)
        case .claim:
            StoryBody(safeTop: safeTop) { ClaimCard(card: card, moment: moment) }
        case .verdict:
            StoryBody(safeTop: safeTop, centered: true) { VerdictCard(card: card) }
        case .quote:
            StoryBody(safeTop: safeTop, centered: true) { QuoteCard(card: card) }
        case .listen:
            ListenCard(card: card, safeTop: safeTop, open: openPiece)
        case .sources:
            StoryBody(safeTop: safeTop) {
                SourcesCard(card: card, moment: moment) { next in currentID = next }
            }
        case .text, .archive:
            StoryBody(safeTop: safeTop) { NarrativeCard(card: card) }
        }
    }

    private func openPiece(_ pieceID: String) {
        if content.isLocked(pieceID, premium: entitlements.isPremium) { paywall = true; return }
        dismiss()
        QuizNavigation.openPiece(pieceID)
    }

    // MARK: V7

    private var lockSheet: some View {
        VStack(alignment: .leading, spacing: 0) {
            Icon("lock", size: 24).foregroundStyle(Palette.ink2)
            Text("seruven.lock.title")
                .font(Typography.titleM)
                .lineHeight(1.25, literata: 24)
                .foregroundStyle(Palette.ink)
                .fixedSize(horizontal: false, vertical: true)
                .padding(.top, 14)
                .accessibilityAddTraits(.isHeader)
            Text("seruven.lock.message")
                .font(Typography.system(16, relativeTo: .callout))
                .lineHeight(1.5)
                .foregroundStyle(Palette.ink2)
                .fixedSize(horizontal: false, vertical: true)
                .padding(.top, 8)
            Button("seruven.lock.seePremium") { paywall = true }
                .buttonStyle(.dcPrimary)
                .padding(.top, 22)
            Button { dismiss() } label: {
                Text("seruven.lock.back")
                    .font(Typography.body15)
                    .foregroundStyle(Palette.accent)
                    .frame(maxWidth: .infinity, minHeight: 44)
                    .contentShape(.rect)
            }
            .buttonStyle(.plain)
            .padding(.top, 6)
        }
        .padding(.horizontal, Spacing.pageGutter)
        .padding(.top, 30)
        .padding(.bottom, 24)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(Palette.background, in: UnevenRoundedRectangle(topLeadingRadius: Radius.sheet, topTrailingRadius: Radius.sheet, style: .continuous))
        .shadow(color: .black.opacity(0.14), radius: 24, y: -4)
        .frame(maxHeight: .infinity, alignment: .bottom)
        .ignoresSafeArea(edges: .bottom)
    }
}

// MARK: - Card layouts

/// The card body frame (`vbody`): 24 pt sides, from 132 pt below the screen top to 60 above the bottom.
private struct StoryBody<Content: View>: View {
    let safeTop: CGFloat
    var centered = false
    @ViewBuilder let content: Content

    var body: some View {
        VStack(alignment: centered ? .center : .leading, spacing: 0) {
            if centered { Spacer(minLength: 0) }
            content
            Spacer(minLength: 0)
        }
        .frame(maxWidth: Spacing.readableWidth, maxHeight: .infinity, alignment: .top)
        .frame(maxWidth: .infinity)
        .padding(.horizontal, Spacing.pageGutter)
        .padding(.top, safeTop + 70)
        .padding(.bottom, 26)
        .ignoresSafeArea(edges: .top)
    }
}

/// "STORY" labels (place, "Myth or fact?", "Listen now"): SF 12/600 uppercase.
private func storyLabel(_ text: Text, accent: Bool = false) -> some View {
    text
        .font(Typography.sectionLabel)
        .tracking(1.2)
        .textCase(.uppercase)
        .foregroundStyle(accent ? Palette.accent : Palette.ink2)
        .fixedSize(horizontal: false, vertical: true)
}

/// The narrative type: Literata 19/1.55.
private func narrative(_ s: String) -> some View {
    Text(quizMarkdown(s))
        .font(Typography.literata(19, relativeTo: .body))
        .lineHeight(1.55, literata: 19)
        .foregroundStyle(Palette.ink)
        .fixedSize(horizontal: false, vertical: true)
}

/// "— Joseph Karl Stieler, *Beethoven…*, 1820. Beethoven-Haus, Bonn."
private func captionLine(_ s: String) -> some View {
    HStack(alignment: .firstTextBaseline, spacing: 10) {
        Rectangle().fill(Palette.ink3).frame(width: 14, height: 1).alignmentGuide(.firstTextBaseline) { $0[.bottom] + 4 }
        Text(quizMarkdown(s))
            .font(Typography.caption)
            .lineHeight(1.45)
            .foregroundStyle(Palette.ink3)
            .fixedSize(horizontal: false, vertical: true)
    }
}

/// V1: the hook over its full-bleed illustration, under a paper (or ink) scrim.
private struct HookCard: View {
    let card: SeruvenCard
    let moment: SeruvenMoment
    let safeTop: CGFloat
    let locked: Bool
    @Environment(\.colorScheme) private var scheme

    var body: some View {
        let ground = scheme == .dark ? PaperInk.ink : PaperInk.paper
        ZStack(alignment: .top) {
            ground
            // V7: the lock panel covers the lower ~360 pt; lift the scene so the figure stays in view.
            PaintingImage(url: moment.hook, focus: UnitPoint(x: 0.5, y: 1))
                .offset(y: locked ? -180 : 0)
                .accessibilityHidden(true)
            LinearGradient(stops: [
                .init(color: ground, location: 0),
                .init(color: ground, location: 0.58),
                .init(color: ground.opacity(0.82), location: 0.72),
                .init(color: ground.opacity(0), location: 1),
            ], startPoint: .top, endPoint: .bottom)
            .frame(height: (locked ? 340 : 380) - 62 + safeTop)
            VStack(alignment: .leading, spacing: 0) {
                // placeCaps is already capitalised; the uppercase textCase leaves its plain I alone.
                if let place = moment.placeCaps ?? moment.place { storyLabel(Text(verbatim: place)) }
                Text(quizMarkdown(card.text ?? moment.title))
                    .font(Typography.titleM)
                    .lineHeight(1.25, literata: 24)
                    .foregroundStyle(Palette.ink)
                    .fixedSize(horizontal: false, vertical: true)
                    .padding(.top, 8)
                    .accessibilityAddTraits(.isHeader)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(.leading, Spacing.pageGutter)
            .padding(.trailing, 64)
            .padding(.top, safeTop + 22)
        }
        .ignoresSafeArea()
    }
}

/// V2 / V2b: an archive picture (372 pt, or a 300 pt scan shown whole) with its caption, then text.
private struct NarrativeCard: View {
    let card: SeruvenCard

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            if let image = card.image, let url = image.url {
                let scan = card.kind == .archive
                PaintingImage(url: url, focus: UnitPoint(x: 0.5, y: 0.3), contentMode: scan ? .fit : .fill)
                    .frame(height: scan ? 300 : 372)
                    .frame(maxWidth: .infinity)
                    .background(scan ? Palette.surface : .clear)
                    .clipShape(.rect(cornerRadius: 16, style: .continuous))
                    .accessibilityHidden(true)
                if let credit = image.credit { captionLine(credit).padding(.top, 10) }
            }
            if card.status == "L" {
                StateTag(icon: "myth", text: Text("seruven.legend"), color: Palette.accent, iconSize: 14)
                    .padding(.top, card.image == nil ? 0 : 22)
            }
            if let text = card.text {
                narrative(text).padding(.top, card.image == nil && card.status != "L" ? 0 : (card.status == "L" ? 10 : 22))
            }
        }
    }
}

/// V3: the quote, who said it, and the original language under a hairline.
private struct QuoteCard: View {
    let card: SeruvenCard

    var body: some View {
        VStack(spacing: 0) {
            if let text = card.text {
                Text(quizMarkdown(text))
                    .font(Typography.literata(28, .medium, relativeTo: .title))
                    .lineHeight(1.28, literata: 28)
                    .foregroundStyle(Palette.ink)
                    .multilineTextAlignment(.center)
                    .fixedSize(horizontal: false, vertical: true)
            }
            if let attribution = card.attribution {
                Text(quizMarkdown(attribution))
                    .font(Typography.meta14)
                    .foregroundStyle(Palette.ink2)
                    .multilineTextAlignment(.center)
                    .padding(.top, 18)
            }
            if let original = card.original, !original.isEmpty {
                VStack(spacing: 6) {
                    storyLabel(Text("seruven.quote.original")).foregroundStyle(Palette.ink3)
                    Text(quizMarkdown(original))
                        .font(Typography.literata(16, relativeTo: .callout).italic())
                        .lineHeight(1.45, literata: 16)
                        .foregroundStyle(Palette.ink2)
                        .multilineTextAlignment(.center)
                        .fixedSize(horizontal: false, vertical: true)
                }
                .padding(.top, 16)
                .hairlineTop()
                .padding(.top, 28)
            }
        }
        .frame(maxWidth: .infinity)
    }
}

/// V4: "Myth or fact?", the claim, the illustration, "Tap to continue".
private struct ClaimCard: View {
    let card: SeruvenCard
    let moment: SeruvenMoment

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            storyLabel(Text("seruven.myths.title"), accent: true)
            Text(quizMarkdown(card.text ?? moment.title))
                .font(Typography.titleM)
                .lineHeight(1.25, literata: 24)
                .foregroundStyle(Palette.ink)
                .fixedSize(horizontal: false, vertical: true)
                .padding(.top, 10)
            if let hook = moment.hook {
                PaintingImage(url: hook, focus: UnitPoint(x: 0.5, y: 0.56))
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
                    .clipShape(.rect(cornerRadius: 16, style: .continuous))
                    .padding(.top, 24)
                    .accessibilityHidden(true)
            } else {
                Spacer(minLength: 24)
            }
            Text("seruven.tapToContinue")
                .font(Typography.meta13)
                .foregroundStyle(Palette.ink2)
                .frame(maxWidth: .infinity)
                .padding(.top, 14)
        }
    }
}

/// V4b: the verdict stamp and its explanation.
private struct VerdictCard: View {
    let card: SeruvenCard

    var body: some View {
        VStack(spacing: 0) {
            HStack(spacing: 6) {
                Icon(card.verdict == "fact" ? "doc" : "myth", size: 16)
                Text(verbatim: card.label ?? "")
                    .font(Typography.stopTime)
                    .tracking(0.6)
                    .textCase(.uppercase)
            }
            .foregroundStyle(Palette.accent)
            .padding(.horizontal, 12)
            .frame(height: 30)
            .overlay(Capsule().strokeBorder(Palette.accent, lineWidth: 1.25))
            if let text = card.text {
                narrative(text)
                    .multilineTextAlignment(.center)
                    .padding(.top, 20)
            }
            if let url = card.image?.url {
                PaintingImage(url: url)
                    .frame(height: 150)
                    .frame(maxWidth: .infinity)
                    .clipShape(.rect(cornerRadius: 16, style: .continuous))
                    .padding(.top, 22)
                    .accessibilityHidden(true)
            }
        }
        .frame(maxWidth: .infinity)
    }
}

/// V5: "Listen now", the sentence, the piece's painting and title, and "Open piece" pinned at the
/// bottom (hidden while the piece is not published).
private struct ListenCard: View {
    let card: SeruvenCard
    let safeTop: CGFloat
    let open: (String) -> Void
    @Environment(ContentStore.self) private var content

    var body: some View {
        let piece = card.piece.flatMap { id in content.library.value?.first { $0.id == id } }
        ZStack(alignment: .bottom) {
            // A long text plus the painting can be taller than the screen, which pushed the button
            // off the bottom: try the painting at full height, then smaller, then without it.
            ViewThatFits(in: .vertical) {
                page(piece, paintingHeight: 266)
                page(piece, paintingHeight: 170)
                page(piece, paintingHeight: nil)
            }
            .frame(maxHeight: .infinity, alignment: .top)
            if let piece {
                Button("seruven.listen.open") { open(piece.id) }
                    .buttonStyle(.dcPrimary)
                    .padding(.horizontal, Spacing.pageGutter)
                    .padding(.bottom, 6)
            }
        }
    }

    private func page(_ piece: PieceSummary?, paintingHeight: CGFloat?) -> some View {
        StoryBody(safeTop: safeTop) {
            storyLabel(Text("seruven.listen.label"), accent: true)
            if let text = card.text { narrative(text).padding(.top, 10) }
            if let piece {
                if let painting = piece.painting, let paintingHeight {
                    PaintingImage(url: painting.imageUrl)
                        .frame(height: paintingHeight)
                        .frame(maxWidth: .infinity)
                        .clipShape(.rect(cornerRadius: 16, style: .continuous))
                        .padding(.top, 24)
                        .accessibilityHidden(true)
                    captionLine("\(painting.artist), *\(painting.title)*, \(painting.yearLabel).").padding(.top, 10)
                }
                Text(verbatim: piece.composer.name)
                    .font(Typography.system(15, relativeTo: .subheadline))
                    .foregroundStyle(Palette.accent)
                    .padding(.top, 20)
                Text(verbatim: piece.title)
                    .font(Typography.titleM)
                    .lineHeight(1.25, literata: 24)
                    .foregroundStyle(Palette.ink)
                    .fixedSize(horizontal: false, vertical: true)
                    .padding(.top, 2)
                Text("seruven.listen.meta \(String(piece.year)) \(piece.durationMin)")
                    .font(Typography.meta14)
                    .foregroundStyle(Palette.ink2)
                    .padding(.top, 2)
            }
        }
        .padding(.bottom, piece == nil ? 0 : 76)
    }
}

/// V6: sources and picture credits, then the next moment.
private struct SourcesCard: View {
    let card: SeruvenCard
    let moment: SeruvenMoment
    let openNext: (String) -> Void
    @Environment(SeruvenStore.self) private var store
    @Environment(EntitlementStore.self) private var entitlements

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            SectionLabel("seruven.sources")
            Text(quizMarkdown((card.items ?? []).joined(separator: "; ") + (card.items?.isEmpty == false ? "." : "")))
                .font(Typography.body15)
                .lineHeight(1.55)
                .foregroundStyle(Palette.ink2)
                .fixedSize(horizontal: false, vertical: true)
                .padding(.top, 10)
            SectionLabel("seruven.images").padding(.top, 26)
            Text(quizMarkdown(credits))
                .font(Typography.body15)
                .lineHeight(1.55)
                .foregroundStyle(Palette.ink2)
                .fixedSize(horizontal: false, vertical: true)
                .padding(.top, 10)
            Spacer(minLength: 24)
            if let next = store.index.value?.next(after: moment.id) { nextRow(next) }
        }
    }

    private var credits: String {
        var parts = [L10n.string("seruven.images.hook", code: store.language)]
        for c in moment.cards { if let credit = c.image?.credit { parts.append(ShareText.sentence(credit)) } }
        return parts.joined(separator: " ")
    }

    private func nextRow(_ next: SeruvenSummary) -> some View {
        let locked = store.isLocked(next, premium: entitlements.isPremium)
        return VStack(alignment: .leading, spacing: 12) {
            SectionLabel(next.isMyth ? "seruven.nextMyth" : "seruven.next.title")
            Button { openNext(next.id) } label: {
                HStack(spacing: 14) {
                    SeruvenThumb(summary: next, radius: 8)
                        .frame(width: 60, height: 80)
                        .clipShape(.rect(cornerRadius: 8, style: .continuous))
                    VStack(alignment: .leading, spacing: 3) {
                        Text(quizMarkdown(next.title))
                            .font(Typography.literata(18, .medium, relativeTo: .body))
                            .foregroundStyle(Palette.ink)
                            .multilineTextAlignment(.leading)
                        HStack(spacing: 4) {
                            if locked { Icon("lock", size: 14, relativeTo: .footnote) }
                            joined([next.shortPlace.map { Text(verbatim: $0) }, next.cardCount.map { Text("seruven.cards \($0)") }].compactMap { $0 })
                        }
                        .font(Typography.meta13)
                        .foregroundStyle(Palette.ink2)
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                    Image("chevron-forward-small").renderingMode(.template).resizable().scaledToFit()
                        .frame(width: 8, height: 14).foregroundStyle(Palette.ink3)
                }
                .contentShape(.rect)
            }
            .buttonStyle(.plain)
        }
        .padding(.top, 20)
        .hairlineTop()
    }
}
