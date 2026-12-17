import SwiftUI

/// Library tab (SPEC §4.11, §4.23–4.25): Literata large title, All pieces / Favourites with
/// the Glossary chip on the same row, Form / Composer / Era chips, solid rows. Free users see every
/// published piece with a small lock; tapping one opens the paywall.
struct LibraryScreen: View {
    enum Segment: Hashable { case all, favourites }

    @Environment(ContentStore.self) private var content
    @Environment(SessionStore.self) private var session
    @Environment(EntitlementStore.self) private var entitlements
    @Environment(AppRouter.self) private var router
    @Environment(\.locale) private var locale

    @State private var segment: Segment = .all
    @State private var formFilter: PieceForm?
    @State private var composerFilter: String?
    @State private var eraFilter: Era?

    var body: some View {
        @Bindable var router = router
        NavigationStack(path: $router.libraryPath) {
            List {
                header
                    .listRowInsets(EdgeInsets(top: 12, leading: Spacing.pageGutter, bottom: 18, trailing: 0))
                    .listRowSeparator(.hidden)
                    .listRowBackground(Palette.background)
                switch segment {
                case .all: allPieces
                case .favourites: favourites
                }
            }
            .listStyle(.plain)
            .scrollContentBackground(.hidden)
            .background(Palette.background)
            .overlay(alignment: .bottom) { BottomFade().ignoresSafeArea(edges: .bottom) }  // SPEC §4.11 item 3
            .environment(\.defaultMinListRowHeight, 0)
            .animation(.default, value: session.favourites.count)
            // The title is drawn in Literata in the content; it stays set so pushed
            // screens show "‹ Library" in their back button.
            .navigationTitle(Text("library.title"))
            .toolbar(.hidden, for: .navigationBar)
            .topBounceDisabled()  // DesignSystem/Components/TopBounce.swift
            .navigationDestination(for: PieceRoute.self) { PieceScreen(id: $0.id) }
            // Keşfet's "Show in Library" (Features/Search/Browse.swift).
            .onChange(of: router.libraryFilter, initial: true) { _, request in
                guard let request else { return }
                router.libraryPath = NavigationPath()
                withAnimation {
                    segment = .all
                    formFilter = request.form
                    eraFilter = request.era
                    composerFilter = request.composer
                }
                router.libraryFilter = nil
            }
            .navigationDestination(for: GlossaryListRoute.self) { _ in GlossaryListScreen() }
        }
    }

    // MARK: Header

    private var header: some View {
        VStack(alignment: .leading, spacing: 14) {
            Text("library.title")
                .font(Typography.display)
                .tracking(-0.34)
                .foregroundStyle(Palette.ink)
                .accessibilityAddTraits(.isHeader)
                .padding(.trailing, Spacing.pageGutter)
            // Glossary sits on the segmented control's row, right-aligned to the gutter, as its own
            // glass shape. Where the labelled chip doesn't fit (narrow phones, long translations)
            // it becomes an icon-only glass circle; at the largest text sizes the segment labels
            // shrink to fit (never break mid-word) and the circle moves below them.
            ViewThatFits(in: .horizontal) {
                segmentRow(glossary: GlassChip(title: Text("library.filter.glossary"), leadingIcon: "glossary-book"))
                segmentRow(glossary: glossaryIconButton)
                VStack(alignment: .leading, spacing: 8) {
                    segmentedControl.lineLimit(1).minimumScaleFactor(0.5)
                    glossaryButton(glossaryIconButton)
                }
            }
            .padding(.trailing, Spacing.pageGutter)
            if segment == .all {
                filterChips
                composerPageLink
            }
        }
    }

    /// With a composer filter set: a link to that composer's page (the bridge back to Keşfet's
    /// composer pages, design/search-browse).
    @ViewBuilder private var composerPageLink: some View {
        if let id = composerFilter, let ref = availableComposers.first(where: { $0.id == id }) {
            Button { router.present(.composer(ref)) } label: {
                HStack(spacing: 6) {
                    Text("library.composerPage \(ref.shortName)")
                        .font(Typography.meta13.weight(.semibold))
                        .foregroundStyle(Palette.accent)
                    Image("chevron-forward-small").renderingMode(.template).resizable().scaledToFit()
                        .frame(width: 6, height: 11)
                        .foregroundStyle(Palette.accent)
                        .accessibilityHidden(true)
                }
                .frame(minHeight: 32)
                .contentShape(.rect)
            }
            .buttonStyle(.plain)
            .accessibilityHint(Text("common.composerLink.accessibilityHint"))
        }
    }

    private func segmentRow(glossary: some View) -> some View {
        HStack(spacing: 8) {
            segmentedControl.fixedSize()
            Spacer(minLength: 0)
            glossaryButton(glossary)
        }
    }

    private var segmentedControl: some View {
        GlassSegmented(
            segments: [
                .init(value: Segment.all, label: Text("library.segment.all"), accessibilityLabel: nil),
                .init(value: Segment.favourites, label: Text("library.segment.favourites"), accessibilityLabel: nil),
            ],
            selection: $segment.animation(.easeOut(duration: 0.2))
        )
    }

    private func glossaryButton(_ label: some View) -> some View {
        // A button, not a NavigationLink: in a List row a link would get a disclosure chevron.
        Button { router.libraryPath.append(GlossaryListRoute()) } label: { label }
            .buttonStyle(.plain)
            .accessibilityLabel(Text("library.filter.glossary"))
            .fixedSize()
    }

    private var glossaryIconButton: some View {
        Icon("glossary-book", size: 18)
            .foregroundStyle(Palette.glassInk)
            .frame(width: 40, height: 40)
            .contentShape(.circle)
            .glassEffect(.regular.interactive(), in: .circle)
    }

    private var filterChips: some View {
        ScrollView(.horizontal) {
            GlassEffectContainer(spacing: 0) {  // 0: separate chips never merge into one shape
                HStack(spacing: 8) {
                    if availableForms.count > 1 { formMenu }
                    composerMenu
                    eraMenu
                }
                .padding(.trailing, Spacing.pageGutter)
                .padding(.vertical, 2)
            }
        }
        .scrollIndicators(.hidden)
        .scrollClipDisabled()
    }

    private var formMenu: some View {
        Menu {
            Picker(selection: $formFilter) {
                Text("library.filter.allForms").tag(PieceForm?.none)
                ForEach(availableForms, id: \.self) { form in
                    Text(form.titleKey).tag(PieceForm?.some(form))
                }
            } label: { EmptyView() }
                .pickerStyle(.inline)
        } label: {
            GlassChip(title: formChipTitle, showsDisclosure: true)
        }
        .buttonStyle(.plain)
        .accessibilityLabel(Text("library.filter.form"))
        .accessibilityValue(formChipTitle)
    }

    private var formChipTitle: Text {
        if let formFilter { Text(formFilter.titleKey) } else { Text("library.filter.form") }
    }

    private var composerMenu: some View {
        Menu {
            Picker(selection: $composerFilter) {
                Text("library.filter.allComposers").tag(String?.none)
                ForEach(availableComposers, id: \.id) { composer in
                    Text(verbatim: composer.name).tag(String?.some(composer.id))
                }
            } label: { EmptyView() }
                .pickerStyle(.inline)
        } label: {
            GlassChip(title: composerChipTitle, showsDisclosure: true)
        }
        .buttonStyle(.plain)
        .accessibilityLabel(Text("library.filter.composer"))
        .accessibilityValue(composerChipTitle)
    }

    private var eraMenu: some View {
        Menu {
            Picker(selection: $eraFilter) {
                Text("library.filter.allEras").tag(Era?.none)
                ForEach(availableEras, id: \.self) { era in
                    Text(era.titleKey).tag(Era?.some(era))
                }
            } label: { EmptyView() }
                .pickerStyle(.inline)
        } label: {
            GlassChip(title: eraChipTitle, showsDisclosure: true)
        }
        .buttonStyle(.plain)
        .accessibilityLabel(Text("library.filter.era"))
        .accessibilityValue(eraChipTitle)
    }

    private var composerChipTitle: Text {
        if let id = composerFilter, let name = availableComposers.first(where: { $0.id == id })?.shortName {
            Text(verbatim: name)
        } else {
            Text("library.filter.composer")
        }
    }

    private var eraChipTitle: Text {
        if let eraFilter { Text(eraFilter.titleKey) } else { Text("library.filter.era") }
    }

    // MARK: All pieces

    @ViewBuilder private var allPieces: some View {
        switch content.library {
        case .idle, .loading:
            skeleton
        case .failed(let error):
            LibraryOfflineView(error: error) { Task { await content.retry() } }
                .libraryRowChrome()
        case .loaded:
            let pieces = filteredPieces
            if segment == .all, !entitlements.isPremium {
                birthdayNotes.libraryRowChrome()
            }
            if pieces.isEmpty {
                EmptyStateView(title: Text("library.filtered.empty.title"),
                               message: Text("library.filtered.empty.body"),
                               titleFont: Typography.titleS) {
                    Button("library.filter.clear") {
                        withAnimation { formFilter = nil; composerFilter = nil; eraFilter = nil }
                    }
                    .buttonStyle(SmallCapsuleButtonStyle())
                }
                .padding(.top, 48)
                .libraryRowChrome()
            } else {
                ForEach(pieces) { piece in
                    let locked = content.isLocked(piece.id, premium: entitlements.isPremium)
                    LibraryRow(piece: piece, isToday: piece.id == content.todayID, isLocked: locked,
                               isBirthdayGift: !entitlements.isPremium && content.isBirthdayGift(piece.id)) {
                        open(piece, locked: locked)
                    }
                    .libraryRowChrome()
                }
            }
        }
    }

    /// Free readers only (Features/Birthday, A3): on a birthday, one line under the filters with
    /// "Show them" (filters to the composer); the day after a reader opened a gift piece, one
    /// dismissible line that the pieces closed again.
    @ViewBuilder private var birthdayNotes: some View {
        let code = BirthdayCopy.code(locale)
        if let c = content.birthdayComposers.first {
            VStack(alignment: .leading, spacing: 6) {
                Text(verbatim: BirthdayCopy.format("birthday.library.line %@ %@", code: code,
                                                   BirthdayCopy.possessive(c, code: code), c.shortName))
                    .font(Typography.body15)
                    .foregroundStyle(Palette.ink)
                    .fixedSize(horizontal: false, vertical: true)
                Button { withAnimation { composerFilter = c.id } } label: {
                    HStack(spacing: 4) { Text("birthday.library.show"); Icon("chevron-forward-small", size: 12) }
                        .font(Typography.body15.weight(.medium))
                        .foregroundStyle(Palette.accent)
                }
                .buttonStyle(.plain)
            }
            .padding(.vertical, 12)
        } else if let c = { _ = content.giftLineRevision; return content.giftEndedComposer }() {
            HStack(alignment: .top, spacing: 12) {
                VStack(alignment: .leading, spacing: 6) {
                    Text(verbatim: BirthdayCopy.format("birthday.library.ended %@", code: code, BirthdayCopy.possessive(c, code: code)))
                        .font(Typography.body15)
                        .foregroundStyle(Palette.ink)
                        .fixedSize(horizontal: false, vertical: true)
                    Button { router.present(.paywall(.birthday)) } label: {
                        HStack(spacing: 4) { Text("birthday.library.premium"); Icon("chevron-forward-small", size: 12) }
                            .font(Typography.body15.weight(.medium))
                            .foregroundStyle(Palette.accent)
                    }
                    .buttonStyle(.plain)
                }
                Spacer(minLength: 0)
                Button { withAnimation { content.dismissGiftEndedLine() } } label: {
                    Icon("close", size: 14).foregroundStyle(Palette.ink3).frame(width: 44, height: 44)
                }
                .buttonStyle(.plain)
                .accessibilityLabel(Text("common.close.accessibilityLabel"))
                .padding(.top, -12)
            }
            .padding(.vertical, 12)
        }
    }

    private var skeleton: some View {
        ForEach(0..<6, id: \.self) { _ in
            LibrarySkeletonRow().libraryRowChrome()
        }
        .accessibilityElement(children: .ignore)
        .accessibilityLabel(Text("state.loading.accessibilityLabel"))
    }

    // MARK: Favourites

    @ViewBuilder private var favourites: some View {
        if !session.isSignedIn {
            EmptyStateView(icon: "heart",
                           title: Text("favourites.empty.title"),
                           message: Text("favourites.empty.body.guest"),
                           titleFont: Typography.titleM) {
                Button { router.present(.signInPrompt) } label: {
                    Text("favourites.empty.guestCta")
                        .font(Typography.body15.weight(.semibold))
                        .foregroundStyle(Palette.onTint)
                        .padding(.horizontal, 22)
                        .frame(minHeight: 44)
                        .background(Palette.tint, in: .capsule)
                        .contentShape(.capsule)
                }
                .buttonStyle(.plain)
            }
            .padding(.top, 72)
            .libraryRowChrome()
        } else if session.favourites.isEmpty {
            EmptyStateView(icon: "heart",
                           title: Text("favourites.empty.title"),
                           message: Text("favourites.empty.body"),
                           titleFont: Typography.titleM)
                .padding(.top, 72)
                .libraryRowChrome()
        } else {
            switch content.library {
            case .idle, .loading:
                skeleton
            case .failed(let error) where favouritePieces.isEmpty:
                LibraryOfflineView(error: error) { Task { await content.retry() } }
                    .libraryRowChrome()
            default:
                ForEach(favouritePieces, id: \.piece.id) { item in
                    let locked = content.isLocked(item.piece.id, premium: entitlements.isPremium)
                    FavouriteRow(piece: item.piece, isToday: item.piece.id == content.todayID, savedAt: item.savedAt) {
                        open(item.piece, locked: locked)
                    } unfavourite: {
                        remove(item.piece.id)
                    }
                    .libraryRowChrome()
                    .swipeActions(edge: .trailing, allowsFullSwipe: true) {
                        Button(role: .destructive) { remove(item.piece.id) } label: {
                            Label { Text("favourites.remove") } icon: { Image("heart").renderingMode(.template) }
                        }
                    }
                }
                Text("favourites.footer")
                    .font(Typography.meta13)
                    .lineHeight(1.5)
                    .foregroundStyle(Palette.ink3)
                    .fixedSize(horizontal: false, vertical: true)
                    .padding(.top, 18)
                    .padding(.bottom, 24)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .hairlineTop()
                    .libraryRowChrome()
            }
        }
    }

    // MARK: Data

    /// Today's piece first, then the rest in the API's order (newest first).
    private var orderedPieces: [PieceSummary] {
        let all = content.library.value ?? []
        guard let todayID = content.todayID, let today = all.first(where: { $0.id == todayID }) else { return all }
        return [today] + all.filter { $0.id != todayID }
    }

    private var filteredPieces: [PieceSummary] {
        orderedPieces.filter { piece in
            (formFilter == nil || piece.kind == formFilter)
                && (composerFilter == nil || piece.composer.id == composerFilter)
                && (eraFilter == nil || piece.era == eraFilter)
        }
    }

    private var availableComposers: [ComposerRef] {
        var seen = Set<String>()
        let refs = (content.library.value ?? []).map(\.composer).filter { seen.insert($0.id).inserted }
        let locale = Locale(identifier: content.language)
        return refs.sorted { $0.shortName.compare($1.shortName, locale: locale) == .orderedAscending }
    }

    /// Forms present in the published catalogue, in a fixed order; the chip shows from two forms on.
    private var availableForms: [PieceForm] {
        let present = Set((content.library.value ?? []).map(\.kind))
        return PieceForm.allCases.filter(present.contains)
    }

    private var availableEras: [Era] {
        let present = Set((content.library.value ?? []).map(\.era))
        return Era.allCases.filter(present.contains)
    }

    private var favouritePieces: [(piece: PieceSummary, savedAt: Date)] {
        let byID = Dictionary((content.library.value ?? []).map { ($0.id, $0) }, uniquingKeysWith: { a, _ in a })
        return session.favourites
            .compactMap { id, date in byID[id].map { (piece: $0, savedAt: date) } }
            .sorted { $0.savedAt > $1.savedAt }
    }

    // MARK: Actions

    private func open(_ piece: PieceSummary, locked: Bool) {
        if locked {
            router.present(.paywall(.library))
        } else {
            router.libraryPath.append(PieceRoute(id: piece.id))
        }
    }

    private func remove(_ id: String) {
        Task { await session.setFavourite(id, false) }
        router.toast = LocalizedStringResource("favourites.toast.removed")
    }
}

extension Era {
    /// "Romantic era", "20th century" (keys in common.json).
    var titleKey: LocalizedStringKey { LocalizedStringKey("era." + rawValue) }  // not interpolated: that would look up "era.%@"
}

extension PieceForm {
    /// "Piano concertos", "Piyano konçertoları" (keys in library.json).
    var titleKey: LocalizedStringKey { LocalizedStringKey("form." + rawValue) }  // not interpolated (see Era)
}

private extension View {
    /// Solid page-coloured list row with the page gutter and no system separator.
    func libraryRowChrome() -> some View {
        listRowInsets(EdgeInsets(top: 0, leading: Spacing.pageGutter, bottom: 0, trailing: Spacing.pageGutter))
            .listRowSeparator(.hidden)
            .listRowBackground(Palette.background)
    }
}

#Preview("Library") {
    @Previewable @State var content = ContentStore(source: .bundled)
    LibraryScreen()
        .environment(content)
        .environment(SessionStore())
        .environment(EntitlementStore())
        .environment(AppRouter())
        .environment(LanguageSettings())
        .environment(AppearanceSettings())
        .task { await content.reload(language: "en") }
}

#Preview("Library · TR") {
    @Previewable @State var content = ContentStore(source: .bundled)
    LibraryScreen()
        .environment(content)
        .environment(SessionStore())
        .environment(EntitlementStore())
        .environment(AppRouter())
        .environment(LanguageSettings())
        .environment(AppearanceSettings())
        .environment(\.locale, Locale(identifier: "tr"))
        .task { await content.reload(language: "tr") }
}
