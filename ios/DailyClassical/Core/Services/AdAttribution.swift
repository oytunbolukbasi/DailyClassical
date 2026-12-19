import AdAttributionKit
import AppTrackingTransparency
import UserNotifications
import FacebookCore
import RevenueCat
import StoreKit
import UIKit

/// Ad measurement for our own install campaigns, in two layers (decided 14 Dec 2026, security review M2):
///
/// 1. **Meta SDK** (FacebookCore) and RevenueCat's Apple Ads token: only for readers who allowed
///    tracking in iOS's own prompt (ATT), everywhere, and where the law asks for a consent of its own
///    (see Consent below) only after that one too. The advertising identifier stays unused
///    (FacebookAdvertiserIDCollectionEnabled in Info.plist).
/// 2. **Apple's report** (SKAdNetwork / AdAttributionKit) for everyone else who hasn't turned
///    measurement off: iOS itself tells the ad network, days later and without any identifier, which
///    campaign an install came from. iOS sends it only if the app reports a first launch, which the
///    SDK does when it runs; `report` does it when the SDK doesn't. No data goes from the app to Meta.
///
/// While the SDK runs it sets Apple's conversion values itself, from the schema in Meta Events Manager;
/// `Step` uses the same numbers, and the app stays quiet then, or the two would fight. Apple also sends
/// us a copy of each winning postback (backend routes/attribution.ts; admin page "Reklamdan gelen
/// indirmeler" counts by the coarse value).
enum AdAttribution {
    /// The raw values are Meta's schema (Events Manager): change them there and here together.
    enum Step: Int { case opened = 1, onboarded = 10, readPiece = 20 }
    enum Consent: String { case granted, denied }

    // MARK: Consent (EU/EEA, UK, Switzerland: opt-in before the SDK touches the device; §25 TDDDG,
    // ePrivacy Art. 5(3)). Elsewhere measurement is on unless the reader turns it off in Settings › Privacy;
    // the SDK still needs the tracking permission on top.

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

    /// Settings › Privacy shows the switch on when measurement runs for this reader: Apple's report,
    /// and the SDK with the tracking permission.
    static func isAllowed() async -> Bool {
        switch consent {
        case .granted: true
        case .denied: false
        case nil: !(await needsOptIn())
        }
    }

    // MARK: Tracking permission (ATT)

    @MainActor private static var asking = false

    /// Asks iOS's tracking question once, when measurement is allowed and the reader hasn't answered
    /// yet, then starts the SDK on a yes. The prompt only appears while the app is active; when it
    /// isn't, the question waits for the next call (AdConsent.swift calls on every activation).
    @MainActor static func requestTracking() async {
        guard !asking else { return }
        asking = true
        defer { asking = false }
        guard await isAllowed() else { return }
        if ATTrackingManager.trackingAuthorizationStatus == .notDetermined {
            guard UIApplication.shared.applicationState == .active else { return }
            _ = await ATTrackingManager.requestTrackingAuthorization()
        }
        await startIfPermitted()
    }

    // MARK: SDK

    @MainActor private static var application: UIApplication?
    @MainActor private static var launchOptions: [UIApplication.LaunchOptionsKey: Any]?
    @MainActor private(set) static var started = false

    /// Steps taken before the reader answered the tracking question; logged if the answer is yes.
    @MainActor private static var waiting: [Step] = []

    /// From the app delegate at launch: starts the SDK only when permitted (it then logs the install
    /// and app activations, FacebookAutoLogAppEventsEnabled in Info.plist). Without a call to
    /// ApplicationDelegate the SDK (18.x, no auto-init) does nothing.
    @MainActor static func start(_ application: UIApplication, options: [UIApplication.LaunchOptionsKey: Any]?) {
        self.application = application
        launchOptions = options
        Task { @MainActor in
            await startIfPermitted()
            await report(.opened)
        }
    }

    @MainActor private static func startIfPermitted() async {
        guard ATTrackingManager.trackingAuthorizationStatus == .authorized, await isAllowed() else { return }
        startSDK()
    }

    @MainActor private static func startSDK() {
        guard !started, let application else { return }
        Settings.shared.isAutoLogAppEventsEnabled = true
        ApplicationDelegate.shared.application(application, didFinishLaunchingWithOptions: launchOptions)
        started = true
        // Started after the app became active (storefront lookup, or a yes given now): log this activation.
        if application.applicationState == .active { AppEvents.shared.activateApp() }
        for step in waiting { log(step) }
        waiting = []
        // Apple Ads: RevenueCat reads the AdServices token and asks Apple which campaign, ad group and
        // keyword led to the install, so trials and purchases show up per keyword.
        if Purchases.isConfigured { Purchases.shared.attribution.enableAdServicesAttributionTokenCollection() }
    }

    /// The reader's answer from the consent step, the sheet or Settings › Privacy. A no stops all
    /// logging at once; the SDK itself stays loaded until the next launch, where it no longer starts.
    /// After a yes, `requestTracking` asks iOS's own question.
    @MainActor static func setConsent(_ value: Consent) {
        consent = value
        switch value {
        case .granted:
            if started { Settings.shared.isAutoLogAppEventsEnabled = true }
            Task {
                await startIfPermitted()
                await report(.opened)
            }
        case .denied:
            waiting = []
            if started { Settings.shared.isAutoLogAppEventsEnabled = false }
        }
    }

    @MainActor private static var canLog: Bool { started && consent != .denied }

    // MARK: Events

    static func record(_ step: Step) {
        Task { @MainActor in
            if canLog {
                log(step)
            } else if ATTrackingManager.trackingAuthorizationStatus == .notDetermined, consent != .denied, !waiting.contains(step) {
                waiting.append(step)
            }
            await report(step)
        }
    }

    @MainActor private static func log(_ step: Step) {
        switch step {
        case .opened:
            break  // the SDK logs activations itself
        case .onboarded:
            AppEvents.shared.logEvent(.completedTutorial)
        case .readPiece:
            // Once per install is enough for optimisation; repeats add noise, not signal.
            guard !UserDefaults.standard.bool(forKey: readPieceKey) else { return }
            UserDefaults.standard.set(true, forKey: readPieceKey)
            AppEvents.shared.logEvent(.viewedContent, parameters: [.contentType: "piece"])
        }
    }

    private static let readPieceKey = "adAttribution.readPieceLogged"

    // MARK: Apple's report, without the SDK

    private static let reportedKey = "adAttribution.reportedStep"

    /// Whether Apple should hear of this step: steps only go up. Nothing reported yet can also mean an
    /// install from before 1.8, where the SDK reported, so a value it may have passed is left alone.
    static func isNews(_ step: Step, reported: Int?, onboarded: Bool, readPiece: Bool) -> Bool {
        if let reported { return step.rawValue > reported }
        return !readPiece && !(step == .opened && onboarded)
    }

    @MainActor private static func report(_ step: Step) async {
        guard await isAllowed() else { return }
        let defaults = UserDefaults.standard
        let reported = defaults.object(forKey: reportedKey) as? Int
        guard isNews(step, reported: reported, onboarded: defaults.bool(forKey: "hasCompletedOnboarding"),
                     readPiece: defaults.bool(forKey: readPieceKey)) else { return }
        defaults.set(step.rawValue, forKey: reportedKey)
        guard !started else { return }  // the SDK has told Apple
        let medium = step == .readPiece
        try? await Postback.updateConversionValue(step.rawValue, coarseConversionValue: medium ? .medium : .low, lockPostback: false)
        try? await SKAdNetwork.updatePostbackConversionValue(step.rawValue, coarseValue: medium ? .medium : .low, lockWindow: false)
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
        // The listening path's reminder opens its step (PathReminder puts the link there).
        if !(response.notification.request.trigger is UNPushNotificationTrigger),
           response.actionIdentifier == UNNotificationDefaultActionIdentifier,
           let link = content.userInfo["link"] as? String, let url = URL(string: link) {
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
