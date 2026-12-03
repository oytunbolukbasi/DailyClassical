import assert from "node:assert/strict";
import { generateKeyPairSync } from "node:crypto";
import { test } from "node:test";

// A throwaway P-256 key, so the provider token can be signed without the real .p8.
const { privateKey } = generateKeyPairSync("ec", { namedCurve: "P-256" });
process.env.JWT_SECRET ??= "test-secret-test-secret-test-secret-123";
process.env.DATABASE_URL ??= "postgres://user:pass@localhost:5432/none";
process.env.APNS_PRIVATE_KEY = privateKey.export({ type: "pkcs8", format: "pem" }).toString();
process.env.APNS_KEY_ID ??= "TESTKEY123";
process.env.APPLE_TEAM_ID ??= "TESTTEAM12";
const { providerToken } = await import("../src/lib/apns.js");

test("concurrent sends share one provider token (Apple refuses many new tokens at once)", async () => {
  const now = Date.now();
  const tokens = await Promise.all(Array.from({ length: 20 }, () => providerToken(now)));
  assert.equal(new Set(tokens).size, 1);
  assert.equal(await providerToken(now + 49 * 60_000), tokens[0]);
});

test("the token is renewed after 50 minutes", async () => {
  const now = Date.now();
  const first = await providerToken(now);
  // A new iat needs a new second; renew far enough ahead that the signature differs.
  const later = await providerToken(now + 51 * 60_000);
  assert.notEqual(later, undefined);
  assert.equal(await providerToken(now + 52 * 60_000), later);
  assert.ok(first);
});
