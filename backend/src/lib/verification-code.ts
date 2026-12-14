import { createHmac, randomInt, timingSafeEqual } from "node:crypto";
import { env } from "../env.js";

/** Must match "The code expires in 10 minutes" in the email. */
export const CODE_TTL_MS = 10 * 60 * 1000;
export const MAX_ATTEMPTS = 5;
/** Minimum gap between two codes for the same user ("Send again"). */
export const RESEND_COOLDOWN_MS = 30 * 1000;

export function generateCode(): string {
  return randomInt(0, 1_000_000).toString().padStart(6, "0");
}

/** Keyed hash: a leaked table alone can't be brute-forced over the 10⁶ code space. */
export function hashCode(code: string): string {
  return createHmac("sha256", env.JWT_SECRET).update(code).digest("hex");
}

export function codeMatches(code: string, storedHash: string): boolean {
  const a = Buffer.from(hashCode(code), "hex");
  const b = Buffer.from(storedHash, "hex");
  return a.length === b.length && timingSafeEqual(a, b);
}

export type CodeCheck = "ok" | "wrong" | "expired" | "too_many_attempts";

export function checkCode(code: string, row: { codeHash: string; expiresAt: Date; attempts: number }, now = new Date()): CodeCheck {
  if (row.attempts >= MAX_ATTEMPTS) return "too_many_attempts";
  if (row.expiresAt.getTime() <= now.getTime()) return "expired";
  return codeMatches(code, row.codeHash) ? "ok" : "wrong";
}

// ---- Which password a sign-up code confirms (security review 14 Dec, F1) ----
//
// Each sign-up code is bound to the password of the registration that asked for it. A new
// registration with another password replaces the pending one and the old code stops working;
// users.password_hash is written only when the code is confirmed. Apps that send the password with
// the code are checked against it. Apps that don't (all builds up to 1.7 / Android 0.2) can't be
// told apart from someone who re-registered the address in between, so a contested sign-up is
// verified without a password: the person with the inbox gets the session, nobody gets a password
// they chose for someone else's address, and "Forgot password" sets one.

/**
 * How long after a code was sent a client may still be waiting on its code screen. A different
 * password registered within it marks the sign-up contested; later, it starts afresh (so an
 * abandoned sign-up never blocks the address).
 */
export const CONTEST_WINDOW_MS = 24 * 60 * 60 * 1000;

type PendingRow = { passwordHash: string | null; contested: boolean; sentAt: Date };

/** The password a pending sign-up stands for: the code's own, else the account's (older rows, reset links). */
export function pendingPasswordHash(row: Pick<PendingRow, "passwordHash"> | undefined, user: { passwordHash: string | null }): string | null {
  return row?.passwordHash ?? user.passwordHash;
}

/** Whether a registration with a different password, now, makes the sign-up contested. */
export function contestedByNewPassword(row: Pick<PendingRow, "sentAt"> | undefined, now = new Date()): boolean {
  return !!row && now.getTime() - row.sentAt.getTime() < CONTEST_WINDOW_MS;
}

/**
 * The account's password once its code is confirmed. `appSentPassword`: the request carried the
 * password and it matched the pending one (a mismatch never gets here).
 */
export function passwordOnVerify(pendingHash: string | null, contested: boolean, appSentPassword: boolean): string | null {
  return appSentPassword || !contested ? pendingHash : null;
}
