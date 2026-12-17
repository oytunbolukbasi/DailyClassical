import SwiftUI
import WidgetKit

/// Approved design: https://claude.ai/artifact/RXtNStkS5trgkiZrkRRuvj ("Widgets"). Text never
/// sits on the painting; in the accented (tinted) Home Screen mode the painting is desaturated
/// and the accent lines take the system tint.
struct TodayWidgetView: View {
    let entry: TodayEntry
    @Environment(\.widgetFamily) private var family

    var body: some View {
        if let piece = entry.piece {
            switch family {
            case .systemMedium: medium(piece)
            case .systemLarge: large(piece)
            default: small(piece)
            }
        } else {
            Text(verbatim: "DailyClassical").font(.custom("Literata", size: 17)).foregroundStyle(Palette.ink)
        }
    }

    // MARK: Sizes

    private func small(_ p: WidgetPiece) -> some View {
        VStack(alignment: .leading, spacing: 0) {
            painting.frame(height: 96)
            VStack(alignment: .leading, spacing: 3) {
                Text(verbatim: p.composerShortName).modifier(Overline(color: Palette.accent)).widgetAccentable()
                Text(verbatim: p.shortTitle)
                    .font(.custom("Literata", size: 15).weight(.medium))
                    .foregroundStyle(Palette.ink)
                    .lineLimit(2)
                    .minimumScaleFactor(0.85)
            }
            .padding(.horizontal, 13).padding(.top, 9)
            Spacer(minLength: 0)
        }
    }

    private func medium(_ p: WidgetPiece) -> some View {
        HStack(spacing: 0) {
            painting.frame(width: 146)
            VStack(alignment: .leading, spacing: 4) {
                dateLine(short: true)
                Text(verbatim: p.composerName)
                    .font(.system(size: 12, weight: .medium)).foregroundStyle(Palette.accent)
                    .lineLimit(1).padding(.top, 2).widgetAccentable()
                Text(verbatim: p.shortTitle)
                    .font(.custom("Literata", size: 17).weight(.medium)).foregroundStyle(Palette.ink)
                    .lineLimit(2).minimumScaleFactor(0.85)
                Spacer(minLength: 2)
                Text(verbatim: p.hook)
                    .font(.custom("Literata", size: 13).italic()).foregroundStyle(Palette.ink2)
                    .lineLimit(2)
            }
            .padding(.leading, 14).padding(.trailing, 15).padding(.vertical, 14)
            .frame(maxWidth: .infinity, alignment: .leading)
        }
    }

    private func large(_ p: WidgetPiece) -> some View {
        VStack(alignment: .leading, spacing: 0) {
            painting.frame(height: 168)
            VStack(alignment: .leading, spacing: 5) {
                dateLine(short: false)
                Text(verbatim: p.composerName)
                    .font(.system(size: 13, weight: .medium)).foregroundStyle(Palette.accent)
                    .padding(.top, 1).widgetAccentable()
                Text(verbatim: p.title)
                    .font(.custom("Literata", size: 20).weight(.medium)).foregroundStyle(Palette.ink)
                    .lineLimit(2).minimumScaleFactor(0.85)
                Text(verbatim: [p.hook, entry.inOneLine].compactMap { $0 }.joined(separator: " "))
                    .font(.custom("Literata", size: 14).italic()).foregroundStyle(Palette.ink2)
                    .lineLimit(3).padding(.top, 2)
                Text("today.meta \(String(p.year)) \(p.durationMin) \(p.movementCount)")
                    .font(.system(size: 12)).foregroundStyle(Palette.ink3)
                    .padding(.top, 3)
            }
            .padding(.horizontal, 18).padding(.top, 13)
            Spacer(minLength: 0)
        }
    }

    // MARK: Parts

    /// Pixel budget per family on 3× screens: the widget's width/height in points × 3.
    private var maxPixel: CGFloat {
        switch family {
        case .systemSmall: 520
        case .systemMedium: 620
        default: 1100
        }
    }

    /// Fills the frame it is given and never asks for more: as an overlay the picture can't push the
    /// layout. Laid out on its own, a tall painting (David's Napoleon, 17 Dec) made the medium widget's
    /// row taller than the widget, and the first and last lines of the text were cut off.
    private var painting: some View {
        Color.clear.overlay { picture }.clipped()
    }

    @ViewBuilder private var picture: some View {
        if let url = entry.imageURL, let image = WidgetData.painting(at: url, maxPixel: maxPixel) {
            GeometryReader { box in
                let scale = max(box.size.width / image.size.width, box.size.height / image.size.height)
                let size = CGSize(width: image.size.width * scale, height: image.size.height * scale)
                // Upright paintings are mostly portraits: the crop stays near the top, so nobody loses
                // their head (same share as Android's WidgetViews). Others stay centred.
                let focus = image.size.height > image.size.width * 1.1 ? 0.12 : 0.5
                Image(uiImage: image)
                    .resizable()
                    .widgetAccentedRenderingMode(.desaturated)
                    .frame(width: size.width, height: size.height)
                    .offset(x: (box.size.width - size.width) / 2, y: (box.size.height - size.height) * focus)
            }
        } else {
            Palette.stripeA
        }
    }

    /// "TODAY · MON 5 OCT" (medium) / "TODAY · MONDAY 5 OCTOBER" (large), in the app's language.
    private func dateLine(short: Bool) -> some View {
        // en_GB gives the design's "Mon 5 Oct" order (en_US would print "Mon, Oct 5").
        let locale = Locale(identifier: ["tr": "tr_TR", "de": "de_DE"][entry.language] ?? "en_GB")
        let style = short
            ? Date.FormatStyle(locale: locale).weekday(.abbreviated).day().month(.abbreviated)
            : Date.FormatStyle(locale: locale).weekday(.wide).day().month(.wide)
        // A composer's birthday replaces the date (A6): "Mozart’s birthday · 271" / "Mozart 271 yaşında" /
        // "Mozart · 271. Geburtstag".
        if let b = entry.birthday {
            // Composer names are capitalised the non-Turkish way ("GRIEG", not "GRİEG"; uppercase I
            // stays I under the Turkish textCase below). Turkish composers keep Turkish caps.
            let turkish: Set<String> = ["Erkin"]
            let caps = turkish.contains(b.name) ? b.name : b.name.uppercased(with: Locale(identifier: "en"))
            let name = entry.language == "en" ? "\(caps)’s" : caps
            return Text("widget.birthday \(name) \(b.years)").modifier(Overline(color: Palette.accent))
        }
        return Text("widget.today \(entry.date.formatted(style))").modifier(Overline(color: Palette.ink3))
    }
}

private struct Overline: ViewModifier {
    let color: Color
    func body(content: Content) -> some View {
        content.font(.system(size: 10, weight: .semibold)).tracking(0.8).textCase(.uppercase)
            .foregroundStyle(color).lineLimit(1)
    }
}
