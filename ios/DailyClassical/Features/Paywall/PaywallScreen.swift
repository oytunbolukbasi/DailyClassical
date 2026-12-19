import StoreKit
import SwiftUI

/// Where the paywall was opened from. The raw value is what the server stores (backend
/// routes/events.ts, PAYWALL_SOURCES): never rename one, and add new ones there first.
enum PaywallSource: String, CaseIterable {
    /// Today's locked piece; a locked piece in Library, Keşfet's pages, search results, a composer
    /// sheet; a birthday sheet or the "gift ended" line.
    case today, library, browse, search, composer, birthday
    case settings, wallpaper, seruven, quiz
    /// Dinleme Yolları (1.8): a locked step, or the line at the end of the free path.
    case paths
    /// dailyclassical://premium: a push, an in-app message or a web link.
    case link
}

/// "More of this." (SPEC §4.10): solid full-screen page; only the close button is glass.
/// Two products (EntitlementStore: RevenueCat or StoreKit 2): lifetime (Best value) and monthly
/// (preselected; carries the free trial while the Apple ID can take it).
struct PaywallScreen: View {
    /// What opened it, for the anonymous count (Analytics.paywallOpened).
    let source: PaywallSource

    @Environment(EntitlementStore.self) private var entitlements
    @Environment(\.dismiss) private var dismiss
    @Environment(\.locale) private var locale

    @State private var plan: EntitlementStore.Plan = .monthly
    @State private var purchasing = false
    @State private var restoring = false
    @State private var redeemingCode = false
    @State private var message: LocalizedStringKey?
    @State private var counted = false
    @ScaledMetric(relativeTo: .subheadline) private var restoreSize: CGFloat = 14

    var body: some View {
        GeometryReader { geo in
            ScrollView {
                VStack(alignment: .leading, spacing: 0) {
                    PaywallPainting()
                        .frame(height: HeroHeight.paywall(in: geo.size.height + geo.safeAreaInsets.top))
                        // Continues under the controls column on the side of the iPhone Duo.
                        .backgroundExtensionEffect()

                    Text("paywall.painting.caption")
                        .font(Typography.caption)
                        .lineHeight(1.4)
                        .foregroundStyle(Palette.ink3)
                        .padding(.top, 10)
                        .padding(.horizontal, 24)

                    VStack(alignment: .leading, spacing: 8) {
                        Text("paywall.title")
                            .font(Typography.titleL)
                            .lineHeight(1.15, literata: 28)
                            .tracking(-0.28)
                            .foregroundStyle(Palette.ink)
                            .accessibilityAddTraits(.isHeader)
                        Text("paywall.subtitle")
                            .font(Typography.body15)
                            .lineHeight(1.5)
                            .foregroundStyle(Palette.ink2)
                    }
                    .padding(.top, 22)
                    .padding(.horizontal, 24)

                    VStack(alignment: .leading, spacing: 10) {
                        BenefitLine("paywall.benefit.library")
                        BenefitLine("paywall.benefit.search")
                        BenefitLine("paywall.benefit.catchUp")
                        BenefitLine("paywall.benefit.paths")
                        BenefitLine("paywall.benefit.wallpaper")
                    }
                    .padding(.top, 18)
                    .padding(.horizontal, 24)

                    HStack(spacing: 10) {
                        PlanCard(name: "paywall.plan.lifetime.name", price: Text(verbatim: price(.lifetime)), detail: "paywall.plan.lifetime.detail",
                                 isSelected: plan == .lifetime, showsBadge: true) { plan = .lifetime }
                        // App Review 3.1.2(c): the billed amount ("₺129,99/ay") is the card's headline; the
                        // free trial is only mentioned in the small detail line.
                        PlanCard(name: "paywall.plan.monthly.name", price: Text("paywall.price.monthly \(price(.monthly))"),
                                 detail: entitlements.trialDays.map { "paywall.plan.monthly.trialDetail \($0)" } ?? "paywall.plan.monthly.detail",
                                 isSelected: plan == .monthly, showsBadge: false) { plan = .monthly }
                    }
                    .fixedSize(horizontal: false, vertical: true)
                    .padding(.top, 22 + 10)   // + room for the badge that overhangs the card
                    .padding(.horizontal, 24)

                    Spacer(minLength: 28)

                    bottomBlock
                        .padding(.horizontal, 24)
                        .padding(.bottom, 5)  // + home-indicator inset ≈ the 40 pt bottom padding (SPEC §4.10)
                }
                .frame(minHeight: geo.size.height + geo.safeAreaInsets.top, alignment: .top)  // the scroll view runs under the status bar
            }
            .scrollBounceBehavior(.basedOnSize)
            .ignoresSafeArea(edges: .top)
        }
        .background(Palette.background)
        .overlay(alignment: .topTrailing) {
            GlassIconButton(icon: "close", iconSize: 18, label: "common.close.accessibilityLabel") { dismiss() }
                .padding(.top, 4)  // top 58 on the 844 pt frame = 4 below its status bar; lines up with nav-row buttons
                .padding(.trailing, 16)
        }
        .onAppear {
            guard !counted, !entitlements.isPremium else { return }
            counted = true
            Analytics.shared.paywallOpened(source)
        }
        .task { if entitlements.prices.isEmpty { await entitlements.load() } }
        #if DEBUG
        .task { if ScreenshotScene.plan == "lifetime" { plan = .lifetime } }
        #endif
        .onChange(of: entitlements.isPremium) { _, premium in
            if premium { dismiss() }
        }
    }

    private var bottomBlock: some View {
        VStack(spacing: 16) {
            if let message {
                FormMessage(text: Text(message), isError: false)
                    .multilineTextAlignment(.center)
                    .frame(maxWidth: .infinity)
            }

            Button {
                Task { await buy() }
            } label: {
                ZStack {
                    ctaTitle.opacity(purchasing ? 0 : 1)
                    if purchasing { ProgressView().tint(Palette.onTint) }
                }
            }
            .buttonStyle(.dcPrimary)
            .disabled(purchasing || restoring || !entitlements.isAvailable(plan))

            // App Review 3.1.2: the trial's length, what is billed after it, and how to avoid
            // that, next to the button that starts it.
            // Without a trial the monthly plan still states its price, period and renewal.
            if plan == .monthly {
                Group {
                    if let days = entitlements.trialDays {
                        Text("paywall.trial.terms \(days) \(price(.monthly))")
                    } else {
                        Text("paywall.monthly.terms \(price(.monthly))")
                    }
                }
                .font(Typography.caption)
                .lineHeight(1.45)
                .foregroundStyle(Palette.ink3)
                .multilineTextAlignment(.center)
                .fixedSize(horizontal: false, vertical: true)
            }

            HStack(spacing: 20) {
                Button {
                    Task { await restore() }
                } label: {
                    Text("paywall.restore").font(.system(size: restoreSize))
                }
                // App Store offer codes (e.g. a discounted lifetime for a campaign).
                Button { redeemingCode = true } label: {
                    Text("paywall.redeemCode").font(.system(size: restoreSize))
                }
            }
            .buttonStyle(.dcTextLink)
            .padding(.vertical, -13)  // 44 pt hit target without the extra layout height
            .disabled(purchasing || restoring)
            .offerCodeRedemption(isPresented: $redeemingCode) { result in
                guard case .success = result else { return }
                Task {
                    await entitlements.refreshAfterRedemption()
                    if entitlements.isPremium { dismiss() }
                }
            }

            HStack(spacing: 14) {
                Link(destination: AppLinks.terms(locale)) { Text("paywall.terms") }
                Link(destination: AppLinks.privacy(locale)) { Text("paywall.privacy") }
            }
            .font(Typography.caption)
            .foregroundStyle(Palette.ink3)
            .opensOwnPagesInApp()
        }
    }

    private var ctaTitle: Text {
        // The button names the billed amount, never "free trial" (App Review 3.1.2(c)).
        if plan == .monthly {
            Text("paywall.cta.monthly \(price(.monthly))")
        } else {
            Text("paywall.cta \(price(plan))")
        }
    }

    /// The store's localized price ("₺699,99"), or a dash until products load.
    private func price(_ plan: EntitlementStore.Plan) -> String {
        entitlements.prices[plan] ?? "—"
    }

    private func buy() async {
        message = nil
        purchasing = true
        defer { purchasing = false }
        do {
            if try await entitlements.purchase(plan) { dismiss() }
        } catch {
            message = "paywall.error.purchase"
        }
    }

    private func restore() async {
        message = nil
        restoring = true
        await entitlements.restore()
        restoring = false
        if entitlements.isPremium { dismiss() } else { message = "paywall.restore.none" }
    }
}

/// Caspar David Friedrich, Wanderer above the Sea of Fog (public domain), cropped at 50 % / 30 %.
/// Bundled: `paywall/friedrich-wanderer` in content/app-images.yaml (`npm run images`) gives the
/// HEIC hero and placeholder colour; ImagePipeline finds it by this URL (the yaml `image_url`, the
/// manifest `source`) and only falls back to downloading the Commons original.
struct PaywallPainting: View {
    static let url = URL(string: "https://commons.wikimedia.org/wiki/Special:FilePath/Caspar_David_Friedrich_-_Wanderer_above_the_sea_of_fog.jpg")

    var body: some View {
        PaintingImage(url: Self.url, focus: UnitPoint(x: 0.5, y: 0.3))
            .accessibilityElement()
            .accessibilityLabel(Text("paywall.painting.accessibilityLabel"))
            .accessibilityAddTraits(.isImage)
    }
}

/// Accent checkmark + SF 15/1.4 ink (SPEC §3.14).
struct BenefitLine: View {
    let key: LocalizedStringKey
    init(_ key: LocalizedStringKey) { self.key = key }

    var body: some View {
        HStack(alignment: .top, spacing: 10) {
            Icon("checkmark", size: 18).foregroundStyle(Palette.accent).padding(.top, 1)
            Text(key)
                .font(Typography.body15)
                .lineHeight(1.4)
                .foregroundStyle(Palette.ink)
                .fixedSize(horizontal: false, vertical: true)
        }
        .accessibilityElement(children: .combine)
    }
}

/// Solid plan card (SPEC §3.13): 2 pt accent ring when selected, optional "Best value" badge.
private struct PlanCard: View {
    let name: LocalizedStringKey
    let price: Text
    let detail: LocalizedStringKey
    let isSelected: Bool
    let showsBadge: Bool
    let action: () -> Void

    private var shape: RoundedRectangle { RoundedRectangle(cornerRadius: Radius.card, style: .continuous) }

    var body: some View {
        Button(action: action) {
            VStack(alignment: .leading, spacing: 4) {
                Text(name)
                    .font(Typography.planName)
                    .foregroundStyle(Palette.ink)
                    .padding(.top, 4)
                price
                    .font(Typography.price)
                    .foregroundStyle(Palette.ink)
                    .minimumScaleFactor(0.7)
                    .lineLimit(1)
                Text(detail)
                    .font(Typography.caption)
                    .foregroundStyle(Palette.ink2)
                    .fixedSize(horizontal: false, vertical: true)
            }
            .padding(EdgeInsets(top: 14, leading: 14, bottom: 12, trailing: 14))
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topLeading)
            .background(Palette.surface, in: shape)
            .overlay(shape.strokeBorder(isSelected ? Palette.accent : Palette.rule, lineWidth: isSelected ? 2 : 0.5))
            .overlay(alignment: .topLeading) {
                if showsBadge {
                    Text("paywall.plan.badge.bestValue")
                        .font(Typography.system(10, .semibold, relativeTo: .caption2))
                        .tracking(0.6)
                        .textCase(.uppercase)
                        .foregroundStyle(Palette.onTint)
                        .padding(.vertical, 3)
                        .padding(.horizontal, 8)
                        .background(Palette.accent, in: .capsule)
                        .offset(x: 12, y: -10)
                }
            }
            .contentShape(shape)
        }
        .buttonStyle(.plain)
        .accessibilityElement(children: .combine)
        .accessibilityAddTraits(isSelected ? [.isButton, .isSelected] : .isButton)
    }
}

#Preview {
    Color.gray.sheet(isPresented: .constant(true)) { PaywallScreen(source: .settings) }
        .environment(EntitlementStore())
}
