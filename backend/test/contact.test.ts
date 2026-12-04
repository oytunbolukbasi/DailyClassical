import assert from "node:assert/strict";
import { test } from "node:test";
import { contactMessageEmail } from "../src/lib/email-templates.js";

process.env.JWT_SECRET ??= "test-secret-test-secret-test-secret-123";
process.env.DATABASE_URL ??= "postgres://user:pass@localhost:5432/none";

test("the contact form page is served in the requested language", async () => {
  const { contact } = await import("../src/routes/contact.js");
  const de = await (await contact.request("/contact?locale=de")).text();
  assert.match(de, /<html lang="de">[\s\S]*<h1>Kontakt<\/h1>[\s\S]*<a href="\/privacy\?locale=de">Datenschutzerklärung<\/a>/);
  const tr = await (await contact.request("/contact", { headers: { "Accept-Language": "tr-TR" } })).text();
  assert.match(tr, /<h1>İletişim<\/h1>/);
});

test("the contact form rejects a missing message and quietly drops a filled honeypot", async () => {
  const { contact } = await import("../src/routes/contact.js");
  const post = (body: unknown) => contact.request("/contact", { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(body) });
  assert.equal((await post({ email: "a@example.com", message: "" })).status, 400);
  assert.equal((await post({ email: "not-an-address", message: "Hi" })).status, 400);
  // A bot that fills the hidden field gets a success answer and no email (no database, no Resend).
  assert.equal((await post({ email: "a@example.com", message: "Hi", website: "spam.example" })).status, 204);
});

test("a contact message is escaped and replies go to the sender", () => {
  const m = contactMessageEmail({ email: "a@example.com", name: "Ada", text: "<b>Hallo</b>\nzweite Zeile", locale: "de" });
  assert.equal(m.subject, "Contact form: Ada");
  assert.match(m.text, /^From: Ada <a@example\.com>\nLanguage: de\n\n<b>Hallo<\/b>/);
  assert.doesNotMatch(m.html, /<b>Hallo/);
  assert.match(m.html, /&lt;b&gt;Hallo/);
});
