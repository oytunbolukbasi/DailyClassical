import type { PendingQuery } from "postgres";
import { sql } from "../db/client.js";
import { apnsEnvironments } from "./apns.js";

/**
 * Who a push or an in-app message from /admin/messages goes to, beyond "everyone / free / Premium":
 * what an install did, read from the usage counts (routes/events.ts) by its random install id.
 *
 *   new       first opened the app in the last `days` days
 *   inactive  has not opened it for `days` days or more (pushes only: a card needs the app open)
 *   no_push   no push token, i.e. notifications never allowed, at least `days` days after the first
 *             open (cards only). Someone who turned them off later still has a token and is missed.
 *   reader    opened `min` or more different pieces in the last `days` days
 *
 * An install we have no usage row for is in none of them, except that a card asked for before the
 * first counts arrive counts as new.
 */
export const SEGMENTS = {
  new: { push: true, card: true, days: 7, min: null },
  inactive: { push: true, card: false, days: 7, min: null },
  no_push: { push: false, card: true, days: 3, min: null },
  reader: { push: true, card: true, days: 14, min: 5 },
} as const;
export type SegmentKind = keyof typeof SEGMENTS;
export type Segment = { kind: SegmentKind; days: number; min: number | null };
export type Channel = "push" | "card";
/** The columns push_campaigns and in_app_messages share. */
export type SegmentColumns = { segment: string | null; segment_days: number | null; segment_min: number | null };

/** The stored columns as a segment; null = no segment. An unknown kind matches nobody (see matches). */
export function segmentOf(r: SegmentColumns): Segment | null {
  if (!r.segment) return null;
  const d = SEGMENTS[r.segment as SegmentKind] as (typeof SEGMENTS)[SegmentKind] | undefined;
  return { kind: r.segment as SegmentKind, days: r.segment_days ?? d?.days ?? 7, min: r.segment_min ?? d?.min ?? null };
}

/** Segment fields of an admin form: null = none, or a Turkish error message. */
export function readSegment(f: Record<string, unknown>, channel: Channel): Segment | null | string {
  const kind = String(f.segment ?? "");
  if (!kind) return null;
  if (!Object.hasOwn(SEGMENTS, kind)) return "Bilinmeyen filtre.";
  const def = SEGMENTS[kind as SegmentKind];
  if (!def[channel]) return channel === "push" ? "Bu filtre yalnız uygulama içi kartlarda kullanılabilir." : "Bu filtre yalnız push'larda kullanılabilir.";
  const whole = (v: unknown, fallback: number, max: number) => {
    const s = String(v ?? "").trim();
    if (!s) return fallback;
    return /^\d{1,4}$/.test(s) && Number(s) >= 1 && Number(s) <= max ? Number(s) : null;
  };
  const days = whole(f.segment_days, def.days, 365);
  if (days === null) return "Gün sayısı 1 ile 365 arasında olmalı.";
  const min = def.min === null ? null : whole(f.segment_min, def.min, 200);
  if (min === null && def.min !== null) return "Eser sayısı 1 ile 200 arasında olmalı.";
  return { kind: kind as SegmentKind, days, min };
}

/** "Son 14 günde en az 5 eser açanlar": the lists and the count on the admin page. */
export function segmentLabel(s: Segment): string {
  switch (s.kind) {
    case "new": return `Son ${s.days} günde indirenler`;
    case "inactive": return `${s.days} gündür açmayanlar`;
    case "no_push": return `Bildirimi açık olmayanlar (ilk ${s.days} gün hariç)`;
    case "reader": return `Son ${s.days} günde en az ${s.min} eser açanlar`;
    default: return "Bilinmeyen filtre";
  }
}

/** SQL condition on an install id expression (a fragment such as sql`d.install_id`). */
export function inSegment(s: Segment, id: PendingQuery<any>) {
  switch (s.kind) {
    case "new":
      return sql`exists (select 1 from app_installs i where i.install_id = ${id} and i.first_seen > current_date - ${s.days}::int)`;
    case "inactive":
      return sql`exists (select 1 from app_installs i where i.install_id = ${id} and i.last_seen <= current_date - ${s.days}::int)`;
    case "no_push":
      return sql`(exists (select 1 from app_installs i where i.install_id = ${id} and i.first_seen <= current_date - ${s.days}::int)
        and not exists (select 1 from push_devices p where p.install_id = ${id}))`;
    case "reader":
      return sql`(select count(distinct a.piece_id) from piece_activity a
        where a.install_id = ${id} and a.opens > 0 and a.day > current_date - ${s.days}::int) >= ${s.min ?? 1}::int`;
    default:
      return sql`false`;
  }
}

/** Whether a card with this segment is for this install. No usage row yet = the very first open, so new. */
export async function cardMatches(s: Segment, installId: string): Promise<boolean> {
  const id = sql`${installId}::uuid`;
  const unknown = s.kind === "new" ? sql`or not exists (select 1 from app_installs i where i.install_id = ${id})` : sql``;
  const [r] = await sql<{ ok: boolean }[]>`select (${inSegment(s, id)} ${unknown}) as ok`;
  return r!.ok;
}

/** Pushes: the devices an audience and segment reach now (the same rule sends them, push-sender.ts). */
export const pushWhere = (audience: string, segment: Segment | null) => sql`
  d.environment = any(${apnsEnvironments()})
  and (${audience} = 'all' or (${audience} = 'premium') = d.is_premium)
  ${segment ? sql`and ${inSegment(segment, sql`d.install_id`)}` : sql``}`;

export type Reach = { total: number; tr: number; en: number; de: number };

export async function pushReach(audience: string, segment: Segment | null): Promise<Reach> {
  const [r] = await sql<Reach[]>`
    select count(*)::int as total,
      count(*) filter (where d.locale = 'tr')::int as tr, count(*) filter (where d.locale = 'de')::int as de,
      count(*) filter (where d.locale not in ('tr', 'de'))::int as en
    from push_devices d where ${pushWhere(audience, segment)}`;
  return r!;
}

/**
 * Cards: installs that opened the app in the last 30 days and match, an estimate of who will see it
 * in the coming weeks. Premium is known here only for installs with a push token; the app itself
 * says whether it has Premium when it asks for messages, so "free" is an upper bound and "premium"
 * a lower one.
 */
export async function cardReach(audience: string, segment: Segment | null): Promise<Reach> {
  const premium = sql`exists (select 1 from push_devices p where p.install_id = x.install_id and p.is_premium)`;
  const [r] = await sql<Reach[]>`
    select count(*)::int as total,
      count(*) filter (where x.locale = 'tr')::int as tr, count(*) filter (where x.locale = 'de')::int as de,
      count(*) filter (where coalesce(x.locale, 'en') not in ('tr', 'de'))::int as en
    from app_installs x
    where not x.is_test and x.last_seen > current_date - 30
      and (${audience} = 'all' or (${audience} = 'premium') = ${premium})
      ${segment ? sql`and ${inSegment(segment, sql`x.install_id`)}` : sql``}`;
  return r!;
}

// ---- One card per person and week ----

export const CARD_GAP_DAYS = 7;

/**
 * Which of the matching cards (newest first) an install gets now. `offered` is when each card was
 * first handed to it. Within a week of one card only that card is returned again (the app may have
 * had something else on screen, and it never shows a card twice); after that the newest card it was
 * not given yet. `fresh` is the card to note as offered.
 */
export function pickCard<T extends { id: string }>(matching: T[], offered: ReadonlyMap<string, Date>, now = new Date()): { cards: T[]; fresh: T | null } {
  const since = now.getTime() - CARD_GAP_DAYS * 86_400_000;
  const recent = new Set([...offered].filter(([, at]) => at.getTime() > since).map(([id]) => id));
  if (recent.size) return { cards: matching.filter((m) => recent.has(m.id)), fresh: null };
  const fresh = matching.find((m) => !offered.has(m.id)) ?? null;
  return { cards: fresh ? [fresh] : [], fresh };
}
