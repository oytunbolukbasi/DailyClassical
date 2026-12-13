# Revision 3: real illustrations and the final decisions (12 Dec 2026)

The owner wants to review every screen one by one once this revision is done, so this is the version they will review. Keep all existing boards. Update them in place and do not restructure the canvas.

## 1. Replace every placeholder drawing with the approved Higgsfield images

Source folder: `assets/higgsfield/`. The originals are large 2K PNGs. Make web-sized copies with `sips` in `assets/ill/hf/`:
- scenes: 1080 px wide, JPEG quality 80
- mascot: 900 px tall, PNG

Reference the copies from the boards, never the originals.

**Scenes (Serüven hook cards, 9:16):**

| Use | File |
|---|---|
| A · Heiligenstadt 1802 (the main hook example on V1 and the S1/S2 cards) | `pilot/A-nano_banana_3-1.png` |
| B · Eroica / Napoleon 1804 | `pilot/B-nano_banana_3-1.png` |
| C · Ninth premiere 1824 | `pilot/C2-nano_banana_3-1.png` (corrected version; never use `C-*`) |
| D · Myth "Fate knocks" (V4 myth boards) | `pilot/D-nano_banana_3-1.png` |

Several scene images have a pale top area. Wherever a title sits over an image, add a top scrim so text keeps WCAG AA contrast in both themes:
- light theme: paper gradient
- dark theme: ink gradient

**Mascot** (white background; see the blending note below):

| Pose | File | Used on |
|---|---|---|
| Idle / waiting | `mascot/M1-4.png` | Q0 intro, K1 quiz card, M-Poses |
| Thinking | `mascot/M2-1.png` | during a question |
| Correct | `mascot/M3-1.png` | A1 correct, R1 result with 3–4/5 |
| Wrong | `mascot/M4.png` | A2 wrong |
| 5/5 celebration | `mascot/M5.png` | R2 perfect |
| Come back tomorrow (asleep at desk) | `mascot/M6.png` | R3 tomorrow |
| Static: notification | `mascot/S1.png` | N1/N2 notification image |
| Static: share | `mascot/S2.png` | share card |
| Static: coffee / empty / Premium lock | `mascot/S3.png` | R5 premium lock, empty states |

Look at each file before placing it. If a pose reads wrong for its board, say so in your reply rather than forcing it.

**Blending:**
- Light theme: place the mascot with `mix-blend-mode: multiply` so the white background disappears into paper.
- Dark theme: put the mascot on the agreed paper medallion: circle `#E6DCC8`, 1.5 px rim `#6B5443` at 40% opacity, multiply inside it. The ink lines stay dark, so never invert them.

Update `M-Poses-light/dark` to show the real nine poses.

## 2. Copy and naming decisions
- **Quiz screens and the quiz notification address the user as "sen" in Turkish.** Examples: "Bugünkü quiz hazır", "Doğru bildin", "Yarın yine gel". Serüven and the rest of the app stay polite ("siz" forms). Check every TR quiz board (Q*, A*, R*, K1 quiz card, N1/N2 TR).
- **German name for Serüven: "Lebenswege"**. Use it on every DE board and in the Discover card. EN stays "The Composer's Journey"; TR stays "Bestecinin Serüveni".
- **Portrait question (Q2):** 3 guesses. A find on guess 2 or 3 still counts as correct, but the share grid shows a different glyph for it. Use a half note (𝅗𝅥) beside the full square for first-guess correct. Show this in the R1 share preview.
- **Ninth premiere wording anywhere on boards:** Umlauf conducted and Beethoven stood beside him beating time. Never say Beethoven conducted.

## 3. Discover
Keep both features at the top of Discover as vertical or square cards (K1). The quiz card uses the M1-4 idle mascot. The Serüven card uses scene A.

## 4. Deliverable
Rebuild with the existing tools (`tools/build.py`; do not change `tools/prompts.py`). Screenshot-check several boards in light and dark mode with `tools/shot.mjs`.

Then republish the SAME canvas artifact (slug `96483fe3-d623-4178-b6ff-a067eb1cfaaa`) as a new version. Read its current version first and use it as `base_version`; it is private to the owner.

Do not commit, and touch nothing outside `design/quiz-seruven/`.

Reply in under 200 words:
- the boards changed
- any pose or scene that didn't fit
- the artifact URL and its new version
