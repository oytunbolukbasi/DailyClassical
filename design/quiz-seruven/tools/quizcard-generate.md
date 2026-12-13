Higgsfield run for DailyClassical. The owner asked for this. Cap: 4 credits.

Working directory: /Users/oytunbolukbasi/DailyClassical/design/quiz-seruven

**Goal:** a background for the Daily Quiz card in the Discover screen. The image is the mascot (Beethoven caricature) in the SAME pose as `assets/higgsfield/mascot/M1-4.png` (arms crossed, quill in hand, sly sideways look), placed in front of a warm beige painted backdrop. The backdrop should feel like the Serüven scene illustrations, e.g. `assets/higgsfield/pilot/A-nano_banana_3-1.png`.

The image will be cropped to a CIRCLE about 150 pt wide, so:
- The figure is head-and-shoulders to mid-chest, centred.
- The head sits in the upper-middle.
- Nothing important near the corners.

**Settings**
- Model: `nano_banana_3`, 2k, aspect 1:1, `count: 4`. If the model returns fewer than 4, make another call to make up the difference.
- References (`media_upload` the local files):
  - `assets/higgsfield/mascot/M1-4.png` as the character reference
  - `assets/higgsfield/pilot/A-nano_banana_3-1.png` as the style and backdrop reference

**Prompt**
Read `ILLUSTRATION-PROMPTS.md` §1 (style block) and §3 (mascot character block). Combine them with:

"BACKDROP: a warm beige-sand ink-and-wash interior behind him: a softly washed plaster wall in sand #D9BE96 and paper #F4EDDF tones, a hint of a bookshelf or a window with a music stand, drawn loosely and lightly so it stays quiet behind the figure; gentle vignette toward the edges. Same face, hair, clothes and pose as the character reference. Exactly one red element: his neckcloth. No text, no legible notation. AVOID: white background, frames, borders, cute chibi style, 3D, photo."

**Save**
- Files: `assets/higgsfield/mascot/Q-card-1.png` … `Q-card-4.png`
- Manifest: `assets/higgsfield/mascot/manifest-qcard.json`, with the prompt, references, job ids, URLs and cost.

**Final reply** (under 80 words):
- the files
- credits before and after
- which image is best for a circular crop, and why

Touch nothing else and do not commit.
