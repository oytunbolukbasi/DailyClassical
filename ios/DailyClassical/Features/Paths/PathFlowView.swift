import SwiftUI

// A path opens as a full-screen cover over the page it was opened from (the list, Keşfet or Today),
// like the quiz. Top left: ✕ on a path's page (and on a step opened straight from Today), ‹ on the
// steps, always to the path's page: the steps already read don't pile up behind (founder, 19 Dec).

struct PathFlowView: View {
    @Environment(AppRouter.self) private var router
    /// Keeps the page drawn while the cover slides away (the router's root is already nil then).
    @State private var last: PathRoute?

    var body: some View {
        @Bindable var router = router
        ZStack {
            Palette.background.ignoresSafeArea()
            if let root = router.pathRoot ?? last {
                NavigationStack(path: $router.pathStack) {
                    PathPage(route: root, isRoot: true)
                        .navigationDestination(for: PathEntry.self) { PathEntryPage(entry: $0) }
                }
            }
        }
        .tint(Palette.accent)
        .onChange(of: router.pathRoot, initial: true) { _, root in if let root { last = root } }
        .appPresentations(active: true)
    }
}

private struct PathEntryPage: View {
    let entry: PathEntry
    @Environment(AppRouter.self) private var router
    var body: some View { PathPage(route: router.pathRoute(entry)) }
}

/// One page of the cover, with ✕ where ‹ would lead nowhere useful.
private struct PathPage: View {
    let route: PathRoute
    var isRoot = false
    @Environment(AppRouter.self) private var router
    @Environment(PathStore.self) private var store
    @Environment(ContentStore.self) private var content
    @Environment(EntitlementStore.self) private var entitlements

    var body: some View {
        page
            .navigationBarBackButtonHidden(closes)
            .toolbar {
                if closes {
                    ToolbarItem(placement: .topBarLeading) {
                        Button { router.closePaths() } label: { Icon("close", size: 20).foregroundStyle(Palette.glassInk) }
                            .accessibilityLabel(Text("common.close.accessibilityLabel"))
                    }
                }
            }
    }

    private var closes: Bool {
        if isRoot { return true }
        switch route {
        case .path: return true
        case .step(let id, let i):
            // Needs Premium: the path's page is on screen already (PathStepGate).
            if let path = store.path(id), store.isLocked(path, i, premium: entitlements.isPremium, content: content) { return true }
            return !router.pathHasPage
        case .end: return !router.pathHasPage
        case .list, .piece: return false
        }
    }

    @ViewBuilder private var page: some View {
        switch route {
        case .list: PathsListScreen()
        case .path(let id): PathScreen(pathID: id)
        case .step(let id, let i): PathStepGate(pathID: id, index: i)
        case .end(let id): PathEndScreen(pathID: id)
        case .piece(let id): PieceScreen(id: id)
        }
    }
}

/// A step opened by a link that needs Premium shows its path's page instead. Once on screen a step
/// stays (midnight changes today's piece; nobody loses the page they are reading).
private struct PathStepGate: View {
    let pathID: String
    let index: Int
    @Environment(PathStore.self) private var store
    @Environment(ContentStore.self) private var content
    @Environment(EntitlementStore.self) private var entitlements
    @State private var opened = false

    var body: some View {
        if !opened, let path = store.path(pathID), store.isLocked(path, index, premium: entitlements.isPremium, content: content) {
            PathScreen(pathID: pathID)
        } else {
            PathStepScreen(pathID: pathID, index: index).onAppear { opened = true }
        }
    }
}

/// A pushed page of the cover. Its own id: the same step can be opened twice on one stack.
struct PathEntry: Hashable {
    let id = UUID()
    let route: PathRoute
}

extension AppRouter {
    /// What a pushed page shows: a step that has been read on from shows the path's page instead.
    func pathRoute(_ entry: PathEntry) -> PathRoute {
        if pathReadOn.contains(entry.id), case .step(let id, _) = entry.route { return .path(id) }
        return entry.route
    }

    /// Opens the cover on `root` (✕), with a step already pushed on it (‹).
    func openPath(_ root: PathRoute, _ pushed: PathRoute? = nil) {
        pathReadOn = []
        pathStack = pushed.map { [PathEntry(route: $0)] } ?? []
        pathRoot = root
    }

    func closePaths() { pathRoot = nil }

    /// Inside the cover: slides `route` in. Once it covers a step of the path, that step's page turns
    /// into the path's page, so ‹ and the back swipe lead there. (Taking the step off the stack
    /// doesn't work: NavigationStack then drops the new page and keeps the old one.)
    func showInPath(_ route: PathRoute) {
        let covered = pathStack.last
        let entry = PathEntry(route: route)
        pathStack.append(entry)
        guard let covered, case .step = covered.route, pathHasPage else { return }
        Task {
            try? await Task.sleep(for: .milliseconds(700))
            if pathStack.last == entry { pathReadOn.insert(covered.id) }  // not already gone back
        }
    }

    /// False when the cover was opened on a step straight from Today: there is no path's page behind.
    var pathHasPage: Bool {
        ((pathRoot.map { [$0] } ?? []) + pathStack.map(pathRoute)).contains { if case .path = $0 { true } else { false } }
    }

    /// "All paths": the list on Keşfet, whichever tab the cover was opened from.
    func showAllPaths() {
        searchQuery = ""
        searchPath = NavigationPath([PathRoute.list])
        tab = .search
        closePaths()
    }
}
