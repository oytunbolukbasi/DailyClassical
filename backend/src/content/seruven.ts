import { existsSync, readFileSync } from "node:fs";
import { fileURLToPath } from "node:url";
import { locales, type Locale } from "../db/schema.js";
import { manifestImage } from "./repository.js";
import { seededRandom, shuffled } from "./quiz.js";
import { downloadUrl, hookImageKey, type SeruvenBuild, type SeruvenCardBuild, type SeruvenMomentBuild } from "./seruven-build.js";

/**
 * Bestecinin Serüveni (1.7): the list (GET /seruven) and one moment or myth (GET /seruven/:id) from
 * backend/data/seruven-<locale>.json (scripts/build-content.ts). Everything is served; the app gates
 * premium moments (each composer's `free` moment and every myth are free).
 */

const dataDir = fileURLToPath(new URL("../../data/", import.meta.url));

export function loadSeruvenData(dir = dataDir): Partial<Record<Locale, SeruvenBuild>> {
  const out: Partial<Record<Locale, SeruvenBuild>> = {};
  for (const l of locales) {
    const file = `${dir}seruven-${l}.json`;
    if (existsSync(file)) out[l] = JSON.parse(readFileSync(file, "utf8"));
  }
  return out;
}

let loaded: Partial<Record<Locale, SeruvenBuild>> | undefined;
/** backend/data/seruven-*.json, read once (routes/seruven.ts, routes/events.ts). */
export const seruvenData = () => (loaded ??= loadSeruvenData());

/** The composers the Serüven home lists first (wave 1, Tier A), then by number of moments, then by name. */
const LEAD_COMPOSERS = ["beethoven", "mozart", "bach", "tchaikovsky", "brahms", "schubert", "haydn", "mahler"];

const hook = (m: SeruvenMomentBuild) => (m.hookImage ? manifestImage(hookImageKey(m.hookImage)) : null);

/** Monday-based week count since 5 Jan 1970: every day of one ISO week gives the same number. */
export const isoWeekIndex = (day: string) => Math.floor((Math.floor(Date.parse(`${day}T00:00:00Z`) / 86_400_000) - 4) / 7);

/**
 * "Bu haftanın serüveni": a fixed shuffle of the FREE items only (each composer's free moment + all
 * myths), one per ISO week, in turn — the showcase never opens onto the paywall (owner, 12 Dec).
 */
export function featuredMoment(build: SeruvenBuild, day: string): string | null {
  const ids = [
    ...build.composers.flatMap((c) => c.moments.filter((m) => m.free).map((m) => m.id)),
    ...build.myths.map((m) => m.id),
  ].sort();
  if (ids.length === 0) return null;
  const order = shuffled(ids, seededRandom("seruven:featured"));
  const n = order.length;
  return order[((isoWeekIndex(day) % n) + n) % n]!;
}

/** The listen card's piece when it is published (else null): the piece page's Serüven bridge (S4) finds stories by it. */
const listenPiece = (m: SeruvenMomentBuild, published: ReadonlySet<string>) => {
  const piece = m.cards.find((c) => c.kind === "listen")?.piece;
  return piece && published.has(piece) ? piece : null;
};

export function seruvenList(build: SeruvenBuild, day: string, published: ReadonlySet<string>) {
  const lead = (id: string) => (LEAD_COMPOSERS.includes(id) ? LEAD_COMPOSERS.indexOf(id) : LEAD_COMPOSERS.length);
  const composers = [...build.composers].sort((a, b) =>
    lead(a.id) - lead(b.id) || b.moments.length - a.moments.length || a.shortName.localeCompare(b.shortName, build.locale));
  return {
    composers: composers.map((c) => ({
      id: c.id,
      name: c.name,
      shortName: c.shortName,
      birthYear: c.birthYear,
      deathYear: c.deathYear,
      portrait: manifestImage(`composers/${c.id}`),
      moments: c.moments.map((m) => ({ id: m.id, title: m.title, place: m.place, placeCaps: m.placeCaps ?? null, year: m.year, free: m.free, hook: hook(m), cardCount: m.cards.length, piece: listenPiece(m, published) })),
    })),
    myths: build.myths.map((m) => ({ id: m.id, title: m.title, place: m.place, placeCaps: m.placeCaps ?? null, composer: m.composer, year: m.year, hook: hook(m), free: true, cardCount: m.cards.length, piece: listenPiece(m, published) })),
    featured: featuredMoment(build, day),
  };
}

function cardImage(image: SeruvenCardBuild["image"]) {
  if (!image) return null;
  const ours = manifestImage(image.key, image.key.startsWith("seruven/") ? image.source : undefined);
  return {
    ...(ours ?? { url: downloadUrl(image.source), thumbUrl: downloadUrl(image.source), width: null, height: null, placeholderColor: null }),
    credit: image.credit,
    licenseUrl: image.licenseUrl,
  };
}

/** One card with only the fields its kind uses. A listen card's `piece` is null until the piece is published. */
export function cardResponse(c: SeruvenCardBuild, published: ReadonlySet<string>) {
  return {
    kind: c.kind,
    ...(c.text !== null && { text: c.text }),
    ...(c.status && { status: c.status }),
    ...(c.image && { image: cardImage(c.image) }),
    ...(c.kind === "quote" && { original: c.original, attribution: c.attribution }),
    ...(c.kind === "verdict" && { verdict: c.verdict, label: c.label }),
    ...(c.kind === "listen" && { piece: c.piece && published.has(c.piece) ? c.piece : null }),
    ...(c.items && { items: c.items }),
  };
}

export function findMoment(build: SeruvenBuild, id: string) {
  for (const c of build.composers) {
    const m = c.moments.find((x) => x.id === id);
    if (m) return { moment: m, composerName: c.name };
  }
  const myth = build.myths.find((x) => x.id === id);
  if (!myth) return null;
  const composer = myth.composer ? build.composers.find((c) => c.id === myth.composer) : undefined;
  return { moment: myth, composerName: composer?.name ?? null };
}

export function momentResponse(build: SeruvenBuild, id: string, published: ReadonlySet<string>) {
  const found = findMoment(build, id);
  if (!found) return null;
  const { moment: m, composerName } = found;
  return {
    id: m.id,
    letter: m.letter,
    myth: m.myth,
    composer: m.composer,
    composerName,
    free: m.free,
    year: m.year,
    title: m.title,
    place: m.place,
    placeCaps: m.placeCaps ?? null,
    hook: hook(m),
    cards: m.cards.map((c) => cardResponse(c, published)),
  };
}

/** Moment and myth ids (POST /events story_open / story_complete). */
export const storyIds = (build: SeruvenBuild | undefined) =>
  new Set(build ? [...build.composers.flatMap((c) => c.moments.map((m) => m.id)), ...build.myths.map((m) => m.id)] : []);
