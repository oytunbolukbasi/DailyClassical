/**
 * Admin Dashboard: Dinleme Yolları (1.8). Data: path_activity (POST /events, migration 0029), one row
 * per install, day, path and step (step 0 = the path itself), and paywall_activity for the paywall
 * opened from a path. Test installs are left out. Same shape as the quiz and Serüven sides.
 */
import { html } from "hono/html";
import { pathsData } from "../content/paths.js";
import { sql } from "../db/client.js";
import { CHART_DAYS, type DayCount, type Helpers, type Side, type Timed } from "./admin-engagement.js";

/** A reader counts as stopped after this many days without a step. */
export const STOPPED_AFTER_DAYS = 7;

export type PathKpi = {
  openers_30d: number; starters_30d: number; finishers_30d: number;
  steps_today: number; steps_7d: number; steps_30d: number; listeners_30d: number; paywall_30d: number;
};
/** One path since it exists: people who opened its page or a step, opened a step, finished it. */
export type PathRow = { path_id: string; openers: number; starters: number; finishers: number };
/** People who stopped: the last step they marked (0 = opened a step, marked none). */
export type PathStop = { path_id: string; last_step: number; people: number };
export type PathStats = { kpi: PathKpi; paths: PathRow[]; stops: PathStop[]; daily: DayCount[] };

export async function loadPathStats(today: string, timed: Timed): Promise<PathStats> {
  const kpiQ = sql<PathKpi[]>`
    with p as (
      select pa.* from path_activity pa join app_installs i using (install_id)
      where not i.is_test and pa.day > ${today}::date - 30
    )
    select
      (select count(distinct install_id) from p)::int as openers_30d,
      (select count(distinct install_id) from p where step > 0)::int as starters_30d,
      (select count(distinct install_id) from p where step = 0 and completes > 0)::int as finishers_30d,
      (select count(*) from p where step > 0 and completes > 0 and day = ${today}::date)::int as steps_today,
      (select count(*) from p where step > 0 and completes > 0 and day > ${today}::date - 7)::int as steps_7d,
      (select count(*) from p where step > 0 and completes > 0)::int as steps_30d,
      (select count(distinct install_id) from p where step > 0 and completes > 0)::int as listeners_30d,
      (select coalesce(sum(w.opens), 0) from paywall_activity w join app_installs i using (install_id)
        where not i.is_test and w.source = 'paths' and w.day > ${today}::date - 30)::int as paywall_30d`;
  const pathsQ = sql<PathRow[]>`
    select pa.path_id, count(distinct pa.install_id)::int as openers,
      count(distinct pa.install_id) filter (where pa.step > 0)::int as starters,
      count(distinct pa.install_id) filter (where pa.step = 0 and pa.completes > 0)::int as finishers
    from path_activity pa join app_installs i using (install_id)
    where not i.is_test group by pa.path_id`;
  const stopsQ = sql<PathStop[]>`
    with r as (
      select pa.install_id, pa.path_id, max(pa.day) as last_day,
        coalesce(max(pa.step) filter (where pa.step > 0 and pa.completes > 0), 0) as last_step,
        bool_or(pa.step > 0) as started, bool_or(pa.step = 0 and pa.completes > 0) as finished
      from path_activity pa join app_installs i using (install_id)
      where not i.is_test group by pa.install_id, pa.path_id
    )
    select path_id, last_step::int as last_step, count(*)::int as people from r
    where started and not finished and last_day <= ${today}::date - ${STOPPED_AFTER_DAYS}::int
    group by path_id, last_step order by people desc, last_step`;
  const dailyQ = sql<DayCount[]>`
    select g::date::text as day, count(a.day)::int as n
    from generate_series(${today}::date - ${CHART_DAYS - 1}::int, ${today}::date, interval '1 day') g
    left join (select x.day from path_activity x join app_installs i using (install_id)
      where not i.is_test and x.step > 0 and x.completes > 0) a on a.day = g::date
    group by g order by g`;
  const [[kpi], paths, stops, daily] = await Promise.all([
    timed("pathKpi", kpiQ), timed("paths", pathsQ), timed("pathStops", stopsQ), timed("pathDaily", dailyQ),
  ]);
  return { kpi: kpi!, paths, stops, daily };
}

/** Left: tiles, the daily chart, notes. Right: every path with its completion rate and where people stop. */
export function pathSides(e: PathStats, h: Helpers): [Side, Side] {
  const { fmt, tile, chart, num } = h;
  const pct = (a: number, b: number) => (b ? `%${Math.round((a / b) * 100)}` : "—");
  const k = e.kpi, all = pathsData().tr?.paths ?? [];
  const rows = new Map(e.paths.map((r) => [r.path_id, r]));
  const stop = (id: string) => {
    const s = e.stops.find((x) => x.path_id === id);  // the list comes with the most people first
    if (!s) return "—";
    return `${s.last_step === 0 ? "1. adımı bitirmeden" : `${s.last_step}. adımdan sonra`} · ${fmt.format(s.people)} kişi`;
  };
  return [
    { title: "Dinleme Yolları", rows: [
      // One row, so the tall table beside it does not stretch the tiles.
      html`<div class="pcol"><div class="tiles">
        ${tile("Yol açan", k.openers_30d, "kişi, son 30 gün")}
        ${tile("Başlayan", k.starters_30d, `${pct(k.starters_30d, k.openers_30d)} · bir adım açtı`)}
        ${tile("Bitiren", k.finishers_30d, "en az bir yolu")}
        ${tile("Dinlenen adım", k.steps_30d, `bugün ${fmt.format(k.steps_today)} · 7 günde ${fmt.format(k.steps_7d)}`)}
        ${tile("Paywall", k.paywall_30d, "yollardan açılış")}
      </div>
      ${e.daily.some((d) => d.n > 0)
        ? html`<div class="card"><div class="ct">Günlük dinlenen adım, son ${CHART_DAYS} gün</div>${chart(e.daily, "dinlenen adım", "Günlük dinlenen adım")}</div>` : ""}
      <details class="note">
        <summary>Bu sayılar nasıl okunur?</summary>
        <ul>
          <li><b>Dinlenen adım</b>: "Dinledim" ile işaretlenen adım. Bir kişi aynı adımı aynı gün yeniden işaretlerse bir kez sayılır.</li>
          <li><b>Başlayan</b>, yolun en az bir adımını açan; <b>bitiren</b>, bütün adımlarını işaretleyen kişi.</li>
          <li>Tablo yayından bu yana herkesi sayar. <b>En çok bırakılan yer</b>, yolu bitirmeyip ${STOPPED_AFTER_DAYS} gündür açmayanların işaretlediği son adımdır.</li>
          <li>iOS 1.8 ve sonrası; eski sürümlerde Dinleme Yolları yok.</li>
        </ul>
      </details></div>`,
    ] },
    { title: "Yol yol", rows: [
      e.paths.length === 0
        ? html`<p class="m small">Henüz açılan yol yok.</p>`
        : html`<div class="scroll"><table>
        <thead><tr><th>Yol</th><th class="n">Açan</th><th class="n">Başlayan</th><th class="n">Bitiren</th><th class="n">Bitirme</th><th>En çok bırakılan yer</th></tr></thead>
        <tbody>${all.map((p) => {
          const r = rows.get(p.id) ?? { openers: 0, starters: 0, finishers: 0 };
          return html`<tr>
            <td><div class="t">${p.shortName ?? p.name}</div><div class="m">${p.steps.length} adım · ${p.free ? "ücretsiz" : "Premium"}</div></td>
            ${num(r.openers)}${num(r.starters)}${num(r.finishers)}
            <td class="n">${pct(r.finishers, r.starters)}</td><td class="m">${stop(p.id)}</td>
          </tr>`;
        })}</tbody>
      </table></div>`,
    ] },
  ];
}
