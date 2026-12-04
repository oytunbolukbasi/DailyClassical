import { Hono } from "hono";
import { z } from "zod";
import { type Locale, locales } from "../db/schema.js";
import { sendContactMessage } from "../lib/email.js";
import { requestLocale } from "../lib/locale.js";
import { enforceRateLimit } from "../lib/rate-limit.js";

/**
 * GET /contact?locale=de: the contact form the legal notice names as the second way to reach us
 * (§ 5 DDG asks for a fast, direct channel besides email). POST /contact takes the form as JSON
 * and emails it to our inbox (lib/email.ts, CONTACT_INBOX) with Reply-To set to the sender.
 * Nothing is stored. A hidden "website" field catches bots: filled in, the request is accepted
 * and dropped.
 */
export const contact = new Hono();

const copy = {
  en: {
    title: "Contact",
    intro: "Write to us about the app, the listening guides or your account. We usually answer within two working days.",
    name: "Name",
    optional: "optional",
    email: "Email",
    message: "Message",
    privacy: "We use your details only to answer you. See the [Privacy Policy](/privacy?locale=en).",
    submit: "Send",
    missing: "Please enter your email address and a message.",
    invalidEmail: "Please check your email address.",
    generic: "Something went wrong. Please try again, or email hello@dailyclassical.co.",
    offline: "No connection. Check your internet and try again.",
    rateLimited: "Too many messages. Please wait a while and try again.",
    doneTitle: "Thank you",
    doneBody: "Your message is on its way. We will reply to the address you gave.",
  },
  tr: {
    title: "İletişim",
    intro: "Uygulama, dinleme rehberleri ya da hesabınızla ilgili bize yazın. Genellikle iki iş günü içinde yanıtlıyoruz.",
    name: "Ad",
    optional: "isteğe bağlı",
    email: "E-posta",
    message: "Mesaj",
    privacy: "Bilgilerinizi yalnızca size yanıt vermek için kullanırız. Bkz. [Gizlilik Politikası](/privacy?locale=tr).",
    submit: "Gönder",
    missing: "Lütfen e-posta adresinizi ve mesajınızı yazın.",
    invalidEmail: "Lütfen e-posta adresinizi kontrol edin.",
    generic: "Bir şeyler ters gitti. Lütfen tekrar deneyin ya da hello@dailyclassical.co adresine yazın.",
    offline: "Bağlantı yok. İnternetinizi kontrol edip tekrar deneyin.",
    rateLimited: "Çok fazla mesaj gönderdiniz. Lütfen bir süre sonra tekrar deneyin.",
    doneTitle: "Teşekkürler",
    doneBody: "Mesajınız yola çıktı. Verdiğiniz adrese yanıt vereceğiz.",
  },
  de: {
    title: "Kontakt",
    intro: "Schreiben Sie uns zur App, zu den Hörführern oder zu Ihrem Konto. Wir antworten in der Regel innerhalb von zwei Werktagen.",
    name: "Name",
    optional: "optional",
    email: "E-Mail",
    message: "Nachricht",
    privacy: "Wir verwenden Ihre Angaben nur, um Ihnen zu antworten. Siehe [Datenschutzerklärung](/privacy?locale=de).",
    submit: "Senden",
    missing: "Bitte geben Sie Ihre E-Mail-Adresse und eine Nachricht ein.",
    invalidEmail: "Bitte prüfen Sie Ihre E-Mail-Adresse.",
    generic: "Etwas ist schiefgelaufen. Bitte versuchen Sie es erneut oder schreiben Sie an hello@dailyclassical.co.",
    offline: "Keine Verbindung. Prüfen Sie Ihre Internetverbindung und versuchen Sie es erneut.",
    rateLimited: "Zu viele Nachrichten. Bitte warten Sie eine Weile und versuchen Sie es dann erneut.",
    doneTitle: "Vielen Dank",
    doneBody: "Ihre Nachricht ist unterwegs. Wir antworten an die angegebene Adresse.",
  },
} as const satisfies Record<Locale, Record<string, string>>;

const esc = (s: string) => s.replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;").replace(/"/g, "&quot;");
/** The one link in the privacy line, from our own copy above. */
const withLink = (s: string) => esc(s).replace(/\[([^\]]+)\]\((\/[^)\s]+)\)/, '<a href="$2">$1</a>');

export function renderContactPage(locale: Locale): string {
  const t = copy[locale];
  const messages = JSON.stringify({ missing: t.missing, invalidEmail: t.invalidEmail, generic: t.generic, offline: t.offline, rateLimited: t.rateLimited }).replace(/</g, "\\u003c");
  return `<!doctype html>
<html lang="${locale}">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>${esc(t.title)} · DailyClassical</title>
<style>
:root{--bg:#F5F2EC;--surface:#FFFFFF;--ink:#1E1B17;--ink2:#5E5852;--ink3:#8A837B;--rule:rgba(30,27,23,.12);--accent:#6B4A2B;--on-accent:#FFFFFF;--danger:#B3261E;color-scheme:light dark}
@media (prefers-color-scheme:dark){:root{--bg:#111010;--surface:#1C1A18;--ink:#F0EBE3;--ink2:#B3ABA1;--ink3:#7D766E;--rule:rgba(240,235,227,.12);--accent:#D4AE84;--on-accent:#1E1B17;--danger:#F28B82}}
*{box-sizing:border-box}
body{margin:0;background:var(--bg);color:var(--ink);font:17px/1.5 -apple-system,BlinkMacSystemFont,"Segoe UI",Helvetica,Arial,sans-serif}
main{max-width:520px;margin:0 auto;padding:56px 24px 48px}
.brand{font-size:12px;font-weight:600;letter-spacing:.1em;text-transform:uppercase;color:var(--ink2);margin:0 0 28px;text-decoration:none;display:inline-block}
h1{font:500 30px/1.15 Literata,Georgia,"Times New Roman",serif;letter-spacing:-.01em;margin:0 0 10px}
p{margin:0 0 22px;color:var(--ink2);font-size:15px}
a{color:var(--accent);text-decoration-thickness:.5px;text-underline-offset:2px}
.card{background:var(--surface);border-radius:16px;box-shadow:0 0 0 .5px var(--rule)}
label{display:flex;align-items:center;gap:12px;min-height:52px;padding:0 16px}
label+label{border-top:.5px solid var(--rule)}
label span{flex:0 0 96px;font-size:15px;color:var(--ink2)}
label.area{display:block;padding:14px 16px}
label.area span{display:block;margin:0 0 6px}
input,textarea{flex:1;width:100%;min-width:0;border:0;background:transparent;color:var(--ink);font:inherit;caret-color:var(--accent);outline:none;padding:14px 0}
textarea{padding:0;min-height:160px;resize:vertical}
input::placeholder{color:var(--ink3)}
.trap{position:absolute;left:-9999px;width:1px;height:1px;overflow:hidden}
.hint{font-size:13px;color:var(--ink3);margin:14px 0 22px}
.hint.error{color:var(--danger)}
button{width:100%;height:52px;border:0;border-radius:999px;background:var(--accent);color:var(--on-accent);font:600 17px -apple-system,BlinkMacSystemFont,"Segoe UI",Helvetica,Arial,sans-serif;cursor:pointer}
button:disabled{opacity:.5;cursor:default}
[hidden]{display:none!important}
</style>
</head>
<body>
<main>
<a class="brand" lang="en" href="/?locale=${locale}">DailyClassical</a>
<section id="form-state">
<h1>${esc(t.title)}</h1>
<p>${esc(t.intro)}</p>
<form id="form" novalidate>
<div class="card">
<label><span>${esc(t.name)}</span><input id="name" type="text" autocomplete="name" maxlength="100" placeholder="${esc(t.optional)}"></label>
<label><span>${esc(t.email)}</span><input id="email" type="email" autocomplete="email" maxlength="254" required></label>
<label class="area"><span>${esc(t.message)}</span><textarea id="message" maxlength="5000" required></textarea></label>
</div>
<div class="trap" aria-hidden="true"><label>Website<input id="website" type="text" tabindex="-1" autocomplete="off"></label></div>
<p id="status" class="hint" role="status" aria-live="polite">${withLink(t.privacy)}</p>
<button id="submit" type="submit">${esc(t.submit)}</button>
</form>
</section>
<section id="done-state" hidden>
<h1>${esc(t.doneTitle)}</h1>
<p>${esc(t.doneBody)}</p>
</section>
</main>
<script>
(function () {
  var M = ${messages};
  var form = document.getElementById("form");
  var status = document.getElementById("status");
  var btn = document.getElementById("submit");
  function error(text) { status.textContent = text; status.classList.add("error"); }
  form.addEventListener("submit", function (e) {
    e.preventDefault();
    var email = document.getElementById("email").value.trim();
    var message = document.getElementById("message").value.trim();
    if (!email || !message) return error(M.missing);
    if (!/^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$/.test(email)) return error(M.invalidEmail);
    btn.disabled = true;
    fetch("/contact", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        name: document.getElementById("name").value.trim(),
        email: email,
        message: message,
        website: document.getElementById("website").value,
        locale: document.documentElement.lang
      })
    }).then(function (res) {
      if (res.status === 204) {
        document.getElementById("form-state").hidden = true;
        document.getElementById("done-state").hidden = false;
        return;
      }
      if (res.status === 429) return error(M.rateLimited);
      if (res.status === 400) return error(M.invalidEmail);
      error(M.generic);
    }).catch(function () { error(M.offline); }).finally(function () { btn.disabled = false; });
  });
})();
</script>
</body>
</html>`;
}

const rendered = Object.fromEntries(locales.map((l) => [l, renderContactPage(l)])) as Record<Locale, string>;

contact.get("/contact", (c) => {
  c.header("Cache-Control", "public, max-age=3600");
  c.header(
    "Content-Security-Policy",
    "default-src 'none'; style-src 'unsafe-inline'; script-src 'unsafe-inline'; connect-src 'self'; form-action 'self'; base-uri 'none'; frame-ancestors 'none'",
  );
  return c.html(rendered[requestLocale(c)]);
});

const body = z.object({
  name: z.string().trim().max(100).default(""),
  email: z.string().trim().toLowerCase().email().max(254),
  message: z.string().trim().min(1).max(5000),
  website: z.string().max(500).optional(),
  locale: z.enum(locales).catch("en"),
});

contact.post("/contact", async (c) => {
  const parsed = body.safeParse(await c.req.json().catch(() => null));
  if (!parsed.success) return c.json({ error: "invalid_request" }, 400);
  const { name, email, message, website, locale } = parsed.data;
  if (website) return c.body(null, 204); // a bot filled the hidden field
  await enforceRateLimit(c, "contact", email);
  try {
    await sendContactMessage({ email, name: name.replace(/[\r\n<>]/g, " "), text: message, locale });
  } catch (err) {
    console.error("contact form email failed", err);
    return c.json({ error: "send_failed" }, 502);
  }
  return c.body(null, 204);
});
