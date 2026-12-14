import assert from "node:assert/strict";
import { existsSync, mkdirSync, mkdtempSync, readFileSync, writeFileSync } from "node:fs";
import { tmpdir } from "node:os";
import { dirname, join } from "node:path";
import { test } from "node:test";
import { fileURLToPath } from "node:url";
import { parse as parseYaml } from "yaml";

process.env.JWT_SECRET ??= "test-secret-test-secret-test-secret-123";
process.env.DATABASE_URL ??= "postgres://user:pass@localhost:5432/none";
const { buildSeruven, hookImageKey, downloadUrl, placeCaps, foreignNames } = await import("../src/content/seruven-build.js");
const { quizReferences } = await import("../src/content/quiz-build.js");
const { featuredMoment, isoWeekIndex } = await import("../src/content/seruven.js");
const { manifestImage } = await import("../src/content/repository.js");
const { seruvenRoutes } = await import("../src/routes/seruven.js");

const repo = join(dirname(fileURLToPath(import.meta.url)), "../..");
const contentRoot = join(repo, "content");

// --- the builder on a small fixture ---------------------------------------------------------------
const FIXTURE = {
  "beethoven.yaml": `
composer: beethoven
moments:
  - id: beethoven-a
    letter: A
    free: false
    year: 1802
    title: { en: The Heiligenstadt Testament, tr: Heiligenstadt Vasiyeti, de: Das Heiligenstädter Testament }
    place: { en: "Heiligenstadt · 1802", tr: "Heiligenstadt · 1802", de: "Heiligenstadt · 1802" }
    hook_image: beethoven-A
    cards:
      - kind: hook
        text: { en: Hook, tr: Kanca, de: Haken }
      - kind: text
        status: L
        text: { en: Text, tr: Metin, de: Text }
        image: { url: "https://commons.wikimedia.org/wiki/File:Beethoven_Hornemann.jpg", credit: "Horneman, 1803" }
      - kind: listen
        piece: unpublished-piece
        text: { en: Listen, tr: Dinle, de: Hören }
      - kind: sources
        items: ["Thayer 1921"]
  - id: beethoven-e
    letter: E
    free: true
    year: 1792
    title: { en: From Bonn to Haydn, tr: Bonn’dan Haydn’a, de: Von Bonn zu Haydn }
    place: { en: Bonn, tr: Bonn, de: Bonn }
    hook_image: beethoven-E
    cards:
      - kind: hook
        text: { en: Hook, tr: Kanca, de: Haken }
      - kind: quote
        text: { en: "“Q”", tr: "“S”", de: "„Z“" }
        original: "„Z“"
        attribution: { en: W, tr: W, de: W }
      - kind: listen
        piece: published-piece
        text: { en: Listen, tr: Dinle, de: Hören }
      - kind: sources
        items: ["Wegeler 1838"]
`,
  "myths.yaml": `
moments:
  - id: myth-d
    letter: D
    free: true
    year: 1808
    composer: beethoven
    title: { en: Fate knocks, tr: Kader kapıyı çalar, de: Das Schicksal pocht }
    hook_image: myth-D
    cards:
      - kind: claim
        text: { en: Claim, tr: İddia, de: Behauptung }
      - kind: verdict
        verdict: myth
        label: { en: Myth, tr: Efsane, de: Mythos }
        text: { en: Why, tr: Neden, de: Warum }
      - kind: sources
        items: ["Schindler 1840"]
`,
};

function fixture(extra: Record<string, string> = {}) {
  const dir = mkdtempSync(join(tmpdir(), "seruven-"));
  mkdirSync(join(dir, "seruven"));
  for (const [f, s] of Object.entries({ ...FIXTURE, ...extra })) writeFileSync(join(dir, "seruven", f), s);
  return buildSeruven({
    dir: join(dir, "seruven"), repoRoot: dir,  // no design/ folder: hooks come from the manifest keys
    pieceIds: new Set(["published-piece", "unpublished-piece"]), paintings: new Map(),
    composers: [{ id: "beethoven", born: 1770, died: 1827, names: { en: { name: "Ludwig van Beethoven", short: "Beethoven" }, tr: { name: "Ludwig van Beethoven", short: "Beethoven" } } }],
    manifestKeys: new Set(["seruven/beethoven-a", "seruven/beethoven-e", "seruven/myth-d"]),
  });
}

test("the Serüven builder: chronological moments, localized cards, myths free", () => {
  const { builds, problems } = fixture();
  assert.deepEqual(problems, []);
  const tr = builds.tr;
  assert.deepEqual(tr.composers[0]!.moments.map((m) => m.id), ["beethoven-e", "beethoven-a"]);
  assert.equal(tr.composers[0]!.moments[1]!.cards[1]!.text, "Metin");
  assert.equal(tr.composers[0]!.moments[1]!.cards[1]!.status, "L");
  assert.equal(tr.myths[0]!.free, true);
  assert.equal(tr.myths[0]!.cards[1]!.label, "Efsane");
  assert.equal(builds.de.composers[0]!.name, "Ludwig van Beethoven");  // falls back to the English name
});

test("the Serüven builder rejects broken files", () => {
  const { problems } = fixture({
    "mozart.yaml": `
composer: mozart
moments:
  - id: mozart-b
    letter: A
    year: 1770
    title: { en: Only English }
    hook_image: mozart-Z
    cards:
      - kind: story
        text: { en: X, tr: X, de: X }
      - kind: listen
        piece: no-such-piece
        text: { en: L, tr: L, de: L }
`,
  });
  const text = problems.join("\n");
  assert.match(text, /composer "mozart" is not in composers.yaml/);
  assert.match(text, /exactly one moment must be free/);
  assert.match(text, /id must be "mozart-a"/);
  assert.match(text, /title.tr missing/);
  assert.match(text, /hook image "mozart-Z" is missing/);
  assert.match(text, /kind "story"/);
  assert.match(text, /piece "no-such-piece" has no guide/);
  assert.match(text, /last card must be sources/);
});

test("Commons file pages download through Special:FilePath; scans as JPEG renderings", () => {
  assert.equal(downloadUrl("https://commons.wikimedia.org/wiki/File:A_b.jpg"), "https://commons.wikimedia.org/wiki/Special:FilePath/A_b.jpg");
  assert.equal(downloadUrl("https://commons.wikimedia.org/wiki/File:Neue_Bahnen.pdf"), "https://commons.wikimedia.org/wiki/Special:FilePath/Neue_Bahnen.pdf?width=3000");
  assert.equal(downloadUrl("https://commons.wikimedia.org/wiki/File:Scan.tif"), "https://commons.wikimedia.org/wiki/Special:FilePath/Scan.tif?width=3000");
});

test("the featured moment is the same all ISO week and changes the next", () => {
  const { builds } = fixture();
  assert.equal(isoWeekIndex("2026-12-14"), isoWeekIndex("2026-12-20"));  // Monday … Sunday
  assert.notEqual(isoWeekIndex("2026-12-20"), isoWeekIndex("2026-12-21"));
  const week = ["2026-12-14", "2026-12-16", "2026-12-20"].map((d) => featuredMoment(builds.en, d));
  assert.ok(week.every((id) => id === week[0]));
  assert.notEqual(featuredMoment(builds.en, "2026-12-14"), featuredMoment(builds.en, "2026-12-21"));  // two free items (beethoven-e, myth-d) alternate
});

test("GET /seruven and /seruven/:id: listen piece null until published", async () => {
  const { builds } = fixture();
  const r = seruvenRoutes({
    data: builds,
    schedule: async (until) => [{ day: "2026-12-01", pieceId: "published-piece" }, { day: "2027-03-01", pieceId: "unpublished-piece" }].filter((d) => d.day <= until),
    now: () => "2026-12-20",
  });
  const list = await (await r.request("/seruven?locale=tr&date=2026-12-20")).json() as {
    composers: { id: string; name: string; moments: { id: string; free: boolean; title: string; cardCount: number }[] }[]; myths: { id: string; free: boolean }[]; featured: string;
  };
  assert.deepEqual(list.composers[0]!.moments.map((m) => [m.id, m.free]), [["beethoven-e", true], ["beethoven-a", false]]);
  assert.equal(list.composers[0]!.moments[0]!.title, "Bonn’dan Haydn’a");
  assert.deepEqual(list.myths.map((m) => [m.id, m.free]), [["myth-d", true]]);
  const pieces = list.composers[0]!.moments.map((m) => (m as unknown as { piece: string | null }).piece);
  assert.deepEqual(pieces, ["published-piece", null]);  // beethoven-a's piece is not published yet
  assert.equal((list.myths[0] as unknown as { composer: string }).composer, "beethoven");
  assert.ok(["beethoven-e", "myth-d"].includes(list.featured));  // free items only, never premium beethoven-a

  const listen = async (id: string) => ((await (await r.request(`/seruven/${id}?date=2026-12-20`)).json()) as { cards: { kind: string; piece?: string | null }[] })
    .cards.find((c) => c.kind === "listen")!.piece;
  assert.equal(await listen("beethoven-e"), "published-piece");
  assert.equal(await listen("beethoven-a"), null);
  // A date ahead of the server's tomorrow is clamped: the piece stays hidden until its day comes.
  const early = await (await r.request("/seruven/beethoven-a?date=2027-03-02")).json() as { cards: { kind: string; piece?: string | null }[] };
  assert.equal(early.cards.find((c) => c.kind === "listen")!.piece, null);
  const onTime = seruvenRoutes({ data: builds, schedule: async (until) => [{ day: "2027-03-01", pieceId: "unpublished-piece" }].filter((d) => d.day <= until), now: () => "2027-03-01" });
  const later = await (await onTime.request("/seruven/beethoven-a?date=2027-03-02")).json() as { cards: { kind: string; piece?: string | null }[] };
  assert.equal(later.cards.find((c) => c.kind === "listen")!.piece, "unpublished-piece");

  const myth = await (await r.request("/seruven/myth-d?locale=de")).json() as { myth: boolean; composerName: string; cards: { kind: string; verdict?: string; label?: string }[] };
  assert.equal(myth.myth, true);
  assert.deepEqual(myth.cards[1], { kind: "verdict", text: "Warum", verdict: "myth", label: "Mythos" });
  assert.equal((await r.request("/seruven/nope")).status, 404);
});

// --- the real content -----------------------------------------------------------------------------
const seruvenDir = join(contentRoot, "seruven");
const real = existsSync(seruvenDir) ? (() => {
  const manifestPath = join(repo, "backend/public/images/manifest.json");
  const manifest = existsSync(manifestPath) ? JSON.parse(readFileSync(manifestPath, "utf8")) as { images: Record<string, unknown> } : { images: {} };
  const refs = quizReferences(contentRoot);
  return buildSeruven({
    dir: seruvenDir, repoRoot: repo, pieceIds: refs.pieceIds, paintings: refs.paintings,
    composers: parseYaml(readFileSync(join(contentRoot, "composers.yaml"), "utf8")),
    manifestKeys: new Set(Object.keys(manifest.images)),
  });
})() : null;
const skip = real ? false : "content/seruven not present";

test("content/seruven builds without schema problems", { skip }, () => {
  assert.deepEqual(real!.problems.filter((p) => !/hook image .* is missing/.test(p)), []);
  assert.ok(real!.builds.en.composers.length > 0);
  assert.ok(real!.builds.en.myths.every((m) => m.free));
  // Every myth names its composer, except Paganini's (not in composers.yaml).
  assert.deepEqual(real!.builds.en.myths.filter((m) => !m.composer).map((m) => m.id), ["myth-p"]);
});

test("every Serüven hook illustration is optimized (no missing images)", { skip }, () => {
  const all = [...real!.builds.en.composers.flatMap((c) => c.moments), ...real!.builds.en.myths];
  const missing = all.filter((m) => !m.hookImage || !manifestImage(hookImageKey(m.hookImage))).map((m) => m.hookImage ?? m.id);
  assert.deepEqual(missing, [], `${missing.length} of ${all.length} hooks have no optimized image (generate them, then npm run images -- --only seruven)`);
});

test("place lines in capitals: Turkish İ only on Turkish words", () => {
  const foreign = foreignNames([
    { id: "beethoven", names: { en: { name: "Ludwig van Beethoven", short: "Beethoven" } } },
    { id: "erkin", names: { tr: { name: "Ulvi Cemal Erkin", short: "Erkin" } } },
  ]);
  const en = { place: "Heiligenstadt, near Vienna · 6 October 1802", title: "The Heiligenstadt Testament" };
  assert.equal(placeCaps("Heiligenstadt, Viyana yakınları · 6 Ekim 1802", "tr", en, foreign), "HEILIGENSTADT, VİYANA YAKINLARI · 6 EKİM 1802");
  assert.equal(placeCaps("Heiligenstadt’ta bir gece", "tr", en, foreign), "HEILIGENSTADT’TA BİR GECE");
  assert.equal(placeCaps("Beethoven'ın evi, Viyana", "tr", {}, foreign), "BEETHOVEN'IN EVİ, VİYANA");
  assert.equal(placeCaps("Erkin’in Ankara’daki evi", "tr", {}, foreign), "ERKİN’İN ANKARA’DAKİ EVİ");
  assert.equal(placeCaps("Heiligenstadt bei Wien", "de", en, foreign), "HEILIGENSTADT BEI WIEN");
  assert.equal(placeCaps("Heiligenstadt, near Vienna", "en", en, foreign), "HEILIGENSTADT, NEAR VIENNA");
});
