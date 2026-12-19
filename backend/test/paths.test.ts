import assert from "node:assert/strict";
import { existsSync, readFileSync } from "node:fs";
import { dirname, join } from "node:path";
import { test } from "node:test";
import { fileURLToPath } from "node:url";
import { raw } from "hono/html";

process.env.JWT_SECRET ??= "test-secret-test-secret-test-secret-123";
process.env.DATABASE_URL ??= "postgres://user:pass@localhost:5432/none";
const { buildFrom } = await import("../src/content/paths-build.js");
const { pathsData, pathSteps } = await import("../src/content/paths.js");
const { aggregateEvents } = await import("../src/routes/events.js");
const { acceptedSteps } = await import("../src/routes/paths.js");
const { app } = await import("../src/app.js");
const repo = join(dirname(fileURLToPath(import.meta.url)), "../..");

const l = (t: string) => ({ en: `${t} en`, tr: `${t} tr`, de: `${t} de` });
const piece = (id: string) => ({
  meta: { id },
  document: { movements: [{ index: 1, numeral: "I", tempo: "Allegro", title: null, durationSec: 300 }, { index: 2, numeral: "II", tempo: null, title: "Air", durationSec: 1200 }] },
}) as never;
const step = (over = {}) => ({ piece: "a", movement: "I", spotify: "https://open.spotify.com/track/abc1", title: l("T"), teaser: l("Z"), bridge: l("B"), ...over });
const path = (over = {}) => ({ id: "p", order: 1, free: false, cover: "a", name: l("N"), hook: l("H"), intro: l("I"), closing: l("C"), steps: [step(), step(), step()], ...over });
const run = (...raws: unknown[]) => {
  const problems: string[] = [], warnings: string[] = [];
  const builds = buildFrom(raws.map((r, i) => ({ file: `${i}.yaml`, raw: r })), { en: [piece("a")], tr: [piece("a")], de: [piece("a")] }, problems, warnings);
  return { builds, problems, warnings };
};

test("builder: movement data from the piece, order by `order`, text per language", () => {
  const { builds, problems, warnings } = run(path({ id: "z", order: 2 }), path({ steps: [step(), step({ movement: "II" }), step({ title: l("Allegro") })] }));
  assert.deepEqual(problems, []);
  assert.deepEqual(builds.de.paths.map((p) => p.id), ["p", "z"]);
  const s = builds.de.paths[0]!.steps;
  assert.deepEqual([s[0]!.title, s[0]!.tempo, s[0]!.durationSec, s[1]!.movement, s[1]!.tempo], ["T de", "Allegro", 300, 2, "Air"]);
  assert.equal(warnings.length, 1);  // 20 minutes
});

test("builder: says what is wrong", () => {
  const { problems } = run(path({ cover: "other", steps: [step({ piece: "x" }), step({ movement: "IX" }), step({ spotify: "https://open.spotify.com/album/1", bridge: { en: "only" } })] }));
  for (const expected of [/cover other/, /unknown piece x/, /no movement IX/, /track link/, /bridge \[tr\] is missing/]) assert.ok(problems.some((p) => expected.test(p)), String(expected));
});

test("the committed files: eight paths in three languages, the same steps; the first is free", () => {
  const data = pathsData();
  const shape = (b: (typeof data)["en"]) => b!.paths.map((p) => [p.id, p.free, p.steps.map((s) => [s.pieceId, s.movement, s.spotifyUrl])]);
  assert.equal(data.en!.paths.length, 8);
  assert.deepEqual(shape(data.tr), shape(data.en));
  assert.deepEqual(shape(data.de), shape(data.en));
  assert.deepEqual(data.en!.paths.filter((p) => p.free).map((p) => p.id), ["ilk"]);
  assert.equal(data.en!.paths[0]!.id, "ilk");
});

test("the app's bundled copy is the server's", () => {
  for (const locale of ["en", "tr", "de"]) {
    const bundled = join(repo, `ios/DailyClassical/Resources/FeatureFixtures/${locale}/paths.json`);
    if (!existsSync(bundled)) continue;  // Railway deploys backend/ only
    assert.deepEqual(JSON.parse(readFileSync(bundled, "utf8")), pathsData()[locale as "en"]);
  }
});

test("GET /v1/paths answers in the reader's language", async () => {
  const r = await app.request("/v1/paths", { headers: { "Accept-Language": "de" } });
  assert.equal(r.status, 200);
  assert.match(r.headers.get("cache-control")!, /public/);
  const body = await r.json() as { locale: string; paths: { name: string }[] };
  assert.equal(body.locale, "de");
  assert.equal(body.paths[0]!.name, "Die erste Woche: Klassik in 7 Schritten");
  assert.equal((await app.request("/v1/path-progress")).status, 401);
});

test("progress: unknown steps and days that can't be are dropped, the earliest day stays", () => {
  const known = new Map([["ilk", 7]]);
  assert.deepEqual(acceptedSteps([
    { pathId: "ilk", step: 1, day: "2026-12-20" }, { pathId: "ilk", step: 1, day: "2026-12-19" },
    { pathId: "ilk", step: 8, day: "2026-12-19" }, { pathId: "nope", step: 1, day: "2026-12-19" },
    { pathId: "ilk", step: 2, day: "2026-02-31" }, { pathId: "ilk", step: 3, day: "2027-01-05" }, { pathId: "ilk", step: 4, day: "2026-12-21" },
  ], known, "2026-12-20"), [{ pathId: "ilk", step: 1, day: "2026-12-19" }, { pathId: "ilk", step: 4, day: "2026-12-21" }]);
});

test("path events: the path on step 0, its steps from 1; unknown ones dropped", () => {
  const day = "2026-12-20", known = { pieces: new Set<string>(), stories: new Set<string>(), paths: new Map([["ilk", 7]]) };
  const { paths } = aggregateEvents([
    { type: "path_open", day, pathId: "ilk" }, { type: "path_open", day, pathId: "ilk" }, { type: "path_complete", day, pathId: "ilk" },
    { type: "path_step_open", day, pathId: "ilk", step: 2 }, { type: "path_step_done", day, pathId: "ilk", step: 2 },
    { type: "path_step_done", day, pathId: "ilk", step: 8 }, { type: "path_step_open", day, pathId: "ilk" }, { type: "path_open", day, pathId: "nope" },
  ], known, Date.parse(`${day}T12:00:00Z`));
  assert.deepEqual([...paths.values()], [
    { pathId: "ilk", step: 0, day, opens: 2, completes: 1 }, { pathId: "ilk", step: 2, day, opens: 1, completes: 1 },
  ]);
  assert.equal(pathSteps().get("ilk"), 7);
});

test("panel: rate per path and where people stop", async () => {
  const { pathSides } = await import("../src/routes/admin-paths.js");
  const helpers = {
    fmt: new Intl.NumberFormat("tr-TR"), dayLabel: (d: string) => d, num: (n: number) => raw(`<td>${n}</td>`),
    tile: (label: string, value: number, note?: string) => raw(`<tile>${label}=${value}|${note ?? ""}</tile>`),
    chart: (_s: unknown, unit: string) => raw(`<chart>${unit}</chart>`),
  };
  const kpi = { openers_30d: 10, starters_30d: 5, finishers_30d: 1, steps_today: 2, steps_7d: 9, steps_30d: 20, listeners_30d: 4, paywall_30d: 3 };
  const render = async (s: { rows: unknown[] }[]) => (await Promise.all(s.flatMap((x) => x.rows.map(async (r) => String(await r))))).join("\n");
  const out = await render(pathSides({
    kpi, daily: [{ day: "2026-12-20", n: 2 }], paths: [{ path_id: "ilk", openers: 8, starters: 4, finishers: 1 }],
    stops: [{ path_id: "ilk", last_step: 3, people: 2 }, { path_id: "ilk", last_step: 0, people: 1 }, { path_id: "film", last_step: 0, people: 1 }],
  }, helpers));
  assert.match(out, /Başlayan=5\|%50/);
  assert.match(out, /İlk hafta<\/div>/);
  assert.match(out, /<td class="n">%25<\/td><td class="m">3\. adımdan sonra · 2 kişi/);
  assert.match(out, /1\. adımı bitirmeden · 1 kişi/);
  assert.match(out, /<chart>dinlenen adım/);
  assert.match(await render(pathSides({ kpi, daily: [], paths: [], stops: [] }, helpers)), /Henüz açılan yol yok/);
});
