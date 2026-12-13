import SwiftUI
import UIKit
import UserNotifications

/// The Daily Quiz notification (1.7, boards N1–N3): separate from the daily piece reminder, with its
/// own switch and time in Settings › Reminders (default 12:30). One request per day is planned
/// ahead (14 days, so the two reminders stay well under iOS's 64 pending requests); a day whose
/// quiz is already done gets none. The body names the composer of the day's piece; on a
/// composer's birthday it says so; the first day mentions a streak that is still going. The image
/// is the mascot (S1) on the medallion's paper. Copy addresses the reader as "sen" / "du".
enum QuizReminder {
    static let prefix = "daily-quiz"
    static let defaultHour = 12
    static let defaultMinute = 30
    static let daysAhead = 14

    private static let hourKey = "quizReminderHour"
    private static let minuteKey = "quizReminderMinute"
    private static let plannedKey = "quizReminderPlannedAt"
    private static let plannedLanguageKey = "quizReminderPlannedLanguage"

    static var savedTime: DateComponents? {
        let d = UserDefaults.standard
        guard d.object(forKey: hourKey) != nil else { return nil }
        return DateComponents(hour: d.integer(forKey: hourKey), minute: d.integer(forKey: minuteKey))
    }

    /// Asks for permission if needed, saves the time and plans. False if the reader declined.
    @discardableResult
    static func schedule(hour: Int, minute: Int, language: String) async -> Bool {
        let center = UNUserNotificationCenter.current()
        guard (try? await center.requestAuthorization(options: [.alert, .sound, .providesAppNotificationSettings])) == true else { return false }
        PushNotifications.shared.permissionGranted()
        UserDefaults.standard.set(hour, forKey: hourKey)
        UserDefaults.standard.set(minute, forKey: minuteKey)
        await plan(language: language)
        return true
    }

    static func cancel() {
        Task { await removePending() }
        UserDefaults.standard.removeObject(forKey: hourKey)
        UserDefaults.standard.removeObject(forKey: minuteKey)
        UserDefaults.standard.removeObject(forKey: plannedKey)
    }

    /// Replans when the app becomes active (at most hourly), the language changes or today's quiz
    /// is finished (`force`).
    static func refresh(language: String, force: Bool = false) async {
        guard savedTime != nil else { return }
        if !force, planning != nil { return }
        let d = UserDefaults.standard
        if !force, d.string(forKey: plannedLanguageKey) == language,
           let last = d.object(forKey: plannedKey) as? Date, Date.now.timeIntervalSince(last) < 3600 { return }
        let status = await UNUserNotificationCenter.current().notificationSettings().authorizationStatus
        guard status == .authorized || status == .provisional else { return }
        await plan(language: language)
    }

    private static var planning: Task<Void, Never>?

    private static func plan(language: String) async {
        let previous = planning
        let task = Task {
            await previous?.value
            await buildPlan(language: language)
        }
        planning = task
        await task.value
        if planning == task { planning = nil }
    }

    private static func buildPlan(language: String) async {
        guard let time = savedTime, let hour = time.hour, let minute = time.minute else { return }
        let calendar = Calendar.current
        let today = calendar.startOfDay(for: .now)
        var start = today
        let doneToday = QuizStore.isDone(on: APIClient.day())
        if let at = calendar.date(bySettingHour: hour, minute: minute, second: 0, of: start), at <= .now || doneToday {
            start = calendar.date(byAdding: .day, value: 1, to: start) ?? start
        }
        let pieces = await ReminderScheduler.upcoming(from: start, language: language)
        let composers = await ReminderScheduler.composerList(language: language)
        let streak = QuizStore.storedStreak(asOf: APIClient.day(start))

        var requests: [(UNMutableNotificationContent, DateComponents, String)] = []
        for offset in 0..<daysAhead {
            guard let date = calendar.date(byAdding: .day, value: offset, to: start) else { continue }
            let key = APIClient.day(date)
            let composer = pieces[key]?.piece.composer
            let birthday = Birthdays.celebrated(on: date, in: composers, simulated: nil).first { $0.name == composer?.name }
            let content = notification(composerShortName: composer?.shortName, birthday: birthday,
                                       streak: offset == 0 ? streak : 0, language: language)
            var when = calendar.dateComponents([.year, .month, .day], from: date)
            when.hour = hour
            when.minute = minute
            requests.append((content, when, key))
        }
        await removePending()
        let center = UNUserNotificationCenter.current()
        let run = UUID().uuidString.prefix(8)
        for (content, when, key) in requests {
            let trigger = UNCalendarNotificationTrigger(dateMatching: when, repeats: false)
            try? await center.add(UNNotificationRequest(identifier: "\(prefix)-\(key)-\(run)", content: content, trigger: trigger))
        }
        UserDefaults.standard.set(Date.now, forKey: plannedKey)
        UserDefaults.standard.set(language, forKey: plannedLanguageKey)
    }

    /// One day's quiz notification (N1/N2 copy).
    static func notification(composerShortName: String?, birthday: Composer?, streak: Int, language: String) -> UNMutableNotificationContent {
        let content = UNMutableNotificationContent()
        content.sound = .default
        let f = { (key: String, args: [CVarArg]) in
            String(format: L10n.string(String.LocalizationValue(key), code: language), locale: Locale(identifier: language), arguments: args)
        }
        if let birthday {
            content.title = f("quiz.notification.birthdayTitle %@", [BirthdayCopy.possessive(birthday, code: language)])
            content.body = L10n.string("quiz.notification.birthdayBody", code: language)
        } else {
            content.title = L10n.string("quiz.notification.title", code: language)
            if let name = composerShortName {
                content.body = streak > 1 ? f("quiz.notification.bodyStreak %@ %lld", [name, streak])
                                          : f("quiz.notification.body %@", [name])
            } else {
                content.body = streak > 1 ? f("quiz.notification.bodyGenericStreak %lld", [streak])
                                          : L10n.string("quiz.notification.bodyGeneric", code: language)
            }
        }
        return content
    }

    /// Settings › Test: today's notification in five seconds.
    static func sendTest(language: String) async {
        let content = notification(composerShortName: "Beethoven", birthday: nil, streak: QuizStore.storedStreak(asOf: APIClient.day()),
                                   language: language)
        await ReminderScheduler.sendTest(content)
    }

    static func pendingCount() async -> Int {
        await UNUserNotificationCenter.current().pendingNotificationRequests().filter { $0.identifier.hasPrefix(prefix) }.count
    }

    private static func removePending() async {
        let center = UNUserNotificationCenter.current()
        let ids = await center.pendingNotificationRequests().map(\.identifier).filter { $0.hasPrefix(prefix) }
        center.removePendingNotificationRequests(withIdentifiers: ids)
    }

}
