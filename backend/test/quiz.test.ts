import assert from "node:assert/strict";
import { existsSync } from "node:fs";
import { dirname, join } from "node:path";
import { test } from "node:test";
import { fileURLToPath } from "node:url";

process.env.JWT_SECRET ??= "test-secret-test-secret-test-secret-123";
process.env.DATABASE_URL ??= "postgres://user:pass@localhost:5432/none";
const { buildQuiz, quizReferences, quizSourceDir } = await import("../src/content/quiz-build.js");
const { addDays, composeDay, firstPublished, generalSequence, NO_REPEAT_DAYS, quickPicks, questionsById } = await import("../src/content/quiz.js");
const { manifestImage } = await import("../src/content/repository.js");
const { expandSchedule } = await import("../src/content/schedule.js");
const { quizRoutes } = await import("../src/routes/quiz.js");

const contentRoot = join(dirname(fileURLToPath(import.meta.url)), "../../content");
const source = quizSourceDir(contentRoot);
const skip = source ? false : "content/quiz not present";
// Built once from the yaml (CI runs the tests before content:build).
const built = source ? buildQuiz({ dir: source.dir, ...quizReferences(contentRoot) }) : null;

const LAUNCH = "2026-12-01";
/** A schedule like content/schedule.yaml: every per-piece pool in turn from 1 Nov. */
const schedule = () => expandSchedule({ start: "2026-11-01", days: 200, order: Object.keys(built!.builds.en.pieces).sort() });
const published = () => firstPublished(schedule());
const pieceFor = (day: string) => schedule().find((d) => d.day === day)?.pieceId ?? null;

test("the quiz yaml builds without problems, the same ids in every locale", { skip }, () => {
  assert.deepEqual(built!.problems, []);
  const ids = (l: "en" | "tr" | "de") => [...questionsById(built!.builds[l]).keys()].sort();
  assert.ok(ids("en").length > 1000);
  assert.deepEqual(ids("tr"), ids("en"));
  assert.deepEqual(ids("de"), ids("en"));
  const tr = questionsById(built!.builds.tr).get("portraits-q1")!;
  assert.equal(tr.prompt, "Besteciyi bul.");
});

test("every portrait and painting the quiz shows has an optimized image", { skip }, () => {
  const missing = [...questionsById(built!.builds.en).values()]
    .filter((q) => q.image && !manifestImage(q.image.key, q.image.source))
    .map((q) => `${q.id} → ${q.image!.key}`);
  assert.deepEqual(missing, []);
});

test("a day's quiz is deterministic: 2 from the day's piece, 3 general with capped formats", { skip }, () => {
  const index = built!.builds.en;
  const pub = published();
  const day = "2026-12-20";
  const a = composeDay(index, LAUNCH, day, pieceFor(day), generalSequence(index.general, LAUNCH, day, pub), pub);
  // Composing later days first must not change an earlier day.
  const b = composeDay(index, LAUNCH, day, pieceFor(day), generalSequence(index.general, LAUNCH, "2027-02-10", pub), pub);
  assert.deepEqual(a, b);
  assert.equal(a.number, 20);
  assert.equal(a.ids.length, 5);
  assert.equal(new Set(a.ids).size, 5);
  const byId = questionsById(index);
  const qs = a.ids.map((id) => byId.get(id)!);
  assert.ok(qs.slice(0, 2).every((q) => q.piece === pieceFor(day) && q.difficulty !== "hard"));
  assert.ok(qs.slice(2).every((q) => q.piece === null));
  assert.ok(qs.filter((q) => q.format === "portrait").length <= 1);
  assert.ok(qs.filter((q) => q.format === "timeline").length <= 1);
  const other = composeDay(index, LAUNCH, "2026-12-21", pieceFor("2026-12-21"), generalSequence(index.general, LAUNCH, "2026-12-21", pub), pub);
  assert.notDeepEqual(other.ids, a.ids);
});

test("general questions do not repeat within 60 days", { skip }, () => {
  const index = built!.builds.en;
  const seq = generalSequence(index.general, LAUNCH, addDays(LAUNCH, 119), published());
  const lastSeen = new Map<string, number>();
  [...seq.values()].forEach((qs, i) => {
    assert.equal(qs.length, 3);
    for (const q of qs) {
      const last = lastSeen.get(q.id);
      assert.ok(last === undefined || i - last >= NO_REPEAT_DAYS, `${q.id} repeated after ${i - last!} days`);
      lastSeen.set(q.id, i);
    }
  });
});

test("painting questions wait until their piece is published", { skip }, () => {
  const index = built!.builds.en;
  const pub = published();
  const seq = generalSequence(index.general, LAUNCH, addDays(LAUNCH, 90), pub);
  for (const [day, qs] of seq) {
    for (const q of qs.filter((x) => x.format === "painting")) {
      const piece = q.options[q.answer as number]!.piece!;
      assert.ok((pub.get(piece) ?? "9999") <= day, `${q.id} on ${day} before ${piece} is published`);
    }
  }
  const quick = quickPicks(index, 20, "2026-12-01", pub, Math.random);
  assert.equal(quick.length, 20);
});

function routes() {
  return quizRoutes({
    launchDate: LAUNCH,
    data: built!.builds,
    pieceForDay: async (d) => pieceFor(d),
    schedule: async (until) => schedule().filter((d) => d.day <= until),
    now: () => "2026-12-20",
  });
}

test("GET /quiz/today, /quiz/day/:date and /quiz/quick", { skip }, async () => {
  const r = routes();
  const res = await r.request("/quiz/today?date=2026-12-20&locale=tr");
  assert.equal(res.status, 200);
  assert.match(res.headers.get("cache-control") ?? "", /public/);
  const body = await res.json() as { number: number; date: string; questions: { id: string; format: string; prompt: string; options: unknown[]; answer: unknown; links: string[]; image: string | null }[] };
  assert.equal(body.number, 20);
  assert.equal(body.date, "2026-12-20");
  assert.equal(body.questions.length, 5);
  for (const q of body.questions) {
    assert.ok(q.prompt.length > 0);
    if (q.format !== "myth") assert.equal(q.options.length, 4);
    if (q.format === "portrait" || q.format === "painting") assert.match(q.image ?? "", /^https:/);
  }
  const en = await (await r.request("/quiz/today?date=2026-12-20&locale=en")).json() as typeof body;
  assert.deepEqual(en.questions.map((q) => q.id), body.questions.map((q) => q.id));

  const past = await (await r.request("/quiz/day/2026-12-20?today=2026-12-21")).json() as typeof body;
  assert.deepEqual(past.questions.map((q) => q.id), en.questions.map((q) => q.id));

  assert.equal((await r.request("/quiz/today?date=2026-11-30")).status, 404);  // before launch
  assert.equal((await r.request("/quiz/day/2026-12-25")).status, 404);  // the future

  assert.equal((await r.request("/quiz/archive?date=2026-12-03")).status, 404);  // dropped 13 Dec

  const quick = await r.request("/quiz/quick?count=7&date=2026-12-20");
  assert.equal(quick.headers.get("cache-control"), "private, no-store");
  assert.equal(((await quick.json()) as { questions: unknown[] }).questions.length, 7);
});

test("reader days are clamped: no schedule is read past the server's tomorrow", { skip }, async () => {
  const asked: string[] = [];
  const r = quizRoutes({
    launchDate: LAUNCH,
    data: built!.builds,
    pieceForDay: async (d) => pieceFor(d),
    schedule: async (until) => { asked.push(until); return schedule().filter((d) => d.day <= until); },
    now: () => "2026-12-20",
  });
  assert.equal((await r.request("/quiz/quick?count=3&date=2099-01-01")).status, 200);
  assert.equal((await r.request("/quiz/day/2026-12-19?today=2099-01-01")).status, 200);
  assert.equal((await r.request("/quiz/today?date=2099-01-01")).status, 404);  // as before: not a quiz day yet
  assert.ok(asked.length > 0);
  for (const until of asked) assert.ok(until <= "2026-12-21", until);
});

test("links name only published pieces", { skip }, async () => {
  const r = routes();
  const body = await (await r.request("/quiz/today?date=2026-12-20")).json() as { questions: { links: string[] }[] };
  const pub = published();
  for (const q of body.questions) for (const l of q.links) assert.ok((pub.get(l) ?? "9999") <= "2026-12-20", l);
});

test("the API's quiz data is the built content (backend/data)", { skip: skip || !existsSync(join(contentRoot, "../backend/data/quiz-en.json")) ? "no backend/data" : false }, async () => {
  const { loadQuizData } = await import("../src/content/quiz.js");
  const data = loadQuizData();
  assert.deepEqual([...questionsById(data.en!).keys()].sort(), [...questionsById(built!.builds.en).keys()].sort());
});
