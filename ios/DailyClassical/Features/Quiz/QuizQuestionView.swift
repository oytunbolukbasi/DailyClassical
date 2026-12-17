import SwiftUI

/// One question (Q1–Q6) and, once answered, its answer (A1–A4): the options stay on screen with
/// their state, then the mascot's head, the verdict, the fact and a link to the piece.
struct QuizQuestionScreen: View {
    let session: QuizSession
    let close: () -> Void
    let openPiece: (String) -> Void
    let openStory: (String) -> Void
    @Environment(QuizStore.self) private var store
    @Environment(ContentStore.self) private var content
    @Environment(EntitlementStore.self) private var entitlements
    @Environment(\.locale) private var locale
    @State private var paywall = false

    var body: some View {
        if let q = session.current {
            let answered = session.isAnswered(q)
            QuizScaffold(step: session.index + 1, total: session.questions.count, close: close) {
                VStack(alignment: .leading, spacing: 0) {
                    header(q, answered: answered)
                    QuizFormatView(session: session, question: q, answered: answered)
                    if answered {
                        answerBlock(q).padding(.top, 18)
                            .transition(.opacity.combined(with: .offset(y: 8)))
                    }
                }
                .animation(.easeOut(duration: 0.25), value: answered)
            } bottom: {
                bottomButton(q, answered: answered)
            }
            .fullScreenCover(isPresented: $paywall) { PaywallScreen(source: .quiz) }
        }
    }

    // MARK: Header

    @ViewBuilder private func header(_ q: QuizQuestion, answered: Bool) -> some View {
        if answered {
            QuizLabel(text: label(q))
                .frame(minHeight: 22, alignment: .leading)
            Text(verbatim: prompt(q))
                .font(QuizType.questionSmall)
                .lineHeight(1.25, literata: 20)
                .foregroundStyle(Palette.ink)
                .fixedSize(horizontal: false, vertical: true)
                .padding(.top, 4)
                .accessibilityAddTraits(.isHeader)
        } else {
            QuizLabel(text: label(q))
                .frame(maxWidth: .infinity, minHeight: 22, alignment: .leading)
            Text(verbatim: prompt(q))
                .font(QuizType.question)
                .lineHeight(1.25, literata: 24)
                .foregroundStyle(Palette.ink)
                .fixedSize(horizontal: false, vertical: true)
                .padding(.top, 6)
                .accessibilityAddTraits(.isHeader)
        }
    }

    /// The prompt without a leading "Myth or fact?" (the label above already says it).
    private func prompt(_ q: QuizQuestion) -> String {
        guard q.format == .myth else { return q.prompt }
        let lead = L10n.string("quiz.label.myth", code: content.language)
        if q.prompt.hasPrefix(lead) {
            let rest = q.prompt.dropFirst(lead.count).trimmingCharacters(in: .whitespaces)
            if !rest.isEmpty { return rest }
        }
        return q.prompt
    }

    private func label(_ q: QuizQuestion) -> String {
        let language = locale.language.languageCode?.identifier ?? "en"
        let n = L10n.string("quiz.label.question \(session.index + 1) \(session.questions.count)", code: language)
        let kind: String.LocalizationValue? = switch q.format {
        case .portrait: "quiz.label.portrait"
        case .timeline: "quiz.label.timeline"
        case .letter: "quiz.label.letter"
        case .myth: "quiz.label.myth"
        case .painting: "quiz.label.painting"
        case .four: q.piece != nil && session.launch == .daily ? "quiz.label.todaysPiece" : nil
        }
        guard let kind else { return n }
        return "\(n) · \(L10n.string(kind, code: language))"
    }

    // MARK: Answer

    private func answerBlock(_ q: QuizQuestion) -> some View {
        let right = session.mark(q) != "0"
        return HStack(alignment: .top, spacing: 14) {
            VStack(alignment: .leading, spacing: 0) {
                verdict(q, right: right)
                    .font(QuizType.verdict)
                    .lineHeight(1.25, literata: 20)
                    .foregroundStyle(Palette.ink)
                    .fixedSize(horizontal: false, vertical: true)
                ForEach(Array(facts(q).enumerated()), id: \.offset) { i, text in
                    Text(quizMarkdown(text))
                        .font(Typography.body15)
                        .lineHeight(1.5)
                        .foregroundStyle(Palette.ink2)
                        .fixedSize(horizontal: false, vertical: true)
                        .padding(.top, i == 0 ? 4 : 10)
                }
                link(q).padding(.top, 10)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
        }
        .accessibilityElement(children: .contain)
    }

    private func verdict(_ q: QuizQuestion, right: Bool) -> Text {
        switch q.format {
        case .myth:
            return Text(q.isMythAnswer == true ? "quiz.verdict.myth" : "quiz.verdict.fact")
        case .timeline:
            return Text(right ? "quiz.verdict.orderRight" : "quiz.verdict.orderWrong")
        default:
            if right { return Text("quiz.verdict.right") }
            let answer = q.shuffledCorrectIndex.flatMap { q.options.indices.contains($0) ? q.options[$0].text : nil } ?? ""
            return Text("quiz.verdict.answer \(ShareText.sentence(answer))")
        }
    }

    /// The myth verdict without its leading "Myth." / "Efsane." (the heading says it), then the fact.
    private func facts(_ q: QuizQuestion) -> [String] {
        var out: [String] = []
        if q.format == .myth, var v = q.verdict?.trimmingCharacters(in: .whitespaces), !v.isEmpty {
            if let dot = v.firstIndex(of: "."), v.distance(from: v.startIndex, to: dot) <= 28 {
                v = String(v[v.index(after: dot)...]).trimmingCharacters(in: .whitespaces)
            }
            // "Probably: …" / "Büyük olasılıkla: …": the heading already says "Most likely a myth".
            if let colon = v.firstIndex(of: ":"), v.distance(from: v.startIndex, to: colon) <= 20 {
                let rest = v[v.index(after: colon)...].trimmingCharacters(in: .whitespaces)
                if let first = rest.first { v = first.uppercased() + rest.dropFirst() }
            }
            if !v.isEmpty { out.append(v) }
        }
        if let f = q.fact, !f.isEmpty { out.append(f) }
        return out
    }

    @ViewBuilder private func link(_ q: QuizQuestion) -> some View {
        if let story = q.story {
            Button { openStory(story) } label: {
                Text("quiz.answer.story \(Text("seruven.myths.title"))")
                    .font(Typography.body15)
                    .foregroundStyle(Palette.accent)
                    .multilineTextAlignment(.leading)
            }
            .buttonStyle(.plain)
        } else if let id = q.links.first ?? q.piece,
                  let piece = content.library.value?.first(where: { $0.id == id }) {
            let locked = content.isLocked(id, premium: entitlements.isPremium)
            Button {
                if locked { paywall = true } else { openPiece(id) }
            } label: {
                HStack(alignment: .firstTextBaseline, spacing: 6) {
                    if locked { Icon("lock", size: 16).alignmentGuide(.firstTextBaseline) { $0[.bottom] - 3 } }
                    Text("quiz.answer.openPiece \(piece.title)")
                        .multilineTextAlignment(.leading)
                }
                .font(Typography.body15)
                .foregroundStyle(Palette.accent)
                .contentShape(.rect)
            }
            .buttonStyle(.plain)
            .accessibilityValue(locked ? Text("common.locked.accessibilityLabel") : Text(verbatim: ""))
        }
    }

    // MARK: Bottom

    @ViewBuilder private func bottomButton(_ q: QuizQuestion, answered: Bool) -> some View {
        if answered {
            let last = session.index + 1 >= session.questions.count
            Button(last ? (session.isReview ? "quiz.review.done" : "quiz.next.result") : "quiz.next.question") {
                if last && session.isReview { close(); return }
                withAnimation(.easeOut(duration: 0.2)) { session.next(store: store) }
            }
            .buttonStyle(.dcPrimary)
        } else if q.format == .timeline {
            Button("quiz.timeline.confirm") {
                withAnimation(.easeOut(duration: 0.25)) { session.confirmOrder(store: store) }
            }
            .buttonStyle(.dcPrimary)
        }
    }
}

// MARK: - Formats

/// The body of a question by format, asked or answered.
struct QuizFormatView: View {
    let session: QuizSession
    let question: QuizQuestion
    let answered: Bool
    @Environment(QuizStore.self) private var store
    @Environment(ContentStore.self) private var content

    var body: some View {
        switch question.format {
        case .four: options(top: answered ? 16 : 20)
        case .letter: letter
        case .painting: painting
        case .portrait: portrait
        case .myth: myth
        case .timeline: QuizTimelineView(session: session, question: question, answered: answered)
        }
    }

    // MARK: Four options

    private func options(top: CGFloat, compact: Bool = false, minHeight: CGFloat? = nil, dimMisses: Bool = false) -> some View {
        let given = session.answers[question.id]
        let correct = question.shuffledCorrectIndex
        let misses = session.misses(for: question)
        return VStack(spacing: 8) {
            ForEach(Array(question.options.enumerated()), id: \.offset) { i, option in
                let state: QuizOptionRow.State = {
                    if answered {
                        if i == correct { return given?.choice == i ? .correctYours : .correct }
                        if given?.choice == i { return .wrongYours }
                        if misses.contains(i) { return .dim }
                        return .plain
                    }
                    return dimMisses && misses.contains(i) ? .dim : .plain
                }()
                Button {
                    withAnimation(.easeOut(duration: 0.25)) { session.choose(i, store: store) }
                } label: {
                    QuizOptionRow(text: option.text, state: state, compact: answered || compact, minHeight: answered ? nil : minHeight)
                }
                .buttonStyle(QuizPressStyle())
                .disabled(answered || state == .dim)
                .accessibilityAddTraits(state == .correctYours || state == .wrongYours ? .isSelected : [])
            }
        }
        .padding(.top, top)
    }

    // MARK: Letter (Q4)

    private var letter: some View {
        VStack(alignment: .leading, spacing: 0) {
            if let quote = question.quote {
                Text(verbatim: quote)
                    .font(QuizType.quote)
                    .lineHeight(1.45, literata: 19)
                    .foregroundStyle(Palette.ink)
                    .fixedSize(horizontal: false, vertical: true)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(.vertical, answered ? 14 : 18)
                    .padding(.horizontal, 20)
                    .card()
                    .padding(.top, answered ? 12 : 16)
            }
            options(top: answered ? 14 : 18, compact: true)
        }
    }

    // MARK: Painting (Q6)

    private var painting: some View {
        VStack(alignment: .leading, spacing: 0) {
            PaintingImage(url: question.image)
                .frame(height: answered ? 150 : 218)
                .frame(maxWidth: .infinity)
                .clipShape(.rect(cornerRadius: 16, style: .continuous))
                .padding(.top, 14)
                .accessibilityHidden(true)
            options(top: 14, compact: true)
        }
    }

    // MARK: Portrait (Q2)

    private var portrait: some View {
        let misses = session.misses(for: question)
        let guess = min(misses.count, 2)
        let blur: CGFloat = answered ? 0 : [16, 7, 3][guess]
        return VStack(alignment: .leading, spacing: 0) {
            if let clue = question.clue {
                Text("quiz.portrait.clue \(clue)")
                    .font(Typography.body15)
                    .lineHeight(1.5)
                    .foregroundStyle(Palette.ink2)
                    .fixedSize(horizontal: false, vertical: true)
                    .padding(.top, 6)
            }
            PaintingImage(url: question.image, focus: focus)
                .frame(height: answered ? 170 : 236)
                .frame(maxWidth: .infinity)
                .scaleEffect(answered ? 1 : 1.12)
                .blur(radius: blur, opaque: true)
                .clipShape(.rect(cornerRadius: 16, style: .continuous))
                .padding(.top, 14)
                .animation(.easeOut(duration: 0.6), value: blur)
                .accessibilityHidden(true)
            if !answered {
                HStack {
                    Text(guess == 0 ? "quiz.portrait.guess1" : guess == 1 ? "quiz.portrait.guess2" : "quiz.portrait.guess3")
                        .font(Typography.caption)
                        .foregroundStyle(Palette.ink3)
                    Spacer()
                    HStack(spacing: 4) {
                        ForEach(0..<3, id: \.self) { i in
                            Circle().fill(i <= guess ? Palette.ink : Palette.ink.opacity(0.18)).frame(width: 6, height: 6)
                        }
                    }
                    .accessibilityHidden(true)
                }
                .padding(.top, 8)
            }
            options(top: answered ? 14 : 12, minHeight: 48, dimMisses: true)
        }
    }

    /// The composer's portrait focus (the face), from the image's composer id.
    private var focus: UnitPoint {
        let id = question.image?.lastPathComponent.replacingOccurrences(of: "-hero.heic", with: "") ?? ""
        return UnitPoint(x: 0.5, y: content.composers[id]?.portrait?.focalY ?? 0.25)
    }

    // MARK: Myth (Q5)

    private var myth: some View {
        let given = session.answers[question.id]?.myth
        let isMyth = question.isMythAnswer
        return HStack(spacing: 12) {
            mythButton(isMyth: false, given: given, answer: isMyth)
            mythButton(isMyth: true, given: given, answer: isMyth)
        }
        .fixedSize(horizontal: false, vertical: true)
        .padding(.top, answered ? 16 : 22)
    }

    private func mythButton(isMyth: Bool, given: Bool?, answer: Bool?) -> some View {
        let isAnswer = answered && answer == isMyth
        let isYours = answered && given == isMyth
        return Button {
            withAnimation(.easeOut(duration: 0.25)) { session.answerMyth(isMyth, store: store) }
        } label: {
            VStack(spacing: 8) {
                Icon(isMyth ? "myth" : "doc", size: 22).foregroundStyle(Palette.ink)
                Text(isMyth ? "quiz.myth.myth" : "quiz.myth.fact")
                    .font(QuizType.big)
                    .lineHeight(1.25, literata: 20)
                    .foregroundStyle(Palette.ink)
                    .multilineTextAlignment(.center)
                    .fixedSize(horizontal: false, vertical: true)
                if isAnswer {
                    StateTag(icon: "checkmark", text: Text(isYours ? "quiz.answer.tag.right" : "quiz.answer.tag.answer"), color: Palette.accent)
                } else if isYours {
                    StateTag(icon: "close", text: Text("quiz.answer.tag.yours"), color: Palette.ink2, iconSize: 14)
                }
            }
            .padding(.horizontal, 12)
            .padding(.vertical, 14)
            .frame(maxWidth: .infinity, minHeight: answered ? 104 : 132, maxHeight: .infinity)
            .background(Palette.surface, in: .rect(cornerRadius: 16, style: .continuous))
            .overlay {
                let shape = RoundedRectangle(cornerRadius: 16, style: .continuous)
                if isAnswer { shape.strokeBorder(Palette.accent, lineWidth: 1.5) }
                else if isYours { shape.strokeBorder(Palette.ink3, lineWidth: 1.5) }
                else { shape.strokeBorder(Palette.rule, lineWidth: 0.5) }
            }
            .contentShape(.rect(cornerRadius: 16))
        }
        .buttonStyle(QuizPressStyle())
        .disabled(answered)
    }
}

/// A light press for option rows and the myth buttons.
struct QuizPressStyle: ButtonStyle {
    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .opacity(configuration.isPressed ? 0.7 : 1)
            .scaleEffect(configuration.isPressed ? 0.99 : 1)
    }
}

// MARK: - Timeline (Q3, A4)

struct QuizTimelineView: View {
    let session: QuizSession
    let question: QuizQuestion
    let answered: Bool
    @State private var dragging: Int?
    @State private var dragOffset: CGFloat = 0
    /// Row height plus the 8 pt gap, measured.
    @State private var pitch: CGFloat = 68

    var body: some View {
        if answered { answer } else { ordering }
    }

    private var order: [Int] { session.orders[question.id] ?? Array(question.options.indices) }

    private var ordering: some View {
        VStack(alignment: .leading, spacing: 0) {
            end("quiz.timeline.oldest").padding(.top, 18)
            VStack(spacing: 8) {
                ForEach(Array(order.enumerated()), id: \.element) { pos, option in
                    row(pos: pos, option: option)
                        .offset(y: dragging == pos ? dragOffset : 0)
                        .zIndex(dragging == pos ? 1 : 0)
                }
            }
            .padding(.top, 8)
            end("quiz.timeline.newest").padding(.top, 8)
            Text("quiz.timeline.hint")
                .font(Typography.meta13)
                .foregroundStyle(Palette.ink2)
                .padding(.top, 14)
        }
    }

    private func end(_ key: LocalizedStringKey) -> some View {
        Text(key)
            .font(Typography.caption)
            .tracking(0.6)
            .textCase(.uppercase)
            .foregroundStyle(Palette.ink3)
    }

    private func row(pos: Int, option: Int) -> some View {
        HStack(spacing: 6) {
            Icon("drag", size: 20)
                .foregroundStyle(Palette.ink3)
                .frame(width: 32, height: 44)
                .contentShape(.rect)
                .gesture(drag(pos))
            Text(verbatim: question.options[option].text)
                .font(QuizType.timeline)
                .lineHeight(1.25, literata: 16)
                .foregroundStyle(Palette.ink)
                .fixedSize(horizontal: false, vertical: true)
                .frame(maxWidth: .infinity, alignment: .leading)
            arrow("chevron-up-q", enabled: pos > 0, label: "quiz.timeline.up") { move(pos, pos - 1) }
            arrow("chevron-down-q", enabled: pos < order.count - 1, label: "quiz.timeline.down") { move(pos, pos + 1) }
        }
        .padding(.vertical, 6)
        .padding(.leading, 8)
        .padding(.trailing, 6)
        .frame(minHeight: 60)
        .card()
        .shadow(color: .black.opacity(dragging == pos ? 0.12 : 0), radius: 10, y: 4)
        .onGeometryChange(for: CGFloat.self) { $0.size.height } action: { if pos == 0 { pitch = $0 + 8 } }
        .accessibilityElement(children: .combine)
        .accessibilityLabel(Text(verbatim: "\(pos + 1). \(question.options[option].text)"))
        .accessibilityActions {
            if pos > 0 { Button("quiz.timeline.up") { move(pos, pos - 1) } }
            if pos < order.count - 1 { Button("quiz.timeline.down") { move(pos, pos + 1) } }
        }
    }

    private func arrow(_ icon: String, enabled: Bool, label: LocalizedStringKey, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Icon(icon, size: 20)
                .foregroundStyle(Palette.ink2)
                .opacity(enabled ? 1 : 0.3)
                .frame(width: 44, height: 44)
                .contentShape(.rect)
        }
        .buttonStyle(.plain)
        .disabled(!enabled)
        .accessibilityLabel(Text(label))
    }

    private func move(_ from: Int, _ to: Int) {
        withAnimation(.spring(response: 0.3, dampingFraction: 0.85)) { session.move(question, from: from, to: to) }
    }

    private func drag(_ pos: Int) -> some Gesture {
        DragGesture(minimumDistance: 4)
            .onChanged { value in
                if dragging == nil { dragging = pos }
                guard let from = dragging else { return }
                dragOffset = value.translation.height
                // Swap with the neighbour once the row passes half of it.
                let target = from + Int((dragOffset / pitch).rounded())
                let clamped = min(max(target, 0), order.count - 1)
                if clamped != from {
                    withAnimation(.spring(response: 0.25, dampingFraction: 0.9)) {
                        session.move(question, from: from, to: clamped > from ? from + 1 : from - 1)
                    }
                    let step: CGFloat = clamped > from ? pitch : -pitch
                    dragOffset -= step
                    dragging = clamped > from ? from + 1 : from - 1
                }
            }
            .onEnded { _ in
                withAnimation(.spring(response: 0.3, dampingFraction: 0.85)) {
                    dragging = nil
                    dragOffset = 0
                }
            }
    }

    // A4: the right order, earliest first; each row says whether the reader had it there.
    private var answer: some View {
        let given = session.answers[question.id]?.order ?? []
        let correct = question.shuffledCorrectOrder
        return VStack(spacing: 8) {
            ForEach(Array(correct.enumerated()), id: \.offset) { pos, option in
                let ok = given.indices.contains(pos) && given[pos] == option
                HStack(spacing: 10) {
                    Text(verbatim: "\(pos + 1)")
                        .font(Typography.stopTime)
                        .foregroundStyle(Palette.ink3)
                        .frame(width: 14, alignment: .leading)
                    Text(verbatim: question.options[option].text)
                        .font(QuizType.timeline)
                        .lineHeight(1.25, literata: 16)
                        .foregroundStyle(Palette.ink)
                        .fixedSize(horizontal: false, vertical: true)
                        .frame(maxWidth: .infinity, alignment: .leading)
                    if let year = question.options[option].year {
                        Text(verbatim: String(year))
                            .font(Typography.stopTime)
                            .foregroundStyle(Palette.accent)
                    }
                    Icon(ok ? "checkmark" : "close", size: ok ? 16 : 14)
                        .foregroundStyle(Palette.ink2)
                        .accessibilityLabel(Text(ok ? "quiz.timeline.inPlace" : "quiz.timeline.notInPlace"))
                }
                .padding(.vertical, 6)
                .padding(.horizontal, 14)
                .frame(minHeight: 52)
                .card()
                .accessibilityElement(children: .combine)
            }
        }
        .padding(.top, 16)
    }
}
