import SwiftUI

/// Settings › Reminders (board N3): the daily piece reminder and, separately, the Daily Quiz
/// reminder and the listening path's next step (1.8), each with its switch and a time row that opens the 5-minute wheel below it. Changes
/// apply once the wheel settles. Opened from iOS's notification settings too.
struct ReminderSettingsScreen: View {
    @Environment(LanguageSettings.self) private var language
    @Environment(\.openURL) private var openURL

    private enum Wheel { case piece, quiz, paths }

    @State private var pieceOn: Bool
    @State private var pieceHour: Int
    @State private var pieceMinute: Int
    @State private var quizOn: Bool
    @State private var quizHour: Int
    @State private var quizMinute: Int
    @State private var pathsOn: Bool
    @State private var pathsHour: Int
    @State private var pathsMinute: Int
    @State private var wheel: Wheel?
    @State private var denied = false
    @State private var didLoadPiece = false
    @State private var didLoadQuiz = false
    @State private var didLoadPaths = false

    init() {
        let saved = ReminderScheduler.savedTime
        _pieceOn = State(initialValue: saved != nil)
        _pieceHour = State(initialValue: saved?.hour ?? DailyReminder.defaultHour)
        _pieceMinute = State(initialValue: DailyReminder.snap(saved?.minute ?? 0))
        let quiz = QuizReminder.savedTime
        _quizOn = State(initialValue: quiz != nil)
        _quizHour = State(initialValue: quiz?.hour ?? QuizReminder.defaultHour)
        _quizMinute = State(initialValue: DailyReminder.snap(quiz?.minute ?? QuizReminder.defaultMinute))
        let paths = PathReminder.savedTime
        _pathsOn = State(initialValue: paths != nil)
        _pathsHour = State(initialValue: paths?.hour ?? PathReminder.defaultHour)
        _pathsMinute = State(initialValue: DailyReminder.snap(paths?.minute ?? PathReminder.defaultMinute))
    }

    var body: some View {
        List {
            Section {
                Toggle(isOn: $pieceOn) { Text("settings.dailyReminder").foregroundStyle(Palette.ink) }
                    .tint(Palette.accent)
                    .settingsRow()
                if pieceOn {
                    timeRow(hour: pieceHour, minute: pieceMinute, open: wheel == .piece) { toggle(.piece) }
                    if wheel == .piece {
                        TimeWheel(hour: $pieceHour, minute: $pieceMinute)
                            .listRowInsets(EdgeInsets(top: 0, leading: 16, bottom: 0, trailing: 16))
                            .settingsRow()
                    }
                }
            } header: {
                SettingsHeader("settings.reminders.piece")
            }

            Section {
                Toggle(isOn: $quizOn) { Text("settings.quizReminder").foregroundStyle(Palette.ink) }
                    .tint(Palette.accent)
                    .settingsRow()
                if quizOn {
                    timeRow(hour: quizHour, minute: quizMinute, open: wheel == .quiz) { toggle(.quiz) }
                    if wheel == .quiz {
                        TimeWheel(hour: $quizHour, minute: $quizMinute)
                            .listRowInsets(EdgeInsets(top: 0, leading: 16, bottom: 0, trailing: 16))
                            .settingsRow()
                    }
                }
            } header: {
                SettingsHeader("settings.reminders.quiz")
            } footer: {
                if !denied { SettingsFooter("settings.reminders.footer") }
            }

            Section {
                Toggle(isOn: $pathsOn) { Text("settings.pathReminder").foregroundStyle(Palette.ink) }
                    .tint(Palette.accent)
                    .settingsRow()
                if pathsOn {
                    timeRow(hour: pathsHour, minute: pathsMinute, open: wheel == .paths) { toggle(.paths) }
                    if wheel == .paths {
                        TimeWheel(hour: $pathsHour, minute: $pathsMinute)
                            .listRowInsets(EdgeInsets(top: 0, leading: 16, bottom: 0, trailing: 16))
                            .settingsRow()
                    }
                }
            } header: {
                SettingsHeader("settings.reminders.paths")
            } footer: {
                if denied {
                    VStack(alignment: .leading, spacing: 8) {
                        SettingsFooter("settings.reminder.denied")
                        Button("settings.reminder.openSettings") {
                            if let url = URL(string: UIApplication.openSettingsURLString) { openURL(url) }
                        }
                        .font(Typography.meta13.weight(.semibold))
                        .foregroundStyle(Palette.accent)
                    }
                } else {
                    SettingsFooter("settings.reminders.paths.footer")
                }
            }
        }
        .settingsList()
        .navigationTitle(Text("settings.reminders"))
        .navigationBarTitleDisplayMode(.inline)
        .hidesTabBar()  // every pushed Settings detail, as Account (SPEC §7.15)
        .animation(.easeOut(duration: 0.2), value: pieceOn)
        .animation(.easeOut(duration: 0.2), value: quizOn)
        .animation(.easeOut(duration: 0.2), value: pathsOn)
        .animation(.easeOut(duration: 0.2), value: wheel)
        .task(id: [pieceOn ? 1 : 0, pieceHour, pieceMinute]) {
            // Skip the first pass so simply opening the screen never prompts or reschedules.
            guard didLoadPiece else { didLoadPiece = true; return }
            try? await Task.sleep(for: .milliseconds(400))   // let the wheel settle
            guard !Task.isCancelled else { return }
            if pieceOn {
                let granted = await DailyReminder.schedule(hour: pieceHour, minute: pieceMinute, languageCode: language.code)
                denied = !granted
                if !granted { pieceOn = false }
            } else {
                ReminderScheduler.cancel()
                if wheel == .piece { wheel = nil }
            }
        }
        .task(id: [quizOn ? 1 : 0, quizHour, quizMinute]) {
            guard didLoadQuiz else { didLoadQuiz = true; return }
            try? await Task.sleep(for: .milliseconds(400))
            guard !Task.isCancelled else { return }
            if quizOn {
                let granted = await QuizReminder.schedule(hour: quizHour, minute: quizMinute, language: language.code)
                denied = !granted
                if !granted { quizOn = false }
            } else {
                QuizReminder.cancel()
                if wheel == .quiz { wheel = nil }
            }
        }
        .task(id: [pathsOn ? 1 : 0, pathsHour, pathsMinute]) {
            guard didLoadPaths else { didLoadPaths = true; return }
            try? await Task.sleep(for: .milliseconds(400))
            guard !Task.isCancelled else { return }
            if pathsOn {
                let granted = await PathReminder.schedule(hour: pathsHour, minute: pathsMinute)
                denied = !granted
                if !granted { pathsOn = false }
            } else {
                PathReminder.cancel()
                if wheel == .paths { wheel = nil }
            }
        }
    }

    private func toggle(_ w: Wheel) { wheel = wheel == w ? nil : w }

    /// "Time" and the time, in accent while its wheel is open.
    private func timeRow(hour: Int, minute: Int, open: Bool, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            HStack {
                Text("settings.reminders.time").foregroundStyle(Palette.ink)
                Spacer()
                Text(verbatim: DailyReminder.label(hour: hour, minute: minute))
                    .monospacedDigit()
                    .foregroundStyle(open ? Palette.accent : Palette.ink2)
            }
            .contentShape(.rect)
        }
        .buttonStyle(.plain)
        .settingsRow()
        .accessibilityValue(Text(verbatim: DailyReminder.label(hour: hour, minute: minute)))
        .accessibilityHint(Text("settings.reminders.time.hint"))
    }
}

#Preview {
    NavigationStack { ReminderSettingsScreen() }
        .environment(LanguageSettings())
}
