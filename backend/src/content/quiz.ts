import { createHash } from "node:crypto";
import { existsSync, readFileSync } from "node:fs";
import { fileURLToPath } from "node:url";
import { locales, type Locale } from "../db/schema.js";
import type { QuizBuild, QuizFormat, QuizQuestionBuild } from "./quiz-build.js";
import { manifestImage } from "./repository.js";
import type { ScheduledDay } from "./schedule.js";

/**
 * Daily Quiz (1.7): composition of a day's five questions from the pools that
 * scripts/build-content.ts writes to backend/data/quiz-<locale>.json. Locale-neutral: questions are
 * chosen by id from the English pool (every locale has the same ids), then served in the reader's
 * language. Plan: project-knowledge/1.7-coding-plan.md › API.
 */

const dataDir = fileURLToPath(new URL("../../data/", import.meta.url));

export function loadQuizData(dir = dataDir): Partial<Record<Locale, QuizBuild>> {
  const out: Partial<Record<Locale, QuizBuild>> = {};
  for (const l of locales) {
    const file = `${dir}quiz-${l}.json`;
    if (existsSync(file)) out[l] = JSON.parse(readFileSync(file, "utf8"));
  }
  return out;
}

// --- dates and the seeded RNG ---------------------------------------------------------------------

const dayNumber = (day: string) => Math.floor(Date.parse(`${day}T00:00:00Z`) / 86_400_000);
export const daysBetween = (from: string, to: string) => dayNumber(to) - dayNumber(from);
export const addDays = (day: string, n: number) => new Date((dayNumber(day) + n) * 86_400_000).toISOString().slice(0, 10);

/** #1 on the launch day. */
export const quizNumber = (launch: string, day: string) => daysBetween(launch, day) + 1;

/** A deterministic RNG in [0, 1) seeded by a string (sha256 → mulberry32). */
export function seededRandom(key: string): () => number {
  let a = createHash("sha256").update(key).digest().readUInt32LE(0);
  return () => {
    a = (a + 0x6d2b79f5) >>> 0;
    let t = a;
    t = Math.imul(t ^ (t >>> 15), t | 1);
    t ^= t + Math.imul(t ^ (t >>> 7), t | 61);
    return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
  };
}

export function shuffled<T>(list: readonly T[], random: () => number): T[] {
  const out = [...list];
  for (let i = out.length - 1; i > 0; i--) {
    const j = Math.floor(random() * (i + 1));
    [out[i], out[j]] = [out[j]!, out[i]!];
  }
  return out;
}

// --- publication ----------------------------------------------------------------------------------

/** First scheduled day per piece: the day it was published. From scheduleUntil (oldest first). */
export function firstPublished(days: readonly ScheduledDay[]): Map<string, string> {
  const out = new Map<string, string>();
  for (const { day, pieceId } of days) {
    const current = out.get(pieceId);
    if (!current || day < current) out.set(pieceId, day);
  }
  return out;
}

const publishedBy = (published: ReadonlyMap<string, string>, piece: string, day: string) => {
  const first = published.get(piece);
  return first !== undefined && first <= day;
};

/**
 * A painting question asks which piece the app pairs the painting with, so it is fair only once
 * that piece is in the Library: the answer's piece must be published by `day`.
 */
export function eligibleOn(q: QuizQuestionBuild, day: string, published: ReadonlyMap<string, string>) {
  if (q.format !== "painting" || typeof q.answer !== "number") return true;
  const piece = q.options[q.answer]?.piece ?? q.image?.key.split("/")[1];
  return piece ? publishedBy(published, piece, day) : true;
}

// --- composition ----------------------------------------------------------------------------------

/** General pool: the day's three questions are a mix of formats with these caps. */
const FORMAT_CAPS: Record<QuizFormat, number> = { four: 2, myth: 1, portrait: 1, timeline: 1, painting: 1, letter: 1 };
const FORMAT_WEIGHTS: Record<QuizFormat, number> = { four: 3, myth: 2, portrait: 1.5, painting: 1, letter: 1, timeline: 1 };
export const GENERAL_PER_DAY = 3;
export const NO_REPEAT_DAYS = 60;

type Picker = { random: () => number; lastUsed?: ReadonlyMap<string, number>; dayIndex?: number };

/** Picks `count` questions with the format caps, at most one `hard`, preferring ones not used in the last 60 days. */
function pickMixed(pool: readonly QuizQuestionBuild[], count: number, { random, lastUsed, dayIndex = 0 }: Picker, taken: QuizQuestionBuild[] = []) {
  const picked: QuizQuestionBuild[] = [];
  const all = () => [...taken, ...picked];
  const fresh = (q: QuizQuestionBuild) => {
    const last = lastUsed?.get(q.id);
    return last === undefined || dayIndex - last >= NO_REPEAT_DAYS;
  };
  for (let k = 0; k < count; k++) {
    const used = new Set(all().map((q) => q.id));
    const formats = new Map<QuizFormat, number>();
    for (const q of all()) formats.set(q.format, (formats.get(q.format) ?? 0) + 1);
    const hard = all().filter((q) => q.difficulty === "hard").length;
    const fits = (q: QuizQuestionBuild) => !used.has(q.id) && (formats.get(q.format) ?? 0) < FORMAT_CAPS[q.format] && (q.difficulty !== "hard" || hard < 1);
    let choice: QuizQuestionBuild | undefined;
    for (const filter of [(q: QuizQuestionBuild) => fits(q) && fresh(q), fits, (q: QuizQuestionBuild) => !used.has(q.id)]) {
      const candidates = pool.filter(filter);
      if (candidates.length === 0) continue;
      // Format first (weighted), then a question of that format: the least recently used, ties at random.
      const available = [...new Set(candidates.map((q) => q.format))].sort();
      const total = available.reduce((s, f) => s + FORMAT_WEIGHTS[f], 0);
      let r = random() * total;
      const format = available.find((f) => (r -= FORMAT_WEIGHTS[f]) < 0) ?? available.at(-1)!;
      const ofFormat = shuffled(candidates.filter((q) => q.format === format), random);
      choice = ofFormat.reduce((best, q) => ((lastUsed?.get(q.id) ?? -Infinity) < (lastUsed?.get(best.id) ?? -Infinity) ? q : best));
      break;
    }
    if (!choice) break;
    picked.push(choice);
  }
  return picked;
}

/**
 * The general questions (Q3–Q5) of every day from `launch` to `until`, oldest first. Each day
 * depends on the 60 days before it (no repeats where possible), so days are composed in order;
 * the result is the same for a date whatever `until` is.
 */
export function generalSequence(general: readonly QuizQuestionBuild[], launch: string, until: string, published: ReadonlyMap<string, string>) {
  const pool = [...general].sort((a, b) => a.id.localeCompare(b.id));
  const lastUsed = new Map<string, number>();
  const days = new Map<string, QuizQuestionBuild[]>();
  const n = daysBetween(launch, until);
  for (let i = 0; i <= n; i++) {
    const day = addDays(launch, i);
    const picks = pickMixed(pool.filter((q) => eligibleOn(q, day, published)), GENERAL_PER_DAY, { random: seededRandom(`quiz:general:${day}`), lastUsed, dayIndex: i });
    for (const q of picks) lastUsed.set(q.id, i);
    days.set(day, picks);
  }
  return days;
}

/** Q1–Q2 from the day's piece: friendly or medium, a friendly one first when there is one. */
export function piecePicks(pool: readonly QuizQuestionBuild[] | undefined, day: string): QuizQuestionBuild[] {
  const candidates = shuffled([...(pool ?? [])].filter((q) => q.difficulty !== "hard").sort((a, b) => a.id.localeCompare(b.id)), seededRandom(`quiz:piece:${day}`));
  const first = candidates.find((q) => q.difficulty === "friendly") ?? candidates[0];
  if (!first) return [];
  // The second one in another format when possible (not two myths in a row).
  const rest = candidates.filter((q) => q !== first);
  const second = rest.find((q) => q.format !== first.format || q.format === "four") ?? rest[0];
  return second ? [first, second] : [first];
}

export interface DayComposition {
  day: string;
  number: number;
  pieceId: string | null;
  /** Question ids, in order. */
  ids: string[];
}

/**
 * The five questions of `day`: two from the day's piece, three from the general pool (generalSequence).
 * When the piece has fewer than two questions, the general pool fills in (without touching the
 * no-repeat bookkeeping of later days).
 */
export function composeDay(index: QuizBuild, launch: string, day: string, pieceId: string | null,
  general: ReadonlyMap<string, QuizQuestionBuild[]>, published: ReadonlyMap<string, string>): DayComposition {
  const fromPiece = piecePicks(pieceId ? index.pieces[pieceId] : undefined, day);
  const fromGeneral = general.get(day) ?? [];
  const missing = 5 - fromPiece.length - fromGeneral.length;
  const fill = missing > 0
    ? pickMixed(index.general.filter((q) => eligibleOn(q, day, published)).sort((a, b) => a.id.localeCompare(b.id)), missing,
      { random: seededRandom(`quiz:fill:${day}`) }, [...fromPiece, ...fromGeneral])
    : [];
  return { day, number: quizNumber(launch, day), pieceId, ids: [...fromPiece, ...fromGeneral, ...fill].map((q) => q.id) };
}

/** Quick quiz (premium): `count` random questions from published pieces and the general pool. */
export function quickPicks(index: QuizBuild, count: number, today: string, published: ReadonlyMap<string, string>, random = Math.random) {
  const pool = [
    ...Object.entries(index.pieces).filter(([piece]) => publishedBy(published, piece, today)).flatMap(([, qs]) => qs),
    ...index.general,
  ].filter((q) => eligibleOn(q, today, published));
  const caps: Partial<Record<QuizFormat, number>> = { portrait: 2, timeline: 2, painting: 2, letter: 2 };
  const out: QuizQuestionBuild[] = [];
  const used = new Map<QuizFormat, number>();
  for (const q of shuffled(pool, random)) {
    if (out.length >= count) break;
    if ((used.get(q.format) ?? 0) >= (caps[q.format] ?? Infinity)) continue;
    used.set(q.format, (used.get(q.format) ?? 0) + 1);
    out.push(q);
  }
  return out.map((q) => q.id);
}

// --- response -------------------------------------------------------------------------------------

/** Every question of a pool by id. */
export function questionsById(build: QuizBuild): Map<string, QuizQuestionBuild> {
  return new Map([...Object.values(build.pieces).flat(), ...build.general].map((q) => [q.id, q]));
}

/**
 * The API shape of a question. `links` keeps only published pieces (as of `today`). `image` is our
 * optimized copy (hero URL), else the original. The client shuffles the options.
 */
export function questionResponse(q: QuizQuestionBuild, today: string, published: ReadonlyMap<string, string>) {
  return {
    id: q.id,
    format: q.format,
    difficulty: q.difficulty,
    piece: q.piece,
    prompt: q.prompt,
    options: q.options.map((o) => ({ text: o.text, ...(o.piece && { piece: o.piece }), ...(o.year !== undefined && { year: o.year }) })),
    answer: q.answer,
    fact: q.fact,
    ...(q.verdict && { verdict: q.verdict }),
    ...(q.quote && { quote: q.quote }),
    ...(q.clue && { clue: q.clue }),
    image: q.image ? (manifestImage(q.image.key, q.image.source)?.url ?? q.image.source) : null,
    links: q.links.filter((l) => publishedBy(published, l, today)),
  };
}
export type QuestionResponse = ReturnType<typeof questionResponse>;
