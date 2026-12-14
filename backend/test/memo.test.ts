import assert from "node:assert/strict";
import { test } from "node:test";
import { clearMemo, MAX_ENTRIES, memo, memoSize } from "../src/lib/memo.js";

test("memo shares one load per key until it expires, and never caches failures", async () => {
  clearMemo();
  let calls = 0;
  const load = async () => ++calls;
  assert.equal(await memo("a", 1000, load), 1);
  assert.equal(await memo("a", 1000, load), 1);
  assert.equal(calls, 1);
  assert.equal(await memo("b", -1, load), 2);  // already expired: the next call loads again
  assert.equal(await memo("b", 1000, load), 3);
  await assert.rejects(memo("c", 1000, async () => { throw new Error("db down"); }));
  assert.equal(await memo("c", 1000, async () => "ok"), "ok");
});

test("memo keeps at most MAX_ENTRIES, dropping the least recently used", async () => {
  clearMemo();
  let calls = 0;
  const load = async () => ++calls;
  await memo("first", 60_000, load);
  await memo("kept", 60_000, load);
  for (let i = 0; i < MAX_ENTRIES - 2; i++) await memo(`day:${i}`, 60_000, load);
  assert.equal(memoSize(), MAX_ENTRIES);
  await memo("kept", 60_000, load);  // a hit: now the most recently used
  await memo("one-more", 60_000, load);
  assert.equal(memoSize(), MAX_ENTRIES);
  const before = calls;
  await memo("kept", 60_000, load);
  assert.equal(calls, before);  // still cached
  await memo("first", 60_000, load);
  assert.equal(calls, before + 1);  // evicted, loaded again
  clearMemo();
});
