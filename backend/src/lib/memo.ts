/**
 * A small in-process cache for content queries. Content changes only when it is seeded (a deploy
 * or the content-publish workflow), so a short TTL keeps responses fast without serving anything
 * stale for long; clients and CDNs already cache for 5 minutes (routes/content.ts).
 * Concurrent misses for the same key share one query.
 *
 * Least recently used entries go first past MAX_ENTRIES: keys come partly from request values
 * (days, piece ids), so memory stays bounded whatever clients send.
 */
export const MAX_ENTRIES = 1000;
const entries = new Map<string, { expires: number; value: Promise<unknown> }>();

export function memo<T>(key: string, ttlMs: number, load: () => Promise<T>): Promise<T> {
  const now = Date.now();
  const hit = entries.get(key);
  entries.delete(key);  // re-inserted below: a Map iterates oldest first
  if (hit && hit.expires > now) {
    entries.set(key, hit);
    return hit.value as Promise<T>;
  }
  const value = load();
  entries.set(key, { expires: now + ttlMs, value });
  // A failed query is not cached.
  value.catch(() => { if (entries.get(key)?.value === value) entries.delete(key); });
  if (entries.size > MAX_ENTRIES) entries.delete(entries.keys().next().value!);
  return value;
}

/** Drops every entry (tests, or after seeding in-process). */
export function clearMemo() {
  entries.clear();
}

/** Entries held (tests). */
export function memoSize() {
  return entries.size;
}
