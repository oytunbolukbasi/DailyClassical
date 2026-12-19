# Günün Quiz'i ve Bestecinin Serüveni: araştırma ve öneri

> **Durum: tamamlandı.** Özellikler 14 Aralık 2026'da iOS 1.7 ile yayına çıktı. Bu dosya araştırmanın ve o günkü kararların kaydı; "bugün" diye anlatılanlar 1.6'ya ait. Sonradan çıkarılanlar (maskot, paylaşım kartı, arşiv, dondurma hakkı) `1.7-coding-plan.md` › Tur 4'te.

12 Aralık 2026. Tasarıma geçmeden önce tartışmak için hazırlandı. Kararlar netleşince Fable brief'i ve teknik plan bu dosyadan çıkacak.

---

## 0. Önce bilmemiz gerekenler

**Uygulamada bugün ne var:**
- **Keşfet:** Arama sekmesinin boş hâli (`BrowseHome`). Besteciler, Dönemler ve Formlar olmak üzere üç plaka var. Yeni bir kart veya plaka eklemek kolay.
- **Besteci sayfası:** Portre, doğum günü, özet bilgiler, üç paragraf biyografi ve "DailyClassical'da" eser listesi. Serüven buraya ayrı bir bölüm olarak girer.
- **Günlük bildirim:** Sunucudan değil, telefonda yerel olarak planlanıyor (`ReminderScheduler`) ve görselli. Quiz bildirimi de aynı yolla yapılabilir, sunucu işi gerektirmez.
- **Bildirim ayarları:** Şu an tek bir aç/kapa ve saat seçimi var, kategori bazında kapatma yok. Ayrı bir "Günün quiz'i" anahtarı eklemek gerekiyor.
- **Oyunlaştırma:** Hiç yok. `project_information.md:335` açıkça "rozet, streak, oyunlaştırma yok; müze etiketi tonu" diyor. Bu özellik o ilkeyi bilerek esnetiyor, kararı aşağıda soruyorum.
- **Ses:** Uygulamada çalınan ses yok, sadece Spotify'a link var.

**Ses hakları (en kritik bulgu):**
- **Spotify:** Geliştirici politikası "oyun, trivia quiz dahil, yapmayın" diyor; "name that tune" açıkça yasak örnek olarak geçiyor (developer.spotify.com/policy, /compliance-tips). Bu yüzden Spotify kaynaklı "dinle ve bil" sorusu yapamayız.
- **Apple Music önizlemeleri:** Guideline 5.2.5'e göre önizleme "eğlence amaçlı (ör. oyun müziği)" kullanılamaz. Quiz konusu olarak kullanımına Apple'ın net bir cevabı yok, riskli sayıyoruz.
- **İleride yapılabilecek yol:** Public domain kayıtlar (Musopen, Wikimedia Commons, her biri tek tek kontrol edilerek) ya da kendi kaydettiğimiz kısa piyano/MIDI alıntıları. Eserlerin kendisi zaten public domain.

---

## 1. Günün Quiz'i

### Örnekler ve bizim için çıkan dersler
| Örnek | Ne yapıyor | Bizim için ders |
|---|---|---|
| Wordle / NYT Games | Günde tek bulmaca ve spoiler içermeyen paylaşım ızgarası ("Wordle 187 4/6") | Büyümeyi paylaşım kartı getirdi. Herkes aynı gün aynı quiz'i çözmeli, tek global numara olmalı. |
| Artle (National Gallery) | 4 eserden sanatçıyı tahmin et; görsel adım adım açılıyor; arşiv var | Portreyi kademeli açma formatı bize birebir uyuyor. Cevaptan sonra "daha fazlasını öğren" linki veriyor. |
| Bandle | Her yanlışta bir enstrüman katmanı ekleniyor; bonus turlar sadece uygulamada | Sesli tur ileride premium olabilir. |
| Duolingo | Duo maskotu, streak, lig | 7 günlük streak'e ulaşanların kursu bitirme olasılığı 3,6 kat; streak kutlama animasyonu 7 günlük tutundurmaya +%1,7 eklemiş (şirketin kendi verisi). Suçlayıcı bildirim dili bazı kullanıcılara bildirimleri tamamen kapattırıyor. |
| QuizUp | 70–80 milyon kullanıcıya ulaştı ama para kazanamayıp kapandı | Etkileşim tek başına yetmiyor, premium'a bir köprü gerekiyor. |
| Klasik müzik quiz uygulamaları | Düz çoktan seçmeli besteci soruları | **Günlük ve ritüel hâline gelmiş bir klasik müzik quiz'i yok**, bu boşluk bizim. |

Senin gönderdiğin örnekteki zayıflıklar:
- Soru düz metin, şıklar içi boş çerçeveli butonlar.
- Yanlışta kırmızı alan ve "Try again" uyarısı cezalandırıcı hissettiriyor.
- Maskot ekranın altında dekor gibi duruyor, oyunun içine karışmıyor.
- Cevaptan sonra öğrenilen bir şey yok.

### Önerim: MVP
1. **Günde 5 soru, sesli soru yok.** İlk 1–2 soru günün eserinden, kalanlar genel. Böylece eseri okuyanlar ödüllendiriliyor ve quiz kullanıcıyı eser sayfasına geri çekiyor.
2. **Soru formatlarını döndürelim:**
   - Klasik 4 şık
   - Portreyi kademeli açma (bulanıktan nete)
   - Zaman çizgisinde sıralama (4 besteciyi ya da eseri sırala)
   - "Bu mektubu kim yazdı?"
   - Doğru/yanlış: "Efsane mi, gerçek mi?" (Serüven ile köprü kuruyor)
   - Tablo ile eser eşleştirme (zaten elimizde var)
3. **Her cevaptan sonra bir cümlelik bilgi ve eserin linki.** Yanlış cevapta ceza değil, maskottan esprili bir tepki. Kilitli bir eser linki free kullanıcıyı doğal olarak paywall'a götürüyor.
4. **Sonuç ekranı ve paylaşım kartı.** Mevcut Share altyapısını kullanalım. İlkemiz emoji kullanmamak olduğu için ızgara emojiyle değil kendi glifimizle olsun (dolu ve boş nota). Örnek: "DailyClassical Quiz #42 · 4/5".
5. **Bildirim:** Görselli yerel bildirim, Ayarlar'da kendi anahtarı, iOS Ayarlar'dan uygulama içi ayara link (`providesAppNotificationSettings`). Dil oyuncu olsun ama suçlayıcı olmasın.
6. **İstatistik:** Oynanan, doğru oranı, seri. Seri sadece quiz tamamlanınca sayılsın, uygulamayı açmak saymasın. Seriyi ne kadar öne çıkaracağımız aşağıdaki karar sorusuna bağlı.

**Sonraki adımlar:** "Hızlı quiz" (sınırsız, rastgele), geçmiş quiz arşivi, sesli turlar (public domain kayıtlarla), haftalık hafif sıralama.

### Soru bankası ne kadar çıkar
- Eser başına yaklaşık 5 sağlam soru (prömiyer, yıl, ton, form, orkestrasyon sürprizi, besteci bilgisi, glossary terimi) × 217 eser ≈ **1.000 soru**.
- Besteci, dönem, tablo ve glossary soruları ≈ **300 soru**.
- Günde 5 soruyla bu, tekrarsız **8–9 aylık** stok demek. Her yeni içerik partisi bankayı otomatik büyütüyor.
- Sorular mevcut içerik ve araştırma notlarından üretilir. İçerik kuralımız geçerli: uydurma anekdot yok, efsaneler efsane olarak anlatılır. Her sorunun kaynağı olur, TR/EN/DE üçü birlikte yazılır.

### Maskot: Beethoven
- Bir öğrenme uygulamasında Beethoven maskotu **bulamadık**, ayırt edici olur.
- **Duolingo/Rive dersi:** Maskot tek bir "durum makinesi" gibi çalışıyor (bekleme, düşünme, doğru, yanlış, kutlama…). Ağız ve kaş katmanları karaktere kişilik katıyor.
- **Headspace dersi:** Fazla çocuksu bulunca daha olgun bir stile geçmişler. Bizim kitlemiz yetişkin; maskot "çocuk uygulaması" gibi durmamalı, müze etiketi tonuyla barışık olmalı.
- **MVP önerisi:** 6 statik poz ve SwiftUI ile hafif yay/sallanma animasyonları:
  1. Bekliyor (kollar kavuşmuş, kaş çatık; meşhur suratsızlık bizim mizahımız)
  2. Düşünüyor (kulak borusu tutuyor)
  3. Doğru (gülümsemeye çalışıyor ama zorlanıyor)
  4. Yanlış (şefkatli bir hayal kırıklığı; kızgın değil)
  5. 5/5 kutlaması (orkestra şefi gibi kollar havada)
  6. "Yarın gel" (uyuyor ya da beste yapıyor)
- **Rive animasyonu sonraki adım.** Yeni bir bağımlılık getiriyor ve animatör emeği istiyor.
- **Kaçınılacak:** Senin gönderdiğin uygulamanın kâğıt kesik Van Gogh stilini taklit etmek. Kendi dilimizi bulmalıyız.

### Fable brief taslağı (kararlardan sonra kesinleşecek)
> **Amaç:** Günde 5 soruluk, 60–90 saniyelik keyifli bir ritüel. Kullanıcı bitirince "yarın yine" demeli.
> **Ekranlar:**
> 1. Keşfet'te "Günün Quiz'i" kartı: maskot, quiz numarası, durum (çözülmedi / 4/5 ✓)
> 2. Giriş: maskot ve "5 soru · ~1 dk"
> 3. Soru ekranı: altı formatın her biri için bir varyant
> 4. Cevap anı: doğru ve yanlış hâlleri, maskotun tepkisi, bir cümlelik bilgi ve eser linki
> 5. Sonuç ve paylaşım kartı
> 6. İstatistik
> 7. Bildirim görseli
> 8. Ayarlar'daki anahtar
> **Kısıtlar:**
> - Mevcut tasarım dili: glass, ayrı fonksiyonlara ayrı glass, mevcut tipografi.
> - Kırmızı/yeşil tek başına anlam taşımasın; ikon ve metin de olsun.
> - Emoji yok.
> - TR/EN/DE metin uzunluklarına dayanıklı olsun.
> **Maskot:** Beethoven karikatürü, 6 poz, yetişkin mizahı, uygulamanın tablo ağırlıklı müze estetiğiyle uyumlu, mevcut uygulamaları taklit etmeyen özgün bir stil.
> **Çıktı:** 1:1 tasarım, ışık ve karanlık mod, tüm hâller.

---

## 2. Bestecinin Serüveni

### Malzeme bol, sınır yazım emeği ve illüstrasyon
| Besteci | Belgelenmiş güçlü an (tahmin) |
|---|---|
| Beethoven, Mozart | 30+ |
| Çaykovski | 20+ |
| Mahler, Şostakoviç, Chopin, Schumann | 15+ |
| Haydn, Brahms, Bach | 12–15 |
| Mendelssohn, Liszt, Schubert, Rahmaninov, Dvořák, Händel | 10–12 |
| Sibelius, Ravel, Debussy, Elgar, Prokofyev | 8–10 |
| Grieg, Bruckner, Saint-Saëns | 6–8 |
| Vivaldi | 5–6 (hayatı az belgelenmiş) |

Her an için işaretleme: **B** belgelenmiş, **K** kısmen belgelenmiş, **E** efsane.

Örnek anlar:
- **Beethoven:**
  - Heiligenstadt Vasiyeti, 1802 (B)
  - "Ölümsüz Sevgili" mektubu, 1812 (mektup B, kime yazıldığı K)
  - Eroica'dan Napolyon'un adını kazıması (B, yırtık sayfa duruyor)
  - 9. Senfoni prömiyerinde alkışları görmek için döndürülmesi (K)
  - "Kader kapıyı çalıyor" (E: Schindler uydurmuş)
- **Mozart:**
  - Allegri'nin *Miserere*'sini ezberden yazması (B)
  - "Bäsle" mektupları (B)
  - Annesinin Paris'te ölümü ve babasını hazırlayan mektup (B)
  - Salieri'nin zehirlediği hikayesi (E)
- **Bach:**
  - Arnstadt'ta öğrenciyle sokak kavgası (B)
  - Buxtehude'yi dinlemek için 400 km yürümesi (B)
  - Weimar'da 4 hafta hapis (B)
  - Goldberg ve uykusuzluk hikayesi (K/E)
- **Çaykovski:**
  - Hiç yüz yüze görüşmediği von Meck ile 14 yıllık mektuplaşma (B)
  - 1877 evliliği ve çöküşü (B)
  - Ölümü: kolera mı, intihar mı? (K/E)
- **Haydn:**
  - Veda Senfonisi, müzisyenlerin tek tek çıkması (B)
  - Kafatasının çalınması ve 145 yıl sonra yerine dönmesi (B)
- **Mahler:** 1907'deki "üç darbe" (B), Freud ile Leiden seansı (B), "dokuzuncu senfoni laneti" (E)
- **Şostakoviç:**
  - Pravda'daki "Müzik yerine kaos" yazısı, 1936 (B)
  - Valizi hazır asansör önünde uyuması (K)
  - Leningrad Senfonisi'nin mikrofilmle kuşatmadan çıkarılması (B)
- **Rahmaninov:** 1. Senfoni fiyaskosu (B), Dahl hipnoterapisi ve 2. Konçerto (ithaf B, terapinin rolü K)
- **Diğerleri:**
  - Händel: *Messiah*'ı ~24 günde yazması (B), kralın Hallelujah'ta ayağa kalkması (E)
  - Grieg: "Dağ Kralının Mağarası"na "inek tezeği" demesi (B)
  - Sibelius: 8. Senfoni'yi yakması (B)
  - Prokofyev: Stalin'le aynı gün ölmesi (B)

**"Efsane mi, gerçek mi?"** ayrı bir format olabilir: 15–20 hazır konu var. Hem Serüven'e hem quiz'e besleme yapar.

### Kaynaklar ve telif
- **Public domain İngilizce çeviriler:**
  - Beethoven ve Mozart mektupları (Lady Wallace, 1865–66)
  - Mendelssohn ve Liszt mektupları
  - Çaykovski *Life & Letters* (Newmarch, 1906; von Meck malzemesine telifsiz yol)
  - Chopin (Karasowski)
- **Almanca orijinaller:**
  - Mozarteum "Briefe und Dokumente": tarama ve transkripsiyon
  - Beethoven-Haus Bonn dijital arşivi
- **Dikkat:**
  - Voynich'in Chopin mektupları AB'de 2030'a kadar telifli.
  - Emily Anderson'ın Mozart/Beethoven çevirileri ve *Beloved Friend* telifli.
  - 20. yüzyıl besteciler (Şostakoviç, Stravinsky, Barber, Sibelius): parafraz, kaynak göster, en fazla bir iki satır alıntı.
- **Türkçe mektup edisyonu bulamadık.** TR metinleri PD İngilizce ve Almanca kaynaklardan kendimiz çeviririz.

### Format önerisi (Instagram hikayesi gibi, dokunarak ilerleyen)
- **Bir "an" = 6–9 kart, kart başına 25–45 kelime**, toplam ~200–350 kelime, okuması ~1,5 dakika.
- **Kart sırası:**
  1. Kanca kartı: tarih, yer ve tek cümlelik dram
  2. 4–6 anlatı kartı
  3. Tek satırlık orijinal alıntı kartı (mektuptan)
  4. "Şimdi dinle: [katalogdaki eser]" kartı
  5. Kaynak kartı
- **Görsel dil:** Dramatik sahneler illüstrasyonla; kanıt ve doku için arşiv malzemesi (mektup el yazısı, nota başlık sayfası, PD portre). Efsane/gerçek kartlarında efsane illüstrasyonla, belge taramayla gösterilebilir.
- **Yerleşim:**
  - Besteci sayfasında "Bestecinin Serüveni" yatay kart şeridi
  - Keşfet'te dördüncü plaka ya da "Bu haftanın serüveni" kartı
  - Günün eseri bir anla eşleşiyorsa eser sayfasının sonunda bir köprü

### Hacim ve üretim
| Kademe | Besteci | An | Toplam |
|---|---|---|---|
| A | 8 (Beethoven, Mozart, Bach, Çaykovski, Brahms, Schubert, Haydn, Mahler) | 6–8 | ~56 |
| B | 16 (Mendelssohn, Dvořák, Şostakoviç, Schumann, Sibelius, Ravel, Rahmaninov, Chopin, Liszt, Elgar, Debussy, Saint-Saëns, Prokofyev, Grieg, Bruckner, Händel) | 3–4 | ~56 |
| C | ~18 (Stravinsky'nin *Bahar Ayini* skandalı, Smetana'nın sağırlığı, Pergolesi'nin 26 yaşında ölümü, Barber *Adagio* ve JFK…) | 1 | ~18 |
| Efsane/gerçek | | | ~15 |
| **Toplam** | | | **~145 madde × 3 dil ≈ 435 metin** |

- **Lansman partisi (~30 madde):**
  - Kademe A'daki 8 besteci için 3'er an (24); her biri takvimdeki bir eserle eşleşsin.
  - 6 efsane/gerçek kartı.
- **Sonrası:** Ayda 8–10 yeni madde, takvimden ve doğum günlerinden bağımsız (bkz. §6).
- **Metin üretimi:** Mevcut parti düzenimizle (brief, ajan grupları, birleştirme) yapılır. 30 madde yaklaşık 10 ajan partisi, artı TR/DE ve kaynak kontrolü.
- **Asıl darboğaz illüstrasyon:** 30 madde × 1–3 görsel = 30–90 illüstrasyon. Bunların nasıl üretileceğine karar vermemiz lazım: Fable, bir illüstratör ya da görsel üretim aracı. Stil tutarlılığı ve telif açısından önemli.

---

## 3. Önerilen sıra
1. **1.7: Günün Quiz'i.** Teknik iş az: yerel bildirim altyapısı hazır, sorular mevcut içerikten çıkıyor. Etkisi hızlı görülür.
2. **Paralelde:** Serüven'in ilk 30 maddesinin metin üretimi ve illüstrasyon stil denemesi.
3. **1.8: Bestecinin Serüveni** ve quiz'e "Efsane mi, gerçek mi?" formatının eklenmesi.

## 4. Açık karar soruları
1. Oyunlaştırma ne kadar olsun? (Streak, rozet; "oyunlaştırma yok" ilkesi)
2. Quiz bildirimi ayrı mı gönderilsin, yoksa günün eseri bildirimiyle birleşsin mi?
3. Premium sınırı: quiz'in ve Serüven'in hangi kısmı ücretsiz olsun?
4. Maskot stili ve animasyon seviyesi
5. Serüven illüstrasyonlarının üretim yolu
6. Hangisi önce, ve lansman hacmi

---

## 5. Kararlar (12 Aralık 2026)
| Konu | Karar |
|---|---|
| Oyunlaştırma | **Yumuşak seri:** Seri sayacı ve istatistik yalnızca quiz ekranında. Kaçırınca ceza yok, bir dondurma hakkı var. Rozet ve lig yok. Wordle tarzı paylaşım kartı var. "Oyunlaştırma yok" ilkesi quiz için bu kadar esnetiliyor. |
| Bildirim | **Ayrı, görselli yerel bildirim**, ayrı saatte gider. Ayarlar'da kendi aç/kapa anahtarı ve `providesAppNotificationSettings` var. |
| Premium | Günün quiz'i herkese ücretsiz. Hızlı quiz ve arşiv premium. Serüven'de her bestecinin ilk anı ücretsiz, gerisi premium. |
| Maskot | **Olgun karikatür Beethoven, baştan Rive animasyonlu** (durum makinesi: bekleme, düşünme, doğru, yanlış, 5/5 kutlama, "yarın gel"). |
| Serüven görselleri | Her anın kanca kartında bir özel illüstrasyon (lansmanda ~30). Diğer kartlarda arşiv malzemesi: mektup taramaları, PD portreler, tablolar. Stili Fable belirler. |
| Serüven formatı | Dokunarak ilerleyen 6–9 kart, kart başına 25–45 kelime, sonda "Şimdi dinle" kartı. |
| Sıra | **İkisi birlikte 1.7.** Quiz MVP'si ve Serüven'in ilk 30 maddesi (8 besteci × 3 an + 6 efsane/gerçek) aynı sürümde çıkıyor. |

Rive yok (Oytun, 12 Aralık): Animasyonu yapacak kimse olmadığı için maskot kare kare sprite animasyonla yapılacak. Keşfet'te iki özellik en üstte, dikey ya da kare kartlarla yer alacak. Brief: `design/quiz-seruven/BRIEF.md`.

---

## 6. İçerik planı: 1.7 lansmanı ve yeniden üretim (12 Aralık 2026)

### 1.7 ile çıkacak içerik
| | Adet | Dil | Not |
|---|---|---|---|
| Serüven anları | 24 (8 besteci × 3: Beethoven, Mozart, Bach, Çaykovski, Brahms, Schubert, Haydn, Mahler) | TR/EN/DE | Her bestecinin ilk anı ücretsiz (8). |
| Efsane mi, gerçek mi? | 6 | TR/EN/DE | Öneri: hepsi ücretsiz (vitrin içeriği). |
| Kanca illüstrasyonu | 30 | dilden bağımsız | Görsele metin gömülmez. |
| Günlük quiz | 60 gün × 5 = 300 soru | TR/EN/DE | Lansman gününden itibaren +60 gün. Her günün ilk sorusu o günün eserinden. |
| Hızlı quiz ve arşiv havuzu | 200 soru | TR/EN/DE | Tarihe bağlı değil. Besteci, dönem, tablo, sözlük ve efsane soruları. Tarihi geçen günlük quiz'ler de havuza eklenir. |
| **Toplam** | **30 Serüven maddesi, 500 soru** | ×3 dil | 90 hikaye metni, 1.500 soru metni. |

Pilot bunun bir parçası: 3 Beethoven anı, 1 efsane ve 10 soru.

### Yeniden üretim takvimi
- **Quiz, takvim eklemeleriyle birlikte üretilir.** Günlük quiz'in ilk sorusu o günün eserine bağlı. Bu yüzden önce takvim eklenir (her ayın ~10'una kadar, ~4 haftalık parti), aynı partide yeni günlerin quiz'leri yazılır: ~28 × 5 = ~140 soru. Havuz için de ~30 yeni soru eklenir.
  - **Kural:** Her zaman en az 30 günlük quiz hazırda olmalı. Tampon 30 günün altına düşerse parti tetiklenir.
- **Serüven ayda 8 maddeyle büyür** (haftada 2; Keşfet'teki "Bu haftanın serüveni" kartı her hafta yenilenir).
  - İllüstrasyon zaman aldığı için her ayın partisi bir önceki ayın ortasında üretilir.
  - **Serüven takvimden ve doğum günlerinden bağımsız** (Oytun, 12 Aralık). Bir an istediği zaman yayına girer; doğum gününe ya da günün eserine göre planlanmaz.
  - Sıra: Her aylık partide 4 an Kademe A'dan (bestecileri 6–8 ana tamamlamak için), 4 an Kademe B'den. Kademe B'de katalogdaki eser sayısı fazla olan besteci önce gelir: Mendelssohn, Dvořák, Şostakoviç, Schumann, Sibelius, Ravel, Rahmaninov, Chopin…
  - Seçimde ölçüt hikayenin gücü ve katalogda dinlenecek bir eserle bağı.

### Lansmana kadar sıra
1. Pilotun tonunu Oytun onaylar. Bu bir kapı: onay gelmeden seri üretime geçilmez.
2. Fable 1. tur (stil) ve 2. tur (ekranlar). Seçilen stille 30 kanca illüstrasyonu üretilir.
3. Serüven lansman partisi: kalan 21 an ve 5 efsane. Paralelde 200 soruluk havuz yazılır.
4. 10 Ocak'a kadar takvim eklemesi yapılır. 1.7'nin yayın tarihi netleşince lansmandan itibaren 60 günlük quiz üretilir.
5. Uygulama kodu: backend tabloları ve uç noktaları, Keşfet kartları, quiz ekranları, hikaye görüntüleyici, bildirim anahtarı.

### Güncelleme (Oytun, 12 Aralık): bütün içerik tek seferde
"Tüm içeriği tek seferde yayınlayalım, insanlara tüketecekleri içerik verelim." Bu karar aylık damla yayın planının yerini alıyor:
- **Serüven:** Planlanan setin tamamı 1.7 ile birlikte yayınlanır, aylık partiler yok:
  - Kademe A: ~56 an
  - Kademe B: ~56 an
  - Kademe C: ~18 an
  - Efsane/gerçek: ~15
  - Toplam **~145 madde × 3 dil**, her biri için bir kanca illüstrasyonu.
- **Quiz:** Günlük quiz doğası gereği günde bir tane kalır. Havuz ise tüm katalogdan çıkabilecek kadar büyük yazılır: ~1.300 soru, hızlı quiz ve arşiv için. Günlük quiz'ler takvim eklemeleriyle üretilmeye devam eder.
- **Sonuç:** Metin üretimi ajan partileriyle 1–2 haftada yapılabilir. Asıl yük 145 illüstrasyon, ve 1.7'nin tarihi buna bağlı.

### Tur 2 sonrası kararlar (Oytun, 12 Aralık)
- **Hitap:** Quiz ekranları ve bildirimi "sen" der. Serüven ve uygulamanın geri kalanı mevcut nazik dilde kalır.
- **Portre sorusu:** 3 tahmin hakkı var; 2. ya da 3. tahminde bulmak da doğru sayılır. Paylaşım kartında o soru farklı bir glifle gösterilir (ör. yarım nota).
- **Almanca ad:** Serüven'in adı "Lebenswege".
- **Karanlık mod maskotu:** Kâğıt madalyon kullanılır; tek görsel seti yeter.
- **Seri dondurma:** 7 günlük seriden sonra 1 hak kazanılır, en fazla 1 hak birikir.
- **Quiz numarası:** Quiz'in yayına girdiği gün #1 olur.
