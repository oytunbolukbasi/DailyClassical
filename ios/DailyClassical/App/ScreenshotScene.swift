import SwiftUI

#if DEBUG
/// App Store screenshots (project-knowledge/project_information.md §7): launch arguments that put the app on one screen,
/// so every language is shot on the same frame without driving the simulator by hand.
///
///     -shotTab library              Library tab (also settings, search = Discover)
///     -shotPortrait chopin         Discover's quiz tile shows this composer, not a random one
///     -shotPiece <id>               push a piece on Today
///     -shotScroll <points>          scroll that piece's page down
///     -shotSheet glossary:<term>    a router sheet (also composer:<id>, paywall, auth:signIn)
///     -shotArtwork YES              the piece's artwork viewer
///     -shotWallpaper YES            …and its wallpaper sheet
///     -shotPlan lifetime            the paywall's selected plan (with -debugTrialDays 3 for prices)
///     -shotRatePrompt YES           the App Store rating card
///     -shotWidgetTip YES            the widget tip
///
/// Debug builds only.
enum ScreenshotScene {
    private static var defaults: UserDefaults { .standard }

    static var tab: String? { defaults.string(forKey: "shotTab") }
    static var piece: String? { defaults.string(forKey: "shotPiece") }
    static var scroll: CGFloat? { defaults.object(forKey: "shotScroll") == nil ? nil : CGFloat(defaults.double(forKey: "shotScroll")) }
    static var sheet: String? { defaults.string(forKey: "shotSheet") }
    static var artwork: Bool { defaults.bool(forKey: "shotArtwork") }
    static var wallpaper: Bool { defaults.bool(forKey: "shotWallpaper") }
    static var plan: String? { defaults.string(forKey: "shotPlan") }
    static var ratePrompt: Bool { defaults.bool(forKey: "shotRatePrompt") }
    static var widgetTip: Bool { defaults.bool(forKey: "shotWidgetTip") }

    /// Applied once, after the first screen has loaded.
    @MainActor static func apply(to router: AppRouter) async {
        try? await Task.sleep(for: .seconds(1.5))
        switch tab {
        case "library": router.tab = .library
        case "settings": router.tab = .settings
        case "search":
            router.tab = .search
            // Selecting the search tab focuses the field; without a hardware keyboard the software
            // keyboard would cover Discover. Keep the field at the bottom, the keyboard down.
            // The focus lands at an uneven moment, so dismiss a few times.
            for _ in 0..<4 {
                try? await Task.sleep(for: .seconds(1))
                UIApplication.shared.sendAction(#selector(UIResponder.resignFirstResponder), to: nil, from: nil, for: nil)
            }
        default: break
        }
        if let piece { router.todayPath = NavigationPath([PieceRoute(id: piece)]) }
        // Any dailyclassical:// link (quiz, Serüven, reminders), without the system's "Open in" prompt.
        if let link = defaults.string(forKey: "shotURL"), let url = URL(string: link) { DeepLinks.shared.open(url) }
        if ratePrompt { router.showRatePrompt = true }
        if widgetTip { router.widgetTip = .automatic }
        guard let sheet else { return }
        try? await Task.sleep(for: .seconds(piece == nil ? 0.5 : 2.5))
        let parts = sheet.split(separator: ":", maxSplits: 1).map(String.init)
        switch (parts.first, parts.count > 1 ? parts[1] : nil) {
        case ("glossary", let id?): router.present(.glossaryTerm(id))
        case ("composer", let id?): router.present(.composer(ComposerRef(id: id, name: "", shortName: "")))
        case ("paywall", _): router.present(.paywall(.link))
        case ("auth", let flow?): router.present(.auth(AppRouter.AuthFlow(rawValue: flow) ?? .signIn))
        default: break
        }
    }
}
#endif
