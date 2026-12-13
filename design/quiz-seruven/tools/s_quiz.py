"""Keşfet K1 and the quiz flow. Copy: content/drafts/quiz-seruven-pilot/quiz-2026-12-16.md and -17.md."""
from core import *




def badge(icon):
    return ('<span style="position: absolute; top: 8px; right: 8px; width: 28px; height: 28px; border-radius: 50%; background: var(--bg); '
            f'box-shadow: 0 0 0 .5px var(--rule); display: flex; align-items: center; justify-content: center; color: var(--accent)">{ic(icon, "s16")}</span>')


# ───────────── Keşfet K1 ─────────────
DL = dict(
    tr=dict(title='Keşfet', quiz='Günün Quiz’i', ser='Bestecinin Serüveni', q0='Quiz #42 · 5 soru', q1='4/5 · Seri 7 gün', q1b='Yarın yeni quiz',
            q2='Quiz #42 · 5 soru', q2b='Seri 6 gün · bugünkü quiz hazır', s0='Heiligenstadt, 1802', s1='Okundu · Heiligenstadt, 1802', s2='Viyana, 1804',
            pl=[('Besteciler', 'Tallis’ten Barber’a'), ('Dönemler', 'Rönesans’tan 20. yüzyıla'), ('Türler', 'Senfoniler, konçertolar, oda müziği')],
            search='Eser, besteci, terim'),
    en=dict(title='Discover', quiz='Daily Quiz', ser='The Composer’s Journey', q0='Quiz #42 · 5 questions', s0='Heiligenstadt, 1802',
            pl=[('Composers', 'From Tallis to Barber'), ('Eras', 'From the Renaissance to the 20th century'), ('Forms', 'Symphonies, concertos, chamber music')],
            search='Pieces, composers, terms'),
    de=dict(title='Entdecken', quiz='Tagesquiz', ser='Lebenswege', q0='Quiz Nr. 42 · 5 Fragen', s0='Heiligenstadt, 1802',
            pl=[('Komponisten', 'Von Tallis bis Barber'), ('Epochen', 'Von der Renaissance bis ins 20. Jahrhundert'), ('Gattungen', 'Sinfonien, Konzerte, Kammermusik')],
            search='Werke, Komponisten, Begriffe'),
)
PLATES = [
    [('c/bach', '50% 20%'), ('c/mozart', '50% 30%'), ('c/beethoven', '50% 20%'), ('c/tchaikovsky', '50% 18%')],
    [('p/palestrina-missa-papae-marcelli', '50% 30%'), ('p/bach-keyboard-concerto-5', '50% 50%'), ('p/mozart-piano-concerto-21', '50% 50%'),
     ('p/schubert-symphony-8', '50% 50%'), ('p/dvorak-symphony-7', '50% 50%'), ('p/ravel-daphnis-et-chloe-suite-2', '50% 50%')],
    [('p/bach-brandenburg-concerto-5', '42% 50%'), ('p/liszt-piano-concerto-1', '50% 50%'), ('p/bach-double-violin-concerto', '62% 40%'), ('p/saint-saens-symphony-3', '50% 50%')],
]


TILE = 'height: 171px; background-color: var(--bg); box-shadow: inset 0 0 0 1.5px var(--rule)'


def disc(img):
    """Revision 5 (owner-approved on K1-a-light): the Discover tile is a page-coloured square with a hairline ring, holding a 150 px
    round picture. Same structure in light and dark; the painted image is never blended or inverted."""
    return ('<span class="med" style="width: 150px; height: 150px; background: transparent; position: relative; overflow: hidden; border-radius: 50%" aria-hidden="true">'
            f'{img}</span>')


QCARD = f'<img src="{A("assets/ill/hf/q-card.jpg")}" alt="" style="position: absolute; width: 168px; left: -9px; top: -4px; display: block">'


def quiz_card(L, state, dark):
    tile = f'<span class="qs-tile mt" style="{TILE}">{disc(QCARD)}{badge("check") if state == 1 else ""}</span>'
    if state == 0:
        m = f'<span class="m">{L["q0"]}</span>'
    elif state == 1:
        m = f'<span class="m" style="color: var(--ink)">{L["q1"]}</span><span class="m">{L["q1b"]}</span>'
    else:
        m = f'<span class="m">{L["q2"]}</span><span class="m" style="color: var(--accent); font-weight: 600">{L["q2b"]}</span>'
    return f'<a class="qs-card" href="#">{tile}<span class="qs-lab"><span class="n">{L["quiz"]}</span>{m}</span></a>'


def ser_card(L, state, dark):
    if state == 2:
        tile = f'<span class="qs-tile mt" style="{TILE}">{disc(scene("B", 150, 150, 1.28, .47, .64))}</span>'
        m = f'<span class="m" style="display: flex; align-items: center; gap: 5px">{ic("lock", "s14", "Premium")}<span>{L["s2"]}</span></span>'
    else:
        tile = f'<span class="qs-tile mt" style="{TILE}">{disc(scene("A", 150, 150, 1.28, .505, .618))}{badge("check") if state == 1 else ""}</span>'
        m = f'<span class="m">{L["s1"] if state == 1 else L["s0"]}</span>'
    return f'<a class="qs-card" href="#">{tile}<span class="qs-lab"><span class="n">{L["ser"]}</span>{m}</span></a>'


def discover(state, lang='tr'):
    L = DL[lang]

    def fn(dark):
        plates = ''
        for i, (name, sub) in enumerate(L['pl']):
            imgs = ''.join(f'<img src="{A("assets/" + p + ".jpg")}" alt="" style="object-position: {pos}">' for p, pos in PLATES[i])
            plates += (f'<a class="pl" href="#" style="margin-top: {26 if i == 0 else 22}px"><span class="plate" style="height: 124px">{imgs}</span>'
                       f'<span class="plab"><span><span class="n">{name}</span><span class="m">{sub}</span></span><span class="ic chev i-chev" aria-hidden="true"></span></span></a>')
        body = (f'<div class="gut col" style="padding-top: 76px">\n<h1 class="t-large">{L["title"]}</h1>\n'
                f'<div style="margin-top: 20px; display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 12px">{quiz_card(L, state, dark)}{ser_card(L, state, dark)}</div>\n'
                f'{plates}\n</div>\n'
                '<div class="sback glass"><span class="ic i-today" role="img" aria-label="Sekmelere dön"></span></div>\n'
                f'<div class="sfield glass cap"><span class="ic s20 i-search" aria-hidden="true"></span>{L["search"]}</div>')
        return phone(body, dark)
    return fn


def k1_states(dark):
    """Main board: all six card states side by side."""
    L = DL['tr']
    cols = [('Quiz · bugün çözülmedi', quiz_card(L, 0, dark)), ('Quiz · çözüldü', quiz_card(L, 1, dark)), ('Quiz · seri bugün bitebilir', quiz_card(L, 2, dark)),
            ('Serüven · öne çıkan an', ser_card(L, 0, dark)), ('Serüven · okundu', ser_card(L, 1, dark)), ('Serüven · kilitli (Premium)', ser_card(L, 2, dark))]
    cells = ''.join(f'<div style="width: 171px"><p class="t-label" style="margin-bottom: 12px; min-height: 32px">{t}</p>{c}</div>' for t, c in cols)
    return (f'<div class="dc{" dark" if dark else ""}" style="width: 1300px; height: 380px; padding: 40px 48px">'
            f'<div style="display: flex; gap: 36px; align-items: flex-start">{cells}</div></div>')


# ───────────── Quiz ─────────────
def qhead(label, prompt, dark, small=False):
    return (f'<div class="rowf" style="justify-content: space-between; gap: 12px; min-height: 56px"><p class="t-label">{label}</p>{mh(dark, "s56")}</div>'
            f'<h1 class="{"t-20" if small else "t-24"}" style="margin-top: 6px">{prompt}</h1>')


def opts(items, compact=False):
    """items: (text, state) with state None | 'ok' | 'ok-you' | 'no' | 'dim'."""
    out = ''
    for text, st in items:
        cls, tag = '', ''
        if st == 'ok':
            cls, tag = 'ok', f'<span class="st">{ic("check", "s16")}Doğru cevap</span>'
        elif st == 'ok-you':
            cls, tag = 'ok', f'<span class="st">{ic("check", "s16")}Doğru</span>'
        elif st == 'no':
            cls, tag = 'no', f'<span class="st">{ic("close", "s14")}Senin cevabın</span>'
        elif st == 'dim':
            cls = 'dim'
        out += f'<button class="opt {"c" if compact else ""} {cls}"><span>{text}</span>{tag}</button>'
    return f'<div class="opts" style="margin-top: 20px">{out}</div>'


def qscreen(step, inner, dark, button=None, quiet=False):
    b = f'<div class="pinb"><button class="btn{" quiet" if quiet else ""}">{button}</button></div>' if button else ''
    return phone(f'{qnav(step)}\n<div class="gut col" style="padding-top: 112px">\n{inner}\n</div>\n{b}', dark)


def intro(lang='tr'):
    T = dict(tr=('Günün Quiz’i', 'Quiz #42 · 17 Aralık Perşembe', '5 soru · yaklaşık 1 dakika', 'Başla', 'Seri 6 gün', 'Kapat'),
             en=('Daily Quiz', 'Quiz #42 · Thursday 17 December', '5 questions · about a minute', 'Start', '6-day streak', 'Close'))[lang]

    def fn(dark):
        body = (qnav(0, close_label=T[5]) +
                f'<div class="gut col" style="padding-top: 128px; align-items: center; text-align: center">'
                f'{mas("M1", dark, 264)}'
                f'<p class="t-label acc" style="margin-top: 22px">{T[1]}</p>'
                f'<h1 class="t-large" style="margin-top: 8px">{T[0]}</h1>'
                f'<p class="t-sec" style="margin-top: 10px; font-size: 17px">{T[2]}</p>'
                f'<p class="t-meta" style="margin-top: 22px; display: flex; align-items: center; gap: 8px">{notes("11111", "s14", 2)}<span>{T[4]}</span></p></div>'
                f'<div class="pinb"><button class="btn">{T[3]}</button></div>')
        return phone(body, dark)
    return fn


Q1 = dict(
    tr=('Soru 1 / 5 · Bugünün eserinden', 'Bugünkü 5. Brandenburg Konçertosu’nda bir çalgı arka planda başlıyor ve sonunda dakikalarca tek başına çalıyor. Hangisi?',
        ['Flüt', 'Keman', 'Klavsen', 'Viyolonsel']),
    en=('Question 1 / 5 · From today’s piece', 'In today’s Brandenburg Concerto No. 5, one instrument starts in the background and ends up playing alone for minutes on end. Which one?',
        ['Flute', 'Violin', 'Harpsichord', 'Cello']),
    de=('Frage 1 / 5 · Aus dem Werk des Tages', 'In seinen früheren Klavierkonzerten hatte Beethoven selbst den Solopart gespielt. Warum spielte bei der Uraufführung des 5. Klavierkonzerts ein anderer?',
        ['Sein Gehör reichte dafür nicht mehr aus', 'Er war auf Konzertreise in London', 'Die französischen Behörden hatten ihm Auftritte verboten', 'Er wollte lieber selbst dirigieren']),
)


def q_four(lang='tr'):
    lab, prompt, o = Q1[lang]
    return lambda dark: qscreen(1, qhead(lab, prompt, dark) + opts([(t, None) for t in o]), dark)


def q_portrait(stage):
    def fn(dark):
        blur = 'blur(16px)' if stage == 1 else 'blur(7px)'
        dots = ''.join(f'<i style="width: 6px; height: 6px; border-radius: 50%; background: var(--{"ink" if i < stage else "sel"})"></i>' for i in range(3))
        img = (f'<div style="margin-top: 14px; height: 236px; border-radius: 16px; overflow: hidden; position: relative; box-shadow: 0 0 0 .5px var(--rule)">'
               f'<img src="{A("assets/c/haydn.jpg")}" alt="Bulanık bir besteci portresi" style="width: 100%; height: 100%; object-fit: cover; object-position: 50% 22%; filter: {blur}; transform: scale(1.12); display: block"></div>'
               f'<div class="rowf" style="justify-content: space-between; margin-top: 8px"><span class="t-cap">{"İlk tahmin · 3 hakkın var" if stage == 1 else "İkinci tahmin: portre biraz daha açıldı"}</span>'
               f'<span class="rowf" style="gap: 5px" role="img" aria-label="Tahmin {stage} / 3">{dots}</span></div>')
        names = ['Joseph Haydn', 'Wolfgang Amadeus Mozart', 'Antonio Salieri', 'Christoph Willibald Gluck']
        st = [None, None, 'dim' if stage == 2 else None, None]
        o = ''.join(f'<button class="opt c {s or ""}" style="min-height: 48px"><span{" style=&quot;text-decoration: line-through&quot;" if s else ""}>{n}</span></button>' for n, s in zip(names, st))
        o = o.replace('&quot;', '"')
        inner = (f'<div class="rowf" style="justify-content: space-between; gap: 12px; min-height: 56px"><p class="t-label">Soru 3 / 5 · Portre</p>{mh(dark, "s56")}</div>'
                 '<h1 class="t-24" style="margin-top: 6px">Besteciyi bul.</h1>'
                 '<p class="t-sec" style="margin-top: 6px">İpucu: Yüzden fazla senfoni yazdı; genç Beethoven 1792’de onunla çalışmak için Viyana’ya geldi.</p>'
                 + img + f'<div class="opts" style="margin-top: 14px">{o}</div>')
        return qscreen(3, inner, dark)
    return fn


TL = [('8. Piyano Sonatı, “Patetik”', 1798), ('14. Piyano Sonatı, “Ay Işığı”', 1801), ('3. Senfoni, “Eroica”', 1804), ('9. Senfoni', 1824)]


def q_timeline(dark):
    order = [2, 0, 3, 1]
    rows = ''
    for k, i in enumerate(order):
        rows += (f'<div class="tl"><span class="h" role="img" aria-label="Sürükle">{ic("drag", "s20")}</span><span>{TL[i][0]}</span>'
                 f'<span class="ud"><button aria-label="Yukarı taşı" style="opacity: {".3" if k == 0 else "1"}">{ic("up", "s20")}</button>'
                 f'<button aria-label="Aşağı taşı" style="opacity: {".3" if k == 3 else "1"}">{ic("down", "s20")}</button></span></div>')
    inner = (qhead('Soru 4 / 5 · Zaman çizgisi', 'Beethoven’ın bu eserlerini yazılış sırasına koy, en eskisi başta.', dark)
             + '<p class="t-cap" style="margin-top: 18px; letter-spacing: .08em; text-transform: uppercase">En eski</p>'
             + f'<div class="opts" style="margin-top: 8px">{rows}</div>'
             + '<p class="t-cap" style="margin-top: 8px; letter-spacing: .08em; text-transform: uppercase">En yeni</p>'
             + '<p class="t-meta" style="margin-top: 14px">Sürükle ya da okları kullan.</p>')
    return qscreen(4, inner, dark, 'Sırayı onayla')


def a_timeline(dark):
    you = [1, 0, 2, 3]
    rows = ''
    for k in range(4):
        ok = you[k] == k
        rows += (f'<div class="tl" style="min-height: 52px; padding-right: 0"><span style="font: 600 13px/1 var(--sans); color: var(--ink3); width: 14px">{k + 1}</span><span>{TL[k][0]}</span>'
                 f'<span class="yr">{TL[k][1]}<span style="color: var(--{"accent" if ok else "ink3"}); display: flex">{ic("check" if ok else "close", "s16", "Yerinde" if ok else "Senin sıranda başka yerdeydi")}</span></span></div>')
    inner = (f'<p class="t-label" style="min-height: 22px">Soru 4 / 5 · Zaman çizgisi</p>'
             '<h1 class="t-20" style="margin-top: 4px">Beethoven’ın bu eserlerini yazılış sırasına koy, en eskisi başta.</h1>'
             f'<div class="opts" style="margin-top: 16px">{rows}</div>'
             f'<div class="ans" style="margin-top: 18px">{mh(dark, pose="M4")}<div><p class="verdict">Doğru sıra bu.</p>'
             '<p class="t-sec" style="margin-top: 4px">Dört eserden ikisi yerindeydi. Listedeki ilk ve son eser arasında 26 yıl var; Dokuzuncu Senfoni’yi yazdığında Beethoven neredeyse tamamen sağırdı.</p>'
             '<a class="t-link" href="#" style="display: block; margin-top: 10px; font-size: 15px">9. Senfoni · Eseri aç ›</a></div></div>')
    return qscreen(4, inner, dark, 'Sonraki soru')


def q_lines(dark):
    inner = (qhead('Soru 2 / 5 · Bu satırları kim yazdı?', 'Ekim 1802’de bu satırları kim yazdı?', dark)
             + '<div class="card" style="margin-top: 16px; padding: 18px 20px"><p style="font: italic 400 19px/1.45 var(--serif)">“Ama ne büyük bir aşağılanmaydı, yanımdaki biri uzaktan bir flüt duyarken benim hiçbir şey duymamam”</p></div>'
             + opts([(n, None) for n in ['Ludwig van Beethoven', 'Joseph Haydn', 'Franz Schubert', 'Wolfgang Amadeus Mozart']], True))
    return qscreen(2, inner, dark)


def q_myth(dark):
    inner = (qhead('Soru 4 / 5 · Efsane mi, gerçek mi?', 'Beethoven 5. Senfoni’nin girişi için bizzat “Kader kapıyı işte böyle çalar!” demiştir.', dark)
             + f'<div class="big2" style="margin-top: 24px"><button class="opt">{ic("doc")}<span>Gerçek</span></button>'
             f'<button class="opt">{ic("myth")}<span>Büyük olasılıkla efsane</span></button></div>')
    return qscreen(4, inner, dark)


def a_myth(dark):
    inner = (f'<p class="t-label" style="min-height: 22px">Soru 4 / 5 · Efsane mi, gerçek mi?</p>'
             '<h1 class="t-20" style="margin-top: 4px">Beethoven 5. Senfoni’nin girişi için bizzat “Kader kapıyı işte böyle çalar!” demiştir.</h1>'
             f'<div class="big2" style="margin-top: 18px"><button class="opt no" style="min-height: 104px">{ic("doc")}<span>Gerçek</span><span class="st">{ic("close", "s14")}Senin cevabın</span></button>'
             f'<button class="opt ok" style="min-height: 104px">{ic("myth")}<span>Büyük olasılıkla efsane</span><span class="st">{ic("check", "s16")}Cevap</span></button></div>'
             f'<div class="ans" style="margin-top: 20px">{mh(dark, pose="M4")}<div><p class="verdict">Büyük olasılıkla efsane.</p>'
             '<p class="t-sec" style="margin-top: 4px">Tek kaynak Anton Schindler; Beethoven’ın konuşma defterlerine eklediği sahte notlar 1977’de ortaya çıkarıldı.</p>'
             '<p class="t-sec" style="margin-top: 8px">Beethoven’ın öğrencisi Carl Czerny daha sakin bir hikâye anlatıyordu: Ritim bir sarı kiraz kuşunun ötüşünden gelmişti.</p>'
             '<a class="t-link" href="#" style="display: block; margin-top: 10px; font-size: 15px">Hikâyenin tamamı: Efsane mi, gerçek mi? ›</a></div></div>')
    return qscreen(4, inner, dark, 'Sonraki soru')


def q_painting(dark):
    inner = (qhead('Soru 5 / 5 · Tablo', 'Bu tablo uygulamada Beethoven’ın senfonilerinden birine eşlik ediyor. Hangisine?', dark)
             + f'<img src="{A("assets/p/beethoven-symphony-3.jpg")}" alt="Köprüde elinde bayrak tutan genç bir general" style="margin-top: 14px; width: 100%; height: 218px; object-fit: cover; object-position: 50% 22%; border-radius: 16px; display: block">'
             + opts([(n, None) for n in ['3. Senfoni, “Eroica”', '5. Senfoni', '7. Senfoni', '9. Senfoni']], True).replace('margin-top: 20px', 'margin-top: 14px'))
    return qscreen(5, inner, dark)


A1 = dict(
    tr=('Soru 1 / 5 · Bugünün eserinden', Q1['tr'][1], [('Flüt', None), ('Keman', None), ('Klavsen', 'ok-you'), ('Viyolonsel', None)], 'Doğru bildin.',
        'Bach bu partiyi büyük olasılıkla kendisi çaldı; belki de Köthen sarayı için 1719’da Berlinli usta Michael Mietke’den alınan yeni bir klavsende.',
        '5. Brandenburg Konçertosu · Eseri aç ›', 'Sonraki soru'),
    de=('Frage 1 / 5 · Aus dem Werk des Tages', Q1['de'][1], [(Q1['de'][2][0], 'ok-you'), (Q1['de'][2][1], None), (Q1['de'][2][2], None), (Q1['de'][2][3], None)], 'Richtig.',
        'Die Uraufführung spielte Friedrich Schneider am 28. November 1811 in Leipzig; in Wien spielte es Beethovens Schüler Carl Czerny erstmals im Februar 1812.',
        'Klavierkonzert Nr. 5 · Werk öffnen ›', 'Nächste Frage'),
)


def a_correct(lang='tr'):
    lab, prompt, o, verdict, dyk, link, nxt = A1[lang]

    def fn(dark):
        ob = opts(o, True).replace('margin-top: 20px', 'margin-top: 16px')
        if lang == 'de':
            ob = ob.replace('Doğru', 'Richtig')
        inner = (f'<p class="t-label" style="min-height: 22px">{lab}</p><h1 class="t-20" style="margin-top: 4px">{prompt}</h1>' + ob
                 + f'<div class="ans" style="margin-top: 18px">{mh(dark, pose="M3")}<div><p class="verdict">{verdict}</p><p class="t-sec" style="margin-top: 4px">{dyk}</p>'
                 f'<a class="t-link" href="#" style="display: block; margin-top: 10px; font-size: 15px">{link}</a></div></div>')
        return qscreen(1, inner, dark, nxt)
    return fn


def a_wrong(dark):
    o = [('Michael Umlauf', 'ok'), ('Antonio Salieri', 'no'), ('Carl Czerny', None), ('Ignaz von Seyfried', None)]
    inner = ('<p class="t-label" style="min-height: 22px">Soru 5 / 5</p>'
             '<h1 class="t-20" style="margin-top: 4px">1824’teki 9. Senfoni prömiyerinde Beethoven, orkestrayı asıl yöneten kişinin yanında sahnedeydi. Kimdi o?</h1>'
             + opts(o, True).replace('margin-top: 20px', 'margin-top: 16px')
             + f'<div class="ans" style="margin-top: 18px">{mh(dark, pose="M4")}<div><p class="verdict">Cevap: Michael Umlauf.</p>'
             '<p class="t-sec" style="margin-top: 4px">Bu, Beethoven’ın on yıldır ilk kez bir konser sahnesine çıkışıydı; Umlauf, konserin verildiği Kärntnertor Tiyatrosu’nun müzik direktörüydü.</p>'
             f'<a class="t-link" href="#" style="display: flex; align-items: center; gap: 6px; margin-top: 10px; font-size: 15px">{ic("lock", "s16", "Premium")}<span>9. Senfoni · Eseri aç ›</span></a></div></div>')
    return qscreen(5, inner, dark, 'Sonucu gör')


RL = dict(
    tr=dict(lab='Quiz #42 · 16 Aralık Çarşamba', tom='Yarın Beethoven’ın günü ve “İmparator” Konçertosu.', streak='Seri 7 gün', share='Paylaş', stats='İstatistikler',
            quick='Hızlı quiz', arch='Arşiv', done='Bugünkü quiz tamam.', new='Yarın yine gel.', late='Portreyi ikinci tahminde buldun; doğru sayılır.', ans='Cevaplara bak', perfect='Hepsi doğru.', close='Kapat'),
    en=dict(lab='Quiz #42 · Wednesday 16 December', tom='Tomorrow: Beethoven’s day, and his Emperor Concerto.', streak='7-day streak', share='Share', stats='Statistics',
            quick='Quick quiz', arch='Archive', close='Close', late='Portrait found on the second guess; it still counts.'),
)


def rows(L, locked=True, with_answers=False):
    lk = f'<span class="r">{ic("lock", "s18", "Premium")}</span>' if locked else '<span class="r"><span class="ic chev i-chev" aria-hidden="true"></span></span>'
    ch = '<span class="r"><span class="ic chev i-chev" aria-hidden="true"></span></span>'
    r = ''
    if with_answers:
        r += f'<a class="gr" href="#">{ic("check", "s20")}<span>{L["ans"]}</span>{ch}</a>'
    r += (f'<a class="gr" href="#">{ic("stats", "s20")}<span>{L["stats"]}</span>{ch}</a>'
          f'<a class="gr" href="#">{ic("metronome", "s20")}<span>{L["quick"]}</span>{lk}</a>'
          f'<a class="gr" href="#">{ic("archive", "s20")}<span>{L["arch"]}</span>{lk}</a>')
    return f'<div class="glist" style="margin-top: 18px; align-self: stretch; text-align: left">{r}</div>'


def result(pattern='11h10', lang='tr'):
    L = RL[lang]
    n = sum(c in '1h' for c in pattern)

    def fn(dark):
        line = L['tom'] if n < 5 else f'{L["perfect"]} {L["tom"]}'
        body = (qnav(0, close_label=L['close']) +
                '<div class="gut col" style="padding-top: 100px; align-items: center; text-align: center">'
                f'{mas("M5" if n == 5 else "M3" if n >= 3 else "M4", dark, 150)}'
                f'<p class="t-label" style="margin-top: 12px">{L["lab"]}</p>'
                f'<h1 style="font: 500 52px/1.05 var(--serif); margin-top: 6px">{n} / 5</h1>'
                f'<div style="margin-top: 12px">{notes(pattern, "", 8)}</div>'
                + (f'<p class="t-cap" style="margin-top: 6px; display: flex; align-items: center; gap: 5px; color: var(--ink2)">{ic("half", "s14")}<span>{L["late"]}</span></p>' if 'h' in pattern else '') +
                f'<p class="t-meta14" style="margin-top: 10px; color: var(--ink)">{L["streak"]}</p>'
                f'<p class="t-hook" style="margin-top: 8px; font-size: 16px">{line}</p>'
                f'<button class="btn" style="margin-top: 18px; align-self: stretch">{ic("share", "s20")}{L["share"]}</button>'
                + rows(L) + '</div>')
        return phone(body, dark)
    return fn


def tomorrow(dark):
    L = RL['tr']
    body = (qnav(0, back=True, close_label='Geri') +
            '<div class="gut col" style="padding-top: 104px; align-items: center; text-align: center">'
            f'{mas("M6", dark, 170)}'
            f'<h1 class="t-title" style="margin-top: 14px">{L["done"]}</h1>'
            f'<p class="t-sec" style="margin-top: 6px; font-size: 17px">{L["new"]}</p>'
            f'<div class="rowf" style="gap: 10px; margin-top: 16px">{notes("11h10", "s18", 5)}<span class="t-meta14" style="color: var(--ink)">4 / 5 · Seri 7 gün</span></div>'
            f'<button class="btn quiet" style="margin-top: 20px; align-self: stretch">{ic("share", "s20")}{L["share"]}</button>'
            + rows(L, with_answers=True) + '</div>')
    return phone(body, dark)


def stats(dark):
    cells = ''.join(f'<div class="stat"><p class="v">{v}</p><p class="k">{k}</p></div>' for v, k in
                    [('23', 'Oynanan quiz'), ('%78', 'Doğru oranı'), ('7 gün', 'Şimdiki seri'), ('12 gün', 'En uzun seri')])
    week = [('Per', 4), ('Cum', 5), ('Cmt', None), ('Paz', 3), ('Pzt', 4), ('Sal', 5), ('Çar', 4)]
    days = ''
    for d, s in week:
        if s is None:
            col = f'<span style="height: 62px; display: flex; align-items: center; color: var(--ink2)">{ic("freeze", "s18", "Dondurma hakkı kullanıldı")}</span><span class="n">–</span>'
        else:
            col = '<span style="height: 62px; display: flex; flex-direction: column-reverse; gap: 3px">' + ''.join(f'<i class="{"" if i < s else "o"}"></i>' for i in range(5)) + f'</span><span class="n">{s}</span>'
        days += f'<div class="day">{col}<span>{d}</span></div>'
    body = (qnav(0, back=True, close_label='Geri') +
            '<div class="gut col" style="padding-top: 112px">'
            '<h1 class="t-large">İstatistikler</h1>'
            f'<div style="display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 12px; margin-top: 20px">{cells}</div>'
            '<p class="t-label" style="margin-top: 30px">Son 7 gün</p>'
            f'<div class="card" style="margin-top: 10px; display: flex; padding: 16px 10px">{days}</div>'
            '<p class="t-label" style="margin-top: 30px">Dondurma hakkı</p>'
            f'<div class="card" style="margin-top: 10px; display: flex; gap: 14px; align-items: flex-start"><span style="color: var(--accent); display: flex; margin-top: 2px">{ic("freeze")}</span>'
            '<div><p style="font: 500 17px/1.3 var(--serif)">Cumartesi günü kullanıldı</p>'
            '<p class="t-sec" style="margin-top: 4px">Bir günü kaçırırsan serin bozulmaz. Hak, yedi günlük seriden sonra yenilenir; yenisi 4 gün sonra hazır.</p></div></div>'
            '<p class="t-cap" style="margin-top: 16px">Seri ve istatistikler yalnızca burada görünür.</p></div>')
    return phone(body, dark)


def lock_sheet(dark):
    base = result('11h10')(dark)
    sheet = ('<div class="scrim"></div>'
             '<div class="sheet" style="height: 490px"><div class="grab"></div>'
             '<div class="gut col" style="padding-top: 34px">'
             f'{mas("S3", dark, 132)}'
             '<h1 class="t-24" style="margin-top: 14px">Hızlı quiz Premium’da</h1>'
             '<p class="t-sec" style="margin-top: 8px; font-size: 16px">Günün quiz’i herkese açık kalır. Premium ile istediğin zaman beş soruluk yeni bir tur açabilir, geçmiş günlerin quiz’lerini arşivden çözebilirsin.</p>'
             '<button class="btn" style="margin-top: 24px">Premium’u gör</button>'
             '<button class="btn quiet" style="margin-top: 10px">Şimdi değil</button>'
             '</div></div>')
    return base[:base.rfind('</div>')] + sheet + '\n</div>'


def share(fmt='story', lang='tr', dark=False):
    T = dict(tr=('Günün Quiz’i #42', 'Seri 7 gün'), en=('Daily Quiz #42', '7-day streak'))[lang]
    story = fmt == 'story'
    px = 120 if story else 104

    def g(c):
        svg = (f'<svg viewBox="0 0 24 24" width="{px}" height="{px}" fill="none" stroke="currentColor" stroke-width="{1.8 if c == "h" else 1.5}" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">'
               + ICONS[{'1': 'note-fill', 'h': 'half', '0': 'note'}[c]][0] + '</svg>')
        return f'<span class="off">{svg}</span>' if c == '0' else svg
    big = '<span class="notes" style="gap: 30px" role="img" aria-label="4 / 5">' + ''.join(g(c) for c in '11h10') + '</span>'
    mw = 560 if story else 400
    card = f'<span style="position: absolute; left: 19.5%; top: 51.6%; transform: translate(-50%, -50%) rotate(-7deg); font: 500 {round(mw * .066)}px/1 var(--serif); color: #2A2420; white-space: nowrap">4 / 5</span>'
    body = (f'<div class="sc sc-{fmt}{" dark" if dark else ""}">'
            '<div class="col sc-c" style="flex: 1; justify-content: center">'
            f'{mas("S2", dark, mw + 40, card)}'
            f'<p class="sc-over" style="margin-top: {56 if story else 28}px">{T[0]}</p>'
            f'<h1 style="font: 500 {168 if story else 132}px/1 var(--serif); margin-top: {28 if story else 16}px">4 / 5</h1>'
            f'<div style="margin-top: {48 if story else 30}px">{big}</div>'
            f'<p class="sc-hap" style="margin-top: {40 if story else 24}px">{T[1]}</p>'
            '</div>'
            '<div class="sc-foot"><span class="sc-word">DailyClassical</span><span class="sc-url">dailyclassical.co</span></div></div>')
    return body
