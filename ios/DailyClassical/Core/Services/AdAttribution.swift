import UserNotifications
import FacebookCore
import StoreKit
import UIKit

/// Ad measurement for Meta install campaigns, through the Meta SDK (FacebookCore) in its limited mode,
/// behind a consent gate where the law asks for one (see Consent below):
/// the app never asks for tracking permission (ATT), so there is no advertising identifier and Meta
/// sees aggregated, privacy-preserving data only (Aggregated Event Measurement + SKAdNetwork).
///
/// The SDK manages Apple's SKAdNetwork / AdAttributionKit conversion values itself, from the schema set
/// in Meta Events Manager (coarse values: low = opened or onboarded, medium = read a piece, high = trial
/// or purchase). The app must not set conversion values of its own any more, or the two would fight.
/// Apple still sends us a copy of each winning postback (backend routes/attribution.ts; admin page
/// "Reklamdan gelen indirmeler" counts by the coarse value).
enum AdAttribution {
    enum Step { case onboarded, readPiece }
    enum Consent: String { case granted, denied }

    // MARK: Consent (EU/EEA, UK, Switzerland: opt-in before the SDK touches the device; §25 TDDDG,
    // ePrivacy Art. 5(3)). Elsewhere the SDK runs unless the reader turns it off in Settings › Privacy.

    private static let consentKey = "adAttribution.consent"
    private static let regionKey = "adAttribution.optInRegion"

    /// The reader's answer; nil = never asked (or never needed).
    static var consent: Consent? {
        get { UserDefaults.standard.string(forKey: consentKey).flatMap(Consent.init(rawValue:)) }
        set { UserDefaults.standard.set(newValue?.rawValue, forKey: consentKey) }
    }

    /// App Store storefronts (alpha-3) and, as a fallback, regions (alpha-2) where measurement is opt-in.
    private static let optInStorefronts: Set<String> = [
        "AUT", "BEL", "BGR", "HRV", "CYP", "CZE", "DNK", "EST", "FIN", "FRA", "DEU", "GRC", "HUN", "IRL", "ITA",
        "LVA", "LTU", "LUX", "MLT", "NLD", "POL", "PRT", "ROU", "SVK", "SVN", "ESP", "SWE", "ISL", "LIE", "NOR",
        "GBR", "CHE",
    ]
    private static let optInRegions: Set<String> = [
        "AT", "BE", "BG", "HR", "CY", "CZ", "DK", "EE", "FI", "FR", "DE", "GR", "HU", "IE", "IT",
        "LV", "LT", "LU", "MT", "NL", "PL", "PT", "RO", "SK", "SI", "ES", "SE", "IS", "LI", "NO",
        "GB", "CH",
    ]

    /// Whether this reader's App Store country needs an explicit yes. Cached: the storefront rarely changes.
    static func needsOptIn() async -> Bool {
        #if DEBUG
        // QA: launch with -adAttribution.forceOptIn YES to see the EU flow from any storefront.
        if UserDefaults.standard.bool(forKey: "adAttribution.forceOptIn") { return true }
        #endif
        if let code = await Storefront.current?.countryCode {
            let optIn = optInStorefronts.contains(code)
            UserDefaults.standard.set(optIn, forKey: regionKey)
            return optIn
        }
        if UserDefaults.standard.object(forKey: regionKey) != nil { return UserDefaults.standard.bool(forKey: regionKey) }
        return optInRegions.contains(Locale.current.region?.identifier ?? "")
    }

    /// The consent step (onboarding) or sheet (existing readers) is due.
    static func shouldAskConsent() async -> Bool {
        consent == nil ? await needsOptIn() : false
    }

    /// Settings › Privacy shows the switch on when measurement runs (or would run) for this reader.
    static func isAllowed() async -> Bool {
        switch consent {
        case .granted: true
        case .denied: false
        case nil: !(await needsOptIn())
        }
    }

    // MARK: SDK

    @MainActor private static var application: UIApplication?
    @MainActor private static var launchOptions: [UIApplication.LaunchOptionsKey: Any]?
    @MainActor private(set) static var started = false

    /// From the app delegate at launch: starts the SDK only when allowed (it then logs the install
    /// and app activations, FacebookAutoLogAppEventsEnabled in Info.plist). Without a call to
    /// ApplicationDelegate the SDK (18.x, no auto-init) does nothing.
    @MainActor static func start(_ application: UIApplication, options: [UIApplication.LaunchOptionsKey: Any]?) {
        self.application = application
        launchOptions = options
        Task { @MainActor in if await isAllowed() { startSDK() } }
    }

    @MainActor private static func startSDK() {
        guard !started, let application else { return }
        Settings.shared.isAutoLogAppEventsEnabled = true
        ApplicationDelegate.shared.application(application, didFinishLaunchingWithOptions: launchOptions)
        started = true
        // Started after the app became active (storefront lookup, or a yes given now): log this activation.
        if application.applicationState == .active { AppEvents.shared.activateApp() }
    }

    /// The reader's answer from the consent step, the sheet or Settings › Privacy. A no stops all
    /// logging at once; the SDK itself stays loaded until the next launch, where it no longer starts.
    @MainActor static func setConsent(_ value: Consent) {
        consent = value
        switch value {
        case .granted: startSDK()
        case .denied: if started { Settings.shared.isAutoLogAppEventsEnabled = false }
        }
    }

    @MainActor private static var canLog: Bool { started && consent != .denied }

    // MARK: Events

    static func record(_ step: Step) {
        Task { @MainActor in
            guard canLog else { return }
            switch step {
            case .onboarded:
                AppEvents.shared.logEvent(.completedTutorial)
            case .readPiece:
                // Once per install is enough for optimisation; repeats add noise, not signal.
                let key = "adAttribution.readPieceLogged"
                guard !UserDefaults.standard.bool(forKey: key) else { return }
                UserDefaults.standard.set(true, forKey: key)
                AppEvents.shared.logEvent(.viewedContent, parameters: [.contentType: "piece"])
            }
        }
    }

    /// After a successful purchase. A monthly plan with a free trial counts as a started trial (no
    /// money yet); a paid month or the lifetime plan as a purchase with its price.
    static func purchased(isTrial: Bool, price: Decimal?, currency: String?) {
        Task { @MainActor in
            guard canLog else { return }
            if isTrial {
                AppEvents.shared.logEvent(.startTrial)
            } else if let price, let currency {
                AppEvents.shared.logPurchase(amount: NSDecimalNumber(decimal: price).doubleValue, currency: currency)
            }
        }
    }
}

/// Lets the SDK see the launch (it needs the application object, which SwiftUI's App doesn't hand out).
final class AppDelegate: NSObject, UIApplicationDelegate, UNUserNotificationCenterDelegate {
    func application(_ application: UIApplication, didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]? = nil) -> Bool {
        AdAttribution.start(application, options: launchOptions)
        UNUserNotificationCenter.current().delegate = self
        return true
    }

    /// Settings › Test sends notifications while the app is open, and pushes from /admin/messages
    /// may arrive while it is: show those as banners too. The daily reminder arrives while the app
    /// is closed and needs nothing here.
    func userNotificationCenter(_ center: UNUserNotificationCenter, willPresent notification: UNNotification)
        async -> UNNotificationPresentationOptions {
        let remote = notification.request.trigger is UNPushNotificationTrigger
        return remote || notification.request.identifier.hasPrefix("test-") ? [.banner, .list, .sound] : []
    }

    /// A tapped push opens its link (PushNotifications); the quiz reminder opens today's quiz; the
    /// daily reminder just opens the app.
    func userNotificationCenter(_ center: UNUserNotificationCenter, didReceive response: UNNotificationResponse) async {
        let content = response.notification.request.content
        if response.notification.request.identifier.hasPrefix(QuizReminder.prefix),
           response.actionIdentifier == UNNotificationDefaultActionIdentifier,
           let url = URL(string: "dailyclassical://quiz") {
            await MainActor.run { DeepLinks.shared.open(url) }
            return
        }
        guard response.notification.request.trigger is UNPushNotificationTrigger,
              response.actionIdentifier == UNNotificationDefaultActionIdentifier else { return }
        PushNotifications.shared.opened(userInfo: content.userInfo)
    }

    /// "DailyClassical Notification Settings" in iOS Settings › Notifications (the app asks with
    /// `.providesAppNotificationSettings`): opens Settings › Reminders.
    func userNotificationCenter(_ center: UNUserNotificationCenter, openSettingsFor notification: UNNotification?) {
        guard let url = URL(string: "dailyclassical://reminders") else { return }
        Task { @MainActor in DeepLinks.shared.open(url) }
    }

    func application(_ application: UIApplication, didRegisterForRemoteNotificationsWithDeviceToken deviceToken: Data) {
        PushNotifications.shared.didRegister(deviceToken: deviceToken)
    }
}
