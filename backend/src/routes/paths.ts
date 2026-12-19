import { and, asc, eq } from "drizzle-orm";
import { Hono } from "hono";
import { HTTPException } from "hono/http-exception";
import { z } from "zod";
import { pathSteps, pathsData } from "../content/paths.js";
import { db } from "../db/client.js";
import { pathProgress } from "../db/schema.js";
import { type AuthVars, requireUser } from "../lib/auth.js";
import { shiftDay, utcToday } from "../lib/client-day.js";
import { DEFAULT_LOCALE, requestLocale } from "../lib/locale.js";

/**
 * Dinleme Yolları (1.8). The paths come from backend/data/paths-<locale>.json, not the database.
 *
 * GET    /v1/paths                       { locale, paths: [...] } whole, in the app's order. A step's piece may
 *                                        not be published yet; GET /v1/pieces/:id serves it all the same.
 *
 * Progress of a signed-in reader, like favourites (the app keeps its own copy; steps count from 1):
 * GET    /v1/path-progress               { steps: [{ pathId, step, day }] }
 * PUT    /v1/path-progress               { steps: [...] } adds them (a step already there keeps its day) and
 *                                        answers as GET
 * DELETE /v1/path-progress/:pathId       a path started over
 * DELETE /v1/path-progress/:pathId/:step one step taken back
 */
export const paths = new Hono<AuthVars>();

paths.get("/paths", (c) => {
  const data = pathsData();
  const build = data[requestLocale(c)] ?? data[DEFAULT_LOCALE];
  c.header("Cache-Control", "public, max-age=300, stale-while-revalidate=86400");
  c.header("Vary", "Accept-Language");
  return c.json(build ?? { locale: DEFAULT_LOCALE, paths: [] });
});

const progressBody = z.object({
  steps: z.array(z.object({
    pathId: z.string().max(60).regex(/^[a-z0-9-]+$/),
    step: z.number().int().min(1).max(100),
    day: z.string().regex(/^\d{4}-\d{2}-\d{2}$/),
  })).max(500),
});
export type ProgressStep = z.infer<typeof progressBody>["steps"][number];

/** The steps worth keeping: a known path and step, a real day that is not in the future; one row per step. */
export function acceptedSteps(list: ProgressStep[], known: ReadonlyMap<string, number>, today = utcToday()): ProgressStep[] {
  const last = shiftDay(today, 1), kept = new Map<string, ProgressStep>();
  for (const s of list) {
    if (s.step < 1 || s.step > (known.get(s.pathId) ?? 0)) continue;
    const t = Date.parse(`${s.day}T00:00:00Z`);
    if (!Number.isFinite(t) || new Date(t).toISOString().slice(0, 10) !== s.day || s.day > last) continue;
    const key = `${s.pathId}/${s.step}`, seen = kept.get(key);
    if (!seen || s.day < seen.day) kept.set(key, { pathId: s.pathId, step: s.step, day: s.day });
  }
  return [...kept.values()];
}

const progressOf = (userId: string) =>
  db.select({ pathId: pathProgress.pathId, step: pathProgress.step, day: pathProgress.day }).from(pathProgress)
    .where(eq(pathProgress.userId, userId)).orderBy(asc(pathProgress.pathId), asc(pathProgress.step));

paths.get("/path-progress", requireUser, async (c) => c.json({ steps: await progressOf(c.get("userId")) }));

paths.put("/path-progress", requireUser, async (c) => {
  const parsed = progressBody.safeParse(await c.req.json().catch(() => null));
  if (!parsed.success) throw new HTTPException(400, { message: "invalid_request" });
  const userId = c.get("userId"), steps = acceptedSteps(parsed.data.steps, pathSteps());
  if (steps.length > 0) await db.insert(pathProgress).values(steps.map((s) => ({ userId, ...s }))).onConflictDoNothing();
  return c.json({ steps: await progressOf(userId) });
});

paths.delete("/path-progress/:pathId", requireUser, async (c) => {
  await db.delete(pathProgress).where(and(eq(pathProgress.userId, c.get("userId")), eq(pathProgress.pathId, c.req.param("pathId"))));
  return c.body(null, 204);
});

paths.delete("/path-progress/:pathId/:step", requireUser, async (c) => {
  const step = Number(c.req.param("step"));
  if (!Number.isInteger(step) || step < 1 || step > 100) throw new HTTPException(400, { message: "invalid_request" });
  await db.delete(pathProgress).where(and(
    eq(pathProgress.userId, c.get("userId")), eq(pathProgress.pathId, c.req.param("pathId")), eq(pathProgress.step, step),
  ));
  return c.body(null, 204);
});
