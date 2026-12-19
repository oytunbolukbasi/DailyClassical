import assert from "node:assert/strict";
import { readdirSync, readFileSync } from "node:fs";
import { test } from "node:test";

process.env.ADMIN_EMAILS ??= "admin@example.com";
process.env.JWT_SECRET ??= "test-secret-test-secret-test-secret-123";
process.env.DATABASE_URL ??= "postgres://user:pass@localhost:5432/none";
process.env.TIMINGS_TOKEN = "timings-token-timings-token-timings-token";
const { adminTimings, listItem, timingBody, timingsExport, waits } = await import("../src/routes/admin-timings.js");
const { timingsView } = await import("../src/routes/admin-timings-view.js");
const { spotifyTracks } = await import("../src/content/spotify-tracks.js");

const stop = (t: number | null = null, more = {}) => ({ t, t2: null, keep: false, note: "", ...more });
const estimate = { n: "I", stops: [[0, null, true], [40, null, true]] as [number, null, boolean][] };
const timed = { n: "I", stops: [[0, null, false], [43, null, false]] as [number, null, boolean][] };

test("a movement waits from 'done' until the content has its times", () => {
  assert.equal(waits(undefined, estimate), false);
  assert.equal(waits({ done: false, stops: [stop(), stop(43)] }, estimate), false);
  assert.equal(waits({ done: true, stops: [stop(), stop(43)] }, estimate), true);
  assert.equal(waits({ done: true, stops: [stop(), stop(43)] }, timed), false);
  assert.equal(waits({ done: true, stops: [stop(), stop(45)] }, timed), true, "timed again");
  assert.equal(waits({ done: true, stops: [stop()] }, estimate), false, "the guide's stops changed since");
});

test("the list: progress, waiting, in the app", () => {
  const row = { id: "x", title: "X", composer: "Y", day: null, movements: [estimate, { ...timed, n: "II" }] };
  const half = listItem(row, undefined);
  assert.deepEqual([half.done, half.started, half.live], [1, false, false]);
  const all = listItem(row, { I: { done: true, stops: [stop(), stop(43)] } });
  assert.deepEqual([all.done, all.started, all.live], [2, true, false]);
  assert.equal(listItem({ ...row, movements: [timed] }, undefined).live, true);
});

test("no session: no list, no piece, no saving", async () => {
  assert.equal((await adminTimings.request("/admin/timings")).status, 303);
  assert.equal((await adminTimings.request("/admin/timings/x")).status, 401);
  assert.equal((await adminTimings.request("/admin/timings/x", { method: "PUT", body: "{}" })).status, 401);
});

test("the export needs its token", async () => {
  assert.equal((await timingsExport.request("/timings")).status, 401);
  assert.equal((await timingsExport.request("/timings", { headers: { authorization: "Bearer timings-token-timings-token-timings-tokem" } })).status, 401);
});

test("saved times are checked", () => {
  const body = (s: unknown) => timingBody.safeParse({ movements: { I: { done: false, stops: [s] } } }).success;
  assert.equal(body(stop(12)), true);
  assert.equal(body(stop(-1)), false);
  assert.equal(body({ ...stop(), note: "x".repeat(1001) }), false);
  assert.equal(timingBody.safeParse({ movements: { "I'": { done: false, stops: [] } } }).success, false);
});

test("the page's script parses, and data can't close its tag", async () => {
  const item = { id: "x", composer: "</script><b>", title: "X", date: null, movements: 1, done: 0, started: false, live: false };
  const out = String(await timingsView("admin@example.com", [item], "2026-12-19"));
  assert.ok(!out.includes("</script><b>"));
  for (const [, js] of out.matchAll(/<script>([\s\S]*?)<\/script>/g)) new Function(js!);
});

test("every movement has its Spotify track (else run content/research/spotify-tracks.py)", () => {
  const dir = new URL("../../content/tr/pieces/", import.meta.url), tracks = spotifyTracks();
  for (const file of readdirSync(dir).filter((f) => f.endsWith(".md"))) {
    const id = file.slice(0, -3), text = readFileSync(new URL(file, dir), "utf8");
    const album = text.match(/reference_recording:[\s\S]*?spotify_url: "?https:\/\/open\.spotify\.com\/album\/(\w+)/)?.[1];
    const count = Number(text.match(/^movement_count: (\d+)/m)?.[1]);
    assert.equal(tracks[id]?.album, album, `${id}: the reference recording`);
    assert.equal(Object.values(tracks[id]!.tracks).filter((t) => t.length > 0).length, count, `${id}: a track for every movement`);
  }
});
