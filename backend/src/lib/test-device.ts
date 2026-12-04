import { sql } from "../db/client.js";

/**
 * Whether `installId` (the app's random install UUID, Analytics.swift) belongs to a verified test
 * device: one that opened an invite emailed from the admin page (POST /v1/push/test-device). This is
 * the server's own record, so a client cannot make itself a test device by sending a flag
 * (app_installs.is_test and push_devices.is_test are what the app says about itself).
 */
export async function isTestInstall(installId: string): Promise<boolean> {
  const [row] = await sql`select 1 from push_test_devices where verified_at is not null and install_id = ${installId} limit 1`;
  return !!row;
}
