Higgsfield mascot run for DailyClassical. Owner approved the style and model on 12 Dec 2026. Cap: 12 credits.

Working directory: /Users/oytunbolukbasi/DailyClassical/design/quiz-seruven

Source: `ILLUSTRATION-PROMPTS.md` §3:
- character block
- poses M2–M6 and S1–S3
- mascot negative prompt

Settings:
- Model: `nano_banana_3`, 2k.
- Aspect 4:5, because 5:6 is not offered. S1 is 1:1.
- Background: plain white.
- There is no negative-prompt field, so append "AVOID: …" to the prompt.

References for every pose:
1. `assets/higgsfield/mascot/M1-4.png`, the approved idle pose. Upload it with `media_upload` and use it as the character reference.
2. The Stieler portrait: `media_import_url` with `https://commons.wikimedia.org/wiki/Special:FilePath/Joseph_Karl_Stieler%27s_Beethoven_mit_dem_Manuskript_der_Missa_solemnis.jpg?width=1600`.

Do not use `assets/ill/a-mascot.png`.

Important: the previous M2 and M3 copied the reference pose too closely. For every pose, start the POSE line with:

"DIFFERENT POSE FROM THE REFERENCE: keep only the face, hair, clothes and style identical; change arms, hands, head angle and expression as follows:"

and describe the pose vividly.

Generate one image each for:
- M2 (thinking)
- M3 (correct)
- M5 (5/5 celebration)
- M6 (come back tomorrow)
- S1, S2, S3

Use `count: 2` for M2 and M3, because those two failed before.

Save files to `assets/higgsfield/mascot/`, using the pose id as the file name: `M2-1.png`, `M2-2.png`, `M3-1.png`, `M3-2.png`, `M5.png`, `M6.png`, `S1.png`, `S2.png`, `S3.png`. Do not overwrite `M1-*.png`, `M2.png`, `M3.png` or `M4.png`.

Write a NEW manifest, `assets/higgsfield/mascot/manifest-run3.json`, and do not touch the existing manifests. For each image record the prompt, references, job id, URL and cost.

Before starting, check `balance` and price the run with the estimate tools.

Final reply, under 120 words:
- files
- credits before and after
- for each pose, whether it is a clearly different pose from M1-4
- failures

Touch nothing else and do not commit.
