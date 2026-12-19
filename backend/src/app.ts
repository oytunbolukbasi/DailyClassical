import { fileURLToPath } from "node:url";
import { serveStatic } from "@hono/node-server/serve-static";
import { type Context, Hono } from "hono";
import { bodyLimit } from "hono/body-limit";
import { compress } from "hono/compress";
import { HTTPException } from "hono/http-exception";
import { logger } from "hono/logger";
import { secureHeaders } from "hono/secure-headers";
import { sql } from "./db/client.js";
import { appleStatus } from "./lib/apple.js";
import { redactRequestLine } from "./lib/request-log.js";
import { account } from "./routes/account.js";
import { admin } from "./routes/admin.js";
import { adminMessages } from "./routes/admin-messages.js";
import { adminTimings, timingsExport } from "./routes/admin-timings.js";
import { appLink } from "./routes/app-link.js";
import { attribution } from "./routes/attribution.js";
import { config } from "./routes/config.js";
import { content } from "./routes/content.js";
import { diagnostics } from "./routes/diagnostics.js";
import { events } from "./routes/events.js";
import { kpiConnector } from "./routes/kpi-connector.js";
import { legal } from "./routes/legal.js";
import { contact } from "./routes/contact.js";
import { paths } from "./routes/paths.js";
import { push } from "./routes/push.js";
import { quiz } from "./routes/quiz.js";
import { resetPage } from "./routes/reset-page.js";
import { revenuecat } from "./routes/revenuecat.js";
import { seruven } from "./routes/seruven.js";
import { site } from "./routes/site.js";

export const app = new Hono();

app.use("*", logger((line) => console.log(redactRequestLine(line))), secureHeaders());

/**
 * Request bodies are read whole into memory, mostly before any rate limit, so cap them up front.
 * The largest legitimate bodies: MetricKit reports (routes/diagnostics.ts, up to 300,000 characters);
 * everything else stays well under 64 KB (an events batch of 100 is ~25 KB, the contact form 5,000
 * characters, RevenueCat webhooks are cut at 50,000).
 */
export const MAX_BODY_BYTES = 64 * 1024;
export const MAX_DIAGNOSTICS_BODY_BYTES = 512 * 1024;
const tooLarge = { onError: (c: Context) => c.json({ error: "too_large" }, 413) };
const defaultBodyLimit = bodyLimit({ maxSize: MAX_BODY_BYTES, ...tooLarge });
const diagnosticsBodyLimit = bodyLimit({ maxSize: MAX_DIAGNOSTICS_BODY_BYTES, ...tooLarge });
app.use("*", (c, next) => (c.req.path === "/v1/diagnostics" ? diagnosticsBodyLimit : defaultBodyLimit)(c, next));

// The bare domain (dailyclassical.co) points here so Apple can deliver ad attribution copies to
// /.well-known/... (routes/attribution.ts), which it only sends to the registrable domain. Pages
// keep their address on www, as with the registrar's forwarding before.
app.use("*", async (c, next) => {
  const host = (c.req.header("host") ?? "").toLowerCase().split(":")[0];
  if (host === "dailyclassical.co" && (c.req.method === "GET" || c.req.method === "HEAD") && !c.req.path.startsWith("/.well-known/")
      && c.req.path !== "/app") {  // the shared link (routes/app-link.ts) goes straight to the App Store
    const url = new URL(c.req.url);
    return c.redirect(`https://www.dailyclassical.co${url.pathname}${url.search}`, 301);
  }
  await next();
});

app.get("/health", async (c) => {
  await sql`select 1`;
  // Sign in with Apple configuration (lib/apple.ts): status words only, never the key.
  return c.json({ ok: true, appleSignIn: await appleStatus() });
});

// Optimized painting/portrait HEICs (scripts/optimize-images.ts). URLs carry ?v=<hash>, so they never change.
// The admin pages are large server-rendered HTML (the Panel ~400 KB): gzip them.
app.use("/admin", compress());
app.use("/admin/*", compress());
app.use("/images/*", async (c, next) => {
  await next();
  if ((c.res.status === 200 || c.res.status === 206) && /\.(heic|jpg)$/.test(c.req.path)) {
    c.res.headers.set("Cache-Control", "public, max-age=31536000, immutable");
    if (c.req.path.endsWith(".heic")) c.res.headers.set("Content-Type", "image/heic");  // not in hono's mime table
  }
}, serveStatic({ root: fileURLToPath(new URL("../public", import.meta.url)) }));

app.route("/v1", config);
app.route("/v1", content);
app.route("/v1", quiz);
app.route("/v1", seruven);
app.route("/v1", paths);
app.route("/v1", account);
app.route("/v1", events);
app.route("/v1", diagnostics);
app.route("/v1", revenuecat);
app.route("/v1", push);
app.route("/v1", timingsExport);
// Target of the password reset email (no website yet); outside /v1 because it is a web page.
app.route("/", attribution);
app.route("/", resetPage);
app.route("/", legal);
app.route("/", contact);
app.route("/", kpiConnector);
app.route("/", adminMessages);
app.route("/", adminTimings);
app.route("/", admin);
app.route("/", appLink);
app.route("/", site);

app.notFound((c) => c.json({ error: "not_found" }, 404));
app.onError((err, c) => {
  if (err instanceof HTTPException) return c.json({ error: err.message }, err.status);
  console.error(err);
  return c.json({ error: "internal" }, 500);
});
