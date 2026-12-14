import { type Context, Hono, type Next } from "hono";
import { z } from "zod";
import { pieceIdForDay, scheduleUntil } from "../content/repository.js";
import type { ScheduledDay } from "../content/schedule.js";
import type { QuizBuild } from "../content/quiz-build.js";
import {
  addDays, composeDay, firstPublished, generalSequence, loadQuizData, questionResponse, questionsById, quickPicks,
} from "../content/quiz.js";
import { db } from "../db/client.js";
import type { Locale } from "../db/schema.js";
import { env } from "../env.js";
import { clientDay as clampedDay } from "../lib/client-day.js";
import { DEFAULT_LOCALE, requestLocale } from "../lib/locale.js";
import { memo } from "../lib/memo.js";

/**
 * Daily Quiz (1.7, project-knowledge/1.7-coding-plan.md › API). No database tables: the pools are
 * backend/data/quiz-<locale>.json; the schedule (which piece a day has, what is published) is the
 * one Today uses (daily_schedule).
 *
 * GET /v1/quiz/today?date=YYYY-MM-DD      { number, date, questions[5] } for the reader's day
 * GET /v1/quiz/day/:date?today=YYYY-MM-DD same for a past day ("Review answers")
 * GET /v1/quiz/quick?count=10&date=…      { questions } at random (premium), never cached
 *
 * `number` is #1 on QUIZ_LAUNCH_DATE. Days before launch or after tomorrow (UTC) are 404 `no_quiz`.
 */
export type QuizDeps = {
  launchDate: string;
  data: Partial<Record<Locale, QuizBuild>>;
  /** The day's piece (as Today shows it). */
  pieceForDay: (day: string) => Promise<string | null>;
  /** Scheduled days up to and including `until`, oldest first (repository.scheduleUntil). */
  schedule: (until: string) => Promise<ScheduledDay[]>;
  /** The server's UTC date (tests pin it). */
  now?: () => string;
};

const TTL = 60_000;
const day = z.string().regex(/^\d{4}-\d{2}-\d{2}$/).refine((d) => !Number.isNaN(Date.parse(`${d}T00:00:00Z`)));

export function quizRoutes(deps: QuizDeps) {
  const r = new Hono();
  const serverToday = () => deps.now?.() ?? new Date().toISOString().slice(0, 10);
  const clientDay = (value: string | undefined) => {
    const parsed = day.safeParse(value);
    return parsed.success ? parsed.data : serverToday();
  };
  /** The reader's today (?today=, quick's ?date=), clamped like the content routes' days (lib/client-day.ts). */
  const readerToday = (value: string | undefined) => clampedDay(value, serverToday());
  const latest = () => addDays(serverToday(), 1);  // the furthest time zone's today
  const inRange = (d: string) => d >= deps.launchDate && d <= latest();
  const index = () => deps.data.en;
  const build = (locale: Locale) => deps.data[locale] ?? deps.data[DEFAULT_LOCALE];

  const cache = async (c: Context, next: Next) => {
    await next();
    if (c.res.status === 200) c.header("Cache-Control", "public, max-age=300, stale-while-revalidate=86400");
    c.header("Vary", "Accept-Language");
  };
  r.use("/quiz/today", cache);
  r.use("/quiz/day/*", cache);

  const published = (until: string) => memo(`quiz:published:${until}`, TTL, async () => firstPublished(await deps.schedule(until)));

  /** The day's composition (ids), the same in every locale. */
  const composition = (d: string) => memo(`quiz:day:${d}`, TTL, async () => {
    const [pieceId, pub] = [await deps.pieceForDay(d), await published(d)];
    const general = generalSequence(index()!.general, deps.launchDate, d, pub);
    return composeDay(index()!, deps.launchDate, d, pieceId, general, pub);
  });

  const dayResponse = async (c: Context, d: string, today: string) => {
    if (!index()) return c.json({ error: "no_quiz" }, 404);
    if (!inRange(d)) return c.json({ error: "no_quiz" }, 404);
    const locale = requestLocale(c);
    const [comp, pub] = [await composition(d), await published(today < d ? d : today)];
    const byId = questionsById(build(locale)!);
    const questions = comp.ids.map((id) => byId.get(id)).filter((q) => q !== undefined).map((q) => questionResponse(q, today < d ? d : today, pub));
    return c.json({ number: comp.number, date: d, questions });
  };

  r.get("/quiz/today", async (c) => {
    const d = clientDay(c.req.query("date"));
    return dayResponse(c, d, d);
  });

  r.get("/quiz/day/:date", async (c) => {
    const parsed = day.safeParse(c.req.param("date"));
    if (!parsed.success) return c.json({ error: "no_quiz" }, 404);
    return dayResponse(c, parsed.data, readerToday(c.req.query("today")));
  });

  r.get("/quiz/quick", async (c) => {
    // Random on every request: never stored by the app's URL cache or a CDN.
    c.header("Cache-Control", "private, no-store");
    c.header("Vary", "Accept-Language");
    if (!index()) return c.json({ error: "no_quiz" }, 404);
    const count = Math.min(20, Math.max(1, Number(c.req.query("count")) || 10));
    const today = readerToday(c.req.query("date"));
    const pub = await published(today);
    const byId = questionsById(build(requestLocale(c))!);
    const questions = quickPicks(index()!, count, today, pub).map((id) => byId.get(id)).filter((q) => q !== undefined)
      .map((q) => questionResponse(q, today, pub));
    return c.json({ questions });
  });

  return r;
}

/** Mounted at /v1 (app.ts). */
export const quiz = quizRoutes({
  launchDate: env.QUIZ_LAUNCH_DATE,
  data: loadQuizData(),
  pieceForDay: (d) => memo(`day:${d}`, TTL, () => pieceIdForDay(db, d)),
  schedule: (until) => memo(`schedule:${until}`, TTL, () => scheduleUntil(db, until)),
});
