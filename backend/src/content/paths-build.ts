import { readdirSync, readFileSync } from "node:fs";
import { join } from "node:path";
import { parse as parseYaml } from "yaml";
import { type Locale, locales } from "../db/schema.js";
import type { ParsedPiece } from "./types.js";

/**
 * Dinleme Yolları / Listening paths (1.8): content/paths/*.yaml → paths-<locale>.json.
 * Each file holds one path in all languages:
 *
 *   id, order, free (every step open to all; otherwise only step 1), cover (a step's piece id)
 *   name, hook, intro, closing {en, tr, de}; short_name {…} and learn {en: [...], …} are optional
 *   steps: - piece, movement ("II"), spotify (the movement's track),
 *            title {…}, bridge {…} ("Why this now"), teaser {…} (one line, also in the reminder)
 *
 * Tempo and length come from the piece's own movement table. Readers' progress is stored by path id
 * and step number: never rename a published path or reorder its steps; add steps at the end.
 */
export type PathStepBuild = {
  pieceId: string;
  /** Movement number in the piece (1-based) and its numeral. */
  movement: number;
  numeral: string;
  title: string;
  /** Null when it would only repeat the title (a one-movement piece). */
  tempo: string | null;
  durationSec: number;
  bridge: string;
  teaser: string;
  spotifyUrl: string;
};
export type PathBuild = {
  id: string;
  free: boolean;
  name: string;
  /** For narrow places (cards, notifications, the Today capsule); else `name`. */
  shortName: string | null;
  hook: string;
  intro: string;
  learn: string[];
  closing: string;
  cover: string;
  steps: PathStepBuild[];
};
export type PathsBuild = { locale: Locale; paths: PathBuild[] };

/** Steps run 6 to 16 minutes (founder, 13 Dec); a little under or over only warns. */
const MAX_STEP_SEC = 16 * 60 + 30;

export function buildPaths({ dir, pieces }: { dir: string; pieces: Partial<Record<Locale, ParsedPiece[]>> }) {
  const problems: string[] = [], warnings: string[] = [];
  const sources = readdirSync(dir).filter((f) => f.endsWith(".yaml")).map((file) => ({ file, raw: parseYaml(readFileSync(join(dir, file), "utf8")) }));
  return { builds: buildFrom(sources, pieces, problems, warnings), problems, warnings };
}

export function buildFrom(
  sources: { file: string; raw: any }[], pieces: Partial<Record<Locale, ParsedPiece[]>>, problems: string[], warnings: string[],
): Record<Locale, PathsBuild> {
  const ids = new Set<string>();
  for (const { file, raw } of sources) {
    if (!/^[a-z0-9-]+$/.test(raw?.id ?? "")) problems.push(`${file}: bad id`);
    if (ids.has(raw?.id)) problems.push(`${file}: duplicate id ${raw.id}`);
    ids.add(raw?.id);
    if (typeof raw?.order !== "number" || typeof raw?.free !== "boolean") problems.push(`${file}: order and free are required`);
    if (!Array.isArray(raw?.steps) || raw.steps.length < 3) problems.push(`${file}: needs at least 3 steps`);
    if (raw?.steps && !raw.steps.some((s: any) => s.piece === raw.cover)) problems.push(`${file}: cover ${raw.cover} is not one of its pieces`);
  }
  const sorted = [...sources].sort((a, b) => a.raw.order - b.raw.order);
  const build = (locale: Locale): PathsBuild => {
    const byId = new Map((pieces[locale] ?? []).map((p) => [p.meta.id, p]));
    const text = (file: string, field: string, v: any): string => {
      const t = v?.[locale];
      if (typeof t !== "string" || t.trim() === "") { problems.push(`${file}: ${field} [${locale}] is missing`); return ""; }
      return t.trim();
    };
    return {
      locale,
      paths: sorted.map(({ file, raw }) => ({
        id: raw.id,
        free: raw.free,
        name: text(file, "name", raw.name),
        shortName: raw.short_name ? text(file, "short_name", raw.short_name) : null,
        hook: text(file, "hook", raw.hook),
        intro: text(file, "intro", raw.intro),
        learn: raw.learn ? (raw.learn[locale] ?? (problems.push(`${file}: learn [${locale}] is missing`), [])) : [],
        closing: text(file, "closing", raw.closing),
        cover: raw.cover,
        steps: (raw.steps ?? []).map((s: any, i: number): PathStepBuild => {
          const at = `step ${i + 1}`;
          const title = text(file, `${at} title`, s.title);
          const m = byId.get(s.piece)?.document.movements.find((x) => x.numeral === s.movement);
          if (!byId.has(s.piece)) problems.push(`${file}: ${at}: unknown piece ${s.piece} [${locale}]`);
          else if (!m) problems.push(`${file}: ${at}: ${s.piece} has no movement ${s.movement} [${locale}]`);
          else if (m.durationSec === null) problems.push(`${file}: ${at}: ${s.piece} ${s.movement} has no duration [${locale}]`);
          if (locale === "en" && m?.durationSec && m.durationSec > MAX_STEP_SEC) warnings.push(`${file}: ${at} is ${Math.round(m.durationSec / 60)} minutes`);
          if (!/^https:\/\/open\.spotify\.com\/track\/[A-Za-z0-9]+$/.test(s.spotify ?? "")) problems.push(`${file}: ${at}: spotify must be a track link`);
          const tempo = m?.tempo ?? m?.title ?? null;
          return {
            pieceId: s.piece, movement: m?.index ?? 0, numeral: s.movement, title,
            tempo: tempo === title ? null : tempo,
            durationSec: m?.durationSec ?? 0,
            bridge: text(file, `${at} bridge`, s.bridge),
            teaser: text(file, `${at} teaser`, s.teaser),
            spotifyUrl: s.spotify,
          };
        }),
      })),
    };
  };
  return Object.fromEntries(locales.map((l) => [l, build(l)])) as Record<Locale, PathsBuild>;
}
