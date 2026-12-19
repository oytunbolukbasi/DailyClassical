import { existsSync, readFileSync } from "node:fs";
import { fileURLToPath } from "node:url";
import { type Locale, locales } from "../db/schema.js";
import type { PathsBuild } from "./paths-build.js";

/**
 * Dinleme Yolları (1.8): backend/data/paths-<locale>.json (scripts/build-content.ts), read once.
 * Served whole (routes/paths.ts); the app holds the Premium gate (a `free` path is open to all, in
 * the others only step 1).
 */
const dataDir = fileURLToPath(new URL("../../data/", import.meta.url));

let loaded: Partial<Record<Locale, PathsBuild>> | undefined;
export function pathsData(): Partial<Record<Locale, PathsBuild>> {
  return (loaded ??= Object.fromEntries(
    locales.map((l) => [l, `${dataDir}paths-${l}.json`] as const).filter(([, f]) => existsSync(f)).map(([l, f]) => [l, JSON.parse(readFileSync(f, "utf8"))]),
  ));
}

/** Path id → number of steps (events, progress, panel). */
export const pathSteps = (build: PathsBuild | undefined = pathsData().en): ReadonlyMap<string, number> =>
  new Map((build?.paths ?? []).map((p) => [p.id, p.steps.length]));
