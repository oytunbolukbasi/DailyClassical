import assert from "node:assert/strict";
import { test } from "node:test";

process.env.JWT_SECRET ??= "test-secret-test-secret-test-secret-123";
process.env.DATABASE_URL ??= "postgres://user:pass@localhost:5432/none";
const { pickCard, readSegment, segmentLabel, segmentOf } = await import("../src/lib/segments.js");

const NOW = new Date("2026-12-20T12:00:00Z");
const daysAgo = (n: number) => new Date(NOW.getTime() - n * 86_400_000);
const cards = [{ id: "new" }, { id: "older" }, { id: "oldest" }];

test("one new card a week: the newest first, the next one a week later", () => {
  assert.deepEqual(pickCard(cards, new Map(), NOW), { cards: [{ id: "new" }], fresh: { id: "new" } });
  assert.deepEqual(pickCard(cards, new Map([["new", daysAgo(8)]]), NOW), { cards: [{ id: "older" }], fresh: { id: "older" } });
  assert.deepEqual(pickCard(cards, new Map([["new", daysAgo(20)], ["older", daysAgo(13)], ["oldest", daysAgo(8)]]), NOW), { cards: [], fresh: null });
});

test("within the week only the card already given comes back, until the app has shown it", () => {
  assert.deepEqual(pickCard(cards, new Map([["older", daysAgo(2)]]), NOW), { cards: [{ id: "older" }], fresh: null });
  // Switched off or ended meanwhile: the week still counts.
  assert.deepEqual(pickCard(cards, new Map([["gone", daysAgo(6)]]), NOW), { cards: [], fresh: null });
});

test("form: defaults, limits and which filter goes with which channel", () => {
  assert.equal(readSegment({}, "push"), null);
  assert.deepEqual(readSegment({ segment: "inactive" }, "push"), { kind: "inactive", days: 7, min: null });
  assert.deepEqual(readSegment({ segment: "reader", segment_days: "30", segment_min: "8" }, "card"), { kind: "reader", days: 30, min: 8 });
  assert.deepEqual(readSegment({ segment: "new", segment_min: "8" }, "card"), { kind: "new", days: 7, min: null });
  for (const bad of [{ segment: "new", segment_days: "0" }, { segment: "new", segment_days: "1.5" }, { segment: "new", segment_days: "9999" },
    { segment: "reader", segment_min: "-1" }, { segment: "nope" }, { segment: "toString" }]) {
    assert.equal(typeof readSegment(bad, "card"), "string", JSON.stringify(bad));
  }
  assert.equal(typeof readSegment({ segment: "inactive" }, "card"), "string");
  assert.equal(typeof readSegment({ segment: "no_push" }, "push"), "string");
});

test("stored columns and labels", () => {
  assert.equal(segmentOf({ segment: null, segment_days: null, segment_min: null }), null);
  assert.equal(segmentLabel(segmentOf({ segment: "reader", segment_days: 14, segment_min: 5 })!), "Son 14 günde en az 5 eser açanlar");
  assert.equal(segmentLabel(segmentOf({ segment: "inactive", segment_days: 7, segment_min: null })!), "7 gündür açmayanlar");
});
