import SwiftUI

/// Keşfet's two feature tiles (board K1): Daily Quiz and Bestecinin Serüveni, side by side above
/// the plates. Each is a round picture on a ringed tile (a random composer's portrait for the
/// quiz, 13 Dec), a check badge once done and a Literata
/// name; no meta lines (owner, 12 Dec: the details are inside).
struct DiscoverTiles: View {
    @Environment(QuizStore.self) private var quiz
    @Environment(SeruvenStore.self) private var seruven
    @Environment(AppRouter.self) private var router
    @Environment(ContentStore.self) private var content
    /// The quiz tile's composer, drawn again each time Keşfet appears.
    @State private var portraitID: String?

    var body: some View {
        HStack(alignment: .top, spacing: 12) {
            quizTile
            seruvenTile
        }
        .onAppear { drawPortrait() }
    }

    private func drawPortrait() {
        #if DEBUG
        if let id = UserDefaults.standard.string(forKey: "shotPortrait") { portraitID = id; return }
        #endif
        let pool = content.composers.values
            .filter { $0.portrait?.imageUrl != nil && !ComposerPortraitDisc.excluded.contains($0.id) }
            .map(\.id)
        let others = pool.filter { $0 != portraitID }
        portraitID = (others.isEmpty ? pool : others).randomElement()
    }

    // MARK: Quiz

    private var quizTile: some View {
        let done = quiz.todayResult
        return Button {
            if done != nil { router.searchPath.append(QuizRoute.done) } else { router.quiz = .daily }
        } label: {
            DiscoverTile(done: done != nil, name: Text("quiz.name")) {
                if let id = portraitID, let portrait = content.composers[id]?.portrait {
                    ComposerPortraitDisc(portrait: portrait)
                } else {
                    Palette.surface
                }
            }
        }
        .buttonStyle(.plain)
    }

    // MARK: Serüven

    private var seruvenTile: some View {
        let featured = seruven.featured
        let read = featured.map { seruven.isRead($0.id) } ?? false
        return Button {
            router.searchPath.append(BrowseRoute.seruven)
        } label: {
            DiscoverTile(done: read, name: Text("seruven.name")) {
                if let featured {
                    let crop = SceneCrop.tile(for: featured.id)
                    SceneImage(url: featured.hook, zoom: crop.zoom, cx: crop.cx, cy: crop.cy)
                } else {
                    PaperInk.paper
                }
            }
        }
        .buttonStyle(.plain)
    }
}

/// A K1 tile: 171 pt high, page colour with a 1.5 pt rule ring, a 150 pt disc in the middle; the
/// name below it.
struct DiscoverTile<Disc: View>: View {
    let done: Bool
    let name: Text
    @ViewBuilder let disc: Disc

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            ZStack {
                disc
                    .frame(width: 150, height: 150)
                    .clipShape(.circle)
            }
            .frame(maxWidth: .infinity)
            .frame(height: 171)
            .background(Palette.background, in: .rect(cornerRadius: 16, style: .continuous))
            .overlay(RoundedRectangle(cornerRadius: 16, style: .continuous).strokeBorder(Palette.rule, lineWidth: 1.5))
            .overlay(alignment: .topTrailing) {
                if done {
                    Icon("checkmark", size: 16)
                        .foregroundStyle(Palette.accent)
                        .frame(width: 28, height: 28)
                        .background(Palette.background, in: .circle)
                        .overlay(Circle().strokeBorder(Palette.rule, lineWidth: 0.5))
                        .padding(8)
                }
            }
            name
                .font(Typography.rowTitle)
                .lineHeight(1.25, literata: 17)
                .foregroundStyle(Palette.ink)
                .padding(.top, 4)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .contentShape(.rect)
        .accessibilityElement(children: .combine)
        .accessibilityAddTraits(.isButton)
        .accessibilityValue(done ? Text("quiz.tile.done.accessibilityValue") : Text(verbatim: ""))
    }
}


// MARK: - Scene crops

/// Where each hook illustration is cropped in a small frame (design tools/core.py SCFOCUS and the
/// K1 tile crops): zoom over the frame width, and the focus point as shares of the 9:16 image.
struct SceneCrop {
    let zoom: CGFloat
    let cx: CGFloat
    let cy: CGFloat

    static func tile(for id: String) -> SceneCrop {
        switch id {
        case "beethoven-a": SceneCrop(zoom: 1.28, cx: 0.505, cy: 0.618)
        case "beethoven-b": SceneCrop(zoom: 1.28, cx: 0.47, cy: 0.64)
        default: SceneCrop(zoom: 1.28, cx: 0.5, cy: 0.62)
        }
    }

    static func thumb(for id: String) -> SceneCrop {
        switch id {
        case "beethoven-b": SceneCrop(zoom: 1.12, cx: 0.47, cy: 0.63)
        case "beethoven-c": SceneCrop(zoom: 1.12, cx: 0.5, cy: 0.64)
        case "myth-d": SceneCrop(zoom: 1.12, cx: 0.5, cy: 0.56)
        default: SceneCrop(zoom: 1.12, cx: 0.5, cy: 0.61)
        }
    }
}

/// A 9:16 hook illustration in any frame: `w = frame width × zoom`, `h = w × 16/9`, the focus
/// point centred and the edges clamped so the frame is always covered.
struct SceneImage: View {
    let url: URL?
    var zoom: CGFloat = 1.12
    var cx: CGFloat = 0.5
    var cy: CGFloat = 0.6
    @Environment(\.displayScale) private var displayScale

    var body: some View {
        GeometryReader { geo in
            let bw = geo.size.width, bh = geo.size.height
            let w0 = bw * zoom
            // Never narrower or shorter than the frame.
            let w = max(w0, bh * 9 / 16)
            let h = w * 16 / 9
            let left = min(0, max(bw - w, bw / 2 - cx * w))
            let top = min(0, max(bh - h, bh / 2 - cy * h))
            CachedImage(url: url, size: CGSize(width: w, height: h), scale: displayScale) { image in
                Image(uiImage: image)
                    .resizable()
                    .frame(width: w, height: h)
                    .offset(x: left, y: top)
            } placeholder: {
                PaperInk.paper
            }
            .frame(width: bw, height: bh, alignment: .topLeading)
        }
        .background(PaperInk.paper)
        .clipped()
        .accessibilityHidden(true)
    }
}
