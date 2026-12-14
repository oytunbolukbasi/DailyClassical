/**
 * Request log lines without secrets (hono's logger prints the full URL). The query is dropped:
 * it carries password-reset tokens (/reset-password?token=…) and install ids, which unlock
 * /v1/catalogue on test devices. Test-device invite links carry the invite in the path.
 */
export function redactRequestLine(line: string): string {
  return line
    .replace(/\?\S*/, "")
    .replace(/(\/test-device\/)[^\s/]+/, "$1…");
}
