import { type Context, Hono, type Next } from "hono";
import { HTTPException } from "hono/http-exception";
import { z } from "zod";
import { getPiece, listCatalogue, listComposers, listGlossary, listPublishedPieces, pieceIdForDay, scheduleUntil, widgetDays } from "../content/repository.js";
import { db } from "../db/client.js";
import type { Locale } from "../db/schema.js";
import { clientDay, shiftDay, utcToday } from "../lib/client-day.js";
import { requestLocale } from "../lib/locale.js";
import { memo } from "../lib/memo.js";
import { isTestInstall } from "../lib/test-device.js";

/** Content queries are cached in-process for a minute (lib/memo.ts). */
const TTL = 60_000;

export const content = new Hono();

// Content changes rarely; let clients and any CDN cache briefly. Only these paths: a "*" here
// also ran for every other /v1 route (this app is mounted at /v1 first), so account answers
// (/v1/me, /v1/favourites) and in-app messages were marked public and cached for five minutes.
const cacheContent = async (c: Context, next: Next) => {
  await next();
  if (c.res.status === 200) c.header("Cache-Control", "public, max-age=300, stale-while-revalidate=86400");
  c.header("Vary", "Accept-Language");
};
for (const path of ["/today", "/pieces", "/pieces/:id", "/schedule", "/widget", "/glossary", "/composers"]) content.use(path, cacheContent);

/**
 * The client sends its own calendar date so "today" follows the user's time zone. Dates are clamped
 * to the schedule's first day … server today + 1 (lib/client-day.ts): no unpublished day is served.
 */
content.get("/today", async (c) => {
  const d = clientDay(c.req.query("date"));
  const locale = requestLocale(c);
  const id = await memo(`day:${d}`, TTL, () => pieceIdForDay(db, d));
  const piece = id ? await memo(`piece:${id}:${locale}`, TTL, () => getPiece(db, id, locale)) : null;
  if (!piece) throw new HTTPException(404, { message: "no_piece" });
  return c.json({ date: d, piece });
});

/** Published pieces only (scheduled on or before `date`), newest first, each with its `publishDate`. */
content.get("/pieces", async (c) => {
  const locale = requestLocale(c), d = clientDay(c.req.query("date"));
  return c.json({ pieces: await memo(`published:${d}:${locale}`, TTL, () => listPublishedPieces(db, locale, d)) });
});

/** Past days up to and including `until`, oldest first: [{ day, pieceId }]. Today pages back through these. */
content.get("/schedule", async (c) => {
  const until = clientDay(c.req.query("until"));
  return c.json({ days: await memo(`schedule:${until}`, TTL, () => scheduleUntil(db, until)) });
});

/**
 * Home Screen widget feed: today (`date`) and the next `days - 1` days (default 4, at most 31; the app's daily reminder asks for two weeks), so the
 * widget can show pieces published after the app shipped and roll over at midnight on its own.
 */
content.get("/widget", async (c) => {
  const count = Math.min(31, Math.max(1, Number(c.req.query("days")) || 4));
  // Always the reader's today (±1 day around UTC): each start day is up to 31 cache entries.
  const today = utcToday();
  const locale = requestLocale(c), d = clientDay(c.req.query("date"), today, shiftDay(today, -1));
  return c.json({ days: await memo(`widget:${d}:${count}:${locale}`, TTL, () => widgetDays(db, locale, d, count)) });
});

content.get("/pieces/:id", async (c) => {
  const id = c.req.param("id"), locale = requestLocale(c);
  const piece = await memo(`piece:${id}:${locale}`, TTL, () => getPiece(db, id, locale));
  if (!piece) throw new HTTPException(404, { message: "not_found" });
  return c.json(piece);
});

content.get("/glossary", async (c) => {
  const locale = requestLocale(c);
  return c.json({ terms: await memo(`glossary:${locale}`, TTL, () => listGlossary(db, locale)) });
});

content.get("/composers", async (c) => {
  const locale = requestLocale(c);
  return c.json({ composers: await memo(`composers:${locale}`, TTL, () => listComposers(db, locale)) });
});

/**
 * The whole catalogue for test devices (Settings › Test › "Tüm katalogu göster" in a test build), so a
 * new content batch can be read on a phone after a server deploy, without a new app build.
 *
 * GET /v1/catalogue?date=YYYY-MM-DD   every piece: the published ones first (as GET /pieces), then the
 *                                     rest with `publishDate: null`.
 * GET /v1/catalogue/:id               one piece, scheduled or not (same shape as GET /pieces/:id).
 *
 * Only for installs the server knows as test devices: the app sends its install id in `X-Install-Id`
 * and it must belong to a verified invite (push_test_devices, lib/test-device.ts); anything else is
 * 403 `not_test_device`. Every answer here, the 403 included, is `private, no-store`, so neither a
 * CDN nor the app's URL cache can hand test-only content to another reader.
 */
export type CatalogueDeps = {
  isTestInstall: (installId: string) => Promise<boolean>;
  list: (locale: Locale, day: string) => Promise<unknown[]>;
  piece: (id: string, locale: Locale) => Promise<unknown | null>;
};

export function catalogueRoutes(deps: CatalogueDeps) {
  const r = new Hono();
  const noStore = { "Cache-Control": "private, no-store", Vary: "Accept-Language, X-Install-Id" };
  const testOnly = async (c: Context, next: Next) => {
    const installId = z.uuid().safeParse(c.req.header("x-install-id"));
    if (!installId.success || !(await deps.isTestInstall(installId.data.toLowerCase()))) {
      return c.json({ error: "not_test_device" }, 403, noStore);
    }
    await next();
    for (const [name, value] of Object.entries(noStore)) c.header(name, value);
  };
  r.use("/catalogue/*", testOnly);  // also matches /catalogue itself

  r.get("/catalogue", async (c) => {
    // Not clamped: test devices only, and every piece is in the answer whatever the day.
    const date = c.req.query("date");
    const locale = requestLocale(c), d = date && /^\d{4}-\d{2}-\d{2}$/.test(date) ? date : utcToday();
    return c.json({ pieces: await deps.list(locale, d) });
  });

  r.get("/catalogue/:id", async (c) => {
    const piece = await deps.piece(c.req.param("id"), requestLocale(c));
    return piece ? c.json(piece) : c.json({ error: "not_found" }, 404);
  });
  return r;
}

content.route("/", catalogueRoutes({
  isTestInstall,
  list: (locale, d) => memo(`catalogue:${d}:${locale}`, TTL, () => listCatalogue(db, locale, d)),
  piece: (id, locale) => memo(`piece:${id}:${locale}`, TTL, () => getPiece(db, id, locale)),
}));
