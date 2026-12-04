import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import { test } from "node:test";
import { renderMarkdown } from "../src/lib/markdown.js";

test("markdown subset: headings, lists, bold, links; HTML in the source is escaped", () => {
  const html = renderMarkdown("# Title\n\nA **bold** [link](https://example.com) <script>\n\n- one\n- two\n\n## Next");
  assert.match(html, /<h1>Title<\/h1>/);
  assert.match(html, /<strong>bold<\/strong> <a href="https:\/\/example.com">link<\/a> &lt;script&gt;/);
  assert.match(html, /<ul><li>one<\/li><li>two<\/li><\/ul>/);
  assert.match(html, /<h2>Next<\/h2>/);
  assert.doesNotMatch(renderMarkdown("[x](javascript:alert(1))"), /href=/);
  assert.match(renderMarkdown("[t](/terms?locale=en)"), /<a href="\/terms\?locale=en">t<\/a>/);
  assert.doesNotMatch(renderMarkdown("[x](//evil.example)"), /href=/);
});

test("a line ending in two spaces breaks the line; other line ends join the paragraph", () => {
  assert.equal(renderMarkdown("Name  \nStreet 1\nCity"), "<p>Name<br>Street 1 City</p>");
});

test("legal pages exist in every language with the same sections", () => {
  for (const page of ["terms", "privacy", "support", "imprint"]) {
    const sections = (locale: string) =>
      readFileSync(new URL(`../legal/${page}.${locale}.md`, import.meta.url), "utf8").match(/^## /gm)?.length;
    assert.ok(sections("en")! >= (page === "imprint" ? 3 : 6));
    assert.equal(sections("tr"), sections("en"));
    assert.equal(sections("de"), sections("en"));
  }
});

test("the legal routes serve both pages in the requested language", async () => {
  const { legal } = await import("../src/routes/legal.js");
  const tr = await legal.request("/privacy?locale=tr");
  assert.equal(tr.status, 200);
  assert.match(await tr.text(), /<h1>Gizlilik Politikası<\/h1>/);
  const en = await legal.request("/terms", { headers: { "Accept-Language": "en-GB" } });
  assert.match(await en.text(), /<h1>Terms of Use<\/h1>/);
  const support = await legal.request("/support?locale=tr");
  assert.match(await support.text(), /<h1>Destek<\/h1>[\s\S]*hello@dailyclassical\.co/);
});

test("the legal notice is served in German at /impressum and names who is responsible", async () => {
  const { legal } = await import("../src/routes/legal.js");
  const short = await legal.request("/impressum");
  assert.equal(short.status, 301);
  assert.equal(short.headers.get("location"), "/imprint?locale=de");
  const de = await (await legal.request("/imprint?locale=de")).text();
  assert.match(de, /<h1>Impressum<\/h1>[\s\S]*§ 5 Digitale-Dienste-Gesetz[\s\S]*hello@dailyclassical\.co[\s\S]*<a href="\/contact\?locale=de">/);
  assert.match(await (await legal.request("/privacy?locale=de")).text(), /<h2>Verantwortlicher<\/h2>/);
});
