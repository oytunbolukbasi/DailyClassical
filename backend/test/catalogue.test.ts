import assert from "node:assert/strict";
import { test } from "node:test";
import { Hono } from "hono";

process.env.JWT_SECRET ??= "test-secret-test-secret-test-secret-123";
process.env.DATABASE_URL ??= "postgres://user:pass@localhost:5432/none";
const { catalogueRoutes, content } = await import("../src/routes/content.js");
const { mergeCatalogue } = await import("../src/content/repository.js");

const TESTER = "6f1c2b3a-4d5e-4f60-8a7b-9c0d1e2f3a4b";
const STRANGER = "0a1b2c3d-4e5f-4a6b-8c7d-8e9f0a1b2c3d";

/** The catalogue routes with stubbed data; `checked` records which install ids reached the gate. */
function stubbed() {
  const checked: string[] = [];
  const routes = catalogueRoutes({
    isTestInstall: async (id) => { checked.push(id); return id === TESTER; },
    list: async (locale, day) => [{ id: "published", publishDate: day, locale }, { id: "unscheduled", publishDate: null, locale }],
    piece: async (id, locale) => (id === "missing" ? null : { id, locale }),
  });
  return { routes, checked };
}

const assertPrivate = (res: Response) => {
  assert.equal(res.headers.get("cache-control"), "private, no-store");
  assert.match(res.headers.get("vary") ?? "", /X-Install-Id/);
};

test("a verified test device gets every piece, scheduled or not, never cacheable", async () => {
  const { routes } = stubbed();
  const res = await routes.request("/catalogue?date=2026-12-04&locale=de", { headers: { "X-Install-Id": TESTER } });
  assert.equal(res.status, 200);
  assertPrivate(res);
  assert.deepEqual(await res.json(), {
    pieces: [{ id: "published", publishDate: "2026-12-04", locale: "de" }, { id: "unscheduled", publishDate: null, locale: "de" }],
  });
  const piece = await routes.request("/catalogue/unscheduled", { headers: { "X-Install-Id": TESTER, "Accept-Language": "tr-TR" } });
  assert.equal(piece.status, 200);
  assertPrivate(piece);
  assert.deepEqual(await piece.json(), { id: "unscheduled", locale: "tr" });
  const missing = await routes.request("/catalogue/missing", { headers: { "X-Install-Id": TESTER } });
  assert.equal(missing.status, 404);
  assertPrivate(missing);
});

test("the install id is compared in lower case", async () => {
  const { routes, checked } = stubbed();
  const res = await routes.request("/catalogue", { headers: { "X-Install-Id": TESTER.toUpperCase() } });
  assert.equal(res.status, 200);
  assert.deepEqual(checked, [TESTER]);
});

test("other installs are refused: no header, a malformed id or one that is not a verified test device", async () => {
  const { routes, checked } = stubbed();
  for (const [path, headers] of [
    ["/catalogue", {}],
    ["/catalogue/some-piece", {}],
    ["/catalogue", { "X-Install-Id": "true" }],
    ["/catalogue", { "X-Install-Id": STRANGER }],
    ["/catalogue/some-piece", { "X-Install-Id": STRANGER }],
  ] as const) {
    const res = await routes.request(path, { headers });
    assert.equal(res.status, 403, `${path} ${JSON.stringify(headers)}`);
    assertPrivate(res);
    assert.deepEqual(await res.json(), { error: "not_test_device" });
  }
  // A malformed id never reaches the database.
  assert.deepEqual(checked, [STRANGER, STRANGER]);
});

test("mounted like the API (/v1), the catalogue is not marked public by the content cache middleware", async () => {
  const app = new Hono().route("/v1", content);
  for (const path of ["/v1/catalogue", "/v1/catalogue/some-piece"]) {
    const res = await app.request(path);  // no install id: refused before any database query
    assert.equal(res.status, 403);
    assertPrivate(res);
    assert.doesNotMatch(res.headers.get("cache-control") ?? "", /public|max-age/);
  }
});

test("catalogue order: published pieces as listed, then the rest without a publish date, each once", () => {
  const published = [{ id: "b", publishDate: "2026-12-04" }, { id: "a", publishDate: "2026-12-01" }];
  const all = [{ id: "a" }, { id: "c" }, { id: "b" }, { id: "d" }];
  assert.deepEqual(mergeCatalogue(published, all), [
    { id: "b", publishDate: "2026-12-04" }, { id: "a", publishDate: "2026-12-01" },
    { id: "c", publishDate: null }, { id: "d", publishDate: null },
  ]);
});
