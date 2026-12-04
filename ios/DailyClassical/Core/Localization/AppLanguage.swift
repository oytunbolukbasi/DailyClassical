import Foundation
import Observation
import WidgetKit

/// The app ships in English, Turkish and German (from 1.6). The user can follow the system language or
/// pin one in Settings; the choice drives both UI strings (via `\.locale`) and the
/// content locale sent to the API.
nonisolated enum AppLanguage: String, CaseIterable, Identifiable, Sendable {
    case system, en, tr, de

    var id: String { rawValue }

    static let supported: [String] = ["en", "tr", "de"]

    /// The concrete language code in effect ("en", "tr" or "de").
    var resolvedCode: String {
        switch self {
        case .en, .tr, .de: rawValue
        case .system:
            Locale.preferredLanguages
                .lazy
                .compactMap { Locale(identifier: $0).language.languageCode?.identifier }
                .first { Self.supported.contains($0) } ?? "en"
        }
    }

    var locale: Locale { Locale(identifier: resolvedCode) }

    /// Each language names itself, so a user who picked the wrong one can find their way back.
    var nativeName: String? {
        switch self {
        case .system: nil
        case .en: "English"
        case .tr: "Türkçe"
        case .de: "Deutsch"
        }
    }
}

@Observable
final class LanguageSettings {
    private static let key = "appLanguage"

    var language: AppLanguage {
        didSet {
            UserDefaults.standard.set(language.rawValue, forKey: Self.key)
            // Widgets read the choice from the shared App Group and redraw in the new language.
            UserDefaults(suiteName: Self.appGroup)?.set(language.rawValue, forKey: Self.key)
            WidgetCenter.shared.reloadAllTimelines()
        }
    }

    static let appGroup = "group.co.dailyclassical"

    init() {
        language = UserDefaults.standard.string(forKey: Self.key).flatMap(AppLanguage.init(rawValue:)) ?? .system
        UserDefaults(suiteName: Self.appGroup)?.set(language.rawValue, forKey: Self.key)
    }

    var code: String { language.resolvedCode }
    var locale: Locale { language.locale }
}
