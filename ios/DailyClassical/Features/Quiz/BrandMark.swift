import SwiftUI

/// Illustration paper and ink (the Serüven hook paintings' ground): the story viewer's ground and
/// image placeholders.
nonisolated enum PaperInk {
    /// #F4EDDF
    static let paper = Color(red: 0xF4 / 255, green: 0xED / 255, blue: 0xDF / 255)
    static let ink = Color(red: 0x14 / 255, green: 0x12 / 255, blue: 0x10 / 255)
}

/// The DailyClassical "d" (the app icon's glyph: Literata Medium) in a paper medallion, where the
/// quiz mascot used to stand (Tur 4, 13 Dec: intro, result, "come back tomorrow", Premium lock).
/// Design: canvas "Quiz ve Serüven: Tur 2", section 12.
struct BrandMedallion: View {
    let diameter: CGFloat
    @Environment(\.colorScheme) private var scheme

    var body: some View {
        Text(verbatim: "d")
            // Fixed size: a logo, not text (the icon's 800/1024 glyph over a 1444 field).
            .font(.custom("Literata", fixedSize: diameter * 0.554).weight(.medium))
            .foregroundStyle(Palette.ink)
            .offset(y: -diameter * 0.02)
            .frame(width: diameter, height: diameter)
            .background(Palette.surface, in: .circle)
            .overlay(Circle().strokeBorder(Palette.rule, lineWidth: 0.5))
            .shadow(color: .black.opacity(scheme == .dark ? 0.35 : 0.08), radius: 15, y: 10)
            .accessibilityHidden(true)
    }
}

/// Keşfet's quiz tile picture: a composer's portrait cropped round on the face, a different one on
/// each visit (owner, 13 Dec). The window is 62 % of the portrait's width, the face (focalY + 0.07)
/// 42 % down it; the composers whose pictures don't crop to a face are left out of the draw.
struct ComposerPortraitDisc: View {
    let portrait: Composer.Portrait
    @Environment(\.displayScale) private var displayScale

    /// Checked one by one on a contact sheet (13 Dec): these are scenes, groups or extreme close-ups.
    static let excluded: Set<String> = ["bartok", "mahler", "rimsky-korsakov", "shostakovich", "vaughan-williams",
                                        "wagner", "grieg", "gershwin", "rachmaninoff", "schoenberg"]

    var body: some View {
        GeometryReader { geo in
            let d = geo.size.width
            let ratio = CGFloat(portrait.height ?? 4) / CGFloat(portrait.width ?? 3)
            let w = d / 0.62
            let h = w * ratio
            let faceY = CGFloat(portrait.focalY ?? 0.25) + 0.07
            let top = min(max(faceY * h - 0.42 * d, 0), max(h - d, 0))
            CachedImage(url: portrait.imageUrl, size: CGSize(width: w, height: h), scale: displayScale) { image in
                Image(uiImage: image)
                    .resizable()
                    .frame(width: w, height: h)
                    .offset(x: -(w - d) / 2, y: -top)
            } placeholder: {
                Palette.surface
            }
            .frame(width: d, height: d, alignment: .topLeading)
        }
        .clipped()
        .accessibilityHidden(true)
    }
}
