import { Hono, type Context } from "hono";
import { deleteCookie, getCookie, setCookie } from "hono/cookie";
import { html, raw } from "hono/html";
import type { HtmlEscapedString } from "hono/utils/html";
import { jwtVerify, SignJWT } from "jose";
import { sql } from "../db/client.js";
import { engagementSides, loadEngagement, type Side } from "./admin-engagement.js";
import { loadPathStats, pathSides } from "./admin-paths.js";
import { env } from "../env.js";
import { AD_NETWORKS } from "../lib/ad-postback.js";
import { sendAdminCodeEmail } from "../lib/email.js";
import { enforceRateLimit } from "../lib/rate-limit.js";
import { CODE_TTL_MS, checkCode, generateCode, hashCode, RESEND_COOLDOWN_MS } from "../lib/verification-code.js";

/**
 * dailyclassical.co/admin: the content dashboard (Turkish). Sign-in is a 6-digit code emailed to
 * an address listed in ADMIN_EMAILS; the session is a signed cookie scoped to /admin. Shows app
 * usage (anonymous counts from routes/events.ts, test builds left out), what was and will be
 * "Today", and the catalogue with its paintings, reference recordings and reads.
 */
export const admin = new Hono();

const COOKIE = "dc_admin";
const AUDIENCE = "dailyclassical-admin";
/** The session slides: any visit after a day renews it, so it only ends after 90 days without one. */
const SESSION_DAYS = 90;
const RENEW_AFTER_S = 86_400;
const secret = new TextEncoder().encode(env.JWT_SECRET);
export const TZ = "Europe/Istanbul";
/**
 * Lifetime sales RevenueCat counted before its webhook reached us (none of them is in
 * revenuecat_events). 22 Nov 2026: RevenueCat showed 6 lifetime sales, the webhook had 4.
 */
const LIFETIME_BEFORE_WEBHOOK = 2;

admin.use("/admin/*", noStore);
admin.use("/admin", noStore);
export async function noStore(c: Context, next: () => Promise<void>) {
  await next();
  c.header("Cache-Control", "no-store");
  c.header("X-Robots-Tag", "noindex, nofollow");
}

export const isAdmin = (email: string) => env.ADMIN_EMAILS.includes(email.trim().toLowerCase());

export async function sessionEmail(c: Context): Promise<string | null> {
  const token = getCookie(c, COOKIE);
  if (!token) return null;
  try {
    const { payload } = await jwtVerify(token, secret, { audience: AUDIENCE });
    if (!payload.sub || !isAdmin(payload.sub)) return null;
    if (!payload.iat || Date.now() / 1000 - payload.iat > RENEW_AFTER_S) await startSession(c, payload.sub);
    return payload.sub;
  } catch {
    return null;
  }
}

/**
 * SameSite=Lax, not Strict: with Strict, Safari leaves the cookie off any visit that starts on
 * another site (a link in Mail, Messages or Notes, an iOS home-screen shortcut), so the code
 * screen appeared although the session was valid, and a reload "fixed" it. Lax still keeps the
 * cookie off cross-site POSTs, which is what protects the forms.
 */
async function startSession(c: Context, email: string) {
  const token = await new SignJWT({}).setProtectedHeader({ alg: "HS256" }).setSubject(email)
    .setAudience(AUDIENCE).setIssuedAt().setExpirationTime(`${SESSION_DAYS}d`).sign(secret);
  setCookie(c, COOKIE, token, {
    path: "/admin", httpOnly: true, sameSite: "Lax", secure: env.NODE_ENV === "production",
    maxAge: SESSION_DAYS * 86_400,
  });
}

// ---- Sign-in ----

/** Where to go after the code: the connector's consent page (routes/kpi-connector.ts), else the Panel. */
export const safeNext = (v: unknown) => (typeof v === "string" && /^\/admin\/connect\?[\x21-\x7e]*$/.test(v) ? v : "");

admin.get("/admin", async (c) => {
  if (env.ADMIN_EMAILS.length === 0) return c.html(page("Yönetim", closedView()), 404);
  const email = await sessionEmail(c);
  if (!email) return c.html(page("Giriş", loginView()));
  const t: Timings = {};
  const start = performance.now();
  const view = await dashboardView(email, linkFilterOf((k) => c.req.query(k)), t);
  t.data = performance.now() - start;
  const body = await page("Yönetim", view);
  t.total = performance.now() - start;
  c.header("Server-Timing", serverTiming(t));
  return c.html(body);
});

/** The daily-active chart alone, for another range (the buttons above it). */
admin.get("/admin/dau", async (c) => {
  if (!(await sessionEmail(c))) return c.text("", 401);
  return c.html(dauView(await loadDau(dauRangeOf((k) => c.req.query(k)))));
});

admin.post("/admin/login", async (c) => {
  const form = await c.req.parseBody();
  const email = String(form.email ?? "").trim().toLowerCase(), next = safeNext(form.next);
  if (!/^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(email)) return c.html(page("Giriş", loginView("Geçerli bir e-posta adresi girin.", next)), 400);
  await enforceRateLimit(c, "adminLogin", email);
  // Same answer whether or not the address is an admin, so the page can't be used to probe.
  if (isAdmin(email)) {
    const [row] = await sql<{ sent_at: Date | string }[]>`select sent_at from admin_login_codes where email = ${email}`;
    if (!row || Date.now() - new Date(row.sent_at).getTime() > RESEND_COOLDOWN_MS) {
      const code = generateCode();
      await sql`
        insert into admin_login_codes (email, code_hash, expires_at, attempts, sent_at)
        values (${email}, ${hashCode(code)}, ${new Date(Date.now() + CODE_TTL_MS).toISOString()}::timestamptz, 0, now())
        on conflict (email) do update set code_hash = excluded.code_hash, expires_at = excluded.expires_at,
          attempts = 0, sent_at = now()`;
      await sendAdminCodeEmail(email, code).catch((e) => console.error("admin code email", e));
    }
  }
  return c.html(page("Kod", codeView(email, undefined, next)));
});

admin.post("/admin/verify", async (c) => {
  await enforceRateLimit(c, "adminVerify");
  const form = await c.req.parseBody();
  const email = String(form.email ?? "").trim().toLowerCase(), next = safeNext(form.next);
  const code = String(form.code ?? "").replace(/\D/g, "");
  const [row] = await sql<{ code_hash: string; expires_at: Date | string; attempts: number }[]>`
    select code_hash, expires_at, attempts from admin_login_codes where email = ${email}`;
  const result = row && isAdmin(email) ? checkCode(code, { codeHash: row.code_hash, expiresAt: new Date(row.expires_at), attempts: row.attempts }) : "wrong";
  if (result !== "ok") {
    if (row) await sql`update admin_login_codes set attempts = attempts + 1 where email = ${email}`;
    const message = result === "expired" ? "Kodun süresi doldu; yeni kod isteyin."
      : result === "too_many_attempts" ? "Çok fazla deneme; yeni kod isteyin." : "Kod hatalı.";
    return c.html(page("Kod", codeView(email, message, next)), 400);
  }
  await sql`delete from admin_login_codes where email = ${email}`;
  await startSession(c, email);
  return c.redirect(next || "/admin", 303);
});

admin.post("/admin/logout", (c) => {
  deleteCookie(c, COOKIE, { path: "/admin" });
  return c.redirect("/admin", 303);
});

/** One MetricKit report as JSON (routes/diagnostics.ts), to read with ios/scripts/symbolicate.sh. */
admin.get("/admin/diagnostics/:id", async (c) => {
  if (!(await sessionEmail(c))) return c.redirect("/admin", 303);
  const id = c.req.param("id");
  if (!/^[0-9a-f-]{36}$/.test(id)) return c.notFound();
  const [row] = await sql`
    select id, received_at, happened_at, kind, signature, app_version, build, os_version, device, details, call_stack, is_test
    from diagnostic_reports where id = ${id}::uuid`;
  if (!row) return c.notFound();
  c.header("Content-Disposition", `attachment; filename="diagnostic-${id}.json"`);
  return c.json(row);
});

// ---- Data ----

type Recording = { conductor: string | null; orchestra: string | null; chorus: string | null; soloists: { name: string }[] | null; release_year: number | null; spotify_album_id: string | null };
type PieceRow = Recording & { piece_id: string; title: string | null; composer: string | null; artist: string | null; painting_title: string | null; image_url: string | null; painting_source: string | null; readers: number; opens: number; taps: number };
type ScheduleRow = PieceRow & { day: string };
type LinkGroup = { source: string | null; medium: string | null; campaign: string | null; content: string | null; clicks: number; visitors: number; ios: number; instagram: number; last_seen: string };
type LinkOption = { tag: LinkTag; value: string | null; n: number };

/** UTM tags the link section filters on: query key → link_clicks column. */
const LINK_TAGS = { source: "ls", medium: "lm", campaign: "lc", content: "lt" } as const;
type LinkTag = keyof typeof LINK_TAGS;
/** The "(boş)" choice: clicks without that tag. */
const NONE = "-";
const LINK_PERIODS = { "7": "Son 7 gün", "30": "Son 30 gün", "90": "Son 90 gün", all: "Tümü" } as const;
type LinkPeriod = keyof typeof LINK_PERIODS;
type LinkFilter = { period: LinkPeriod } & Partial<Record<LinkTag, string>>;

function linkFilterOf(q: (k: string) => string | undefined): LinkFilter {
  const p = q("ld") ?? "30";
  const f: LinkFilter = { period: p in LINK_PERIODS ? (p as LinkPeriod) : "30" };
  for (const [tag, key] of Object.entries(LINK_TAGS) as [LinkTag, string][]) {
    const v = q(key)?.slice(0, 60);
    if (v) f[tag] = v;
  }
  return f;
}
type AdGroup = { ad_network_id: string | null; source_identifier: string; installs: number; redownloads: number; read: number; paid: number; last_seen: string };
type DiagnosticGroup = { signature: string; kind: string; n: number; test_only: boolean; versions: string[]; os: string[]; last_seen: string; latest_id: string };
const DIAGNOSTIC_KINDS: Record<string, string> = { crash: "Çökme", hang: "Donma", launch: "Yavaş açılış", cpu: "Aşırı işlemci", disk: "Aşırı disk yazma" };
type CatalogueRow = PieceRow & { form: string; next_day: string | null; last_day: string | null; times_scheduled: number };

/** Server-Timing for the Panel: how long each query took (DevTools › Network › Timing, or performance.getEntries()). */
type Timings = Record<string, number>;
const timed = <T,>(t: Timings, name: string, q: PromiseLike<T>): Promise<T> => {
  const start = performance.now();
  return Promise.resolve(q).then((v) => { t[name] = performance.now() - start; return v; });
};
const serverTiming = (t: Timings) => Object.entries(t).map(([k, v]) => `${k};dur=${v.toFixed(1)}`).join(", ");

export const todayIn = (tz: string) => new Intl.DateTimeFormat("en-CA", { timeZone: tz }).format(new Date());

/** Range of the daily-active chart: the last n days, everything (null), or two chosen days. */
const DAU_PRESETS = { "1m": { label: "1 ay", days: 30 }, "3m": { label: "3 ay", days: 90 }, "6m": { label: "6 ay", days: 180 }, all: { label: "Lifetime", days: null } } as const;
type DauPreset = keyof typeof DAU_PRESETS;
type DauRange = { preset: DauPreset } | { from: string; to: string };
/** Above this many days a bar per day gets too thin to read: each bar is a week's average. */
const DAU_DAILY_MAX = 120;

const isDay = (d: string | undefined): d is string =>
  !!d && /^\d{4}-\d{2}-\d{2}$/.test(d) && !Number.isNaN(Date.parse(d)) && new Date(d).toISOString().startsWith(d);

export function dauRangeOf(q: (k: string) => string | undefined): DauRange {
  const from = q("from"), to = q("to"), preset = q("r") ?? "";
  if (isDay(from) && isDay(to)) return from <= to ? { from, to } : { from: to, to: from };
  return { preset: Object.hasOwn(DAU_PRESETS, preset) ? (preset as DauPreset) : "1m" };
}

/** Averages whole weeks counted back from the last day; a shorter first week is averaged over its days. */
export function weekly(series: { day: string; n: number }[]): { day: string; n: number }[] {
  const out: { day: string; n: number }[] = [];
  for (let end = series.length; end > 0; end -= 7) {
    const week = series.slice(Math.max(0, end - 7), end);
    out.unshift({ day: week[0]!.day, n: Math.round(week.reduce((a, d) => a + d.n, 0) / week.length) });
  }
  return out;
}

/** Days before the first one with data are left out, so 3 ay on a young app isn't mostly empty. */
export async function loadDau(range: DauRange) {
  const today = todayIn(TZ);
  const days = "preset" in range ? DAU_PRESETS[range.preset].days : null;
  const from = "from" in range ? range.from : null, to = "to" in range ? range.to : today;
  const rows = await sql<{ day: string; n: number; first: string }[]>`
    with real_days as (
      select d.day from app_install_days d join app_installs i using (install_id) where not i.is_test
    ), b as (select least(coalesce(min(day), ${today}::date), ${today}::date) as first from real_days),
    r as (select first, least(greatest(first, coalesce(${from}::date, ${today}::date - ${days}::int + 1, first)), ${today}::date) as lo,
      greatest(first, least(${to}::date, ${today}::date)) as hi from b)
    select g::date::text as day, r.first::text as first, (select count(*) from real_days where day = g::date)::int as n
    from r, generate_series(r.lo, greatest(r.lo, r.hi), interval '1 day') g order by g`;
  return { range, today, first: rows[0]?.first ?? today, series: rows.map(({ day, n }) => ({ day, n })) };
}

/** The counts on the first tiles (routes/kpi-connector.ts shows the same ones). */
export const kpiQuery = (today: string) => sql<{ dau: number; dau_yesterday: number; mau: number; wau: number; avg_dau_30: number; installs: number; new_7d: number; accounts: number; favourites: number; opens: number; opens_7d: number; premium: number; premium_trial: number; premium_monthly: number; premium_lifetime: number }[]>`
    with real_days as (
      select d.install_id, d.day from app_install_days d join app_installs i using (install_id) where not i.is_test
    )
    select
      (select count(*) from real_days where day = ${today}::date)::int as dau,
      (select count(*) from real_days where day = ${today}::date - 1)::int as dau_yesterday,
      (select count(distinct install_id) from real_days where day > ${today}::date - 7)::int as wau,
      (select count(distinct install_id) from real_days where day > ${today}::date - 30)::int as mau,
      -- Over the days with data so far (the app went live on 9 Nov 2026), at most 30.
      (select count(*)::float / greatest(1, least(30, ${today}::date - min(day) + 1))
        from real_days where day > ${today}::date - 30) as avg_dau_30,
      (select coalesce(sum(pa.opens), 0) from piece_activity pa join app_installs i using (install_id) where not i.is_test)::int as opens,
      (select coalesce(sum(pa.opens), 0) from piece_activity pa join app_installs i using (install_id)
        where not i.is_test and pa.day > ${today}::date - 7)::int as opens_7d,
      (select count(*) from app_installs where not is_test)::int as installs,
      (select count(*) from app_installs where not is_test and first_seen > ${today}::date - 7)::int as new_7d,
      (select count(*) from users where email_verified_at is not null or apple_sub is not null)::int as accounts,
      (select count(*) from favourites)::int as favourites,
      -- App Store Premium on accounts, from the RevenueCat webhook (routes/revenuecat.ts); sandbox left out.
      (select count(*) from users where not premium_sandbox and premium_status in ('trial', 'active', 'cancelled', 'billing_issue'))::int as premium,
      (select count(*) from users where not premium_sandbox and premium_status = 'trial')::int as premium_trial,
      (select count(*) from users where not premium_sandbox and premium_plan = 'monthly' and premium_status in ('active', 'cancelled', 'billing_issue'))::int as premium_monthly,
      (select count(*) from users where not premium_sandbox and premium_plan = 'lifetime' and premium_status = 'active')::int as premium_lifetime`;

// Every App Store sale RevenueCat reported (routes/revenuecat.ts), with or without an account:
// most buyers never sign in, so "Premium (hesaplı)" alone missed them. Sandbox left out.
export const salesQuery = () => sql<{ lifetime: number; monthly: number; monthly_active: number; trials: number; refunds: number; lifetime_refunds: number; revenue: number | null; last_event_ms: number | null; events: number }[]>`
    -- raw holds the webhook body; older rows may hold it as a JSON string, so unwrap that first.
    with e as (select type, product_id,
        case when jsonb_typeof(raw) = 'string' then (raw #>> '{}')::jsonb else raw end as raw
      from revenuecat_events where coalesce(environment, '') <> 'SANDBOX')
    select
      (select count(*) from e where product_id = 'co.dailyclassical.premium.lifetime'
        and type in ('INITIAL_PURCHASE', 'NON_RENEWING_PURCHASE'))::int as lifetime,
      (select count(*) from e where product_id = 'co.dailyclassical.premium.monthly' and type = 'INITIAL_PURCHASE'
        and coalesce(raw->'event'->>'period_type', '') <> 'TRIAL')::int as monthly,
      (select count(*) from e where type = 'INITIAL_PURCHASE' and raw->'event'->>'period_type' = 'TRIAL')::int as trials,
      (select count(*) from e where type = 'CANCELLATION' and raw->'event'->>'cancel_reason' = 'CUSTOMER_SUPPORT')::int as refunds,
      (select count(*) from e where type = 'CANCELLATION' and raw->'event'->>'cancel_reason' = 'CUSTOMER_SUPPORT'
        and product_id = 'co.dailyclassical.premium.lifetime')::int as lifetime_refunds,
      -- Monthly subscriptions active now, as RevenueCat counts them: paid (not a trial), not refunded, and the
      -- latest event's period still running (auto-renew turned off still counts until it ends).
      (select count(*) from (
        select distinct on (coalesce(raw->'event'->>'original_transaction_id', raw->'event'->>'app_user_id'))
          type, raw->'event'->>'cancel_reason' as reason, raw->'event'->>'period_type' as period,
          (raw->'event'->>'expiration_at_ms')::bigint as exp_ms
        from e where product_id = 'co.dailyclassical.premium.monthly'
          and raw->'event'->>'expiration_at_ms' ~ '^[0-9]+$'
        order by coalesce(raw->'event'->>'original_transaction_id', raw->'event'->>'app_user_id'),
          (raw->'event'->>'event_timestamp_ms')::bigint desc nulls last
      ) s where type <> 'EXPIRATION' and coalesce(reason, '') <> 'CUSTOMER_SUPPORT' and coalesce(period, '') <> 'TRIAL'
        and exp_ms > extract(epoch from now()) * 1000)::int as monthly_active,
      -- Refunds (CANCELLATION with cancel_reason CUSTOMER_SUPPORT) carry a negative price, so the sum is net.
      (select sum((raw->'event'->>'price')::numeric) from e
        where (type in ('INITIAL_PURCHASE', 'NON_RENEWING_PURCHASE', 'RENEWAL', 'PRODUCT_CHANGE')
            or (type = 'CANCELLATION' and raw->'event'->>'cancel_reason' = 'CUSTOMER_SUPPORT'))
          and raw->'event'->>'price' ~ '^-?[0-9.]+$')::float as revenue,
      -- Epoch ms: this client returns timestamps as text, which Intl.DateTimeFormat rejects.
      (select extract(epoch from max(received_at)) * 1000 from revenuecat_events)::float as last_event_ms,
      (select count(*) from revenuecat_events)::int as events`;

/** Lifetime purchases with Apple's refunds taken off. */
export const lifetimeSold = (x: { lifetime: number; lifetime_refunds: number }) =>
  Math.max(0, x.lifetime + LIFETIME_BEFORE_WEBHOOK - x.lifetime_refunds);

async function loadDashboard(t: Timings = {}) {
  const today = todayIn(TZ);
  const kpiQ = kpiQuery(today);
  const salesQ = salesQuery();
  const dauQ = loadDau({ preset: "1m" });
  const pieceColumns = sql`
    pl.title, cl.short_name as composer, p.artist, ptl.title as painting_title,
    p.image_url, p.source_url as painting_source,
    r.conductor, r.orchestra, r.chorus, r.soloists, r.release_year, r.spotify_album_id`;
  const pieceJoins = (pieceId: ReturnType<typeof sql>) => sql`
    join pieces pc on pc.id = ${pieceId}
    left join piece_localizations pl on pl.piece_id = pc.id and pl.locale = 'tr'
    left join composer_localizations cl on cl.composer_id = pc.composer_id and cl.locale = 'tr'
    left join paintings p on p.piece_id = pc.id
    left join painting_localizations ptl on ptl.painting_id = p.id and ptl.locale = 'tr'
    left join recordings r on r.piece_id = pc.id and r.role = 'reference'`;
  // Activity is aggregated once and joined, not looked up per row: a lateral subquery per day and
  // per piece scanned piece_activity hundreds of times (no index leads with piece_id).
  const scheduleQ = sql<ScheduleRow[]>`
    with act as (
      select pa.piece_id, pa.day, count(*) filter (where pa.opens > 0) as readers, sum(pa.opens) as opens, sum(pa.spotify_taps) as taps
      from piece_activity pa join app_installs i using (install_id)
      where not i.is_test
        and pa.day >= date_trunc('month', ${today}::date) - interval '6 months'
      group by pa.piece_id, pa.day
    )
    select s.day::text as day, s.piece_id, ${pieceColumns},
      coalesce(a.readers, 0)::int as readers, coalesce(a.opens, 0)::int as opens, coalesce(a.taps, 0)::int as taps
    from daily_schedule s
    ${pieceJoins(sql`s.piece_id`)}
    left join act a on a.piece_id = s.piece_id and a.day = s.day
    where s.day >= date_trunc('month', ${today}::date) - interval '6 months'
      and s.day < date_trunc('month', ${today}::date) + interval '7 months'
    order by s.day`;
  const catalogueQ = sql<CatalogueRow[]>`
    with sched as (
      select piece_id,
        min(day) filter (where day >= ${today}::date) as next_day,
        max(day) filter (where day < ${today}::date) as last_day,
        count(*) filter (where day < ${today}::date) as times_scheduled
      from daily_schedule group by piece_id
    ), tot as (
      select pa.piece_id, count(distinct pa.install_id) filter (where pa.opens > 0) as readers,
        sum(pa.opens) as opens, sum(pa.spotify_taps) as taps
      from piece_activity pa join app_installs i using (install_id)
      where not i.is_test group by pa.piece_id
    )
    select pc.id as piece_id, pc.form, ${pieceColumns},
      sc.next_day::text as next_day, sc.last_day::text as last_day, coalesce(sc.times_scheduled, 0)::int as times_scheduled,
      coalesce(t.readers, 0)::int as readers, coalesce(t.opens, 0)::int as opens, coalesce(t.taps, 0)::int as taps
    from (select id from pieces) base
    ${pieceJoins(sql`base.id`)}
    left join sched sc on sc.piece_id = pc.id
    left join tot t on t.piece_id = pc.id
    order by readers desc, next_day nulls last, pc.id`;
  // Installs that saw / answered each prompt (1.0.1 on); `times` counts every showing.
  const promptsQ = sql<{ prompt: string; action: string; installs: number; times: number }[]>`
    select pe.prompt, pe.action, count(distinct pe.install_id)::int as installs, sum(pe.count)::int as times
    from prompt_events pe join app_installs i using (install_id)
    where not i.is_test
    group by pe.prompt, pe.action`;
  // MetricKit reports (1.0.1 on): totals of the last 30 days, and faults grouped by signature.
  const diagTotalsQ = sql<{ kind: string; n: number }[]>`
    select kind, count(*)::int as n from diagnostic_reports
    where not is_test and received_at > now() - interval '30 days' group by kind`;
  const diagGroupsQ = sql<DiagnosticGroup[]>`
    select signature, min(kind) as kind, count(*)::int as n, bool_and(is_test) as test_only,
      array_agg(distinct app_version || ' (' || build || ')') as versions, array_agg(distinct os_version) as os,
      max(received_at)::text as last_seen, (array_agg(id::text order by received_at desc))[1] as latest_id
    from diagnostic_reports where received_at > now() - interval '90 days'
    group by signature order by bool_and(is_test), max(received_at) desc limit 50`;
  // Copies of install postbacks (routes/attribution.ts), last 90 days, per ad network and campaign.
  // Conversion values (ios Core/Services/AdAttribution.swift): 20+ opened a piece, 40+ trial or purchase.
  const adGroupsQ = sql<AdGroup[]>`
    select ad_network_id, coalesce(source_identifier, '—') as source_identifier,
      count(*) filter (where coalesce(postback_index, 0) = 0 and conversion_type is distinct from 'redownload' and conversion_type is distinct from 'reengagement')::int as installs,
      count(*) filter (where coalesce(postback_index, 0) = 0 and conversion_type = 'redownload')::int as redownloads,
      -- Coarse values only: since 1.2 the Meta SDK sets fine values from Meta's own schema. Coarse
      -- values are set in Meta Events Manager to match: medium = read a piece, high = trial or purchase.
      count(*) filter (where coalesce(postback_index, 0) = 0 and coarse_value in ('medium', 'high'))::int as read,
      count(*) filter (where coalesce(postback_index, 0) = 0 and coarse_value = 'high')::int as paid,
      max(received_at)::text as last_seen
    from ad_postbacks where received_at > now() - interval '90 days'
    group by ad_network_id, coalesce(source_identifier, '—') order by max(received_at) desc limit 50`;
    // Independent queries: run them together (they used to run one after another, ~2 s in all).
  const [[kpi], [sales], dau, schedule, catalogue, prompts, diagTotals, diagGroups, adGroups, engagement, pathStats] = await Promise.all([timed(t, "kpi", kpiQ), timed(t, "sales", salesQ), timed(t, "dau", dauQ), timed(t, "schedule", scheduleQ), timed(t, "catalogue", catalogueQ), timed(t, "prompts", promptsQ), timed(t, "diagTotals", diagTotalsQ), timed(t, "diagGroups", diagGroupsQ), timed(t, "adGroups", adGroupsQ), loadEngagement(today, (name, q) => timed(t, name, q)), loadPathStats(today, (name, q) => timed(t, name, q))]);
  return { today, kpi: kpi!, sales: sales!, dau, schedule, catalogue, prompts, diagTotals, diagGroups, adGroups, engagement, pathStats };
}

/**
 * Clicks on dailyclassical.co/app (routes/app-link.ts) for the chosen period and UTM tags; link
 * previews (bots) are left out. A visitor hash changes daily, so "kişi" counts a person once per day.
 */
async function loadLinks(today: string, f: LinkFilter, t: Timings = {}) {
  const since = f.period === "all" ? sql`true` : sql`at > now() - make_interval(days => ${Number(f.period)}::int)`;
  const where = (except?: LinkTag) => {
    let w = sql`device <> 'bot' and ${since}`;
    for (const tag of Object.keys(LINK_TAGS) as LinkTag[]) {
      const v = f[tag];
      if (v === undefined || tag === except) continue;
      w = v === NONE ? sql`${w} and ${sql(tag)} is null` : sql`${w} and ${sql(tag)} = ${v}`;
    }
    return w;
  };
  const groupsQ = sql<LinkGroup[]>`
    select source, medium, campaign, content,
      count(*)::int as clicks,
      count(distinct (visitor, at::date))::int as visitors,
      count(*) filter (where device = 'ios')::int as ios,
      count(*) filter (where in_app = 'instagram')::int as instagram,
      max(at)::text as last_seen
    from link_clicks where ${where()}
    group by 1, 2, 3, 4 order by count(*) desc limit 500`;
  // Each menu lists the values left under the other filters (and the period), with their clicks.
  const optionsQ = Promise.all((Object.keys(LINK_TAGS) as LinkTag[]).map(async (tag) => {
    const rows = await sql<{ value: string | null; n: number }[]>`
      select ${sql(tag)} as value, count(*)::int as n from link_clicks where ${where(tag)}
      group by 1 order by 2 desc, 1 limit 200`;
    return rows.map((r) => ({ tag, ...r }));
  }));
  // Daily clicks: the period's days (at most the last 90 for "Tümü").
  const days = f.period === "all" ? 90 : Number(f.period);
  const dailyQ = sql<{ day: string; n: number }[]>`
    select d::date::text as day, count(c.id)::int as n
    from generate_series(${today}::date - ${days - 1}::int, ${today}::date, interval '1 day') d
    left join link_clicks c on (c.at at time zone ${TZ})::date = d::date and ${where()}
    group by d order by d`;
  const [groups, optionRows, daily] = await Promise.all([timed(t, "linkGroups", groupsQ), timed(t, "linkOptions", optionsQ), timed(t, "linkDaily", dailyQ)]);
  const options: LinkOption[] = optionRows.flat();
  return { groups, options, daily };
}

// ---- Views ----

const fmt = new Intl.NumberFormat("tr-TR");
const dayLabel = (d: string) =>
  new Intl.DateTimeFormat("tr-TR", { day: "numeric", month: "short", weekday: "short", timeZone: "UTC" }).format(new Date(`${d}T00:00:00Z`));

function recordingLabel(r: Recording): string {
  const who = [...(r.soloists ?? []).map((s) => s.name)];
  if (r.conductor && !who.includes(r.conductor)) who.push(r.conductor);
  const ensemble = r.orchestra ?? r.chorus;
  return [who.join(" / "), ensemble].filter(Boolean).join(" · ") + (r.release_year ? `, ${r.release_year}` : "");
}

function pieceCell(r: PieceRow) {
  return html`<div class="t">${r.title ?? r.piece_id}</div><div class="m">${r.composer ?? ""}</div>`;
}
function paintingCell(r: PieceRow) {
  return r.artist ? html`<div>${r.painting_title ?? ""}</div><div class="m">${r.artist}</div>` : html`<span class="m">—</span>`;
}
function recordingCell(r: PieceRow) {
  const label = recordingLabel(r);
  return r.spotify_album_id
    ? html`<a href="https://open.spotify.com/album/${r.spotify_album_id}" target="_blank" rel="noopener">${label}</a>`
    : html`${label || "—"}`;
}
/** The painting's Commons file page when the image comes from Commons, else the museum page. */
function paintingHref(r: PieceRow): string | null {
  const m = r.image_url?.match(/commons\.wikimedia\.org\/wiki\/Special:FilePath\/(.+)$/);
  return m ? `https://commons.wikimedia.org/wiki/File:${m[1]}` : r.painting_source;
}
/** Widget JPEGs (≤ 1100 px) are served for every piece and open in any browser, unlike the HEICs. */
const thumbSrc = (id: string) => `/images/widget/${id}.jpg`;
function thumbCell(r: PieceRow) {
  const href = paintingHref(r);
  const img = html`<img src="${thumbSrc(r.piece_id)}" alt="" loading="lazy" onerror="this.style.visibility='hidden'">`;
  return href ? html`<a class="thumb" href="${href}" target="_blank" rel="noopener" title="${r.artist ?? ""}: ${r.painting_title ?? ""}">${img}</a>` : html`<span class="thumb">${img}</span>`;
}
const num = (n: number) => html`<td class="n">${n ? fmt.format(n) : html`<span class="m">0</span>`}</td>`;
const tagCell = (v: string | null) => html`<td>${v ?? html`<span class="m">—</span>`}</td>`;

/** A section that folds open and shut from its title, like the calendar; FOLD_JS remembers the state. */
export const fold = (id: string, title: unknown, body: unknown) =>
  html`<details class="fold" id="${id}" open><summary><h2>${title}</h2></summary>${body}</details>`;
/**
 * Two related sections side by side that fold as one. Their rows (tiles, chart, table, notes) line up
 * across; rows empty on both sides are dropped. Below 900 px they stack, each under its own title.
 */
function foldPair(id: string, l: Side, r: Side) {
  const n = Math.max(l.rows.length, r.rows.length);
  const rows = Array.from({ length: n }, (_, i) => [l.rows[i] ?? "", r.rows[i] ?? ""] as const).filter(([a, b]) => a !== "" || b !== "");
  return html`<details class="fold" id="${id}" open>
    <summary class="pairhead"><h2>${l.title}</h2><h2>${r.title}</h2></summary>
    <div class="pair">${rows.map(([a, b], i) => html`<div class="l">${a}</div><div class="r">${i === 0 ? html`<h2 class="colh">${r.title}</h2>` : ""}${b}</div>`)}</div>
  </details>`;
}

/** GET form for the link section: period and one menu per UTM tag; a change reloads at #links. */
function linkFilterForm(f: LinkFilter, options: LinkOption[]) {
  const names: Record<LinkTag, string> = { source: "utm_source", medium: "utm_medium", campaign: "utm_campaign", content: "utm_content" };
  const menu = (tag: LinkTag) => {
    const current = f[tag];
    const list = options.filter((o) => o.tag === tag);
    // A chosen value with no clicks left in the period still shows, so the menu reflects the URL.
    const known = current === undefined || list.some((o) => (o.value ?? NONE) === current);
    return html`<label>${names[tag]}<select name="${LINK_TAGS[tag]}">
      <option value="">Tümü</option>
      ${list.map((o) => html`<option value="${o.value ?? NONE}" ${(o.value ?? NONE) === current ? "selected" : ""}>${o.value ?? "(boş)"} · ${fmt.format(o.n)}</option>`)}
      ${known ? "" : html`<option value="${current}" selected>${current === NONE ? "(boş)" : current} · 0</option>`}
    </select></label>`;
  };
  const any = f.period !== "30" || (Object.keys(LINK_TAGS) as LinkTag[]).some((t) => f[t] !== undefined);
  return html`<form class="filters" method="get" action="/admin#links">
    <label>Dönem<select name="ld">${(Object.entries(LINK_PERIODS) as [LinkPeriod, string][]).map(([k, v]) =>
      html`<option value="${k}" ${k === f.period ? "selected" : ""}>${v}</option>`)}</select></label>
    ${(Object.keys(LINK_TAGS) as LinkTag[]).map(menu)}
    <noscript><button class="link">Uygula</button></noscript>
    ${any ? html`<a class="clear" href="/admin#links">Temizle</a>` : ""}
  </form>`;
}

/** Every bar carries its count: the type shrinks with the bar, and turns upright once a flat number no longer fits. */
export function chart(series: { day: string; n: number }[], unit = "aktif kullanıcı", label = "Son 30 günde günlük aktif kullanıcı") {
  const w = 720, h = 160, gap = series.length > 120 ? 0.75 : series.length > 60 ? 1 : 2, bw = w / series.length - gap;
  const r = Math.min(4, bw / 3);
  const max = Math.max(1, ...series.map((s) => s.n));
  const digits = 0.62 * fmt.format(max).length, flat = Math.min(8.5, (bw + gap) * 0.87 / digits);
  const upright = flat < 5.5, size = upright ? Math.min(8.5, (bw + gap) * 0.95) : flat;
  const top = upright ? Math.max(20, size * digits + 7) : 20;
  const val = (x: number, y: number, n: number) => upright
    ? `<text transform="translate(${(x + size * 0.36).toFixed(2)},${(y - 3).toFixed(2)}) rotate(-90)" class="val up" style="font-size:${size.toFixed(2)}px">${fmt.format(n)}</text>`
    : `<text x="${x}" y="${y - 4}" class="val" style="font-size:${size.toFixed(2)}px">${fmt.format(n)}</text>`;
  const bars = series.map((s, i) => {
    const bh = s.n ? Math.max(2, (s.n / max) * (h - top)) : 0;
    const x = i * (bw + gap), y = h - bh;
    return `<g class="bar"><rect class="hit" x="${x}" y="0" width="${bw + gap}" height="${h}"/>`
      + (bh ? `<path d="M${x},${h} V${y + r} q0,${-r} ${r},${-r} h${bw - 2 * r} q${r},0 ${r},${r} V${h} Z"/>` : "")
      + (s.n ? val(x + bw / 2, y, s.n) : "")
      + `<title>${dayLabel(s.day)}: ${fmt.format(s.n)} ${unit}</title></g>`;
  }).join("");
  return raw(`<svg viewBox="0 0 ${w} ${h + 18}" role="img" aria-label="${label}" class="chart">
    <line x1="0" y1="${h + 0.5}" x2="${w}" y2="${h + 0.5}" class="axis"/>${bars}
    <text x="0" y="${h + 14}" class="tick">${dayLabel(series[0]!.day)}</text>
    <text x="${w}" y="${h + 14}" class="tick" text-anchor="end">${dayLabel(series.at(-1)!.day)}</text>
    <text x="0" y="10" class="tick">en çok ${fmt.format(max)}</text></svg>`);
}

const shortDay = (d: string, year: boolean) =>
  new Intl.DateTimeFormat("tr-TR", { day: "numeric", month: "short", ...(year ? { year: "numeric" } : {}), timeZone: "UTC" }).format(new Date(`${d}T00:00:00Z`));

/** Range buttons, title and chart; GET /admin/dau answers with the same markup (DAU_JS swaps it in). */
function dauView({ range, today, first, series }: Awaited<ReturnType<typeof loadDau>>) {
  const from = series[0]!.day, to = series.at(-1)!.day, years = from.slice(0, 4) !== to.slice(0, 4);
  const picked = "from" in range;
  const byWeek = series.length > DAU_DAILY_MAX;
  const span = from === to ? shortDay(to, years) : `${shortDay(from, years)} – ${shortDay(to, years)}`;
  const title = `Günlük aktif kullanıcı${byWeek ? ", haftalık ortalama" : ""}`;
  return html`<div class="dauhead">
      <div class="ct">${title} <span class="span">${span}</span></div>
      <div class="rng" role="group" aria-label="Tarih aralığı">
        ${(Object.entries(DAU_PRESETS) as [DauPreset, { label: string }][]).map(([k, v]) =>
          html`<button type="button" data-r="${k}" aria-pressed="${String(!picked && range.preset === k)}">${v.label}</button>`)}
        <button type="button" class="pick" aria-pressed="${String(picked)}" aria-expanded="false" aria-controls="dau-cal" aria-label="Tarih seç" title="Tarih seç"
          data-first="${first}" data-today="${today}" data-from="${from}" data-to="${to}">${raw(CALENDAR_ICON)}</button>
      </div>
      <div id="dau-cal" class="rcal" role="dialog" aria-label="Tarih aralığı seç" hidden></div>
    </div>
    ${chart(byWeek ? weekly(series) : series, byWeek ? "ortalama günlük aktif kullanıcı (o günden başlayan hafta)" : "aktif kullanıcı", `${title}, ${span}`)}`;
}

async function dashboardView(email: string, linkFilter: LinkFilter, t: Timings = {}) {
  const [{ today, kpi, sales, dau, schedule, catalogue, prompts, diagTotals, diagGroups, adGroups, engagement, pathStats }, links] =
    await Promise.all([timed(t, "dashboard", loadDashboard(t)), timed(t, "links", loadLinks(todayIn(TZ), linkFilter, t))]);
  const linkGroups = links.groups;
  const linkTotal = (k: "clicks" | "visitors" | "ios" | "instagram") => linkGroups.reduce((a, g) => a + g[k], 0);
  const filtered = (Object.keys(LINK_TAGS) as LinkTag[]).some((t) => linkFilter[t] !== undefined);
  const adTotal = (k: "installs" | "read" | "paid") => adGroups.reduce((a, g) => a + g[k], 0);
  const diagCount = (...kinds: string[]) => diagTotals.filter((r) => kinds.includes(r.kind)).reduce((a, r) => a + r.n, 0);
  const seen = (t: string) => new Intl.DateTimeFormat("tr-TR", { day: "numeric", month: "short", hour: "2-digit", minute: "2-digit", timeZone: TZ }).format(new Date(t));
  const prompt = (p: string, a: string) => prompts.find((r) => r.prompt === p && r.action === a) ?? { installs: 0, times: 0 };
  const rateShown = prompt("rate", "shown"), rateYes = prompt("rate", "yes"), rateLater = prompt("rate", "later");
  const widgetShown = prompt("widget", "shown"), widgetYes = prompt("widget", "yes"), widgetLater = prompt("widget", "later");
  const shareOf = (shown: { installs: number }) => (n: number) =>
    shown.installs ? `gösterilenlerin %${Math.round((n / shown.installs) * 100)}'i` : "henüz gösterilmedi";
  const share = shareOf(rateShown), widgetShare = shareOf(widgetShown);
  // Only when the last RevenueCat event arrived; the breakdown lives in RevenueCat itself.
  const salesNote = (x: typeof sales) => x.last_event_ms
    ? new Intl.DateTimeFormat("tr-TR", { timeZone: TZ, day: "numeric", month: "short", hour: "2-digit", minute: "2-digit" }).format(new Date(x.last_event_ms))
    : "RevenueCat bildirimi yok";
  const tile = (label: string, value: number, note?: string) =>
    html`<div class="tile"><div class="k">${label}</div><div class="v">${fmt.format(value)}</div>${note ? html`<div class="m">${note}</div>` : ""}</div>`;
  // Premium, split: lifetime purchases (refunds taken off) | monthly subscriptions active now.
  const premiumTile = (x: typeof sales) => html`<div class="tile split">
      <div><div class="k">Premium · Lifetime</div><div class="v">${fmt.format(lifetimeSold(x))}</div></div>
      <div><div class="k">Aylık · aktif</div><div class="v">${fmt.format(x.monthly_active)}</div></div>
      <div class="m">${x.lifetime_refunds ? `${fmt.format(x.lifetime_refunds)} iade düşüldü · ` : ""}${salesNote(x)}</div></div>`;
  const pctTile = (label: string, ratio: number | null, note: string) =>
    html`<div class="tile"><div class="k">${label}</div><div class="v">${ratio === null ? "—" : `%${fmt.format(Math.round(ratio * 1000) / 10)}`}</div><div class="m">${note}</div></div>`;
  return html`
    ${headerView(email, "panel")}

    ${fold("users", "Kullanıcılar", html`
      <div class="tiles kpi">
        ${tile("Toplam okunma", kpi.opens, `eser sayfası açılışı · son 7 günde ${fmt.format(kpi.opens_7d)}`)}
        ${tile("DAU", kpi.dau, `günlük aktif · dün ${fmt.format(kpi.dau_yesterday)}`)}
        ${tile("WAU", kpi.wau, "haftalık aktif · son 7 gün")}
        ${tile("MAU", kpi.mau, "aylık aktif · son 30 gün")}
        ${pctTile("Stickiness (DAU/MAU)", kpi.mau ? kpi.avg_dau_30 / kpi.mau : null, `bağlılık · ortalama DAU ${fmt.format(Math.round(kpi.avg_dau_30 * 10) / 10)}`)}
        ${tile("Toplam kullanıcı", kpi.installs, `son 7 günde ${fmt.format(kpi.new_7d)} yeni`)}
        ${tile("Hesap açan", kpi.accounts, `${fmt.format(kpi.favourites)} favori`)}
        ${premiumTile(sales)}
      </div>
      <div class="card" id="dau">${dauView(dau)}</div>
      <p class="m small">Kullanıcı: uygulamanın bir kurulumu; test build'leri sayılmaz. Toplam okunma: eser sayfalarının kaç kez açıldığı. Stickiness: ortalama DAU / MAU. Premium: Lifetime satışları (Apple'ın onayladığı iadeler düşülerek) ve şu an aktif aylık abonelikler (deneme süresindekiler hariç), RevenueCat'ten.</p>
    `)}

    ${foldPair("quiz", ...engagementSides(engagement, { fmt, dayLabel, tile, chart, num }))}

    ${foldPair("paths", ...pathSides(pathStats, { fmt, dayLabel, tile, chart, num }))}

    ${foldPair("prompts",
      { title: "Değerlendirme istemi", rows: [html`<div class="tiles">
        ${tile("Gösterilen", rateShown.installs, `${fmt.format(rateShown.times)} kez`)}
        ${tile("Evet", rateYes.installs, share(rateYes.installs))}
        ${tile("Sonra", rateLater.installs, share(rateLater.installs))}
      </div>`, html`<details class="note">
        <summary>Ne zaman gösteriliyor?</summary>
        <ul>
          <li>Kullanıcı en az <b>3 farklı günde</b> bir eser sayfası açmış olmalı. Aynı gün içinde birkaç eser açmak tek gün sayılır.</li>
          <li>Kart, bir eserden <b>Bugün ekranına dönüldüğünde</b> yaklaşık 0,7 saniye sonra çıkar. Başka bir sayfa açıksa ya da karşılama tamamlanmamışsa çıkmaz.</li>
          <li>Her uygulama sürümünde <b>en fazla 1 kez</b>, son 365 günde <b>en fazla 3 kez</b> gösterilir.</li>
          <li><b>Evet</b>: kart kapanır ve iOS'un kendi değerlendirme penceresi açılır. iOS bu pencereyi 365 günde en fazla 3 kez gösterir ve kendi kararıyla atlayabilir. Kullanıcının puan verip vermediğini Apple bildirmez; puanlar App Store Connect › Ratings and Reviews'da.</li>
          <li><b>Sonra</b>: kart kapanır. Kurallar tutarsa sonraki sürümde yeniden çıkabilir.</li>
          <li>Kullanıcılar kurulum başına sayılır; aynı kişi iki sürümde iki kez görürse "Gösterilen"de bir kişi, iki kez olarak görünür.</li>
          <li>Widget tanıtımıyla aynı gün çıkmaz.</li>
        </ul>
      </details>`] },
      { title: "Widget tanıtımı", rows: [html`<div class="tiles">
        ${tile("Gösterilen", widgetShown.installs, `${fmt.format(widgetShown.times)} kez`)}
        ${tile("Anladım", widgetYes.installs, widgetShare(widgetYes.installs))}
        ${tile("Sonra", widgetLater.installs, widgetShare(widgetLater.installs))}
      </div>`, html`<details class="note">
        <summary>Ne zaman gösteriliyor?</summary>
        <ul>
          <li>Uygulama en az <b>2 farklı günde</b> açılmış olmalı; ikinci günden itibaren, Bugün ekranında, açılıştan yaklaşık 1,5 saniye sonra çıkar.</li>
          <li>Ana ekranda zaten bir DailyClassical widget'ı varsa <b>hiç çıkmaz</b>. Eser sayfası, karşılama, başka bir sayfa ya da değerlendirme kartı açıksa çıkmaz; değerlendirme kartıyla aynı gün çıkmaz.</li>
          <li><b>Anladım</b>: bir daha çıkmaz. <b>Sonra</b>: 7 gün sonra bir kez daha; toplam en fazla 2 kez.</li>
          <li>Ayarlar › Okuma › Ana ekran widget'ı aynı kartı her zaman açar; oradan açılanlar sayılmaz.</li>
          <li>Kartta adımlar: ana ekranda boş bir yere basılı tut, Düzenle › Widget Ekle, DailyClassical'ı ara ve boyut seç.</li>
        </ul>
      </details>`] })}

    ${fold("ads", html`Reklamdan gelen indirmeler <span class="m">SKAdNetwork ve AdAttributionKit, son 90 gün</span>`, html`
      <div class="tiles">
        ${tile("İndirme", adTotal("installs"), "reklamla gelen yeni kurulum")}
        ${tile("Eser açan", adTotal("read"), "ilk 2 günde")}
        ${tile("Deneme ya da satın alma", adTotal("paid"), "ilk 2 günde")}
      </div>
      ${adGroups.length === 0
        ? html`<p class="m small">Henüz rapor yok.</p>`
        : html`<div class="scroll" style="margin-top:12px"><table>
        <thead><tr><th>Ağ</th><th>Kampanya</th><th class="n">İndirme</th><th class="n">Yeniden</th><th class="n">Eser açan</th><th class="n">Deneme/satın alma</th><th>Son</th></tr></thead>
        <tbody>${adGroups.map((g) => html`<tr>
          <td>${(g.ad_network_id && AD_NETWORKS[g.ad_network_id]) ?? g.ad_network_id ?? "—"}</td>
          <td><code>${g.source_identifier}</code></td>
          ${num(g.installs)}${num(g.redownloads)}${num(g.read)}${num(g.paid)}
          <td class="m">${seen(g.last_seen)}</td>
        </tr>`)}</tbody>
      </table></div>`}
      <details class="note">
        <summary>Bu sayılar nereden geliyor?</summary>
        <ul>
          <li>Bir reklamdan gelen kurulum, iOS tarafından reklam ağına (Meta) bildirilir; Apple aynı raporun bir kopyasını bize de gönderir. Raporda kullanıcıya ya da cihaza dair bir şey yoktur: reklam ağı, kampanya kimliği ve uygulamanın ilk günlerde ne kadar ilerlediğini gösteren bir değer.</li>
          <li>Raporlar 1–3 gün gecikmeli gelir. Bir kampanyadan gelen kurulum azsa Apple ayrıntıyı gizler (yalnızca kaba değer gelir ya da hiç değer gelmez), bu yüzden "Eser açan" ve "Deneme ya da satın alma" eksik sayılabilir.</li>
          <li><b>Kampanya</b> sütunu, reklam ağının kampanyaya verdiği kısa kimliktir; Meta'daki kampanya adına karşılığı Ads Manager'daki kampanya sonuçlarıyla eşleştirilir. Kampanya başına kurulumları Meta Ads Manager da (kendi tahminiyle) gösterir.</li>
          <li>Değerleri 1.2'den itibaren Meta SDK'sı Meta Events Manager'daki şemaya göre verir; panel kaba değere bakar: düşük = açıldı ya da karşılama bitti, orta = bir eser açıldı, yüksek = deneme ya da satın alma.</li>
          <li>Bağlantıyla gelen trafik (Instagram profil bağlantısı, hikâye bağlantısı, trafik kampanyaları) ayrıca App Store Connect › Analytics › Acquisition › Campaigns'te, bağlantıdaki kampanya etiketine (ct) göre görünür.</li>
        </ul>
      </details>
    `)}

    ${fold("links", html`Bağlantı tıklamaları <span class="m">dailyclassical.co/app</span>`, html`
      ${linkFilterForm(linkFilter, links.options)}
      <div class="tiles">
        ${tile("Tıklama", linkTotal("clicks"), filtered ? "seçili etiketlerle" : "bağlantı önizlemeleri hariç")}
        ${tile("Kişi", linkTotal("visitors"), "aynı gün tekrar tıklayan bir kez")}
        ${tile("iPhone/iPad'den", linkTotal("ios"), "uygulamayı indirebilecek olanlar")}
        ${tile("Instagram içinden", linkTotal("instagram"), "Instagram'ın tarayıcısında açılan")}
      </div>
      ${linkTotal("clicks") > 0 ? html`<div class="card" style="margin-top:10px"><div class="ct">Günlük bağlantı tıklamaları</div>${chart(links.daily, "tıklama", "Günlük bağlantı tıklamaları")}</div>` : ""}
      ${linkGroups.length === 0
        ? html`<p class="m small">${filtered || linkFilter.period !== "all" ? "Bu seçimde tıklama yok." : "Henüz tıklama yok."}</p>`
        : html`<div class="scroll" style="margin-top:12px"><table>
        <thead><tr><th>utm_source</th><th>utm_medium</th><th>utm_campaign</th><th>utm_content</th><th class="n">Tıklama</th><th class="n">Kişi</th><th class="n">iOS</th><th>Son</th></tr></thead>
        <tbody>${linkGroups.map((g) => html`<tr>
          ${tagCell(g.source)}${tagCell(g.medium)}${tagCell(g.campaign)}${tagCell(g.content)}
          ${num(g.clicks)}${num(g.visitors)}${num(g.ios)}
          <td class="m">${seen(g.last_seen)}</td>
        </tr>`)}</tbody>
      </table></div>`}
      <details class="note">
        <summary>Bağlantı nasıl kullanılır?</summary>
        <ul>
          <li>Her yerde aynı bağlantı, sonuna nereden geldiğini yazarak: <code>dailyclassical.co/app?utm_source=instagram&amp;utm_medium=profile</code> (profil), <code>…utm_medium=story</code> (hikâye), <code>…utm_source=x&amp;utm_medium=post</code>. İsteğe bağlı <code>utm_campaign</code> (ör. <code>kasim-lansman</code>) ve <code>utm_content</code>. Etiketler küçük harfe çevrilir, Türkçe harfler sadeleşir.</li>
          <li>Yukarıdaki menülerle dönem ve etiket seçilir; her menü, öteki seçimlerle kalan değerleri tıklama sayılarıyla gösterir. "(boş)" o etiketi olmayan tıklamalardır.</li>
          <li>Bağlantı tıklamayı sayar ve kişiyi App Store'a gönderir. IP ya da cihaz kimliği kaydedilmez; "Kişi" yalnızca aynı gün tekrar tıklayanları ayırmak için günlük değişen bir özetten sayılır. Bağlantı önizlemeleri (Instagram, WhatsApp vb.) sayılmaz.</li>
          <li>Tıklayanların kaçının indirdiği bilinmez: App Store araya girdiği için Apple bunu kişi bazında vermez.</li>
        </ul>
      </details>
    `)}

    ${fold("diag", html`Çökmeler ve donmalar <span class="m">MetricKit</span>`, html`
      <div class="tiles">
        ${tile("Çökme", diagCount("crash"), "son 30 gün")}
        ${tile("Donma", diagCount("hang"), "son 30 gün")}
        ${tile("Diğer", diagCount("launch", "cpu", "disk"), "yavaş açılış, aşırı işlemci ya da disk")}
      </div>
      ${diagGroups.length === 0
        ? html`<p class="m small">Henüz rapor yok.</p>`
        : html`<div class="scroll" style="margin-top:12px"><table class="diag">
        <thead><tr><th>Tür</th><th>İmza</th><th class="n">Rapor</th><th>Sürüm</th><th>iOS</th><th>Son</th><th></th></tr></thead>
        <tbody>${diagGroups.map((g) => html`<tr>
          <td>${DIAGNOSTIC_KINDS[g.kind] ?? g.kind}${g.test_only ? html` <span class="m">(test)</span>` : ""}</td>
          <td><code>${g.signature}</code></td>
          ${num(g.n)}
          <td class="m">${g.versions.join(", ")}</td>
          <td class="m">${g.os.join(", ")}</td>
          <td class="m">${seen(g.last_seen)}</td>
          <td><a href="/admin/diagnostics/${g.latest_id}">JSON</a></td>
        </tr>`)}</tbody>
      </table></div>`}
      <details class="note">
        <summary>Raporlar nasıl okunur?</summary>
        <ul>
          <li>Raporları iOS kendisi topluyor ve uygulamaya veriyor: çökme ve donmalar uygulama bir sonraki açıldığında, yavaş açılış, işlemci ve disk raporları yaklaşık bir gün sonra gelir. Kullanıcıya ya da kuruluma dair bir şey içermez; sürüm, iOS, cihaz modeli ve çağrı yığını.</li>
          <li><b>İmza</b> aynı hatanın raporlarını bir araya toplar: tür, çökmelerde sinyal ve uygulamanın kendi kodundaki ilk satır (ikili dosya + adres). Adres, o build'in dSYM'iyle okunur.</li>
          <li>Okumak için: <b>JSON</b>'u indirip Mac'te <code>ios/scripts/symbolicate.sh diagnostic-….json</code>; build'in arşivini bulup satırları dosya adı ve satır numarasıyla yazar.</li>
          <li>Test build'lerinden gelenler "(test)" diye işaretlenir ve kutulardaki sayılara girmez. Raporlar 180 gün saklanır.</li>
        </ul>
      </details>
    `)}

    <details class="fold calbox" id="calendar" open>
      <summary><h2>Takvim <span class="m">hangi gün hangi eser; esere tıklayınca sayılar</span></h2></summary>
      <div class="calnav">
        <button type="button" class="navbtn" id="cal-prev" aria-label="Önceki ay">‹</button>
        <div id="cal-title" class="caltitle"></div>
        <button type="button" class="navbtn" id="cal-next" aria-label="Sonraki ay">›</button>
        <button type="button" class="link" id="cal-today">Bugün</button>
      </div>
      <div class="scroll"><div class="cal" id="cal" role="grid"></div></div>
      <p class="m small">Okuyan: eseri açan kullanıcı. Açılış: eser sayfasının kaç kez açıldığı (aynı kişi birden çok sayılır). Spotify: "Spotify'da aç" dokunuşları.</p>
    </details>
    <dialog id="dlg" class="dlg"><form method="dialog"><button class="close" aria-label="Kapat">×</button></form><div id="dlg-body"></div></dialog>
    <script type="application/json" id="cal-data">${raw(calendarJson(today, schedule, catalogue))}</script>

    ${fold("catalogue", html`Katalog <span class="m"><span id="cat-count">${fmt.format(catalogue.length)}</span> eser</span>`, html`
      <input id="cat-q" class="search" type="search" placeholder="Eser, besteci, ressam, tablo ya da kayıt ara" aria-label="Katalogda ara" autocomplete="off">
      <div class="scroll"><table>
        <thead><tr><th class="n">#</th><th></th><th>Eser</th><th>Tür</th><th>Tablo</th><th>Referans kayıt</th><th>Takvim</th><th class="n">Okuyan</th><th class="n">Açılış</th><th class="n">Spotify</th></tr></thead>
        <tbody id="cat">${catalogue.map((r, i) => html`<tr data-q="${[r.title, r.composer, r.artist, r.painting_title, recordingLabel(r), r.piece_id, r.form].filter(Boolean).join(" ").toLocaleLowerCase("tr")}">
          <td class="n m">${i + 1}</td><td>${thumbCell(r)}</td><td>${pieceCell(r)}</td><td class="m">${r.form}</td><td>${paintingCell(r)}</td><td>${recordingCell(r)}</td>
          <td class="day">${r.next_day ? html`sıradaki ${dayLabel(r.next_day)}` : r.last_day ? html`son ${dayLabel(r.last_day)}` : html`<span class="m">takvimde yok</span>`}${r.times_scheduled > 1 ? html`<div class="m">${r.times_scheduled} kez gösterildi</div>` : ""}</td>
          ${num(r.readers)}${num(r.opens)}${num(r.taps)}</tr>`)}
        </tbody></table></div>
      <p class="m small">Okuyan, açılış ve Spotify tüm zamanların toplamı. Küçük görsele tıklayınca tablonun Wikimedia sayfası açılır.</p>
    `)}
    <script>${raw(FOLD_JS)}</script>
    <script>${raw(ADMIN_JS)}</script>
    <script>${raw(DAU_JS)}</script>`;
}

/** Data the calendar script renders: one entry per scheduled day, plus each piece's all-time totals. */
function calendarJson(today: string, schedule: ScheduleRow[], catalogue: CatalogueRow[]): string {
  const totals = Object.fromEntries(catalogue.map((c) => [c.piece_id, { readers: c.readers, opens: c.opens, taps: c.taps }]));
  const days = Object.fromEntries(schedule.map((r) => [r.day, {
    id: r.piece_id, title: r.title ?? r.piece_id, composer: r.composer ?? "", painting: r.painting_title ?? "", artist: r.artist ?? "",
    paintingHref: paintingHref(r), recording: recordingLabel(r), spotify: r.spotify_album_id ? `https://open.spotify.com/album/${r.spotify_album_id}` : null,
    thumb: thumbSrc(r.piece_id), readers: r.readers, opens: r.opens, taps: r.taps,
  }]));
  return JSON.stringify({ today, days, totals }).replace(/</g, "\\u003c");
}

const nextField = (next: string) => (next ? html`<input type="hidden" name="next" value="${next}">` : "");

export function loginView(error?: string, next = "") {
  return html`<main class="narrow">
    <a class="wordmark" href="/admin" lang="en" style="margin-bottom:28px"><span class="icon" aria-hidden="true">d</span><span>DailyClassical</span></a><h1>Yönetim</h1>
    <form method="post" action="/admin/login" class="stack">${nextField(next)}
      <label for="email">E-posta</label>
      <input id="email" name="email" type="email" autocomplete="email" required autofocus>
      ${error ? html`<p class="err">${error}</p>` : ""}
      <button class="primary">Kod gönder</button>
    </form></main>`;
}

function codeView(email: string, error?: string, next = "") {
  return html`<main class="narrow">
    <a class="wordmark" href="/admin" lang="en" style="margin-bottom:28px"><span class="icon" aria-hidden="true">d</span><span>DailyClassical</span></a><h1>Kodu girin</h1>
    <p class="m">${email} yönetici adresiyse, 6 haneli bir kod gönderdik. Kod 10 dakika geçerli.</p>
    <form method="post" action="/admin/verify" class="stack">${nextField(next)}
      <input type="hidden" name="email" value="${email}">
      <label for="code">Kod</label>
      <input id="code" name="code" inputmode="numeric" autocomplete="one-time-code" pattern="[0-9 ]{6,7}" maxlength="7" required autofocus>
      ${error ? html`<p class="err">${error}</p>` : ""}
      <button class="primary">Giriş yap</button>
    </form>
    <form method="post" action="/admin/login">${nextField(next)}<input type="hidden" name="email" value="${email}"><button class="link">Yeni kod gönder</button></form>
  </main>`;
}

/** The page header: wordmark, the three sections, sign-out. */
export function headerView(email: string, current: "panel" | "messages" | "timings") {
  const tab = (href: string, key: typeof current, label: string) =>
    html`<a href="${href}" class="${key === current ? "on" : ""}" ${key === current ? raw('aria-current="page"') : ""}>${label}</a>`;
  return html`<header class="top">
      <a class="wordmark" href="/admin" lang="en"><span class="icon" aria-hidden="true">d</span><span>DailyClassical</span></a>
      <nav class="tabs">${tab("/admin", "panel", "Dashboard")}${tab("/admin/messages", "messages", "Engage")}${tab("/admin/timings", "timings", "Timings")}</nav>
      <form method="post" action="/admin/logout">
        <button class="out" title="Çıkış · ${email}" aria-label="Çıkış (${email})">${raw(DOOR_ICON)}</button>
      </form>
    </header>
    ${raw(SKELETON)}`;
}

/**
 * Switching between Panel and Engage is a full page load (1–2 s for the Panel's queries). The
 * clicked tab turns on at once and the page under the header gives way to a shimmering skeleton,
 * so the click is seen; a page restored from the back/forward cache drops it again.
 */
const SKELETON = `<div class="skel" aria-hidden="true">
  <div class="sk sk-h"></div>
  <div class="sk-tiles">${'<div class="sk sk-tile"></div>'.repeat(6)}</div>
  <div class="sk sk-h"></div>
  <div class="sk sk-block"></div>
  <div class="sk sk-row"></div><div class="sk sk-row"></div><div class="sk sk-row"></div>
</div>
<div class="sr-only" role="status" aria-live="polite" id="nav-status"></div>
<script>
document.querySelectorAll(".tabs a").forEach((a) => a.addEventListener("click", (e) => {
  if (a.classList.contains("on") || e.metaKey || e.ctrlKey || e.shiftKey || e.button !== 0) return;
  // Paint the skeleton first, then navigate: a fast response (Engage, ~0.8 s) otherwise replaces
  // the page before the browser ever draws it.
  e.preventDefault();
  document.querySelectorAll(".tabs a").forEach((t) => t.classList.toggle("on", t === a));
  document.body.classList.add("navigating");
  window.scrollTo(0, 0);
  document.getElementById("nav-status").textContent = a.textContent + " yükleniyor";
  requestAnimationFrame(() => requestAnimationFrame(() => { location.href = a.href; }));
}));
addEventListener("pageshow", (e) => {
  if (!e.persisted) return;
  document.body.classList.remove("navigating");
  document.querySelectorAll(".tabs a").forEach((t) => t.classList.toggle("on", t.hasAttribute("aria-current")));
});
</script>`;

function closedView() {
  return html`<main class="narrow"><a class="wordmark" href="/admin" lang="en" style="margin-bottom:28px"><span class="icon" aria-hidden="true">d</span><span>DailyClassical</span></a><h1>Yönetim kapalı</h1>
    <p class="m">Sunucuda ADMIN_EMAILS tanımlı değil.</p></main>`;
}

export function page(title: string, body: HtmlEscapedString | Promise<HtmlEscapedString>) {
  return html`<!doctype html><html lang="tr"><head><meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <meta name="robots" content="noindex, nofollow">
  <title>${title} · DailyClassical</title>
  <style>${raw(CSS)}</style></head><body>${body}</body></html>`;
}

/** Fold icon as a CSS mask, so it takes the theme's color. */
const CHEVRON = `url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='none' stroke='%23000' stroke-width='2.2' stroke-linecap='round' stroke-linejoin='round'%3E%3Cpath d='m6 9.5 6 6 6-6'/%3E%3C/svg%3E")`;

const CSS = `
@font-face{font-family:Literata;font-weight:400 600;font-display:swap;src:url(/assets/fonts/literata-latin.woff2) format("woff2");unicode-range:U+0000-00FF,U+0131,U+0152-0153,U+2000-206F}
@font-face{font-family:Literata;font-weight:400 600;font-display:swap;src:url(/assets/fonts/literata-latin-ext.woff2) format("woff2");unicode-range:U+0100-02BA,U+1E00-1E9F}
:root{--bg:#F5F2EC;--surface:#FFFFFF;--ink:#1E1B17;--ink2:#5E5852;--ink3:#7A736B;--rule:rgba(30,27,23,.12);--accent:#6B4A2B;--onaccent:#FFFFFF;--today:rgba(107,74,43,.08);--danger:#B3261E}
@media (prefers-color-scheme:dark){:root{--bg:#111010;--surface:#1C1A18;--ink:#F0EBE3;--ink2:#B3ABA1;--ink3:#8F887F;--rule:rgba(240,235,227,.12);--accent:#D4AE84;--onaccent:#1E1B17;--today:rgba(212,174,132,.10);--danger:#F28B82}}
*{box-sizing:border-box}
body{margin:0;background:var(--bg);color:var(--ink);font:15px/1.45 -apple-system,BlinkMacSystemFont,"Segoe UI",Helvetica,Arial,sans-serif;padding:24px 16px 64px}
body>*{max-width:1200px;margin-left:auto;margin-right:auto}
h1,h2{font-family:Literata,Georgia,serif;font-weight:500;margin:0}
h1{font-size:32px;line-height:1.15}
h2{font-size:22px;margin:40px 0 14px;display:flex;gap:12px;align-items:baseline;flex-wrap:wrap}
h2 .m{font:13px -apple-system,system-ui,sans-serif}
.m{color:var(--ink2)}
.small{font-size:13px;margin:10px 0 0}
a{color:var(--accent)}
.top{display:flex;justify-content:space-between;align-items:center;gap:16px}.wordmark{display:flex;align-items:center;gap:10px;text-decoration:none;color:var(--ink);font:500 18px Literata,Georgia,serif;letter-spacing:-.01em}.wordmark .icon{width:28px;height:28px;border-radius:6.16px;background:#F5F2EC;box-shadow:inset 0 0 0 1px rgba(30,27,23,.12);display:flex;align-items:center;justify-content:center;font:500 22px/1 Literata,Georgia,serif;color:#1E1B17;padding-bottom:2px;flex:none}button.out{display:flex;align-items:center;justify-content:center;width:40px;height:40px;border-radius:50%;border:0;background:transparent;color:var(--ink2);cursor:pointer}button.out:hover{background:var(--surface);color:var(--ink);box-shadow:0 0 0 .5px var(--rule)}
.tabs{display:flex;gap:4px;margin-right:auto;margin-left:12px;background:var(--surface);border-radius:20px;padding:3px;box-shadow:0 0 0 .5px var(--rule)}.tabs a{padding:6px 14px;border-radius:17px;text-decoration:none;color:var(--ink2);font-size:14px;font-weight:500}.tabs a.on{background:var(--accent);color:var(--onaccent)}.tabs a:not(.on):hover{color:var(--ink)}@media (max-width:560px){.top{flex-wrap:wrap}.tabs{order:3;flex:1 0 100%;margin:4px 0 0}.tabs a{flex:1;text-align:center}}
.tiles{display:grid;grid-template-columns:repeat(auto-fit,minmax(132px,1fr));gap:10px}
/* Paired sections (foldPair): rows line up across two columns; stacked below 900 px. */
.pairhead,.pair{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));column-gap:28px}
.pair{row-gap:12px}
.pair>div{min-width:0;display:flex;flex-direction:column}
.pair>div>.tiles{flex:1;grid-template-columns:none;grid-auto-flow:column;grid-auto-columns:minmax(0,1fr);gap:8px}
.pair .tile{padding:12px 11px}
.pair .tile .v{font-size:25px}
.pair>div>.card,.pair>div>.note,.pair>div>.scroll,.pair>div>p{margin-top:0;margin-bottom:0}
.pair .colh{display:none}
.pcol{display:grid;gap:12px;min-width:0}.pcol>.tiles{grid-template-columns:repeat(5,minmax(0,1fr));gap:8px}.pcol>.card,.pcol>.note{margin:0}
@media (max-width:560px){.pcol>.tiles{grid-template-columns:repeat(6,minmax(0,1fr))}.pcol>.tiles>.tile{grid-column:span 2}.pcol>.tiles>.tile:nth-child(n+4){grid-column:span 3}}
@media (max-width:900px){.pairhead,.pair{display:flex;flex-direction:column}.pairhead h2+h2{display:none}.pair>.r{order:1}.pair .colh{display:flex}}
.skel{display:none}
body.navigating>:not(header.top):not(.skel){display:none!important}
body.navigating .skel{display:block;margin-top:28px}
.sk{border-radius:16px;background:linear-gradient(90deg,var(--surface) 0%,var(--today) 50%,var(--surface) 100%);background-size:200% 100%;animation:sk 1.2s ease-in-out infinite;box-shadow:0 0 0 .5px var(--rule)}
.sk-h{height:22px;width:220px;border-radius:8px;margin:12px 0 14px}
.sk-tiles{display:grid;grid-template-columns:repeat(auto-fit,minmax(132px,1fr));gap:10px;margin-bottom:28px}
.sk-tile{height:86px}.sk-block{height:180px;margin-bottom:12px}.sk-row{height:44px;margin-bottom:8px;border-radius:10px}
@keyframes sk{0%{background-position:100% 0}100%{background-position:-100% 0}}
@media (prefers-reduced-motion:reduce){.sk{animation:none}}
.sr-only{position:absolute;width:1px;height:1px;overflow:hidden;clip:rect(0 0 0 0);white-space:nowrap}
.tile,.card{background:var(--surface);border-radius:16px;box-shadow:0 0 0 .5px var(--rule);padding:16px 18px}
.tile{padding:13px 14px;min-width:0}
.tile .k{font-size:12px;color:var(--ink2);white-space:nowrap;overflow:hidden;text-overflow:ellipsis}
.tile .v{font:500 28px/1.2 Literata,Georgia,serif;font-variant-numeric:tabular-nums;margin:3px 0 2px}
.tile .m{font-size:12px;line-height:1.35}
.tile.split{display:grid;grid-template-columns:1fr 1fr;column-gap:0}
.tiles.kpi{grid-template-columns:repeat(4,minmax(0,1fr))}
@media (max-width:640px){.tiles.kpi{grid-template-columns:repeat(2,minmax(0,1fr))}.tiles.kpi>.tile:nth-child(7),.tiles.kpi .split{grid-column:span 2}}
.tile.split>div:nth-child(2){border-left:.5px solid var(--rule);padding-left:12px;margin-left:12px}
.tile.split>.m{grid-column:1/-1}
.card{margin-top:12px}
.note{margin-top:12px;background:var(--surface);border-radius:16px;box-shadow:0 0 0 .5px var(--rule);padding:12px 18px;font-size:14px;line-height:1.5}
.note summary{cursor:pointer;color:var(--accent);font-weight:500}
.filters{display:flex;flex-wrap:wrap;align-items:flex-end;gap:10px;margin:0 0 12px}
.filters label{display:flex;flex-direction:column;gap:4px;min-width:0;flex:1 1 140px;max-width:220px}
.filters select{font:inherit;font-size:15px;padding:8px 10px;border-radius:10px;border:0;box-shadow:inset 0 0 0 .5px var(--rule);background:var(--surface);color:var(--ink);min-width:0;width:100%}
.filters .clear{font-size:14px;padding:10px 0}
code{font:12px/1.4 ui-monospace,SFMono-Regular,Menlo,monospace;word-break:break-all}.diag{min-width:720px}.diag td{white-space:nowrap}.diag td:nth-child(2){min-width:220px;white-space:normal}.diag code{word-break:normal;overflow-wrap:anywhere}
.note ul{margin:10px 0 4px;padding-left:20px}
.note li{margin:6px 0}
.ct{font-size:13px;color:var(--ink2);margin-bottom:8px}
.dauhead{display:flex;flex-wrap:wrap;align-items:center;justify-content:space-between;gap:6px 12px;margin-bottom:10px;position:relative}
.dauhead .ct{margin:0}.dauhead .span{color:var(--ink3);margin-left:4px;white-space:nowrap}
.rng{display:flex;gap:1px;padding:2px;border-radius:14px;box-shadow:inset 0 0 0 .5px var(--rule)}
.rng button{border:0;background:none;color:var(--ink2);font-size:12px;font-weight:500;line-height:1;height:24px;padding:0 9px;border-radius:12px;display:flex;align-items:center;white-space:nowrap}
.rng button:hover{color:var(--ink)}.rng button[aria-pressed=true]{background:var(--accent);color:var(--onaccent)}
.rng .pick{padding:0 7px}.rng button:focus-visible,.rcal button:focus-visible{outline:2px solid var(--accent);outline-offset:1px}
@media (pointer:coarse){.rng button{height:32px;padding:0 11px;border-radius:16px}.rng{border-radius:18px}}
#dau.busy .chart{opacity:.45;transition:opacity .15s .1s}
.rcal{position:absolute;right:0;top:calc(100% + 6px);z-index:5;width:256px;max-width:100%;padding:12px;border-radius:14px;background:var(--surface);box-shadow:0 0 0 .5px var(--rule),0 12px 32px rgba(0,0,0,.28)}
.rcal .rh{display:flex;align-items:center;justify-content:space-between;font-size:13px;font-weight:600;margin-bottom:6px}
.rcal button{border:0;background:none;color:var(--ink);padding:0;font-size:12px;font-variant-numeric:tabular-nums;height:30px}
.rcal .rh button{width:30px;font-size:16px;color:var(--ink2)}
.rcal .rg{display:grid;grid-template-columns:repeat(7,1fr);text-align:center}
.rcal .rg span{font-size:10px;color:var(--ink3);line-height:20px}
.rcal .rg button:disabled{color:var(--ink3);opacity:.45;cursor:default}.rcal .rh button:disabled{opacity:.3;cursor:default}
.rcal .in{background:var(--today)}.rcal .rg button.end{background:var(--accent);color:var(--onaccent);border-radius:8px}
.rcal .rg button:not(:disabled):not(.end):hover{box-shadow:inset 0 0 0 1px var(--accent);border-radius:8px}
.rcal .rf{font-size:12px;color:var(--ink2);margin-top:8px;text-align:center}
.chart{width:100%;height:auto;display:block}
.chart path{fill:var(--accent)}
.chart .hit{fill:transparent}
.chart .bar:hover path{opacity:.75}
.chart .axis{stroke:var(--rule)}
.chart .tick{font:11px -apple-system,system-ui,sans-serif;fill:var(--ink3)}
.chart .val{font:600 8.5px -apple-system,system-ui,sans-serif;fill:var(--ink2);text-anchor:middle;font-variant-numeric:tabular-nums}
.chart .val.up{text-anchor:start}
.scroll{overflow-x:auto;background:var(--surface);border-radius:16px;box-shadow:0 0 0 .5px var(--rule)}
table{width:100%;border-collapse:collapse;font-size:14px}
th,td{text-align:left;padding:10px 14px;border-bottom:.5px solid var(--rule);vertical-align:top}
th{font-size:12px;font-weight:600;color:var(--ink2);white-space:nowrap}
tbody tr:last-child td{border-bottom:0}
td.n,th.n{text-align:right;font-variant-numeric:tabular-nums;white-space:nowrap}
td.day{white-space:nowrap}
tr.today td{background:var(--today)}
tr.today td.day{font-weight:600}
tr.future td{color:var(--ink2)}
.t{font-family:Literata,Georgia,serif;font-size:15px}
td:has(.t){min-width:170px}
.thumb{display:block;width:56px;height:56px;border-radius:8px;overflow:hidden;background:var(--today)}
.thumb img{width:100%;height:100%;object-fit:cover;display:block}
.search{width:100%;margin:0 0 12px;font-size:16px}
.calbox{margin-top:8px}
/* Folding sections (fold, foldPair): the title row opens and shuts the section. */
.fold>summary{list-style:none;cursor:pointer}
.fold>summary::-webkit-details-marker{display:none}
/* The icon: a round button (::before) with a chevron (::after), down when open, right when shut. */
.fold>summary h2{position:relative;padding-left:42px}
.fold>summary h2::before,.fold>summary h2::after{content:"";position:absolute;left:0;top:1px;width:30px;height:30px}
.fold>summary h2::before{border-radius:50%;background:var(--surface);box-shadow:0 0 0 .5px var(--rule),0 1px 2px rgba(30,27,23,.06);transition:background .15s}
.fold>summary h2::after{background:var(--accent);-webkit-mask:${CHEVRON} center/18px no-repeat;mask:${CHEVRON} center/18px no-repeat;transition:transform .2s ease,background .15s}
.fold:not([open])>summary h2::after{transform:rotate(-90deg)}
.fold>summary:hover h2::before{background:var(--accent)}
.fold>summary:hover h2::after{background:var(--onaccent)}
.fold>summary:focus-visible{outline:0}
.fold>summary:focus-visible h2::before{outline:2px solid var(--accent);outline-offset:2px}
.fold:not([open])>summary h2{margin-bottom:0}
.note summary{display:flex;align-items:center;gap:8px;list-style:none}
.note summary::-webkit-details-marker{display:none}
.note summary::before{content:"";flex:none;width:18px;height:18px;background:currentColor;-webkit-mask:${CHEVRON} center/16px no-repeat;mask:${CHEVRON} center/16px no-repeat;transform:rotate(-90deg);transition:transform .2s ease}
.note[open] summary::before{transform:none}
@media (prefers-reduced-motion:reduce){.fold>summary h2::before,.fold>summary h2::after,.note summary::before{transition:none}}
.calnav{display:flex;align-items:center;gap:8px;margin-bottom:10px}
.caltitle{font:500 20px Literata,Georgia,serif;min-width:170px;text-align:center}
.navbtn{width:36px;height:36px;border-radius:18px;border:0;background:var(--surface);box-shadow:0 0 0 .5px var(--rule);color:var(--ink);font-size:20px;line-height:1}
.cal{display:grid;grid-template-columns:repeat(7,minmax(110px,1fr));min-width:770px}
.cal .wd{font-size:12px;font-weight:600;color:var(--ink2);padding:8px 10px;border-bottom:.5px solid var(--rule)}
.cal .cell{min-height:118px;padding:6px;border-right:.5px solid var(--rule);border-bottom:.5px solid var(--rule);display:flex;flex-direction:column;gap:4px}
.cal .cell:nth-child(7n){border-right:0}
.cal .out{background:rgba(127,127,127,.04)}
.cal .out .dn,.cal .out .pc{opacity:.45}
.cal .dn{font-size:13px;color:var(--ink2);text-align:right;padding:2px 4px}
.cal .now .dn{color:var(--onaccent);background:var(--accent);border-radius:12px;align-self:flex-end;min-width:24px;text-align:center}.cal .now{background:var(--today);box-shadow:inset 0 0 0 2px var(--accent)}.cal .now .pc{background:var(--surface)}
.cal .pc{all:unset;cursor:pointer;display:grid;grid-template-columns:34px 1fr;column-gap:6px;align-items:start;padding:4px;border-radius:8px;background:var(--today)}
.cal .pc:hover,.cal .pc:focus-visible{outline:2px solid var(--accent)}
.cal .pc img{width:34px;height:34px;border-radius:6px;object-fit:cover;grid-row:span 3}
.cal .pt{font:500 12px/1.25 Literata,Georgia,serif;display:-webkit-box;-webkit-line-clamp:2;-webkit-box-orient:vertical;overflow:hidden}
.cal .pcm,.cal .pr{font-size:11px;color:var(--ink2)}
.cal .future .pc{background:transparent;box-shadow:inset 0 0 0 .5px var(--rule)}
.dlg{border:0;border-radius:20px;padding:22px;max-width:440px;width:calc(100% - 32px);background:var(--surface);color:var(--ink);box-shadow:0 20px 60px rgba(0,0,0,.3)}
.dlg::backdrop{background:rgba(20,16,12,.45)}
.dlg .close{position:absolute;top:10px;right:12px;border:0;background:none;font-size:24px;color:var(--ink2);width:36px;height:36px}
.dh{display:flex;gap:14px;align-items:center;margin-right:28px}
.dh img{width:72px;height:72px;border-radius:10px;object-fit:cover}
.dt{font:500 19px/1.25 Literata,Georgia,serif;margin:2px 0}
.ds{font-size:12px;font-weight:600;color:var(--ink2);text-transform:uppercase;letter-spacing:.08em;margin:18px 0 8px}
.stats{display:grid;grid-template-columns:repeat(3,minmax(0,1fr));gap:8px}
.st{background:var(--bg);border-radius:12px;padding:10px 12px}
.st .v{font:500 24px Literata,Georgia,serif;font-variant-numeric:tabular-nums}
.st .k{font-size:12px;color:var(--ink2)}
.di{margin-top:16px;display:flex;flex-direction:column;gap:6px;font-size:14px}
td:has(> a:not(.thumb)){min-width:160px}
td:has(> .thumb){width:56px;padding-right:4px}
#cat td{padding:10px}
#cat td.day{white-space:normal;min-width:96px}
#cat td:nth-child(5){min-width:140px}
.narrow{max-width:380px;margin-top:12vh}
.stack{display:flex;flex-direction:column;gap:8px;margin-top:24px}
label{font-size:13px;color:var(--ink2)}
input{font:inherit;font-size:17px;padding:12px 14px;border-radius:12px;border:0;box-shadow:inset 0 0 0 .5px var(--rule);background:var(--surface);color:var(--ink)}
button{font:inherit;cursor:pointer}
.primary{margin-top:8px;height:48px;border:0;border-radius:24px;background:var(--accent);color:var(--onaccent);font-weight:600}
.link{border:0;background:none;color:var(--accent);padding:8px 0;min-height:44px}
.err{color:var(--danger);margin:0}
`;

/** Calendar (month grid, piece per day, modal with counts) and catalogue search. Builds DOM nodes
 *  with textContent only, never innerHTML with data. */
/** Sign-out: an open door with an arrow leaving it. */
const DOOR_ICON = `<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M14 4H6.5A1.5 1.5 0 0 0 5 5.5v13A1.5 1.5 0 0 0 6.5 20H14"/><path d="M10 12h10"/><path d="M17 8.5 20.5 12 17 15.5"/></svg>`;

/**
 * Remembers which sections were folded shut, per browser. A link or redirect to #id inside a folded
 * section (e.g. back to #test-devices after a form) opens that section and scrolls to it.
 */
export const FOLD_JS = `
document.querySelectorAll("details.fold[id]").forEach((d) => {
  const key = "fold:" + location.pathname + ":" + d.id;
  try { if (localStorage.getItem(key) === "0") d.open = false; } catch {}
  d.addEventListener("toggle", () => { try { localStorage.setItem(key, d.open ? "1" : "0"); } catch {} });
});
const target = location.hash.length > 1 && document.getElementById(decodeURIComponent(location.hash.slice(1)));
const folded = target && target.closest("details.fold");
if (folded && !folded.open) { folded.open = true; target.scrollIntoView(); }
`;

const CALENDAR_ICON = `<svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><rect x="3.5" y="5" width="17" height="15.5" rx="2.5"/><path d="M3.5 10h17M8 2.5V6M16 2.5V6"/></svg>`;

/**
 * Daily-active chart range: the presets and the range calendar (first tap starts, second ends)
 * fetch /admin/dau and replace the card's content, so the rest of the page stays as it is.
 */
const DAU_JS = `
(() => {
  const card = document.getElementById("dau");
  if (!card) return;
  const monthFmt = new Intl.DateTimeFormat("tr-TR", { month: "long", year: "numeric", timeZone: "UTC" });
  const dayFmt = new Intl.DateTimeFormat("tr-TR", { day: "numeric", month: "long", year: "numeric", timeZone: "UTC" });
  const utc = (d) => new Date(d + "T00:00:00Z"), iso = (d) => d.toISOString().slice(0, 10);
  let month, from, to, turn = 0;

  async function load(query, focus) {
    const mine = ++turn;
    card.classList.add("busy");
    try {
      const res = await fetch("/admin/dau?" + query);
      if (res.status === 401) { location.reload(); return; }
      if (!res.ok) throw new Error(res.status);
      const text = await res.text();
      if (mine !== turn) return;
      card.innerHTML = text;
      card.querySelector(focus).focus({ preventScroll: true });
    } catch (e) {
      if (mine === turn) card.querySelector(".span").textContent = "yüklenemedi, yeniden deneyin";
    } finally {
      if (mine === turn) card.classList.remove("busy");
    }
  }

  const cal = () => document.getElementById("dau-cal"), pick = () => card.querySelector(".pick");
  function close() { if (cal().hidden) return; cal().hidden = true; pick().setAttribute("aria-expanded", "false"); }

  function draw(focusDay) {
    const { first, today } = pick().dataset, box = cal();
    box.replaceChildren();
    const el = (tag, cls, text) => { const e = document.createElement(tag); if (cls) e.className = cls; if (text != null) e.textContent = text; return e; };
    const head = el("div", "rh");
    const step = (n, label, sign, off) => {
      const b = el("button", null, sign); b.type = "button"; b.setAttribute("aria-label", label); b.disabled = off;
      b.onclick = () => { month.setUTCMonth(month.getUTCMonth() + n); draw(); };
      return b;
    };
    const key = iso(month).slice(0, 7);
    head.append(step(-1, "Önceki ay", "‹", key <= first.slice(0, 7)), el("span", null, monthFmt.format(month)), step(1, "Sonraki ay", "›", key >= today.slice(0, 7)));
    const grid = el("div", "rg");
    for (const w of ["Pt", "Sa", "Ça", "Pe", "Cu", "Ct", "Pz"]) grid.append(el("span", null, w));
    for (let i = (month.getUTCDay() + 6) % 7; i > 0; i--) grid.append(el("span"));
    const d = new Date(month);
    for (; d.getUTCMonth() === month.getUTCMonth(); d.setUTCDate(d.getUTCDate() + 1)) {
      const day = iso(d), b = el("button", null, String(d.getUTCDate()));
      b.type = "button"; b.disabled = day < first || day > today; b.setAttribute("aria-label", dayFmt.format(d));
      if (day === from || day === to) { b.classList.add("end"); b.setAttribute("aria-pressed", "true"); }
      else if (to && day > from && day < to) b.classList.add("in");
      b.onclick = () => {
        if (!from || to) { from = day; to = null; draw(day); return; }
        [from, to] = day < from ? [day, from] : [from, day];
        load("from=" + from + "&to=" + to, ".pick");
      };
      grid.append(b);
      if (day === focusDay) queueMicrotask(() => b.focus());
    }
    box.append(head, grid, el("div", "rf", to ? "Başlangıç gününü seçin" : dayFmt.format(utc(from)) + " · bitiş gününü seçin"));
  }

  card.addEventListener("click", (e) => {
    const b = e.target.closest(".rng button");
    if (!b) return;
    if (b.dataset.r) return load("r=" + b.dataset.r, '[data-r="' + b.dataset.r + '"]');
    if (!cal().hidden) return close();
    ({ from, to } = b.dataset);
    month = utc(to.slice(0, 7) + "-01");
    draw();
    cal().hidden = false;
    b.setAttribute("aria-expanded", "true");
  });
  // Pointer down, not click: drawing the calendar replaces the tapped button before a click gets here.
  document.addEventListener("pointerdown", (e) => { if (!e.target.closest("#dau-cal, #dau .pick")) close(); });
  document.addEventListener("keydown", (e) => { if (e.key === "Escape" && !cal().hidden) { close(); pick().focus(); } });
})();
`;

const ADMIN_JS = `
(() => {
  const data = JSON.parse(document.getElementById("cal-data").textContent);
  const fmt = new Intl.NumberFormat("tr-TR");
  const monthFmt = new Intl.DateTimeFormat("tr-TR", { month: "long", year: "numeric", timeZone: "UTC" });
  const longDay = new Intl.DateTimeFormat("tr-TR", { day: "numeric", month: "long", year: "numeric", weekday: "long", timeZone: "UTC" });
  const el = (tag, cls, text) => { const e = document.createElement(tag); if (cls) e.className = cls; if (text != null) e.textContent = text; return e; };
  const iso = (d) => d.toISOString().slice(0, 10);
  let month = new Date(data.today.slice(0, 7) + "-01T00:00:00Z");

  function render() {
    document.getElementById("cal-title").textContent = monthFmt.format(month);
    const grid = document.getElementById("cal");
    grid.replaceChildren();
    for (const w of ["Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz"]) grid.append(el("div", "wd", w));
    const first = new Date(month);
    const offset = (first.getUTCDay() + 6) % 7;
    const start = new Date(first); start.setUTCDate(1 - offset);
    for (let i = 0; i < 42; i++) {
      const d = new Date(start); d.setUTCDate(start.getUTCDate() + i);
      const key = iso(d);
      if (i >= 35 && d.getUTCMonth() !== month.getUTCMonth()) break;
      const cell = el("div", "cell" + (d.getUTCMonth() !== month.getUTCMonth() ? " out" : "") + (key === data.today ? " now" : "") + (key > data.today ? " future" : ""));
      cell.append(el("div", "dn", String(d.getUTCDate())));
      const p = data.days[key];
      if (p) {
        const b = el("button", "pc"); b.type = "button";
        const img = el("img"); img.src = p.thumb; img.alt = ""; img.loading = "lazy"; img.onerror = () => img.remove();
        b.append(img, el("span", "pt", p.title), el("span", "pcm", p.composer));
        if (key <= data.today) b.append(el("span", "pr", fmt.format(p.readers) + " okuyan"));
        b.onclick = () => openPiece(key, p);
        cell.append(b);
      }
      grid.append(cell);
    }
  }

  function stat(label, value) { const s = el("div", "st"); s.append(el("div", "v", fmt.format(value || 0)), el("div", "k", label)); return s; }
  function link(text, href) { const a = el("a", null, text); a.href = href; a.target = "_blank"; a.rel = "noopener"; return a; }

  function openPiece(key, p) {
    const body = document.getElementById("dlg-body");
    body.replaceChildren();
    const head = el("div", "dh");
    const img = el("img"); img.src = p.thumb; img.alt = ""; img.onerror = () => img.remove();
    const t = el("div"); t.append(el("div", "m", longDay.format(new Date(key + "T00:00:00Z"))), el("div", "dt", p.title), el("div", "m", p.composer));
    head.append(img, t);
    body.append(head);
    body.append(el("div", "ds", key <= data.today ? "O gün" : "Henüz yayında değil"));
    const day = el("div", "stats"); day.append(stat("okuyan", p.readers), stat("açılış", p.opens), stat("Spotify", p.taps));
    body.append(day);
    const tot = data.totals[p.id] || {};
    body.append(el("div", "ds", "Tüm zamanlar"));
    const all = el("div", "stats"); all.append(stat("okuyan", tot.readers), stat("açılış", tot.opens), stat("Spotify", tot.taps));
    body.append(all);
    const info = el("div", "di");
    const pr = el("div"); pr.append(el("span", "m", "Tablo: ")); pr.append(p.paintingHref ? link(p.artist + ", " + p.painting, p.paintingHref) : document.createTextNode(p.artist + ", " + p.painting));
    const rr = el("div"); rr.append(el("span", "m", "Kayıt: ")); rr.append(p.spotify ? link(p.recording, p.spotify) : document.createTextNode(p.recording));
    info.append(pr, rr);
    body.append(info);
    document.getElementById("dlg").showModal();
  }

  document.getElementById("cal-prev").onclick = () => { month.setUTCMonth(month.getUTCMonth() - 1); render(); };
  document.getElementById("cal-next").onclick = () => { month.setUTCMonth(month.getUTCMonth() + 1); render(); };
  document.getElementById("cal-today").onclick = () => { month = new Date(data.today.slice(0, 7) + "-01T00:00:00Z"); render(); };
  document.getElementById("dlg").addEventListener("click", (e) => { if (e.target.id === "dlg") e.target.close(); });
  render();

  // Link filters: a change reloads with only the chosen tags in the address (and the default period left out).
  const lf = document.querySelector(".filters");
  if (lf) for (const s of lf.querySelectorAll("select")) s.addEventListener("change", () => {
    for (const x of lf.querySelectorAll("select")) x.disabled = !x.value || (x.name === "ld" && x.value === "30");
    lf.submit();
  });
  // Back/forward restores the page as it was left, menus disabled for the submit included.
  addEventListener("pageshow", () => { if (lf) for (const x of lf.querySelectorAll("select")) x.disabled = false; });

  const q = document.getElementById("cat-q"), rows = [...document.querySelectorAll("#cat tr")];
  q.addEventListener("input", () => {
    const words = q.value.toLocaleLowerCase("tr").split(/\\s+/).filter(Boolean);
    let n = 0;
    for (const r of rows) { const ok = words.every((w) => r.dataset.q.includes(w)); r.hidden = !ok; if (ok) n++; }
    document.getElementById("cat-count").textContent = words.length ? fmt.format(n) + " / " + fmt.format(rows.length) : fmt.format(rows.length);
  });
})();
`;
