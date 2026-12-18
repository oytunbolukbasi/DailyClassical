import assert from "node:assert/strict";
import { test } from "node:test";
import { createLocalJWKSet, exportJWK, generateKeyPair, SignJWT } from "jose";

process.env.DATABASE_URL ??= "postgres://u:p@localhost:5432/x";
process.env.JWT_SECRET ??= "x".repeat(32);

const AUD = "123-web.apps.googleusercontent.com";

async function setup() {
  const { verifyGoogleIdToken } = await import("../src/lib/google.js");
  const { publicKey, privateKey } = await generateKeyPair("RS256");
  const keys = createLocalJWKSet({ keys: [{ ...(await exportJWK(publicKey)), kid: "k1", alg: "RS256" }] });
  const sign = (claims: Record<string, unknown>, opts: { iss?: string; aud?: string; exp?: string } = {}) =>
    new SignJWT(claims)
      .setProtectedHeader({ alg: "RS256", kid: "k1" })
      .setIssuer(opts.iss ?? "https://accounts.google.com")
      .setAudience(opts.aud ?? AUD)
      .setSubject("1098")
      .setIssuedAt()
      .setExpirationTime(opts.exp ?? "5m")
      .sign(privateKey);
  return { verifyGoogleIdToken, keys, verify: (t: string) => verifyGoogleIdToken(t, keys, AUD), sign };
}

test("a valid Google ID token yields sub and the lower-cased email", async () => {
  const { verify, sign } = await setup();
  assert.deepEqual(await verify(await sign({ email: "Someone@Gmail.com", email_verified: true })),
    { sub: "1098", email: "someone@gmail.com", emailVerified: true, ownsMailbox: true });
});

test("Google speaks only for Gmail and Workspace mailboxes", async () => {
  const { verify, sign } = await setup();
  const owns = async (claims: Record<string, unknown>) => (await verify(await sign(claims))).ownsMailbox;
  assert.equal(await owns({ email: "a@example.org", email_verified: true, hd: "example.org" }), true);
  assert.equal(await owns({ email: "a@hotmail.com", email_verified: true }), false);
  assert.equal(await owns({ email: "a@gmail.com", email_verified: false }), false);
  assert.equal(await owns({ email: "a@notgmail.com", email_verified: true }), false);
});

test("tokens for another app, from another issuer or expired are rejected", async () => {
  const { verify, sign } = await setup();
  await assert.rejects(verify(await sign({}, { aud: "other.apps.googleusercontent.com" })));
  await assert.rejects(verify(await sign({}, { iss: "https://evil.example" })));
  await assert.rejects(verify(await sign({}, { exp: "-1m" })));
});

test("without a configured client id nothing verifies", async () => {
  const { verifyGoogleIdToken, keys, sign } = await setup();
  await assert.rejects(verifyGoogleIdToken(await sign({}), keys, ""));
});

test("an existing account is linked only when the address is proven", async () => {
  const { googleLink } = await import("../src/lib/google.js");
  const verified = { googleSub: null, emailVerifiedAt: new Date() };
  assert.equal(googleLink({ ownsMailbox: true }, undefined), "create");
  assert.equal(googleLink({ ownsMailbox: false }, undefined), "create");
  assert.equal(googleLink({ ownsMailbox: true }, verified), "link");
  assert.equal(googleLink({ ownsMailbox: false }, verified), "use_password");
  // An abandoned sign-up nobody verified doesn't block the person (its password is dropped).
  assert.equal(googleLink({ ownsMailbox: false }, { googleSub: null, emailVerifiedAt: null }), "link");
  assert.equal(googleLink({ ownsMailbox: true }, { ...verified, googleSub: "other" }), "other_google");
});
