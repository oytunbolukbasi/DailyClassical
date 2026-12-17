import SwiftUI

// MARK: - R1 / R2 result

/// The score after the fifth answer: the "d" mark, the notes, the streak, a line about tomorrow
/// and the rows (Tur 4, 13 Dec: no mascot, no Share, no archive).
struct QuizResultView: View {
    let session: QuizSession
    let close: () -> Void
    let stats: () -> Void
    let quick: () -> Void
    @Environment(QuizStore.self) private var store
    @Environment(EntitlementStore.self) private var entitlements
    @Environment(\.locale) private var locale

    var body: some View {
        let score = session.score
        let total = session.questions.count
        QuizScaffold(contentTop: 100, close: close) {
            VStack(spacing: 0) {
                BrandMedallion(diameter: 150)
                QuizLabel(text: label)
                    .multilineTextAlignment(.center)
                    .padding(.top, 12)
                Text(verbatim: "\(score) / \(total)")
                    .font(QuizType.score)
                    .foregroundStyle(Palette.ink)
                    .padding(.top, 6)
                    .accessibilityHidden(true)
                QuizNotes(marks: session.marks)
                    .padding(.top, 12)
                if session.marks.contains("h") {
                    HStack(spacing: 6) {
                        Image("note-half").renderingMode(.template).resizable().frame(width: 14, height: 14)
                            .foregroundStyle(Palette.ink2)
                            .accessibilityHidden(true)
                        Text("quiz.result.halfNote")
                            .font(Typography.caption)
                            .foregroundStyle(Palette.ink2)
                    }
                    .padding(.top, 6)
                }
                if session.launch.kind == .daily, store.currentStreak > 0 {
                    Text("quiz.streak.days \(store.currentStreak)")
                        .font(Typography.meta14)
                        .foregroundStyle(Palette.ink)
                        .padding(.top, 10)
                }
                Text(score == total ? "quiz.result.hookPerfect" : "quiz.result.hook")
                    .font(Typography.literata(16, relativeTo: .callout).italic())
                    .lineHeight(1.45, literata: 16)
                    .foregroundStyle(Palette.ink2)
                    .multilineTextAlignment(.center)
                    .padding(.top, 8)
                    .padding(.horizontal, 8)
                QuizRows(rows: rows)
                    .padding(.top, 26)
            }
            .frame(maxWidth: .infinity)
        }
    }

    private var label: String {
        let language = locale.language.languageCode?.identifier ?? "en"
        if session.launch == .quick { return L10n.string("quiz.quick.label", code: language) }
        return L10n.string("quiz.label.numberDate \(session.number ?? 0) \(QuizDate.long(session.date, language: language))", code: language)
    }

    private var rows: [QuizRows.Row] {
        [
            .init(icon: "stats", title: "quiz.rows.stats", action: stats),
            .init(icon: "metronome", title: "quiz.rows.quick", locked: !entitlements.isPremium, action: quick),
        ]
    }
}

// MARK: - R3 today's quiz is done

/// Keşfet › quiz tile once today's quiz is done: the "d" mark, "Come back tomorrow", the notes and
/// streak, and the rows (answers, stats, quick quiz).
struct QuizDoneScreen: View {
    @Environment(\.quizSystemBack) private var systemBack
    @Environment(QuizStore.self) private var store
    @Environment(EntitlementStore.self) private var entitlements
    @Environment(AppRouter.self) private var router
    @Environment(\.dismiss) private var dismiss
    @State private var lock = false
    @State private var paywall = false
    @State private var showStats = false

    var body: some View {
        let result = store.todayResult
        QuizScaffold(back: true, contentTop: 104, close: { dismiss() }) {
            VStack(spacing: 0) {
                BrandMedallion(diameter: 170)
                Text("quiz.done.title")
                    .font(Typography.titleXL)
                    .tracking(-0.3)
                    .foregroundStyle(Palette.ink)
                    .multilineTextAlignment(.center)
                    .padding(.top, 14)
                    .accessibilityAddTraits(.isHeader)
                Text("quiz.done.subtitle")
                    .font(Typography.system(17, relativeTo: .body))
                    .foregroundStyle(Palette.ink2)
                    .padding(.top, 6)
                if let result {
                    HStack(spacing: 12) {
                        QuizNotes(marks: result.marks, size: 18, spacing: 5)
                        Text(store.currentStreak > 0 ? "quiz.done.scoreStreak \(result.score) \(result.marks.count) \(store.currentStreak)"
                                                     : "quiz.done.score \(result.score) \(result.marks.count)")
                            .font(Typography.meta14)
                            .foregroundStyle(Palette.ink)
                    }
                    .padding(.top, 16)
                }
                QuizRows(rows: [
                    .init(icon: "checkmark", title: "quiz.rows.answers") { router.quiz = .review(store.todayKey) },
                    .init(icon: "stats", title: "quiz.rows.stats") { showStats = true },
                    .init(icon: "metronome", title: "quiz.rows.quick", locked: !entitlements.isPremium) {
                        if entitlements.isPremium { router.quiz = .quick } else { lock = true }
                    },
                ])
                .padding(.top, 26)
            }
            .frame(maxWidth: .infinity)
        }
        .toolbar(systemBack ? .automatic : .hidden, for: .navigationBar)
        .toolbar(removing: .title)
        .navigationDestination(isPresented: $showStats) { QuizStatsScreen().environment(\.quizSystemBack, systemBack) }
        .quizPremiumLock(isPresented: $lock, paywall: $paywall)
        .fullScreenCover(isPresented: $paywall) { PaywallScreen(source: .quiz) }
    }
}

// MARK: - R4 stats

struct QuizStatsScreen: View {
    @Environment(\.quizSystemBack) private var systemBack
    @Environment(QuizStore.self) private var store
    @Environment(\.dismiss) private var dismiss
    @Environment(\.locale) private var locale

    var body: some View {
        let language = locale.language.languageCode?.identifier ?? "en"
        QuizScaffold(back: true, contentTop: 112, close: { dismiss() }) {
            VStack(alignment: .leading, spacing: 0) {
                Text("quiz.stats.title")
                    .font(Typography.display)
                    .tracking(-0.34)
                    .foregroundStyle(Palette.ink)
                    .accessibilityAddTraits(.isHeader)
                LazyVGrid(columns: [GridItem(.flexible(), spacing: 12), GridItem(.flexible(), spacing: 12)], spacing: 12) {
                    stat(Text(verbatim: "\(store.playedCount)"), "quiz.stats.played")
                    stat(Text(store.correctRate.map { Self.percent($0, language: language) } ?? "–"), "quiz.stats.rate")
                    stat(Text("quiz.stats.days \(store.currentStreak)"), "quiz.stats.current")
                    stat(Text("quiz.stats.days \(store.progress.longest)"), "quiz.stats.longest")
                }
                .padding(.top, 20)
                SectionLabel("quiz.stats.week").padding(.top, 30)
                week(language: language).padding(.top, 12)
                Text("quiz.stats.footer")
                    .font(Typography.caption)
                    .foregroundStyle(Palette.ink3)
                    .padding(.top, 22)
            }
        }
        .toolbar(systemBack ? .automatic : .hidden, for: .navigationBar)
        .toolbar(removing: .title)
    }

    private static func percent(_ v: Double, language: String) -> String {
        v.formatted(.percent.precision(.fractionLength(0)).locale(Locale(identifier: language)))
    }

    private func stat(_ value: Text, _ key: LocalizedStringKey) -> some View {
        VStack(alignment: .leading, spacing: 4) {
            value
                .font(QuizType.statValue)
                .foregroundStyle(Palette.ink)
                .lineLimit(1)
                .minimumScaleFactor(0.6)
            Text(key)
                .font(Typography.meta13)
                .foregroundStyle(Palette.ink2)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(.horizontal, 16)
        .padding(.vertical, 14)
        .card()
        .accessibilityElement(children: .combine)
    }

    private func week(language: String) -> some View {
        HStack(spacing: 0) {
            ForEach(store.lastSevenDays(), id: \.day) { day in
                VStack(spacing: 0) {
                    VStack(spacing: 4) {
                        switch day.mark {
                        case .score(let s):
                            ForEach(0..<5, id: \.self) { i in
                                // column-reverse: filled from the bottom.
                                let filled = (4 - i) < s
                                Circle()
                                    .fill(filled ? Palette.accent : .clear)
                                    .overlay(Circle().strokeBorder(filled ? .clear : Palette.ink3, lineWidth: 1.25))
                                    .frame(width: 10, height: 10)
                            }
                        case .none:
                            EmptyView()
                        }
                    }
                    .frame(height: 62, alignment: .bottom)
                    Text(verbatim: {
                        if case .score(let s) = day.mark { return "\(s)" }
                        return "–"
                    }())
                    .font(Typography.literata(15, .medium, relativeTo: .subheadline))
                    .foregroundStyle(Palette.ink)
                    .padding(.top, 8)
                    Text(verbatim: QuizDate.shortWeekday(day.day, language: language))
                        .font(Typography.micro)
                        .foregroundStyle(Palette.ink2)
                        .padding(.top, 2)
                }
                .frame(maxWidth: .infinity)
                .accessibilityElement(children: .combine)
            }
        }
        .padding(.vertical, 16)
        .padding(.horizontal, 10)
        .card()
    }

}

// MARK: - R5 Premium lock

extension View {
    /// The quick quiz lock (R5): a 450 pt sheet with the "d" mark, "See Premium" and
    /// "Not now". "See Premium" closes the sheet and raises `paywall`.
    func quizPremiumLock(isPresented: Binding<Bool>, paywall: Binding<Bool>) -> some View {
        sheet(isPresented: isPresented) {
            QuizPremiumLockSheet {
                isPresented.wrappedValue = false
                Task {
                    try? await Task.sleep(for: .milliseconds(400))
                    paywall.wrappedValue = true
                }
            }
        }
    }
}

struct QuizPremiumLockSheet: View {
    let seePremium: () -> Void
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        // R5: left-aligned like the board (medallion, title and copy at the gutter).
        VStack(alignment: .leading, spacing: 0) {
            BrandMedallion(diameter: 132)
            Text("quiz.lock.title")
                .font(Typography.titleM)
                .lineHeight(1.25, literata: 24)
                .foregroundStyle(Palette.ink)
                .padding(.top, 14)
                .accessibilityAddTraits(.isHeader)
            Text("quiz.lock.message")
                .font(Typography.system(16, relativeTo: .callout))
                .lineHeight(1.5)
                .foregroundStyle(Palette.ink2)
                .fixedSize(horizontal: false, vertical: true)
                .padding(.top, 8)
            Button("quiz.lock.seePremium", action: seePremium)
                .buttonStyle(.dcPrimary)
                .padding(.top, 24)
            Button("quiz.lock.notNow") { dismiss() }
                .buttonStyle(.dcSecondary)
                .padding(.top, 10)
        }
        .padding(.horizontal, Spacing.pageGutter)
        .padding(.top, 34)
        .frame(maxHeight: .infinity, alignment: .top)
        .presentationDetents([.height(450)])
        .presentationDragIndicator(.visible)
        .presentationCornerRadius(Radius.sheet)
        .presentationBackground(Palette.background)
    }
}
