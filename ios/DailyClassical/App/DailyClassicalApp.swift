import SwiftUI
import WidgetKit

@main
struct DailyClassicalApp: App {
    @UIApplicationDelegateAdaptor(AppDelegate.self) private var appDelegate
    @State private var language = LanguageSettings()
    @State private var appearance = AppearanceSettings()
    @State private var content = ContentStore()
    @State private var session = SessionStore()
    @State private var entitlements = EntitlementStore()
    @State private var router = AppRouter()
    @State private var quiz = QuizStore()
    @State private var seruven = SeruvenStore()
    @State private var paths = PathStore.shared
    @Environment(\.scenePhase) private var scenePhase

    var body: some Scene {
        WindowGroup {
            RootView()
                .environment(language)
                .environment(appearance)
                .environment(content)
                .environment(session)
                .environment(entitlements)
                .environment(router)
                .environment(quiz)
                .environment(seruven)
                .environment(paths)
                // One switch drives every Text lookup, date/number format and the API locale.
                .environment(\.locale, language.locale)
                .preferredColorScheme(appearance.theme.colorScheme)
                .tint(Palette.accent)
                .task(id: language.code) {
                    await content.reload(language: language.code)
                    // Reminders name each day's piece in the app's language.
                    await ReminderScheduler.refresh(language: language.code)
                }
                // Daily Quiz and Serüven (1.7).
                .task(id: language.code) {
                    async let q: Void = quiz.reload(language: language.code)
                    async let s: Void = seruven.reload(language: language.code)
                    _ = await (q, s)
                    await QuizReminder.refresh(language: language.code)
                }
                // Dinleme Yolları (1.8): the texts; then, after each change the reader makes (a second
                // later, so a few in a row go together), the account and the reminder.
                .task(id: language.code) { await paths.reload(language: language.code) }
                .task(id: "\(paths.revision)|\(session.userID ?? "-")|\(language.code)|\(entitlements.isPremium)") {
                    try? await Task.sleep(for: .seconds(1))
                    guard !Task.isCancelled else { return }
                    await session.syncPaths()
                    await PathReminder.refresh(premium: entitlements.isPremium, language: language.code)
                }
                .task {
                    // The widget fetches its own feed only when this build reads the API (debug builds
                    // default to bundled fixtures), so app and widget show the same plan.
                    UserDefaults(suiteName: "group.co.dailyclassical")?.set(ContentSource.isAPI, forKey: "contentFromAPI")
                    // Refresh widgets whenever the app (and its content) changes.
                    WidgetCenter.shared.reloadAllTimelines()
                    await session.refreshAccount()
                    await session.refreshFavourites()
                }
                // The reminder's birthday sentence differs for Premium (no gift line): replan on a change.
                .onChange(of: entitlements.isPremium, initial: true) { old, new in
                    ReminderScheduler.premium = new
                    if old != new { Task { await ReminderScheduler.refresh(language: language.code, force: true) } }
                }
                // Account-level (comp) Premium unlocks the same things as a purchase.
                .onChange(of: session.accountPremium, initial: true) { entitlements.accountPremium = session.accountPremium }
                // Purchases show up against the signed-in account in RevenueCat.
                .task(id: session.userID) { await entitlements.identify(userID: session.userID) }
                // Anonymous usage counts for the admin page (Core/Services/Analytics.swift).
                .onChange(of: scenePhase, initial: true) {
                    guard scenePhase == .active else { return }
                    Analytics.shared.appBecameActive()
                    // Keep the next days' reminders in step with the schedule (at most hourly).
                    Task { await ReminderScheduler.refresh(language: language.code) }
                    // A new day: today's quiz, and the quiz reminders' streak line.
                    Task {
                        await quiz.refreshIfNewDay()
                        await QuizReminder.refresh(language: language.code)
                    }
                    Task { await PathReminder.refresh(premium: entitlements.isPremium, language: language.code) }
                }
                // Push registration (Core/Services/PushNotifications.swift): only with permission.
                .task(id: "\(language.code)|\(entitlements.isPremium)|\(session.userID ?? "-")|\(scenePhase == .active)") {
                    guard scenePhase == .active else { return }
                    await PushNotifications.shared.update(language: language.code, premium: entitlements.isPremium)
                }
                // Crash and hang reports from MetricKit, for the admin page (Core/Services/Diagnostics.swift).
                .task { Diagnostics.shared.start() }
        }
    }
}
