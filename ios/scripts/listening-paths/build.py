"""Test build of Dinleme Yolları (proto/listening-paths): the eight draft paths from Fable's canvas
(design/listening-paths/tools/data.py, 13 Dec 2026) with the user's decisions of 13 Dec applied, bridge
notes for every step, and each step's Spotify track resolved from the reference album's public embed page.

    python3 ios/scripts/listening-paths/build.py   → ios/DailyClassical/Resources/ListeningPaths.json

Durations and movement numerals come from content/tr/pieces/*.md. Spotify: the album's tracks are aligned
with the piece's movement table by duration; no match → the album link.
"""
import json, re, sys, time, urllib.request
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
OUT = ROOT / 'ios/DailyClassical/Resources/ListeningPaths.json'
CACHE = Path('/tmp/dc-listening-paths-spotify')

# (piece id, movement numeral, short title TR, bridge note TR)
PATHS = [
    dict(id='ilk', free=True,
         name=dict(tr='İlk hafta: 7 adımda klasik müzik', en='Your first week: classical music in 7 steps', de='Die erste Woche: Klassik in 7 Schritten'),
         hook=dict(tr='Yedi kısa dinleme, dört yüzyıl. Hiçbir ön bilgi gerekmez.'),
         intro=dict(tr='Klasik müziğe nereden başlanır? Buradan: yedi kısa bölüm, Vivaldi’nin kuşlarından Ravel’in tek bir ezgiyle büyüyen orkestrasına. Her adımda ne dinleyeceğinizi iki cümleyle söylüyoruz; gerisini müzik anlatıyor.'),
         learn=dict(tr=['Bir ezgiyi tanıyıp geri geldiğinde fark etmeyi', 'Barok, Klasik ve Romantik müziğin nasıl ayrı duyulduğunu', 'Bir orkestranın tek bir fikri nasıl büyüttüğünü']),
         closing=dict(tr='Yedi adımda dört yüzyılı dinlediniz: Vivaldi’nin kuşlarından Ravel’in büyüyen orkestrasına. Aklınızda kalan bir bölüm olduysa eserin tamamı Kitaplık’ta; rehberi de bütün bölümleriyle orada.'),
         steps=[
             ('vivaldi-four-seasons-spring', 'I', 'İlkbahar, I. bölüm', 'Klasik müziğe bir hikâyeyle başlayın: Vivaldi bu konçertoyu bir sonenin satırlarına göre yazdı. Üç dakikada kuşları, dereyi ve kısa bir fırtınayı duyacaksınız.'),
             ('bach-brandenburg-concerto-3', 'I', '3. Brandenburg Konçertosu, I. bölüm', 'Vivaldi’de bir solist öndeydi. Bach’ın bu konçertosunda solist yok: üç keman, üç viyola ve üç çello aynı küçük figürü sırayla birbirine atar.'),
             ('mozart-eine-kleine-nachtmusik', 'I', 'Küçük Bir Gece Müziği, I. bölüm', 'Barok’tan Klasik döneme geçiyoruz: her şey daha açık, daha ölçülü. Mozart bu bölümü birbirine zıt iki temayla kurar; ikincisi geldiğinde fark edin.'),
             ('beethoven-symphony-5', 'I', '5. Senfoni, I. bölüm', 'Mozart’ta ezgiler birbirini nazikçe izliyordu. Burada tek bir fikir, dört nota, bütün bölümü kendi başına taşıyor; her duyduğunuzda sayın.'),
             ('tchaikovsky-swan-lake', 'I', 'Kuğu Gölü: Vals', 'Beethoven’ın gerginliğinden sonra bir dans. Çaykovski’nin ilk balesinde köylüler Prens Siegfried için bu valsi dans eder; ezgi sağlam bir “um-pa-pa”nın üzerinde salınır.'),
             ('debussy-prelude-faune', 'I', 'Bir Faunun Öğleden Sonrasına Prelüd', 'Neredeyse bütün bölüm tek bir flüt ezgisinden doğar. Ezgi hiçbir tona tam yerleşmez; çalgıdan çalgıya geçtikçe rengini nasıl değiştirdiğini dinleyin.'),
             ('ravel-bolero', 'I', 'Bolero', 'Yolun sonu, en uzun adım. Ritim hiç değişmez, iki ezgi hiç gelişmez; değişen yalnızca onları kimin çaldığıdır, ta ki bütün orkestra birlikte çalana dek.'),
         ]),
    dict(id='beethoven', free=False,
         name=dict(tr='Beethoven’a giriş', en='Getting to know Beethoven', de='Beethoven zum Einstieg'),
         hook=dict(tr='Bir sonat ezgisinden insan sesine: altı adımda otuz yıl.'),
         intro=dict(tr='Beethoven’ı tek bir eserle tanımak zor: genç bir piyanist olarak başladı, duyamadığı bir orkestra için yazarak bitirdi. Bu yol o otuz yılı altı bölümle kat ediyor; her adım bir öncekinin bıraktığı yerden başlıyor.'),
         learn=dict(tr=['Küçük bir fikrin koca bir bölümü nasıl taşıdığını', 'Ritmin tek başına nasıl hikâye anlattığını', 'Geç dönem Beethoven’ın neden başka duyulduğunu']),
         closing=dict(tr='Bir sonat ezgisinden insan sesine: altı adımda Beethoven’ın otuz yılını dinlediniz. Aklınızda kalan bir bölüm olduysa eserin tamamı Kitaplık’ta; rehberi de bütün bölümleriyle orada.'),
         cover=1,
         steps=[
             ('beethoven-piano-sonata-8', 'II', '“Patetik” Sonat, II. bölüm', 'Beethoven’a fırtınalarından değil, şarkı söyleyişinden başlıyoruz. Yirmi yedi yaşında yazdığı bu ezgi, piyanoda bir insan sesi gibi nefes alır.'),
             ('beethoven-symphony-5', 'I', '5. Senfoni, I. bölüm', 'Şarkıdan dramaya: Beethoven bu bölümün neredeyse her ölçüsünü ilk dört notadan kurar. Kısa, kısa, kısa, uzun; hem tema hem eşlik bu.'),
             ('beethoven-symphony-7', 'II', '7. Senfoni, II. bölüm', '5. Senfoni’de dört notalık bir fikrin koca bir bölümü nasıl taşıdığını duydunuz. Burada Beethoven aynı şeyi tek bir yürüyüş ritmiyle yapıyor: uzun, kısa-kısa, uzun, uzun. Ritim hiç durmuyor; yalnızca üstüne katman ekleniyor.'),
             ('beethoven-violin-concerto', 'III', 'Keman Konçertosu, III. bölüm', 'Ritimden şarkıya: bu finalde keman gösteriş yapmıyor, dans ediyor.'),
             # decision 3: 15. Dörtlü III (17:10) → 16. Dörtlü III (7:49), still late Beethoven
             ('beethoven-string-quartet-16', 'III', '16. Yaylı Dörtlü, III. bölüm', 'Orkestradan dört çalgıya, son yıllara. Beethoven tamamladığı son eserin bu yavaş bölümünü eskizlerinde “huzur şarkısı” diye anmıştı; ezgi pek değişmez, onu saran şey değişir.'),
             # decision 3: 9. Senfoni IV (24:01) → Missa solemnis, Benedictus (12:15), keeps the voice
             ('beethoven-missa-solemnis', 'XVII', 'Missa solemnis: Benedictus', 'Yol insan sesiyle bitiyor. Missa solemnis’in bu bölümünde solo bir keman çok yukarıdan süzülür, sonra solistlerle ve en sonunda koroyla birlikte şarkı söyler.'),
         ]),
    dict(id='senfoni', free=False,
         name=dict(tr='Senfoni nasıl dinlenir', en='How to listen to a symphony', de='Wie man eine Sinfonie hört'),
         hook=dict(tr='Dört bölümün her biri ne iş görür? Altı senfoniden altı örnek.'),
         intro=dict(tr='Bir senfoninin bölümlerinin her birinin bir işi vardır: yavaş bölüm şarkı söyler, ilk bölüm iki fikri karşı karşıya getirir, scherzo dans eder, final toparlar. Bu yol her işi altı senfoniden birer örnekle dinletiyor.'),
         closing=dict(tr='Bir senfoninin bölümlerinin ne iş gördüğünü altı örnekle dinlediniz. Aklınızda kalan bir bölüm olduysa eserin tamamı Kitaplık’ta; rehberi de bütün bölümleriyle orada.'),
         steps=[
             ('haydn-symphony-94', 'II', '“Sürpriz” Senfonisi, II. bölüm', 'Bir senfoninin yavaş bölümü çoğu zaman tek bir ezgiyle oynar. Haydn ezgiyi çocuk şarkısı kadar sade kurar, sonra her dönüşte kılığını değiştirir; ilk sürprizi kaçırmayın.'),
             ('mozart-symphony-40', 'I', '40. Senfoni, I. bölüm', 'İlk bölüm çoğu zaman iki temayı karşı karşıya getirir. Mozart’ta ilki iç çeker gibi telaşlı, ikincisi yumuşak bir nefes; ikisini ayırt etmeye çalışın.'),
             ('beethoven-symphony-3', 'III', '“Eroica”, III. bölüm', 'Üçüncü bölüm çoğu zaman hızlı ve hafif bir scherzo’dur. Beethoven’ınki fısıltıyla başlar, bütün orkestra patlayana dek güç toplar; ortadaki trio üç kornoya aittir.'),
             ('brahms-symphony-4', 'IV', 'Brahms 4. Senfoni, IV. bölüm', 'Final genellikle rahatlatır. Brahms ise sekiz ölçülük eski bir kalıbı otuz kez döndürür ve her dönüşte başka bir şey söyler.'),
             ('tchaikovsky-symphony-6', 'III', '“Patetik” Senfoni, III. bölüm', 'Bu bölüm bir final gibi biter; dinleyiciler sık sık burada alkışlar. Ama bu bir tuzak: Çaykovski’nin gerçek sonu hâlâ ileride.'),
             ('mahler-symphony-5', 'IV', 'Mahler 5. Senfoni, IV. bölüm', 'Bir senfoninin yavaş bölümü bazen tek başına ünlü olur. Mahler’in Adagietto’sunda yalnızca yaylılar ve arp çalar; her cümle oraya ait olmayan bir notaya yaslanır, sonra çözülür.'),
         ]),
    dict(id='konserto', free=False,
         name=dict(tr='Konçerto: bir kişi, bir orkestra', en='The concerto: one voice, one orchestra', de='Das Konzert: einer und das Orchester'),
         hook=dict(tr='Solist ile orkestranın sohbeti; Mozart’tan Rahmaninov’a.'),
         intro=dict(tr='Konçertoda bir solist ve bir orkestra konuşur. Bu yolda piyano, keman ve viyolonsel sırayla öne çıkıyor; Mozart’tan Rahmaninov’a solistin orkestrayla ilişkisinin nasıl değiştiğini duyacaksınız.'),
         closing=dict(tr='Beş konçertoda solist ile orkestranın sohbetini dinlediniz. Aklınızda kalan bir bölüm olduysa eserin tamamı Kitaplık’ta; rehberi de bütün bölümleriyle orada.'),
         steps=[
             ('mozart-piano-concerto-21', 'II', '21. Piyano Konçertosu, II. bölüm', 'Konçerto bir sohbettir: bir kişi konuşur, orkestra dinler ve cevap verir. Mozart’ın bu sayfasında piyano neredeyse hiç yükselmeden şarkı söyler.'),
             ('mendelssohn-violin-concerto', 'I', 'Mendelssohn Keman Konçertosu, I. bölüm', 'Mozart’ta piyano sessizce şarkı söylüyordu. Mendelssohn’da keman daha ikinci ölçüde tizde tutkulu bir melodiye başlar; üç bölüm de ara vermeden birbirine akar.'),
             ('grieg-piano-concerto', 'I', 'Grieg Piyano Konçertosu, I. bölüm', 'Bir davul gürlemesi ve klavyeden aşağı bir çağlayan: müziğin en ünlü açılışlarından biri. Sonrası bu başlangıcın düşündürdüğünden yumuşak; sona doğru piyanonun uzun kadansını bekleyin.'),
             ('dvorak-cello-concerto', 'II', 'Dvořák Viyolonsel Konçertosu, II. bölüm', 'Bu kez solist bir viyolonsel. Bölüm tahta üflemelilerin kırsal bir şarkısıyla açılır; ortadaki hüzünlü ezgi Dvořák’ın kendi “Beni Yalnız Bırakın” şarkısından alınmıştır.'),
             ('rachmaninoff-piano-concerto-2', 'I', 'Rahmaninov 2. Piyano Konçertosu, I. bölüm', 'Önceki adımlarda solist hep öndeydi. Rahmaninov’da piyano çan vuruşu gibi sekiz akorla açar, sonra ezgiyi yaylılara bırakıp onlara eşlik eder.'),
         ]),
    dict(id='donemler', free=False,
         name=dict(tr='Barok’tan 20. yüzyıla: altı dönem', en='From the Baroque to the 20th century', de='Vom Barock ins 20. Jahrhundert'),
         hook=dict(tr='Rönesans korosundan Şostakoviç’e; müziğin sesi nasıl değişti.'),
         intro=dict(tr='Dört yüz yılı altı adımda dinlemek mümkün mü? Tam değil, ama sesin nasıl değiştiğini duymaya yeter: Rönesans korosundan Barok’a, Klasik düzenden Romantik dönemin sonuna, oradan 20. yüzyıla.'),
         closing=dict(tr='Rönesans’tan 20. yüzyıla, altı adımda müziğin sesinin nasıl değiştiğini dinlediniz. Aklınızda kalan bir bölüm olduysa eserin tamamı Kitaplık’ta; rehberi de bütün bölümleriyle orada.'),
         steps=[
             ('tallis-spem-in-alium', 'I', 'Spem in alium', 'Yolculuk 1570 dolaylarında, çalgısız başlıyor: kırk ayrı ses, sekiz koro. Ezgiyi izlemeye çalışmayın; sesin etrafınızda nasıl dolaştığını dinleyin.'),
             ('bach-orchestral-suite-3', 'II', '3. Orkestra Süiti, II. bölüm', 'Kırk sesten sonra Barok’un tek bir ezgisi. Eşit adımlarla yürüyen bir basın üzerinde kemanlar uzun bir nota tutar, sonra Bach’ın en tanınmış melodilerinden birini yavaşça açar.'),
             ('haydn-symphony-104', 'I', '“Londra” Senfonisi, I. bölüm', 'Klasik dönem: düzen ve açıklık. Haydn’ın son senfonisi karanlık bir girişle açılır; yaklaşık iki dakika sonra bulutlar dağılır ve bütün hızlı bölüm tek bir neşeli ezgiden kurulur.'),
             ('schubert-symphony-8', 'I', '“Bitmemiş” Senfoni, I. bölüm', 'Haydn’da her şey yerli yerindeydi. Yaklaşık otuz yıl sonra Schubert aynı kalıbı alır, içine bir sır koyar: bölüm çellolarda bir fısıltıyla açılır.'),
             ('mahler-symphony-1', 'III', 'Mahler 1. Senfoni, III. bölüm', 'Romantik dönemin sonunda müzik ironiyi öğrenir. Mahler bir çocuk kanonunu, “Frère Jacques”ı, minöre çevirip cenaze marşı yapar; araya bir köy bandosu ve bir düş girer.'),
             ('shostakovich-symphony-5', 'IV', 'Şostakoviç 5. Senfoni, IV. bölüm', 'Yolculuk 20. yüzyılda bitiyor. Davullar ve bakırlar bir marşla içeri dalar, müzik alev alev bir Re majöre büyür; bu sonun bir zafer olup olmadığına siz karar verin.'),
         ]),
    dict(id='dortlu', free=False,
         name=dict(tr='Dört kişilik sohbet: yaylı dörtlü', en='A conversation for four: the string quartet', de='Gespräch zu viert: das Streichquartett'),
         hook=dict(tr='İki keman, bir viyola, bir çello; oda müziğinin kalbi.'),
         intro=dict(tr='Yaylı dörtlü dört eşit sesin sohbetidir: iki keman, bir viyola, bir çello. Haydn’dan Şostakoviç’e beş adımda bu sohbetin nasıl derinleştiğini dinleyeceksiniz.'),
         closing=dict(tr='Haydn’dan Şostakoviç’e dört kişilik sohbeti beş adımda dinlediniz. Aklınızda kalan bir bölüm olduysa eserin tamamı Kitaplık’ta; rehberi de bütün bölümleriyle orada.'),
         steps=[
             ('haydn-string-quartet-op-76-3', 'II', '“İmparator” Dörtlüsü, II. bölüm', 'Dört çalgı, dört eşit ses. Haydn bir ilahiyi sırayla her birine verir; ezgi hiç değişmez, etrafındaki sohbet değişir.'),
             ('schubert-string-quartet-14', 'II', '“Ölüm ve Genç Kız”, II. bölüm', 'Haydn’ın ilahisi gibi bu bölüm de bir tema ve varyasyonlar. Tema, Schubert’in bir şarkısında Ölüm’ün müziğidir; her varyasyon biçimini korur, karakterini değiştirir.'),
             ('borodin-string-quartet-2', 'III', 'Borodin 2. Dörtlü, III. bölüm', 'Schubert’te dört çalgı bir ölüm dansının çevresinde toplanmıştı. Borodin’de çello bir aşk şarkısı söyler, keman onu yukarıda yankılar.'),
             ('dvorak-string-quartet-12', 'I', '“Amerikan” Dörtlüsü, I. bölüm', 'Gece müziğinden açık havaya. Dvořák bu dörtlüyü Iowa’da bir Çek köyünde, mutlu bir yazda yazdı; ilk temayı dörtlünün genellikle en sessiz sesi olan viyola söyler.'),
             # decision 3: the whole 8th Quartet (22:00) → its first movement (5:00)
             ('shostakovich-string-quartet-8', 'I', 'Şostakoviç 8. Dörtlü, I. bölüm', 'Son adım bir otoportre. Çelloda dört ağır nota Şostakoviç’in kendi imzasıdır; her çalgı onu sırayla devralır ve bölüm gri, durgun bir ağıta dönüşür.'),
         ]),
    dict(id='film', free=False,
         name=dict(tr='Filmlerden tanıdıklarınız', en='You know these from the movies', de='Aus dem Kino bekannt'),
         hook=dict(tr='Adını bilmeden sevdiğiniz altı sayfa.'),
         intro=dict(tr='Bu yoldaki müziklerin çoğunu bir yerden tanıyorsunuz, belki adını bilmeden. Her adımda sahneyi bir kenara bırakıp müziğin kendisini dinleyeceğiz.'),
         closing=dict(tr='Tanıdık sayfaları bu kez sahnesiz dinlediniz. Aklınızda kalan bir bölüm olduysa eserin tamamı Kitaplık’ta; rehberi de bütün bölümleriyle orada.'),
         steps=[
             ('barber-adagio-for-strings', 'I', 'Yaylılar için Adagio', 'Bu müziği büyük olasılıkla bir filmde, bir veda sahnesinde duydunuz. Şimdi sahnesiz dinleyin: tek bir ezgi basamak basamak tırmanır, doruğunda susar.'),
             ('rachmaninoff-piano-concerto-2', 'II', 'Rahmaninov 2. Piyano Konçertosu, II. bölüm', 'Sıcak bir Mi majörde yavaş bir bölüm. Sade bir melodi flütten klarnete, oradan piyanoya geçer; altında piyano hiç durmadan sallanır.'),
             ('beethoven-symphony-7', 'II', '7. Senfoni, II. bölüm', 'Bu yürüyüş ritmi pek çok filmde bir kararın ya da bir yasın arkasında çalar. Beethoven onu 1812’de yazdı; ilk dinleyiciler hemen yeniden çalınmasını istedi.'),
             ('mozart-piano-concerto-23', 'II', '23. Piyano Konçertosu, II. bölüm', 'Güneşli bir konçertonun ortasında derin bir hüzün. Piyano tek başına, eşliksiz bir şarkıcı gibi başlar; salınan ezgi alışılmadık genişlikte sıçrayışlarla ilerler.'),
             ('wagner-tristan-prelude-and-liebestod', 'I', 'Tristan ve Isolde: Prelüd', 'Bu prelüd çözülmeyi özleyen tek bir akorla başlar. Kısa bir cümle her seferinde biraz daha yukarıdan tekrarlanır, dev bir doruğa ulaşır ve hiçbir yere varmadan geri çekilir.'),
             ('mahler-symphony-5', 'IV', 'Mahler 5. Senfoni, IV. bölüm', 'Yolun son sayfası yalnızca yaylılar ve arp için. Melodi nefesini tutuyormuş gibi, varacağı yere hep gecikerek ulaşır.'),
         ]),
    dict(id='sakin', free=False,
         name=dict(tr='Sakin akşamlar', en='Quiet evenings', de='Ruhige Abende'),
         hook=dict(tr='Günün sonunda beş yavaş sayfa.'),
         intro=dict(tr='Günün sonu için beş yavaş sayfa: tek bir çello, bir klarnet, bir piyano, yaylılar ve bir keman. Hiçbiri acele etmiyor; ışıkları kısıp dinleyin.'),
         closing=dict(tr='Beş sakin akşam geride kaldı. Aklınızda kalan bir bölüm olduysa eserin tamamı Kitaplık’ta; rehberi de bütün bölümleriyle orada.'),
         steps=[
             ('bach-cello-suite-1', 'I', '1. Çello Süiti, I. bölüm', 'Akşama tek bir çalgıyla başlayın. Çello aynı kırık akoru tekrar tekrar açar; ezgi yok gibidir, ama üç dakika boyunca hiçbir şey eksik gelmez.'),
             ('mozart-clarinet-concerto', 'II', 'Klarnet Konçertosu, II. bölüm', 'Tek bir çelloyla başladınız; şimdi tek bir klarnet. Mozart’ın son konçertosunun yavaş bölümünde klarnet sade bir melodi söyler, orkestra onu daha sıcak bir sesle tekrarlar.'),
             ('beethoven-piano-sonata-14', 'I', '“Ay Işığı” Sonatı, I. bölüm', 'Klarnetin uzun nefesinden sonra piyanonun en ünlü gece müziği. Üçlemeler durmadan sallanır; ezgi neredeyse tek bir nota üzerinde durur.'),
             ('elgar-serenade-for-strings', 'II', 'Yaylı Çalgılar Serenadı, II. bölüm', 'Elgar bu serenadı karısına bir evlilik yıldönümü armağanı olarak yazdı. Bu bölümde birinci kemanlar, hiç kesilmeden açılıyormuş gibi görünen uzun bir melodi söyler.'),
             ('vaughan-williams-lark-ascending', 'I', 'Yükselen Tarlakuşu', 'Akşamın son sayfası, en uzunu. Keman tek başına, izlenecek bir vuruş olmadan bir tarlakuşu gibi yükselir; orkestra aşağıda toprağı resmeder.'),
         ]),
]

TEASER = {('beethoven', 3): 'Tek bir yürüyüş ritmi, bölüm boyunca büyüyor.', ('beethoven', 2): 'Dört nota, koca bir bölüm.',
          ('ilk', 1): 'Bir sonenin satırları: kuşlar, dere, kısa bir fırtına.', ('ilk', 4): 'Tek bir fikir, dört nota, bütün bölüm.'}

ROMAN = {r: i + 1 for i, r in enumerate('I II III IV V VI VII VIII IX X XI XII XIII XIV XV XVI XVII XVIII XIX XX XXI XXII'.split())}


def secs(d):
    m, s = d.strip().split(':')
    return int(m) * 60 + int(s)


def tempo_cell(head, cells):
    """The tempo column by its heading (the tables differ: some add key, metre or a title)."""
    for name in ('Tempo', 'Başlık veya tempo', 'Bölüm', 'Başlık'):
        if name in head:
            return cells[head.index(name)]
    return ''


def piece_info(pid):
    s = (ROOT / f'content/tr/pieces/{pid}.md').read_text()
    album = re.search(r'reference_recording:.*?spotify_url:\s*(\S+)', s, re.S)
    table = s.split('### Bölümler', 1)[1].split('\n###', 1)[0]
    rows, head = [], []
    for line in table.splitlines():
        cells = [c.strip() for c in line.strip().strip('|').split('|')]
        if cells[-1] == 'Süre':
            head = cells
        if len(cells) >= 2 and cells[0] in ROMAN and re.fullmatch(r'\d+:\d\d', cells[-1]):
            rows.append(dict(numeral=cells[0], tempo=tempo_cell(head, cells), dur=secs(cells[-1])))
    return dict(album=album.group(1) if album else None, movements=rows)


def album_tracks(url):
    aid = url.rstrip('/').split('/')[-1].split('?')[0]
    CACHE.mkdir(exist_ok=True)
    f = CACHE / f'{aid}.html'
    if not f.exists():
        req = urllib.request.Request(f'https://open.spotify.com/embed/album/{aid}', headers={'User-Agent': 'Mozilla/5.0'})
        f.write_bytes(urllib.request.urlopen(req, timeout=30).read())
        time.sleep(0.5)
    m = re.search(r'<script id="__NEXT_DATA__" type="application/json">(.*?)</script>', f.read_text(), re.S)
    ent = json.loads(m.group(1))['props']['pageProps']['state']['data']['entity']
    return [dict(id=t['uri'].split(':')[-1], title=t['title'], dur=round(t['duration'] / 1000)) for t in ent['trackList']]


def resolve(info, numeral):
    """Aligns the album's tracks with the movement table by duration; returns (url, how, diff seconds)."""
    if not info['album']:
        return None, 'none', None
    try:
        tracks = album_tracks(info['album'])
    except Exception as e:  # noqa: BLE001
        return info['album'], f'album ({e.__class__.__name__})', None
    mv = info['movements']
    idx = [m['numeral'] for m in mv].index(numeral)
    best = None
    for k in range(0, len(tracks) - len(mv) + 1):
        cost = sum(abs(tracks[k + i]['dur'] - m['dur']) for i, m in enumerate(mv)) / len(mv)
        if best is None or cost < best[0]:
            best = (cost, k)
    if best and best[0] <= 8:
        t = tracks[best[1] + idx]
        return f'https://open.spotify.com/track/{t["id"]}', f'aligned: {t["title"]}', t['dur'] - mv[idx]['dur']
    near = min(tracks, key=lambda t: abs(t['dur'] - mv[idx]['dur']))
    if abs(near['dur'] - mv[idx]['dur']) <= 4:
        return f'https://open.spotify.com/track/{near["id"]}', f'nearest: {near["title"]}', near['dur'] - mv[idx]['dur']
    return info['album'], 'album fallback', None


def main():
    out, report = [], []
    for p in PATHS:
        steps = []
        for n, (pid, numeral, short, bridge) in enumerate(p['steps'], 1):
            info = piece_info(pid)
            mv = next(m for m in info['movements'] if m['numeral'] == numeral)
            url, how, diff = resolve(info, numeral)
            report.append(f'{p["id"]} {n} {pid} {numeral} {mv["dur"]}s → {how} (Δ{diff})')
            step = dict(pieceId=pid, numeral=numeral, movementIndex=ROMAN[numeral], title=dict(tr=short), tempo='' if mv['tempo'] == short else mv['tempo'],
                        durationSec=mv['dur'], bridge=dict(tr=bridge), spotifyUrl=url, spotifyIsTrack='/track/' in (url or ''))
            if (p['id'], n) in TEASER:
                step['teaser'] = dict(tr=TEASER[(p['id'], n)])
            steps.append(step)
        cover = p['steps'][p.get('cover', 0)][0]
        out.append(dict(id=p['id'], free=p['free'], name=p['name'], hook=p['hook'], intro=p['intro'], learn=p.get('learn'),
                        closing=p['closing'], coverPieceId=cover, steps=steps))
    OUT.write_text(json.dumps(dict(version=1, paths=out), ensure_ascii=False, indent=1) + '\n')
    print('\n'.join(report))
    print(f'→ {OUT.relative_to(ROOT)}: {len(out)} paths, {sum(len(p["steps"]) for p in out)} steps, '
          f'{sum(s["spotifyIsTrack"] for p in out for s in p["steps"])} tracks')


if __name__ == '__main__':
    sys.exit(main())
