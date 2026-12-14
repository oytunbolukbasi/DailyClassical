import assert from "node:assert/strict";
import { existsSync } from "node:fs";
import { dirname, join } from "node:path";
import { test } from "node:test";
import { fileURLToPath } from "node:url";
import { clientDay, isDay, SCHEDULE_START, shiftDay } from "../src/lib/client-day.js";
import { loadSchedule } from "../src/content/schedule.js";

const TODAY = "2026-12-20";

test("client days are clamped to the schedule's first day … server today + 1", () => {
  assert.equal(clientDay("2026-12-20", TODAY), "2026-12-20");
  assert.equal(clientDay("2026-12-19", TODAY), "2026-12-19");  // behind UTC
  assert.equal(clientDay("2026-12-21", TODAY), "2026-12-21");  // UTC+14
  assert.equal(clientDay("2026-12-22", TODAY), "2026-12-21");  // no further ahead
  assert.equal(clientDay("2099-01-01", TODAY), "2026-12-21");
  assert.equal(clientDay(SCHEDULE_START, TODAY), SCHEDULE_START);  // past days page back to the start
  assert.equal(clientDay("2026-11-20", TODAY), "2026-11-20");
  assert.equal(clientDay("2026-10-08", TODAY), SCHEDULE_START);  // nothing before it
  assert.equal(clientDay("1900-01-01", TODAY), SCHEDULE_START);
});

test("a missing or malformed day is the server's today", () => {
  for (const v of [undefined, "", "today", "2026-12-20T00:00", "20261220", "2026-02-31", "2026-13-01"]) {
    assert.equal(clientDay(v, TODAY), TODAY, String(v));
  }
});

test("a narrower window can be asked for (the widget: today ± 1)", () => {
  assert.equal(clientDay("2026-12-01", TODAY, shiftDay(TODAY, -1)), "2026-12-19");
  assert.equal(clientDay("2026-12-21", TODAY, shiftDay(TODAY, -1)), "2026-12-21");
});

test("a server clock before the schedule never yields a day after today + 1", () => {
  assert.equal(clientDay("2026-10-01", "2026-10-01"), "2026-10-01");
});

test("the number of distinct days a client can name is bounded", () => {
  const seen = new Set<string>();
  for (let t = Date.UTC(2020, 0, 1); t < Date.UTC(2030, 0, 1); t += 86_400_000) {
    seen.add(clientDay(new Date(t).toISOString().slice(0, 10), TODAY));
  }
  // SCHEDULE_START … today + 1, nothing else.
  const span = (Date.parse(`${shiftDay(TODAY, 1)}T00:00:00Z`) - Date.parse(`${SCHEDULE_START}T00:00:00Z`)) / 86_400_000 + 1;
  assert.equal(seen.size, span);
});

test("isDay and shiftDay", () => {
  assert.ok(isDay("2026-12-31"));
  assert.ok(!isDay("2026-02-29"));
  assert.ok(isDay("2028-02-29"));
  assert.equal(shiftDay("2026-12-31", 1), "2027-01-01");
  assert.equal(shiftDay("2027-01-01", -1), "2026-12-31");
});

const yaml = join(dirname(fileURLToPath(import.meta.url)), "../../content/schedule.yaml");
test("SCHEDULE_START is content/schedule.yaml's start", { skip: existsSync(yaml) ? false : "content/schedule.yaml not present" }, () => {
  assert.equal(loadSchedule(yaml).start, SCHEDULE_START);
});
