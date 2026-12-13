Higgsfield pilot generation for the DailyClassical "Bestecinin Serüveni" hook illustrations. The owner approved spending up to 25 credits.

Working directory: /Users/oytunbolukbasi/DailyClassical/design/quiz-seruven

Source of truth for prompts: `ILLUSTRATION-PROMPTS.md`.
- §1: style block, framing block, negative prompt, production order.
- §2: scenes A, B, C and D, each with its prompt, references and aspect ratio.

For each scene, compose the final prompt exactly as §1 says: style block + scene prompt + framing block. Use the shared negative prompt (and any scene-specific one) wherever the model accepts a negative prompt. If the model doesn't accept one, append the negatives as "Avoid: …" at the end of the prompt.

Steps:
1. Call `balance` and note the credits.
2. Upload references.
   - Style reference: the local file `assets/ill/a-mascot.png` (use `media_upload`).
   - Each Wikimedia Commons reference the scenes name (use `media_import_url`). Use the direct file URL form `https://commons.wikimedia.org/wiki/Special:FilePath/<File_name>?width=1600`, not the File: page.
   - If one reference fails to import, continue without it and note it.
   - Attach references with role `image_references`.
3. Generate scenes A, B, C and D with two models, 2 variants each (`count: 2`), aspect ratio 9:16, resolution 2k.
   - Models: `nano_banana_3` and `nano_banana_2_1`.
   - That makes 16 images.
   - Before generating, price the whole set with the estimate tools. If it would exceed 25 credits, drop the `nano_banana_2_1` variants to `count: 1`.
   - Use `generate_image_batch` where possible.
4. Wait for all jobs with `jobs_wait`, polling repeatedly.
5. Download every result with curl to `assets/higgsfield/pilot/<scene>-<model>-<n>.<ext>`.
   - `<scene>` is A, B, C or D; `<n>` is 1 or 2.
   - Create the folder first. Keep the original extension.
6. Write `assets/higgsfield/pilot/manifest.json`. For each file, record:
   - scene, model, variant
   - job_id, result URL
   - the exact prompt sent, references used
   - aspect ratio, resolution
   - credits charged, if known
7. Call `balance` again.

Final reply, under 200 words:
- files written
- credits before and after
- any reference or job that failed
- your one-line impression of which model followed the style best

Rules:
- Do not touch any other folder.
- Do not commit.
- Do not generate anything beyond this set.
