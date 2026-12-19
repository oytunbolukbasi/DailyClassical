import SwiftUI

/// Pages pushed inside the quiz cover and in Keşfet: today's done screen and stats (R4).
enum QuizRoute: Hashable { case done, stats }

/// The quiz cover (full screen): intro Q0, the five questions with their answers (Q1–Q6, A1–A4),
/// then the result (R1/R2). Close on glass at the top left; one solid button pinned at the bottom.
struct QuizFlowView: View {
    let launch: QuizLaunch
    @Environment(QuizStore.self) private var store
    @Environment(EntitlementStore.self) private var entitlements
    @Environment(LanguageSettings.self) private var language
    @Environment(\.dismiss) private var dismiss
    @State private var session: QuizSession
    @State private var path = NavigationPath()
    @State private var lock = false
    @State private var paywall = false

    init(launch: QuizLaunch) {
        self.launch = launch
        _session = State(initialValue: QuizSession(launch: launch))
    }

    var body: some View {
        NavigationStack(path: $path) {
            stage
                .toolbar(.hidden, for: .navigationBar)
                .navigationDestination(for: QuizRoute.self) { route in
                    switch route {
                    case .done: QuizDoneScreen()
                    case .stats: QuizStatsScreen()
                    }
                }
        }
        .tint(Palette.accent)
        .task { await session.load(store: store, language: language.code) }
        .quizPremiumLock(isPresented: $lock, paywall: $paywall)
        .fullScreenCover(isPresented: $paywall) { PaywallScreen(source: .quiz) }
    }

    @ViewBuilder private var stage: some View {
        switch session.stage {
        case .loading:
            QuizScaffold(close: close) { Color.clear.frame(height: 200) }
        case .failed:
            QuizScaffold(close: close) {
                EmptyStateView(title: Text("quiz.error.title"), message: Text("quiz.error.message")) {
                    Button("state.retry") { Task { await session.load(store: store, language: language.code) } }.buttonStyle(.retry)
                }
                .padding(.top, 120)
            }
        case .intro:
            QuizIntroView(session: session, close: close)
        case .question:
            QuizQuestionScreen(session: session, close: close, openPiece: openPiece, openStory: openStory)
                .id(session.index)
                .transition(.opacity)
        case .result:
            QuizResultView(session: session, close: close,
                           stats: { path.append(QuizRoute.stats) },
                           quick: { if entitlements.isPremium { restart(.quick) } else { lock = true } })
        }
    }

    private func close() { dismiss() }

    private func restart(_ launch: QuizLaunch) {
        session = QuizSession(launch: launch)
        Task { await session.load(store: store, language: language.code) }
    }

    private func openPiece(_ id: String) {
        dismiss()
        QuizNavigation.openPiece(id)
    }

    private func openStory(_ id: String) {
        dismiss()
        QuizNavigation.openStory(id)
    }
}

/// Links out of the quiz cover: the cover closes first, then the router opens the piece or story.
@MainActor
enum QuizNavigation {
    static weak var router: AppRouter?

    static func openPiece(_ id: String) {
        guard let router else { return }
        // A story opened from the composer sheet leaves that sheet under the cover: close it too, so
        // the link lands on the piece and not back on the composer.
        router.sheet = nil
        Task {
            try? await Task.sleep(for: .milliseconds(350))
            // The piece the reader came from is already on screen: showing it again would stack a copy.
            guard !router.isShowing(piece: id) else { return }
            if router.tab == .search, router.pathRoot == nil { router.searchPath.append(PieceRoute(id: id)) } else { router.openPiece(id) }
        }
    }

    static func openStory(_ id: String) {
        guard let router else { return }
        Task {
            try? await Task.sleep(for: .milliseconds(450))
            router.story = id
        }
    }
}

// MARK: - Scaffold

/// The quiz page frame (design `qnav`, `qbody`, `pinb`): the glass close/back button and the
/// progress at the top (58 pt from the screen top), content from 112 pt, an optional solid button
/// 40 pt above the bottom edge over a fade.
extension EnvironmentValues {
    /// True when the quiz screens are pushed on Keşfet's stack (not the full-screen quiz): the system
    /// glass back button is shown there, so the scaffold draws no back button of its own.
    @Entry var quizSystemBack = false
}

struct QuizScaffold<Content: View, Bottom: View>: View {
    @Environment(\.quizSystemBack) private var systemBack
    var step: Int? = nil
    var total = 5
    var back = false
    var contentTop: CGFloat = 112
    let close: () -> Void
    @ViewBuilder let content: Content
    @ViewBuilder var bottom: Bottom

    var body: some View {
        GeometryReader { geo in
            let safeTop = geo.safeAreaInsets.top
            let safeBottom = geo.safeAreaInsets.bottom
            ZStack(alignment: .top) {
                Palette.background.ignoresSafeArea()
                ScrollView {
                    content
                        .frame(maxWidth: Spacing.readableWidth, alignment: .leading)
                        .frame(maxWidth: .infinity)
                        .padding(.horizontal, Spacing.pageGutter)
                        .padding(.top, contentTop - 62 + max(safeTop, 20))
                        .padding(.bottom, Bottom.self == EmptyView.self ? 40 : 140)
                }
                .scrollBounceBehavior(.basedOnSize)
                .ignoresSafeArea(edges: .top)
                if !(systemBack && back) {
                    QuizTopBar(step: step, total: total, back: back, action: close)
                        .padding(.top, max(safeTop - 4, 16))
                        .frame(maxHeight: .infinity, alignment: .top)
                        .ignoresSafeArea(edges: .top)
                }
                if Bottom.self != EmptyView.self {
                    VStack(spacing: 0) {
                        Spacer()
                        ZStack(alignment: .bottom) {
                            BottomFade(height: 130)
                            bottom
                                .padding(.horizontal, Spacing.pageGutter)
                                .padding(.bottom, max(40 - safeBottom, 6))
                        }
                    }
                }
            }
        }
    }
}

extension QuizScaffold where Bottom == EmptyView {
    init(step: Int? = nil, back: Bool = false, contentTop: CGFloat = 112, close: @escaping () -> Void, @ViewBuilder content: () -> Content) {
        self.step = step
        self.back = back
        self.contentTop = contentTop
        self.close = close
        self.content = content()
        self.bottom = EmptyView()
    }
}

// MARK: - Q0 intro

struct QuizIntroView: View {
    let session: QuizSession
    let close: () -> Void
    @Environment(QuizStore.self) private var store
    @Environment(\.locale) private var locale

    var body: some View {
        QuizScaffold(contentTop: 128, close: close) {
            VStack(spacing: 0) {
                BrandMedallion(diameter: 264)
                QuizLabel(text: label, color: Palette.accent)
                    .multilineTextAlignment(.center)
                    .padding(.top, 22)
                Text(title)
                    .font(Typography.display)
                    .tracking(-0.34)
                    .foregroundStyle(Palette.ink)
                    .multilineTextAlignment(.center)
                    .padding(.top, 8)
                    .accessibilityAddTraits(.isHeader)
                Text("quiz.intro.meta")
                    .font(Typography.system(17, relativeTo: .body))
                    .foregroundStyle(Palette.ink2)
                    .padding(.top, 10)
                if session.launch == .daily, store.currentStreak > 0 {
                    HStack(spacing: 10) {
                        QuizNotes(marks: "11111", size: 14, spacing: 2).accessibilityHidden(true)
                        Text("quiz.streak.days \(store.currentStreak)")
                            .font(Typography.meta13)
                            .foregroundStyle(Palette.ink2)
                    }
                    .padding(.top, 22)
                }
            }
            .frame(maxWidth: .infinity)
        } bottom: {
            Button("quiz.intro.start") { withAnimation(.easeOut(duration: 0.2)) { session.start() } }
                .buttonStyle(.dcPrimary)
        }
    }

    private var label: String {
        let language = locale.language.languageCode?.identifier ?? "en"
        if session.launch == .quick { return L10n.string("quiz.quick.label", code: language) }
        return L10n.string("quiz.label.numberDate \(session.number ?? 0) \(QuizDate.long(session.date, language: language))", code: language)
    }

    private var title: LocalizedStringKey {
        switch session.launch {
        case .quick: "quiz.quick.title"
        default: "quiz.name"
        }
    }
}
