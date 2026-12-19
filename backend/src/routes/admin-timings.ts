/**
 * Admin › Timings: listening stops timed by ear. The panel writes to piece_timings; nothing there
 * reaches the app. Claude reads the finished movements (GET /v1/timings), checks them and writes them
 * into content/*.md, which publishes them (project-knowledge/content_status.md › Kulakla zamanlama).
 * Whether a piece still waits follows from comparing the two, so nothing has to be marked afterwards.
 */
import { timingSafeEqual } from "node:crypto";
import { Hono } from "hono";
import { z } from "zod";
import { spotifyTracks } from "../content/spotify-tracks.js";
import { sql } from "../db/client.js";
import type { TimedMovement, TimedStop } from "../db/schema.js";
import { env } from "../env.js";
import { memo } from "../lib/memo.js";
import { noStore, page, sessionEmail, TZ } from "./admin.js";
import { timingsView, type TimingListItem } from "./admin-timings-view.js";

/** A published stop: [start, end, estimate?]. */
type Published = [number | null, number | null, boolean];
export type PublishedMovement = { n: string; stops: Published[] };
type ListRow = { id: string; title: string; composer: string; album: string | null; day: string | null; movements: PublishedMovement[] };
type SavedRow = { piece_id: string; album: string; movements: Record<string, TimedMovement>; updated_at: Date | string };

const today = () => new Intl.DateTimeFormat("sv-SE", { timeZone: TZ }).format(new Date());

/** Every published piece with its stops' times only (the documents themselves are 4 MB). */
const loadPieces = () => memo("timings:pieces", 60_000, () => sql<ListRow[]>`
  select p.id, l.title, coalesce(c.name, p.composer_id) as composer, r.spotify_album_id as album,
    (select coalesce(min(s.day) filter (where s.day >= ${today()}::date), max(s.day))::text from daily_schedule s where s.piece_id = p.id) as day,
    (select jsonb_agg(jsonb_build_object('n', m->>'numeral', 'stops',
        (select coalesce(jsonb_agg(jsonb_build_array(x->'startSec', x->'endSec', x->'approximate') order by j), '[]'::jsonb)
          from jsonb_array_elements(m->'stops') with ordinality as st(x, j))) order by i)
      from jsonb_array_elements(l.document->'movements') with ordinality as mv(m, i)) as movements
  from pieces p
  join piece_localizations l on l.piece_id = p.id and l.locale = 'tr'
  left join composer_localizations c on c.composer_id = p.composer_id and c.locale = 'tr'
  left join recordings r on r.piece_id = p.id and r.role = 'reference'
  where p.is_published`);

/** A saved movement still counts only against the same recording and the same number of stops. */
export const usable = (saved: TimedMovement | undefined, m: PublishedMovement) => saved && saved.stops.length === m.stops.length ? saved : undefined;

/** Finished on the panel, and the content does not have it yet: an estimate is left, or a time differs. */
export function waits(saved: TimedMovement | undefined, m: PublishedMovement): boolean {
  if (!usable(saved, m)?.done) return false;
  return m.stops.some(([t, t2, approx], i) => {
    const s = saved!.stops[i]!;
    return approx || (!s.keep && ((s.t != null && Math.round(s.t) !== t) || (s.t2 != null && Math.round(s.t2) !== t2)));
  });
}

export function listItem(row: Omit<ListRow, "album">, saved: Record<string, TimedMovement> | undefined): TimingListItem {
  const of = (m: PublishedMovement) => usable(saved?.[m.n], m);
  const timed = (m: PublishedMovement) => m.stops.every(([, , approx]) => !approx);
  const waiting = row.movements.some((m) => waits(saved?.[m.n], m));
  return {
    id: row.id, composer: row.composer, title: row.title, date: row.day, movements: row.movements.length,
    done: row.movements.filter((m) => of(m)?.done || timed(m)).length,
    started: row.movements.some((m) => of(m)?.stops.some((s) => s.t != null || s.keep || s.note)),
    live: !waiting && row.movements.every(timed),
  };
}

const blank = (n: number): TimedMovement => ({ done: false, stops: Array.from({ length: n }, (): TimedStop => ({ t: null, t2: null, keep: false, note: "" })) });

/** Guide text as it reads: no glossary links, no emphasis marks. */
const plain = (s: string) => s.replace(/\[\[(?:[^|\]]*\|)?([^\]]*)\]\]/g, "$1").replace(/\*([^*]+)\*/g, "$1");

// ---- The panel ----

export const adminTimings = new Hono();
adminTimings.use("/admin/timings", noStore);
adminTimings.use("/admin/timings/*", noStore);

adminTimings.get("/admin/timings", async (c) => {
  const email = await sessionEmail(c);
  if (!email) return c.redirect("/admin", 303);
  const [pieces, saved] = await Promise.all([loadPieces(), sql<SavedRow[]>`select piece_id, album, movements from piece_timings`]);
  const byId = new Map(saved.map((r) => [r.piece_id, r]));
  const items = pieces.map((p) => { const r = byId.get(p.id); return listItem(p, r?.album === p.album ? r?.movements : undefined); });
  return c.html(page("Timings", timingsView(email, items, today())));
});

const ID = /^[a-z0-9-]{1,120}$/;

adminTimings.get("/admin/timings/:id", async (c) => {
  if (!(await sessionEmail(c))) return c.json({ error: "unauthorized" }, 401);
  const id = c.req.param("id");
  const listed = ID.test(id) ? (await loadPieces()).find((p) => p.id === id) : undefined;
  if (!listed) return c.json({ error: "not_found" }, 404);
  type Doc = { movements: { numeral: string; heading: string; durationSec: number | null; stops: { startSec: number | null; endSec: number | null; label: string | null; approximate: boolean; hear: string }[] }[] };
  type Rec = { conductor: string | null; orchestra: string | null; chorus: string | null; soloists: { name: string }[] | null; recorded_year: string | null; release_year: number | null };
  const [[doc], [rec], [saved]] = await Promise.all([
    sql<{ document: Doc }[]>`select document from piece_localizations where piece_id = ${id} and locale = 'tr'`,
    sql<Rec[]>`select conductor, orchestra, chorus, soloists, recorded_year, release_year from recordings where piece_id = ${id} and role = 'reference'`,
    sql<SavedRow[]>`select album, movements from piece_timings where piece_id = ${id}`,
  ]);
  const mvts = doc!.document.movements, known = spotifyTracks()[id], tracks = known?.album === listed.album ? known : undefined;
  const own = saved?.album === listed.album ? saved?.movements : undefined;
  const who = [...new Set([...(rec?.soloists ?? []).slice(0, 2).map((s) => s.name), rec?.conductor, rec?.orchestra ?? rec?.chorus].filter(Boolean))].join(" · ");
  const year = rec?.recorded_year?.match(/\d{4}/)?.[0] ?? rec?.release_year;
  return c.json({
    piece: {
      id, composer: listed.composer, title: listed.title, date: listed.day, album: listed.album, recording: who + (year ? `, ${year}` : ""),
      movements: mvts.map((m) => ({
        n: m.numeral, heading: plain(m.heading), dur: m.durationSec, tracks: tracks?.tracks[m.numeral] ?? [], split: tracks?.split?.[m.numeral] ?? null,
        stops: m.stops.map((s) => ({ t: s.startSec, t2: s.endSec, label: s.label, approx: s.approximate, hear: plain(s.hear) })),
      })),
    },
    rec: { movements: Object.fromEntries(mvts.map((m) => {
      const s = own?.[m.numeral];
      return [m.numeral, s?.stops.length === m.stops.length ? s : blank(m.stops.length)];
    })) },
  });
});

const second = z.number().min(0).max(36_000).nullable();
export const timingBody = z.object({
  movements: z.record(z.string().regex(/^[IVX]{1,6}$/), z.object({
    done: z.boolean(),
    stops: z.array(z.object({ t: second, t2: second, keep: z.boolean(), note: z.string().max(1000) })).max(60),
  })),
});

/** Saves the movements sent (the others stay as they are, so two open screens don't overwrite each other). */
adminTimings.put("/admin/timings/:id", async (c) => {
  if (!(await sessionEmail(c))) return c.json({ error: "unauthorized" }, 401);
  const id = c.req.param("id");
  const listed = ID.test(id) ? (await loadPieces()).find((p) => p.id === id) : undefined;
  if (!listed?.album) return c.json({ error: "not_found" }, 404);
  const body = timingBody.safeParse(await c.req.json().catch(() => null));
  if (!body.success || Object.entries(body.data.movements).some(([n, m]) => listed.movements.find((x) => x.n === n)?.stops.length !== m.stops.length)) {
    return c.json({ error: "invalid" }, 400);
  }
  // As text: drizzle turns off this client's own JSON encoding.
  await sql`
    insert into piece_timings (piece_id, album, movements, updated_at) values (${id}, ${listed.album}, ${JSON.stringify(body.data.movements)}::text::jsonb, now())
    on conflict (piece_id) do update set updated_at = now(), album = excluded.album,
      movements = case when piece_timings.album = excluded.album then piece_timings.movements || excluded.movements else excluded.movements end`;
  return c.json({ ok: true });
});

// ---- For Claude ----

export const timingsExport = new Hono();

/**
 * GET /v1/timings: the movements finished on the panel that the content does not have yet, in the shape
 * content/research/apply-timings.py reads. Bearer TIMINGS_TOKEN; read only. `complete`: the whole piece.
 */
timingsExport.get("/timings", async (c) => {
  const want = env.TIMINGS_TOKEN;
  if (!want) return c.notFound();
  const a = Buffer.from(c.req.header("authorization") ?? ""), b = Buffer.from(`Bearer ${want}`);
  if (a.length !== b.length || !timingSafeEqual(a, b)) return c.json({ error: "unauthorized" }, 401);
  c.header("Cache-Control", "no-store");
  const [pieces, saved] = await Promise.all([loadPieces(), sql<SavedRow[]>`select piece_id, album, movements, updated_at from piece_timings order by updated_at`]);
  const byId = new Map(pieces.map((p) => [p.id, p]));
  return c.json({ timings: saved.flatMap((r) => {
    const p = byId.get(r.piece_id);
    if (!p || p.album !== r.album) return [];
    const ready = p.movements.filter((m) => waits(r.movements[m.n], m));
    if (!ready.length) return [];
    const item = listItem(p, r.movements);
    return [{
      pieceId: p.id, title: p.title, composer: p.composer, day: p.day, album: r.album, updatedAt: new Date(r.updated_at).toISOString(),
      complete: item.done === item.movements, movements: Object.fromEntries(ready.map((m) => [m.n, r.movements[m.n]])),
    }];
  }) });
});
