# Fable brief: Günün Quiz'i ve Bestecinin Serüveni (1.7)

Taslak, 12 Aralık 2026. Oytun onaylamadan Fable'a gönderilmeyecek.
Arka plan ve kararlar: `project-knowledge/quiz-ve-seruven-arastirma.md`.
Tasarım sistemi: `project-knowledge/project_information.md` §8 (renkler, tipografi, Liquid Glass, ikonlar, metin dili). Kod ile bu bölüm ayrışırsa kod geçerli: `ios/DailyClassical/DesignSystem/`.
Önceki işlerin formatı: `design/search-browse/` ve `design/birthdays-sharing/` (canvas, `Main` / `Decisions` / ekran başına `.dc.html`).

---

## 1. Ne yapıyoruz, neden

DailyClassical bir müze duvar etiketi ya da konser programı gibi sakin bir uygulama: her gün bir eser, Spotify'da çalarken okunan bir rehber ve aynı dünyadan bir tablo. 1.7 ile uygulamaya iki yeni şey ekliyoruz. Amaç kullanıcının her gün geri gelmesi ve uygulamaya bağlanması:

1. **Günün Quiz'i.** Günde 5 soru, 60–90 saniye, keyifli bir ritüel. Kullanıcı bitirdiğinde "yarın yine" demeli. Yanında premium bir "Hızlı quiz" ve geçmiş quiz arşivi var.
2. **Bestecinin Serüveni.** Bestecilerin hayatından anlar: mektuplar, bir eserin doğduğu gün, zorluklar ve kırılma anları. Her an, Instagram hikayesi gibi dokunarak ilerlenen 6–9 kartlık minik bir okuma. Bunlara ek olarak "Efsane mi, gerçek mi?" kartları var.

**Ton:** Uygulamanın olgun, sakin ve editoryal dili korunuyor. Yeni olan şey ona bir **mizah ve oyun katmanı** eklememiz: bir Beethoven maskotu ve illüstrasyonlar. Bu katman tablolarla yarışmamalı, onların yanında yaşayabilmeli. Hedef kitle yetişkin; ekranlar "çocuk uygulaması" gibi durmamalı.

## 2. Bilinçli olarak esnettiğimiz ilkeler

- §8.1 "streak, rozet, oyunlaştırma yok" ilkesi **yalnızca quiz için** esniyor:
  - Seri sayacı ve istatistik sadece quiz alanında görünür.
  - Seri kaçırılınca ceza yok; bir dondurma hakkı var.
  - **Rozet, lig, puan, can yok.**
- §8.8 "yalnız tablo, illüstrasyon yok" ilkesi **maskot ve Serüven için** esniyor. Bugün ekranı, eser sayfası ve paywall'da tablolar tek başına kalıyor.
- Bunun dışında her şey geçerli:
  - Emoji yok, SF Symbols yok. Gerekirse §8.7 setine yeni ikonlar çizilir: 24 pt grid, 1,75 çizgi, yuvarlak uçlar, yalnız kontur.
  - Glass yalnız bar ve kontrollerde kullanılır; okunan her şey solid yüzey üzerinde.
  - Glass üstüne glass yok. Ayrı fonksiyonlar ayrı glass içinde.
  - Tipografi Literata ve SF.
  - Işık ve karanlık mod birlikte.

## 3. Teslim edilecekler

Çalışma **iki turda** yapılacak.

### Tur 1: Stil keşfi (önce bunu onaylayacağız)

**A. Maskot için 3 stil yönü.**
- Her yön için şunlar çizilecek:
  - Bekleme pozunda Beethoven.
  - Aynı stilde küçük bir Keşfet kartı.
  - Aynı stilde bir Serüven kanca illüstrasyonu.
- Yön önerileri (alternatif de önerebilirsin):
  1. **Mürekkep ve suluboya editoryal karikatür:** Dergi karikatürü inceliği, sınırlı palet (umber, kum, kâğıt ve tek bir vurgu rengi).
  2. **Gravür ve taş baskı esintili karikatür:** 19. yüzyıl mizah dergisi taraması, tablolarla doğal akraba.
  3. **Düz renkli modern çizim:** Sade şekiller, kalın ama zarif kontur, az ayrıntı.
- **Kaçınılacaklar:**
  - Kâğıt kesik ve katmanlı karikatür stili (rakip bir sanat uygulaması bunu kullanıyor, taklit etmeyeceğiz).
  - Duolingo tarzı yuvarlak sevimli çizgi film.
  - 3D ya da plastik görünüm.
  - Anime.

**B. Beethoven karakter notları.**
- **Tanınma noktaları:**
  - Dağınık, rüzgârda kalmış saçlar.
  - Çatık kaşlar, kararlı çene.
  - Yüksek yaka ve boyun atkısı. Stieler'in 1820 portresindeki kırmızı atkı iyi bir çıkış noktası.
- **Aksesuarlar:** Kulak borusu, tüy kalem, nota kâğıdı, şef çubuğu, kahve fincanı. Kahve için bilinen anekdot: fincan başına 60 çekirdek sayarmış.
- **Mizah:**
  - Meşhur huysuzluğu bizim şakamız. Kızgın değil, "gizlice keyifli huysuz".
  - Doğru cevapta gülümsememeye çalışırken yakalanır.
  - Yanlış cevapta şefkatle hayal kırıklığına uğrar.
- **Saygı:** Sağırlığı alay konusu olmaz. Kulak borusu sevimli bir aksesuar olarak kullanılabilir, şakanın hedefi olamaz.

### Tur 2: Ekranlar (stil seçildikten sonra)

**1. Keşfet girişi.** Keşfet, arama sekmesinin boş hâli; bugün alt alta üç yatay levha var (Besteciler, Dönemler, Formlar). İki yeni özellik **Keşfet'in en üstünde, yatay levhalardan farklı olarak dikey ya da kare kartlarla** yer alacak ki kaybolmasınlar.
- 2–3 yerleşim alternatifi istiyoruz. Örnekler:
  - Yan yana iki kare kart.
  - Geniş bir quiz kartı ve yanında iki dikey Serüven kartı.
  - Yatay kaydırılan dikey kart şeridi: ilki quiz, ardından Serüven anları.
- **Quiz kartının hâlleri:**
  - Bugün çözülmedi: maskot bekliyor, "Quiz #42 · 5 soru".
  - Çözüldü: "4/5", seri sayısı, "yarın yeni quiz".
  - Kullanıcı seriyi bugün kaybetmek üzere.
- **Serüven kartının hâlleri:**
  - Bu haftanın anı (kanca illüstrasyonu ve başlık).
  - Okundu.
  - Kilitli: premium. Kilit dili Kitaplık'takiyle aynı, kartı karartma.
- Arama alanına dokununca kartlar kaybolur (mevcut davranış).

**2. Quiz akışı.**
- Giriş ekranı: maskot, "5 soru · yaklaşık 1 dakika", başla.
- Soru ekranları, altı formatın her biri için:
  1. Dört şık.
  2. Portreyi kademeli açma: bulanıktan nete, her yanlışta biraz daha açılıyor.
  3. Zaman çizgisinde sıralama: 4 besteciyi ya da eseri sürükleyerek sırala.
  4. "Bu satırları kim yazdı?" (mektuptan kısa alıntı).
  5. Efsane mi, gerçek mi? (iki büyük seçenek).
  6. Tablo ile eser eşleştirme.
- İlerleme göstergesi (5 adım). Sakin olsun, oyun barı gibi durmasın.
- **Cevap anı:**
  - Doğru ve yanlış hâlleri ve maskotun tepkisi.
  - Doğru cevap her durumda gösterilir.
  - Bir cümlelik bilgi ve "Eseri aç ›" linki. Free kullanıcıda bu link kilitli bir esere gidebilir; o hâli de göster.
  - Renk tek başına anlam taşımamalı; ikon ve metin de olsun.
  - Kırmızı alarm ve "Tekrar dene" uyarısı yok. Her soruya tek deneme hakkı var.
- **Sonuç ekranı:**
  - Puan, maskotun büyük tepkisi, seri.
  - Paylaş.
  - İstatistik.
  - "Hızlı quiz" (premium) ve "Arşiv" (premium) girişleri.
- **"Bugünkü quiz bitti, yarın gel" hâli:** Kullanıcı Keşfet'ten tekrar girdiğinde görür.
- **Paylaşım kartı:**
  - Spoiler içermez, emojisiz.
  - Kendi glifimizle: 5 kutu, dolu ya da boş nota.
  - "DailyClassical Quiz #42 · 4/5" ve maskot.
  - Mevcut paylaşım altyapısının formatları kullanılacak (`design/birthdays-sharing/` B serisi).
- **İstatistik sayfası:** Oynanan, doğru oranı, şimdiki seri, en uzun seri, son 7 gün ve dondurma hakkının durumu.
- **Premium kilidi:** Free kullanıcı "Hızlı quiz"e dokunduğunda paywall'a yumuşak bir geçiş.

**3. Bestecinin Serüveni.**
- **Hikaye görüntüleyici:** Tam ekran, dokunarak ileri/geri, üstte ince segmentli ilerleme, kapat düğmesi.
- **Kart tipleri:**
  1. **Kanca kartı:** Tarih ve yer, tek cümlelik dram, tam boy illüstrasyon.
  2. **Anlatı kartı:** 25–45 kelime, arşiv görseliyle (mektup el yazısı, nota başlık sayfası, PD portre ya da tablo).
  3. **Alıntı kartı:** Mektuptan tek satır, orijinal dilde küçük bir alt satır.
  4. **Efsane / gerçek kartı:** Efsane illüstrasyonla, belge taramayla.
  5. **"Şimdi dinle" kartı:** Katalogdaki eser, tablosu ve "Eseri aç".
  6. **Kaynak kartı:** Kaynaklar ve görsel künyeleri.
- **Besteci sayfasında "Bestecinin Serüveni" bölümü:**
  - Biyografiden sonra, "DailyClassical'da" listesinden önce.
  - Dikey kartlardan oluşan yatay şerit.
  - Okunmuş ve kilitli hâlleri.
  - Her bestecinin ilk anı ücretsiz.
- **Keşfet'ten girilen "Bestecinin Serüveni" sayfası:** Bestecilere göre gruplanmış anlar ve "Efsane mi, gerçek mi?" bölümü.
- **Eser sayfasının sonunda köprü:** "Bu eserin hikayesi" kartı. Yalnızca eser bir anla eşleşiyorsa görünür.

**4. Maskot sprite animasyonları.** Rive yok; kare kare sprite animasyon kullanacağız.
- **Altı hâl:**

  | Hâl | Kare sayısı | Döngü |
  |---|---|---|
  | Bekliyor | 8–12 | Döngü (nefes, göz kırpma, sayfa çevirme) |
  | Düşünüyor | 6–8 | Döngü |
  | Doğru | 8–12 | Tek sefer, sonra beklemeye döner |
  | Yanlış | 8–12 | Tek sefer |
  | 5/5 kutlaması | 12–16 | Tek sefer (şef gibi kollar havada) |
  | Yarın gel | 6–8 | Döngü (uyuyor ya da beste yapıyor) |

- 12 fps.
- Her kare aynı tuval boyutunda ve aynı çapa noktasında olmalı.
- Teslim: kare kare SVG ya da @3x PNG. Işık ve karanlık modda okunabilir (gerekirse karanlık varyant).
- **Reduce Motion:** Animasyon durur, her hâlin tek bir "anahtar kare"si gösterilir. Bu anahtar kareleri ayrıca işaretle.
- Bunlara ek olarak **bildirim ve paylaşım için 3 statik poz**.

**5. Bildirim ve ayar.**
- Quiz bildiriminin görseli; kapalı ve açık hâli, TR ve EN.
  - Format: `design/birthdays-sharing/A5-*`.
  - Örnek metin: "Günün quiz'i hazır · Beethoven 5 soruyla seni bekliyor". Metni sen de öner. Suçlayıcı dil kullanma.
- Ayarlar › Hatırlatma ekranına ayrı "Günün quiz'i" anahtarı ve saati. Mevcut ekran: `ios/DailyClassical/Features/Settings/ReminderSettingsScreen.swift`.

**6. Serüven illüstrasyon rehberi.**
- Seçilen stilde **Beethoven pilotundaki 3 anın kanca illüstrasyonu.** Metinler içerik pilotundan gelecek:
  1. Heiligenstadt Vasiyeti, 1802
  2. Eroica'dan Napolyon'un adının kazınması, 1804
  3. 9. Senfoni prömiyeri, 1824
- 1 tane "Efsane mi, gerçek mi?" görseli: "Kader kapıyı çalıyor".
- **Tutarlılık kuralları:**
  - Palet.
  - Çizgi kalınlığı.
  - Kompozisyon: kanca kartında başlık için boş alan bırakılır, metin görselin içine gömülmez (§8.6).
  - Bestecilerin çiziminde PD portrelere sadakat.

## 4. Metin ve içerik

- Ekranlarda gerçek içerik kullan. 2 günlük örnek quiz ve 3 Beethoven anı TR/EN/DE olarak hazırlanıyor; geldiğinde eklenecek. O zamana kadar şu örnekler kullanılabilir:
  - "1824'teki prömiyerde Beethoven alkışları nasıl fark etti?"
  - "Bu satırları kim yazdı: 'Sanat beni geri tuttu.'"
  - "Efsane mi, gerçek mi? Beethoven 5. Senfoni'nin açılışını 'Kader kapıyı böyle çalar' diye anlattı."
- **Uygulama içi Türkçe:** Butonlar kısa emir kipinde ("Başla", "Paylaş"), gövde metni nazik (§8.6). TR metinler %30 daha uzun olabilir; DE için uzunluk kontrolü yap.
- **Önerilen adlar** (öner ya da itiraz et):

  | | TR | EN | DE |
  |---|---|---|---|
  | Quiz | Günün Quiz'i | Daily Quiz | Tagesquiz |
  | Serüven | Bestecinin Serüveni | The Composer's Journey | Komponistengeschichten |

- Sayı uydurmak yok. İstatistik ekranında örnek değerler kullanılabilir, ama App Store görsellerinde gerçek değerler olacak.

## 5. Erişilebilirlik

- Dynamic Type: Kartlar büyük yazıyla taşmamalı.
- VoiceOver: Maskot dekoratif. Durum metinle okunur ("Doğru. Cevap: …").
- Dokunma hedefleri en az 44 pt.
- Sıralama sorusunda sürüklemenin yanında dokunarak sıralama alternatifi olmalı.

## 6. Çıktı

- **Klasör:** `design/quiz-seruven/`. Canvas olarak `Main` + `Decisions` + ekran başına `.dc.html`.
- **Formatlar:**
  - Işık ve karanlık mod.
  - TR ana dil, EN ile örnek ekranlar ve DE ile uzunluk testi.
  - iPhone 6,3" ana çerçeve.
- **Tur 1:**
  - Stil keşfi: 3 yön.
  - Keşfet yerleşim alternatifleri.
  - Kısa bir gerekçe.
  - Burada duruyoruz, Oytun seçecek.
- **Tur 2:** Seçilen yönle bütün ekranlar, sprite kareleri ve illüstrasyon rehberi.
- **Ölçüt:** 1:1 uygulanabilir tasarım. Ölçüler mevcut token'larla verilsin, yeni token gerekiyorsa `Decisions` sayfasında listelensin.
