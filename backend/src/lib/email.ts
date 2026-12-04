import type { Locale } from "../db/schema.js";
import { env } from "../env.js";
import { adminCodeEmail, contactMessageEmail, emailChangeCodeEmail, emailChangedEmail, type EmailContent, passwordResetEmail, verificationCodeEmail, welcomeEmail, testDeviceInviteEmail } from "./email-templates.js";
import { CODE_TTL_MS } from "./verification-code.js";

/** The reset page is served by this API (GET /reset-password) until there is a website. */
export function passwordResetLink(token: string, locale: Locale): string {
  const url = new URL("/reset-password", env.PUBLIC_API_URL);
  url.searchParams.set("token", token);
  url.searchParams.set("lang", locale);
  return url.toString();
}

/**
 * Sends through Resend's HTTP API. Without RESEND_API_KEY (development) the email is
 * logged instead. Throws on a non-2xx response so callers can log the failure.
 */
async function send(to: string, content: EmailContent, replyTo?: string): Promise<void> {
  if (!env.RESEND_API_KEY) {
    console.info(`[email:dev] to=${to} subject="${content.subject}"\n${content.text}`);
    return;
  }
  const res = await fetch("https://api.resend.com/emails", {
    method: "POST",
    headers: { Authorization: `Bearer ${env.RESEND_API_KEY}`, "Content-Type": "application/json" },
    body: JSON.stringify({ from: env.EMAIL_FROM, to: [to], subject: content.subject, html: content.html, text: content.text, ...(replyTo ? { reply_to: replyTo } : {}) }),
    signal: AbortSignal.timeout(10_000),
  });
  if (!res.ok) {
    throw new Error(`resend ${res.status}: ${(await res.text().catch(() => "")).slice(0, 300)}`);
  }
}

export function sendPasswordResetEmail(to: string, token: string, locale: Locale): Promise<void> {
  return send(to, passwordResetEmail(locale, passwordResetLink(token, locale)));
}

export function sendWelcomeEmail(to: string, locale: Locale): Promise<void> {
  return send(to, welcomeEmail(locale));
}

export function sendVerificationCodeEmail(to: string, code: string, locale: Locale): Promise<void> {
  return send(to, verificationCodeEmail(locale, code, CODE_TTL_MS / 60_000));
}

export function sendEmailChangeCodeEmail(to: string, code: string, locale: Locale): Promise<void> {
  return send(to, emailChangeCodeEmail(locale, code, CODE_TTL_MS / 60_000));
}

export function sendEmailChangedEmail(to: string, newEmail: string, locale: Locale): Promise<void> {
  return send(to, emailChangedEmail(locale, newEmail));
}

export function sendAdminCodeEmail(to: string, code: string): Promise<void> {
  return send(to, adminCodeEmail(code, CODE_TTL_MS / 60_000));
}

export function sendTestDeviceInviteEmail(to: string, link: string, days: number): Promise<void> {
  return send(to, testDeviceInviteEmail(link, days));
}

/** Where the website's contact form (routes/contact.ts) delivers; replies go straight to the sender. */
export const CONTACT_INBOX = "hello@dailyclassical.co";

export function sendContactMessage(message: { email: string; name: string; text: string; locale: Locale }): Promise<void> {
  return send(CONTACT_INBOX, contactMessageEmail(message), message.email);
}
