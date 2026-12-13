"""Bestecinin Serüveni: story viewer, home, composer list, composer sheet section, piece bridge, locked state.
Copy: content/drafts/quiz-seruven-pilot/seruven-beethoven.md."""
from core import *
from s_quiz import badge


def vchrome(n, total, on_dark=False, close='Kapat'):
    seg = ''.join(f'<i class="{"on" if i < n else ""}"></i>' for i in range(total))
    return (f'<div class="vseg" role="img" aria-label="Kart {n} / {total}">{seg}</div>'
            f'<button class="vclose glass" aria-label="{close}">{ic("close", "s20")}</button>')


HK = dict(
    tr=('Heiligenstadt, Viyana yakınları · 6 Ekim 1802', '31 yaşındaki Beethoven, kardeşlerine hiç göndermeyeceği bir mektup yazıyor.', 'Kapat'),
    en=('Heiligenstadt, near Vienna · 6 October 1802', 'Beethoven, aged 31, writes his brothers a letter he will never send.', 'Close'),
    de=('Heiligenstadt bei Wien · 6. Oktober 1802', 'Beethoven, 31 Jahre alt, schreibt seinen Brüdern einen Brief, den er nie abschicken wird.', 'Schließen'),
)


HKALT = dict(tr='Mum ışığında masada mektup yazan Beethoven', en='Beethoven writing a letter at a table by candlelight', de='Beethoven schreibt bei Kerzenlicht an einem Tisch einen Brief')


def v_hook(lang='tr'):
    place, line, close = HK[lang]

    def fn(dark):
        # the illustration is one version, like a painting; the title scrim and the chrome follow the theme (paper / ink)
        body = (f'<img src="{SCENE["A"]}" alt="{HKALT[lang]}" style="position: absolute; inset: 0; width: 100%; height: 100%; object-fit: cover; object-position: 50% 100%; display: block">'
                '<div class="vscrim"></div>'
                + vchrome(1, 9, close=close) +
                f'<div style="position: absolute; left: 24px; right: 64px; top: 84px"><p class="t-label">{place}</p>'
                f'<h1 style="font: 500 24px/1.25 var(--serif); margin-top: 8px">{line}</h1></div>')
        return phone(body, dark, 'background: #F4EDDF')
    return fn


def v_narr(dark):
    body = (vchrome(2, 9) + '<div class="vbody">'
            f'<img src="{A("assets/c/beethoven.jpg")}" alt="Beethoven portresi, elinde nota kâğıdı" style="width: 100%; height: 372px; object-fit: cover; object-position: 50% 12%; border-radius: 16px; display: block">'
            '<p class="capline" style="margin-top: 10px"><span>Joseph Karl Stieler, <span class="it">Beethoven, Missa solemnis’in el yazmasıyla</span>, 1820. Beethoven-Haus, Bonn.</span></p>'
            '<p class="t-nar" style="margin-top: 22px">On yıldır ilk kez bir konser sahnesine çıkıyordu. Tiyatronun müzik direktörü Michael Umlauf orkestrayı yönetti. Beethoven onun yanında durup her bölümün temposunu verdi, partisyonuna bakarak tempo tuttu.</p>'
            '</div>')
    return phone(body, dark)


def v_narr_scan(dark):
    body = (vchrome(3, 9) + '<div class="vbody">'
            '<div data-picture-slot style="width: 100%; height: 300px; border-radius: 16px; background: var(--fill); display: flex; align-items: center; justify-content: center; text-align: center; padding: 24px; font: 400 13px/1.45 var(--sans); color: var(--ink2)">Arşiv görseli: Vasiyet’in ilk sayfası, hitap satırı ve boşluk (Commons, kamu malı)</div>'
            '<p class="capline" style="margin-top: 10px"><span>Heiligenstadt Vasiyeti, ilk sayfa, 1802. Staats- und Universitätsbibliothek Hamburg.</span></p>'
            '<p class="t-nar" style="margin-top: 22px">Mektubu kardeşlerine yazdı: Carl’ın adı yerindeydi, Johann’ınkinin yerinde ise bir boşluk vardı. Neden soğuk ve içine kapanık göründüğünü anlamalarını istiyordu. İnsanlara “Daha yüksek sesle konuşun, bağırın, ben sağırım!” demeye bir türlü dili varmıyordu.</p>'
            '</div>')
    return phone(body, dark)


def v_quote(dark):
    body = (vchrome(5, 9) + '<div class="vbody" style="justify-content: center">'
            '<p class="t-quote">“Beni yalnızca o, sanat alıkoydu.”</p>'
            '<p class="t-meta14" style="margin-top: 18px">– Beethoven, Heiligenstadt, 6 Ekim 1802</p>'
            '<div class="hair" style="margin-top: 28px; padding-top: 16px"><p class="t-cap" style="letter-spacing: .08em; text-transform: uppercase">Özgün metin</p>'
            '<p lang="de" style="font: italic 400 16px/1.45 var(--serif); color: var(--ink2); margin-top: 4px">„nur sie die Kunst, sie hielt mich zurück“</p></div>'
            '</div>')
    return phone(body, dark)


def v_myth1(dark):
    body = (vchrome(1, 3) + '<div class="vbody">'
            '<p class="t-label acc">Efsane mi, gerçek mi?</p>'
            '<h1 class="t-24" style="margin-top: 10px">Beethoven 5. Senfoni’nin girişini göstererek “Kader kapıyı işte böyle çalar!” dedi.</h1>'
            f'<div class="scn" style="margin-top: 24px; flex: 1; border-radius: 16px; box-shadow: 0 0 0 .5px var(--rule)"><img src="{SCENE["D"]}" alt="Loş bir koridorda ahşap kapı; kapıda dört yumruk gölgesi" style="position: absolute; inset: 0; width: 100%; height: 100%; object-fit: cover; object-position: 50% 62%; display: block"></div>'
            '<p class="t-meta" style="margin-top: 14px; text-align: center">Devam etmek için dokunun</p>'
            '</div>')
    return phone(body, dark)


def v_myth2(dark):
    body = (vchrome(2, 3) + '<div class="vbody" style="justify-content: center">'
            f'<span class="stamp">{ic("myth", "s16")}Büyük olasılıkla efsane</span>'
            '<p class="t-nar" style="margin-top: 20px">Tek kaynak, Beethoven’ı ancak 1814’te, senfoniden yıllar sonra tanıyan ve bu sözü yazdığı biyografide aktaran Anton Schindler. 1977’de Peter Stadlen, Schindler’in Beethoven’ın konuşma defterlerine sahte notlar eklediğini gösterdi.</p>'
            '<div data-picture-slot style="margin-top: 24px; width: 100%; height: 150px; border-radius: 16px; background: var(--fill); display: flex; align-items: center; justify-content: center; text-align: center; padding: 20px; font: 400 13px/1.45 var(--sans); color: var(--ink2)">Belge taraması: 5. Senfoni’nin ilk baskısından açılış ölçüleri (kamu malı tarama aranacak)</div>'
            '</div>')
    return phone(body, dark)


LS = dict(
    tr=('Şimdi dinle', 'Altı ay sonra, 5 Nisan 1803’te Viyana’da 3. Piyano Konçertosu’nun solisti olarak sahneye çıktı.', 'Ludwig van Beethoven', 'Do minör 3. Piyano Konçertosu',
        '1803 · Yaklaşık 36 dakika', 'Eseri aç', 'Martin von Molitor, <span class="it">Çekiç Değirmenli Manzara</span>, y. 1800.'),
    en=('Listen now', 'Six months later, on 5 April 1803, he walked on stage in Vienna as the soloist in his Third Piano Concerto.', 'Ludwig van Beethoven', 'Piano Concerto No. 3 in C minor',
        '1803 · About 36 minutes', 'Open piece', 'Martin von Molitor, <span class="it">Landscape with Hammer Mill</span>, c. 1800.'),
    de=('Jetzt hören', 'Ein halbes Jahr später, am 5. April 1803, trat er in Wien als Solist seines 3. Klavierkonzerts auf.', 'Ludwig van Beethoven', 'Klavierkonzert Nr. 3 c-Moll',
        '1803 · Etwa 36 Minuten', 'Werk öffnen', 'Martin von Molitor, <span class="it">Landschaft mit Hammerwerk</span>, um 1800.'),
)


def v_listen(lang='tr'):
    lab, text, comp, title, meta, btn, cap = LS[lang]

    def fn(dark):
        body = (vchrome(8, 9) + '<div class="vbody">'
                f'<p class="t-label acc">{lab}</p>'
                f'<p class="t-nar" style="margin-top: 10px">{text}</p>'
                f'<img src="{A("assets/p/beethoven-piano-concerto-3.jpg")}" alt="" style="margin-top: 24px; width: 100%; height: 266px; object-fit: cover; border-radius: 16px; display: block">'
                f'<p class="capline" style="margin-top: 10px"><span>{cap}</span></p>'
                f'<p class="t-link" style="margin-top: 20px; font-size: 15px">{comp}</p>'
                f'<h1 class="t-24" style="margin-top: 2px">{title}</h1>'
                f'<p class="t-meta14" style="margin-top: 4px">{meta}</p>'
                f'<button class="btn" style="margin-top: auto">{btn}</button>'
                '</div>')
        return phone(body, dark)
    return fn


def v_sources(dark):
    body = (vchrome(9, 9) + '<div class="vbody">'
            '<p class="t-label">Kaynaklar</p>'
            '<p class="t-sec" style="margin-top: 10px; font-size: 15px; line-height: 1.55">Beethoven’ın kardeşlerine mektubu, 6 ve 10 Ekim 1802 (Hamburg Devlet ve Üniversite Kütüphanesi); Beethoven, <span class="it">Briefwechsel</span>, haz. S. Brandenburg (1996), No. 106; <span class="it">Beethoven’s Letters</span>, çev. Lady Wallace (1866).</p>'
            '<p class="t-label" style="margin-top: 26px">Görseller</p>'
            '<p class="t-sec" style="margin-top: 10px; font-size: 15px; line-height: 1.55">Kanca illüstrasyonu: DailyClassical. Christian Horneman, Beethoven minyatürü, 1803. Heiligenstadt Vasiyeti, Staats- und Universitätsbibliothek Hamburg. Martin von Molitor, <span class="it">Çekiç Değirmenli Manzara</span>, y. 1800. Arşiv görselleri kamu malı, Wikimedia Commons aracılığıyla.</p>'
            '<div class="hair" style="margin-top: auto; padding-top: 18px"><p class="t-label">Sıradaki an</p>'
            f'<a href="#" class="rowf" style="gap: 14px; margin-top: 10px"><span class="scn" style="flex: none; width: 60px; height: 80px; border-radius: 8px; box-shadow: 0 0 0 .5px var(--rule)">{scene("B", 60, 80, 1.25, .45, .63)}</span>'
            '<span style="flex: 1"><span style="display: block; font: 500 18px/1.3 var(--serif)">Eroica ve Napolyon</span>'
            f'<span class="t-meta" style="display: flex; align-items: center; gap: 5px; margin-top: 3px">{ic("lock", "s14", "Premium")}Viyana, 1804 · 9 kart</span></span>'
            '<span class="ic chev i-chev" aria-hidden="true"></span></a></div>'
            '</div>')
    return phone(body, dark)


def v_locked(dark):
    hook = (f'<img src="{SCENE["B"]}" alt="Beethoven masadaki açık partisyonun başında, elinde buruşturulmuş bir kâğıt" style="position: absolute; left: 0; top: -60px; width: 402px; display: block">'
            '<div class="vscrim" style="height: 340px"></div>'
            + vchrome(1, 9) +
            '<div style="position: absolute; left: 24px; right: 64px; top: 84px"><p class="t-label">Viyana · Mayıs 1804</p>'
            '<h1 style="font: 500 24px/1.25 var(--serif); margin-top: 8px">Yeni bir senfoni bitti. Başlık sayfasında bir ad var: “Bonaparte”.</h1></div>')
    sheet = ('<div class="sheet" style="height: 356px; box-shadow: 0 -8px 30px rgba(0,0,0,.18)"><div class="gut col" style="padding-top: 30px">'
             f'<span style="display: flex; color: var(--ink2)">{ic("lock")}</span>'
             '<h1 class="t-24" style="margin-top: 10px">Bu anın devamı Premium’da</h1>'
             '<p class="t-sec" style="margin-top: 8px; font-size: 16px">Her bestecinin ilk anı ve bütün “Efsane mi, gerçek mi?” kartları ücretsiz. Diğer anları Premium ile okuyabilirsiniz.</p>'
             '<button class="btn" style="margin-top: 22px">Premium’u gör</button>'
             '<a class="t-link" href="#" style="margin-top: 16px; text-align: center; font-size: 15px">Ücretsiz anlara dön</a>'
             '</div></div>')
    return phone(hook + sheet, dark, 'background: #F4EDDF')


# moment card for strips: (year, title, meta, state) state: 'read' | 'free' | 'lock' | 'new'; img: scene key 'A'–'D' | placeholder text
SCFOCUS = {'A': (1.12, .5, .61), 'B': (1.12, .47, .63), 'C': (1.12, .5, .64), 'D': (1.12, .5, .56)}


def mom(year, title, state, img=None, cards=9):
    if img in SCFOCUS:
        im = f'<span class="im scn">{scene(img, 132, 176, *SCFOCUS[img])}{badge("check") if state == "read" else ""}</span>'
    else:
        im = f'<span class="im ph">{img or "Planlanan an"}</span>'
    meta = {'read': 'Okundu', 'free': f'{cards} kart · Ücretsiz', 'new': f'{cards} kart'}.get(state)
    m = f'<span class="m">{ic("lock", "s14", "Premium")}{cards} kart</span>' if state == 'lock' else f'<span class="m">{meta}</span>'
    return f'<a class="mom" href="#">{im}<span class="y">{year}</span><span class="n">{title}</span>{m}</a>'


BEETHOVEN = [('1802', 'Heiligenstadt Vasiyeti', 'read', 'A'), ('1804', 'Eroica ve Napolyon', 'lock', 'B'), ('1824', '9. Senfoni’nin prömiyeri', 'lock', 'C'),
             ('1812', '“Ölümsüz Sevgili” mektubu', 'lock', 'Planlanan an')]


# Revision 4 (owner's in-page edit): composer rows expand and collapse. The open row shows chevron-up, the others chevron-down;
# the composer's "all moments" link sits below its strip, not in the row.
def home(lang='tr'):
    def fn(dark):
        T = dict(tr=dict(title='Bestecinin Serüveni', intro='Bestecilerin hayatından anlar: mektuplar, prömiyerler, kırılma noktaları. Her an birkaç dakikalık bir okuma.',
                         feat='Öne çıkan an', ft='Heiligenstadt Vasiyeti', fm='Ludwig van Beethoven · 1802 · 9 kart · Ücretsiz', myth='Efsane mi, gerçek mi?', all='Tümü', allof='Beethoven’ın tüm anları',
                         comp='Besteciler', cnt='{} an', read='{} okundu', back='Geri'),
                 en=dict(title='The Composer’s Journey', intro='Moments from composers’ lives: letters, premieres, turning points. Each one is a few minutes’ read.',
                         feat='Featured moment', ft='The Heiligenstadt Testament', fm='Ludwig van Beethoven · 1802 · 9 cards · Free', myth='Myth or fact?', all='See all', allof='All Beethoven moments',
                         comp='Composers', cnt='{} moments', read='{} read', back='Back'))[lang]
        tr = lang == 'tr'
        myths = [('Beethoven', '“Kader kapıyı çalıyor”' if tr else '“Fate knocks at the door”', 'free', 'D', 3),
                 ('Mozart', 'Salieri zehirledi mi?' if tr else 'Poisoned by Salieri?', 'free', 'Planlanan' if tr else 'Planned', 3),
                 ('Mahler', 'Dokuzuncu senfoni laneti' if tr else 'The curse of the Ninth', 'free', 'Planlanan' if tr else 'Planned', 3),
                 ('Händel', 'Kral ayağa kalktı mı?' if tr else 'Did the king stand?', 'free', 'Planlanan' if tr else 'Planned', 3)]
        mythrow = ''.join(mom(a, b, c, d, e).replace(' · Ücretsiz', ' · Ücretsiz' if tr else ' · Free').replace(' kart', ' kart' if tr else ' cards') for a, b, c, d, e in myths)
        bee = ''.join(mom(*m) for m in BEETHOVEN)
        if not tr:
            bee = (bee.replace('Heiligenstadt Vasiyeti', 'The Heiligenstadt Testament').replace('Eroica ve Napolyon', 'The Eroica and Napoleon').replace('9. Senfoni’nin prömiyeri', 'The Ninth Symphony premiere')
                   .replace('“Ölümsüz Sevgili” mektubu', 'The “Immortal Beloved” letter').replace('Okundu', 'Read').replace(' kart', ' cards').replace('Planlanan an', 'Planned'))
        comps = [('mozart', 'Wolfgang Amadeus Mozart', 7, 0), ('bach', 'Johann Sebastian Bach', 7, 0), ('tchaikovsky', 'Pyotr İlyiç Çaykovski' if tr else 'Pyotr Ilyich Tchaikovsky', 7, 0),
                 ('brahms', 'Johannes Brahms', 7, 0), ('schubert', 'Franz Schubert', 7, 0), ('haydn', 'Joseph Haydn', 7, 0), ('mahler', 'Gustav Mahler', 7, 0)]
        crows = ''.join(f'<a class="crow" href="#"><img src="{A("assets/c/" + c + ".jpg")}" alt="" style="object-position: 50% 20%"><span class="tx"><span style="display: block; font: 500 18px/1.3 var(--serif)">{n}</span>'
                        f'<span class="t-meta" style="display: block; margin-top: 2px">{T["cnt"].format(k)}</span></span><span class="ic chev i-chev" style="transform: rotate(90deg)" aria-hidden="true"></span></a>' for c, n, k, r in comps)
        body = (f'<button class="navback glass" aria-label="{T["back"]}">{ic("back", "s20")}</button>'
                '<div class="gut col" style="padding-top: 118px">'
                f'<h1 class="t-large">{T["title"]}</h1>'
                f'<p class="t-sec" style="margin-top: 10px">{T["intro"]}</p>'
                f'<a href="#" style="display: block; margin-top: 22px"><span class="scn" style="height: 236px; border-radius: 16px; box-shadow: 0 0 0 .5px var(--rule)">{scene("A", 354, 236, 1.0, .5, .59)}</span>'
                f'<span class="t-label acc" style="display: block; margin-top: 12px">{T["feat"]}</span>'
                f'<span style="display: block; font: 500 24px/1.25 var(--serif); margin-top: 4px">{T["ft"]}</span>'
                f'<span class="t-meta" style="display: block; margin-top: 4px">{T["fm"]}</span></a>'
                f'<div class="sechead" style="padding-top: 34px"><h2 class="t-20">{T["myth"]}</h2><a class="t-link" href="#" style="font-size: 15px">{T["all"]} ›</a></div>'
                f'<div class="strip">{mythrow}</div>'
                f'<div class="sechead" style="padding-top: 34px"><h2 class="t-20">{T["comp"]}</h2></div>'
                f'<a class="crow" href="#" aria-expanded="true" style="border-top: 0; padding-top: 0"><img src="{A("assets/c/beethoven.jpg")}" alt="" style="object-position: 50% 20%"><span class="tx"><span style="display: block; font: 500 18px/1.3 var(--serif)">Ludwig van Beethoven</span>'
                f'<span class="t-meta" style="display: block; margin-top: 2px">{T["cnt"].format(7)} · {T["read"].format(1)}</span></span><span class="ic chev i-chev" style="transform: rotate(-90deg)" aria-hidden="true"></span></a>'
                f'<div class="strip" style="margin-top: 4px; padding-bottom: 6px">{bee}</div>'
                f'<a class="t-link" href="#" style="display: block; padding: 8px 0 16px; font-size: 15px">{T["allof"]} ›</a>'
                f'{crows}'
                f'<a class="crow" href="#"><span class="tx t-link" style="font-size: 15px; padding: 6px 0">{"Bütün besteciler (30) ›" if tr else "All composers (30) ›"}</span></a>'
                '</div>')
        return f'<div class="dc{" dark" if dark else ""}" style="width: 402px; height: 1960px">{body}</div>'
    return fn


def composer_list(dark):
    items = [('1802', 'Heiligenstadt Vasiyeti', 'Heiligenstadt · 9 kart', 'read', 'A'), ('1804', 'Eroica ve Napolyon', 'Viyana · 9 kart', 'lock', 'B'),
             ('1812', '“Ölümsüz Sevgili” mektubu', 'Teplitz · planlanan an', 'lock', None), ('1824', '9. Senfoni’nin prömiyeri', 'Viyana · 9 kart', 'lock', 'C')]
    rows_ = ''
    for y, t, m, st, img in items:
        im = (f'<span class="scn" style="flex: none; width: 66px; height: 88px; border-radius: 8px; box-shadow: 0 0 0 .5px var(--rule)">{scene(img, 66, 88, *SCFOCUS[img])}</span>'
              if img else '<span class="ph" style="flex: none; width: 66px; height: 88px; border-radius: 8px; font-size: 9px">Planlanan an</span>')
        state = (f'<span style="color: var(--accent); display: flex">{ic("check", "s18", "Okundu")}</span>' if st == 'read' else f'<span style="color: var(--ink3); display: flex">{ic("lock", "s18", "Premium")}</span>')
        rows_ += (f'<a class="row" href="#" style="align-items: center">{im}<span class="tx"><span class="t-time">{y}</span><span class="t-row">{t}</span><span class="t-meta">{m}</span></span>{state}</a>')
    body = (f'<button class="navback glass" aria-label="Geri">{ic("back", "s20")}</button>'
            '<div class="gut col" style="padding-top: 118px">'
            '<p class="t-label acc">Bestecinin Serüveni</p>'
            '<h1 class="t-title" style="margin-top: 6px">Ludwig van Beethoven</h1>'
            '<p class="t-meta14" style="margin-top: 6px">1770 – 1827 · 7 an · 1 okundu</p>'
            f'<div style="margin-top: 20px">{rows_}</div>'
            '<div class="sechead" style="padding-top: 30px"><h2 class="t-20">Efsane mi, gerçek mi?</h2></div>'
            f'<a class="row" href="#" style="align-items: center"><span class="scn" style="flex: none; width: 66px; height: 88px; border-radius: 8px; box-shadow: 0 0 0 .5px var(--rule)">{scene("D", 66, 88, *SCFOCUS["D"])}</span>'
            '<span class="tx"><span class="t-row">“Kader kapıyı işte böyle çalar!”</span><span class="t-meta">3 kart · Ücretsiz</span></span><span class="ic chev i-chev" aria-hidden="true"></span></a>'
            '</div>')
    return phone(body, dark)


def composer_sheet(dark):
    strip = ''.join(mom(*m) for m in BEETHOVEN[:3])
    body = (f'<img class="abs" src="{A("assets/p/beethoven-symphony-9.jpg")}" alt="" style="top: 0; left: 0; width: 402px; height: 520px; object-fit: cover">'
            '<div class="scrim"></div><div class="sheet" style="top: 54px"><div class="grab"></div>'
            f'<button class="closec" aria-label="Kapat">{ic("close", "s18")}</button>'
            '<div class="gut col" style="padding-top: 56px">'
            '<p class="t-read" style="color: var(--ink2)">… Ondan sonra gelen bestecilerin neredeyse hepsi, Brahms’tan Mahler’e, onun gölgesinde çalıştı.</p>'
            '<div class="sechead" style="padding-top: 30px"><p class="t-label">Bestecinin Serüveni</p><a class="t-link" href="#" style="font-size: 15px">7 an ›</a></div>'
            f'<div class="strip">{strip}</div>'
            '<p class="t-label" style="margin-top: 32px; margin-bottom: 10px">DailyClassical’da</p>'
            f'<a class="row" href="#"><img class="thumb" src="{A("assets/p/beethoven-symphony-9.jpg")}" alt=""><span class="tx"><span class="t-row">Re minör 9. Senfoni, “Koral”</span><span class="t-meta">1824 · Yaklaşık 67 dakika</span></span><span class="ic chev i-chev" aria-hidden="true"></span></a>'
            f'<a class="row" href="#"><img class="thumb" src="{A("assets/p/beethoven-symphony-3.jpg")}" alt=""><span class="tx"><span class="t-row">Mi bemol majör 3. Senfoni, “Eroica”</span><span class="t-meta">1804</span></span><span class="ic chev i-chev" aria-hidden="true"></span></a>'
            f'<a class="row" href="#"><img class="thumb" src="{A("assets/p/beethoven-symphony-5.jpg")}" alt=""><span class="tx"><span class="t-row">Do minör 5. Senfoni</span><span class="t-meta">1808</span></span><span class="ic chev i-chev" aria-hidden="true"></span></a>'
            '</div></div>')
    return phone(body, dark, 'background: #1b1917')


def piece_bridge(dark):
    body = (f'<button class="navback glass" aria-label="Geri">{ic("back", "s20")}</button>'
            '<div class="gut col" style="padding-top: 122px">'
            '<p class="t-label">Kaynaklar ve künye</p>'
            '<p class="t-sec" style="margin-top: 10px">Philipp Otto Runge, <span class="it">Sabah</span> (ilk versiyon), 1808. Hamburger Kunsthalle. Görsel: Wikimedia Commons, kamu malı.</p>'
            '<p class="t-label" style="margin-top: 36px">Bu eserin hikâyesi</p>'
            '<a href="#" class="card" style="margin-top: 10px; display: flex; gap: 16px; align-items: center; padding: 14px">'
            f'<span class="scn" style="flex: none; width: 84px; height: 112px; border-radius: 8px; box-shadow: 0 0 0 .5px var(--rule)">{scene("C", 84, 112, *SCFOCUS["C"], alt="Umlauf orkestrayı yönetiyor; Beethoven yanında tempo tutuyor")}</span>'
            '<span style="flex: 1; min-width: 0"><span class="t-time" style="display: block">Bestecinin Serüveni</span>'
            '<span style="display: block; font: 500 20px/1.25 var(--serif); margin-top: 3px">9. Senfoni’nin prömiyeri</span>'
            '<span class="t-meta" style="display: block; margin-top: 4px">Kärntnertor Tiyatrosu, Viyana · 7 Mayıs 1824</span>'
            '<span class="t-meta" style="display: block; margin-top: 2px">9 kart · yaklaşık 2 dakika</span></span>'
            '<span class="ic chev i-chev" aria-hidden="true"></span></a>'
            '<p class="t-cap" style="margin-top: 14px">Kart yalnızca eser bir anla eşleşiyorsa görünür. Ücretsiz kullanıcıda kilitli anlar için başlığın yanında küçük kilit ikonu çıkar; kart karartılmaz.</p>'
            '</div>')
    return phone(body, dark)
