import { type Context, Hono, type Next } from "hono";
import { z } from "zod";
import { scheduleUntil } from "../content/repository.js";
import { publishDates, type ScheduledDay } from "../content/schedule.js";
import type { SeruvenBuild } from "../content/seruven-build.js";
import { momentResponse, seruvenData, seruvenList } from "../content/seruven.js";
import { db } from "../db/client.js";
import type { Locale } from "../db/schema.js";
import { DEFAULT_LOCALE, requestLocale } from "../lib/locale.js";
import { memo } from "../lib/memo.js";

/**
 * Bestecinin Serüveni (1.7, project-knowledge/1.7-coding-plan.md › API). Content is
 * backend/data/seruven-<locale>.json; no database except the schedule for "Listen now".
 *
 * GET /v1/seruven?date=YYYY-MM-DD      { composers: [{ …, moments }], myths, featured }; each moment and
 *                                      myth carries `piece`, its listen card's piece once published (else null)
 * GET /v1/seruven/:id?date=YYYY-MM-DD  one moment or myth with its cards; a listen card's `piece`
 *                                      is null until that piece is published on the reader's `date`
 */
export type SeruvenDeps = {
  data: Partial<Record<Locale, SeruvenBuild>>;
  /** Scheduled days up to and including `until`, oldest first (repository.scheduleUntil). */
  schedule: (until: string) => Promise<ScheduledDay[]>;
  now?: () => string;
};

const TTL = 60_000;
const day = z.string().regex(/^\d{4}-\d{2}-\d{2}$/);

export function seruvenRoutes(deps: SeruvenDeps) {
  const r = new Hono();
  const clientDay = (value: string | undefined) => {
    const parsed = day.safeParse(value);
    return parsed.success ? parsed.data : (deps.now?.() ?? new Date().toISOString().slice(0, 10));
  };
  const build = (locale: Locale) => deps.data[locale] ?? deps.data[DEFAULT_LOCALE];
  const cache = async (c: Context, next: Next) => {
    await next();
    if (c.res.status === 200) c.header("Cache-Control", "public, max-age=300, stale-while-revalidate=86400");
    c.header("Vary", "Accept-Language");
  };
  r.use("/seruven", cache);
  r.use("/seruven/*", cache);

  const publishedOn = (d: string) => memo(`seruven:published:${d}`, TTL, async () => new Set(publishDates(await deps.schedule(d), d).keys()));

  r.get("/seruven", async (c) => {
    const b = build(requestLocale(c));
    if (!b) return c.json({ composers: [], myths: [], featured: null });
    const d = clientDay(c.req.query("date"));
    return c.json(seruvenList(b, d, await publishedOn(d)));
  });

  r.get("/seruven/:id", async (c) => {
    const b = build(requestLocale(c));
    const d = clientDay(c.req.query("date"));
    const published = await publishedOn(d);
    const moment = b ? momentResponse(b, c.req.param("id"), published) : null;
    return moment ? c.json(moment) : c.json({ error: "not_found" }, 404);
  });

  return r;
}

/** Mounted at /v1 (app.ts). */
export const seruven = seruvenRoutes({
  data: seruvenData(),
  schedule: (until) => memo(`schedule:${until}`, TTL, () => scheduleUntil(db, until)),
});
