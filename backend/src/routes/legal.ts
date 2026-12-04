import { existsSync, readFileSync } from "node:fs";
import { fileURLToPath } from "node:url";
import { Hono } from "hono";
import { type Locale, locales } from "../db/schema.js";
import { requestLocale } from "../lib/locale.js";
import { renderMarkdown } from "../lib/markdown.js";

/**
 * GET /terms, /privacy, /support and /imprint (?locale=tr, else Accept-Language): the Terms of Use,
 * Privacy Policy, support page and legal notice (Impressum, § 5 DDG; /impressum opens it in German), written in backend/legal/<page>.<locale>.md. The app opens them in an
 * in-app browser; App Store Connect links to /privacy (privacy URL) and /support (support URL).
 * Served on dailyclassical.co (and api.dailyclassical.co, which the app still links to).
 */
export const legal = new Hono();

const pages = ["terms", "privacy", "support", "imprint"] as const;
type Page = (typeof pages)[number];

const path = (page: Page, locale: Locale) => fileURLToPath(new URL(`../../legal/${page}.${locale}.md`, import.meta.url));
/** A page not yet translated is served in English (the language links still offer every language). */
const read = (page: Page, locale: Locale) => readFileSync(existsSync(path(page, locale)) ? path(page, locale) : path(page, "en"), "utf8");

const languageNames: Record<Locale, string> = { en: "English", tr: "Türkçe", de: "Deutsch" };

export function renderLegalPage(page: Page, locale: Locale, markdown: string): string {
  const body = renderMarkdown(markdown);
  const heading = markdown.match(/^#\s+(.*)$/m)?.[1];
  const title = heading ? `${heading} · DailyClassical` : "DailyClassical";
  const links = locales.filter((l) => l !== locale)
    .map((l) => `<a href="/${page}?locale=${l}" hreflang="${l}" lang="${l}">${languageNames[l]}</a>`).join(" · ");
  return `<!doctype html>
<html lang="${locale}">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>${title}</title>
<style>
:root{--bg:#F5F2EC;--surface:#FFFFFF;--ink:#1E1B17;--ink2:#5E5852;--ink3:#8A837B;--rule:rgba(30,27,23,.12);--accent:#6B4A2B;color-scheme:light dark}
@media (prefers-color-scheme:dark){:root{--bg:#111010;--surface:#1C1A18;--ink:#F0EBE3;--ink2:#B3ABA1;--ink3:#7D766E;--rule:rgba(240,235,227,.12);--accent:#D4AE84}}
*{box-sizing:border-box}
body{margin:0;background:var(--bg);color:var(--ink);font:16px/1.6 -apple-system,BlinkMacSystemFont,"Segoe UI",Helvetica,Arial,sans-serif;-webkit-text-size-adjust:100%}
main{max-width:640px;margin:0 auto;padding:40px 24px 64px}
.top{display:flex;justify-content:space-between;align-items:baseline;margin:0 0 28px}
.top .brand{font-size:12px;font-weight:600;letter-spacing:.1em;text-transform:uppercase;color:var(--ink2);text-decoration:none}
.top a{font-size:14px}
.langs{font-size:14px;color:var(--ink3)}
h1{font:500 32px/1.15 Literata,Georgia,"Times New Roman",serif;letter-spacing:-.01em;margin:0 0 6px}
h1+p{font-size:13px;color:var(--ink3);margin:0 0 28px}
h2{font:500 21px/1.25 Literata,Georgia,"Times New Roman",serif;margin:36px 0 10px;padding-top:24px;border-top:.5px solid var(--rule)}
p,li{color:var(--ink2)}
p{margin:0 0 14px}
ul{margin:0 0 14px;padding-left:20px}
li{margin:0 0 6px}
strong{color:var(--ink);font-weight:600}
a{color:var(--accent);text-decoration-thickness:.5px;text-underline-offset:2px}
</style>
</head>
<body>
<main>
<div class="top"><a class="brand" lang="en" href="/?locale=${locale}">DailyClassical</a><span class="langs">${links}</span></div>
${body}
</main>
</body>
</html>`;
}

/** Rendered once at startup: the texts only change with a deploy. */
const rendered = Object.fromEntries(
  pages.flatMap((page) => locales.map((locale) => [`${page}.${locale}`, renderLegalPage(page, locale, read(page, locale))])),
);

legal.get("/impressum", (c) => c.redirect("/imprint?locale=de", 301));

for (const page of pages) {
  legal.get(`/${page}`, (c) => {
    c.header("Cache-Control", "public, max-age=3600");
    return c.html(rendered[`${page}.${requestLocale(c)}`]!);
  });
}
