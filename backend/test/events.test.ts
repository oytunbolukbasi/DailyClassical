import assert from "node:assert/strict";
import { test } from "node:test";

process.env.JWT_SECRET ??= "test-secret-test-secret-test-secret-123";
process.env.DATABASE_URL ??= "postgres://user:pass@localhost:5432/none";
const { aggregateEvents } = await import("../src/routes/events.js");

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
