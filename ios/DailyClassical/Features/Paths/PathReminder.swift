import UserNotifications

/// The listening path's reminder (1.8, boards N1 and N2): on only when the reader says yes after their
/// first "I've listened", or in Settings › Reminders; default 20:00. Planned for the running path's
/// next step: not on a day whose step is done, not for a step that needs Premium, and for at most
/// `daysAhead` days after the last step, so it goes quiet by itself. Two texts take turns.
enum PathReminder {
    static let prefix = "path-step"
    static let defaultHour = 20
    static let defaultMinute = 0
    static let daysAhead = 3

    static let hourKey = "pathReminderHour"
    static let minuteKey = "pathReminderMinute"
    /// The question after the first "I've listened" comes once; using the switch answers it too.
    static var wasAsked: Bool {
        get { UserDefaults.standard.bool(forKey: "pathReminderAsked") }
        set { UserDefaults.standard.set(newValue, forKey: "pathReminderAsked") }
    }

    static var savedTime: DateComponents? {
        let d = UserDefaults.standard
        guard d.object(forKey: hourKey) != nil else { return nil }
        return DateComponents(hour: d.integer(forKey: hourKey), minute: d.integer(forKey: minuteKey))
    }

    /// Asks for permission if needed, saves the time and plans. False if notifications are not allowed.
    @discardableResult
    static func schedule(hour: Int, minute: Int) async -> Bool {
        let center = UNUserNotificationCenter.current()
        guard (try? await center.requestAuthorization(options: [.alert, .sound, .providesAppNotificationSettings])) == true else { return false }
        PushNotifications.shared.permissionGranted()
        let d = UserDefaults.standard
        d.set(hour, forKey: hourKey)
        d.set(minute, forKey: minuteKey)
        wasAsked = true
        PathStore.shared.remindersChanged()
        return true
    }

    static func cancel() {
        let d = UserDefaults.standard
        d.removeObject(forKey: hourKey)
        d.removeObject(forKey: minuteKey)
        wasAsked = true
        Task { await removePending() }
    }

    /// The evenings to remind on: from today (or tomorrow once today's time has passed or its step is
    /// done) up to `daysAhead` days after the last step.
    static func days(lastListened: Date?, hour: Int, minute: Int, now: Date = .now, calendar: Calendar = .current) -> [Date] {
        let today = calendar.startOfDay(for: now)
        // Opened but nothing listened yet: today counts as the start.
        let last = min(lastListened.map { calendar.startOfDay(for: $0) } ?? today, today)
        return (0...daysAhead).compactMap { offset -> Date? in
            guard let day = calendar.date(byAdding: .day, value: offset, to: last),
                  let at = calendar.date(bySettingHour: hour, minute: minute, second: 0, of: day), at > now else { return nil }
            if offset == 0, lastListened != nil { return nil }  // that day's step is done
            return at
        }
    }

    private static var planning: Task<Void, Never>?

    /// Plans again after any change: a step, the language, Premium, the time, a new day.
    static func refresh(store: PathStore = .shared, premium: Bool, language: String) async {
        let previous = planning
        let task = Task {
            await previous?.value
            await plan(store: store, premium: premium, language: language)
        }
        planning = task
        await task.value
        if planning == task { planning = nil }
    }

    private static func plan(store: PathStore, premium: Bool, language: String) async {
        guard let time = savedTime, let hour = time.hour, let minute = time.minute else { return }
        let center = UNUserNotificationCenter.current()
        let status = await center.notificationSettings().authorizationStatus
        guard status == .authorized || status == .provisional else { return }
        await removePending()
        guard let path = store.running, let next = store.nextStep(path),
              premium || path.free || next == 0 else { return }
        let last = store.listened[path.id]?.values.max()
            .flatMap { try? Date($0, strategy: Date.ISO8601FormatStyle(timeZone: .current).year().month().day()) }
        for (i, day) in days(lastListened: last, hour: hour, minute: minute).enumerated() {
            let note = await notification(path: path, step: next, second: i % 2 == 1, language: language)
            let when = Calendar.current.dateComponents([.year, .month, .day, .hour, .minute], from: day)
            try? await center.add(UNNotificationRequest(identifier: "\(prefix)-\(APIClient.day(day))-\(UUID().uuidString.prefix(8))", content: note,
                                                        trigger: UNCalendarNotificationTrigger(dateMatching: when, repeats: false)))
        }
    }

    /// N1: A "Your next step is ready", or B "Do you have 8 minutes?" with the step's one line.
    static func notification(path: ListeningPath, step index: Int, second: Bool, language: String) async -> UNMutableNotificationContent {
        let note = text(path: path, step: index, second: second, language: language)
        if let picture = await ReminderScheduler.paintingAttachment(pieceID: path.steps[index].pieceId) { note.attachments = [picture] }
        return note
    }

    static func text(path: ListeningPath, step index: Int, second: Bool, language: String) -> UNMutableNotificationContent {
        let step = path.steps[index], note = UNMutableNotificationContent()
        note.sound = .default
        note.userInfo = ["link": "dailyclassical://paths/\(path.id)/\(index + 1)"]
        if second {
            note.title = L10n.string("paths.notification.b.title \(step.minutes)", code: language)
            note.body = L10n.string("paths.notification.b.body \(step.teaser) \(path.label) \(index + 1)", code: language)
        } else {
            note.title = L10n.string("paths.notification.a.title", code: language)
            note.body = L10n.string("paths.notification.a.body \(path.label) \(index + 1) \(step.title) \(step.minutes)", code: language)
        }
        return note
    }

    /// Settings › Test: both texts, for the running path or the first one.
    static func sendTest(language: String, second: Bool) async {
        let store = PathStore.shared
        guard let path = store.running ?? store.freePath else { return }
        await ReminderScheduler.sendTest(notification(path: path, step: store.nextStep(path) ?? 0, second: second, language: language))
    }

    private static func removePending() async {
        let center = UNUserNotificationCenter.current()
        let ids = await center.pendingNotificationRequests().map(\.identifier).filter { $0.hasPrefix(prefix) }
        center.removePendingNotificationRequests(withIdentifiers: ids)
    }
}
