#!/usr/bin/env python3
"""Round 2 (revised in round 3): registers every artboard, lays out the canvas, writes .dc.html, canvas.json, previews and ILLUSTRATION-PROMPTS.md."""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from core import *
import s_quiz as Q, s_seruven as S, s_misc as M, prompts as P

SEC = []   # (title, [rows of file stems])


def sec(title, *rows):
    SEC.append((title, rows))


def lp(stem):
    return [stem + '-light', stem + '-dark']


# 1 Keşfet
board('Main.dc.html', 'Keşfet K1 · kart hâlleri · ışık', 1300, 380, Q.k1_states(False))
board('K1-states-dark.dc.html', 'Keşfet K1 · kart hâlleri · karanlık', 1300, 380, Q.k1_states(True))
pair('K1-a', 'Keşfet · quiz çözülmedi, Serüven öne çıkan an', Q.discover(0))
pair('K1-b', 'Keşfet · quiz çözüldü 4/5, Serüven okundu', Q.discover(1))
pair('K1-c', 'Keşfet · seri bugün bitebilir, Serüven kilitli', Q.discover(2))
board('K1-EN.dc.html', 'Discover · EN', 402, 874, Q.discover(0, 'en')(False), 48, 'en')
board('K1-DE.dc.html', 'Entdecken · DE uzunluk testi', 402, 874, Q.discover(0, 'de')(False), 48, 'de')
sec('1 · Keşfet: K1, iki kare kart ve bütün hâlleri', ['Main', 'K1-states-dark'], lp('K1-a') + lp('K1-b') + lp('K1-c') + ['K1-EN', 'K1-DE'])

# 2 Quiz
pair('Q0-Intro', 'Quiz · giriş', Q.intro())
pair('Q1-Four', 'Soru · dört şık', Q.q_four())
pair('Q2-Portrait-1', 'Soru · portre, ilk tahmin', Q.q_portrait(1))
pair('Q2-Portrait-2', 'Soru · portre, bir yanlıştan sonra', Q.q_portrait(2))
pair('Q3-Timeline', 'Soru · zaman çizgisi', Q.q_timeline)
pair('Q4-Lines', 'Soru · bu satırları kim yazdı?', Q.q_lines)
pair('Q5-Myth', 'Soru · efsane mi, gerçek mi?', Q.q_myth)
pair('Q6-Painting', 'Soru · tablo ile eser', Q.q_painting)
board('Q0-EN.dc.html', 'Quiz intro · EN', 402, 874, Q.intro('en')(False), 48, 'en')
board('Q1-EN.dc.html', 'Question · four options · EN', 402, 874, Q.q_four('en')(False), 48, 'en')
board('Q1-DE.dc.html', 'Frage · vier Optionen · DE uzunluk testi', 402, 874, Q.q_four('de')(False), 48, 'de')
sec('2 · Quiz: giriş ve altı soru formatı', lp('Q0-Intro') + lp('Q1-Four') + lp('Q2-Portrait-1') + lp('Q2-Portrait-2') + ['Q0-EN', 'Q1-EN', 'Q1-DE'],
    lp('Q3-Timeline') + lp('Q4-Lines') + lp('Q5-Myth') + lp('Q6-Painting'))

pair('A1-Correct', 'Cevap anı · doğru', Q.a_correct())
pair('A2-Wrong-locked', 'Cevap anı · yanlış, kilitli eser linki (ücretsiz kullanıcı)', Q.a_wrong)
pair('A3-Myth', 'Cevap anı · büyük olasılıkla efsane', Q.a_myth)
pair('A4-Timeline', 'Cevap anı · zaman çizgisi', Q.a_timeline)
board('A1-DE.dc.html', 'Antwort · richtig · DE uzunluk testi', 402, 874, Q.a_correct('de')(False), 48, 'de')
sec('3 · Quiz: cevap anı', lp('A1-Correct') + lp('A2-Wrong-locked') + lp('A3-Myth') + lp('A4-Timeline') + ['A1-DE'])

pair('R1-Result', 'Sonuç · 4/5', Q.result('11h10'))
pair('R2-Perfect', 'Sonuç · 5/5', Q.result('11111'))
pair('R3-Tomorrow', 'Bugünkü quiz tamam, yarın gel', Q.tomorrow)
pair('R4-Stats', 'İstatistikler (örnek değerler)', Q.stats)
pair('R5-Premium-lock', 'Hızlı quiz · Premium kilidi (ücretsiz kullanıcı)', Q.lock_sheet)
board('R1-EN.dc.html', 'Result · EN', 402, 874, Q.result('11h10', 'en')(False), 48, 'en')
sec('4 · Quiz: sonuç, yarın gel, istatistik, Premium kilidi', lp('R1-Result') + lp('R2-Perfect') + lp('R3-Tomorrow') + lp('R4-Stats') + lp('R5-Premium-lock') + ['R1-EN'])

board('SH-Story.dc.html', 'Paylaşım kartı · hikâye 1080 × 1920 · TR', 1080, 1920, Q.share('story'))
board('SH-Story-dark.dc.html', 'Paylaşım kartı · hikâye · karanlık', 1080, 1920, Q.share('story', dark=True))
board('SH-Feed.dc.html', 'Paylaşım kartı · akış 1080 × 1350 · TR', 1080, 1350, Q.share('feed'))
board('SH-Feed-EN.dc.html', 'Share card · feed · EN', 1080, 1350, Q.share('feed', 'en'), None, 'en')
sec('5 · Quiz: paylaşım kartı (spoiler yok, emoji yok)', ['SH-Story', 'SH-Story-dark', 'SH-Feed', 'SH-Feed-EN'])

# 3 Serüven
pair('V1-Hook', 'Hikâye · kanca kartı', S.v_hook())
pair('V2-Narrative', 'Hikâye · anlatı kartı, arşiv portresiyle', S.v_narr)
pair('V2b-Narrative-scan', 'Hikâye · anlatı kartı, el yazması yuvası', S.v_narr_scan)
pair('V3-Quote', 'Hikâye · alıntı kartı', S.v_quote)
pair('V4-Myth-claim', 'Hikâye · efsane/gerçek, iddia', S.v_myth1)
pair('V4b-Myth-verdict', 'Hikâye · efsane/gerçek, hüküm', S.v_myth2)
pair('V5-Listen', 'Hikâye · şimdi dinle', S.v_listen())
pair('V6-Sources', 'Hikâye · kaynak kartı', S.v_sources)
pair('V7-Locked', 'Hikâye · kilitli an (ücretsiz kullanıcı)', S.v_locked)
board('V1-EN.dc.html', 'Story · hook · EN', 402, 874, S.v_hook('en')(False), 48, 'en')
board('V1-DE.dc.html', 'Story · Hook · DE uzunluk testi', 402, 874, S.v_hook('de')(False), 48, 'de')
board('V5-EN.dc.html', 'Story · listen now · EN', 402, 874, S.v_listen('en')(False), 48, 'en')
board('V5-DE.dc.html', 'Story · Jetzt hören · DE uzunluk testi', 402, 874, S.v_listen('de')(False), 48, 'de')
sec('6 · Bestecinin Serüveni: hikâye görüntüleyici, altı kart tipi', lp('V1-Hook') + lp('V2-Narrative') + lp('V2b-Narrative-scan') + lp('V3-Quote') + ['V1-EN', 'V1-DE'],
    lp('V4-Myth-claim') + lp('V4b-Myth-verdict') + lp('V5-Listen') + lp('V6-Sources') + lp('V7-Locked') + ['V5-EN', 'V5-DE'])

pair('S1-Home', 'Serüven ana sayfası (tam kaydırma)', S.home(), 402, 1960, 48)
board('S1-Home-EN.dc.html', 'The Composer’s Journey · home · EN', 402, 1960, S.home('en')(False), 48, 'en')
pair('S2-Composer', 'Bestecinin anları (kronolojik)', S.composer_list)
pair('S3-Composer-sheet', 'Besteci sayfasında Serüven bölümü', S.composer_sheet)
pair('S4-Piece-bridge', 'Eser sayfasının sonu: Bu eserin hikâyesi', S.piece_bridge)
sec('7 · Bestecinin Serüveni: ana sayfa, besteci, köprüler', lp('S1-Home') + ['S1-Home-EN'] + lp('S2-Composer') + lp('S3-Composer-sheet') + lp('S4-Piece-bridge'))

# 4 Mascot
board('M-Poses-light.dc.html', 'Maskot pozları ve hareket · ışık', 1660, 1130, M.mascot_board(False))
board('M-Poses-dark.dc.html', 'Maskot pozları ve hareket · karanlık', 1660, 1130, M.mascot_board(True))
sec('8 · Maskot: pozlar ve uygulama içi hareket', ['M-Poses-light', 'M-Poses-dark'])

# 5 Notification and settings
board('N1-Collapsed-TR.dc.html', 'Bildirim · kapalı · TR', 402, 874, M.notif('tr', False)(), 48)
board('N1-Collapsed-EN.dc.html', 'Notification · collapsed · EN', 402, 874, M.notif('en', False)(), 48, 'en')
board('N2-Expanded-TR.dc.html', 'Bildirim · açık · TR', 402, 874, M.notif('tr', True)(), 48)
board('N2-Expanded-EN.dc.html', 'Notification · expanded · EN', 402, 874, M.notif('en', True)(), 48, 'en')
pair('N3-Settings', 'Ayarlar › Hatırlatmalar', M.settings())
board('N3-Settings-DE.dc.html', 'Einstellungen › Erinnerungen · DE uzunluk testi', 402, 874, M.settings('de')(False), 48, 'de')
sec('9 · Bildirim ve Ayarlar', ['N1-Collapsed-TR', 'N1-Collapsed-EN', 'N2-Expanded-TR', 'N2-Expanded-EN'] + lp('N3-Settings') + ['N3-Settings-DE'])

# 6 Illustration prompts
board('I-Guide.dc.html', 'İllüstrasyon rehberi: stil, palet, kadraj', 1660, 1460, M.guide_board())
board('I-Scenes.dc.html', 'İstemler: pilot sahneler', 1660, 1610, M.scenes_board())
board('I-Mascot.dc.html', 'İstemler: maskot pozları', 1660, 1090, M.mascot_prompt_board())
sec('10 · İllüstrasyon rehberi ve görsel model istemleri', ['I-Guide', 'I-Scenes', 'I-Mascot'])

board('Decisions.dc.html', 'Tur 2 ve Tur 3: kararlar, token’lar, sapmalar, açık sorular', 1660, 1320, M.decisions())
sec('11 · Kararlar ve açık sorular', ['Decisions'])

# Revision 4: the round 1 archive (R1-Style-A, S-B, S-C, K1/K2/K3 light+dark, R1-Decisions) was removed from the canvas.

dims = {b[0][:-8]: (b[2], b[3], b[1], b[5]) for b in BOARDS}
boards, order, notes_ = {}, [], {}
y = 0
for n, (title, rows) in enumerate(SEC):
    roww = 0
    ry = y + 300
    for row in rows:
        x = 0
        mh_ = 0
        for stem in row:
            w, h, t, r = dims[stem]
            e = dict(x=x, y=ry, w=w, h=h, title=t)
            if r:
                e['radius'] = r
            boards[stem + '.dc.html'] = e
            order.append(stem + '.dc.html')
            x += w + 80
            mh_ = max(mh_, h)
        roww = max(roww, x - 80)
        ry += mh_ + 160
    notes_[f't{n + 1}'] = dict(x=0, y=y, text=title, kind='title1', maxW=max(roww, 1660))
    y = ry + 200
order.remove('Main.dc.html'); order.insert(0, 'Main.dc.html')
canvas = dict(v=3, createdOnFiles=dict(v=1, at='2026-12-12T13:10:00Z'), title='Quiz ve Serüven: Tur 2 (ekranlar, maskot, illüstrasyon istemleri)', launch=dict(view='canvas'),
              pages=[], boards=boards, order=order, notes=notes_, designSystems=[])
write_all(canvas)
open(os.path.join(ROOT, 'ILLUSTRATION-PROMPTS.md'), 'w').write(P.markdown())

# Revision 4: boards the owner is still editing by hand in the page. The live copy in tools/pinned/ wins over the generated one,
# so a rebuild never overwrites it. Remove a file from tools/pinned/ once its edit has been ported into the generators.
import shutil
_pin = os.path.join(ROOT, 'tools', 'pinned')
for _f in sorted(os.listdir(_pin)) if os.path.isdir(_pin) else []:
    shutil.copy(os.path.join(_pin, _f), os.path.join(ROOT, _f))
    print('pinned (live hand edit kept):', _f)
