import SwiftUI

/// Ad-measurement consent (EU/EEA, UK, Switzerland storefronts; Core/Services/AdAttribution.swift):
/// the last welcome step for new readers, a one-time sheet for readers who finished the welcome
/// before 1.6. Yes and no carry the same weight, side by side, as the law asks. After a yes, iOS
/// asks its own tracking question; elsewhere only iOS asks (AdAttribution.requestTracking).
struct AdConsentScreen: View {
    var dots: PageDots?
    let onAnswer: () -> Void

    var body: some View {
        VStack(spacing: 0) {
            ScrollView {
                VStack(alignment: .leading, spacing: 12) {
                    Text("adConsent.title")
                        .font(Typography.titleXL)
                        .tracking(-0.3)
                        .lineHeight(1.15, literata: 30)
                        .foregroundStyle(Palette.ink)
                        .accessibilityAddTraits(.isHeader)
                    Text("adConsent.body")
                        .font(Typography.body15)
                        .lineHeight(1.5)
                        .foregroundStyle(Palette.ink2)
                }
                .fixedSize(horizontal: false, vertical: true)
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding(.horizontal, 32)
                .padding(.top, dots == nil ? 72 : 140)  // welcome: as the reminder step; sheet: below the grabber

                AdConsentSteps()
                    .card(radius: Radius.groupedList)
                    .padding(.horizontal, 24)
                    .padding(.top, 40)  // as the reminder step's time wheel
            }
            .scrollBounceBehavior(.basedOnSize)
            .ignoresSafeArea(edges: .top)

            VStack(spacing: 16) {
                if let dots { dots }
                HStack(spacing: 12) {
                    Button("adConsent.deny") { answer(.denied) }
                        .buttonStyle(.dcSecondary)
                    Button("adConsent.allow") { answer(.granted) }
                        .buttonStyle(.dcSecondary)
                }
                Text("adConsent.footnote")
                    .font(Typography.caption)
                    .lineHeight(1.4)
                    .foregroundStyle(Palette.ink3)
                    .tint(Palette.accent)
                    .multilineTextAlignment(.center)
                    .fixedSize(horizontal: false, vertical: true)
            }
            .padding(.horizontal, 24)
            .padding(.top, 16)
            .padding(.bottom, 8)
        }
        .welcomeSides()
        .background(Palette.background.ignoresSafeArea())
    }

    private func answer(_ consent: AdAttribution.Consent) {
        AdAttribution.setConsent(consent)
        onAnswer()
    }
}

/// What is shared, drawn: the four anonymous steps as a line of stations, then what is not shared.
private struct AdConsentSteps: View {
    private let steps: [(icon: String, label: LocalizedStringKey)] = [
        ("arrow.down.app", "adConsent.step.install"),
        ("book", "adConsent.step.firstRead"),
        ("gift", "adConsent.step.trial"),
        ("checkmark.seal", "adConsent.step.purchase"),
    ]

    var body: some View {
        VStack(spacing: 0) {
            HStack(alignment: .top, spacing: 4) {
                ForEach(steps.indices, id: \.self) { i in
                    VStack(spacing: 8) {
                        Image(systemName: steps[i].icon)
                            .font(.system(size: 17, weight: .regular))
                            .foregroundStyle(Palette.accent)
                            .frame(width: 44, height: 44)
                            .background(Palette.accent.opacity(0.1), in: .circle)
                            .background(Palette.surface, in: .circle)  // opaque, so the thread stops at the rim
                        Text(steps[i].label)
                            .font(Typography.caption)
                            .foregroundStyle(Palette.ink2)
                            .multilineTextAlignment(.center)
                            .lineLimit(2)
                            .minimumScaleFactor(0.85)
                    }
                    .frame(maxWidth: .infinity)
                }
            }
            // The thread between the stations, behind the circles (22 = half a circle).
            .background(alignment: .top) {
                Rectangle()
                    .fill(Palette.rule)
                    .frame(height: 1)
                    .padding(.horizontal, 44)
                    .padding(.top, 22)
            }
            .padding(.horizontal, 12)
            .padding(.vertical, 20)

            Rectangle().fill(Palette.rule).frame(height: 1)

            Label("adConsent.notShared", systemImage: "eye.slash")
                .font(Typography.meta13)
                .foregroundStyle(Palette.ink2)
                .frame(maxWidth: .infinity, minHeight: 48)
        }
        .accessibilityElement(children: .combine)
    }
}

extension View {
    /// Readers who finished the welcome before 1.6 are asked once, on a sheet, when their
    /// storefront needs it; new readers answer inside the welcome flow instead. Then iOS's tracking
    /// question, once, for everyone who hasn't refused.
    func adConsentPrompt(onboarded: Bool) -> some View {
        modifier(AdConsentPrompt(onboarded: onboarded))
    }
}

private struct AdConsentPrompt: ViewModifier {
    let onboarded: Bool
    @Environment(\.scenePhase) private var scenePhase
    @State private var show = false

    func body(content: Content) -> some View {
        content
            .background {
                Color.clear
                    .sheet(isPresented: $show, onDismiss: askTracking) {
                        AdConsentScreen { show = false }
                            .interactiveDismissDisabled()
                    }
            }
            .task(id: onboarded && scenePhase == .active) {
                guard onboarded, scenePhase == .active, !show else { return }
                if await AdAttribution.shouldAskConsent() { show = true } else { askTracking() }
            }
    }

    /// Not tied to the view's task: iOS's prompt makes the scene inactive, which would cancel it.
    private func askTracking() {
        Task {
            try? await Task.sleep(for: .seconds(1))  // let the welcome cover or the sheet close first
            await AdAttribution.requestTracking()
        }
    }
}
