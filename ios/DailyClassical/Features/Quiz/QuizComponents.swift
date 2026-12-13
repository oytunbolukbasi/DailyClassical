import SwiftUI

// Shared pieces of the quiz screens (design/quiz-seruven Q*, A*, R*; tokens on the Decisions board).

/// The quiz type ramp: Literata 24/1.25 questions, 20/1.25 once answered, 52 the score.
enum QuizType {
    static let question = Typography.literata(24, .medium, relativeTo: .title2)
    static let questionSmall = Typography.literata(20, .medium, relativeTo: .title3)
    static let verdict = Typography.literata(20, .medium, relativeTo: .title3)
    static let score = Typography.literata(52, .medium, relativeTo: .largeTitle)
    static let big = Typography.literata(20, .medium, relativeTo: .title3)
    static let timeline = Typography.literata(16, .medium, relativeTo: .callout)
    static let statValue = Typography.literata(30, .medium, relativeTo: .title)
    static let quote = Typography.literata(19, relativeTo: .body).italic()
}

/// "SORU 1 / 5 · BUGÜNÜN ESERİNDEN": SF 12/600, +0.1em, uppercase.
struct QuizLabel: View {
    /// Already localized (L10n.string); capitalised here with `DisplayCaps` ("PREMIUM", not "PREMİUM").
    let text: String
    var color: Color = Palette.ink2
    @Environment(\.locale) private var locale

    var body: some View {
        Text(verbatim: DisplayCaps.upper(text, language: locale.language.languageCode?.identifier ?? "en"))
            .font(Typography.sectionLabel)
            .tracking(1.2)
            .foregroundStyle(color)
            .fixedSize(horizontal: false, vertical: true)
    }
}

/// Close (or back) on glass at the left, the five progress segments in the middle.
struct QuizTopBar: View {
    var step: Int?
    var total = 5
    var back = false
    let action: () -> Void

    var body: some View {
        HStack {
            GlassIconButton(icon: back ? "chevron-back" : "close", iconSize: 20,
                            label: back ? "common.back.accessibilityLabel" : "common.close.accessibilityLabel", action: action)
            Spacer()
            if let step { QuizProgressBar(step: step, total: total) }
            Spacer()
            Color.clear.frame(width: 44, height: 44)
        }
        .padding(.horizontal, 16)
    }
}

/// Five 20 × 3 pt segments, 6 apart: done ink3, current ink, the rest the selection fill. Calm,
/// not a game bar.
struct QuizProgressBar: View {
    let step: Int
    let total: Int

    var body: some View {
        HStack(spacing: 6) {
            ForEach(0..<total, id: \.self) { i in
                Capsule()
                    .fill(i < step - 1 ? Palette.ink3 : i == step - 1 ? Palette.ink : Palette.ink.opacity(0.12))
                    .frame(width: 20, height: 3)
            }
        }
        .accessibilityElement()
        .accessibilityLabel(Text("quiz.progress.accessibilityLabel \(step) \(total)"))
    }
}

/// One answer as a glyph: a filled note (right first time), a half note (portrait found on the
/// second or third guess; still right), a faded outline note (missed). Shapes differ, not just colour.
struct QuizNotes: View {
    let marks: String
    var size: CGFloat = 24
    var spacing: CGFloat = 8
    var ink: Color = Palette.ink
    var faded: Color = Palette.ink3

    var body: some View {
        HStack(spacing: spacing) {
            ForEach(Array(marks.enumerated()), id: \.offset) { _, c in
                Image(c == "1" ? "note-fill" : c == "h" ? "note-half" : "note")
                    .renderingMode(.template)
                    .resizable()
                    .frame(width: size, height: size)
                    .foregroundStyle(c == "0" ? faded : ink)
            }
        }
        .accessibilityElement()
        .accessibilityLabel(Text("quiz.score.accessibilityLabel \(marks.filter { $0 != "0" }.count) \(marks.count)"))
    }
}

/// An answer row: solid surface, radius 16, min 56 pt (50 once answered), SF 17.
struct QuizOptionRow: View {
    enum State { case plain, correctYours, correct, wrongYours, dim }
    let text: String
    var state: State = .plain
    var compact = false
    var minHeight: CGFloat?

    var body: some View {
        HStack(spacing: 12) {
            Text(verbatim: text)
                .font(Typography.body17)
                .strikethrough(state == .dim)
                .foregroundStyle(state == .dim ? Palette.ink3 : Palette.ink)
                .multilineTextAlignment(.leading)
                .frame(maxWidth: .infinity, alignment: .leading)
                .fixedSize(horizontal: false, vertical: true)
            tag
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 9)
        .frame(minHeight: minHeight ?? (compact ? 50 : 56))
        .background(state == .dim ? Color.clear : Palette.surface, in: .rect(cornerRadius: 16, style: .continuous))
        .overlay(ring)
        .contentShape(.rect(cornerRadius: 16))
    }

    @ViewBuilder private var ring: some View {
        let shape = RoundedRectangle(cornerRadius: 16, style: .continuous)
        switch state {
        case .correct, .correctYours: shape.strokeBorder(Palette.accent, lineWidth: 1.5)
        case .wrongYours: shape.strokeBorder(Palette.ink3, lineWidth: 1.5)
        default: shape.strokeBorder(Palette.rule, lineWidth: 0.5)
        }
    }

    @ViewBuilder private var tag: some View {
        switch state {
        case .correctYours: StateTag(icon: "checkmark", text: Text("quiz.answer.tag.right"), color: Palette.accent)
        case .correct: StateTag(icon: "checkmark", text: Text("quiz.answer.tag.correct"), color: Palette.accent)
        case .wrongYours: StateTag(icon: "close", text: Text("quiz.answer.tag.yours"), color: Palette.ink2, iconSize: 14)
        default: EmptyView()
        }
    }
}

/// "✓ Doğru", "× Senin cevabın": SF 12/600 with an icon.
struct StateTag: View {
    let icon: String
    let text: Text
    let color: Color
    var iconSize: CGFloat = 16

    var body: some View {
        HStack(spacing: 5) {
            Icon(icon, size: iconSize, relativeTo: .caption)
            text.font(Typography.stopTime).tracking(0.24)
        }
        .foregroundStyle(color)
        .fixedSize()
    }
}

/// The grouped list of the result screens: icon, label, chevron or lock. 54 pt rows on a 22 pt card.
struct QuizRows: View {
    struct Row: Identifiable {
        let icon: String
        let title: LocalizedStringKey
        var locked = false
        let action: () -> Void
        var id: String { icon }
    }

    let rows: [Row]

    var body: some View {
        VStack(spacing: 0) {
            ForEach(Array(rows.enumerated()), id: \.element.id) { i, row in
                Button(action: row.action) {
                    HStack(spacing: 12) {
                        Icon(row.icon, size: 20).foregroundStyle(Palette.ink)
                        Text(row.title).font(Typography.body17).foregroundStyle(Palette.ink)
                        Spacer(minLength: 8)
                        if row.locked {
                            Icon("lock", size: 18).foregroundStyle(Palette.ink2)
                                .accessibilityLabel(Text("common.locked.accessibilityLabel"))
                        } else {
                            Image("chevron-forward-small").renderingMode(.template).resizable().scaledToFit()
                                .frame(width: 8, height: 14).foregroundStyle(Palette.ink3)
                                .accessibilityHidden(true)
                        }
                    }
                    .frame(minHeight: 54)
                    .contentShape(.rect)
                }
                .buttonStyle(.plain)
                .overlay(alignment: .top) { if i > 0 { Rectangle().fill(Palette.rule).frame(height: 1) } }
            }
        }
        .padding(.horizontal, 16)
        .background(Palette.surface, in: .rect(cornerRadius: Radius.groupedList, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: Radius.groupedList, style: .continuous).strokeBorder(Palette.rule, lineWidth: 0.5))
    }
}

/// Dates on the quiz screens: "17 Aralık Perşembe", "Thursday 17 December", "Donnerstag, 17. Dezember".
enum QuizDate {
    static func long(_ day: String, language: String) -> String {
        guard let date = parse(day) else { return day }
        let f = DateFormatter()
        f.locale = Locale(identifier: language)
        f.timeZone = .current
        f.dateFormat = switch language {
        case "tr": "d MMMM EEEE"
        case "de": "EEEE, d. MMMM"
        default: "EEEE d MMMM"
        }
        return f.string(from: date)
    }

    /// "Cumartesi": a weekday name (the freeze card).
    static func weekday(_ day: String, language: String) -> String {
        guard let date = parse(day) else { return day }
        return date.formatted(.dateTime.weekday(.wide).locale(Locale(identifier: language)))
    }

    /// "Per", "Thu": the stats week.
    static func shortWeekday(_ day: String, language: String) -> String {
        guard let date = parse(day) else { return day }
        return date.formatted(.dateTime.weekday(.abbreviated).locale(Locale(identifier: language)))
            .replacingOccurrences(of: ".", with: "")
    }

    static func parse(_ day: String) -> Date? {
        let f = DateFormatter()
        f.locale = Locale(identifier: "en_US_POSIX")
        f.timeZone = .current
        f.dateFormat = "yyyy-MM-dd"
        return f.date(from: day)
    }
}

/// Inline markdown from content (*italics*) as an AttributedString.
func quizMarkdown(_ s: String) -> AttributedString {
    (try? AttributedString(markdown: s, options: .init(interpretedSyntax: .inlineOnlyPreservingWhitespace))) ?? AttributedString(s)
}
