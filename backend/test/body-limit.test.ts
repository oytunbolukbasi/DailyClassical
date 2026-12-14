import assert from "node:assert/strict";
import { test } from "node:test";

process.env.JWT_SECRET ??= "test-secret-test-secret-test-secret-123";
process.env.DATABASE_URL ??= "postgres://user:pass@localhost:5432/none";
const { app, MAX_BODY_BYTES, MAX_DIAGNOSTICS_BODY_BYTES } = await import("../src/app.js");
const { redactRequestLine } = await import("../src/lib/request-log.js");

const json = (bytes: number) => JSON.stringify({ email: "a@example.com", message: "x".repeat(bytes) });

/** A body sent in chunks without Content-Length, as a client streaming it would. */
function streamed(path: string, bytes: number) {
  const chunk = new Uint8Array(16 * 1024).fill(120);
  let sent = 0;
  const body = new ReadableStream<Uint8Array>({
    pull(controller) {
      if (sent >= bytes) return controller.close();
      sent += chunk.length;
      controller.enqueue(chunk);
    },
  });
  return new Request(`http://localhost${path}`, { method: "POST", body, duplex: "half" } as RequestInit);
}

test("an oversized body is refused with 413 before any route reads it", async () => {
  const body = json(MAX_BODY_BYTES);
  const res = await app.request("/v1/auth/login", {
    method: "POST", headers: { "Content-Type": "application/json", "Content-Length": String(body.length) }, body,
  });
  assert.equal(res.status, 413);
  assert.deepEqual(await res.json(), { error: "too_large" });
});

test("a streamed body without Content-Length is cut off at the limit too", async () => {
  const res = await app.request(streamed("/contact", MAX_BODY_BYTES + 1));
  assert.equal(res.status, 413);
  assert.deepEqual(await res.json(), { error: "too_large" });
});

test("bodies under the limit reach the route as before", async () => {
  // The contact form's honeypot answers 204 without a database.
  const body = JSON.stringify({ email: "a@example.com", message: "x".repeat(5000), website: "spam.example" });
  const res = await app.request("/contact", { method: "POST", headers: { "Content-Type": "application/json" }, body });
  assert.equal(res.status, 204);
});

test("MetricKit reports get their own, larger limit", async () => {
  assert.ok(MAX_DIAGNOSTICS_BODY_BYTES > 300_000);
  const res = await app.request(streamed("/v1/diagnostics", MAX_DIAGNOSTICS_BODY_BYTES + 1));
  assert.equal(res.status, 413);
});

test("request log lines carry no query string or invite token", () => {
  assert.equal(redactRequestLine("<-- GET /reset-password?token=abc123&lang=tr"), "<-- GET /reset-password");
  assert.equal(redactRequestLine("--> GET /v1/messages?installId=6f1c 200 3ms"), "--> GET /v1/messages 200 3ms");
  assert.equal(redactRequestLine("--> GET /test-device/Zx9_abcdefghijklmnopqrst 200 1ms"), "--> GET /test-device/… 200 1ms");
  assert.equal(redactRequestLine("<-- POST /v1/auth/login"), "<-- POST /v1/auth/login");
});
