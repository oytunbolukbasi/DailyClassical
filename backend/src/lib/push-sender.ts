import { sql } from "../db/client.js";
import { pushClock } from "./push-clock.js";
import { pushWhere, segmentOf, type SegmentColumns } from "./segments.js";
import { apnsConfigured, apnsEnvironments, apnsSession, type ApnsEnvironment, type ApnsMessage } from "./apns.js";

/**
 * Sends the push campaigns from /admin/messages when their time comes. A loop ticks once a
 * minute and asks the database only when a campaign can be due (lib/push-clock.ts); a campaign is taken with a single UPDATE … WHERE status = 'scheduled' RETURNING, so with
 * several API instances only one sends it. Each device gets the text in its language (tr, or en
 * for everything else); a language whose title or text is empty is skipped.
 */
export type Audience = "all" | "free" | "premium";
export type CampaignRow = {
  id: string; title_en: string | null; body_en: string | null; title_tr: string | null; body_tr: string | null;
  title_de: string | null; body_de: string | null; link: string | null; image_url: string | null; audience: Audience; test_only: boolean;
} & Partial<SegmentColumns>;
type Device = { token: string; environment: ApnsEnvironment; locale: string };

const PARALLEL = 20;

/** The devices a campaign goes to, in the environments we can send to. */
export async function recipients(c: Pick<CampaignRow, "audience" | "test_only"> & Partial<SegmentColumns>): Promise<Device[]> {
  // Test sends go to the verified test devices (push_test_devices), whatever their Premium state.
  if (c.test_only) {
    return sql<Device[]>`
      select d.token, d.environment, d.locale from push_devices d
      where d.environment = any(${apnsEnvironments()})
        and exists (select 1 from push_test_devices t where t.verified_at is not null
                    and (t.push_token = d.token or (t.install_id is not null and t.install_id = d.install_id)))`;
  }
  const segment = segmentOf({ segment: c.segment ?? null, segment_days: c.segment_days ?? null, segment_min: c.segment_min ?? null });
  return sql<Device[]>`select d.token, d.environment, d.locale from push_devices d where ${pushWhere(c.audience, segment)}`;
}

export type MessageLanguage = "en" | "tr" | "de";
type Texts = { title_en: string | null; body_en: string | null; title_tr: string | null; body_tr: string | null;
  title_de: string | null; body_de: string | null };

/**
 * The language a device reads a message in: its own; German falls back to English while the German
 * fields are empty (German arrived in 1.6 and older messages have none). Turkish and English never
 * fall back: an empty language is not sent.
 */
export function messageLanguage(m: Texts, locale: string): MessageLanguage {
  if (locale === "tr") return "tr";
  if (locale === "de" && m.title_de?.trim() && m.body_de?.trim()) return "de";
  return "en";
}

/** An image URL may hold `{lang}` for a per-language image (e.g. a price badge): "tr", "de" or "en". */
export function localizedImage(url: string | null, language: string): string | null {
  return url ? url.replaceAll("{lang}", language === "tr" || language === "de" ? language : "en") : null;
}

export function messageFor(c: CampaignRow, locale: string): ApnsMessage | null {
  const lang = messageLanguage(c, locale);
  const title = c[`title_${lang}`]?.trim();
  const body = c[`body_${lang}`]?.trim();
  if (!title || !body) return null;
  return { title, body, link: c.link, imageUrl: localizedImage(c.image_url, lang), campaignId: c.id };
}

export async function sendCampaign(c: CampaignRow): Promise<{ sent: number; failed: number }> {
  const devices = await recipients(c);
  let sent = 0;
  let failed = 0;
  const gone: string[] = [];
  for (const environment of apnsEnvironments()) {
    const list = devices.filter((d) => d.environment === environment);
    if (list.length === 0) continue;
    const apns = apnsSession(environment);
    try {
      for (let i = 0; i < list.length; i += PARALLEL) {
        await Promise.all(list.slice(i, i + PARALLEL).map(async (d) => {
          const message = messageFor(c, d.locale);
          if (!message) return;
          const r = await apns.send(d.token, message);
          if (r.ok) { sent++; return; }
          failed++;
          if (r.gone) gone.push(d.token);
          else console.warn(`apns ${c.id}: ${r.reason}`);
        }));
      }
    } finally {
      apns.close();
    }
  }
  if (gone.length) await sql`delete from push_devices where token = any(${gone})`;
  return { sent, failed };
}

/** Takes and sends the campaigns whose time has come (five at most); the time of the next one, if any. */
export async function sendDueCampaigns(): Promise<Date | null> {
  const due = await sql<CampaignRow[]>`
    update push_campaigns set status = 'sending'
    where id in (select id from push_campaigns where status = 'scheduled' and send_at <= now() order by send_at limit 5)
    returning id, title_en, body_en, title_tr, body_tr, title_de, body_de, link, image_url, audience, test_only,
      segment, segment_days, segment_min`;
  for (const c of due) {
    try {
      const r = await sendCampaign(c);
      await sql`update push_campaigns set status = 'sent', sent_at = now(), sent_count = ${r.sent}, failed_count = ${r.failed} where id = ${c.id}`;
      console.log(`push ${c.id}: ${r.sent} sent, ${r.failed} failed`);
    } catch (e) {
      console.error(`push ${c.id}`, e);
      await sql`update push_campaigns set status = 'failed', sent_at = now() where id = ${c.id}`;
    }
  }
  // Milliseconds, as drizzle leaves timestamps as text on this client.
  const [next] = await sql<{ ms: number | null }[]>`
    select (extract(epoch from min(send_at)) * 1000)::float8 as ms from push_campaigns where status = 'scheduled'`;
  return next?.ms == null ? null : new Date(next.ms);
}

/** Started once from index.ts. Without an APNs key it does nothing (campaigns wait). */
export function startPushLoop(): void {
  if (!apnsConfigured()) {
    console.log("push: APNs key not set, campaigns are not sent");
    return;
  }
  let running = false;
  const tick = async () => {
    const now = Date.now();
    if (running || !pushClock.due(now)) return;
    running = true;
    try { await pushClock.run(now, sendDueCampaigns); } catch (e) { console.error("push loop", e); } finally { running = false; }
  };
  setInterval(tick, 60_000).unref();
  void tick();
}
