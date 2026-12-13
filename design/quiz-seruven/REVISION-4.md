# Revision 4: owner review comments (12 Dec 2026)

The live canvas is the artifact with slug `96483fe3-d623-4178-b6ff-a067eb1cfaaa`. It is now at version `1797075366-4170` and is AHEAD of your local files. The owner made two edits from inside the page:

1. **K1-a-light:** in light mode the quiz-card mascot now sits in a circle, like the dark-mode medallion.
2. **S1-Home-light, S1-Home-dark, S1-Home-EN:** composer rows expand and collapse with a chevron. The open row (Beethoven) shows chevron-up and the others show chevron-down. The "Tümü ›" link moved below the strip.

## Step 0: sync first
Use `list_files` and then `read_file` with `paths` to get the live `project/*.dc.html`, `canvas.json` and `dc.css`. Diff them against your local copies.

These in-page changes must survive your rebuild. Port them into whatever `tools/build.py` generates, so the rebuild doesn't overwrite them.

## Requested changes
1. **Light-mode mascot backgrounds.** The owner's comment: "white on white looks too raw; draw a circle behind it as in dark mode".
   - Apply the K1-a-light treatment to EVERY light-mode board that shows the mascot on a white or paper background (K1 variants, Q0, A1/A2, R1–R3, R5, M-Poses-light, SH, N boards where relevant).
   - Use the same medallion system as dark mode: circle `#E6DCC8`, 1.5 px rim `#6B5443` at 40%, mascot multiplied inside.
   - Light and dark must now be consistent.
2. **Chevrons and the moved "Tümü ›" link** are already done on S1. Apply the same pattern wherever composer lists are expanded the same way (e.g. S2 or S3, if they have the pattern).
3. **Remove the old designs from the canvas.** Delete every board, and its section, that the final design has superseded:
   - the round-1 style exploration (R1-Style-A, S-B, S-C and any other "Tur 1 / Yön" boards)
   - the old code-drawn SVG mascot and illustration boards
   - layout alternatives that were not chosen
   - old decision boards that have been replaced by the current Decisions board

   Keep every board that specifies the final screens, states, languages, the mascot pose sheet, the illustration guide (I-Guide and I-Scenes with the real images) and the current Decisions board.

   Before deleting, look at each board's title in `canvas.json`. If you're unsure whether a board is superseded, keep it and list it in your reply.

   Delete the removed boards' files from the artifact with `remove`, and from the local folder too.
4. **Comment threads.** Three threads exist. Two were already answered in the page. The oldest thread, on R1-Style-A about white face lines in dark mode, is resolved by the medallion; its board is being deleted.

## Deliver
- Rebuild and check light and dark screenshots of the changed boards.
- Republish the same artifact with `publish_files` in `patch` mode:
  - `base_version` = the live version
  - remove the deleted files with `remove`
- Do not commit, and touch nothing outside `design/quiz-seruven/`.

Reply in under 150 words:
- removed boards
- boards that got the light medallion
- boards you kept but weren't sure about
- the new version
