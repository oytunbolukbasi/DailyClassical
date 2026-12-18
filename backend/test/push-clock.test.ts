import assert from "node:assert/strict";
import { test } from "node:test";
import { PushClock, RECHECK_MS } from "../src/lib/push-clock.js";

const T = Date.UTC(2026, 11, 18, 9);
const MIN = 60_000;

test("with nothing scheduled the database is asked once an hour, not every minute", async () => {
  const clock = new PushClock();
  let asked = 0;
  for (let i = 0; i < 24 * 60; i++) {
    const now = T + i * MIN;
    if (clock.due(now)) await clock.run(now, async () => { asked++; return null; });
  }
  assert.equal(asked, 24);
});

test("a scheduled campaign is looked up in the minute its time comes", async () => {
  const clock = new PushClock();
  await clock.run(T, async () => new Date(T + 10 * MIN));
  assert.equal(clock.due(T + 9 * MIN), false);
  assert.equal(clock.due(T + 10 * MIN), true);
  await clock.run(T, async () => new Date(T + 5 * RECHECK_MS));  // far away: still the hourly look
  assert.equal(clock.due(T + RECHECK_MS), true);
});

test("a campaign left over (more than five due at once) is taken by the next tick", async () => {
  const clock = new PushClock();
  await clock.run(T, async () => new Date(T - MIN));
  assert.equal(clock.due(T + MIN), true);
});

test("a campaign written in the panel wakes the next tick, also while one is looking", async () => {
  const clock = new PushClock();
  await clock.run(T, async () => null);
  assert.equal(clock.due(T + MIN), false);
  clock.wake();
  assert.equal(clock.due(T + MIN), true);
  await clock.run(T + MIN, async () => { clock.wake(); return null; });
  assert.equal(clock.due(T + 2 * MIN), true);
});

test("a failed look is tried again on the next tick", async () => {
  const clock = new PushClock();
  await assert.rejects(clock.run(T, async () => { throw new Error("db down"); }));
  assert.equal(clock.due(T + MIN), true);
});
