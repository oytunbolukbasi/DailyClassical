import Observation
import SwiftUI

/// App-wide presentations that any screen can trigger (paywall, sign-in, composer, glossary).
@Observable
final class AppRouter {
    enum Sheet: Identifiable, Equatable {
        case paywall(PaywallSource)
        case signInPrompt
        case auth(AuthFlow)
        case composer(ComposerRef)
        case glossaryTerm(String)
        /// Composer birthday sheet (Features/Birthday): one composer, or the chooser for a shared day.
        case birthday([String])

        var id: String {
            switch self {
            case .paywall: "paywall"
            case .signInPrompt: "signInPrompt"
            case .auth(let f): "auth-\(f)"
            case .composer(let c): "composer-\(c.id)"
            case .glossaryTerm(let id): "term-\(id)"
            case .birthday(let ids): "birthday-\(ids.joined(separator: "-"))"
            }
        }

        var paywallSource: PaywallSource? { if case .paywall(let source) = self { source } else { nil } }
    }

    enum AuthFlow: String, Equatable { case createAccount, signIn }

    var tab: AppTab = .today
    /// The Search tab's query. The field is attached to the TabView (see RootView) so iOS 26+
    /// turns the search tab into the bottom search field on every device.
    var searchQuery = ""
    /// Navigation stacks of the Today and Library tabs, so any screen can push a piece.
    var todayPath = NavigationPath()
    var libraryPath = NavigationPath()
    /// Keşfet's pages (Features/Search/Browse.swift) and pieces opened from them.
    var searchPath = NavigationPath()
    /// Keşfet's "Show in Library": the Library sets these filters and clears the request.
    var libraryFilter: LibraryFilter?
    struct LibraryFilter: Equatable {
        var form: PieceForm? = nil
        var era: Era? = nil
        var composer: String? = nil
    }
    var sheet: Sheet?
    /// The Daily Quiz cover (Features/Quiz), and the Serüven story viewer (Features/Seruven).
    var quiz: QuizLaunch?
    var story: String?
    /// The Dinleme Yolları cover (Features/Paths/PathFlowView): its first page, and the pages on it.
    var pathRoot: PathRoute?
    var pathStack: [PathEntry] = []
    /// Steps on the stack that were read on from: their pages show the path's page.
    var pathReadOn: Set<UUID> = []
    /// Settings › Reminders opened from iOS's notification settings or a link.
    var settingsPath = NavigationPath()
    var toast: LocalizedStringResource?
    /// The App Store rating card (Features/Rating). Set by RatePromptPolicy, or Settings › Test.
    var showRatePrompt = false
    /// The widget tip (Features/WidgetTip): shown by WidgetTipPolicy, or opened from Settings.
    var widgetTip: WidgetTipSource?
    enum WidgetTipSource: Equatable { case automatic, settings }
    /// An in-app message from /admin/messages (Features/Messages).
    var inAppMessage: InAppMessage?
    /// Piece to save once the guest finishes signing in from the heart.
    var pendingFavourite: String?
    /// True while Library › Glossary is on screen (set by GlossaryListScreen).
    @ObservationIgnored var glossaryListVisible = false

    func present(_ sheet: Sheet) { self.sheet = sheet }

    /// Pushes a piece on the current tab (Today stays on Today; anything else goes to Library).
    func openPiece(_ id: String) {
        if pathRoot != nil { pathStack.append(PathEntry(route: .piece(id))); return }
        if tab == .today {
            todayPath.append(PieceRoute(id: id))
        } else {
            tab = .library
            libraryPath.append(PieceRoute(id: id))
        }
    }

    /// True when this piece's page is on top of the current tab's stack.
    func isShowing(piece id: String) -> Bool {
        let path: NavigationPath
        switch tab {
        case .today: path = todayPath
        case .library: path = libraryPath
        case .search: path = searchPath
        case .settings: return false
        }
        guard !path.isEmpty else { return false }
        // NavigationPath doesn't expose its elements, but two paths compare element by element.
        var same = path
        same.removeLast()
        same.append(PieceRoute(id: id))
        return same == path
    }

    /// "See all terms in Library". From a piece opened in Library the list is pushed on top, so
    /// Back returns to the piece; from another tab the Library stack starts over at the list.
    func openGlossaryList() {
        pathRoot = nil
        if tab == .library {
            if !glossaryListVisible { libraryPath.append(GlossaryListRoute()) }
        } else {
            tab = .library
            libraryPath = NavigationPath([GlossaryListRoute()])
        }
    }
}

/// Pushed onto a tab's NavigationStack.
struct PieceRoute: Hashable { let id: String }
struct GlossaryListRoute: Hashable {}
