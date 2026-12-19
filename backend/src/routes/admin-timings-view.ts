/**
 * Admin › Timings: the screen where listening stops are timed by ear, against the piece's reference
 * recording in Spotify. Built for the phone first: the list and the piece are two screens there
 * (the address hash holds the open piece, so Back works), side by side from 900 px.
 * Data and saving: routes/admin-timings.ts. DOM nodes with textContent only, never innerHTML with data.
 */
import { html, raw } from "hono/html";
import { headerView } from "./admin.js";

/** One row of the list. `live`: the app has the timed stops. `done`: movements finished here or already timed. */
export type TimingListItem = {
  id: string; composer: string; title: string; date: string | null; movements: number; done: number; started: boolean; live: boolean;
};

export function timingsView(email: string, items: TimingListItem[], today: string) {
  return html`
    ${headerView(email, "timings")}
    <style>${raw(CSS)}</style>
    <div class="tm" id="tm">
      <aside class="tl" aria-label="Eserler">
        <input id="tq" type="search" placeholder="Eser ya da besteci ara" aria-label="Eser ya da besteci ara" autocomplete="off">
        <div id="tlist"></div>
      </aside>
      <main class="tb" id="tb" tabindex="-1"><p class="m tempty">Zamanlamak için bir eser seç.</p></main>
    </div>
    <script type="application/json" id="tm-data">${raw(JSON.stringify({ today, items }).replace(/</g, "\\u003c"))}</script>
    <script>${raw(JS)}</script>`;
}

const CSS = `
.tm{display:grid;grid-template-columns:320px minmax(0,1fr);gap:28px;align-items:start;margin-top:24px}
.tm button,.tm input,.tm textarea{font-family:inherit}
.tm :focus-visible{outline:2px solid var(--accent);outline-offset:2px}
.tl{background:var(--surface);border-radius:16px;box-shadow:0 0 0 .5px var(--rule);padding:12px;position:sticky;top:12px;max-height:calc(100vh - 24px);overflow:auto}
.tl input{width:100%;font-size:16px;padding:10px 12px;background:var(--bg)}
.tl h3{font-size:12px;font-weight:600;color:var(--ink2);margin:16px 8px 4px}
.tp{display:flex;align-items:center;gap:10px;width:100%;min-height:52px;text-align:left;border:0;background:none;color:inherit;padding:7px 8px;border-radius:10px}
.tp:hover,.tp[aria-current=true]{background:var(--today)}
.tp .tt{flex:1;min-width:0}.tp .tc{display:block;font-size:12px;color:var(--ink2)}.tp .tn{display:block;font:500 15px/1.25 Literata,Georgia,serif}
.tchip{flex:none;font-size:12px;font-weight:600;padding:3px 8px;border-radius:11px;background:var(--bg);color:var(--ink2);white-space:nowrap;font-variant-numeric:tabular-nums}
.tchip.part{background:var(--today);color:var(--accent)}
.tchip.wait{background:var(--accent);color:var(--onaccent)}
.tchip.live{background:var(--okbg);color:var(--ok)}
.tm{color-scheme:light dark;--ok:#2F6B3F;--okbg:rgba(47,107,63,.12)}
@media (prefers-color-scheme:dark){.tm{--ok:#8FCB9B;--okbg:rgba(143,203,155,.14)}}
.tb{min-width:0;outline:0}.tempty{padding:28px 0}
.tbar{display:flex;align-items:center;justify-content:space-between;gap:12px;min-height:24px;font-size:13px;color:var(--ink2)}
.tback{display:none}
.tsave.bad{color:var(--danger)}
.tb h1{font-size:26px;line-height:1.2;text-wrap:balance;margin:2px 0 4px}
.tmv{display:flex;flex-wrap:wrap;gap:6px;margin:16px 0 12px}
.tmv button{min-width:44px;height:44px;padding:0 14px;border:0;border-radius:22px;background:var(--surface);box-shadow:0 0 0 .5px var(--rule);color:var(--ink);font:500 16px Literata,Georgia,serif}
.tmv button[aria-pressed=true]{background:var(--ink);color:var(--bg)}
.tcard{display:flex;align-items:center;justify-content:space-between;gap:16px;background:var(--surface);border-radius:16px;box-shadow:0 0 0 .5px var(--rule);padding:14px 16px}
.tcard .tinfo{min-width:0}.tcard .th{font:500 18px/1.25 Literata,Georgia,serif;overflow-wrap:anywhere}
.tlinks{flex:none;display:flex;flex-direction:column;gap:8px;align-items:stretch}
.tsp{display:flex;align-items:center;justify-content:center;height:44px;padding:0 18px;border-radius:22px;background:var(--accent);color:var(--onaccent);font-weight:600;font-size:15px;text-decoration:none;white-space:nowrap}
.tstops{list-style:none;margin:12px 0 0;padding:0;background:var(--surface);border-radius:16px;box-shadow:0 0 0 .5px var(--rule)}
.ts{display:grid;grid-template-columns:104px minmax(0,1fr) auto;gap:4px 16px;padding:14px 16px;border-bottom:.5px solid var(--rule);align-items:start}
.ts:last-child{border-bottom:0}
.ts .told{font-size:14px;color:var(--ink2);font-variant-numeric:tabular-nums;padding-top:2px}
.ts .thear{font:400 16px/1.4 Literata,Georgia,serif}
.ts.off .thear{color:var(--ink2)}
.tset{display:flex;flex-direction:column;gap:8px;align-items:flex-end}
.tf{display:flex;align-items:center;gap:6px}
.tf .tk{font-size:13px;color:var(--ink2);margin-right:4px}
.tf button{width:40px;height:40px;border:0;border-radius:20px;background:var(--bg);color:var(--ink);font-size:14px;font-variant-numeric:tabular-nums}
.tf button[hidden]{display:none}
.tf input{width:84px;height:44px;padding:0 6px;text-align:center;font-size:17px;font-variant-numeric:tabular-nums;background:var(--bg)}
.tf input::placeholder{color:var(--ink3);opacity:1}
.tf input.on{background:var(--okbg);color:var(--ok);box-shadow:none;font-weight:600}
.tf input.bad{box-shadow:inset 0 0 0 2px var(--danger)}
.tx{grid-column:2/-1;display:flex;flex-wrap:wrap;gap:0 18px;align-items:center}
.tx label,.tx button{display:inline-flex;align-items:center;gap:8px;min-height:36px;font-size:13px;color:var(--ink2)}
.tx button{border:0;background:none;color:var(--accent);padding:0;font-weight:600}
.tx input{width:18px;height:18px;padding:0;margin:0;accent-color:var(--accent);box-shadow:none}
.tx textarea{flex:1 0 100%;min-height:64px;font-size:16px;line-height:1.4;padding:10px 12px;border:0;border-radius:12px;background:var(--bg);color:var(--ink);box-shadow:inset 0 0 0 .5px var(--rule);resize:vertical}
.tfoot{display:flex;align-items:center;justify-content:flex-end;gap:12px;margin-top:16px}
.tfoot .m{margin-right:auto;font-size:14px}
.tfoot button{height:48px;padding:0 22px;border:0;border-radius:24px;font-weight:600;background:var(--accent);color:var(--onaccent)}
.tfoot button.tdone{background:var(--okbg);color:var(--ok)}
@media (max-width:899px){
  .tm{display:block;margin-top:16px}
  .tl{position:static;max-height:none}
  .tm:not(.open) .tb,.tm.open .tl{display:none}
  .tback{display:inline-flex;align-items:center;min-height:44px;margin:-8px 0;border:0;background:none;color:var(--accent);padding:0 12px 0 0;font-size:15px;font-weight:600}
  .tbar{margin-bottom:8px}
}
@media (max-width:640px){
  .ts{grid-template-columns:minmax(0,1fr);gap:6px;padding:16px 16px 6px}
  .ts .told{padding:0}
  .tset{align-items:stretch;margin-top:6px}
  .tf button{width:48px;height:48px;border-radius:24px}
  .tf input{flex:1;width:auto;min-width:0;height:48px;font-size:19px}
  .tf .tk{width:64px;margin:0}
  .tx{grid-column:1}.tx label,.tx button{min-height:44px;font-size:14px}
  .tcard{padding:14px}.tcard .th{font-size:17px}
  .tfoot{flex-direction:column;align-items:stretch}.tfoot .m{margin:0;text-align:center}
}
`;

const JS = String.raw`
(() => {
  const data = JSON.parse(document.getElementById("tm-data").textContent);
  const root = document.getElementById("tm"), bench = document.getElementById("tb"), listBox = document.getElementById("tlist"), q = document.getElementById("tq");
  const items = data.items, byId = new Map(items.map((p) => [p.id, p]));
  const loaded = new Map();          // id → { piece, rec }
  let current = null, mv = 0, listScroll = 0, turn = 0;

  const el = (tag, cls, text) => { const e = document.createElement(tag); if (cls) e.className = cls; if (text != null) e.textContent = text; return e; };
  const fmt = (s) => { if (s == null) return ""; s = Math.round(s); const h = Math.floor(s / 3600), m = Math.floor(s % 3600 / 60), x = String(s % 60).padStart(2, "0"); return h ? h + ":" + String(m).padStart(2, "0") + ":" + x : m + ":" + x; };
  /* The phone's number pad has no colon: "428" is 4:28. */
  const parse = (v) => { const d = v.replace(/\D/g, ""); if (!d) return null; const s = +d.slice(-2), m = +d.slice(-4, -2), h = +d.slice(0, -4); return s > 59 || (h && m > 59) ? NaN : h * 3600 + m * 60 + s; };
  const mask = (v) => { const d = v.replace(/\D/g, "").replace(/^0+(?=\d{3})/, "").slice(0, 5); return d.length < 3 ? d : (d.length > 4 ? d.slice(0, -4) + ":" : "") + d.slice(-4, -2) + ":" + d.slice(-2); };
  const day = (d) => new Date(d + "T12:00:00Z").toLocaleDateString("tr-TR", { day: "numeric", month: "long", timeZone: "UTC" });
  const tomorrow = new Date(Date.parse(data.today + "T12:00:00Z") + 864e5).toISOString().slice(0, 10);

  // ---- List ----
  function chip(p) {
    if (p.live) return el("span", "tchip live", "Uygulamada");
    if (p.done === p.movements) return el("span", "tchip wait", "Kontrol bekliyor");
    return el("span", "tchip" + (p.done || p.started ? " part" : ""), p.done + "/" + p.movements);
  }
  function drawList() {
    const words = q.value.toLocaleLowerCase("tr").split(/\s+/).filter(Boolean);
    const byDate = (a, b) => (a.date < b.date ? -1 : 1), byName = (a, b) => a.composer.localeCompare(b.composer, "tr") || a.title.localeCompare(b.title, "tr");
    const past = (p) => !(p.date >= data.today);
    const groups = [
      ["Bugün", items.filter((p) => p.date === data.today)],
      ["Yarın", items.filter((p) => p.date === tomorrow)],
      ["Sıradaki günler", items.filter((p) => p.date > tomorrow).sort(byDate)],
      ["Geçmiş günler", items.filter((p) => p.date && p.date < data.today && !p.live).sort((a, b) => byDate(b, a))],
      ["Takvimde olmayanlar", items.filter((p) => !p.date && !p.live).sort(byName)],
      ["Uygulamada", items.filter((p) => past(p) && p.live).sort(byName)],
    ];
    const out = document.createDocumentFragment();
    for (const [name, list] of groups) {
      const hit = list.filter((p) => words.every((w) => (p.title + " " + p.composer).toLocaleLowerCase("tr").includes(w)));
      if (!hit.length) continue;
      out.append(el("h3", "", name));
      for (const p of hit) {
        const b = el("button", "tp"); b.type = "button"; b.setAttribute("aria-current", String(p.id === current));
        const t = el("span", "tt"); t.append(el("span", "tc", (p.date ? day(p.date) + " · " : "") + p.composer), el("span", "tn", p.title));
        b.append(t, chip(p)); b.onclick = () => { listScroll = scrollY; location.hash = p.id; };
        out.append(b);
      }
    }
    if (!out.childNodes.length) out.append(el("p", "m small", "Aramaya uyan eser yok."));
    listBox.replaceChildren(out);
  }
  q.addEventListener("input", drawList);

  // ---- Saving: each change after a short pause; kept on the phone until the server has it ----
  const keep = {
    get: (id) => { try { return localStorage.getItem("timing:" + id); } catch { return null; } },
    set: (id, v) => { try { localStorage.setItem("timing:" + id, v); } catch {} },
    drop: (id) => { try { localStorage.removeItem("timing:" + id); } catch {} },
    ids: () => { try { return Object.keys(localStorage).filter((k) => k.startsWith("timing:")).map((k) => k.slice(7)); } catch { return []; } },
  };
  const timers = new Map(), unsaved = new Map();  // unsaved: id → JSON of the changed movements
  let saveText = "", saveBad = false;
  function status(text, bad) { saveText = text; saveBad = !!bad; const s = document.getElementById("tsave"); if (s) { s.textContent = text; s.className = "tsave" + (bad ? " bad" : ""); } }
  function changed(id) {
    const { piece, rec } = loaded.get(id), p = byId.get(id);
    const timed = (m) => m.stops.every((s) => !s.approx);
    p.done = piece.movements.filter((m) => rec.movements[m.n].done || timed(m)).length;
    if (rec.movements[piece.movements[mv].n].done) p.live = false;  // a timed piece, timed again
    p.started = Object.values(rec.movements).some((m) => m.stops.some((s) => s.t != null || s.keep || s.note));
    const n = piece.movements[mv].n, all = unsaved.has(id) ? JSON.parse(unsaved.get(id)) : { movements: {} };
    all.movements[n] = rec.movements[n]; unsaved.set(id, JSON.stringify(all)); keep.set(id, unsaved.get(id));
    drawList(); status("Kaydediliyor…");
    clearTimeout(timers.get(id)); timers.set(id, setTimeout(() => save(id), 600));
  }
  async function save(id) {
    clearTimeout(timers.get(id)); timers.delete(id);
    const body = unsaved.get(id) || keep.get(id);
    if (!body) return;
    unsaved.set(id, body);
    try {
      const r = await fetch("/admin/timings/" + id, { method: "PUT", headers: { "Content-Type": "application/json" }, body, keepalive: true });
      if (r.status === 401) { location.reload(); return; }
      if (r.status === 400) { unsaved.delete(id); keep.drop(id); loaded.delete(id); status("Eserin durakları değişmiş; sayfayı yenile", true); return; }
      if (!r.ok) throw new Error(r.status);
      if (unsaved.get(id) !== body) return save(id);  // changed while it was on its way
      unsaved.delete(id); keep.drop(id);
      status("Kaydedildi " + new Date().toLocaleTimeString("tr-TR", { hour: "2-digit", minute: "2-digit" }));
    } catch { status(navigator.onLine ? "Kaydedilemedi; bu cihazda saklandı" : "Bağlantı yok; bu cihazda saklandı", true); }
  }
  addEventListener("online", () => keep.ids().forEach(save));
  /* Leaving for Spotify freezes the page: save first. */
  document.addEventListener("visibilitychange", () => { if (document.hidden) [...timers.keys()].forEach(save); });
  keep.ids().forEach(save);
  setInterval(() => unsaved.forEach((_, id) => { if (!timers.has(id)) save(id); }), 20000);  // only while something waits

  // ---- One piece ----
  async function open(hash) {
    const [id, n] = hash.split("/");
    const mine = ++turn;
    if (!byId.has(id)) { current = null; root.classList.remove("open"); drawList(); scrollTo(0, listScroll); return; }
    if (current !== id) { mv = 0; status(""); }
    current = id; root.classList.add("open"); drawList();
    if (!loaded.has(id) || !unsaved.has(id)) {  // always the latest: the other screen may have saved
      bench.replaceChildren(topBar(), el("p", "m tempty", "Yükleniyor…"));
      try {
        const r = await fetch("/admin/timings/" + id);
        if (r.status === 401) { location.reload(); return; }
        if (!r.ok) throw new Error(r.status);
        const d = await r.json(), kept = unsaved.get(id) || keep.get(id);
        if (kept) for (const [n, m] of Object.entries(JSON.parse(kept).movements)) if (d.rec.movements[n]?.stops.length === m.stops.length) d.rec.movements[n] = m;
        loaded.set(id, d);
      } catch {
        if (mine !== turn) return;
        const b = el("button", "link", "Yeniden dene"); b.type = "button"; b.onclick = () => open(id);
        bench.replaceChildren(topBar(), el("p", "m tempty", "Eser yüklenemedi."), b); return;
      }
      if (mine !== turn) return;
    }
    const { piece, rec } = loaded.get(id), named = piece.movements.findIndex((m) => m.n === n), first = piece.movements.findIndex((m) => !rec.movements[m.n].done);
    mv = named >= 0 ? named : Math.max(0, first);
    draw(); scrollTo(0, 0);
  }

  function topBar() {
    const bar = el("div", "tbar"), back = el("button", "tback", "‹ Eserler"); back.type = "button"; back.onclick = () => { location.hash = ""; };
    const s = el("span", "tsave" + (saveBad ? " bad" : ""), saveText); s.id = "tsave"; s.setAttribute("role", "status"); bar.append(back, el("span", "", ""), s);
    return bar;
  }

  /* The address keeps the movement, so a page the phone reloads after Spotify opens where it was. */
  function go(i) { mv = i; history.replaceState(null, "", "#" + current + "/" + loaded.get(current).piece.movements[i].n); draw(); }

  function draw() {
    const { piece, rec } = loaded.get(current), m = piece.movements[mv], r = rec.movements[m.n];
    const bar = topBar();
    const mvs = el("div", "tmv"); mvs.setAttribute("role", "group"); mvs.setAttribute("aria-label", "Bölümler");
    if (piece.movements.length > 1) piece.movements.forEach((x, i) => {
      const done = rec.movements[x.n].done, b = el("button", "", x.n + (done ? " ✓" : "")); b.type = "button";
      b.setAttribute("aria-pressed", String(i === mv)); b.setAttribute("aria-label", x.n + ". bölüm" + (done ? ", tamamlandı" : "")); b.onclick = () => go(i); mvs.append(b);
    });
    const card = el("section", "tcard"), info = el("div", "tinfo"), links = el("div", "tlinks");
    info.append(el("div", "m small", (piece.movements.length > 1 ? m.n + ". bölüm · " : "") + fmt(m.dur)), el("div", "th", m.heading));
    info.firstChild.style.margin = "0";
    (m.tracks.length ? m.tracks.map((t) => "track/" + t) : ["album/" + piece.album]).forEach((path, i, all) => {
      const a = el("a", "tsp", all.length > 1 ? "Spotify'da aç, " + (i + 1) + ". parça" : "Spotify'da aç"); a.href = "https://open.spotify.com/" + path; a.target = "_blank"; a.rel = "noopener"; links.append(a);
    });
    if (m.split) info.append(el("div", "m small", "Spotify'da iki parça: ikincisi " + fmt(m.split) + " sonra başlar. Süreleri bölümün başından yaz."));
    card.append(info, links);
    const list = el("ol", "tstops"); m.stops.forEach((x, i) => list.append(row(x, r.stops[i])));
    const foot = el("div", "tfoot"), next = piece.movements.findIndex((x, i) => i > mv && !rec.movements[x.n].done);
    const n = piece.movements.length > 1 ? "Bölüm" : "Eser", b = el("button", r.done ? "tdone" : "", r.done ? n + " tamam ✓" : piece.movements.length > 1 ? "Bu bölümü tamamladım" : "Bu eseri tamamladım"); b.type = "button";
    b.onclick = () => { r.done = !r.done; changed(current); draw(); };
    const all = piece.movements.every((x) => rec.movements[x.n].done);
    foot.append(el("span", "m", all ? "Eser kontrole hazır." : "Boş kalan durak “tahmin doğru” sayılır."), b);
    if (r.done && next >= 0) { const g = el("button", "", piece.movements[next].n + ". bölüme geç"); g.type = "button"; g.onclick = () => { go(next); scrollTo(0, 0); }; foot.append(g); }
    bench.replaceChildren(bar, el("div", "m small", (piece.date ? day(piece.date) + " · " : "") + piece.composer), el("h1", "", piece.title), el("div", "m", piece.recording), mvs, card, list, foot);
    bench.children[1].style.margin = "0";
  }

  function row(x, v) {
    const li = el("li", "ts");
    const paint = () => {
      li.className = "ts" + (v.keep ? " off" : "");
      const est = x.label || (x.approx ? "≈ " : "") + fmt(x.t) + (x.t2 != null ? "–" + fmt(x.t2) : "");
      const set = el("div", "tset"), extra = el("div", "tx");
      if (!v.keep) { set.append(field("t", x.t2 != null ? "Başlangıç" : "")); if (x.t2 != null) set.append(field("t2", "Bitiş")); }
      if (!x.label) { const l = el("label", "", ""), c = el("input"); c.type = "checkbox"; c.checked = !!v.keep; c.onchange = () => { v.keep = c.checked; changed(current); paint(); }; l.append(c, "Duymadım"); extra.append(l); }
      if (v.note || li.dataset.note) {
        const t = el("textarea"); t.value = v.note || ""; t.placeholder = "Ne duydun? (ör. obua değil, klarnet)"; t.setAttribute("aria-label", "Not"); t.oninput = () => { v.note = t.value.trim(); changed(current); }; extra.append(t);
      } else { const b = el("button", "", "Not ekle"); b.type = "button"; b.onclick = () => { li.dataset.note = "1"; paint(); li.querySelector("textarea").focus(); }; extra.append(b); }
      li.replaceChildren(el("div", "told", est), el("div", "thear", x.hear), set, extra);
    };
    const field = (k, name) => {
      const f = el("div", "tf"), i = el("input"), base = x[k];
      const show = () => { i.value = fmt(v[k]); i.className = v[k] != null ? "on" : ""; back.hidden = on.hidden = base == null && v[k] == null; };
      i.type = "text"; i.inputMode = "numeric"; i.autocomplete = "off"; i.placeholder = fmt(base) || "–"; i.setAttribute("aria-label", (name || "Süre") + ", " + (x.label || fmt(x.t))); i.enterKeyHint = "done";
      i.onfocus = () => i.select();
      i.oninput = () => { i.value = mask(i.value); i.classList.toggle("bad", Number.isNaN(parse(i.value))); };
      i.onkeydown = (e) => { if (e.key === "Enter") i.blur(); };
      i.onchange = () => { const s = parse(i.value); if (Number.isNaN(s)) return; v[k] = s; show(); changed(current); };
      const step = (d) => { const b = el("button", "", d < 0 ? "−1" : "+1"); b.type = "button"; b.setAttribute("aria-label", d < 0 ? "1 saniye geri" : "1 saniye ileri"); b.onclick = () => { v[k] = Math.max(0, Math.round(v[k] ?? base ?? 0) + d); show(); changed(current); }; return b; };
      if (name) f.append(el("span", "tk", name));
      const back = step(-1), on = step(1);
      f.append(back, i, on); show(); return f;
    };
    paint(); return li;
  }

  addEventListener("hashchange", () => open(decodeURIComponent(location.hash.slice(1))));
  drawList();
  if (location.hash.length > 1) open(decodeURIComponent(location.hash.slice(1)));
  else if (matchMedia("(min-width:900px)").matches) { const p = items.find((x) => x.date === tomorrow); if (p) open(p.id); }
})();
`;
