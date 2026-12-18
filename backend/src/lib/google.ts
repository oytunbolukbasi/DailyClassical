import { createRemoteJWKSet, type JWTVerifyGetKey, jwtVerify } from "jose";
import { env } from "../env.js";

/**
 * Sign in with Google, server side. The Android app sends the ID token (a JWT Google signed for our
 * Web client id, which the app passes as serverClientId). No client secret and no refresh token:
 * we only read who the person is and never call Google on their behalf.
 */
const googleKeys = createRemoteJWKSet(new URL("https://www.googleapis.com/oauth2/v3/certs"));

export type GoogleIdentity = {
  sub: string;
  email: string | null;
  emailVerified: boolean;
  /** Google runs this mailbox (Gmail or Google Workspace), so it speaks for the address today. */
  ownsMailbox: boolean;
};

export async function verifyGoogleIdToken(
  token: string,
  keys: JWTVerifyGetKey = googleKeys,
  audience = env.GOOGLE_CLIENT_ID,
): Promise<GoogleIdentity> {
  // jose skips the audience check when it is undefined.
  if (!audience) throw new Error("GOOGLE_CLIENT_ID is not set");
  const { payload } = await jwtVerify(token, keys, {
    issuer: ["https://accounts.google.com", "accounts.google.com"], audience, algorithms: ["RS256"], requiredClaims: ["exp"],
  });
  if (typeof payload.sub !== "string" || !payload.sub) throw new Error("google token without sub");
  const email = typeof payload.email === "string" ? payload.email.trim().toLowerCase() : null;
  const emailVerified = payload.email_verified === true || payload.email_verified === "true";
  return {
    sub: payload.sub,
    email,
    emailVerified,
    ownsMailbox: !!email && emailVerified && (email.endsWith("@gmail.com") || (typeof payload.hd === "string" && !!payload.hd)),
  };
}

/**
 * What to do with the account that already has the Google address, if any. A Google account can also
 * be opened with a third-party address (Hotmail, iCloud, a company domain), which Google checked
 * once, at sign-up; Google's own guidance is not to treat that as proof of owning the address now.
 * Such a sign-in may not take over a verified account: the person uses the password.
 */
export function googleLink(
  google: Pick<GoogleIdentity, "ownsMailbox">,
  existing: { googleSub: string | null; emailVerifiedAt: Date | null } | undefined,
): "create" | "link" | "other_google" | "use_password" {
  if (!existing) return "create";
  if (existing.googleSub) return "other_google";
  return google.ownsMailbox || !existing.emailVerifiedAt ? "link" : "use_password";
}
