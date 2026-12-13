Higgsfield production run for DailyClassical's Serüven hook illustrations. The owner approved this production on 12 Dec 2026.

Working directory: /Users/oytunbolukbasi/DailyClassical/design/quiz-seruven
Batch file: hooks/batch-__N__.json. It is a JSON array of {id, prompt, refs}.

Rules:
- Model `nano_banana_3`, 2k, aspect 9:16, `count: 1`. Use each `prompt` EXACTLY as given; never shorten or rewrite it.
- References, for every image:
  - Style reference: upload `assets/higgsfield/pilot/A-nano_banana_3-1.png` once per run (`media_upload`) and reuse its media id.
  - Plus each URL in `refs`, via `media_import_url`. If an import fails, retry once, then continue without that ref.
- Skip any id whose file `assets/higgsfield/hooks/<id>.png` already exists, so the run can be resumed.
- First check `balance`. If it is below 12 credits, stop and report.
- Cap for this run: 16 credits.
- The account runs at most 4 jobs at once. Submit in groups of 4, wait with `jobs_wait`, then download with curl to `assets/higgsfield/hooks/<id>.png`. Create the folder if needed.
- If a job fails, retry it once. If it fails again, record it as failed and move on.
- Write `hooks/manifest-batch-__N__.json`: [{id, job_id, url, refs_used, cost, status}].

Final reply, under 80 words:
- generated, skipped and failed ids
- credits before and after

Touch nothing else and do not commit.
