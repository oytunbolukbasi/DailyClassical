import { existsSync, mkdirSync, readFileSync, writeFileSync } from "node:fs";
import { dirname, join } from "node:path";
import { fileURLToPath } from "node:url";
import { parse as parseYaml } from "yaml";
import { parseContent, validateContent } from "../src/content/parse.js";
import { buildQuiz, quizReferences, quizSourceDir } from "../src/content/quiz-build.js";
import { buildPaths } from "../src/content/paths-build.js";
import { buildSeruven } from "../src/content/seruven-build.js";
import { readLocaleMarkdown } from "../src/content/sources.js";
import type { ParsedPiece } from "../src/content/types.js";
import { type Locale, locales } from "../src/db/schema.js";

/**
 * content/<locale>/glossary.md + content/<locale>/pieces/*.md  →  content/build/<locale>.json
 * (consumed by db:seed and fixtures). Format: project-knowledge/project_information.md §6.
 *
 * 1.7 (project-knowledge/1.7-coding-plan.md), no database:
 *   content/quiz/{pieces,general}/*.yaml  →  quiz-<locale>.json
 *   content/seruven/*.yaml                →  seruven-<locale>.json
 *   content/paths/*.yaml (1.8)            →  paths-<locale>.json
 * written to content/build/ and to backend/data/ (committed: the API loads that copy, since the
 * Railway deploy has only backend/). Until content/quiz exists the quiz is built from
 * content/drafts/quiz (local only, with a warning).
 */
const repo = join(dirname(fileURLToPath(import.meta.url)), "../..");
const root = join(repo, "content");
const dataDir = join(repo, "backend/data");

mkdirSync(join(root, "build"), { recursive: true });
mkdirSync(dataDir, { recursive: true });
let failed = false;
let englishTerms: string[] = [];
const parsedPieces: Partial<Record<Locale, ParsedPiece[]>> = {};
for (const locale of locales) {
  const markdown = readLocaleMarkdown(root, locale);
  if (markdown === null) {
    console.warn(`· ${locale}: ${locale}/pieces not found, skipped`);
    continue;
  }
  const parsed = parseContent(markdown, locale);
  parsedPieces[locale] = parsed.pieces;
  // German is published in batches: a term not yet in de/glossary.md is served in English.
  const problems = validateContent(parsed, locale === "de" ? englishTerms : []);
  if (locale === "en") englishTerms = parsed.glossary.map((g) => g.id);
  writeFileSync(join(root, "build", `${locale}.json`), JSON.stringify(parsed, null, 2) + "\n");
  const stops = parsed.pieces.reduce((n, p) => n + p.document.movements.reduce((k, m) => k + m.stops.length, 0), 0);
  console.log(`✓ ${locale}: ${parsed.pieces.length} pieces, ${stops} stops, ${parsed.glossary.length} glossary terms`);
  for (const p of problems) console.warn(`  ! ${p}`);
  failed ||= problems.length > 0;
}

const write = (name: string, value: unknown) => {
  const json = JSON.stringify(value, null, 1) + "\n";
  writeFileSync(join(root, "build", name), json);
  writeFileSync(join(dataDir, name), json);
};
const report = (label: string, problems: string[], warnings: string[]) => {
  for (const w of warnings.slice(0, 30)) console.warn(`  · ${w}`);
  if (warnings.length > 30) console.warn(`  · … ${warnings.length - 30} more warnings`);
  for (const p of problems) console.warn(`  ! ${p}`);
  if (problems.length) console.warn(`  ${label}: ${problems.length} problems`);
  failed ||= problems.length > 0;
};

// --- Daily Quiz -------------------------------------------------------------------------------------
const refs = quizReferences(root);
const quizDir = quizSourceDir(root);
if (!quizDir) {
  console.warn("· quiz: content/quiz not found, skipped");
} else {
  if (quizDir.drafts) console.warn("· quiz: content/quiz not found, building from content/drafts/quiz (not committed)");
  const quiz = buildQuiz({ dir: quizDir.dir, ...refs });
  for (const l of locales) write(`quiz-${l}.json`, quiz.builds[l]);
  const en = quiz.builds.en;
  const perPiece = Object.values(en.pieces).reduce((n, qs) => n + qs.length, 0);
  console.log(`✓ quiz: ${perPiece} questions for ${Object.keys(en.pieces).length} pieces, ${en.general.length} general`);
  report("quiz", quiz.problems, quiz.warnings);
}

// --- Bestecinin Serüveni ----------------------------------------------------------------------------
const seruvenDir = join(root, "seruven");
if (!existsSync(seruvenDir)) {
  console.warn("· seruven: content/seruven not found, skipped");
} else {
  const manifestPath = join(repo, "backend/public/images/manifest.json");
  const manifest = existsSync(manifestPath) ? JSON.parse(readFileSync(manifestPath, "utf8")) as { images: Record<string, unknown> } : { images: {} };
  const seruven = buildSeruven({
    dir: seruvenDir, repoRoot: repo, pieceIds: refs.pieceIds, paintings: refs.paintings,
    composers: parseYaml(readFileSync(join(root, "composers.yaml"), "utf8")),
    manifestKeys: new Set(Object.keys(manifest.images)),
  });
  for (const l of locales) write(`seruven-${l}.json`, seruven.builds[l]);
  const en = seruven.builds.en;
  const moments = en.composers.reduce((n, c) => n + c.moments.length, 0);
  console.log(`✓ seruven: ${moments} moments for ${en.composers.length} composers, ${en.myths.length} myths`);
  report("seruven", seruven.problems, seruven.warnings);
}

// --- Dinleme Yolları --------------------------------------------------------------------------------
const pathsDir = join(root, "paths");
if (!existsSync(pathsDir)) {
  console.warn("· paths: content/paths not found, skipped");
} else {
  const paths = buildPaths({ dir: pathsDir, pieces: parsedPieces });
  // The app carries the same files: the paths open offline on the first launch.
  const appDir = join(repo, "ios/DailyClassical/Resources/FeatureFixtures");
  for (const l of locales) {
    write(`paths-${l}.json`, paths.builds[l]);
    if (existsSync(join(appDir, l))) writeFileSync(join(appDir, l, "paths.json"), JSON.stringify(paths.builds[l]));
  }
  console.log(`✓ paths: ${paths.builds.en.paths.length} paths, ${paths.builds.en.paths.reduce((n, p) => n + p.steps.length, 0)} steps`);
  report("paths", paths.problems, paths.warnings);
}
process.exit(failed ? 1 : 0);
