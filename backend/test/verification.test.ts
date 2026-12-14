import assert from "node:assert/strict";
import { test } from "node:test";

process.env.DATABASE_URL ??= "postgres://test:test@localhost:5432/test";
process.env.JWT_SECRET ??= "test-secret-test-secret-test-secret-123";
const {
  checkCode, CONTEST_WINDOW_MS, contestedByNewPassword, generateCode, hashCode, MAX_ATTEMPTS, passwordOnVerify, pendingPasswordHash,
} = await import("../src/lib/verification-code.js");
const { AUTH_RATE_LIMITS, nextCounter, rateLimitKey, retryAfterSeconds, windowStart } = await import("../src/lib/rate-limit.js");
const { verificationCodeEmail } = await import("../src/lib/email-templates.js");

test("codes are six digits and stored only as a keyed hash", () => {
  for (let i = 0; i < 200; i++) assert.match(generateCode(), /^\d{6}$/);
  assert.notEqual(hashCode("123456"), "123456");
  assert.equal(hashCode("123456"), hashCode("123456"));
});

test("checkCode: ok, wrong, expired, attempt limit", () => {
  const future = new Date(Date.now() + 60_000);
  const row = { codeHash: hashCode("482913"), expiresAt: future, attempts: 0 };
  assert.equal(checkCode("482913", row), "ok");
  assert.equal(checkCode("000000", row), "wrong");
  assert.equal(checkCode("482913", { ...row, expiresAt: new Date(Date.now() - 1) }), "expired");
  assert.equal(checkCode("482913", { ...row, attempts: MAX_ATTEMPTS }), "too_many_attempts");
});

test("verification email carries the code in subject, HTML and text, in both languages", () => {
  const en = verificationCodeEmail("en", "482913", 10);
  const tr = verificationCodeEmail("tr", "482913", 10);
  assert.match(en.subject, /482913/);
  assert.match(tr.subject, /482913/);
  assert.match(en.text, /10 minutes/);
  assert.match(tr.text, /10 dakika/);
  assert.equal((en.html.match(/class="digit"/g) ?? []).length, 6);
});

// ---- F1: a code confirms only the password of the registration that asked for it ----

const T0 = new Date("2026-12-14T10:00:00Z");
const later = (ms: number) => new Date(T0.getTime() + ms);
type Row = { passwordHash: string | null; contested: boolean; sentAt: Date };
/** What /auth/register writes when the password differs from the pending one. */
const register = (row: Row | undefined, passwordHash: string, at: Date): Row =>
  ({ passwordHash, contested: contestedByNewPassword(row, at), sentAt: at });

test("the pending password is the code's own; older rows and reset links fall back to the account's", () => {
  assert.equal(pendingPasswordHash({ passwordHash: "pending" }, { passwordHash: "account" }), "pending");
  assert.equal(pendingPasswordHash({ passwordHash: null }, { passwordHash: "account" }), "account");
  assert.equal(pendingPasswordHash(undefined, { passwordHash: "account" }), "account");
  assert.equal(pendingPasswordHash(undefined, { passwordHash: null }), null);
});

test("an uncontested sign-up verifies with its own password, from any app version", () => {
  const row = register(undefined, "victim", T0);
  assert.equal(row.contested, false);
  assert.equal(passwordOnVerify(row.passwordHash, row.contested, false), "victim");  // app sends no password
  assert.equal(passwordOnVerify(row.passwordHash, row.contested, true), "victim");
});

test("re-registering with another password in the cooldown no longer hands the account to the attacker", () => {
  // The review's scenario: the victim registers, the attacker re-registers 20 s later with their own
  // password, and the victim types the code from their inbox in an app that sends no password.
  const victim = register(undefined, "victim", T0);
  const attacker = register(victim, "attacker", later(20_000));
  assert.equal(attacker.contested, true);
  assert.equal(passwordOnVerify(pendingPasswordHash(attacker, { passwordHash: null }), attacker.contested, false), null);
  // Attacker first, victim second: the victim's code sets no password the attacker knows either.
  const first = register(undefined, "attacker", T0);
  const second = register(first, "victim", later(60 * 60_000));
  assert.notEqual(passwordOnVerify(second.passwordHash, second.contested, false), "attacker");
  // An app that sends the password: the route refuses a code whose pending password isn't it, and an
  // accepted one sets exactly the password the app holds.
  assert.equal(passwordOnVerify("victim", true, true), "victim");
});

test("an abandoned sign-up stops counting as contested after a day, so the address is never stuck", () => {
  const old = register(undefined, "typo", T0);
  assert.equal(contestedByNewPassword(old, later(CONTEST_WINDOW_MS - 1)), true);
  assert.equal(contestedByNewPassword(old, later(CONTEST_WINDOW_MS)), false);
  const fresh = register(old, "right", later(CONTEST_WINDOW_MS + 1));
  assert.equal(passwordOnVerify(fresh.passwordHash, fresh.contested, false), "right");
});

// ---- F2: codes per address and guesses per address are capped, whichever call asks ----

/** Requests allowed by `rules` out of `times` (ms), replaying the upsert's counter logic per rule. */
function allowed(rules: readonly { limit: number; windowMs: number; scope: "ip" | "email" | "ip_email" }[], times: number[]) {
  const counters = rules.map(() => undefined as { windowStart: number; count: number } | undefined);
  return times.filter((now) => {
    const hits = rules.map((rule, i) => ({ rule, counter: (counters[i] = nextCounter(counters[i], windowStart(now, rule.windowMs))) }));
    return retryAfterSeconds(hits, now) === null;
  }).length;
}

test("one address gets at most 5 sign-up codes an hour and 10 a day", () => {
  const rules = AUTH_RATE_LIMITS.verificationCode;
  assert.ok(rules.every((r) => r.scope === "email"));
  const day = Date.UTC(2026, 11, 14);
  // A login every 30 s for an hour (the old path sent 120 codes).
  assert.equal(allowed(rules, Array.from({ length: 120 }, (_, i) => day + i * 30_000)), 5);
  // Every 30 s for a whole day: refused requests count too, so the daily cap is spent in that first hour.
  assert.equal(allowed(rules, Array.from({ length: 2880 }, (_, i) => day + i * 30_000)), 5);
  // Spread out (one every two hours), the daily cap is what stops it.
  assert.equal(allowed(rules, Array.from({ length: 12 }, (_, i) => day + i * 2 * 60 * 60_000)), 10);
  // The hourly and daily counters are separate rows.
  const [hour, daily] = rules;
  assert.notEqual(rateLimitKey("verificationCode", "email", "a@x.co", hour!.windowMs), rateLimitKey("verificationCode", "email", "a@x.co", daily!.windowMs));
  assert.equal(rateLimitKey("login", "email", "a@x.co"), rateLimitKey("login", "email", "a@x.co", undefined));
});

test("code guesses per address are capped across codes: at most 10 a day", () => {
  const day = Date.UTC(2026, 11, 14);
  // A new code resets that code's own tries (MAX_ATTEMPTS), not the address's daily budget.
  assert.equal(allowed(AUTH_RATE_LIMITS.codeGuess, Array.from({ length: 600 }, (_, i) => day + i * 6_000)), 10);
  assert.ok(MAX_ATTEMPTS <= 10);
});
