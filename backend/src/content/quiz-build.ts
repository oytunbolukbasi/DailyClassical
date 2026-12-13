import { existsSync, readdirSync, readFileSync } from "node:fs";
import { basename, join } from "node:path";
import { parse as parseYaml } from "yaml";
import { locales, type Locale } from "../db/schema.js";

/**
 * Daily Quiz question pool: content/quiz/pieces/<piece-id>.yaml + content/quiz/general/<topic>.yaml
 * (schema: content/research/BATCH-QUIZ-2026-12.md) → one localized pool per locale, written by
 * scripts/build-content.ts to content/build/quiz-<locale>.json and backend/data/quiz-<locale>.json
 * (the copy the API loads, src/content/quiz.ts). Plan: project-knowledge/1.7-coding-plan.md.
 */

export const QUIZ_FORMATS = ["four", "myth", "timeline", "portrait", "painting", "letter"] as const;
export type QuizFormat = (typeof QUIZ_FORMATS)[number];
export const QUIZ_DIFFICULTIES = ["friendly", "medium", "hard"] as const;
export type QuizDifficulty = (typeof QUIZ_DIFFICULTIES)[number];

export interface QuizOptionBuild {
  text: string;
  /** Piece the option names (painting questions, timeline items). */
  piece?: string;
  /** Timeline items: the year shown once the order is checked. */
  year?: number;
}

export interface QuizQuestionBuild {
  id: string;
  format: QuizFormat;
  difficulty: QuizDifficulty;
  /** Per-piece pool: the piece id; general pool: null. */
  piece: string | null;
  /** General pool: the topic (file name); per-piece pool: null. */
  topic: string | null;
  prompt: string;
  options: QuizOptionBuild[];
  /** Index of the right option, "myth" | "fact", or for timelines the option indexes in the right order. */
  answer: number | "myth" | "fact" | number[];
  fact: string;
  verdict: string | null;
  /** Letter questions: the quoted line. */
  quote: string | null;
  /** Portrait questions: the clue under the blurred portrait. */
  clue: string | null;
  /** Portrait (`composers/<id>`) or painting (`paintings/<id>`) image: manifest key + original URL. */
  image: { key: string; source: string } | null;
  links: string[];
}

export interface QuizBuild {
  locale: Locale;
  /** Per-piece pools by piece id. */
  pieces: Record<string, QuizQuestionBuild[]>;
  general: QuizQuestionBuild[];
}

export interface QuizSources {
  /** content/quiz, or content/drafts/quiz while the tracked copy does not exist yet. */
  dir: string;
  /** Piece ids with a guide (content/en/pieces/<id>.md). */
  pieceIds: Set<string>;
  /** Composer id → portrait image_url (null when the composer has none). */
  portraits: Map<string, string | null>;
  /** Painting key (piece id) → image_url. */
  paintings: Map<string, string | null>;
}

export interface BuildResult<T> {
  builds: Record<Locale, T>;
  /** Fail the build. */
  problems: string[];
  /** Printed only. */
  warnings: string[];
}

type L10n = Partial<Record<Locale, unknown>>;

/** The content/quiz folder to read, or null when neither the tracked copy nor the drafts exist. */
export function quizSourceDir(contentRoot: string): { dir: string; drafts: boolean } | null {
  const tracked = join(contentRoot, "quiz");
  if (existsSync(tracked)) return { dir: tracked, drafts: false };
  const drafts = join(contentRoot, "drafts/quiz");
  return existsSync(drafts) ? { dir: drafts, drafts: true } : null;
}

/** Piece ids, composer portraits and painting images the quiz may refer to. */
export function quizReferences(contentRoot: string): Omit<QuizSources, "dir"> {
  const piecesDir = join(contentRoot, "en/pieces");
  const pieceIds = new Set(existsSync(piecesDir) ? readdirSync(piecesDir).filter((f) => f.endsWith(".md")).map((f) => f.slice(0, -3)) : []);
  const composers = parseYaml(readFileSync(join(contentRoot, "composers.yaml"), "utf8")) as { id: string; portrait?: { image_url?: string | null } | null }[];
  const portraits = new Map(composers.map((c) => [c.id, c.portrait?.image_url ?? null]));
  const paintingsDoc = parseYaml(readFileSync(join(contentRoot, "paintings.yaml"), "utf8")) as Record<string, { image_url?: string | null } | null>;
  const paintings = new Map(Object.entries(paintingsDoc).map(([k, v]) => [k, v?.image_url ?? null]));
  return { pieceIds, portraits, paintings };
}

const yamlFiles = (dir: string) => (existsSync(dir) ? readdirSync(dir).filter((f) => f.endsWith(".yaml")).sort().map((f) => join(dir, f)) : []);

export function buildQuiz(src: QuizSources): BuildResult<QuizBuild> {
  const problems: string[] = [];
  const warnings: string[] = [];
  const builds = Object.fromEntries(locales.map((l) => [l, { locale: l, pieces: {}, general: [] } as QuizBuild])) as Record<Locale, QuizBuild>;
  const seen = new Set<string>();

  const files = [
    ...yamlFiles(join(src.dir, "pieces")).map((f) => ({ f, group: "piece" as const })),
    ...yamlFiles(join(src.dir, "general")).map((f) => ({ f, group: "general" as const })),
  ];
  if (files.length === 0) problems.push(`${src.dir}: no quiz yaml files`);

  for (const { f, group } of files) {
    const name = basename(f, ".yaml");
    let doc: { piece?: string; topic?: string; questions?: unknown[] };
    try {
      doc = parseYaml(readFileSync(f, "utf8")) ?? {};
    } catch (e) {
      problems.push(`${name}: YAML ${(e as Error).message.split("\n")[0]}`);
      continue;
    }
    const piece = group === "piece" ? (doc.piece ?? null) : null;
    const topic = group === "general" ? (doc.topic ?? name) : null;
    if (group === "piece") {
      if (piece !== name) problems.push(`${name}: piece "${piece}" does not match the file name`);
      if (piece && !src.pieceIds.has(piece)) problems.push(`${name}: piece "${piece}" has no guide in content/en/pieces`);
    }
    if (!Array.isArray(doc.questions) || doc.questions.length === 0) {
      problems.push(`${name}: no questions`);
      continue;
    }
    for (const raw of doc.questions) {
      const q = (raw ?? {}) as Record<string, unknown>;
      const id = typeof q.id === "string" ? q.id : "?";
      const bad = (m: string) => problems.push(`${name} ${id}: ${m}`);
      const warn = (m: string) => warnings.push(`${name} ${id}: ${m}`);
      if (id === "?") { bad("no id"); continue; }
      if (seen.has(id)) bad("duplicate id");
      seen.add(id);

      const format = q.format as QuizFormat;
      if (!QUIZ_FORMATS.includes(format)) { bad(`format ${JSON.stringify(q.format)}`); continue; }
      const difficulty = q.difficulty as QuizDifficulty;
      if (!QUIZ_DIFFICULTIES.includes(difficulty)) bad(`difficulty ${JSON.stringify(q.difficulty)}`);

      const text = (field: string, required: boolean): L10n | null => {
        const v = q[field];
        if (v == null) {
          if (required) bad(`no ${field}`);
          return null;
        }
        if (typeof v !== "object" || Array.isArray(v)) { bad(`${field} is not a {en, tr, de} map`); return null; }
        const m = v as L10n;
        for (const l of locales) if (typeof m[l] !== "string" || !(m[l] as string).trim()) bad(`${field}.${l} missing`);
        return m;
      };
      const prompt = text("prompt", true);
      const fact = text("fact", true);
      const verdict = text("verdict", format === "myth");
      const quote = text("quote", format === "letter");
      const clue = text("clue", false);
      if (prompt && String(prompt.en ?? "").length > 160) warn(`prompt is ${String(prompt.en).length} characters (EN, ≤ 160)`);
      if (fact && String(fact.en ?? "").length > 200) warn(`fact is ${String(fact.en).length} characters (EN, ≤ 200)`);

      // Options: `options` (four, portrait, painting, letter) or `items` (timeline, in the right order).
      const rawOptions = (format === "timeline" ? q.items : q.options) as unknown;
      const options: L10n[] = [];
      if (format !== "myth") {
        if (!Array.isArray(rawOptions) || rawOptions.length !== 4) bad(`needs 4 ${format === "timeline" ? "items" : "options"}`);
        else {
          rawOptions.forEach((o, i) => {
            if (!o || typeof o !== "object") { bad(`option ${i} is not a map`); return; }
            const m = o as Record<string, unknown>;
            const stray = Object.keys(m).filter((k) => !(locales as readonly string[]).includes(k) && !["piece", "year", "composer"].includes(k));
            if (stray.length) bad(`option ${i} stray keys ${stray.join(", ")} (unquoted comma?)`);
            for (const l of locales) if (typeof m[l] !== "string" && typeof m[l] !== "number") bad(`option ${i}.${l} missing`);
            if (m.piece != null && !src.pieceIds.has(String(m.piece))) bad(`option ${i} piece "${m.piece}" has no guide`);
            if (String(m.en ?? "").length > 40 && format !== "timeline") warn(`option ${i} is ${String(m.en).length} characters (EN, ≤ 40)`);
            options.push(m as L10n);
          });
        }
      }

      let answer: QuizQuestionBuild["answer"] = 0;
      if (format === "myth") {
        if (q.answer !== "myth" && q.answer !== "fact") bad(`answer must be myth or fact`);
        else answer = q.answer;
      } else if (format === "timeline") {
        const years = options.map((o) => (o as Record<string, unknown>).year);
        if (years.some((y) => typeof y !== "number")) bad("every timeline item needs a year");
        else if (years.some((y, i) => i > 0 && (y as number) < (years[i - 1] as number))) bad("timeline items are not in order (earliest first)");
        answer = [0, 1, 2, 3];
      } else if (typeof q.answer !== "number" || !Number.isInteger(q.answer) || q.answer < 0 || q.answer > 3) {
        bad("answer must be an index 0–3");
      } else {
        answer = q.answer;
      }

      let image: QuizQuestionBuild["image"] = null;
      if (format === "portrait" || format === "painting") {
        const key = typeof q.image === "string" ? q.image : null;
        const source = key == null ? undefined : format === "portrait" ? src.portraits.get(key) : src.paintings.get(key);
        if (!key) bad("no image");
        else if (/^https?:/.test(key)) bad(`image "${key}": Commons URLs are not supported yet, use a composers.yaml / paintings.yaml key`);
        else if (!source) bad(`image "${key}" has no ${format === "portrait" ? "portrait in composers.yaml" : "image in paintings.yaml"}`);
        else image = { key: `${format === "portrait" ? "composers" : "paintings"}/${key}`, source };
      }

      const links = Array.isArray(q.links) ? q.links.map(String) : [];
      for (const l of links) if (!src.pieceIds.has(l)) bad(`link "${l}" has no guide`);

      for (const l of locales) {
        const s = (m: L10n | null) => (m ? String(m[l] ?? m.en ?? "").trim() : null);
        const out: QuizQuestionBuild = {
          id, format, difficulty, piece, topic,
          prompt: s(prompt) ?? "",
          options: options.map((o) => {
            const m = o as Record<string, unknown>;
            return {
              text: String(m[l] ?? m.en ?? "").trim(),
              ...(m.piece != null && { piece: String(m.piece) }),
              ...(typeof m.year === "number" && { year: m.year }),
            };
          }),
          answer, fact: s(fact) ?? "", verdict: s(verdict), quote: s(quote), clue: s(clue), image, links,
        };
        const b = builds[l];
        if (piece) (b.pieces[piece] ??= []).push(out);
        else b.general.push(out);
      }
    }
  }
  return { builds, problems, warnings };
}
