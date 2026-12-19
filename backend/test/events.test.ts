import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import { test } from "node:test";

process.env.JWT_SECRET ??= "test-secret-test-secret-test-secret-123";
process.env.DATABASE_URL ??= "postgres://user:pass@localhost:5432/none";
const { aggregateEvents, PAYWALL_SOURCES } = await import("../src/routes/events.js");

const NOW = Date.parse("2026-12-20T12:00:00Z");
const known = { pieces: new Set(["beethoven-symphony-9"]), stories: new Set(["beethoven-e", "myth-d"]) };
type E = Parameters<typeof aggregateEvents>[0][number];
const e = (x: Partial<E> & { type: E["type"] }): E => ({ day: "2026-12-20", ...x });

test("quiz events: starts and completions per kind and number, best score of the day", () => {
  const { quizzes, days } = aggregateEvents([
    e({ type: "quiz_start", quizKind: "daily", quizNumber: 20 }),
    e({ type: "quiz_complete", quizKind: "daily", quizNumber: 20, score: 3 }),
    e({ type: "quiz_start", quizKind: "daily", quizNumber: 20 }),
    e({ type: "quiz_complete", quizKind: "daily", quizNumber: 20, score: 5 }),
    e({ type: "quiz_start", quizKind: "archive", quizNumber: 7 }),
    e({ type: "quiz_complete", quizKind: "quick", quizNumber: 99, score: 8 }),  // quick: number ignored
    e({ type: "quiz_start", quizKind: "daily" }),  // daily without its number: dropped
    e({ type: "quiz_start", quizNumber: 20 }),  // no kind: dropped
  ], known, NOW);
  assert.deepEqual([...days], ["2026-12-20"]);
  assert.deepEqual([...quizzes.values()], [
    { day: "2026-12-20", kind: "daily", quizNumber: 20, starts: 2, completes: 2, bestScore: 5 },
    { day: "2026-12-20", kind: "archive", quizNumber: 7, starts: 1, completes: 0, bestScore: null },
    { day: "2026-12-20", kind: "quick", quizNumber: 0, starts: 0, completes: 1, bestScore: 8 },
  ]);
});

test("story events: known moment and myth ids only", () => {
  const { stories, activity } = aggregateEvents([
    e({ type: "story_open", storyId: "beethoven-e" }),
    e({ type: "story_open", storyId: "beethoven-e" }),
    e({ type: "story_complete", storyId: "beethoven-e" }),
    e({ type: "story_complete", storyId: "myth-d", day: "2026-12-19" }),
    e({ type: "story_open", storyId: "made-up" }),
    e({ type: "story_open" }),
    e({ type: "piece_open", pieceId: "beethoven-symphony-9" }),
    e({ type: "story_open", storyId: "myth-d", day: "2026-11-01" }),  // implausible day
  ], known, NOW);
  assert.deepEqual([...stories.values()], [
    { storyId: "beethoven-e", day: "2026-12-20", opens: 2, completes: 1 },
    { storyId: "myth-d", day: "2026-12-19", opens: 0, completes: 1 },
  ]);
  assert.equal(activity.get("beethoven-symphony-9|2026-12-20")?.opens, 1);
});

test("paywall opens: counted per place and day; an unknown place is kept as other", () => {
  const { paywalls, activity } = aggregateEvents([
    e({ type: "paywall_open", source: "library" }),
    e({ type: "paywall_open", source: "library" }),
    e({ type: "paywall_open", source: "link", day: "2026-12-19" }),
    e({ type: "paywall_open", source: "somewhere-new" }),
    e({ type: "paywall_open" }),
  ], known, NOW);
  assert.deepEqual([...paywalls.values()], [
    { day: "2026-12-20", source: "library", opens: 2 },
    { day: "2026-12-19", source: "link", opens: 1 },
    { day: "2026-12-20", source: "other", opens: 2 },
  ]);
  assert.equal(activity.size, 0);
});

test("the paywall places are the app's own list", () => {
  const swift = readFileSync(new URL("../../ios/DailyClassical/Features/Paywall/PaywallScreen.swift", import.meta.url), "utf8");
  const block = /enum PaywallSource[^{]*\{([\s\S]*?)\n\}/.exec(swift)?.[1];
  if (!block) return;  // iOS 1.8 is on its own branch until it is merged
  const cases = [...block.matchAll(/^\s*case ([a-z, ]+)$/gm)].flatMap((m) => m[1]!.split(",").map((x) => x.trim()));
  assert.deepEqual([...cases].sort(), [...PAYWALL_SOURCES].sort());
});
