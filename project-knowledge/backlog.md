# Yapılacaklar

Son güncelleme: 19 Aralık 2026. **[Claude]** kod ve içerik tarafı, **[Oytun]** karar ya da hesap erişimi gereken işler. İçerik durumu ve zamanlama `content_status.md`'de, proje bilgisi `project_information.md`'de. Bitmiş işlerin ayrıntısı git geçmişinde.

## Durum (19 Aralık)
- **Kesinti, 18 Aralık (hata alan ilk istek 05:52, düzelme 09:14):** Neon'un ücretsiz planındaki aylık 100 CU-saat bitti, veritabanı durdu; API ve panel 500 verdi. Oytun Launch planına geçti (kullandıkça öde; beş projenin hepsi aynı planda). Neden: push döngüsü her dakika veritabanına soruyor ve Neon hiç uyuyamıyordu. Döngü artık yalnız zamanı gelen push varken, panelden yeni push yazılınca ve saatte bir soruyor (`backend/src/lib/push-clock.ts`).
- **iOS, yayında: 1.7 (17), 14 Aralık'tan beri** (Apple 14 Aralık'ta onayladı; `/v1/config` latestVersion 1.7). İçinde Günün Quiz'i (günlük quiz ücretsiz, hızlı quiz Premium, seri, ayrı quiz bildirimi), Bestecinin Serüveni (216 an ve efsane, TR/EN/DE; her bestecinin bir anı ve bütün efsaneler ücretsiz) ve Keşfet'te iki kart. Önceki sürüm 1.6 (16, 5 Aralık): Almanca, AB/BK/İsviçre reklam ölçümü onay ekranı, Impressum ve iletişim formu, test cihazlarına bütün katalog, `wind-concerto` türü (eserler henüz taşınmadı).
- **Android:** `feature/android` dalı (origin'de 0.2.5'e kadar; `main`'e birleştirilmedi). Play'deki 11 kurulum adımı bitti (PEGI 3 / E10+). Kapalı test (Alpha) açık: Google 0.2.0'ı 14 Aralık'ta onayladı. 0.2.4 (6) 16 Aralık'ta aynı teste gönderildi, incelemede. 0.2.1 (3) (ücretsiz katman + geçici paywall) Play internal'da (14 Aralık); 0.2.2 (4) Firebase App Distribution'da (15 Aralık): besteci sayfasında Serüven bölümü, "Eseri aç" doğrudan esere gider, durum çubuğu simgeleri. 0.2.3 (5) Firebase'de (16 Aralık, 5dcfd48): ana ekran widget'ı ve iOS'taki Keşfet boşlukları. 0.2.4 (6) Firebase'de (16 Aralık, 8a8a6bf): dönem sayfasında kenarda yarım portre, kayıt onayında şifre (F1). 0.2.5 (7) Firebase'de (18 Aralık): Google ile giriş. Production erişimi için 12 test kullanıcısı × 14 gün kesintisiz gerekiyor; listede şimdilik 2 kişi var.
- **Reklam (bugün açık olanlar):** Meta "DailyClassical TR - Yükleme 2" ₺250/gün ve "DailyClassical EN - Install" ₺250/gün (kampanya bütçesi; reklam setleri 1 Ocak 2027 00:00'da bitiyor). İki sette de 15 Aralık'tan beri eski reklamın yanında yeni Dalga reklamı var ("Bu tablonun bir müziği var."). Öne çıkarılan iki reel, 31 Aralık'a kadar: EN "Figure" ₺100/gün ve TR "Dün Bach" ₺100/gün (TR, 35 yaş üstü; 16 Aralık'ta başlatıldı). Toplam ₺700/gün. Kapalı: bütün DE kampanyaları, Google Ads DE YouTube (10 Aralık), Apple Ads (25 Kasım). Coda teklif kodu (CODA26) 31 Aralık'a kadar geçerli.
- **Panel hedeflemesi:** dört filtre, gönderim öncesi kişi sayısı ve haftada bir kart sınırı 17 Aralık'ta yayına alındı (`main`, de864eb; migration 0027). Ayrıntı "Backend ve admin"de.
- **Dinleme Yolları (19 Aralık):** sunucu tarafı ve paneldeki iki bölüm yayında; iOS kodu `feature/1.8`'de, metinler onaylı. **1.8 (18) 19 Aralık'ta App Store Connect'e yüklendi**, TestFlight'ta test grubunda; sürüm sayfası hazır (TR/EN/DE yenilikler, açıklama, yeni Keşfet görseli, inceleme notu, elle yayın). **19 Aralık'ta Apple incelemesine gönderildi**; onaylanınca Oytun elle yayınlayacak. Panelde bölüm açma kapama simgeleri de yenilendi.
- **İçerik:** katalog 223 eser, 62 besteci. Takvim 9 Kasım 2026'dan 25 Ocak 2027'ye (78 gün). Sıradaki ekleme 26 Ocak'tan itibaren; son tarih 10 Ocak (bildirimler 14 gün ileriyi adlandırıyor; hatırlatma görevi `dailyclassical-schedule-append-jan` 10 Ocak 10:00'da). Instagram'da 5. haftanın (14–20 Aralık) 7 gönderisi 19:00'a planlı.

## Açık işler

### Sıradaki iOS sürümü (1.8 adayları)

- **1.8'de hazır olan düzeltmeler** (dal `feature/1.8`, sürüm 1.8 (18)). Dinleme Yolları da bu sürümde çıkacak (19 Aralık kararı); düzeltmeler onu bekliyor:
  - **Serüven'den esere geçiş:** besteci sayfasından açılan Serüven'de "Eseri aç" artık besteci sayfasına dönmeden doğrudan esere gidiyor; eser zaten açıksa ikinci kez yığılmıyor (21ff7d0).
  - **Dönem sayfası, besteciler:** sıra her ekran genişliğinde devamı olduğunu gösteriyor: başta sağdaki, sonda soldaki portre yarım. 440 pt iPhone'larda 4 besteci tam sığıyor ve liste bitmiş gibi duruyordu. İlk portre artık başlıkla aynı hizada (d31a03c).
  - **Bestecinin Serüveni, kartlar:** aynı düzeltme; 420–440 pt iPhone'larda kartlar biraz büyüdü (132 → en çok 151 pt) ve kenarda kartın yaklaşık yarısı görünüyor (7fff488).
  - **Meta SDK yalnız izleme izniyle (güvenlik M2):** iOS'un izleme sorusu (ATT) karşılamadan sonra bir kez çıkıyor; güncelleyen mevcut kullanıcılara da. AB/AEA, BK ve İsviçre'de önce uygulamanın kendi onayı soruluyor. Meta SDK ve RevenueCat'in Apple Ads token'ı yalnız izin verilince çalışıyor; reklam kimliği yine kullanılmıyor. İzin vermeyenlerde Meta'ya veri gitmiyor, yalnız Apple'ın anonim kurulum raporu (SKAdNetwork / AdAttributionKit) sürüyor; Ayarlar › Gizlilik › Reklam ölçümü ikisini de kapatıyor. Dönüşüm değerleri Meta şemasıyla aynı: 1, 10, 20. Simülatörde denendi; gerçek telefonda denenmedi.
  - **Kayıt onayında şifre (güvenlik F1):** e-posta doğrulanırken kayıtta girilen şifre de gönderiliyor.
  - **Widget yerleşimi:** dikey tablolarda orta boy widget kendi yüksekliğini aşıyordu; tarih satırı ve açıklamanın ikinci satırı kesiliyor, arada boşluk kalıyordu (17 Aralık, İmparator). Çok yatay tablolarda küçük ve büyük boyda yazının solu kesiliyordu (Fantastik Senfoni). Tablo artık yerleşimi etkilemiyor. 1.0'dan beri var, yayındaki 1.7'de sürüyor; 25 Ocak'a kadarki 78 günün 21'inde orta boy etkileniyor. Android widget'ında yok. Dikey tablolar artık Android'deki gibi üste yakın kırpılıyor (%12); portrelerin başı kesilmiyor.
  - **Paywall sayacı:** Premium'u olmayan biri paywall'ı açınca hangi ekrandan açtığıyla birlikte sayılıyor (Bugün, Kitaplık, Keşfet, Arama, besteci, doğum günü, Ayarlar, duvar kâğıdı, Serüven, quiz, bağlantı). Simülatörden dev sunucuya denendi. "Paywall'ı x kez açanlar" filtresi ve Dashboard görünümü henüz yok; veri 1.8 ile birikmeye başlar.
- **[Oytun] 1.8 onaylanınca App Store Connect'te elle yayınla.** **[Claude]** Yayından sonra `/v1/config` latestVersion 1.8 yapılacak. App Store gizlilik etiketi 19 Aralık'ta güncellendi: Product Interaction, Purchase History ve Device ID "Used to Track You".
- **[Oytun] Gizlilik politikası** (TR/EN/DE) 19 Aralık'ta yayına çıktı; 1.8'i ve eski sürümleri ayrı anlatıyor, mesaj hedeflemesi ve yol ilerlemesi içinde. Hukuki kontrolden geçmedi.
- **[Claude] Widget'ta tabloya özel kırpma (isteğe bağlı, iki platform):** küçük ve büyük boyda tek oran her dikey tabloya uymuyor; figürü aşağıda olanlarda (Mozart 21 salıncak, Vivaldi İlkbahar, Ateş Kuşu) konu kısmen ya da tamamen dışarıda kalıyor. Çözüm: tablo başına odak değeri.
- **Dinleme Yolları, 1.8'in yeni özelliği: kod hazır** (dal `feature/1.8`, 19 Aralık). Sekiz yol, 46 adım, TR/EN/DE; içerik `content/paths/`, uygulama sunucudan alıyor (`GET /v1/paths`). Kararlar `design/listening-paths/DECISIONS-13-Dec.md` ve `DECISIONS-19-Dec.md`'de (commit edilmedi). Hazır olanlar: tam ekran akış, Premium kapısı, hesapla eşitleme, 20:00 bildirimi (ilk "Dinledim"den sonra sorulur, üç gün dinlenmezse susar), "İlk hafta" kapsülü (yeniye 7, güncelleyene 3 gün), panelde "Dinleme Yolları" ve "Yol yol" bölümleri, paywall'da yeni satır. Eşitleme, bildirime dokunma ve panel simülatörde ve dev sunucuda denendi; gerçek telefonda denenmedi.
  - Sunucu tarafı 19 Aralık'ta `main`'e çıktı (migration 0029, `GET /v1/paths`, eşitleme, yeni olay türleri, panel). 1.8 gönderilebilir; eski uygulamalarda değişiklik yok.
  - Yol metinleri ve bölüm seçimleri onaylandı (Oytun telefonda dinledi, 19 Aralık).
  - **[Claude]** Bildirimdeki tablo küçük resmini gerçek telefonda kontrol etmek (simülatör çizmiyor).
  - **[Claude]** Yollardaki 10 eser henüz takvimde yok, tabloları sunucudan geliyor; 10 Ocak takvim eklemesine alınsın: bach-brandenburg-concerto-3, tchaikovsky-swan-lake, beethoven-string-quartet-16, beethoven-missa-solemnis, haydn-symphony-104, haydn-string-quartet-op-76-3, borodin-string-quartet-2, shostakovich-string-quartet-8, wagner-tristan-prelude-and-liebestod, elgar-serenade-for-strings.
- **İtalyanca dil desteği (karar: Oytun, 19 Aralık; sürüm 1.9):** Türkçe, İngilizce ve Almancadan sonra dördüncü dil, iOS ve Android'de. Yol Almancadaki gibi (1.6): önce sunucu ve içerik, sonra uygulama, en son mağaza.
  - **[Oytun]** Metinleri ana dili İtalyanca olan birinin okuyup okumayacağı.
  - **[Claude]** İçerik: 223 eser, 157 terim, besteci ve tablo bilgileri, quiz, Serüven, Dinleme Yolları (dil başına kabaca yarım milyon kelime; dalgalar hâlinde). Başlamadan `project_information.md`'deki Almanca rehberi gibi bir İtalyanca yazım rehberi: hitap biçimi, eser ve tonalite adları. Tempo ve form terimleri zaten İtalyanca olduğu için sözlükte kelimeyi değil müzikteki anlamını anlatmalı.
  - **[Claude]** Kod: sunucuda `it` dili (migration), iOS ve Android arayüz metinleri, bildirimler, widget, e-postalar, panelden gönderilen mesajlarda dil seçimi. Eski sürümler etkilenmemeli.
  - **[Claude]** Mağaza ve hukuk: App Store ve Google Play sayfası, ekran görüntüleri, gizlilik politikası, koşullar, künye, destek ve tanıtım sayfası.
- **Sonraki büyük özellikler (araştırma `design/next-feature/index.html`, https://claude.ai/artifact/MyK2DXW7UJzFbszbhBb5WR):** 1.9 = İtalyanca (yukarıda); karşılamada yol seçimine 1.9'a gelince yeniden bakılacak (Oytun, 19 Aralık); 2.0 = Dinleme Defteri ve Aralık 2027 yıl özeti. Kısa dinleme iptal (19 Aralık).
- **1.8, şifresiz hesapta e-posta değiştirme: hazır** (dal `feature/1.8`). Apple ile açılan ve şifresi olmayan hesap adresini değiştirebiliyor: yeni adrese gelen kod yeterli, eski adrese bilgi mesajı gider. Kalan sınır: Android'de önce Google ile ikinci bir hesap açıldıysa adres `email_taken` olduğu için taşınamıyor.
- **[Claude] "Dinledim" eser sayfasında:** Yollar kararlarında sonraki küçük iş olarak ayrıldı.
- **[Claude] Besteci imzaları:** eksik 8 besteci (Şostakoviç, Grieg, Sibelius, Barber, Borodin, Vaughan Williams, Rodrigo, Musorgski) ve 18 Kasım'dan sonra gelen besteciler. Süreç: yeni besteciler biriktirilir, doğum günü yaklaşanlar önce, 2–3 haftada bir çıkan sürüme eklenir.
- **[Claude] Paylaşım:** kart, tuvaldeki "≈ 4:30" yerine farklı bir durak seçebiliyor (EN/TR uzunluk farkı); gerekirse `share_stop` içerik alanı. OG görseli şimdilik widget JPEG'i (eser başına 1200×630 değil). Paylaşım için analitik olayı yok.
- **[Claude] `wind-concerto` görseli:** içerik taşınırken `BrowseArt.formImage[.concerto]` (şimdi `haydn-trumpet-concerto`) "Diğer konçertolar"da kalan bir eserin tablosuna çevrilmeli; bu kısım build ister.
- **[Claude] Solo piyano eserleri:** ertelendi, çünkü `piano` türü yok; eklemek uygulama güncellemesi ister.
- **VoiceOver'ın cihazda denenmesi:** ertelendi; kod hazır.

### Android

- **[Oytun]** Kapalı test açık, ama 16 Aralık'ta katılan 0 kişi (listede 2 adres). Listeye 12+ adres eklenmeli ve katılım bağlantısı paylaşılmalı: https://play.google.com/apps/testing/co.dailyclassical.app . Herkes listedeki Google hesabıyla katılmalı. Production başvurusu için en az 12 kişi 14 gün kesintisiz katılmış olmalı.
- **[Oytun]** 0.2.3 widget'ını gerçek telefonda denemek: ekleme, boyut değiştirme, köşeler, gece yarısı geçişi. Yalnız Android 17 emülatöründe denendi; Samsung/Xiaomi ana ekranları ve Android 11 ve öncesi (köşeleri uygulama yuvarlıyor) denenmedi.
- **[Claude]** 0.2.2'de denenmeyenler: Serüven'den farklı bir esere giden bağlantı, koyu mod. Mozart 40'la yeniden üretilen Play ekran görüntüsü 01 (`design/android/play/out/*/01.png`) yüklenmedi.
- **[Claude] Panel hedeflemesine uyum (Oytun, 17 Aralık): herkese açık ilk Android sürümünün koşulu; iş kapalı test bittikten sonra başlar.** Bugün Android uygulaması kullanım sayısı göndermiyor, push ve uygulama içi kart almıyor; panelin kitlesinde hiç görünmüyor. Sırayla:
  1. **Kullanım sayıları:** iOS `Analytics.swift`'in karşılığı, `POST /v1/events` (rastgele kurulum kimliği, açılan günler, eser açılışları, Spotify dokunuşları, quiz, Serüven). Sunucuya platform bilgisi eklenir (`app_installs.platform`) ki panel iOS ve Android'i ayırabilsin.
  2. **Uygulama içi kartlar:** `GET /v1/messages` + `POST /v1/messages/:id/event`, iOS'taki kart tasarımı, gösterilenlerin cihazda saklanması. Haftada bir sınırı ve filtreler sunucuda, ek iş istemez. Kartın "en düşük sürüm" alanı platforma göre ayrılmalı (iOS 1.7, Android 0.x).
  3. **Deeplink'ler:** paneldeki bütün `dailyclassical://` adresleri (premium, reminders, quiz, seruven, eser, besteci, dönem, tür).
  4. **Push:** sunucu bugün yalnız APNs konuşuyor. FCM göndericisi, `push_devices`'a platform, token kaydı ve yenilenmesi, Android 13+ bildirim izni, bildirim kanalı, görselli bildirim, geçersiz token temizliği. **[Oytun]** FCM servis hesabı anahtarı Railway'e.
  5. **Paywall sayacı:** Play Billing paywall'ı ile birlikte, iOS'takiyle aynı ekran adları (`PAYWALL_SOURCES`).
  6. **Panel:** kitlede platform seçimi (Hepsi / iOS / Android), kişi sayısında platform kırılımı, Android test cihazı daveti.
  7. **Metinler:** gizlilik politikasına Android paragrafı; **[Oytun]** Play Data safety formunda "App activity" ve "Device or other IDs" güncellenir.
  - Kabul: dört filtre Android test cihazında tek tek denenir, sonra production başvurusu.
- **[Claude] Dinleme Yolları Android'de (19 Aralık kararı):** herkese açık ilk Android sürümünden önce; iOS hâli onaylandıktan sonra başlar.
- **[Claude] Faz 2 (test sürerken):**
  - Play Billing / RevenueCat. Geçici paywall ve yerel test Premium'un yerine geçer; production'dan önce şart (güvenlik A-1).
  - **Google ile giriş: yapıldı; Oytun 18 Aralık'ta Firebase paketiyle gerçek hesapla denedi, çalışıyor.** Sunucu `POST /v1/auth/google` (migration 0028, Railway `GOOGLE_CLIENT_ID`), uygulama 0.2.5. Gmail/Workspace adresi var olan hesaba bağlanır; başka adresle açılmış Google hesabı, aynı adresle doğrulanmış hesabımız varsa şifreyle girişe yönlendirilir. Google Cloud projesi `dailyclassical-e1d3c`: bir Web, dört Android istemcisi (Play anahtarı, kuantum sonrası, önceki, yükleme anahtarı). Debug ve preview build'lerinin istemcisi bilerek yok. 0.2.5 kapalı teste ayrıca gönderilmeyecek (Oytun, 18 Aralık); sıradaki Play sürümüyle gider. **[Oytun]** O sürümde Play'den kurulan uygulamayla bir kez daha denemek (Play paketi başka anahtarla imzalanıyor).
  - Web üzerinden Apple ile giriş: yapılmayacak (Oytun, 18 Aralık). E-postasını gizleyen iPhone kullanıcısı adresini iPhone'da değiştirip Android'de o adresle girer. Şifresiz hesapta bu 1.8 ile mümkün olacak.
  - FCM push: "Panel hedeflemesine uyum"un 4. adımı; SHA-1 parmak izleri Firebase'e.
  - Paylaşım ve doğum günü.
- **[Claude]** Gizlilik politikasına Android paragrafı (Oytun 13 Aralık'ta "sonra" dedi).
- **[Oytun]** Play Billing gelince IARC'deki "dijital ürün" cevabı güncellenmeli.
- **[Oytun]** Play'de satıcı (trader) durumu beyanı, Şubat 2027'ye kadar.
- **Production önkoşulları:** 12 × 14 gün kapalı test, Google ile giriş (Play'den kurulan sürümde denenmiş), panel hedeflemesine uyum, Play Billing, güvenlik bölümündeki A-1–A-7.

### Backend ve admin

- **Timings sekmesi (yayında, 19 Aralık):** durakların kulakla zamanlanması panelde, telefona uygun. Süreler `piece_timings` tablosunda bekler (migration 0030), uygulamaya ancak Claude kontrol edip içeriğe işleyince gider; `GET /v1/timings` bunları anahtarla verir. Yeni eserde ve değişen referans kayıtta `content/research/spotify-tracks.py` çalıştırılır.
  - **[Oytun]** Railway'e `TIMINGS_TOKEN` değişkeni eklenecek; eklenene kadar `/v1/timings` 404 döner, panel yine çalışır.
- **Panel hedeflemesi (yayında, 17 Aralık):** nasıl çalıştığı:
  - **Dört filtre:** yeni indirenler (son n gün; push ve kart), uzun süredir açmayanlar (n gündür; yalnız push), bildirimi açık olmayanlar (yalnız kart), çok okuyanlar (n günde en az x farklı eser; push ve kart). "Kime" seçimiyle birlikte çalışır.
  - **Kişi sayısı:** form doldurulurken ve onay penceresinde, dile göre kırılımla. Push'ta gönderimle aynı kural; kartta son 30 günde açanlardan tahmin.
  - **Haftada en fazla bir yeni kart:** sunucuda, bu yüzden yayındaki 1.7'de de geçerli. Test kartları sınırın dışında.
  - Bildirimlerini sonradan Ayarlar'dan kapatanlar "bildirimi açık olmayanlar"a girmez, token'ı geçersizleşene kadar. Premium olup olmadığı yalnız bildirimi açık olanlarda bilinir, kart sayımı bu yüzden yaklaşık.
  - Gizlilik politikası (TR/EN/DE) buna göre güncellendi ve yayında. Hukuki kontrolden geçmedi.
- **[Claude] Hedefleme, sonraki adımlar:** "paywall'ı x kez açanlar" filtresi ve Dashboard'da paywall açılışları (1.8'den sonra veri gelince); kendiliğinden tekrarlanan push ("7 gündür açmayanlar" her gün yeniden); Ayarlar'da davranışa göre mesajları kapatma anahtarı (bugün itiraz yalnız e-postayla).
- **[Claude]** Engage: uygulama içi test kartı (`/admin/messages/inapp/test`) Premium kitle filtresini atlamıyor; Premium test telefonu kartı yalnız "Herkes" kitlesiyle görüyor. Hata, düzeltme onaylanmadı.
- **[Oytun]** Netmera'nın uygulama içi özelliklerinden esinlenen gösterim iyileştirme brief'i. Gelene kadar uygulama içi mantığa dokunulmaz; tek istisna Oytun'un 17 Aralık'ta istediği filtreler ve haftalık sınır. Yukarıdaki hata da brief ile birlikte.
- **[Claude]** Engage'de zamanlanmış kartların başlangıç ve bitiş saatini düzenleme (bugün yalnız Kapat/Arşivle var).
- **Kullanıcı sayısı artınca:** kaldırma/kayıp analitiği (App Store Connect "Deletions", APNs'te geçersiz olan token'ları silmek yerine işaretlemek, "30+ gündür pasif" kutusu).

### İçerik

- **[Oytun] Kulakla zamanlama yeniden başladı (19 Aralık):** dinlediği günlerde eserin duraklarını panelin Timings sekmesinde işaretliyor (19 Aralık'tan beri; eski Durak Zamanlayıcı sayfasının yerini aldı), hedef günün eserini bir gün önceden bitirmek. **[Claude]** "Zamanladım" denince tamamlananları `pull-timings.py` ile çekip süreleri üç dile işleyip yayına alıyor; şüpheli süre yoksa sormadan. Akış `content_status.md` › Kulakla zamanlama. Zamanlanan: 9 / 223.
- **[Claude] 10 Ocak'a kadar takvim eklemesi** (26 Ocak'tan itibaren, ~4 hafta; Oytun'un onayıyla):
  - 12b partisinin takvim dışı 5 eseri: R. Strauss piyano dörtlüsü ve *Sinfonia domestica*, Erkin 2. Senfoni, Schmidt 4. Senfoni, Saint-Saëns 2. Piyano Konçertosu. Schmidt'in eseri takvime girince doğum günü "12-22" geri yazılır.
  - Doğum günleri: Lalo *Symphonie espagnole* 27 Ocak'ta ya da önce; Corelli 17 Şubat'tan önce; Erkin Keman Konçertosu 14 Mart'ta; Bartók 25 Mart'tan önce.
  - Mozart Requiem (14 bölüm): önce Engage › Sürümler'de 1.3.1 öncesi sürümlerin payına bakılır. Op. 131: IV. bölüm zamanlaması zayıf, sonraya.
- **[Claude] Quiz soruları:** yeni eserlerin eser soruları takvim eklemesiyle aynı partide yazılır. Katalogdaki 223 eserin hepsinde eser sorusu var (12b'nin 6 eseri 15 Aralık'ta eklendi).
- **[Claude] `wind-concerto` taşınması (1.6 yaygınlaşınca):** `mozart-oboe-concerto`, `mozart-clarinet-concerto`, `mozart-horn-concerto-4`, `haydn-trumpet-concerto`, `albinoni-concerto-op-7-3` dosyalarında (en/tr/de, 15 dosya) `form: concerto` → `form: wind-concerto`, sonra `npm run content:build` ve yayın. `mozart-flute-and-harp-concerto` şimdilik `concerto`. Eski sürümler bilinmeyen türü `.other` okur.
- **[Oytun]** Serüven 4. dalganın TR/DE başlıkları (`content/seruven/tools/titles.yaml`).
- **Açık doğrulamalar:**
  - Erkin: 2. Senfoni prömiyeri tek kaynağa dayanıyor; Keman Konçertosu prömiyeri 1948 mi 1949 mu.
  - *Sinfonia domestica* prömiyer tarihi: 21 mi 31 Mart mı.
- **[Oytun + Claude] Beethoven 9 finali:** Spotify'da iki parça (6:26 + 17:35); durakların bölüm toplamına mı ikinci parçaya göre mi gösterileceği karar bekliyor.
- **[Claude] Mozart 41 tablosu:** Hubert Robert, *Dikilitaş* yalnız 1952 px; daha büyük kaynak bulunursa değişir.
- **[Oytun] Türkçe native okuma:** içerik ve arayüz metinleri. Mağaza görseli 2, açıklama ve tanıtım sayfasındaki "zamansız bir kayda göre" (EN "timed to a great recording"); bilinçli değilse "seçkin bir kayda göre".
- **[Oytun] Resmi Spotify logosu:** butonlar yalnız metin olduğu için gerekmeyebilir; bilinçli bir karar verilmeli.

### Pazarlama ve reklam

- **[Claude] Dalga reklamlarını izlemek:** TR-6 "Dalga" ve EN-6 "Wave" 15 Aralık'ta yayına gönderildi (bütçe aynı; Meta incelemesinde). 22 Aralık'a kadar hiçbir şeye dokunulmaz; sonra eski TR-1 / EN-1 ile kurulum başına maliyet karşılaştırılır. Kaynak `design/app-store/round4/set2` (commit edilmedi), tuval https://claude.ai/artifact/S4xTUEMs15W8Wqjg1CgLyn.
- **[Claude] Claude iPhone KPI widget'ı:** canlı veri bağlantısı yayında (`https://www.dailyclassical.co/mcp`, salt okunur, 58b265b). Kalan: widget'ı (`design/claude-widget`, commit edilmedi) bağlantıya geçirip Oytun'un telefonu için yayınlamak. Ayrıntı `project_information.md` §2.
- **[Oytun + Claude] Ay sonu reklam değerlendirmesi:** TR/EN reklam setleri 1 Ocak 2027 00:00'da bitiyor, uzatmak Oytun'un kararı. Figure öne çıkarmasının sonuçları (profil ziyareti, ASC'de İngilizce ülkeler).
- **Coda:** kalan push'lar 18 Aralık 20:00 ve 30 Aralık 20:00 ("Yarın son gün"); uygulama içi kartlar 31 Aralık 23:59'a kadar. **[Claude]** RevenueCat'te CODA26 satışlarını izlemek; 31 Aralık'tan sonra Instagram profil bağlantısını kaldırmak ve `/coda`'yı `/app`'e yönlendirmeyi düşünmek.
- **[Claude] Instagram:** 6. hafta (21–27 Aralık) gönderi ve hikâyeleri (Fable tasarlar, artifact'te onay, Business Suite'te planlama); biten haftalar `marketing/instagram/archive/` altına taşınır.

### App Store / App Store Connect

- **[Oytun] Ödemeler:** Ekim (1.413,02 TRY) ve Kasım (5.302,35 TRY + 25,88 USD) bakiyeleri "Balance Carried Forward"; hiç ödeme yapılmadı. Şüphe: TRY gelirleri bir banka hesabına atanmamıştı. 11 Aralık'ta USD hesabı eklendi ve Apple Finance'e soruldu (Case-ID 24079824). Gerçek cevap bekleniyor; Oytun iletecek.
- **iPhone Duo görselleri:** Nisan 2027'den itibaren iOS 27.1+ SDK'yla her gönderimde zorunlu (`design/app-store/render-duo.sh`).

### Hukuk ve uyum

- **[Oytun]** GitHub deposunun görünürlüğü (bugün herkese açık): gizliye alma kararı. Önce Railway bağlantısı ve GitHub Actions kotası kontrol edilir.
- **[Claude]** Gizlilik politikası (EN/TR/DE): Android paragrafı eklenmeli (quiz ve Serüven sayıları 17 Aralık'ta eklendi).
- **[Oytun]** Kullanım koşulları ve gizlilik metinlerinin avukat ya da KVKK danışmanınca okunması.
- Hesap silme e-postası (F12), RevenueCat kaydı ve saklama süreleri (F16): güvenlik bölümünde. Android gizlilik paragrafı ve satıcı beyanı: Android'de.

### Altyapı

- **[Oytun] Neon harcama sınırı:** Billing › Spending limit. "Yalnız e-posta uyarısı" seçilmeli; "projeleri durdur" seçilirse sınır dolunca uygulama yine kapanır.
- **[Claude] Kesinti uyarısı:** `/health` 500 verince haber veren bir izleme yok; 18 Aralık'taki kesintiyi Oytun fark etti.
- **[Claude] Görselleri R2/CDN'e taşımak (ertelendi, Oytun 9 Kasım):** görseller `backend/public/images`'ta, her deploy'la birlikte. Hedef R2 (ya da S3) + CDN, `ASSETS_BASE_URL` hazır. Erken yapmayı gerektirecek işaretler: deploy'un belirgin uzaması, repo boyutunun GitHub sınırlarına yaklaşması, görsel trafiğinin Railway faturasında öne çıkması.
- **[Oytun]** Sandbox'ta kalanlar: RevenueCat › Customers'ta işlemin görünmesi; uygulamayı silip kurunca "Satın alımları geri yükle".
- **[Oytun + Claude]** Widget, Release build'de: gece yarısı yeni güne geçiyor ve uygulama açılmadan yeni eseri gösteriyor mu.
- Higgsfield: 13 Aralık'ta 8 kredi kaldı, aylık yenileniyor (210/ay); yeni illüstrasyon işleri buna göre planlanır.

## Güvenlik denetimi (14 Aralık 2026)

İlk güvenlik incelemesi: kod okuma, canlı test yok. Kontrol listesi: OWASP API Top 10 ve OWASP MASVS v2. Raporlar git'e girmiyor; Mac'te `design/security-audit-14-dec/` klasöründe duruyor (`backend.md`, `ios.md`, `android.md`). Her raporda şunlar var: saldırı senaryosu, ilgili kod satırları, düzeltme ve kontrol listesi. Aşağıdaki kimlikler raporlardaki kimlikler. Kritik bulgu ve koda girmiş gizli anahtar yok.

**Backend:** F1–F6 14 Aralık'ta düzeltildi ve yayında (d3b7ab2, 45877d3, 1a81b3b, a6ee8e3; migration 0026, yalnız sütun ekler).
- F1'in uygulama tarafı: iOS 1.8 dalında hazır; Android 0.2.4 ile Firebase'de. Gerçek bir kayıtla henüz denenmedi.
- F11'in kalan kısmı: `/pieces/:id` takvim dışı yayımlı eserleri döndürüyor; karar verilecek.

Kalanlar:
- F7: Sign in with Apple'da nonce yok. Aşağıdaki iOS L3 ile birlikte yapılacak.
- F8: Admin panelinde CSP yok; CSRF'e karşı yalnızca SameSite=Lax var.
- F9: Admin oturumu 90 gün sürüyor ve iptal edilemiyor. Uygulama oturumu, admin oturumu ve kod hash'i aynı `JWT_SECRET` ile yapılıyor.
- F10/F11: Premium içerik ve henüz yayınlanmamış içerik sunucudan okunabiliyor. F11'in tarih kısmı F4 ile kapandı. `/pieces/:id` için karar verilecek.
- F12: E-postayla hesap silme talebinde gönderen adresi sahte olabilir. Silmeden önce o adrese bir onay bağlantısı gönderilmeli.
- F13: Admin girişinin yanıt süresi, adresin admin adresi olup olmadığını ele veriyor.
- F14: Şifre hash'inde scrypt maliyeti düşük.
- F15: İstemcinin bildirdiği sayılar (olaylar, push açılışları) sahte gönderilebilir ve admin istatistiklerini bozabilir.
- F16: Hesap silinince bazı veriler kalıyor: RevenueCat müşteri kaydı ve olayları (KVKK), reklam postback'lerinin saklama süresi sınırsız, Apple refresh token'ı şifresiz saklanıyor.
- F17: kapandı (14 Aralık). `NODE_ENV=production` Railway'de tanımlı; istemci IP'si artık önce Railway'in belgelediği `X-Real-IP`'den okunuyor, `X-Forwarded-For` yalnız yedek.
- F18: CI action'ları commit SHA'sına sabitlenmemiş; iş akışlarında `permissions:` tanımı yok.

**iOS:** sonraki sürümler için; hangilerinin yapılacağına Oytun karar verecek.
- M2 (Meta SDK onayı): 1.8 dalında yapıldı, ayrıntısı "Sıradaki iOS sürümü" bölümünde.
- M1: `dailyclassical://piece/<id>` linki kilit kontrolü yapmadan eseri açıyor. Bağlantı açılınca kilitli eserde ödeme ekranı çıkmalı (`RootView.swift:84-88`). Sunucu tarafı F4/F11 ile kısmen kapandı.
- L1: Premium kontrolü yalnızca uygulamada yapılıyor. Uygulama paketi tüm katalogu (takvimde olmayanlar dahil) içeriyor ve cihazın tarihi değiştirilerek başka günlerin eseri açılabiliyor. İçerik uygulaması için kabul edilebilir; bilinçli bir karar olarak kayda geçsin.
- L2: Çıkış yapınca sunucudaki oturum token'ı geçerli kalıyor (180 gün). "Her yerden çıkış" ve token sürümü eklenecek; hesap silinince ya da şifre değişince eski oturumlar kapanacak. Bu iş backend'i de kapsıyor.
- L3: Sign in with Apple'da nonce yok (F7 ile birlikte).
- L4: Keychain'deki token için `ThisDeviceOnly` kullanılmıyor; uygulama silinip yeniden kurulunca oturum açık kalıyor.
- L5: `/v1/me` ve `/v1/favourites` yanıtlarında `no-store` yok, ayrıca çıkışta URL önbelleği temizlenmiyor.
- L6: Hesap silinince RevenueCat'teki müşteri kaydı kalıyor (F16 ile aynı konu).
- L7: SDK sürümleri sabitlenmemiş ve `Package.resolved` commit edilmemiş.
- I1: Yerel ağ için HTTP istisnası Release build'de de var.
- I2: `test-device` linki onay istemeden çalışıyor.
- I3: Analitik kurulum kimliğinin hesaba bağlandığı belgelenmemiş.

**Android:** production'dan önce yapılacaklar.
- **A-1 (yüksek, production'ı engeller):** Test Premium'un açılması her release build'inde var. Çözüm: `BuildConfig.TEST_PREMIUM` bayrağı varsayılan olarak kapalı olsun; `-Pdc.track=production` ile derlenirken bayrak açıksa derleme dursun; bayrak kapalıyken kayıtlı `testPremium` anahtarı silinsin. Play Billing gelince bu yol tamamen kaldırılacak.
- A-2: Premium kontrolü yalnızca uygulamada yapılıyor (iOS L1 ile aynı karar).
- A-3: `dailyclassical://piece/<id>` linki kilit kontrolü yapmıyor ve id doğrulanmıyor. id doğrulanmalı ve bağlantıyı işleyen kodda kilit kontrolü yapılmalı.
- A-4: `allowBackup="true"` ve yedeklemeden hariç tutma kuralı yok. `entitlements` dosyası yedekten hariç tutulmalı.
- A-5: Çıkış yalnızca cihazda (iOS L2 ile aynı).
- A-6: Hesap silme ve kilit açma düğmelerinde tapjacking koruması yok (Android 9–11).
- A-7: Debug ve release build'ler aynı production API'ye bağlanıyor.

## Kararlar ve kurallar

**Yayın ve App Store Connect**
- Gönderimdeki öğe kilitlidir: düzeltmek için gönderimden çıkar, düzelt, hepsini **Add for Review** ile aynı taslağa ekleyip birlikte gönder. Yeni IAP yerelleştirmeleri de uygulamayla birlikte incelemeye eklenir. Ürün silinmez (Product ID bir daha kullanılamaz). Kaynak: 21, 23, 27 Ekim retleri (2.1(b), 3.1.2(c), 2.3.2).
- Ödeme ekranı: deneme hiçbir zaman fiyattan büyük yazılmaz, butonda "ücretsiz" geçmez. Reklam ve abonelik ifadeleri de bu kurala uyar. Aynı tanıtım görseli iki üründe kullanılmaz.
- Mağaza ekran görüntüleri yalnız 6,3 inç yuvasında; 6,9 inç yuvası bilerek boş (oradaki tek görsel her şeyi bozar). Build numarası her yüklemede artar (sıradaki: 18).
- Archive'dan önce `npm run images` + `npm run images:widget`: yeni takvim eserlerinin tabloları uygulamaya ve widget'a gömülür.
- Railway: `LATEST_APP_VERSION` bir kez güncelleme önerir, `MIN_APP_VERSION` zorunlu ekran gösterir (normalde boş); her yeni sürüm yayınlanınca `LATEST_APP_VERSION` güncellenir. `QUIZ_LAUNCH_DATE` quiz #1'in günü (2026-12-14). Değişkenden sonra "Apply changes".
- Push yalnız Production APNs anahtarıyla gider: TestFlight, Ad Hoc ve App Store build'leri; Xcode build'leri değil.

**İçerik**
- `main`'e içerik push'u `content-publish` GitHub Action'ını çalıştırır ve production veritabanını doldurur. Push'tan önce `npm test` (yalnız `content:build` yetmez).
- Takvim yalnız sondan eklenir; geçmiş günler asla değişmez, yalnız gelecek günler kaydırılabilir. En az 14 gün ileri dolu olmalı (bildirimler 14 gün ileriyi adlandırır); eklemeler ayda bir, ~10'una kadar, ~4 haftalık.
- Doğum günü yalnız eseri yarına kadar takvimde olan besteci için gösterilir (sunucu, 1df155f). Doğum günü kutlansın isteniyorsa eser o güne ya da önceye konur.
- Günlük quiz: her günün ilk soruları o günün eserinden; en az 30 günlük quiz hazırda olmalı. Seçenekleri uygulama karıştırır (kaynakta doğru cevap çoğunlukla ilk sırada).
- Yeni içerik partileri kayıt odaklı: Oytun eserleri ve sevdiği Spotify albümlerini verir; brief, ~3 eserlik gruplar halinde agent'lar, `merge-drafts.py`, görseller, `content:build`, fixture'lar. 12b'den beri partiler en/tr/de birlikte yazılır.
- Almanca: "Sie" hitabı, İngilizceden çevrilir (aynı olgu, durak ve süre); kalite kapısı Claude (kurallar `project_information.md` §6).
- Arayüz dizgileri `ios/strings/*.json`'a eklenir, doğrudan `Localizable.xcstrings`'e değil (yeniden üretimde silinir).
- Bir görsel kullanılmadan önce deploy edilir; telefon başarısız yüklemeyi önbellekte tutar, düzeltmede yeni dosya adı ya da `?v=`.
- Serüven'deki "Şimdi dinle" kartı eseri yayımlanana kadar gizli. Hassas konular kalır, dikkatle anlatılır.

**Ürün ve ton**
- Uygulama "siz" der; quiz ekranları ve quiz bildirimi "sen" (DE "du"). TR push metinleri "siz".
- Rozet ve oyunlaştırma yok; tek istisna quiz'in yumuşak serisi (Tur 4'ten beri dondurma hakkı yok, kaçan gün seriyi sıfırlar). Maskot, paylaşım kartı ve quiz arşivi Tur 4'te (13 Aralık) çıkarıldı.
- Premium kontrolü uygulamada yapılır; içerik uygulaması için kabul edilebilir (güvenlik L1/A-2, bilinçli karar).
- Live Activity (kilit ekranı rehberi) bırakıldı (13 Aralık); `proto/live-guide` dalı olduğu gibi duruyor.
- Öne çıkarılma (featuring) başvurusu yapılmayacak (9 Kasım). PostHog yok; sayaç cevaplayamadığı bir soru çıkarsa yeniden bakılır.

**Reklam ve pazarlama**
- Para harcatan her adım (yayına alma, bütçe, öne çıkarma) Oytun'un açık onayıyla. Ödeme yöntemi ve girişler Oytun'da.
- Meta'da her düzenleme öğrenmeyi sıfırlayabilir: düzenlemeler tek seferde toplanır, sonra ~7 gün dokunulmaz. Yeni uygulama kampanyası teslimata ~1 günde başlayabilir; yeniden kurmadan önce o günün harcamasına bakılır. Yeni kampanya SKAN ayarından sonra kurulur ya da çalışan bir kampanyadan kopyalanır.
- Ads Manager: oluşturma sihirbazı her reklama "İlgili medya"yı sessizce geri ekler, her seferinde silinir. Seçerek yayın için editörü kapatıp üst çubuktaki "Gözden Geçir ve Yayınla" listesi kullanılır.
- Öne çıkarma Business Suite'ten (Instagram uygulaması iOS uygulama içi satın alma ücreti ekliyor). Lisanslı müzikli reel öne çıkarılamaz.
- Kampanya bağlantıları: `https://apps.apple.com/app/apple-store/id6820556910?pt=129257819&ct=<etiket>&mt=8` (`ct` serbest, en fazla 30 karakter). Kullanılanlar: `ig-bio`, `ig-story-tr`, `ig-story-en`, `ig-post-tr`, `ig-post-en`, `site`, `youtube-de`. Ayrıca `dailyclassical.co/app` ve `/coda` sayılan yönlendirmeler (UTM'li, panelde).
- Instagram: yalnız takvimdeki eserler; reel en az 30 sn; hikâyelerde olabildiğince az yazı; doğum günü hediyesi ("bütün eserleri bugün açık") bestecinin tek eseri yayındayken duyurulmaz. Gönderi tasarımı Fable'da, artifact'te onaydan sonra planlanır.

**Altyapı**
- Sırlar (veritabanı adresleri, anahtarlar, token'lar, `.p8`) repoya, commit'e ya da sohbete girmez.
- Kök alan adı Cloudflare'de; `dailyclassical.co` Cloudflare Worker `dailyclassical-apex` ile çalışıyor (Railway planı üçüncü özel alan adına izin vermiyor). hello@ Cloudflare Email Routing ile Oytun'a gelir.
- Railway logları Chrome'dan okunur (proje › DailyClassical › Deployments › View logs); railway CLI yok.
- Dokümanlar `project-knowledge/`'daki dosyalarda tutulur; yeni doküman açılmaz. Ajanların çalışma kuralları kökteki `CLAUDE.md`'de.

## Reklam

**Hesaplar:** Meta Business portföyü "Oytun Bolukbasi" (548834825812965), reklam hesabı DailyClassical (1879665749888643, TRY, İstanbul). Facebook Sayfası DailyClassical ↔ Instagram @dailyclassical.co. Meta for Developers uygulaması DailyClassical (App ID 1661415735766563, Live). Meta SDK 1.2'den beri uygulamada, sınırlı modda (ATT yok, IDFA yok); 1.8'den itibaren yalnız ATT izniyle başlıyor. Apple Ads (Advanced) ve Google Ads hesapları duruyor.

**Açık kampanyalar (15 Aralık):**
- Meta "DailyClassical TR - Yükleme 2", reklam seti "TR - Instagram 2" (Türkiye): ₺250/gün, TR-1 "Her gün bir eser" ve TR-6 "Dalga". Bitiş 1 Ocak 2027 00:00. En düşük iOS 26.0.
- Meta "DailyClassical EN - Install", reklam seti "EN - Instagram" (Avrupa, ABD, Kanada, Yeni Zelanda; TR, DE, AT, CH hariç; Avustralya reklamveren doğrulaması yüzünden 6 Aralık'ta çıkarıldı): ₺250/gün, EN-1 "One piece a day" ve EN-6 "Wave". Bitiş 1 Ocak 2027 00:00. En düşük iOS 26.0.
- Instagram öne çıkarma, EN "Figure" reel'i (Bach Prelude): profil ziyareti hedefi, kitle "EN - Klassik 35+ kadın" (ABD, BK, Kanada, Avustralya, Yeni Zelanda, İrlanda; Advantage+ kitle açık), ₺200/gün × 17 gün, 31 Aralık'a kadar (₺3.400 + KDV).
- Durdurulmuş: DE (DACH görsel, DE video), Google Ads "DailyClassical DE - YouTube Video", Apple Ads "DC Search - TR" ve "DC Search - UK" (30 günde ~$43, 11 kurulum).

**Ölçüm:**
- Meta Ads Manager: kampanya başına yükleme (SKAdNetwork, Meta'nın modellemesiyle). SKAN şeması: Facebook SDK yöntemi; hassas 1 etkinleştirme, 10 eğitim, 20 içerik; kaba düşük = etkinleştirme + eğitim, orta = içerik.
- Admin › Reklamdan gelen indirmeler: Apple'ın rapor kopyaları (kök alan adına gelir), 1–3 gün gecikmeli.
- App Store Connect › Analytics › Campaigns: `ct` etiketine göre kesin indirme; ülke kırılımı (DACH Meta'da AB onayı yüzünden eksik görünür).
- RevenueCat: ülke ve ürün bazında gelir (webhook `/v1/webhooks/revenuecat`); admin'deki Premium kutusu Lifetime ve aktif aylık olarak ayrı, Apple iadeleri düşülmüş.

**Dersler (15 Kasım – 11 Aralık):**
- Neredeyse bütün kurulumları "Her gün bir eser" / "One piece a day" getirdi; diğer görseller, 4:30 kancası ve sessiz video reklamlar geride kaldı.
- 11 Aralık hesabı: toplam harcama ≈ ₺25.500 (Meta ≈ ₺22.450 KDV dahil, Google ≈ ₺880, Apple ~$43), RevenueCat net gelir ≈ ₺11.570 → ROAS ≈ 0,45. Pazar bazında TR ≈ 0,9, EN ≈ 0,5, DE 0. Senaryo B'ye (TR ağırlıklı, düşük bütçe) geçildi.
- DACH'ta CPM TR/EN'in 7–10 katı (₺270–470); tıklama oranı (~%1,2–1,3) normal, kurulum yok denecek kadar az. YouTube (CPV ₺0,52) kurulum getirmedi.
- EN'de dil filtresi Avrupa'yı dışarıda bırakıyordu (Avrupa'da İngilizce arayüz az); dil kısıtı yok, konumla hedeflenir.
- Advantage+ uygulama kampanyalarında yerleşim hariç tutulamıyor (hesap düzeyinde yalnız Audience Network, Marketplace, sağ sütun; hepsi hariç). TR harcamasının ~%89'u Instagram.
- Reels uzun ekranlarda kenarlardan ~%9 kırpar: 9:16 videoda yazılar ortadaki ~800 px'te. Eski video reklamlardaki "114 eser · 36 besteci" sahnesi güncel değil; video yeniden açılırsa yenilenir.

## Test notları

- **iOS `StoreTests`:** `pricesAndMonthlyTrialLoad` ara sıra düşüyor (simülatör mağaza ülkesini geç değiştiriyor, fiyat dolar geliyor); yeniden koşturunca geçer.
- **Debug build:** Premium açık (`EntitlementStore.debugUnlock`), içerik uygulamaya gömülü fixture'lardan (`DC_USE_API=1` ile API'den); giriş ve favoriler production API'ye gider. Release/TestFlight StoreKit/RevenueCat ve production API kullanır.
- **Telefonda yerel API'yle test:** `-configuration Release` ve `API_BASE_URL=http:/$()/MacBook-Pro.local:3101`; çıktı `build-device/Build/Products/Release-iphoneos`; yükleme `xcrun devicectl device install app`. `.claude/launch.json` "api" yapılandırması yerel API'yi açar.
- **Push testi:** yalnız Ad Hoc (ExportOptions `release-testing` + devicectl), TestFlight ya da App Store build'inde. Test listesi `project-knowledge/push-test-plan.md`.
- **Ayarlar › Test:** Xcode build'lerinde görünür; TestFlight'ta Hakkında › Sürüm'e 7 dokunuş. Bildirim, doğum günü (en fazla üç besteci), bekleyen hatırlatmalar (✓/✗ görsel), yarının hatırlatmasını 1 dakikada gönderme, widget tanıtımı, örnek çökme raporu. Başlatma argümanları: `-shotRatePrompt YES`, `-shotWidgetTip YES`, `-shotSheet auth:signIn`, `-debugTrialDays 3`, `-debugPremium NO`; AB onay ekranı için `-adAttribution.forceOptIn YES -adAttribution.consent none`.
- **Test cihazı ve bütün katalog:** cihaz Engage'den e-postayla davet edilir (`push_test_devices`); "Tüm katalogu göster" yalnız doğrulanmış test cihazında `/v1/catalogue`'dan okur (diğerlerine 403 `not_test_device`). Yeni parti görmek için build gerekmez, içerik yayını yeter. Oytun'un iPhone'u test cihazı.
- **Uygulama içi kartlar:** cihaz başına bir kez (UserDefaults `inApp.seen`), açılış başına bir kart; yeni kart kimliği aynı kişiye yeniden gösterilir.
- **Premium test hesabı:** `premium-test@dailyclassical.co`; şifresi git'e girmeyen `backend/test-accounts.local.md`'de. `npm run test-user` `.env`'deki son `DATABASE_URL`'i (dev) kullanır; production için adres açıkça verilir. Hediye Premium: `users.comp_premium_until` (uzak tarih = ömür boyu).
- **Simülatörler:** iPhone 17 Pro Max ve iPhone 18 Pro, iOS 27.0; iOS 27.1 simülatörü yalnız iPhone Duo. iOS 27 simülatörü bildirim küçük resmini hiç göstermez: bildirim görselleri cihazda denenir. Duo'yu 1 ve birkaç günlük takvimle de dene (tek günle donma hatası olmuştu).
- **Xcode:** "Failed to Use Accounts" hatasında Oytun Xcode › Settings › Accounts'ta yeniden giriş yapar.
- **Android:** `preview` build türü (küçültülmüş, debug imzalı, `.preview` son eki) telefona yüklemek için. Debug uygulama production API'ye bağlı: emülatörden hesap açılmaz, giriş denenmez. Mağaza görüntüsü için debug `--es shotDay YYYY-MM-DD`. Emülatör AVD `Pixel_DC`.
- Telefondaki "Ömür boyu" Xcode'un yerel StoreKit ortamındaki test satın almasından; hesaba bağlı değil.

## Yayın geçmişi

- **Panel, 19 Aralık:** Timings sekmesi (durakların kulakla zamanlanması) ve `GET /v1/timings`; uygulamada değişiklik yok.
- **1.8 (18), 19 Aralık'ta incelemeye gönderildi.** Dinleme Yolları (sekiz yol, 46 adım), izleme izni sorusu (ATT), paywall sayacı, widget yerleşimi ve dönem sayfası düzeltmeleri, Apple ile açılan hesaplarda e-posta değiştirme.
- **1.7 (17), 14 Aralık 2026.** Günün Quiz'i, Bestecinin Serüveni (DE "Lebenswege"), Keşfet'te iki kart, ayrı quiz bildirimi; admin Dashboard'da quiz ve Serüven sayaçları. Backend 0b04d4b, içerik 530ad87, iOS 5c1c086.
- **1.6 (16), 5 Aralık.** Almanca (217 eser, 157 terim), AB reklam ölçümü onay ekranı, Impressum ve iletişim formu, test cihazlarına sunucudan bütün katalog, `wind-concerto` türü (dd6cd98 … 74ddcab, b3f95e8).
- **1.5 (15), 28 Kasım.** Ara sekmesinde Keşfet (Besteciler / Dönemler / Türler), uygulama içi "Kod kullan", Keşfet deeplink'leri, hatırlatma görseli düzeltmesi (cfeac78, 6528ef1).
- **1.4 (14), 25 Kasım'da gönderildi, 28 Kasım itibarıyla yayında.** Kendi push ve uygulama içi mesaj sistemimiz (APNs, /admin Engage); OneSignal'lı 1.4 (13) geri çekildi. Besteci sayfasında "DailyClassical'da" büyük harfe çevrilmiyor.
- **1.3.1 (12), 21 Kasım.** Kitaplık/Ayarlar üst esneme ve Ayarlar dönüş sıçraması, hatırlatmada kaybolan tablo, 7'den fazla bölüm için kapsül + liste (b39ea16, 57c6187, 0993b20, 64ce8d9). Build 10 ve 11 kullanılmadı.
- **1.3 (9), 19 Kasım.** Besteci doğum günleri (hediye, 33 imza), paylaşım (müze etiketi kartı), eser başına günlük bildirim, Op. 131 için 7 bölümlü seçici.
- **1.2.1 (8), 18 Kasım.** Apple Ads atıflaması (AdServices token RevenueCat'e).
- **1.2 (7), 14 Kasım.** Meta SDK (sınırlı mod) ve SKAdNetwork olayları.
- **1.1 (5), 13 Kasım** (12 Kasım'da onaylandı). iPhone Duo yeniden tasarımı, widget tanıtımı, e-posta değiştirme, sözlük terimlerinde 44 pt, MetricKit çökme raporları, reklam ölçümü uç noktaları. 1.0.1 (4) gönderilmedi.
- **1.0.0 (3), 9 Kasım.** Dördüncü gönderimde onaylandı. Değerlendirme kartı, anonim sayaç, yalnız takvim eserlerinin görsellerini gömen paketleme. Takvim aynı gün sıfırlandı (gün 0 Çaykovski 6).

## Tamamlananlar (özet)

- **18 Aralık:** Android 0.2.5 (7), Firebase: Google ile giriş (sunucu a821a02, uygulama baf1a27); gizlilik politikasına Google paragrafı (TR/EN/DE).
- **16 Aralık:** Android 0.2.4 (6), Firebase ve Play kapalı test: dönem sayfasındaki besteci sırası kenarda yarım portre gösteriyor (8dfcf8c), kayıt onayında şifre de gidiyor (244811c).
- **16 Aralık:** Android 0.2.3 (5): "Günün eseri" widget'ı (küçük, orta, büyük; TR/EN/DE; açık/koyu; düz RemoteViews, Glance kullanılmadı), Ayarlar › Ana ekrana widget ekle, Keşfet ve Dönemler boşlukları (5dcfd48). iOS'taki otomatik widget tanıtım kartı bilerek yok.
- **15 Aralık:** Claude KPI bağlantısı (58b265b), Dashboard grafiğinde tarih aralığı ve çubuk üstü sayılar (ee64c17, a386a86), Dalga reklamları. Dokümanlar güncellendi: iki platform, teknoloji listesi, uç noktalar, ekranlar; `CLAUDE.md` eklendi.
- **13–14 Aralık:** Android 0.1.0 → 0.2.1 (bütün sekmeler, e-posta hesabı, Quiz ve Serüven), Play kurulumu ve kapalı test gönderimi. Web'den e-postayla hesap silme (60dcfca). Admin Premium kutusu iadeleri düşüyor ve Lifetime/aylık ayrı (08f3257, fc0de06). 12b partisi (223 eser; a43ae90), Say *İstanbul Senfonisi* 14 Aralık'ta (384d9e4). Güvenlik denetimi.
- **12–13 Aralık:** 1.7 içeriği: 1.426 quiz sorusu, 216 Serüven anı ve efsanesi, her biri için kanca illüstrasyonu (Higgsfield).
- **6 Aralık:** takvim 29 Aralık – 24 Ocak eklendi (248306e).
- **4 Aralık:** Almanca katalog 12 dalgada tamamlandı (c49884c).
- **1–3 Aralık:** Coda yıl sonu teklifi (CODA26, push + uygulama içi kart + `/coda`); Engage arşiv/arama, admin hızlandı (2,3 → 0,6 sn); APNs sağlayıcı token'ı tek seferde (30c6771). Aralık partisi (217 eser; 43a0ce0).
- **20–28 Kasım:** partiler 200 → 209 eser (66aebf5, 8a243e9); doğum günü yalnız takvimde eseri olan besteciye (1df155f); `dailyclassical.co/app` tıklama sayacı.
- **15–17 Kasım:** Meta TR/EN yükleme kampanyaları, Apple Ads, RevenueCat webhook'u; 52 eserlik parti (166 eser).
- **11 Kasım:** DNS Cloudflare'e taşındı, kök alan adı Worker'la, hello@ Email Routing.
- **25–27 Ekim:** ikinci 50 eserlik parti (114 eser), yönetim paneli `dailyclassical.co/admin`, dördüncü App Review gönderimi.
- **24 Ekim:** kulakla zamanlama kapatıldı (duraklar ≈ tahmin).
- **16–17 Ekim:** pizzicato çevirisi, Durak Zamanlayıcı, dokümanlar `project-knowledge/`'da.
- **11 Ekim:** Ekim partisi (64 eser), Rönesans dönemi.
- **9 Ekim:** www.dailyclassical.co tanıtım sayfası, destek/gizlilik/koşullar; ilk App Store gönderimi.
- **5–8 Ekim:** widget'lar, HEIC görseller, karşılama akışı, paywall ve fiyatlar (₺699,99 ömür boyu, ₺129,99/ay + 3 gün deneme), RevenueCat, Apple ile giriş, production (api.dailyclassical.co, Railway), içerik güncelleme servisi (content-publish, `/v1/config`), 43 maddelik tasarım denetimi, TestFlight'a 1.0.0 (1).
