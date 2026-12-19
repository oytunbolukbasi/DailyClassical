/**
 * When the push loop has to ask the database. The loop ticks once a minute, but a query every
 * minute keeps Neon's compute awake day and night (18 December 2026: the free plan's 100 CU-hours
 * ran out and the API went down). So it remembers the time of the next campaign and asks only
 * when that time comes, when a campaign was just written here, and once an hour in case another
 * instance wrote one (two run for a moment during a deploy).
 */
export const RECHECK_MS = 60 * 60_000;

export class PushClock {
  private nextAt = 0; // the first tick always asks
  private changes = 0;

  /** A campaign was written: the next tick asks. */
  wake(): void {
    this.changes++;
    this.nextAt = 0;
  }

  due(now: number): boolean {
    return now >= this.nextAt;
  }

  /** Asks `look` for the next campaign's time (null: none). A failure leaves the next tick due. */
  async run(now: number, look: () => Promise<Date | null>): Promise<void> {
    const before = this.changes;
    const next = await look();
    if (this.changes !== before) return; // written while we looked
    this.nextAt = Math.min(now + RECHECK_MS, next?.getTime() ?? Infinity);
  }
}

export const pushClock = new PushClock();
