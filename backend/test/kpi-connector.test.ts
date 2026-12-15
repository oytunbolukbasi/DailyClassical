import assert from "node:assert/strict";
import { createHash } from "node:crypto";
import { test } from "node:test";
import { SignJWT } from "jose";

process.env.ADMIN_EMAILS ??= "admin@example.com";
process.env.JWT_SECRET ??= "test-secret-test-secret-test-secret-123";
process.env.DATABASE_URL ??= "postgres://user:pass@localhost:5432/none";
const { kpiConnector } = await import("../src/routes/kpi-connector.js");
const { safeNext } = await import("../src/routes/admin.js");

const BASE = "http://localhost", CALLBACK = "https://claude.ai/api/mcp/auth_callback";
const email = process.env.ADMIN_EMAILS!.split(",")[0]!;
const key = new TextEncoder().encode(process.env.JWT_SECRET);
const verifier = "v".repeat(50), challenge = createHash("sha256").update(verifier).digest("base64url");
const ask = { client_id: "claude", redirect_uri: CALLBACK, response_type: "code", code_challenge: challenge, code_challenge_method: "S256", state: "s t&1", scope: "kpi:read", resource: `${BASE}/mcp` };
const cookie = async (who = email) => `dc_admin=${await new SignJWT({}).setProtectedHeader({ alg: "HS256" }).setSubject(who).setAudience("dailyclassical-admin").setIssuedAt().setExpirationTime("1h").sign(key)}`;
const post = (path: string, body: Record<string, string>, headers: Record<string, string> = {}) =>
  kpiConnector.request(`${BASE}${path}`, { method: "POST", body: new URLSearchParams(body), headers });
const allow = async () => new URL((await post("/admin/connect", { ...ask, choice: "allow" }, { cookie: await cookie() })).headers.get("location")!);
const exchange = (code: string, over: Record<string, string> = {}) =>
  post("/mcp/token", { grant_type: "authorization_code", code, code_verifier: verifier, redirect_uri: CALLBACK, client_id: "claude", ...over });
const rpc = (token: string, body: unknown) =>
  kpiConnector.request(`${BASE}/mcp`, { method: "POST", body: JSON.stringify(body), headers: { authorization: `Bearer ${token}`, "content-type": "application/json" } });

test("without a token: 401 that points at the metadata, which names this address", async () => {
  const res = await kpiConnector.request(`${BASE}/mcp`, { method: "POST" });
  assert.equal(res.status, 401);
  const url = /resource_metadata="([^"]+)"/.exec(res.headers.get("www-authenticate") ?? "")![1]!;
  const meta = await (await kpiConnector.request(url)).json() as { resource: string; authorization_servers: string[] };
  assert.equal(meta.resource, `${BASE}/mcp`);
  const as = await (await kpiConnector.request(`${meta.authorization_servers[0]}/.well-known/oauth-authorization-server`)).json() as Record<string, unknown>;
  assert.equal(as.issuer, BASE);
  assert.deepEqual(as.code_challenge_methods_supported, ["S256"]);
});

test("only Claude's return address registers or signs in", async () => {
  const register = (uris: string[]) => kpiConnector.request(`${BASE}/mcp/register`, { method: "POST", body: JSON.stringify({ redirect_uris: uris }), headers: { "content-type": "application/json" } });
  assert.equal((await register([CALLBACK])).status, 201);
  assert.equal((await register([CALLBACK, "https://evil.example/cb"])).status, 400);
  const res = await kpiConnector.request(`${BASE}/admin/connect?${new URLSearchParams({ ...ask, redirect_uri: "https://evil.example/cb" })}`, { headers: { cookie: await cookie() } });
  assert.equal(res.status, 400);
  assert.equal(res.headers.get("location"), null);
});

test("consent needs an admin session, and a person's choice", async () => {
  const signedOut = await kpiConnector.request(`${BASE}/admin/connect?${new URLSearchParams(ask)}`);
  assert.match(await signedOut.text(), /name="next" value="\/admin\/connect\?/);
  assert.equal((await post("/admin/connect", { ...ask, choice: "allow" })).status, 401);
  assert.equal((await post("/admin/connect", { ...ask, choice: "allow" }, { cookie: await cookie("someone@example.org") })).status, 401);
  const denied = new URL((await post("/admin/connect", ask, { cookie: await cookie() })).headers.get("location")!);
  assert.equal(denied.searchParams.get("error"), "access_denied");
  assert.equal(denied.searchParams.get("code"), null);
});

test("a code works once, with its verifier and address; its tokens open /mcp and refresh", async () => {
  const url = await allow();
  assert.equal(url.origin + url.pathname, CALLBACK);
  assert.equal(url.searchParams.get("state"), ask.state);
  const code = url.searchParams.get("code")!;
  assert.equal((await exchange(code, { code_verifier: "x".repeat(50) })).status, 400);
  assert.equal((await exchange(code, { redirect_uri: "https://claude.com/api/mcp/auth_callback" })).status, 400);
  const tokens = await (await exchange(code)).json() as { access_token: string; refresh_token: string };
  assert.deepEqual(await (await exchange(code)).json(), { error: "invalid_grant" });
  assert.equal((await rpc(tokens.access_token, { jsonrpc: "2.0", id: 1, method: "ping" })).status, 200);
  const fresh = await post("/mcp/token", { grant_type: "refresh_token", refresh_token: tokens.refresh_token });
  assert.equal(fresh.status, 200);
  // No token stands in for another kind, nor the Panel's cookie for any.
  for (const wrong of [tokens.refresh_token, code, (await cookie()).slice("dc_admin=".length)]) assert.equal((await rpc(wrong, {})).status, 401);
  assert.equal((await post("/mcp/token", { grant_type: "refresh_token", refresh_token: tokens.access_token })).status, 400);
});

test("MCP: handshake, one read-only tool, notifications and unknown methods", async () => {
  const { access_token: t } = await (await exchange((await allow()).searchParams.get("code")!)).json() as { access_token: string };
  const call = async (body: unknown) => (await rpc(t, body)).json() as Promise<any>;
  assert.equal((await call({ jsonrpc: "2.0", id: 0, method: "initialize", params: { protocolVersion: "2025-06-18" } })).result.protocolVersion, "2025-06-18");
  assert.equal((await rpc(t, { jsonrpc: "2.0", method: "notifications/initialized" })).status, 202);
  const { tools } = (await call({ jsonrpc: "2.0", id: 1, method: "tools/list" })).result;
  assert.deepEqual(tools.map((x: any) => [x.name, x.annotations.readOnlyHint]), [["get_kpis", true]]);
  assert.equal((await call({ jsonrpc: "2.0", id: 2, method: "nope" })).error.code, -32601);
  assert.equal((await call({ jsonrpc: "2.0", id: 3, method: "tools/call", params: { name: "other" } })).error.code, -32602);
  assert.equal((await kpiConnector.request(`${BASE}/mcp`, { headers: { authorization: `Bearer ${t}` } })).status, 405);
});

test("sign-in continues only to the consent page", () => {
  assert.equal(safeNext("/admin/connect?a=1"), "/admin/connect?a=1");
  for (const bad of ["https://evil.example", "//evil.example", "/admin/connect?a=1\r\nX: y", "/admin", undefined]) assert.equal(safeNext(bad), "");
});
