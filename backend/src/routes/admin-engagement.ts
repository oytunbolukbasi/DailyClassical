/**
 * Admin Dashboard: Daily Quiz and Bestecinin Serüveni counters (1.7). Data comes from POST /events
 * (routes/events.ts → quiz_activity, story_activity, migration 0025): one row per install, day and
 * quiz (or story), with start/complete counts and the best score. Test installs are left out.
 */
import { html } from "hono/html";
import { sql } from "../db/client.js";
import { env } from "../env.js";
import { quizNumber } from "../content/quiz.js";
import { seruvenData } from "../content/seruven.js";

/** Days of the per-quiz table and the daily charts. */
export const QUIZ_TABLE_DAYS = 14;
export const CHART_DAYS = 30;

export type QuizKpi = {
  starts_today: number; completes_today: number;
  starts_7d: number; completes_7d: number; solvers_7d: number;
  starts_30d: number; completes_30d: number; solvers_30d: number; avg_score_30d: number | null;
  quick_completes_30d: number; quick_solvers_30d: number; archive_completes_30d: number;
};
export type StoryKpi = {
  opens_7d: number; completes_7d: number; readers_7d: number;
  opens_30d: number; completes_30d: number; readers_30d: number; finishers_30d: number;
};
export type QuizRow = { quiz_number: number; starts: number; completes: number; solvers: number; avg_score: number | null };
export type StoryRow = { story_id: string; opens: number; completes: number; readers: number };
export type DayCount = { day: string; n: number };

export type Engagement = {
  quiz: QuizKpi; story: StoryKpi; quizzes: QuizRow[];
  stories: StoryRow[]; storySplit: StoryRow[];
  quizDaily: DayCount[]; storyDaily: DayCount[];
};

type Timed = <T>(name: string, q: PromiseLike<T>) => Promise<T>;

export async function loadEngagement(today: string, timed: Timed): Promise<Engagement> {
  const quizQ = sql<QuizKpi[]>`
    with q as (
      select qa.* from quiz_activity qa join app_installs i using (install_id) where not i.is_test
    )
    select
      (select coalesce(sum(starts), 0) from q where kind = 'daily' and day = ${today}::date)::int as starts_today,
      (select coalesce(sum(completes), 0) from q where kind = 'daily' and day = ${today}::date)::int as completes_today,
      (select coalesce(sum(starts), 0) from q where kind = 'daily' and day > ${today}::date - 7)::int as starts_7d,
      (select coalesce(sum(completes), 0) from q where kind = 'daily' and day > ${today}::date - 7)::int as completes_7d,
      (select count(distinct install_id) from q where kind = 'daily' and completes > 0 and day > ${today}::date - 7)::int as solvers_7d,
      (select coalesce(sum(starts), 0) from q where kind = 'daily' and day > ${today}::date - 30)::int as starts_30d,
      (select coalesce(sum(completes), 0) from q where kind = 'daily' and day > ${today}::date - 30)::int as completes_30d,
      (select count(distinct install_id) from q where kind = 'daily' and completes > 0 and day > ${today}::date - 30)::int as solvers_30d,
      (select avg(best_score) from q where kind = 'daily' and best_score is not null and day > ${today}::date - 30)::float as avg_score_30d,
      (select coalesce(sum(completes), 0) from q where kind = 'quick' and day > ${today}::date - 30)::int as quick_completes_30d,
      (select count(distinct install_id) from q where kind = 'quick' and completes > 0 and day > ${today}::date - 30)::int as quick_solvers_30d,
      (select coalesce(sum(completes), 0) from q where kind = 'archive' and day > ${today}::date - 30)::int as archive_completes_30d`;
  const current = quizNumber(env.QUIZ_LAUNCH_DATE, today);
  const quizzesQ = sql<QuizRow[]>`
    select qa.quiz_number, sum(qa.starts)::int as starts, sum(qa.completes)::int as completes,
      count(distinct qa.install_id) filter (where qa.completes > 0)::int as solvers,
      avg(qa.best_score)::float as avg_score
    from quiz_activity qa join app_installs i using (install_id)
    where not i.is_test and qa.kind in ('daily', 'archive')
      and qa.quiz_number between ${current - QUIZ_TABLE_DAYS + 1}::int and ${current}::int
    group by qa.quiz_number order by qa.quiz_number desc`;
  const storyQ = sql<StoryKpi[]>`
    with s as (
      select sa.* from story_activity sa join app_installs i using (install_id) where not i.is_test
    )
    select
      (select coalesce(sum(opens), 0) from s where day > ${today}::date - 7)::int as opens_7d,
      (select coalesce(sum(completes), 0) from s where day > ${today}::date - 7)::int as completes_7d,
      (select count(distinct install_id) from s where opens > 0 and day > ${today}::date - 7)::int as readers_7d,
      (select coalesce(sum(opens), 0) from s where day > ${today}::date - 30)::int as opens_30d,
      (select coalesce(sum(completes), 0) from s where day > ${today}::date - 30)::int as completes_30d,
      (select count(distinct install_id) from s where opens > 0 and day > ${today}::date - 30)::int as readers_30d,
      (select count(distinct install_id) from s where completes > 0 and day > ${today}::date - 30)::int as finishers_30d`;
  // Every story read in the last 30 days: the view keeps the top ten and sums free vs. Premium.
  const storiesQ = sql<StoryRow[]>`
    select sa.story_id, sum(sa.opens)::int as opens, sum(sa.completes)::int as completes,
      count(distinct sa.install_id) filter (where sa.opens > 0)::int as readers
    from story_activity sa join app_installs i using (install_id)
    where not i.is_test and sa.day > ${today}::date - 30
    group by sa.story_id order by sum(sa.completes) desc, sum(sa.opens) desc, sa.story_id`;
  const daily = (table: "quiz_activity" | "story_activity", extra: ReturnType<typeof sql>) => sql<DayCount[]>`
    select g::date::text as day, coalesce(sum(a.completes), 0)::int as n
    from generate_series(${today}::date - ${CHART_DAYS - 1}::int, ${today}::date, interval '1 day') g
    left join (select x.day, x.completes from ${sql(table)} x join app_installs i using (install_id)
      where not i.is_test ${extra}) a on a.day = g::date
    group by g order by g`;
  const [[quiz], quizzes, [story], stories, quizDaily, storyDaily] = await Promise.all([
    timed("quiz", quizQ), timed("quizzes", quizzesQ), timed("story", storyQ), timed("stories", storiesQ),
    timed("quizDaily", daily("quiz_activity", sql`and x.kind = 'daily'`)), timed("storyDaily", daily("story_activity", sql``)),
  ]);
  return { quiz: quiz!, story: story!, quizzes, stories: stories.slice(0, 10), storySplit: stories, quizDaily, storyDaily };
}

/** Story id → Turkish title, composer and free flag, from the built Serüven data. */
export function storyInfo(id: string): { title: string; who: string; free: boolean } | null {
  const build = seruvenData().tr;
  if (!build) return null;
  for (const c of build.composers) {
    const m = c.moments.find((x) => x.id === id);
    if (m) return { title: m.title, who: c.name, free: m.free };
  }
  const myth = build.myths.find((x) => x.id === id);
  return myth ? { title: myth.title, who: "Efsane", free: myth.free } : null;
}

/** The calendar day of quiz #n (quiz #1 is QUIZ_LAUNCH_DATE). */
export function quizDay(n: number, launch = env.QUIZ_LAUNCH_DATE): string {
  const d = new Date(`${launch}T00:00:00Z`);
  d.setUTCDate(d.getUTCDate() + n - 1);
  return d.toISOString().slice(0, 10);
}

type Helpers = {
  fmt: Intl.NumberFormat;
  dayLabel: (d: string) => string;
  tile: (label: string, value: number, note?: string) => unknown;
  chart: (series: DayCount[], unit: string, label: string) => unknown;
  num: (n: number) => unknown;
};

export function engagementView(e: Engagement, h: Helpers) {
  const { fmt, dayLabel, tile, chart, num } = h;
  const pct = (a: number, b: number) => (b ? `%${Math.round((a / b) * 100)}` : "—");
  const score = (s: number | null) => (s === null ? "—" : fmt.format(Math.round(s * 10) / 10));
  const q = e.quiz, s = e.story;
  let freeDone = 0, premiumDone = 0;
  for (const r of e.storySplit) {
    const info = storyInfo(r.story_id);
    if (info?.free) freeDone += r.completes; else premiumDone += r.completes;
  }
  const quizChart = e.quizDaily.some((d) => d.n > 0);
  const storyChart = e.storyDaily.some((d) => d.n > 0);
  return html`<div class="pair">
    <section id="quiz">
      <h2>Günün Quiz'i <span class="m">1.7'den itibaren</span></h2>
      <div class="tiles">
        ${tile("Bugün", q.completes_today, `${fmt.format(q.starts_today)} başlama`)}
        ${tile("Son 7 gün", q.completes_7d, `${fmt.format(q.solvers_7d)} kişi`)}
        ${tile("Son 30 gün", q.completes_30d, `${fmt.format(q.solvers_30d)} kişi · ${pct(q.completes_30d, q.starts_30d)} bitirme`)}
        <div class="tile"><div class="k">Ort. puan</div><div class="v">${score(q.avg_score_30d)}<span class="m"> / 5</span></div><div class="m">son 30 gün</div></div>
        ${tile("Hızlı quiz", q.quick_completes_30d, `Premium · ${fmt.format(q.quick_solvers_30d)} kişi`)}
      </div>
      ${quizChart ? html`<div class="card" style="margin-top:10px"><div class="ct">Günlük çözülen quiz, son ${CHART_DAYS} gün</div>${chart(e.quizDaily, "çözülen quiz", "Günlük çözülen quiz")}</div>` : ""}
      ${e.quizzes.length === 0
        ? html`<p class="m small">Henüz çözülen quiz yok.</p>`
        : html`<div class="scroll" style="margin-top:12px"><table>
        <thead><tr><th>Quiz</th><th>Gün</th><th class="n">Başlama</th><th class="n">Bitirme</th><th class="n">Kişi</th><th class="n">Ort. puan</th></tr></thead>
        <tbody>${e.quizzes.map((r) => html`<tr>
          <td>#${r.quiz_number}</td><td class="day">${dayLabel(quizDay(r.quiz_number))}</td>
          ${num(r.starts)}${num(r.completes)}${num(r.solvers)}
          <td class="n">${score(r.avg_score)}</td>
        </tr>`)}</tbody>
      </table></div>`}
      <details class="note">
        <summary>Bu sayılar nasıl okunur?</summary>
        <ul>
          <li>Kutulardaki büyük sayı <b>çözülen</b> quiz: beş sorunun sonuna gelinen; <b>başlama</b>: ilk sorunun açılması. Aynı kişi aynı quiz'i birden çok açarsa her biri sayılır; "kişi" ise bir kez.</li>
          <li><b>Ort. puan</b>: günlük quiz'de, son 30 günde her kişinin o quiz'deki en iyi puanının ortalaması (0–5).</li>
          <li>Tablo son ${QUIZ_TABLE_DAYS} quiz'i gösterir. Geçmiş bir günün quiz'ini sonradan (arşivden) çözenler de o quiz'in satırına eklenir; son 30 günde ${fmt.format(q.archive_completes_30d)} kez. Kutulardaki sayılar yalnızca kendi gününde çözülenler.</li>
          <li><b>Hızlı quiz</b> Premium'da; numarası yok, tabloda görünmez.</li>
          <li>Gün, kullanıcının kendi tarihine göre. Quiz #1, Railway'deki QUIZ_LAUNCH_DATE günü.</li>
        </ul>
      </details>
    </section>

    <section id="seruven">
      <h2>Bestecinin Serüveni <span class="m">1.7'den itibaren</span></h2>
      <div class="tiles">
        ${tile("Son 7 gün", s.completes_7d, `${fmt.format(s.readers_7d)} kişi · ${fmt.format(s.opens_7d)} açılış`)}
        ${tile("Son 30 gün", s.completes_30d, `${pct(s.completes_30d, s.opens_30d)} bitirme`)}
        ${tile("Okuyan", s.readers_30d, `${fmt.format(s.finishers_30d)} kişi bitirdi`)}
        <div class="tile"><div class="k">Ücretsiz / Premium</div><div class="v">${fmt.format(freeDone)}<span class="m"> / ${fmt.format(premiumDone)}</span></div><div class="m">biten hikâye</div></div>
      </div>
      ${storyChart ? html`<div class="card" style="margin-top:10px"><div class="ct">Günlük biten hikâye, son ${CHART_DAYS} gün</div>${chart(e.storyDaily, "biten hikâye", "Günlük biten hikâye")}</div>` : ""}
      ${e.stories.length === 0
        ? html`<p class="m small">Henüz okunan hikâye yok.</p>`
        : html`<div class="scroll" style="margin-top:12px"><table>
        <thead><tr><th>En çok bitirilen 10 hikâye</th><th></th><th class="n">Bitirme</th><th class="n">Açılış</th><th class="n">Kişi</th></tr></thead>
        <tbody>${e.stories.map((r) => {
          const info = storyInfo(r.story_id);
          return html`<tr>
            <td><div class="t">${info?.title ?? r.story_id}</div><div class="m">${info?.who ?? ""}</div></td>
            <td class="m">${info ? (info.free ? "ücretsiz" : "Premium") : ""}</td>
            ${num(r.completes)}${num(r.opens)}${num(r.readers)}
          </tr>`;
        })}</tbody>
      </table></div>`}
      <details class="note">
        <summary>Bu sayılar nasıl okunur?</summary>
        <ul>
          <li>Kutulardaki büyük sayı <b>biten</b> hikâye: son karta gelinen. <b>Açılış</b>: ilk kartın açılması. "Okuyan" ve "Ücretsiz / Premium" son 30 gün. Aynı kişi aynı hikâyeyi birden çok açarsa her biri sayılır.</li>
          <li>Efsaneler de hikâye sayılır ("Efsane" diye işaretli).</li>
          <li>Ücretsiz / Premium ayrımı hikâyenin kendisine göre, okuyanın Premium olup olmadığına göre değil.</li>
        </ul>
      </details>
    </section>
  </div>`;
}
