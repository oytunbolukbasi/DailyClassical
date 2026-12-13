"""Notification, Settings › reminders, mascot poses and motion, illustration prompt boards, decisions."""
from core import *
import prompts as P

WALL = A('assets/p/beethoven-symphony-9.jpg')
ICON = A('assets/i/appicon.png')

NT = dict(
    tr=dict(date='17 Aralık Perşembe', now='şimdi', v=[('STANDART', 'Bugünkü quiz hazır', 'Beethoven 5 soruyla seni bekliyor. Yaklaşık 1 dakika.'),
                                                       ('ÖZEL GÜN', 'Bugün Beethoven’ın günü', 'Günün quiz’i de onun: 5 soru seni bekliyor.'),
                                                       ('SERİ SÜRERKEN', 'Bugünkü quiz hazır', 'Beethoven 5 yeni soruyla seni bekliyor; 6 günlük serin de sürüyor.')],
            note='Yerel bildirim, günün eserinden ayrı saatte (varsayılan 12:30). Küçük görsel: S1 pozunun baş kırpımı, madalyon renginde zeminde. Hitap “sen”. Suçlayıcı dil yok; seri yalnız olumlu anılır, “kaybedeceksin” denmez.',
            xnote='Açık hâl: S1 pozu kâğıt madalyonda, kare kâğıt zemin üzerinde. Metin kapalı hâldekiyle aynı. Dokununca quiz giriş ekranı açılır.'),
    en=dict(date='Thursday 17 December', now='now', v=[('STANDARD', 'Today’s quiz is ready', 'Beethoven has 5 questions for you. About a minute.'),
                                                       ('SPECIAL DAY', 'It’s Beethoven’s day', 'Today’s quiz is his too: 5 questions are waiting for you.'),
                                                       ('DURING A STREAK', 'Today’s quiz is ready', 'Beethoven has 5 new questions for you, and your 6-day streak is still going.')],
            note='Local notification at its own time (default 12:30). Small image: head crop of pose S1 on the medallion ground. No blaming language.',
            xnote='Expanded: pose S1 in the paper medallion, on a square paper ground. Same copy. Tapping opens the quiz intro.'),
)


def notif(lang, expanded):
    L = NT[lang]

    def fn(_dark=True):
        bg = f'<img class="abs" src="{WALL}" alt="" style="top: 0; left: 0; width: 402px; height: 874px; object-fit: cover; filter: brightness({".28) blur(14px" if expanded else ".5"}); transform: scale(1.1)">'
        att = mh(False, "s38", "S1").replace('class="mhd s38"', 'class="mhd s38" style="border-radius: 7px"')
        if expanded:
            _, ti, bo = L['v'][0]
            body = (bg + '<div class="abs" style="top: 118px; left: 16px; right: 16px; border-radius: 26px; overflow: hidden; background: rgba(58,54,50,.78); color: #fff">'
                    f'<div class="rowf" style="gap: 8px; padding: 12px 14px"><img src="{ICON}" alt="" style="width: 22px; height: 22px; border-radius: 5px; display: block">'
                    f'<span style="font: 500 13px/1 var(--sans); letter-spacing: .04em; color: rgba(255,255,255,.75); flex: 1">DAILYCLASSICAL</span><span style="font: 400 13px/1 var(--sans); color: rgba(255,255,255,.6)">{L["now"]}</span></div>'
                    f'<div style="width: 370px; height: 370px; background: #F4EDDF; position: relative; overflow: hidden">{mas("S1", False, 322, style="position: absolute; left: 24px; top: 24px")}</div>'
                    f'<div style="padding: 14px 16px 18px"><p style="font: 600 17px/1.3 var(--sans)">{ti}</p><p style="font: 400 16px/1.38 var(--sans); color: rgba(255,255,255,.92); margin-top: 3px">{bo}</p></div></div>'
                    f'<p class="abs" style="top: 640px; left: 28px; right: 28px; font: 400 13px/1.45 var(--sans); color: rgba(255,255,255,.72)">{L["xnote"]}</p>')
        else:
            ns = ''.join(f'<p class="varlabel"{" style=&quot;margin-top: 7px&quot;" if i else ""}>{lab}</p><div class="note"><img class="icn" src="{ICON}" alt="DailyClassical"><div style="flex: 1; min-width: 0"><p class="ti">{ti}</p><p class="bo">{bo}</p></div>{att}</div>'
                         for i, (lab, ti, bo) in enumerate(L['v'])).replace('&quot;', '"')
            body = (bg.replace('transform: scale(1.1)', '') + f'<div class="abs col" style="top: 70px; left: 0; right: 0; gap: 6px"><p class="ls-date">{L["date"]}</p><p class="ls-time" style="font-size: 76px">12:30</p></div>'
                    f'<div class="abs col" style="top: 222px; left: 12px; right: 12px; gap: 7px">{ns}</div>'
                    f'<p class="abs" style="top: 600px; left: 28px; right: 28px; font: 400 13px/1.45 var(--sans); color: rgba(255,255,255,.72)">{L["note"]}</p>')
        return f'<div class="dc phone" style="background: #14110f">{body}</div>'
    return fn


def settings(lang='tr'):
    T = dict(tr=('Hatırlatmalar', 'Günün eseri', 'Günlük hatırlatma', 'Saat', 'Günün quiz’i', 'Quiz hatırlatması',
                 'Quiz bildirimi günün eserinden ayrı bir saatte gelir. Dilediğiniz zaman kapatabilirsiniz; seriniz bildirime bağlı değildir.', 'Geri'),
             de=('Erinnerungen', 'Werk des Tages', 'Tägliche Erinnerung', 'Uhrzeit', 'Tagesquiz', 'Quiz-Erinnerung',
                 'Die Quiz-Mitteilung kommt zu einer eigenen Uhrzeit, getrennt vom Werk des Tages. Sie können sie jederzeit ausschalten; Ihre Serie hängt nicht davon ab.', 'Zurück'))[lang]

    def fn(dark):
        wheel = ('<div class="wheel"><span><em>11</em><b>12</b><em>13</em></span><span><em>25</em><b>30</b><em>35</em></span></div>')
        body = (f'<button class="navback glass" aria-label="{T[7]}">{ic("back", "s20")}</button>'
                f'<p class="abs" style="top: 70px; left: 0; right: 0; text-align: center; font: 600 17px/1.2 var(--sans)">{T[0]}</p>'
                '<div class="col" style="padding: 126px 16px 0">'
                f'<p class="t-label" style="padding: 0 16px 8px">{T[1]}</p>'
                f'<div class="glist"><div class="gr"><span>{T[2]}</span><span class="r"><span class="toggle" role="switch" aria-checked="true"></span></span></div>'
                f'<div class="gr"><span>{T[3]}</span><span class="r" style="font-size: 17px">08:00</span></div></div>'
                f'<p class="t-label" style="padding: 30px 16px 8px">{T[4]}</p>'
                f'<div class="glist"><div class="gr"><span>{T[5]}</span><span class="r"><span class="toggle" role="switch" aria-checked="true"></span></span></div>'
                f'<div class="gr"><span>{T[3]}</span><span class="r" style="font-size: 17px; color: var(--accent)">12:30</span></div>'
                f'<div class="hair">{wheel}</div></div>'
                f'<p class="t-meta" style="padding: 10px 16px 0">{T[6]}</p>'
                '</div>')
        return phone(body, dark)
    return fn


MOTION = {
    'M1': 'Döngü. Nefes: scaleY 1 → 1,012 ve translateY 0 → −1,5 pt, 3,2 sn, ease-in-out, çapa alt orta. 6–8 sn’de bir rotate 0 → −1,5° → 0 (600 ms).',
    'M2': 'Döngü. Yavaş salınım: rotate −2° ↔ +2°, 2,4 sn; translateY ±2 pt.',
    'M3': 'Tek sefer. 120 ms çapraz geçiş; translateY 0 → −10 → 0 (yay: response 0,35, damping 0,6); rotate 0 → 3° → 0. 900 ms sonra Bekliyor’a döner.',
    'M4': 'Tek sefer. 120 ms çapraz geçiş; translateY 0 → +6 pt ve rotate 0 → −3° (500 ms, ease-out); ardından iki küçük baş sallama ±1,5° (300 ms). 1,2 sn sonra Bekliyor.',
    'M5': 'Tek sefer. scale 0,92 → 1,06 → 1 (yay); sonra üç salınım rotate ±4° (her biri 260 ms). Sonuç ekranında bu pozda kalır.',
    'M6': 'Döngü. Çok yavaş nefes: scaleY 1 → 1,02, 4,5 sn; translateY 0 → 2 pt.',
    'S1': 'Hareketsiz. Bildirim eki: açık hâlde 370 × 370 kâğıt zeminde madalyon.',
    'S2': 'Hareketsiz. Paylaşım kartı (1080 px); puan, elindeki boş kartın üstüne uygulamada yazılır.',
    'S3': 'Hareketsiz. Premium kilidi sayfası ve boş durumlar için yedek.',
}
WHERE = {'M1': 'Keşfet kartı, giriş ekranı', 'M2': 'Soru ekranı (56 pt)', 'M3': 'Cevap anı · doğru (72 pt), sonuç 3–4/5', 'M4': 'Cevap anı · yanlış (72 pt), sonuç 0–2/5', 'M5': 'Sonuç 5/5',
         'M6': '“Yarın yine gel” ekranı', 'S1': 'Bildirim', 'S2': 'Paylaşım kartı', 'S3': 'Premium kilidi, boş durum'}


FILES = {'M1': 'mascot/M1-4.png', 'M2': 'mascot/M2-1.png', 'M3': 'mascot/M3-1.png', 'M4': 'mascot/M4.png', 'M5': 'mascot/M5.png', 'M6': 'mascot/M6.png',
         'S1': 'mascot/S1.png', 'S2': 'mascot/S2.png', 'S3': 'mascot/S3.png'}


def mascot_board(dark):
    cells = ''
    for i, m in enumerate(P.MASCOT):
        k = m[0]
        inner = mas(k, dark, 196)
        im = (f'<div style="height: 216px; border-radius: 16px; background: var(--surface); box-shadow: 0 0 0 .5px var(--rule); display: flex; align-items: center; justify-content: center; overflow: hidden">{inner}</div>'
              f'<p class="t-cap" style="margin-top: 6px">{FILES[k]}</p>')
        cells += (f'<div>{im}<p class="t-label acc" style="margin-top: 8px">{m[0]}</p><p style="font: 500 18px/1.3 var(--serif); margin-top: 2px">{m[2]}</p>'
                  f'<p class="t-meta" style="margin-top: 4px">{WHERE[m[0]]}</p><p class="t-sec" style="margin-top: 8px; font-size: 14px">{MOTION[m[0]]}</p></div>')
    notes_ = [('Üretim', 'Dokuz poz Higgsfield’da (Nano Banana 3) tek kare olarak üretildi ve onaylandı (istemler: ILLUSTRATION-PROMPTS.md › 3). Kare kare sprite yok. Bu panoda ve bütün ekranlarda onaylı görseller duruyor.'),
              ('Dosya', 'Kaynak: assets/higgsfield/mascot (2K PNG, 4:5, beyaz zemin; S1 kare). Panolardaki web kopyaları: assets/ill/hf, 900 px yükseklik. Çapa alt orta.'),
              ('Geçiş', 'Pozlar arası 120 ms çapraz geçiş. Hareket yalnız transform (scale, translate, rotate); SwiftUI’de tek görünüm üzerinde, çapa .bottom.'),
              ('Reduce Motion', 'Bütün transform’lar kapanır; yalnız çapraz geçiş kalır. Anahtar kare = pozun kendisi (ayrı kare gerekmez).'),
              ('Zemin', 'Açık ve karanlık temada aynı kâğıt madalyon: daire #E6DCC8, 1,5 px kenar #6B5443 %40, görsel içinde multiply. Beyaz üstüne beyaz kalmaz. Mürekkep çizgileri koyu kalır, asla ters çevrilmez.'),
              ('Küçük boyutlar', '72 ve 56 pt dairelerde pozun baş kırpımı; 38 pt bildirim ekinde S1’in baş kırpımı. VoiceOver: maskot dekoratif, durum metinle okunur.')]
    nt = ''.join(f'<p style="padding: 11px 0; border-top: 1px solid var(--rule)"><b style="color: var(--ink)">{a}:</b> {b}</p>' for a, b in notes_)
    return (f'<div class="dc{" dark" if dark else ""}" style="width: 1660px; height: 1130px; padding: 52px 64px">'
            '<h1 class="t-large">Maskot: 6 poz, 3 statik poz ve hareket (onaylı görseller)</h1>'
            '<p class="t-sec" style="margin-top: 8px; font-size: 17px; max-width: 1000px">Her hâl tek kare; canlılık uygulamada basit dönüşümlerle verilir. Kare sayısı ve fps tablosu (brief § 4) bu kararla geçersiz kaldı.</p>'
            f'<div style="display: flex; gap: 56px; margin-top: 30px; align-items: flex-start"><div style="flex: 1; display: grid; grid-template-columns: repeat(5, minmax(0, 1fr)); gap: 30px 24px">{cells}</div>'
            f'<div style="width: 360px; flex: none; font: 400 15px/1.5 var(--sans); color: var(--ink2)">{nt}</div></div></div>')


def guide_board(dark=False):
    sw = ''.join(f'<div><div class="swatch" style="background: {h}"></div><p style="font: 600 13px/1.3 var(--sans); margin-top: 8px">{n}</p><p class="t-cap">{h}</p><p class="t-cap" style="color: var(--ink2)">{u}</p></div>' for n, _, h, u in P.PALETTE)
    rules = [('Çizgi', 'Sıcak siyah divit çizgisi; iki ucu incelir, hafif düzensiz. Dış kontur dolgun, iç ayrıntı kıl inceliğinde.'),
             ('Yıkama', 'Saydam, bir ya da iki kat, çizgiden hafif kaçık, kenarda temiz birikme, bol boş kâğıt. Gri ve çamurlu yıkama yok: Tur 1’deki ceket hatası istemde açıkça yasak.'),
             ('Koyular', 'Umber + mürekkep, tek düz kat. Siyah dolgu yok. Gece sahnelerinde ışık hâlesi boş kâğıt olarak bırakılır.'),
             ('Kırmızı', 'Her görselde tek bir yerde; hangi nesne olduğu sahne isteminde yazılı.'),
             ('Kadraj', 'Dikey 9:16. Üst %30 sakin: başlık uygulamada oraya yazılır, görsele yazı gömülmez. Yanlarda %10 pay (telefon 9:19,5 kırpar). Alt yarıdaki orta kare küçük kart kırpımıdır.'),
             ('Başlık rengi', 'Üst bölge koyuysa kâğıt rengi, açıksa mürekkep rengi. Her görselin künyesinde titleTone alanı.'),
             ('Tek sürüm', 'Karanlık mod varyantı yok; tablo gibi tek sürüm. Maskot Serüven’de görünmez.'),
             ('Yüz sadakati', 'Her sahneye o yılın kamu malı portresi referans verilir (1802–04: Horneman, Mähler; 1820’ler: Stieler, Waldmüller).')]
    rl = ''.join(f'<p style="padding: 10px 0; border-top: 1px solid var(--rule)"><b style="color: var(--ink)">{a}:</b> {b}</p>' for a, b in rules)
    frame = ('<div style="position: relative; width: 225px; height: 400px; border-radius: 12px; background: #F4EDDF; box-shadow: 0 0 0 .5px var(--rule); overflow: hidden; flex: none">'
             '<div style="position: absolute; left: 0; right: 0; top: 0; height: 30%; background: rgba(107,84,67,.16); display: flex; align-items: center; justify-content: center; text-align: center; font: 600 11px/1.3 var(--sans); color: #5E5852; letter-spacing: .06em">ÜST %30<br>BAŞLIK ALANI: SAKİN</div>'
             '<div style="position: absolute; left: 10%; right: 10%; top: 0; bottom: 0; border-left: 1px dashed #8A837B; border-right: 1px dashed #8A837B"></div>'
             '<div style="position: absolute; left: 12%; width: 76%; bottom: 6%; aspect-ratio: 1; border: 1.25px solid #B4382A; border-radius: 8px; display: flex; align-items: center; justify-content: center; text-align: center; font: 600 11px/1.3 var(--sans); color: #B4382A; letter-spacing: .06em">ÖZNE<br>1:1 KIRPIM</div>'
             '<p style="position: absolute; left: 0; right: 0; top: 34%; text-align: center; font: 400 10px/1.3 var(--sans); color: #5E5852">kesikli: 9:19,5 telefon kırpımı</p></div>')
    refs = (f'<div style="display: flex; gap: 12px"><div style="width: 150px"><div style="height: 180px; border-radius: 12px; background: var(--surface); box-shadow: 0 0 0 .5px var(--rule); overflow: hidden; display: flex; align-items: center; justify-content: center">{mas("M1", False, 132)}</div><p class="t-cap" style="margin-top: 6px">Onaylanan M1: bütün pozların karakter referansı</p></div>'
            f'<div style="width: 101px"><div style="height: 180px; border-radius: 12px; overflow: hidden; box-shadow: 0 0 0 .5px var(--rule)"><img src="{SCENE["A"]}" alt="" style="width: 100%; height: 100%; object-fit: cover; display: block"></div><p class="t-cap" style="margin-top: 6px">Onaylanan sahne A</p></div></div>')
    return ('<div class="dc" style="width: 1660px; height: 1460px; padding: 52px 64px">'
            '<p class="t-label acc">Serüven illüstrasyon rehberi</p><h1 class="t-large" style="margin-top: 6px">Yön A, görsel model için istem dili</h1>'
            '<p class="t-sec" style="margin-top: 8px; font-size: 17px; max-width: 1040px">Kanca illüstrasyonları ve maskot pozları Higgsfield’da (Nano Banana 3) üretildi; onaylananlar ekranlara yerleşti. Aşağıdaki bloklar her isteme aynen eklenir; sahneye özgü kısım yandaki panolarda. Tam metin: design/quiz-seruven/ILLUSTRATION-PROMPTS.md.</p>'
            '<div style="display: flex; gap: 56px; margin-top: 28px; align-items: flex-start">'
            f'<div style="width: 620px; flex: none"><p class="t-label" style="margin-bottom: 12px">Palet: beş renk ve kâğıt</p><div style="display: grid; grid-template-columns: repeat(6, minmax(0, 1fr)); gap: 12px">{sw}</div>'
            f'<div style="margin-top: 26px; font: 400 15px/1.5 var(--sans); color: var(--ink2)">{rl}</div>'
            f'<p class="t-label" style="margin: 26px 0 12px">Kadraj şablonu ve referanslar</p><div style="display: flex; gap: 28px; align-items: flex-start">{frame}{refs}</div></div>'
            f'<div style="flex: 1; min-width: 0"><p class="t-label" style="margin-bottom: 10px">Stil bloğu (her sahne isteminin başı)</p><p class="mono">{P.STYLE}</p>'
            f'<p class="t-label" style="margin: 22px 0 10px">Kadraj bloğu (her sahne isteminin sonu)</p><p class="mono">{P.FRAME}</p>'
            f'<p class="t-label" style="margin: 22px 0 10px">Negatif istem</p><p class="mono">{P.NEG}</p>'
            '<p class="t-label" style="margin: 22px 0 10px">Üretim sırası</p>'
            '<p class="t-sec" style="font-size: 15px">1. Önce A sahnesi, dört deneme; en iyisi “stil çapası” olur ve sonraki bütün üretimlere stil referansı olarak eklenir. 2. B, C, D aynı çapayla üretilir ve dördü yan yana karşılaştırılır. 3. Onaydan sonra seri üretimde yalnız SCENE–RED bölümü yazılır.</p></div>'
            '</div></div>')


APPROVED = {'A': 'A-nano_banana_3-1', 'B': 'B-nano_banana_3-1', 'C': 'C2-nano_banana_3-1', 'D': 'D-nano_banana_3-1'}


def scenes_board(dark=False):
    cols = ''
    for s in P.SCENES:
        refs = ''.join(f'<li style="margin-top: 4px">{r}</li>' for r in s['refs'])
        cols += (f'<div style="min-width: 0"><div style="display: flex; gap: 14px; align-items: flex-start"><div style="flex: 1; min-width: 0"><h2 class="t-20">{s["title"]}</h2>'
                 f'<p class="t-meta" style="margin-top: 6px">9:16 · {s["file"]}.png</p><p class="t-meta" style="margin-top: 2px">{s["tone"]}</p><p class="t-meta" style="margin-top: 2px">Kırmızı: {s["red"]}</p><p class="t-meta" style="margin-top: 2px; overflow-wrap: anywhere">Onaylanan: pilot/{APPROVED[s["id"]]}.png</p></div>'
                 f'<div style="flex: none; width: 81px"><img src="{SCENE[s["id"]]}" alt="" style="width: 81px; height: 144px; object-fit: cover; border-radius: 8px; display: block; box-shadow: 0 0 0 .5px var(--rule)"></div></div>'
                 f'<p class="mono" style="margin-top: 12px">{s["prompt"]}</p>'
                 f'<p class="t-label" style="margin: 16px 0 6px">Referans görseller</p><ul style="margin: 0; padding-left: 18px; font: 400 13px/1.45 var(--sans); color: var(--ink2); overflow-wrap: anywhere">{refs}</ul></div>')
    return ('<div class="dc" style="width: 1660px; height: 1610px; padding: 52px 64px">'
            '<p class="t-label acc">İstemler · pilot sahneler</p><h1 class="t-large" style="margin-top: 6px">Üç Beethoven anı ve “Kader kapıyı çalıyor”</h1>'
            '<p class="t-sec" style="margin-top: 8px; font-size: 17px; max-width: 1040px">Tam istem = stil bloğu + aşağıdaki sahne metni + kadraj bloğu. Negatif istem hepsinde aynı. Sahne tarifleri içerik pilotundan (A1, B1, C1, D1). Onaylanan görsellerde A, B ve C’nin üst bölgesi açık kâğıt kaldı; başlık rengi uygulamada perdeyle çözülür (açık tema kâğıt, karanlık tema mürekkep).</p>'
            f'<div style="display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: 28px; margin-top: 28px">{cols}</div></div>')


def mascot_prompt_board(dark=False):
    cells = ''.join(f'<div style="min-width: 0"><p class="t-label acc">{m[0]} · {m[2]}</p><p class="t-cap" style="margin-top: 2px">{m[1]}.png</p><p class="mono" style="margin-top: 8px">POSE: {m[3]}</p></div>' for m in P.MASCOT)
    return ('<div class="dc" style="width: 1660px; height: 1090px; padding: 52px 64px">'
            '<p class="t-label acc">İstemler · maskot</p><h1 class="t-large" style="margin-top: 6px">Karakter bloğu ve dokuz poz</h1>'
            '<p class="t-sec" style="margin-top: 8px; font-size: 17px; max-width: 1040px">Tam istem = stil bloğu + karakter bloğu + POSE. Referans: Tur 1 maskotu ve Stieler 1820; M1 onaylanınca M1 bütün pozlara karakter referansı olur.</p>'
            f'<p class="mono" style="margin-top: 24px">{P.MASCOT_BASE}</p>'
            f'<div style="display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 22px 28px; margin-top: 24px">{cells}</div>'
            f'<p class="t-label" style="margin: 24px 0 8px">Negatif istem (maskot)</p><p class="mono">{P.MASCOT_NEG}</p></div>')


def decisions(dark=False):
    def col(title, items):
        return f'<p class="t-label acc" style="padding: 0 0 10px">{title}</p>' + ''.join(f'<p style="padding: 11px 0; border-top: 1px solid var(--rule)"><b style="color: var(--ink)">{a}</b> {b}</p>' for a, b in items)
    left = col('Tur 2’de verilen kararlar', [
        ('Stil ve yerleşim:', 'Yön A, K1. Maskot yalnız quiz’de. Serüven görselleri tek sürüm.'),
        ('Serüven kartı nereye açılır:', 'Serüven ana sayfasına; öne çıkan an en üstte. Bütün içerik aynı anda yayında olduğu için kart “bu haftanın anı” değil, “öne çıkan an” gösterir: kullanıcının okumadığı ilk ücretsiz an, hepsi okunduysa sıradaki an. Günde bir değişir, takvime ve doğum günlerine bağlı değildir.'),
        ('Büyük kitaplık (~145 madde):', 'Ana sayfa = öne çıkan an, “Efsane mi, gerçek mi?” şeridi, başlanan bestecinin şeridi, sonra besteci satırları ve “Bütün besteciler”. Her bestecinin kendi kronolojik sayfası var.'),
        ('Kilit:', 'Kilitli anın kanca kartı herkese açık; ikinci karta geçerken alttan düz bir sayfa çıkar. Kartlar karartılmaz, yalnız küçük kilit ikonu.'),
        ('Cevap anı:', 'Kırmızı yok. Doğru: vurgu rengi halka + onay ikonu + “Doğru”. Yanlış: nötr halka + çarpı + “Senin cevabın”; doğru cevap ayrıca işaretlenir. “Büyük olasılıkla efsane” sorusunda “yanlış” denmez, yalnız cevap satırı okunur.'),
        ('Portre sorusu:', 'En çok üç tahmin; her yanlışta portre biraz açılır, yanlış seçenek soluklaşır. Diğer formatlarda tek deneme.'),
        ('Sıralama:', 'Sürükleme tutamağı ve her satırda 44 pt yukarı/aşağı okları.'),
        ('Bildirim:', '“sen” hitabı. Üç metin varyantı; seri yalnız olumlu anılır.'),
        ('Ayarlar:', 'Ekran adı “Hatırlatmalar”; iki bölüm (Günün eseri, Günün quiz’i), her birinde anahtar ve saat satırı; saat satırına dokununca tekerlek açılır. Bugünkü ekranda tekerlek hep açık: bu bir değişiklik.'),
    ])
    mid = col('Yeni token’lar ve ölçüler', [
        ('Renk:', 'illüstrasyon kâğıdı #F4EDDF; illüstrasyon paleti mürekkep #2A2420, umber #6B5443, kum #D9BE96, ten #E8C7A6, kırmızı #B4382A (yalnız görsellerin içinde, arayüzde kullanılmaz).'),
        ('Keşfet kare kartı:', '171 × 171 pt görsel, köşe 16, aralık 12; ad Literata 17/1.25, alt satır SF 13. Durum rozeti 28 pt daire, sağ üst 8 pt.'),
        ('Quiz:', 'ilerleme 5 parça, 20 × 3 pt, aralık 6. Seçenek satırı en az 56 pt (cevap anında 50), köşe 16, SF 17. İki büyük seçenek 171 × 132, Literata 20. Soru metni Literata 24/1.25; cevap anında 20/1.25. Hüküm Literata 20. Puan Literata 52.'),
        ('Maskot boyutları:', 'madalyon çapı 264 pt (giriş), 150–170 pt (sonuç), 132 pt (Premium kilidi), 72 pt (cevap anı, daire), 56 pt (soru, daire), 38 pt (bildirim; S1 baş kırpımı).'),
        ('Serüven:', 'ilerleme parçası 2,5 pt, aralık 4, üstten 62. Kanca başlığı Literata 24/1.25; anlatı Literata 19/1.55; alıntı Literata 28/1.28. Şerit kartı 132 × 176, köşe 12; liste küçük resmi 66 × 88, köşe 8. Hüküm etiketi: 30 pt kapsül, 1,25 kontur, vurgu rengi.'),
        ('Yeni ikonlar (24 pt, 1,75 çizgi):', 'nota, dolu nota (ikinci dolu glif; puan işareti), yarım nota (portre 2./3. tahmin), sürükle, yukarı, aşağı, istatistik, metronom (Hızlı quiz), arşiv, dondurma, belge (gerçek), bulut (efsane).'),
        ('Mevcut token’lar:', 'diğer her şey: gutter 24, kart 16, gruplu liste 22, sayfa 38, düğme 52, cam yalnız kapat/geri düğmelerinde ve arama alanında.'),
    ])
    right = col('Tur 3’te kapanan kararlar (12 Aralık)', [
        ('Görseller:', 'bütün yer tutucular onaylı Higgsfield görselleriyle değişti: sahne A, B, C (düzeltilmiş C2) ve D; dokuz maskot pozu.'),
        ('Maskot zemini:', 'açık ve karanlık temada aynı kâğıt madalyon (#E6DCC8, 1,5 px kenar #6B5443 %40), içinde multiply. Çizgiler ters çevrilmez. (Rev. 4: açık temadaki düz multiply kaldırıldı.)'),
        ('Başlık perdesi:', 'sahne üstüne başlık gelen kartlarda üstte perde: açık temada kâğıt, karanlıkta mürekkep (WCAG AA).'),
        ('Hitap:', 'quiz ekranları ve quiz bildirimi “sen” (“Bugünkü quiz hazır”, “Doğru bildin”, “Yarın yine gel”). Serüven ve uygulamanın geri kalanı “siz”.'),
        ('Portre puanı:', 'ikinci ya da üçüncü tahminde bulmak doğru sayılır. Paylaşım dizisinde dolu nota = ilk tahminde doğru, yarım nota = portre 2. ya da 3. tahminde bulundu, soluk boş nota = kaçtı.'),
        ('Almanca ad:', '“Lebenswege”. EN “The Composer’s Journey”, TR “Bestecinin Serüveni”.'),
        ('Prömiyer dili:', 'Umlauf yönetti; Beethoven yanında durup tempo tuttu. “Beethoven yönetti” denmez.'),
    ]) + '<div style="height: 22px"></div>' + col('Brief’ten sapmalar', [
        ('Sprite yok:', 'maskot ve Serüven görselleri görsel modelle üretildi. Kare kare SVG/PNG teslimi ve assets/sprites/ klasörü yapılmadı; yerine poz + hareket tablosu ve istem dosyası var.'),
        ('Arşiv görselleri:', 'Vasiyet sayfası ve 5. Senfoni baskısı için resim yuvası bıraktım; dosya indirmedim.'),
        ('Seri uyarısı:', '“kaybetmek üzere” yerine nötr satır: “Seri 6 gün · bugünkü quiz hazır”.'),
    ]) + '<div style="height: 22px"></div>' + col('Açık sorular', [
        ('1.', 'Dondurma hakkı kuralı: önerim yedi günlük seriden sonra bir hak, en çok bir tane birikir.'),
        ('2.', 'Quiz numarası (#42) neye göre: quiz’in yayına girdiği günden mi, uygulamanın ilk gününden mi?'),
        ('3.', 'İstatistik ekranındaki sayılar örnek; “yenisi 4 gün sonra” satırı kurala göre hesaplanacak.'),
    ])
    return ('<div class="dc" style="width: 1660px; height: 1320px; padding: 56px 64px">'
            '<h1 class="t-large">Tur 2 ve Tur 3: kararlar, token’lar, sapmalar, açık sorular</h1>'
            '<p class="t-sec" style="margin-top: 8px; font-size: 17px; max-width: 1100px">12 Aralık 2026. Ekranlar Yön A ve K1 ile; Tur 3’te onaylı görseller yerleşti ve son kararlar işlendi.</p>'
            f'<div style="display: grid; grid-template-columns: repeat(3, minmax(0, 1fr)); gap: 0 48px; margin-top: 26px; font: 400 15px/1.5 var(--sans); color: var(--ink2)"><div>{left}</div><div>{mid}</div><div>{right}</div></div></div>')
