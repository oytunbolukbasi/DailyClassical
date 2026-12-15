import assert from "node:assert/strict";
import { test } from "node:test";

process.env.ADMIN_EMAILS ??= "admin@example.com";
process.env.JWT_SECRET ??= "test-secret-test-secret-test-secret-123";
process.env.DATABASE_URL ??= "postgres://user:pass@localhost:5432/none";
const { admin, dauRangeOf, weekly } = await import("../src/routes/admin.js");

const range = (q: Record<string, string>) => dauRangeOf((k) => q[k]);

test("chart range: presets, a month by default", () => {
  assert.deepEqual(range({}), { preset: "1m" });
  assert.deepEqual(range({ r: "all" }), { preset: "all" });
  assert.deepEqual(range({ r: "toString" }), { preset: "1m" });
});

test("chart range: two chosen days, in either order; bad dates fall back", () => {
  assert.deepEqual(range({ from: "2026-12-01", to: "2026-12-10" }), { from: "2026-12-01", to: "2026-12-10" });
  assert.deepEqual(range({ from: "2026-12-10", to: "2026-12-01" }), { from: "2026-12-01", to: "2026-12-10" });
  assert.deepEqual(range({ from: "2026-02-31", to: "2026-12-01" }), { preset: "1m" });
  assert.deepEqual(range({ from: "x'; drop", to: "2026-12-01", r: "3m" }), { preset: "3m" });
});

test("weekly averages count back from the last day", () => {
  const days = Array.from({ length: 9 }, (_, i) => ({ day: `2026-12-0${i + 1}`, n: i + 1 }));
  assert.deepEqual(weekly(days), [{ day: "2026-12-01", n: 2 }, { day: "2026-12-03", n: 6 }]);
});

test("the chart needs a session", async () => {
  assert.equal((await admin.request("/admin/dau?r=all")).status, 401);
});
