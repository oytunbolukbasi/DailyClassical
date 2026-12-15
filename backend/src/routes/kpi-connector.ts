import { createHash, randomUUID } from "node:crypto";
import { type Context, Hono } from "hono";
import { html } from "hono/html";
import { jwtVerify, SignJWT } from "jose";
import { sql } from "../db/client.js";
import { env } from "../env.js";
import { enforceRateLimit } from "../lib/rate-limit.js";
import { isAdmin, kpiQuery, lifetimeSold, loadDau, loginView, page, salesQuery, sessionEmail, TZ, todayIn } from "./admin.js";

/**
 * A custom connector for Claude (remote MCP server, POST /mcp) with one read-only tool: the Panel's
 * KPIs as plain totals, for the founder's iPhone widget. No names, emails or install ids leave here.
 *
 * Claude signs in with OAuth 2.1 (public client, PKCE S256): /mcp answers 401, Claude reads the two
 * /.well-known documents, registers, and opens /admin/connect, where an admin signs in with the usual
 * emailed code and allows it. Every token is a signed JWT, so nothing is stored. Taking an address
 * out of ADMIN_EMAILS cuts its connections at the next call.
 */
export const kpiConnector = new Hono();

/** The only places a sign-in may return to. */
const REDIRECTS = ["https://claude.ai/api/mcp/auth_callback", "https://claude.com/api/mcp/auth_callback"];
const CLIENT_ID = "claude";
const SCOPES = ["kpi:read", "offline_access"];
const ACCESS_S = 3600, REFRESH_S = 90 * 86_400, CODE_S = 120;
const PROTOCOLS = ["2025-11-25", "2025-06-18", "2025-03-26"];
const secret = new TextEncoder().encode(env.JWT_SECRET);

const origin = (c: Context) => (env.NODE_ENV === "production" ? "https://www.dailyclassical.co" : new URL(c.req.url).origin);
const resourceUrl = (c: Context) => `${origin(c)}/mcp`;

const PATHS = ["/mcp", "/mcp/*", "/admin/connect", "/.well-known/oauth-protected-resource", "/.well-known/oauth-protected-resource/mcp", "/.well-known/oauth-authorization-server"];
for (const path of PATHS) {
  kpiConnector.use(path, async (c, next) => {
    if (env.ADMIN_EMAILS.length === 0) return c.json({ error: "not_found" }, 404);
    await next();
    c.header("Cache-Control", "no-store");
  });
}

// ---- Discovery and registration ----

for (const path of ["/.well-known/oauth-protected-resource", "/.well-known/oauth-protected-resource/mcp"]) {
  kpiConnector.get(path, (c) => c.json({
    resource: resourceUrl(c), authorization_servers: [origin(c)], scopes_supported: ["kpi:read"],
    bearer_methods_supported: ["header"], resource_name: "DailyClassical KPI",
  }));
}

kpiConnector.get("/.well-known/oauth-authorization-server", (c) => c.json({
  issuer: origin(c),
  authorization_endpoint: `${origin(c)}/admin/connect`,
  token_endpoint: `${origin(c)}/mcp/token`,
  registration_endpoint: `${origin(c)}/mcp/register`,
  response_types_supported: ["code"],
  grant_types_supported: ["authorization_code", "refresh_token"],
  token_endpoint_auth_methods_supported: ["none"],
  code_challenge_methods_supported: ["S256"],
  scopes_supported: SCOPES,
}));

/** Claude is the only client, so registration stores nothing and always answers the same client. */
kpiConnector.post("/mcp/register", async (c) => {
  await enforceRateLimit(c, "kpiConnector");
  const body = await c.req.json().catch(() => null) as { redirect_uris?: unknown } | null;
  const uris = body?.redirect_uris;
  if (!Array.isArray(uris) || uris.length === 0 || !uris.every((u) => REDIRECTS.includes(u))) return c.json({ error: "invalid_redirect_uri" }, 400);
  return c.json({
    client_id: CLIENT_ID, client_name: "Claude", redirect_uris: uris, token_endpoint_auth_method: "none",
    grant_types: ["authorization_code", "refresh_token"], response_types: ["code"],
  }, 201);
});

// ---- Consent (under /admin, where the session cookie lives) ----

type Ask = Record<"client_id" | "redirect_uri" | "response_type" | "code_challenge" | "code_challenge_method" | "state" | "scope" | "resource", string>;
const ASK_KEYS = ["client_id", "redirect_uri", "response_type", "code_challenge", "code_challenge_method", "state", "scope", "resource"] as const;
const askOf = (get: (k: string) => unknown) =>
  Object.fromEntries(ASK_KEYS.map((k) => { const v = get(k); return [k, typeof v === "string" ? v : ""]; })) as Ask;

const back = (ask: Ask, params: Record<string, string>) => {
  const url = new URL(ask.redirect_uri);
  for (const [k, v] of Object.entries({ ...params, ...(ask.state ? { state: ask.state } : {}) })) url.searchParams.set(k, v);
  return url.toString();
};

/** An unknown client or return address never redirects; other mistakes are reported to Claude. */
function refusal(c: Context, ask: Ask) {
  if (ask.client_id !== CLIENT_ID || !REDIRECTS.includes(ask.redirect_uri)) {
    return c.html(page("Bağlantı", html`<main class="narrow"><h1>Bağlantı kurulamadı</h1><p class="m">Bu istek Claude'dan gelmiyor. Bağlantıyı Claude ayarlarından yeniden başlatın.</p></main>`), 400);
  }
  if (ask.response_type !== "code") return c.redirect(back(ask, { error: "unsupported_response_type" }), 303);
  if (ask.code_challenge_method !== "S256" || !/^[\w-]{43}$/.test(ask.code_challenge)) return c.redirect(back(ask, { error: "invalid_request" }), 303);
  if (ask.resource && ask.resource !== resourceUrl(c)) return c.redirect(back(ask, { error: "invalid_target" }), 303);
  return null;
}

kpiConnector.get("/admin/connect", async (c) => {
  const ask = askOf((k) => c.req.query(k));
  const refused = refusal(c, ask);
  if (refused) return refused;
  const email = await sessionEmail(c);
  if (!email) return c.html(page("Giriş", loginView(undefined, `/admin/connect?${new URLSearchParams(ask)}`)));
  return c.html(page("Bağlantı", html`<main class="narrow">
    <a class="wordmark" href="/admin" lang="en" style="margin-bottom:28px"><span class="icon" aria-hidden="true">d</span><span>DailyClassical</span></a>
    <h1>Claude'a izin verin</h1>
    <p class="m">Claude, paneldeki toplam sayıları okuyabilecek: DAU, WAU, MAU, Stickiness, toplam kullanıcı, Premium, okuma ve quiz sayıları. Kişi ya da e-posta bilgisi görmez, hiçbir şeyi değiştiremez.</p>
    <form method="post" action="/admin/connect" class="stack">
      ${ASK_KEYS.map((k) => html`<input type="hidden" name="${k}" value="${ask[k]}">`)}
      <button class="primary" name="choice" value="allow">İzin ver</button>
      <button class="link" name="choice" value="deny">Vazgeç</button>
    </form>
    <p class="m small">${email} olarak giriş yapıldı.</p></main>`));
});

kpiConnector.post("/admin/connect", async (c) => {
  const form = await c.req.parseBody();
  const ask = askOf((k) => form[k]);
  const refused = refusal(c, ask);
  if (refused) return refused;
  // The session cookie is SameSite=Lax, so another site's form arrives here without it.
  const email = await sessionEmail(c);
  if (!email) return c.html(page("Giriş", loginView(undefined, `/admin/connect?${new URLSearchParams(ask)}`)), 401);
  if (form.choice !== "allow") return c.redirect(back(ask, { error: "access_denied" }), 303);
  const code = await sign(c, "code", email, CODE_S, { challenge: ask.code_challenge, redirect: ask.redirect_uri });
  return c.redirect(back(ask, { code }), 303);
});

// ---- Tokens ----

type Use = "access" | "refresh" | "code";
/** The access token is for the /mcp address itself; the other two can't be used there. */
const audience = (c: Context, use: Use) => (use === "access" ? resourceUrl(c) : `${resourceUrl(c)}#${use}`);

const sign = (c: Context, use: Use, email: string, seconds: number, claims: Record<string, string> = {}) =>
  new SignJWT(claims).setProtectedHeader({ alg: "HS256" }).setIssuer(origin(c)).setSubject(email).setAudience(audience(c, use))
    .setJti(randomUUID()).setIssuedAt().setExpirationTime(`${seconds}s`).sign(secret);

async function verify(c: Context, use: Use, token: string) {
  try {
    const { payload } = await jwtVerify<{ challenge?: string; redirect?: string }>(token, secret, { algorithms: ["HS256"], issuer: origin(c), audience: audience(c, use) });
    return payload.sub && isAdmin(payload.sub) ? { ...payload, sub: payload.sub } : null;
  } catch {
    return null;
  }
}

/** Codes work once. They live two minutes and need Claude's PKCE verifier, so one instance's memory is enough. */
const usedCodes = new Map<string, number>();
function firstUse(jti: string): boolean {
  const now = Date.now();
  for (const [id, until] of usedCodes) if (until < now) usedCodes.delete(id);
  if (usedCodes.has(jti)) return false;
  usedCodes.set(jti, now + CODE_S * 1000);
  return true;
}

kpiConnector.post("/mcp/token", async (c) => {
  await enforceRateLimit(c, "kpiConnector");
  const form = await c.req.parseBody();
  const field = (k: string) => (typeof form[k] === "string" ? (form[k] as string) : "");
  if (field("client_id") && field("client_id") !== CLIENT_ID) return c.json({ error: "invalid_client" }, 401);
  if (field("resource") && field("resource") !== resourceUrl(c)) return c.json({ error: "invalid_target" }, 400);
  let email: string | null = null;
  if (field("grant_type") === "authorization_code") {
    const code = await verify(c, "code", field("code"));
    const challenge = createHash("sha256").update(field("code_verifier")).digest("base64url");
    if (code && code.challenge === challenge && code.redirect === field("redirect_uri") && firstUse(code.jti!)) email = code.sub;
  } else if (field("grant_type") === "refresh_token") {
    email = (await verify(c, "refresh", field("refresh_token")))?.sub ?? null;
  } else {
    return c.json({ error: "unsupported_grant_type" }, 400);
  }
  if (!email) return c.json({ error: "invalid_grant" }, 400);
  return c.json({
    access_token: await sign(c, "access", email, ACCESS_S), token_type: "Bearer", expires_in: ACCESS_S,
    refresh_token: await sign(c, "refresh", email, REFRESH_S), scope: "kpi:read",
  });
});

// ---- MCP ----

/** Same numbers as the Panel's tiles; `dau` is one count a day, oldest first, the last one is today. */
async function loadKpis() {
  const today = todayIn(TZ);
  const [[kpi], [sales], dau, [week]] = await Promise.all([
    kpiQuery(today), salesQuery(), loadDau({ preset: "1m" }),
    sql<{ quiz: number; seruven: number }[]>`select
      (select coalesce(sum(a.completes), 0) from quiz_activity a join app_installs i using (install_id)
        where not i.is_test and a.kind = 'daily' and a.day > ${today}::date - 7)::int as quiz,
      (select coalesce(sum(a.completes), 0) from story_activity a join app_installs i using (install_id)
        where not i.is_test and a.day > ${today}::date - 7)::int as seruven`,
  ]);
  return {
    at: new Date().toISOString(), dau: dau.series.map((d) => d.n), dauAvg: Math.round((kpi!.avg_dau_30 ?? 0) * 10) / 10,
    wau: kpi!.wau, mau: kpi!.mau, users: kpi!.installs, newUsers: kpi!.new_7d,
    lifetime: lifetimeSold(sales!), monthly: sales!.monthly_active,
    reads: kpi!.opens_7d, quiz: week!.quiz, seruven: week!.seruven,
  };
}

const TOOL = {
  name: "get_kpis",
  title: "DailyClassical KPIs",
  description: "DailyClassical's current app totals: daily active users for the last 30 days (dau, oldest first, the last one is today so far), the average of those days (dauAvg), weekly and monthly active users (wau, mau), all users and new ones in 7 days (users, newUsers), lifetime purchases and active monthly subscriptions (lifetime, monthly), and piece opens, solved daily quizzes and finished composer stories in the last 7 days (reads, quiz, seruven). Stickiness is dauAvg / mau.",
  inputSchema: { type: "object", properties: {}, additionalProperties: false },
  annotations: { title: "DailyClassical KPIs", readOnlyHint: true, destructiveHint: false, idempotentHint: true, openWorldHint: false },
};

type Rpc = { jsonrpc?: string; id?: string | number | null; method?: string; params?: { name?: string; protocolVersion?: string } };

/** Stateless Streamable HTTP: one JSON answer per POST, no sessions and no server-sent stream. */
kpiConnector.all("/mcp", async (c) => {
  const bearer = /^Bearer (.+)$/i.exec(c.req.header("authorization") ?? "")?.[1];
  if (!bearer || !(await verify(c, "access", bearer))) {
    c.header("WWW-Authenticate", `Bearer ${bearer ? 'error="invalid_token", ' : ""}resource_metadata="${origin(c)}/.well-known/oauth-protected-resource/mcp", scope="kpi:read"`);
    return c.json({ error: "unauthorized" }, 401);
  }
  if (c.req.method !== "POST") {
    c.header("Allow", "POST");
    return c.json({ error: "method_not_allowed" }, 405);
  }
  const fail = (id: Rpc["id"], code: number, message: string, status: 200 | 400 = 200) => c.json({ jsonrpc: "2.0", id: id ?? null, error: { code, message } }, status);
  let msg: Rpc;
  try { msg = await c.req.json(); } catch { return fail(null, -32700, "Parse error", 400); }
  if (!msg || typeof msg !== "object" || Array.isArray(msg) || msg.jsonrpc !== "2.0") return fail(null, -32600, "Invalid Request", 400);
  if (msg.id === undefined || msg.id === null) return c.body(null, 202); // a notification
  const ok = (result: unknown) => c.json({ jsonrpc: "2.0", id: msg.id, result });
  switch (msg.method) {
    case "initialize":
      return ok({
        protocolVersion: PROTOCOLS.includes(msg.params?.protocolVersion ?? "") ? msg.params!.protocolVersion : PROTOCOLS[0],
        capabilities: { tools: {} }, serverInfo: { name: "dailyclassical-kpi", title: "DailyClassical KPI", version: "1.0.0" },
      });
    case "ping": return ok({});
    case "tools/list": return ok({ tools: [TOOL] });
    case "tools/call": {
      if (msg.params?.name !== TOOL.name) return fail(msg.id, -32602, "Unknown tool");
      try {
        const kpis = await loadKpis();
        return ok({ content: [{ type: "text", text: JSON.stringify(kpis) }], structuredContent: kpis });
      } catch (e) {
        console.error("kpi connector", e);
        return ok({ content: [{ type: "text", text: "The numbers could not be read just now." }], isError: true });
      }
    }
    default: return fail(msg.id, -32601, "Method not found");
  }
});
