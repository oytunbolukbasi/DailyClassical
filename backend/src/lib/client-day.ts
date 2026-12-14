/**
 * Calendar days the content endpoints accept from clients (?date=, ?until=, ?today=).
 *
 * Each distinct day is a database query and an in-process cache entry (lib/memo.ts), and a day
 * ahead of the schedule would show content before it is published. So client days are clamped:
 * - at most the server's UTC date + 1: the furthest time zone (UTC+14) is one day ahead of UTC;
 * - at least SCHEDULE_START: Today pages back through every published day, but nothing exists
 *   before the first one.
 */

/**
 * content/schedule.yaml `start`: the first scheduled day. The schedule is append only, so this
 * never moves; db:seed deletes any day before it. test/client-day.test.ts checks the two agree.
 */
export const SCHEDULE_START = "2026-11-09";

const DAY = /^\d{4}-\d{2}-\d{2}$/;

/** The server's UTC date, YYYY-MM-DD. */
export const utcToday = () => new Date().toISOString().slice(0, 10);

/** "2026-12-31" + 1 → "2027-01-01" (UTC calendar arithmetic). */
export function shiftDay(day: string, n: number): string {
  const d = new Date(`${day}T00:00:00Z`);
  d.setUTCDate(d.getUTCDate() + n);
  return d.toISOString().slice(0, 10);
}

/** A real YYYY-MM-DD date ("2026-02-31" is not). */
export function isDay(value: string | undefined): value is string {
  if (!value || !DAY.test(value)) return false;
  const t = Date.parse(`${value}T00:00:00Z`);
  return !Number.isNaN(t) && new Date(t).toISOString().slice(0, 10) === value;
}

/**
 * The reader's day from a query value, clamped to [earliest, today + 1]. A missing or malformed
 * value is the server's today, as before.
 */
export function clientDay(value: string | undefined, today = utcToday(), earliest = SCHEDULE_START): string {
  if (!isDay(value)) return today;
  const latest = shiftDay(today, 1);
  const floor = earliest < today ? earliest : today;  // never past today (a clock before the schedule)
  if (value > latest) return latest;
  return value < floor ? floor : value;
}
