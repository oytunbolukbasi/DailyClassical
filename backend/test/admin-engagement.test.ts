import assert from "node:assert/strict";
import { test } from "node:test";
import { raw } from "hono/html";

process.env.DATABASE_URL ??= "postgres://user:pass@localhost:5432/none";
process.env.JWT_SECRET ??= "test-secret-test-secret-test-secret-123";
process.env.QUIZ_LAUNCH_DATE = "2026-12-01";

const fmt = new Intl.NumberFormat("tr-TR");
const helpers = {
  fmt,
  dayLabel: (d: string) => d,
  tile: (label: string, value: number, note?: string) => raw(`<tile>${label}=${value}|${note ?? ""}</tile>`),
  chart: (_s: unknown, unit: string) => raw(`<chart>${unit}</chart>`),
  num: (n: number) => raw(`<td>${n}</td>`),
};
const zeroQuiz = { starts_today: 0, completes_today: 0, starts_7d: 0, completes_7d: 0, solvers_7d: 0, starts_30d: 0, completes_30d: 0, solvers_30d: 0, avg_score_30d: null, quick_completes_30d: 0, quick_solvers_30d: 0, archive_completes_30d: 0 };
const zeroStory = { opens_7d: 0, completes_7d: 0, readers_7d: 0, opens_30d: 0, completes_30d: 0, readers_30d: 0, finishers_30d: 0 };
/** Both sides' rows as one string, the way foldPair lays them out. */
const render = async (sides: { title: string; rows: unknown[] }[]) =>
  (await Promise.all(sides.flatMap((x) => [x.title, ...x.rows].map(async (r) => String(await r))))).join("\n");
const days = (n: number) => Array.from({ length: 30 }, (_, i) => ({ day: `2026-12-${String(i + 1).padStart(2, "0")}`, n: i === 29 ? n : 0 }));

test("quiz #1 is the launch day", async () => {
  const { quizDay } = await import("../src/routes/admin-engagement.js");
  assert.equal(quizDay(1, "2026-12-01"), "2026-12-01");
  assert.equal(quizDay(14, "2026-12-20"), "2027-01-02");
});

test("empty: no tables or charts, just the notes", async () => {
  const { engagementSides } = await import("../src/routes/admin-engagement.js");
  const out = await render(engagementSides({ quiz: zeroQuiz, story: zeroStory, quizzes: [], stories: [], storySplit: [], quizDaily: days(0), storyDaily: days(0) }, helpers));
  assert.match(out, /Henüz çözülen quiz yok/);
  assert.match(out, /Henüz okunan hikâye yok/);
  assert.doesNotMatch(out, /<chart>/);
  assert.match(out, /Ort. puan<\/div><div class="v">—/);
});

test("counts, the per-quiz table and free vs Premium story completions", async () => {
  const { engagementSides, storyInfo } = await import("../src/routes/admin-engagement.js");
  const { seruvenData } = await import("../src/content/seruven.js");
  const tr = seruvenData().tr!;
  const moments = tr.composers.flatMap((c) => c.moments);
  const free = moments.find((m) => m.free)!, premium = moments.find((m) => !m.free)!;
  assert.equal(storyInfo(free.id)?.free, true);
  assert.equal(storyInfo(premium.id)?.title, premium.title);
  assert.equal(storyInfo("no-such-story"), null);
  const stories = [
    { story_id: free.id, opens: 9, completes: 7, readers: 6 },
    { story_id: premium.id, opens: 4, completes: 3, readers: 2 },
    { story_id: "no-such-story", opens: 1, completes: 0, readers: 1 },
  ];
  const out = await render(engagementSides({
    quiz: { ...zeroQuiz, completes_today: 5, starts_today: 8, completes_30d: 40, starts_30d: 50, solvers_30d: 12, avg_score_30d: 3.456, archive_completes_30d: 4 },
    story: { ...zeroStory, completes_30d: 10, opens_30d: 14 },
    quizzes: [{ quiz_number: 13, starts: 8, completes: 5, solvers: 5, avg_score: 3.2 }],
    stories, storySplit: stories, quizDaily: days(5), storyDaily: days(2),
  }, helpers));
  assert.match(out, /Günün Quiz'i/);
  assert.match(out, /Bugün=5\|8 başlama/);
  assert.match(out, /%80 bitirme/);
  assert.match(out, /3,5<span class="m"> \/ 5/);
  assert.match(out, /<td>#13<\/td><td class="day">2026-12-13<\/td>/);
  assert.match(out, /son 30 günde 4 kez/);
  assert.match(out, /Premium=3\|7 ücretsiz/);
  assert.ok(out.includes(free.title) && out.includes(premium.title));
  assert.match(out, /no-such-story/);
  assert.equal(out.match(/<chart>/g)?.length, 2);
});
