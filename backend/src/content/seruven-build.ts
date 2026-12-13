import { createHash } from "node:crypto";
import { existsSync, readdirSync, readFileSync } from "node:fs";
import { basename, join, relative } from "node:path";
import { parse as parseYaml } from "yaml";
import { locales, type Locale } from "../db/schema.js";
import type { BuildResult } from "./quiz-build.js";

/**
 * Bestecinin Serüveni: content/seruven/<composer-id>.yaml + content/seruven/myths.yaml (schema:
 * project-knowledge/1.7-coding-plan.md › Serüven YAML schema) → one localized file per locale,
 * written by scripts/build-content.ts to content/build/seruven-<locale>.json and
 * backend/data/seruven-<locale>.json (the copy the API loads, src/content/seruven.ts).
 *
 * Images (scripts/optimize-images.ts, `npm run images -- --only seruven`, kind `seruven`):
 *   hooks    design/quiz-seruven/assets/higgsfield/hooks/<stem>.png, or the pilot file that
 *            design/quiz-seruven/hooks/done-pilot.json maps the stem to → `seruven/<stem lowercased>`
 *   archive  a card's `image.url` (Commons) → `seruven/<moment-id>-<hash of the url>`
 *   app      a card's `image.key` (`composers/<id>` or `paintings/<id>`): the image already in the app
 */

export const CARD_KINDS = ["hook", "text", "quote", "archive", "listen", "sources", "claim", "verdict"] as const;
export type CardKind = (typeof CARD_KINDS)[number];
export const VERDICTS = ["myth", "fact", "half", "unknown"] as const;
export type Verdict = (typeof VERDICTS)[number];
export const STATUSES = ["D", "P", "L"] as const;

/** An image on a card: manifest key, download source and (for CC images) the credit line. */
export interface SeruvenImageRef {
  key: string;
  source: string;
  credit: string | null;
  licenseUrl: string | null;
}

export interface SeruvenCardBuild {
  kind: CardKind;
  text: string | null;
  /** D documented · P probable · L legend (the app shows a "Legend" tag). */
  status: "D" | "P" | "L" | null;
  image: SeruvenImageRef | null;
  /** quote */
  original: string | null;
  attribution: string | null;
  /** listen: piece id (the API sends null until the piece is published). */
  piece: string | null;
  /** verdict */
  verdict: Verdict | null;
  label: string | null;
  /** sources */
  items: string[] | null;
}

export interface SeruvenMomentBuild {
  id: string;
  letter: string;
  /** Composer id; myths may name the composer they are about (or null). */
  composer: string | null;
  myth: boolean;
  free: boolean;
  year: number;
  title: string;
  place: string | null;
  /** The place line in capitals for the story viewer (Turkish İ only on Turkish words); see placeCaps. */
  placeCaps: string | null;
  /** Hook image stem (`beethoven-E`); manifest key `seruven/<stem lowercased>`. */
  hookImage: string | null;
  cards: SeruvenCardBuild[];
}

export interface SeruvenComposerBuild {
  id: string;
  name: string;
  shortName: string;
  birthYear: number | null;
  deathYear: number | null;
  moments: SeruvenMomentBuild[];
}

export interface SeruvenBuild {
  locale: Locale;
  composers: SeruvenComposerBuild[];
  myths: SeruvenMomentBuild[];
}

/** Composers whose names are Turkish: their names get Turkish capitals (İ). */
const TURKISH_COMPOSERS = new Set(["erkin"]);

/**
 * Composer short names and surnames (every locale) that are foreign words in Turkish text, for placeCaps.
 */
export function foreignNames(composers: SeruvenSources["composers"]): Set<string> {
  const out = new Set<string>();
  for (const c of composers) {
    if (TURKISH_COMPOSERS.has(c.id)) continue;
    for (const n of Object.values(c.names ?? {})) {
      if (n?.short) out.add(n.short);
      const last = n?.name?.split(/\s+/).at(-1);
      if (last) out.add(last);
    }
  }
  return out;
}

/**
 * A place line in capitals. EN/DE: plain locale upper case. TR: Turkish capitals (i → İ) except for
 * foreign words, which keep the dotless I ("Heiligenstadt’ta" → "HEILIGENSTADT’TA", "Viyana" → "VİYANA"):
 * a word is foreign when it appears verbatim in the moment's English (or German, `also`) place line
 * or title ("Thüringen"), or is a composer's name (`foreign`, from foreignNames). A suffix after an apostrophe is Turkish.
 */
export function placeCaps(place: string, locale: Locale, en: { place?: string | null; title?: string | null; also?: (string | null | undefined)[] }, foreign: ReadonlySet<string>): string {
  if (locale !== "tr") return place.toLocaleUpperCase(locale);
  const words = (s: string | null | undefined) => (s ?? "").match(/\p{L}+(?:[-.]\p{L}+)*/gu) ?? [];
  const english = new Set([...words(en.place), ...words(en.title), ...(en.also ?? []).flatMap(words)]);
  return place.replace(/(\p{L}+(?:[-.]\p{L}+)*)((?:['’]\p{L}+)?)/gu, (_, word: string, suffix: string) =>
    (english.has(word) || foreign.has(word) ? word.toLocaleUpperCase("en") : word.toLocaleUpperCase("tr")) + suffix.toLocaleUpperCase("tr"));
}

export const hookImageKey = (stem: string) => `seruven/${stem.toLowerCase()}`;
export const archiveImageKey = (momentId: string, url: string) =>
  `seruven/${momentId}-${createHash("sha1").update(url).digest("hex").slice(0, 8)}`;

/** Commons file pages (…/wiki/File:X) download through Special:FilePath; other URLs are used as they are. */
export function downloadUrl(url: string) {
  const m = /^https?:\/\/commons\.wikimedia\.org\/wiki\/File:(.+)$/.exec(url);
  if (!m) return url;
  // PDF/DjVu scans and (often huge) TIFFs: Commons serves a JPEG rendering (the first page) instead.
  return `https://commons.wikimedia.org/wiki/Special:FilePath/${m[1]}${/\.(pdf|djvu|tiff?)$/i.test(m[1]!) ? "?width=3000" : ""}`;
}

/** Hook stem → PNG on disk: hooks/<stem>.png wins over the pilot mapping (done-pilot.json). */
export function hookImageFiles(repoRoot: string): Map<string, string> {
  const base = join(repoRoot, "design/quiz-seruven");
  const files = new Map<string, string>();
  const pilot = join(base, "hooks/done-pilot.json");
  if (existsSync(pilot)) {
    for (const [stem, rel] of Object.entries(JSON.parse(readFileSync(pilot, "utf8")) as Record<string, string>)) {
      const file = join(base, "assets/higgsfield", rel);
      if (existsSync(file)) files.set(stem, file);
    }
  }
  const hooks = join(base, "assets/higgsfield/hooks");
  if (existsSync(hooks)) {
    for (const f of readdirSync(hooks).filter((f) => f.endsWith(".png")).sort()) files.set(f.slice(0, -4), join(hooks, f));
  }
  return files;
}

/** Image pipeline jobs for Serüven (scripts/optimize-images.ts). `file`: a local PNG; `url`: a download. */
export type SeruvenImageJob = { id: string; source: string; file?: string; url?: string; credit?: Record<string, string>; licenseUrl?: string };

export function seruvenImageJobs(repoRoot: string): SeruvenImageJob[] {
  const jobs: SeruvenImageJob[] = [];
  for (const [stem, file] of hookImageFiles(repoRoot)) {
    jobs.push({ id: hookImageKey(stem).slice("seruven/".length), source: relative(repoRoot, file), file });
  }
  const dir = join(repoRoot, "content/seruven");
  for (const f of existsSync(dir) ? readdirSync(dir).filter((f) => f.endsWith(".yaml")).sort() : []) {
    let doc: RawFile;
    try { doc = parseYaml(readFileSync(join(dir, f), "utf8")) ?? {}; } catch { continue; }  // content:build reports it
    for (const m of momentsOf(doc)) {
      for (const c of (Array.isArray(m?.cards) ? m.cards : []) as RawCard[]) {
        const url = c?.image?.url;
        if (!m?.id || typeof url !== "string" || c.image?.key) continue;
        const credit = c.image?.credit;
        jobs.push({
          id: archiveImageKey(String(m.id), url).slice("seruven/".length), source: url, url: downloadUrl(url),
          credit: typeof credit === "string" ? { en: credit } : (credit ?? undefined), licenseUrl: c.image?.license_url ?? undefined,
        });
      }
    }
  }
  // One job per key (the same archive image twice in a moment).
  return [...new Map(jobs.map((j) => [j.id, j])).values()];
}

type RawCard = {
  kind?: string; text?: unknown; status?: string; piece?: string; original?: string; attribution?: unknown;
  verdict?: string; label?: unknown; items?: unknown;
  image?: { url?: string; key?: string; credit?: string | Record<string, string>; license_url?: string } | null;
};
type RawMoment = {
  id?: string; letter?: string; free?: boolean; year?: number; title?: unknown; place?: unknown; hook_image?: string;
  composer?: string; cards?: unknown[];
};
type RawFile = { composer?: string; moments?: RawMoment[]; myths?: RawMoment[] };
const momentsOf = (doc: RawFile): RawMoment[] => (Array.isArray(doc.moments) ? doc.moments : Array.isArray(doc.myths) ? doc.myths : []);

export interface SeruvenSources {
  dir: string;
  repoRoot: string;
  pieceIds: Set<string>;
  composers: { id: string; born?: number | null; died?: number | null; names?: Partial<Record<Locale, { name?: string; short?: string }>>; portrait?: { image_url?: string | null } | null }[];
  paintings: Map<string, string | null>;
  /** Keys in backend/public/images/manifest.json: a hook or archive image must be there or on disk. */
  manifestKeys: Set<string>;
}

export function buildSeruven(src: SeruvenSources): BuildResult<SeruvenBuild> {
  const problems: string[] = [];
  const warnings: string[] = [];
  const builds = Object.fromEntries(locales.map((l) => [l, { locale: l, composers: [], myths: [] } as SeruvenBuild])) as Record<Locale, SeruvenBuild>;
  const hookFiles = hookImageFiles(src.repoRoot);
  const composerById = new Map(src.composers.map((c) => [c.id, c]));
  const seen = new Set<string>();
  const foreign = foreignNames(src.composers);

  const files = existsSync(src.dir) ? readdirSync(src.dir).filter((f) => f.endsWith(".yaml")).sort() : [];
  for (const f of files) {
    const name = basename(f, ".yaml");
    const isMyths = name === "myths";
    let doc: RawFile;
    try {
      doc = parseYaml(readFileSync(join(src.dir, f), "utf8")) ?? {};
    } catch (e) {
      problems.push(`seruven/${f}: YAML ${(e as Error).message.split("\n")[0]}`);
      continue;
    }
    const composerId = isMyths ? null : (doc.composer ?? null);
    if (!isMyths) {
      if (composerId !== name) problems.push(`seruven/${f}: composer "${composerId}" does not match the file name`);
      if (!composerId || !composerById.has(composerId)) problems.push(`seruven/${f}: composer "${composerId}" is not in composers.yaml`);
    }
    const moments = momentsOf(doc);
    if (moments.length === 0) problems.push(`seruven/${f}: no moments`);
    if (!isMyths && moments.filter((m) => m?.free === true).length !== 1) {
      problems.push(`seruven/${f}: exactly one moment must be free: true (found ${moments.filter((m) => m?.free === true).length})`);
    }

    const built: Record<Locale, SeruvenMomentBuild[]> = { en: [], tr: [], de: [] };
    for (const m of moments) {
      const id = typeof m?.id === "string" ? m.id : "?";
      const bad = (msg: string) => problems.push(`seruven/${name} ${id}: ${msg}`);
      const warn = (msg: string) => warnings.push(`seruven/${name} ${id}: ${msg}`);
      if (id === "?") { problems.push(`seruven/${name}: a moment has no id`); continue; }
      if (seen.has(id)) bad("duplicate id");
      seen.add(id);
      const letter = String(m.letter ?? "");
      if (!/^[A-Z]$/.test(letter)) bad(`letter "${letter}" must be one capital letter`);
      const prefix = isMyths ? "myth" : composerId;
      if (id !== `${prefix}-${letter.toLowerCase()}`) bad(`id must be "${prefix}-${letter.toLowerCase()}"`);
      if (typeof m.year !== "number" || !Number.isInteger(m.year)) bad("year must be a number");
      const mythComposer = isMyths ? (m.composer ?? null) : composerId;
      if (isMyths && mythComposer && !composerById.has(mythComposer)) bad(`composer "${mythComposer}" is not in composers.yaml`);

      const l10n = (v: unknown, field: string, required: boolean): Partial<Record<Locale, string>> | null => {
        if (v == null) { if (required) bad(`no ${field}`); return null; }
        if (typeof v === "string") return { en: v, tr: v, de: v };  // language-neutral (names, original titles)
        if (typeof v !== "object" || Array.isArray(v)) { bad(`${field} is not a {en, tr, de} map`); return null; }
        const out = v as Partial<Record<Locale, string>>;
        for (const l of locales) if (typeof out[l] !== "string" || !out[l]!.trim()) bad(`${field}.${l} missing`);
        return out;
      };
      const title = l10n(m.title, "title", true);
      const place = l10n(m.place, "place", !isMyths);

      const hookImage = typeof m.hook_image === "string" ? m.hook_image : null;
      if (!hookImage) bad("no hook_image");
      else if (!hookFiles.has(hookImage) && !src.manifestKeys.has(hookImageKey(hookImage))) {
        bad(`hook image "${hookImage}" is missing (not in assets/higgsfield/hooks, done-pilot.json or the image manifest)`);
      } else if (!src.manifestKeys.has(hookImageKey(hookImage))) {
        warn(`hook image "${hookImage}" is not optimized yet: npm run images -- --only seruven`);
      }

      const rawCards = (Array.isArray(m.cards) ? m.cards : []) as RawCard[];
      if (rawCards.length === 0) bad("no cards");
      const kinds = rawCards.map((c) => c?.kind);
      if (isMyths) {
        if (kinds[0] !== "claim") bad("the first card must be a claim");
        if (kinds[1] !== "verdict") bad("the second card must be a verdict");
      } else if (kinds[0] !== "hook") bad("the first card must be the hook");
      if (kinds.at(-1) !== "sources") bad("the last card must be sources");
      if (!kinds.includes("listen")) warn("no listen card");

      type PerLocale = { [l in Locale]: SeruvenCardBuild };
      const cards: PerLocale[] = [];
      rawCards.forEach((c, i) => {
        const where = `card ${i + 1}`;
        const kind = c?.kind as CardKind;
        if (!CARD_KINDS.includes(kind)) { bad(`${where}: kind "${c?.kind}"`); return; }
        const needsText = kind !== "sources";
        const text = l10n(c.text, `${where} text`, needsText);
        const status = c.status == null ? null : (String(c.status) as "D" | "P" | "L");
        if (status && !STATUSES.includes(status)) bad(`${where}: status "${c.status}" (D, P or L)`);

        let image: SeruvenImageRef | null = null;
        const credit = typeof c.image?.credit === "string" ? { en: c.image.credit } : (c.image?.credit ?? null);
        if (c.image) {
          if (c.image.key) {
            const [kindKey, imageId] = c.image.key.split("/");
            const source = kindKey === "composers" ? composerById.get(imageId ?? "")?.portrait?.image_url
              : kindKey === "paintings" ? src.paintings.get(imageId ?? "") : null;
            if (!source) bad(`${where}: image key "${c.image.key}" is not a composers/<id> portrait or paintings/<id> image`);
            else image = { key: c.image.key, source, credit: null, licenseUrl: null };
          } else if (typeof c.image.url === "string" && /^https:\/\//.test(c.image.url)) {
            const key = archiveImageKey(id, c.image.url);
            if (!src.manifestKeys.has(key)) warn(`${where}: archive image not optimized yet: npm run images -- --only seruven`);
            image = { key, source: c.image.url, credit: null, licenseUrl: c.image.license_url ?? null };
          } else bad(`${where}: image needs an https url or a key`);
        }

        let piece: string | null = null;
        if (kind === "listen") {
          piece = typeof c.piece === "string" ? c.piece : null;
          if (!piece) bad(`${where}: listen card without piece`);
          else if (!src.pieceIds.has(piece)) bad(`${where}: piece "${piece}" has no guide in content/en/pieces`);
        }
        const attribution = kind === "quote" ? l10n(c.attribution, `${where} attribution`, false) : null;
        let verdict: Verdict | null = null;
        let label: Partial<Record<Locale, string>> | null = null;
        if (kind === "verdict") {
          verdict = c.verdict as Verdict;
          if (!VERDICTS.includes(verdict)) bad(`${where}: verdict "${c.verdict}" (myth, fact, half or unknown)`);
          label = l10n(c.label, `${where} label`, true);
        }
        // Sources: a list of short lines (not localized), or one list per locale.
        let items: Partial<Record<Locale, string[]>> | null = null;
        if (kind === "sources") {
          if (Array.isArray(c.items)) items = { en: c.items.map(String), tr: c.items.map(String), de: c.items.map(String) };
          else if (c.items && typeof c.items === "object") {
            items = c.items as Partial<Record<Locale, string[]>>;
            for (const l of locales) if (!Array.isArray(items[l])) bad(`${where}: items.${l} missing`);
          } else if (!text) bad(`${where}: sources card without items`);
        }

        const card = {} as PerLocale;
        for (const l of locales) {
          card[l] = {
            kind, text: text ? (text[l] ?? text.en ?? null) : null, status,
            image: image ? { key: image.key, source: image.source, credit: image.key.startsWith("seruven/") && credit ? (credit[l] ?? credit.en ?? null) : null, licenseUrl: image.licenseUrl } : null,
            original: kind === "quote" && typeof c.original === "string" ? c.original : null,
            attribution: attribution ? (attribution[l] ?? attribution.en ?? null) : null,
            piece, verdict, label: label ? (label[l] ?? label.en ?? null) : null,
            items: items ? (items[l] ?? items.en ?? []).map(String) : null,
          };
        }
        cards.push(card);
      });

      for (const l of locales) {
        built[l].push({
          id, letter, composer: mythComposer, myth: isMyths, free: isMyths ? true : m.free === true, year: Number(m.year),
          title: title ? (title[l] ?? title.en ?? "") : "", place: place ? (place[l] ?? place.en ?? null) : null,
          placeCaps: place && (place[l] ?? place.en) ? placeCaps((place[l] ?? place.en)!, l, { place: place.en, title: title?.en, also: [place.de, title?.de] }, foreign) : null,
          hookImage, cards: cards.map((c) => c[l]),
        });
      }
    }

    for (const l of locales) {
      const list = built[l].sort((a, b) => a.year - b.year);
      if (isMyths) builds[l].myths.push(...list);
      else if (composerId) {
        const c = composerById.get(composerId);
        const names = c?.names?.[l] ?? c?.names?.en;
        builds[l].composers.push({
          id: composerId, name: names?.name ?? composerId, shortName: names?.short ?? names?.name ?? composerId,
          birthYear: c?.born ?? null, deathYear: c?.died ?? null, moments: list,
        });
      }
    }
  }
  return { builds, problems, warnings };
}
