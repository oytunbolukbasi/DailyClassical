// Screenshots the local previews written by build.py, in one headless Chrome session (DevTools protocol, no npm).
//   node tools/shot.mjs [name-prefix ...]      → $DC_PREVIEW/shots/<board>.png  (1x; phones 402×874)
import { spawn } from "node:child_process";
import { mkdirSync, writeFileSync, readFileSync } from "node:fs";

const dir = process.env.DC_PREVIEW || "/tmp/dc-preview";
const only = process.argv.slice(2);
const jobs = JSON.parse(readFileSync(process.env.DC_JOBS || `${dir}/jobs.json`, "utf8")).filter((j) => !only.length || only.some((p) => j.file.startsWith(p)));
mkdirSync(`${dir}/shots`, { recursive: true });
const port = 9300 + Math.floor(Math.random() * 500);
const chrome = spawn("/Applications/Google Chrome.app/Contents/MacOS/Google Chrome", [
  "--headless=new", `--remote-debugging-port=${port}`, "--disable-gpu", "--hide-scrollbars", "--allow-file-access-from-files",
  `--user-data-dir=${dir}/chrome-${port}`, "about:blank",
], { stdio: "ignore" });
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));
let target;
for (let i = 0; i < 50 && !target; i++) {
  await sleep(200);
  try { target = (await (await fetch(`http://127.0.0.1:${port}/json`)).json()).find((t) => t.type === "page"); } catch {}
}
const ws = new WebSocket(target.webSocketDebuggerUrl);
await new Promise((r) => ws.addEventListener("open", r, { once: true }));
let id = 0; const pending = new Map();
ws.addEventListener("message", (e) => { const m = JSON.parse(e.data); if (m.id && pending.has(m.id)) { pending.get(m.id)(m); pending.delete(m.id); } });
const send = (method, params = {}) => new Promise((r) => { const i = ++id; pending.set(i, r); ws.send(JSON.stringify({ id: i, method, params })); });
await send("Page.enable");
for (const j of jobs) {
  const scale = j.w > 1200 ? 0.75 : j.w > 900 ? 0.5 : 1;
  await send("Emulation.setDeviceMetricsOverride", { width: j.w, height: j.h, deviceScaleFactor: scale, mobile: false });
  await send("Page.navigate", { url: `file://${dir}/${j.file}.html` });
  await sleep(350);
  await send("Runtime.evaluate", { awaitPromise: true, expression: "document.fonts.ready.then(()=>Promise.all([...document.images].map(i=>i.decode().catch(()=>0))))" });
  const over = await send("Runtime.evaluate", { returnByValue: true, expression: "(()=>{const r=document.querySelector('.dc,.sc');return r?[r.scrollHeight,r.clientHeight,r.scrollWidth,r.clientWidth].join(','):''})()" });
  const v = (over.result.result.value || "").split(",").map(Number);
  if (v[0] > v[1] + 1 || v[2] > v[3] + 1) console.log("OVERFLOW", j.file, v.join(" "));
  const shot = await send("Page.captureScreenshot", { format: "png" });
  writeFileSync(`${dir}/shots/${j.file}.png`, Buffer.from(shot.result.data, "base64"));
}
ws.close(); chrome.kill();
console.log("shots", jobs.length);
