import { Hono } from "hono";
import { z } from "zod";
import { pathSteps } from "../content/paths.js";
import { seruvenData, storyIds } from "../content/seruven.js";
import { sql } from "../db/client.js";
import { memo } from "../lib/memo.js";
import { enforceRateLimit } from "../lib/rate-limit.js";

/**
 * POST /v1/events: anonymous usage counts from the app (Core/Services/Analytics.swift). An
 * install sends a random UUID it made itself, never an account, device or advertising id; the
 * server keeps one row per install and per active day, per piece and day, and per prompt answer
 * and day (db/schema.ts), and the admin page (routes/admin.ts) reads only totals. Rows older than
 * 400 days are deleted.
 *
 * 1.7: `quiz_start` / `quiz_complete` with `quizKind` ("daily" | "archive" | "quick"), `quizNumber`
 * (daily and archive) and `score` (on completion) → quiz_activity; `story_open` / `story_complete`
 * with `storyId` (a Serüven moment or myth id) → story_activity. For the admin panel's counts of
 * quizzes solved and stories read (routes/admin-engagement.ts).
 *
 * iOS 1.8: `paywall_open` with `source` → paywall_activity; `path_open` / `path_complete` with
 * `pathId`, `path_step_open` / `path_step_done` with `pathId` and `step` (from 1) → path_activity. An event type this server does not know
 * fails the whole batch, so a new type must be deployed here before the app that sends it ships.
 */
export const events = new Hono();

const day = z.string().regex(/^\d{4}-\d{2}-\d{2}$/);
const PROMPT_TYPES = ["rate", "widget"].flatMap((p) => ["shown", "yes", "later"].map((a) => `${p}_prompt_${a}`)) as [string, ...string[]];
const PROMPT_EVENT = /^(rate|widget)_prompt_(shown|yes|later)$/;
const QUIZ_TYPES = ["quiz_start", "quiz_complete"] as const;
const STORY_TYPES = ["story_open", "story_complete"] as const;
const PATH_TYPES = ["path_open", "path_step_open", "path_step_done", "path_complete"] as const;
/** Where the paywall opened (iOS PaywallSource). Anything else is stored as "other". */
export const PAYWALL_SOURCES = ["today", "library", "browse", "search", "composer", "birthday", "settings", "wallpaper", "seruven", "quiz", "paths", "link"] as const;
const body = z.object({
  installId: z.uuid(),
  appVersion: z.string().max(20).optional(),
  locale: z.string().max(10).optional(),
  test: z.boolean().optional(),
  events: z.array(z.object({
    // `<prompt>_prompt_<action>`: the rating card (1.0.1) and the widget tip.
    type: z.enum(["active", "piece_open", "spotify_tap", ...PROMPT_TYPES, ...QUIZ_TYPES, ...STORY_TYPES, ...PATH_TYPES, "paywall_open"]),
    day,
    pieceId: z.string().max(100).regex(/^[a-z0-9-]+$/).optional(),
    quizNumber: z.number().int().min(0).max(100_000).optional(),
    quizKind: z.enum(["daily", "quick", "archive"]).optional(),
    // 0–5 for a daily or archive quiz; a quick quiz may have more questions.
    score: z.number().int().min(0).max(100).optional(),
    storyId: z.string().max(100).regex(/^[a-z0-9-]+$/).optional(),
    source: z.string().max(30).optional(),
    pathId: z.string().max(60).regex(/^[a-z0-9-]+$/).optional(),
    step: z.number().int().min(1).max(100).optional(),
  })).min(1).max(100),
});
export type EventBody = z.infer<typeof body>;

const RETENTION_DAYS = 400;

/** Piece ids the content knows; events for anything else are dropped. */
const knownPieces = () => memo("events:pieceIds", 5 * 60_000, async () =>
  new Set((await sql<{ id: string }[]>`select id from pieces`).map((r) => r.id)));

/** A client's local date may be a day either side of the server's; older or later is junk. */
function plausible(d: string, now = Date.now()): boolean {
  const t = Date.parse(`${d}T12:00:00Z`);
  return Number.isFinite(t) && Math.abs(t - now) <= 3 * 86_400_000;
}

/**
 * One batch summed per table row. Events with an implausible day, an unknown piece, story or path step, or a
 * quiz event without its kind (or a daily/archive one without its number) are dropped.
 */
export function aggregateEvents(list: EventBody["events"], known: { pieces: ReadonlySet<string>; stories: ReadonlySet<string>; paths?: ReadonlyMap<string, number> }, now = Date.now()) {
  const days = new Set<string>();
  const activity = new Map<string, { pieceId: string; day: string; opens: number; taps: number }>();
  const prompts = new Map<string, { prompt: string; action: string; day: string; count: number }>();
  const quizzes = new Map<string, { day: string; kind: string; quizNumber: number; starts: number; completes: number; bestScore: number | null }>();
  const stories = new Map<string, { storyId: string; day: string; opens: number; completes: number }>();
  const paywalls = new Map<string, { day: string; source: string; opens: number }>();
  const paths = new Map<string, { pathId: string; step: number; day: string; opens: number; completes: number }>();
  for (const e of list) {
    if (!plausible(e.day, now)) continue;
    days.add(e.day);
    const prompt = PROMPT_EVENT.exec(e.type);
    if (prompt) {
      const key = `${e.type}|${e.day}`;
      const row = prompts.get(key) ?? { prompt: prompt[1]!, action: prompt[2]!, day: e.day, count: 0 };
      row.count++;
      prompts.set(key, row);
      continue;
    }
    if (e.type === "quiz_start" || e.type === "quiz_complete") {
      if (!e.quizKind) continue;
      const quizNumber = e.quizKind === "quick" ? 0 : (e.quizNumber ?? 0);
      if (e.quizKind !== "quick" && quizNumber < 1) continue;
      const key = `${e.quizKind}|${quizNumber}|${e.day}`;
      const row = quizzes.get(key) ?? { day: e.day, kind: e.quizKind, quizNumber, starts: 0, completes: 0, bestScore: null };
      if (e.type === "quiz_start") row.starts++;
      else {
        row.completes++;
        if (e.score !== undefined) row.bestScore = Math.max(row.bestScore ?? 0, e.score);
      }
      quizzes.set(key, row);
      continue;
    }
    if (e.type === "story_open" || e.type === "story_complete") {
      if (!e.storyId || !known.stories.has(e.storyId)) continue;
      const key = `${e.storyId}|${e.day}`;
      const row = stories.get(key) ?? { storyId: e.storyId, day: e.day, opens: 0, completes: 0 };
      if (e.type === "story_open") row.opens++;
      else row.completes++;
      stories.set(key, row);
      continue;
    }
    if (e.type === "path_open" || e.type === "path_step_open" || e.type === "path_step_done" || e.type === "path_complete") {
      const ofStep = e.type === "path_step_open" || e.type === "path_step_done";
      const step = ofStep ? (e.step ?? 0) : 0;
      const steps = e.pathId ? known.paths?.get(e.pathId) : undefined;
      if (!e.pathId || !steps || step > steps || (ofStep && step < 1)) continue;
      const key = `${e.pathId}|${step}|${e.day}`;
      const row = paths.get(key) ?? { pathId: e.pathId, step, day: e.day, opens: 0, completes: 0 };
      if (e.type === "path_open" || e.type === "path_step_open") row.opens++;
      else row.completes++;
      paths.set(key, row);
      continue;
    }
    if (e.type === "paywall_open") {
      const source = (PAYWALL_SOURCES as readonly string[]).includes(e.source ?? "") ? e.source! : "other";
      const key = `${source}|${e.day}`;
      const row = paywalls.get(key) ?? { day: e.day, source, opens: 0 };
      row.opens++;
      paywalls.set(key, row);
      continue;
    }
    if (e.type === "active" || !e.pieceId || !known.pieces.has(e.pieceId)) continue;
    const key = `${e.pieceId}|${e.day}`;
    const row = activity.get(key) ?? { pieceId: e.pieceId, day: e.day, opens: 0, taps: 0 };
    if (e.type === "piece_open") row.opens++;
    else row.taps++;
    activity.set(key, row);
  }
  return { days, activity, prompts, quizzes, stories, paywalls, paths };
}

events.post("/events", async (c) => {
  await enforceRateLimit(c, "events");
  const parsed = body.safeParse(await c.req.json().catch(() => null));
  if (!parsed.success) return c.json({ error: "invalid_request" }, 400);
  const { installId, appVersion, locale, test, events: list } = parsed.data;

  const { days, activity, prompts, quizzes, stories, paywalls, paths } =
    aggregateEvents(list, { pieces: await knownPieces(), stories: storyIds(seruvenData().en), paths: pathSteps() });
  if (days.size === 0) return c.body(null, 204);
  const sorted = [...days].sort();

  await sql.begin(async (tx) => {
    await tx`
      insert into app_installs (install_id, first_seen, last_seen, app_version, locale, is_test)
      values (${installId}, ${sorted[0]!}, ${sorted.at(-1)!}, ${appVersion ?? null}, ${locale ?? null}, ${test ?? false})
      on conflict (install_id) do update set
        first_seen = least(app_installs.first_seen, excluded.first_seen),
        last_seen = greatest(app_installs.last_seen, excluded.last_seen),
        app_version = coalesce(excluded.app_version, app_installs.app_version),
        locale = coalesce(excluded.locale, app_installs.locale),
        is_test = excluded.is_test`;
    for (const d of sorted) {
      await tx`insert into app_install_days (install_id, day) values (${installId}, ${d}) on conflict do nothing`;
    }
    for (const r of activity.values()) {
      await tx`
        insert into piece_activity (install_id, piece_id, day, opens, spotify_taps)
        values (${installId}, ${r.pieceId}, ${r.day}, ${r.opens}, ${r.taps})
        on conflict (install_id, piece_id, day) do update set
          opens = piece_activity.opens + excluded.opens,
          spotify_taps = piece_activity.spotify_taps + excluded.spotify_taps`;
    }
    for (const r of prompts.values()) {
      await tx`
        insert into prompt_events (install_id, prompt, action, day, count)
        values (${installId}, ${r.prompt}, ${r.action}, ${r.day}, ${r.count})
        on conflict (install_id, prompt, action, day) do update set count = prompt_events.count + excluded.count`;
    }
    for (const r of quizzes.values()) {
      await tx`
        insert into quiz_activity (install_id, day, kind, quiz_number, starts, completes, best_score)
        values (${installId}, ${r.day}, ${r.kind}, ${r.quizNumber}, ${r.starts}, ${r.completes}, ${r.bestScore})
        on conflict (install_id, day, kind, quiz_number) do update set
          starts = quiz_activity.starts + excluded.starts,
          completes = quiz_activity.completes + excluded.completes,
          best_score = greatest(quiz_activity.best_score, excluded.best_score)`;
    }
    for (const r of stories.values()) {
      await tx`
        insert into story_activity (install_id, story_id, day, opens, completes)
        values (${installId}, ${r.storyId}, ${r.day}, ${r.opens}, ${r.completes})
        on conflict (install_id, story_id, day) do update set
          opens = story_activity.opens + excluded.opens,
          completes = story_activity.completes + excluded.completes`;
    }
    for (const r of paywalls.values()) {
      await tx`
        insert into paywall_activity (install_id, day, source, opens) values (${installId}, ${r.day}, ${r.source}, ${r.opens})
        on conflict (install_id, day, source) do update set opens = paywall_activity.opens + excluded.opens`;
    }
    for (const r of paths.values()) {
      await tx`
        insert into path_activity (install_id, day, path_id, step, opens, completes)
        values (${installId}, ${r.day}, ${r.pathId}, ${r.step}, ${r.opens}, ${r.completes})
        on conflict (install_id, day, path_id, step) do update set
          opens = path_activity.opens + excluded.opens,
          completes = path_activity.completes + excluded.completes`;
    }
  });

  // Retention, now and then rather than on a schedule.
  if (Math.random() < 0.01) {
    await sql`delete from app_install_days where day < current_date - ${RETENTION_DAYS}::int`;
    await sql`delete from piece_activity where day < current_date - ${RETENTION_DAYS}::int`;
    await sql`delete from prompt_events where day < current_date - ${RETENTION_DAYS}::int`;
    await sql`delete from quiz_activity where day < current_date - ${RETENTION_DAYS}::int`;
    await sql`delete from story_activity where day < current_date - ${RETENTION_DAYS}::int`;
    await sql`delete from path_activity where day < current_date - ${RETENTION_DAYS}::int`;
    await sql`delete from paywall_activity where day < current_date - ${RETENTION_DAYS}::int`;
    await sql`delete from in_app_deliveries where offered_at < now() - ${RETENTION_DAYS} * interval '1 day'`;
    await sql`delete from app_installs where last_seen < current_date - ${RETENTION_DAYS}::int`;
  }
  return c.body(null, 204);
});
