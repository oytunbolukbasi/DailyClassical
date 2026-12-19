# DailyClassical: proje bilgisi

Son güncelleme: 15 Aralık 2026. Açık işler ve kararlar `backlog.md`'de, içerik durumu `content_status.md`'de. Ajanlar için kısa çalışma kuralları repo kökündeki `CLAUDE.md`'de. Yayındaki sürüm, reklam bütçesi gibi sık değişen bilgiler yalnız `backlog.md`'de tutulur; burada tekrarlanmaz.

## 1. Ürün

Her gün bir klasik eser: müzik çalarken okunan bir dinleme rehberi ve eserle eşleşen kamu malı bir tablo. İki native uygulama: **iOS** (SwiftUI, Liquid Glass; App Store'da) ve **Android** (Kotlin, Jetpack Compose; Google Play kapalı testinde). İkisi de aynı API'yi, aynı içeriği ve aynı metinleri kullanır. Diller: İngilizce, Türkçe, Almanca.

- **Bugün:** Günün eseri herkese ücretsiz. Tablo ekranı doldurur, başlık ve "Dinlemeye başla" tab bar'ın üstünde; geçmiş günlere kaydırılır.
- **Eser sayfası:** Genel bakış, bölümler tablosu, her bölüm için özet, ana fikirler, referans kayda göre dinleme durakları, dikkat edilecekler, bağlayan ipler. Sözlük terimleri dokununca sheet açar. Kayıt Spotify'da açılır; uygulama ses çalmaz.
- **Kitaplık:** Yayınlanmış eserler (Tür, Besteci, Dönem filtreleri), favoriler, sözlük.
- **Ara / Keşfet:** Sekme boşken Keşfet'tir: Günün Quiz'i ve Bestecinin Serüveni kartları, altında Besteciler, Dönemler, Türler. Gezinmek herkese açık; arama Premium.
- **Günün Quiz'i:** Günde 5 soru, ilkleri günün eserinden; herkese ücretsiz. Hızlı quiz Premium. Yumuşak seri (kaçan gün sıfırlar), ayrı quiz bildirimi. İlerleme yalnız cihazda.
- **Bestecinin Serüveni:** Besteci hayatlarından anlar ve müzik efsaneleri, hikâye görünümünde. Her bestecinin bir anı ve bütün efsaneler ücretsiz, gerisi Premium.
- **Dinleme Yolları (iOS 1.8):** sekiz yol, 46 adım; her adım bir eserin tek bölümü (6–16 dk). "İlk hafta" tamamen ücretsiz, diğerlerinde 1. adım ücretsiz; adımın eseri o günün eseriyse adım o gün açık. İlerleme cihazda, giriş yapılmışsa hesapla eşitlenir. 20:00 bildirimi ilk "Dinledim"den sonra sorulur, üç gün dinlenmezse susar. Bugün'de sürmekte olan yolun kapsülü; hiç başlamayana "İlk hafta" kapsülü (yeni kullanıcı 7 gün, 1.8'e güncelleyen 3 gün).
- **Doğum günleri:** Bestecinin doğum gününde bütün eserleri o gün herkese açık.
- **Premium:** geçmiş eserlerin tamamı, arama, tablonun duvar kâğıdı olarak kaydedilmesi, hızlı quiz, Serüven'in tamamı, Dinleme Yolları'nın bütün adımları (1.8). Ömür boyu ₺699,99 (non-consumable `co.dailyclassical.premium.lifetime`), aylık ₺129,99 + 3 gün ücretsiz deneme (`co.dailyclassical.premium.monthly`, grup `Premium`). RevenueCat: entitlement `premium`, offering `default` (`$rc_lifetime`, `$rc_monthly`); uygulamada yalnızca public `appl_` anahtarı (`project.yml` › `REVENUECAT_API_KEY`). Android'de satın alma henüz yok.
- **Hesap (isteğe bağlı):** e-posta + 6 haneli kod ya da (iOS) Apple ile giriş; favoriler sunucuda. Hesap uygulamadan ya da e-postayla silinir.
- **Bildirimler:** günlük eser ve quiz hatırlatmaları cihazda yerel olarak planlanır. Kampanya push'ları ve uygulama içi kartlar kendi sunucumuzdan (`/admin` › Engage, APNs).
- **Widget (iOS):** küçük/orta/büyük, açık/koyu/renklendirilmiş; kendi akışını (`GET /v1/widget`) çeker, internetsiz çalışır.
- **Karşılama akışı (iOS):** üç tanıtım kartı, deneme teklifi (yalnızca hak varsa), hatırlatıcı, AB/BK/İsviçre'de reklam ölçümü onayı.

### Uygulamalar arasındaki fark

| Özellik | iOS | Android |
| --- | --- | --- |
| Bugün, eser sayfası, Kitaplık, Keşfet, arama, sözlük | Var | Var |
| Quiz, Serüven, yerel hatırlatmalar | Var | Var |
| Dinleme Yolları | 1.8 | Yok (herkese açık ilk sürümden önce planlı) |
| E-postayla hesap, favoriler | Var | Var |
| Apple ile giriş | Var | Yok (web üzerinden, planlı); Google ile giriş planlı |
| Satın alma | StoreKit 2 + RevenueCat | Yok; geçici paywall ve test Premium'u var, production'dan önce Play Billing |
| Widget | WidgetKit | Yok (Glance planlı) |
| Sunucudan push, uygulama içi kart | APNs | Yok (FCM planlı) |
| Paylaşım kartı | Var | Yok (planlı) |
| Reklam ölçümü | Meta SDK (sınırlı mod), SKAdNetwork, AdServices | Yok |

Yeni bir özellik tasarlanırken ikisi de düşünülür; birinde eksik kalan bu tabloya ve `backlog.md`'ye yazılır.

## 2. Repo, teknoloji ve altyapı

| Klasör | İçerik |
| --- | --- |
| `ios/` | SwiftUI uygulaması, widget, bildirim eklentisi; proje XcodeGen ile `ios/project.yml`'den |
| `android/` | Kotlin / Compose uygulaması. Şimdilik yalnız `feature/android` dalında, `main`'de yok |
| `backend/` | API, yönetim paneli, tanıtım sayfası (`site/`), hukuk metinleri (`legal/`), Claude KPI bağlantısı; Railway'de |
| `content/` | İçeriğin kaynağı: `en|tr|de/pieces/<id>.md`, `glossary.md`, `composers.yaml`, `paintings.yaml`, `app-images.yaml`, `schedule.yaml`, `quiz/`, `seruven/`, `paths/` (Dinleme Yolları), `research/` (eser başına doğrulama notları, birleştirme betikleri) |
| `design/` | Uygulama ikonu, SVG ikon seti (`icons/`), mağaza görselleri (`app-store/`), e-posta önizlemeleri, tanıtım sayfası ve quiz/Serüven tasarımı |
| `marketing/` | Instagram gönderi ve hikâye kaynakları, kampanya görselleri |
| `project-knowledge/` | Dokümanlar |

### Teknoloji

| Katman | Kullanılan |
| --- | --- |
| iOS | Swift 6 (strict concurrency, varsayılan `MainActor`), SwiftUI, WidgetKit, StoreKit 2; en düşük iOS 26, iOS 27 SDK. Paketler: RevenueCat 5, Meta SDK 18 (yalnız `FacebookCore`). XcodeGen |
| Android | Kotlin 2.5, Jetpack Compose (Material 3), Navigation Compose, DataStore, kotlinx.serialization, OkHttp 5, Coil 3; AGP 9.5, Gradle 9.9, Java 17. `minSdk` 28, `targetSdk` 36, `compileSdk` 37 |
| Backend | Node ≥ 22, TypeScript 7 (`tsx` ile çalışır, derleme adımı yok), Hono 4, Drizzle ORM + `postgres`, Zod 4, jose (JWT). Testler `node:test` |
| Veritabanı | Neon Postgres (ABD doğu); migration'lar `backend/drizzle/`, son migration 0029 |
| Barındırma | Railway (API ve site); Cloudflare (DNS, `dailyclassical-apex` Worker, Email Routing) |
| Servisler | Resend (e-posta), APNs (push), RevenueCat (satın alma), Meta (reklam ölçümü). Üçüncü taraf analitik yok |
| CI | GitHub Actions: `backend.yml` (tip kontrolü, test, içerik derleme), `content-publish.yml` (production içerik yayını) |

Sürüm numaralarının kaynağı kod: `ios/project.yml`, `android/gradle/libs.versions.toml`, `backend/package.json`.

### Altyapı

- **Alan adları:** `api.dailyclassical.co` (API, Railway); `www.dailyclassical.co` aynı servis: `/` tanıtım sayfası, `/support`, `/privacy`, `/terms`, `/imprint`, `/contact`, `/app` ve `/coda` (sayılan App Store yönlendirmeleri), `/admin`, `/mcp`. Kök alan adı Cloudflare'de: `dailyclassical-apex` Worker'ı (`backend/cloudflare/apex-worker.js`) Apple'ın reklam raporlarını API'ye iletir, gerisini `www`'ye yönlendirir.
- **Veritabanı:** Lokal `backend/.env` Neon'un `dev` branch'ine bağlı; production'a yalnızca Railway (deploy öncesi migration) ve `content-publish` GitHub Action'ı yazar. Plan: Launch (18 Aralık 2026'dan beri), işlem süresine göre ücret; 5 dakika sorgu gelmezse uyur, o yüzden arka planda sık sorgu atan döngü yazılmaz (`lib/push-clock.ts`).
- **E-posta:** Resend; gönderen `EMAIL_FROM`. İletişim adresi `hello@dailyclassical.co` (Cloudflare Email Routing).
- **Yönetim paneli:** `www.dailyclassical.co/admin`. Giriş, `ADMIN_EMAILS`'teki adrese gelen 6 haneli kodla; `/admin`'e sınırlı imzalı çerez. Bölümler: Dashboard (kullanıcı, Premium, aktif kullanıcı grafiği, quiz, Serüven ve Dinleme Yolları sayaçları, reklamdan gelen indirmeler, çökme raporları), takvim, katalog, Engage (push kampanyaları, uygulama içi kartlar, sürümler, test cihazları), Timings (durakların kulakla zamanlanması, telefona uygun; `src/routes/admin-timings.ts`). Timings'te girilen süreler `piece_timings` tablosunda bekler, uygulamaya kendiliğinden gitmez; eser, besteci, takvim, durak ve referans kayıt listesi her zaman yayındaki içerikten gelir, parça bağlantıları `backend/data/spotify-tracks.json`'dan.
- **Claude KPI bağlantısı:** `https://www.dailyclassical.co/mcp` (`src/routes/kpi-connector.ts`). Salt okunur MCP sunucusu, tek araç `get_kpis`: yalnız toplam sayılar. OAuth 2.1 + PKCE, yalnız Claude'un geri dönüş adresi kabul edilir, izin ekranı `/admin/connect`. Jetonlar saklanmaz; erişim, adres `ADMIN_EMAILS`'ten çıkarılınca kesilir.
- **Anonim sayaç:** iOS uygulaması (`Core/Services/Analytics.swift`) ilk açılışta rastgele bir kurulum kimliği üretir; açılan günleri, eser açılışlarını, Spotify dokunuşlarını, quiz ve Serüven olaylarını `POST /v1/events`'e yollar (reklam kimliği yok; Xcode/TestFlight build'leri `test` işaretli ve sayılmaz). 400 günden eski satırlar silinir. Push token'ları kurulum kimliğiyle, giriş yapılmışsa hesapla birlikte saklanır. Paywall açılışları (`paywall_activity`) ve yol olayları (`path_activity`: açma, adım, "Dinledim", bitirme) iOS 1.8'den itibaren. Sunucunun tanımadığı bir olay türü bütün paketi 400 ile düşürür: yeni tür önce sunucuda yayınlanır.
- **Mesaj hedeflemesi:** push ve uygulama içi kartlar kitleye ek olarak dört filtreyle daraltılabilir (`src/lib/segments.ts`): yeni indirenler, uzun süredir açmayanlar, bildirimi açık olmayanlar, çok okuyanlar. Bir kuruluma haftada en fazla bir yeni kart verilir (`in_app_deliveries`).
- **Çökme raporları:** MetricKit → `POST /v1/diagnostics`; 180 gün sonra silinir.
- **Railway değişkenleri** (tam liste ve açıklamalar `backend/src/env.ts`):
  - Zorunlu: `DATABASE_URL`, `DATABASE_URL_UNPOOLED`, `JWT_SECRET`, `RESEND_API_KEY`, `NODE_ENV=production`.
  - Adresler: `PUBLIC_API_URL`, `EMAIL_FROM`, `APP_STORE_URL`, `ASSETS_BASE_URL`.
  - Sürümler: `LATEST_APP_VERSION`, `MIN_APP_VERSION`.
  - Apple: `APPLE_TEAM_ID`, `APPLE_KEY_ID`, `APPLE_PRIVATE_KEY` (giriş); `APNS_KEY_ID`, `APNS_PRIVATE_KEY` (push).
  - Google: `GOOGLE_CLIENT_ID` (Android'de Google ile giriş; Web istemci kimliği, gizli değil; boşsa uç 404 döner).
  - Diğer: `ADMIN_EMAILS` (boşsa `/admin` kapalı), `QUIZ_LAUNCH_DATE`, `REVENUECAT_WEBHOOK_AUTH`, `TIMINGS_TOKEN` (Claude'un zamanlanan durakları okuduğu anahtar, en az 32 karakter; boşsa `/v1/timings` 404).
- **Deploy:** `main`'e push Railway'i tetikler. `backend/railway.json` deploy'dan önce migration çalıştırır, `/health`'i kontrol eder.
- **Sırlar:** Neon URL'leri, Resend anahtarı, `JWT_SECRET`, Apple `.p8` anahtarları, RevenueCat secret key, Android keystore şifreleri asla repoya, commit'e ya da sohbete girmez. `backend/.env`, `backend/test-accounts.local.md` ve `android/keystore.properties` git'te yok.
- **Dış isteklerde gizlilik:** Kimsenin e-postası ya da adı URL'lere, header'lara, `User-Agent`'a girmez. İletişim isteyen API'lere `DailyClassical/1.0 (+https://dailyclassical.co)`.

## 3. Backend

```bash
cd backend
cp .env.example .env          # Neon pooled + unpooled URL'ler, JWT secret
npm install
npm run content:build         # EN/TR/DE markdown'ı, quiz ve Serüven'i ayrıştırır ve doğrular
npm run db:migrate            # drizzle/ migration'ları
npm run db:seed               # içerik + takvim
npm run dev                   # http://localhost:3100
npm test                      # veritabanı gerektirmez
npm run typecheck
```

**Uç noktalar** (`/v1` altında; içerik uçları `?locale=en|tr|de` ya da `Accept-Language` alır):

| Konu | Uçlar |
| --- | --- |
| İçerik | `GET /today`, `/pieces`, `/pieces/:id`, `/schedule`, `/glossary`, `/composers`, `/widget`, `/config` |
| Test cihazı | `GET /catalogue`, `/catalogue/:id` (bütün katalog; yalnız doğrulanmış test cihazı) |
| Quiz, Serüven | `GET /quiz/today`, `/quiz/day/:date`, `/quiz/quick`, `/seruven`, `/seruven/:id` |
| Dinleme Yolları | `GET /paths`; hesapla `GET|PUT /path-progress`, `DELETE /path-progress/:pathId`, `DELETE /path-progress/:pathId/:step` |
| Hesap | `POST /auth/register`, `/auth/verify`, `/auth/verify/resend`, `/auth/login`, `/auth/password-reset`, `/auth/password-reset/confirm`, `/auth/apple`, `/auth/google` (Android); `GET|DELETE /me`; `POST /me/email`, `/me/email/confirm`, `/me/email/resend`; `GET /favourites`, `PUT|DELETE /favourites/:pieceId` |
| Olaylar | `POST /events`, `/diagnostics` |
| Push ve kartlar | `POST /push/devices`, `/push/opened`, `/push/test-device`; `GET /messages`, `POST /messages/:id/event` |
| Webhook | `POST /webhooks/revenuecat` |
| Zamanlama | `GET /timings` (Bearer `TIMINGS_TOKEN`; panelde tamamlanıp içeriğe henüz işlenmemiş bölümler, salt okunur) |

`/v1` dışında: `/admin…`, `/mcp…`, `/.well-known/…` (reklam raporları, OAuth), `/reset-password`, hukuk ve iletişim sayfaları, `/app`, `/coda`.

Auth POST'ları IP ve e-posta başına sınırlı (429 `rate_limited`, `Retry-After`; `src/lib/rate-limit.ts`). İstek gövdesi 64 KB ile sınırlı (`/v1/diagnostics` 512 KB). İçerik sorguları 1 dk önbellekte. Quiz ve Serüven içeriği veritabanında değil, `backend/data/*.json`'dan belleğe okunur.

| Betik | Ne yapar |
| --- | --- |
| `npm run content:build` | Markdown ve YAML → `content/build/<dil>.json`, `backend/data/{quiz,seruven,paths}-<dil>.json` ve uygulamaya gömülü `FeatureFixtures/<dil>/paths.json`; `!` uyarısı olmamalı |
| `npm run db:seed` | İçerik, besteciler ve `schedule.yaml` |
| `npm run fixtures` | iOS uygulamasına gömülü offline/önizleme verisi |
| `npm run images [-- --only <id>]` | Orijinalleri indirir (önbellek, git dışı), HEIC `hero` (kısa kenar 1800) / `thumb` (300) / `full` (4000, zoom için) yazar. Kırpılmış master `<id>.source.jpg` olarak durur; yaml'da "Do not pass --refresh" notu olanlarda `--refresh` kullanılmaz |
| `npm run images:widget` | Widget JPEG'leri (≤ 1100 px), `images`'tan sonra |
| `npm run emails:preview` | E-postaları `design/emails/`'e çizer |
| `npm run test-user -- <e-posta> [--free]` | Doğrulanmış test hesabı; şifre `test-accounts.local.md`'ye |

**Tanıtım sayfası:** `backend/site/index.html`, `assets/site.css`, `site.js`; `src/routes/site.ts` CSS/JS'i içerik özetli adresle (`?v=`) sunar, dili (EN/TR/DE) Accept-Language'den seçer (tercih localStorage'da). Hero 1440 px'lik sahneyi dar pencerede ölçekler (`--hs = min(1, innerWidth/1440)`). Çerez ve analitik yok.

## 4. Uygulamalar

Ortak kurallar:
- Uygulama kimliği iki platformda da `co.dailyclassical.app`; derin bağlantı `dailyclassical://piece/<id>`.
- Arayüz dili Sistem / English / Türkçe / Deutsch; içerik dili API'ye gider. İçerik eksikse İngilizceye düşer.
- Eski sürümlere dayanıklılık: bilinmeyen tür, dönem ve kayıt rolü "diğer" okunur; çözülemeyen liste öğesi atlanır. API'de alan silinmez, yalnız eklenir.
- İki uygulama da debug dahil production API'sine bağlanır.

### 4.1 iOS

```bash
brew install xcodegen
cd ios && xcodegen generate && open DailyClassical.xcodeproj
python3 ios/scripts/build-strings.py      # ios/strings/*.json değişince, repo kökünden
```

- Hedefler: uygulama, `DailyClassicalWidget`, `NotificationService` (görselli push), `DailyClassicalTests`. Yalnız iPhone, dikey.
- Sistem bileşenleri (arama sekmeli TabView, NavigationStack, sheet'ler, `glassEffect`): Liquid Glass, Şeffaflığı Azalt ve Dynamic Type sistemden gelir. Her işlev için ayrı cam yüzey.
- Arayüz dizgileri `ios/strings/*.json`'a yazılır; `Localizable.xcstrings` üretilir, elle düzenlenmez. Her anahtarda üç dil de zorunlu.
- `GET /v1/config` ile güncelleme istemi. `ITSAppUsesNonExemptEncryption = NO`. Gizlilik manifesti `Resources/PrivacyInfo.xcprivacy`, App Privacy etiketleriyle aynı tutulur.
- **Yükleme:** `cd ios && xcodebuild -exportArchive -archivePath "<archive>" -exportOptionsPlist ExportOptions.plist -exportPath build/export -allowProvisioningUpdates`, ya da Xcode › Organizer › Distribute App. Her yüklemede `CURRENT_PROJECT_VERSION` bir artar.

### 4.2 Android

```bash
cd android
./gradlew :app:assembleDebug        # emülatör
./gradlew :app:assemblePreview      # telefona: küçültülmüş, debug imzalı, .preview son eki
./gradlew :app:bundleRelease        # Play'e yüklenecek AAB (keystore.properties gerekir)
```

- Dal `feature/android`. Tek modül `:app`: `data/` (API, önbellek, oturum, quiz ve Serüven), `reminder/` (yerel bildirimler), `ui/` (ekranlar ve tema).
- Ekran yapısı ve metinler iOS'la aynı; Liquid Glass yerine düz yüzeyler (`ChromeSurface`). Renk ve yazı rolleri §8.3'ten (`ui/theme/`).
- Uygulamaya gömülü içerik yok; başarılı API yanıtları diskte önbelleklenir, internetsiz açılış oradan.
- Dizgiler `res/values`, `values-tr`, `values-de`.
- Dağıtım: Firebase App Distribution (telefonda deneme) ve Google Play (Play App Signing). Her yüklemede `versionCode` bir artar.
- Debug uygulama production API'ye bağlı olduğu için emülatörden hesap açılmaz.

## 5. İçerik hattı ve yayın

```
content/<dil>/pieces/*.md + glossary.md ──content:build──▶ content/build/<dil>.json ──db:seed──▶ Neon
                                                   └──fixtures──▶ ios/…/Resources/Fixtures
content/quiz, content/seruven ──content:build──▶ backend/data/*.json ──Railway deploy──▶ API
```

- `main`'e giren içerik yayına çıkar: `.github/workflows/content-publish.yml` doğrular, migration'ları çalıştırır, production'a seed eder (secret `DATABASE_URL_UNPOOLED`); görseller, quiz ve Serüven aynı push'un Railway deploy'uyla gider. Eser `schedule.yaml`'daki gününde kendiliğinden yayına girer; uygulama sürümü gerekmez.
- **Görseller nerede:** Bütün görsellerin (hero, thumb, full, widget JPEG) sunucu kopyası `backend/public/images`'ta, Railway API'siyle birlikte yayınlanır (`api.dailyclassical.co/images/…`). Neon'da yalnızca metin ve adresler var. iOS uygulamasına gömülü olanlar: bütün thumb'lar ve portreler, yalnızca **takvimdeki** eserlerin tablo hero'ları ve widget JPEG'leri (`backend/scripts/scheduled.ts`); gerisi ilk açılışta Railway'den iner ve cihazda önbelleğe alınır. Takvime eser ekledikten sonra, build almadan önce `npm run images` (--only olmadan) ve `npm run images:widget`. Takvim dışı eserleri telefonda görmek: `backlog.md` › Test notları.
- Durak süreleri referans kaydın ilgili parçasının başından, saniye olarak saklanır; uygulama dile göre biçimler.
- **Takvim:** `schedule.yaml`'da gün 0, 9 Kasım 2026. Yalnız sondan eklenir; geçmiş günler değişmez ve en az 14 gün ileri dolu olmalı (`backlog.md` › Kararlar ve kurallar).

## 6. İçerik yazım rehberi

Yeni eser yazan kişi ya da ajan için. Örnek eserler: `rachmaninoff-piano-concerto-2`, `beethoven-piano-sonata-8`, `mozart-piano-concerto-23` ve kulakla zamanlanmış `beethoven-symphony-3`. Kural metinleri İngilizce, çünkü ajanlara olduğu gibi verilir.

### 6.1 What a piece is

One work a day, with a listening guide read **while the music plays**, and one public-domain painting. Every guide is written for **listeners, not musicians**.

| File | Contents |
| --- | --- |
| `content/en/pieces/<id>.md` | English guide: yaml meta + markdown sections (§6.4) |
| `content/tr/pieces/<id>.md` | Turkish guide, same structure, same `id` |
| `content/de/pieces/<id>.md` | German guide, same structure, same `id` (§6.7a) |
| `content/quiz/pieces/<id>.yaml` | Five quiz questions for the piece, in all three languages |
| `content/{en,tr,de}/glossary.md` | Every `[[term]]` used in any guide (§6.6) |
| `content/composers.yaml` | Composer sheet (only if new) |
| `content/paintings.yaml` | Image file, licence and credit (language-neutral) |
| `content/research/<id>.md` | Verification note: every fact, credit and duration with its source URL |
| `content/schedule.yaml` | When it becomes "Today" (only when ready) |

### 6.2 Ids and forms

- **id:** `<composer-surname>-<form>-<number>`, lower-case ASCII (`beethoven-symphony-5`, `haydn-string-quartet-op-76-3`); unnumbered works use a short slug (`berlioz-symphonie-fantastique`). Never changes once published.
- **form** (drives the Library filter only): `symphony`, `piano-concerto`, `violin-concerto`, `cello-concerto`, `wind-concerto` (app 1.6 and later; older versions show "Other"), `concerto` (other), `piano-sonata`, `sonata` (other), `string-quartet`, `chamber`, `orchestral` (overtures, tone poems, suites), `choral`. A new form needs a code change (backend `PIECE_FORMS`, iOS `PieceForm`, the Android model, and strings in three languages): ask first.
- **era** comes from the composer; `renaissance` exists since migration 0011 (1.0.0 shows it as "Other").
- **At most 6 movements.** A movement is one Spotify track of the reference album; if the album splits a movement into several tracks, pick another recording.

### 6.3 Recording, painting, facts

**Reference recording.** Stop times are tied to it, so it must be on Spotify as a whole album and **playable in Turkey**. The product owner's favourite wins.
1. Keep only `https://open.spotify.com/album/<id>` (strip tracking parameters).
2. Confirm from `https://open.spotify.com/embed/album/<id>`: the `__NEXT_DATA__` JSON lists every track with credits, `duration` (ms) and `isPlayable` (from a Turkish network: false = blocked).
3. Label, catalogue number, dates, venue from a primary source (Discogs API, label page, Presto, booklet). Spotify's release date is the digital edition's.
4. Movements table durations = exact track times.
5. One or two `also_recommended`, verified the same way.

**Performers by form.** Symphonic/orchestral: `conductor` + `orchestra`. Concertos: `soloists` (role = instrument) + `conductor` + `orchestra`. Solo sonatas: `soloists` only. Chamber: `soloists` per player, or the ensemble as `orchestra` without conductor. Choral: `chorus`.

**Painting.** Public domain by age (artist died 70+ years ago), high-resolution open image (Wikimedia Commons or museum open access), never NC. The shipped app shows credits for portraits but not for painting photos, so painting photos must be public domain (a faithful photo of a PD painting creates no new right in the EU, DSM art. 14, or the US). It must share something real with the music (years, place, mood, idea); `pairing_note` says what in one sentence. Do not reuse a painting; check `content/paintings.yaml`.

**Facts.** Every claim must be checkable; sources go in `content/research/<id>.md`. When sources disagree, say so there and use the cautious wording. No invented anecdotes; legends are told as legends.

### 6.4 The piece file

Heading `## <Composer surname> – <Title>`, a yaml block, then the sections in this order; labels must match exactly (the parser reads them).

````markdown
## Rachmaninoff – Piano Concerto No. 2 in C minor

```yaml
id: rachmaninoff-piano-concerto-2
composer: Sergei Rachmaninoff        # must equal `match` in composers.yaml
form: piano-concerto
title: Piano Concerto No. 2 in C minor
catalogue: Op. 18                     # or null
key: C minor                          # or null (TR: "Do minör")
year: 1901
duration_min: 33                      # rounded sum of the reference tracks
movement_count: 3                     # = number of movement sections
hook: One short sentence, the reason to listen today.
reference_recording:
  soloists:
    - { name: Sviatoslav Richter, role: piano }
  conductor: Stanisław Wisłocki
  orchestra: Warsaw Philharmonic Orchestra
  label: Deutsche Grammophon
  catalogue_number: "138 076"
  recorded: "April 1959"
  venue: Warsaw Philharmonic Hall
  release_year: 1959
  year: 1959
  spotify_url: https://open.spotify.com/album/<id>
also_recommended:
  - { … same fields … }
painting:
  artist: Isaac Levitan
  title: Above Eternal Peace           # translated in the TR file
  year: 1894
  collection: State Tretyakov Gallery, Moscow
  pairing_note: One sentence on why this painting goes with this music.
```

### The big picture
- 3 to 5 bullets; then "In one line: …" mapping the movements.

### Movements
| | Tempo | Key | Metre | Duration |
| --- | --- | --- | --- | --- |
| I | Moderato | C minor | 2/2 | 11:02 |

### I. Moderato
**Summary.** Two or three sentences.

**Main ideas**
- Theme 1, bells: what it sounds like and who plays it.

**Listening stops**
| Time | What you hear | What is happening |
| --- | --- | --- |
| ≈ 0:00 | Eight slow piano chords, growing louder like a bell | The introduction, piano alone |
| ≈ 1:30–2:10 | … | … |
| Near the end | … | … |

**Things to notice**
1. One or two points the listener can test by ear.

**In this recording.** Optional, any bold title.

### Threads
- **Bold title.** Two or three ideas tying the movements together.
````

Rules the parser and app rely on:
- Movement sections are `### <Roman numeral>. <heading>`, numerals matching the Movements table (which may use `Title` or `Title or tempo` columns).
- Stop times from the start of **that movement's track**, `m:ss` or `h:mm:ss`. Three variants on purpose: a time, a range (`9:30–10:30`), or no time (`Near the end`, `Last minute`). `≈` marks an estimate. Stops are published as estimates; timing by ear ended on 24 October 2026.
- At least one stop per movement; aim for 4–8.
- `*italics*` only for work titles and dynamics; no other markdown in cells. Straight quotes are fine (the build typesets them).

### 6.5 How to write

- **Listener first:** describe the sound, then name it ("the opening tune comes back, now in the piano's lowest register", then "the [[recapitulation]]"). "What you hear" = sound; "What is happening" = structure and meaning.
- Short sentences, plain words. No hype ("sublime", "masterpiece"), no exclamation marks, no commands except in "Things to notice".
- Concrete: instrument, register, rhythm. Keys and bar numbers only when they change what you hear.
- British spelling; en dash for ranges and headings.
- Form angles: *concerto* (who has the tune, dialogue, [[cadenza]], double exposition), *sonata* (one instrument, registers, two hands, pedal, silence), *quartet* (four voices, who leads), *symphony* (sections and how movements connect).

### 6.6 Glossary

- EN `[[term]]`; TR `[[english key|türkçe yüzey]]` with the suffix in the surface (`[[cadenza|kadansı]]`).
- Reuse existing terms. A new term gets a row in all three files (German: §6.7a): EN `| Term | Short | Definition |`, TR `| Key | Terim | Kısa | Tanım |`. **Short** ≤ ~60 characters, a phrase, no full stop, does not repeat the term. **Definition** one or two sentences for the term sheet.
- Mark a term once or twice per piece.

### 6.7 Turkish

- Natural Turkish, not word-for-word; same facts, stops, times, bullet counts.
- Titles in Turkish usage ("Do minör 2. Piyano Konçertosu", "8. Piyano Sonatı, “Patetik”"); keys Do, Re, Mi, Fa, Sol, La, Si + majör/minör, bemol, diyez. Composer names as `composers.yaml` › `names.tr`.
- Labels: Genel bakış, Tek cümleyle, Bölümler, Özet, Ana fikirler, Dinleme durakları, Dikkat edilecekler, Bağlayan ipler, Bu kayıtta. Tables `| | Tempo | Ton | Ölçü | Süre |`, `| Zaman | Ne duyuyorsunuz | Ne oluyor |`. "Near the end" → "Sona doğru", "Last minute" → "Son dakika".
- Yaml keeps English keys; translate `title`, `key`, `hook`, `painting.title`, `painting.collection` (Viyana, Moskova), `pairing_note`; add `composer_display`. Recording fields stay as on the album.
- Pizzicato is "parmakla çekmek" (never "koparmak").

### 6.7a German (de, from version 1.6)

Translate **from the English file**, not the Turkish one. Same facts, stops, times, bullet counts and movement sections; nothing added, nothing dropped. Write the German a German programme-note editor would publish: natural, plain, short sentences, not English word order. Avoid needless Anglicisms ("Aufnahme", not "Recording"; "Werk", not "Piece").

**Voice.** Address the reader as **Sie** (capitalised), everywhere: app, notifications, emails, content. Content rarely addresses the reader except in "Hörtipps" and the stops table header.

**Labels** (the parser reads them; exact spelling):

| English | German |
| --- | --- |
| The big picture | Überblick |
| In one line: | Kurz gesagt: |
| Movements | Sätze |
| Summary | Zusammenfassung |
| Main ideas | Hauptgedanken |
| Listening stops | Hörstationen |
| Things to notice | Hörtipps |
| In this recording | In dieser Aufnahme |
| Threads | Rote Fäden |

- Movements table: `| | Tempo | Tonart | Takt | Dauer |`; `Title` → `Titel`, `Title or tempo` → `Titel oder Tempo`. Stops table: `| Zeit | Was Sie hören | Was geschieht |`.
- "Near the end" → "Gegen Ende", "Last minute" → "Letzte Minute", "Last 40 seconds" → "Letzte 40 Sekunden", "Mid-development" → "Mitte der Durchführung", "Immediately after" → "Unmittelbar danach", "Final chord" → "Letzter Akkord", "Midway" → "Mitte", "After the climax" → "Nach dem Höhepunkt", "Shortly after" → "Kurz danach", "Second half of the minuet / trio" → "Zweite Hälfte des Menuetts / des Trios", "Final bars" → "Letzte Takte", "Last 30 seconds / 2 minutes" → "Letzte 30 Sekunden" / "Letzte 2 Minuten", "Opening" → "Beginn". Keep `≈`, `m:ss`, and the en dash in ranges (`9:30–10:30`), never "bis".
- Movement headings `### I. <heading>`: Italian tempo words stay as they are, punctuation as in the English file (`Allegro con brio`, `Marcia funebre: Adagio assai`); descriptive English headings are translated (`Dance of the Knights` → `Tanz der Ritter`), or use the German original title where the work has one.

**Titles and keys** (German concert-programme usage):
- Keys: major with capital letter and `-Dur`, minor with lower case and `-Moll`: `C-Dur`, `c-Moll`, `Es-Dur`, `fis-Moll`. German note names: E-flat = **Es**, A-flat = **As**, D-flat = **Des**, G-flat = **Ges**, **B-flat = B**, **B = H** (B major = `H-Dur`, B minor = `h-Moll`), F-sharp = Fis, C-sharp = Cis. Check every key twice; B/H is the classic mistake.
- `title` without "in": `Klavierkonzert Nr. 2 c-Moll`, `Sinfonie Nr. 3 Es-Dur „Eroica“`. Use **Sinfonie** (not Symphonie) except in original titles (`Symphonie fantastique`). Forms: Klavierkonzert, Violinkonzert, Cellokonzert, Konzert, Klaviersonate, Sonate, Streichquartett, Klaviertrio, Ouvertüre, Sinfonische Dichtung, Suite, Messe.
- `catalogue`: `op. 18` (lower case), `op. 7 Nr. 3`, `KV 467` (Mozart's K. becomes KV), `BWV`, `HWV`, `Hob. I:94`, `D 929`, `RV`, `WoO`. "No." is always **Nr.**
- Works with an original German title keep it (`Ein deutsches Requiem`, `Eine kleine Nachtmusik`, `Das Lied von der Erde`, `Verklärte Nacht`); other non-English originals as in German usage (`Le Sacre du printemps` stays French; established German titles win where they exist: `Die Moldau`, `Bilder einer Ausstellung`, `Der Nussknacker`, `Schwanensee`).
- **Sung texts:** when the work sets German words (Brahms Requiem, Schubert, Mahler, Bach cantatas and Passions, Beethoven 9), quote the **original German text** (e.g. Luther's Bible as Brahms set it), never a back-translation of the English. Latin and Italian texts stay in the original, with a German gloss if the English gives one.

**Names.** Composers as `composers.yaml` › `names.de` (German conventional spelling: Tschaikowsky, Rachmaninow, Schostakowitsch, Prokofjew, Strawinsky, Rimski-Korsakow, Mussorgski, Chatschaturjan, Skrjabin, Händel; Czech, Polish etc. names keep their diacritics: Dvořák, Janáček). `short_genitive`: `Mozarts`, `Bachs`, `Brahms’`, `Liszts`, `Ravels` (apostrophe after s, ß, x, z). Performers, orchestras, labels and venues in recording fields stay exactly as on the album.

**Wording fixed by sample set 1** (reference: `content/research/de-sample-1.shared.md` §3). Instruments: Celli, Bratschen, Violinen, Bässe / tiefe Streicher, das volle Blech; orchestral "drums" = Pauken. tune = Melodie, theme/subject = Thema, "Theme 1/2" = `Thema 1/2`, second group = zweite Themengruppe, home key = Grundtonart, bar = Takt, metre = Taktart, climax = Höhepunkt, build-up = Steigerung, bridge = Überleitung. Linked terms keep a fixed frame: `im [[pizzicato|Pizzicato]]`, `im [[unison|Unisono]]`, `Die [[coda|Coda]] im *Presto*` (no hyphen compounds between italics and links). People: rephrase to avoid the generic masculine for mixed groups ("zwei großen deutschen Stimmen"; "Hörerinnen und Hörer"); no gender star. Other works, films and paintings: the established German title where one exists (*Leonoren-Ouvertüre*, *Die Geschöpfe des Prometheus*, *Begegnung* for *Brief Encounter*, *Der Judenfriedhof*), otherwise the original; song titles stay original. Year ranges in full (`1803–1804`). English glosses of German words are dropped. **Bible quotations:** Luther's wording as the composer set it, modern spelling (`dass`, `muss`) but Luther's word forms kept (`bleibet`, `Erlöseten`, `hie`); German book names and verse format (`Matthäus 5,4`, `1. Korinther 15,51`) and **Luther numbering** (psalm superscriptions count, so KJV Psalm 39:4 = `Psalm 39,5`; Sirach 51:27 = `51,35`): the one place a German number may differ from the English.

**Rules from the independent review of set 1** (these errors multiply across a batch; check each one):
- **Pronouns:** after a sentence with two nouns of the same gender (Finale/Ballett, Satz/Konzert), repeat the noun instead of „es“/„sein“. Both meaning errors in set 1 came from this.
- **Ton, not Note,** for anything heard (`kurze Töne`); *Note* is the written sign. Home chord = `Dreiklang der Grundtonart` (never „Grundakkord“).
- **Calques to avoid:** busy ≠ geschäftig (→ bewegt, lebhaft); close harmony ≠ enge Harmonie (→ dicht beieinander, in enger Lage); for everyone ≠ für alle (→ im ganzen Orchester); has the tune ≠ hat die Melodie (→ die Melodie liegt in …); tracks 1–4 ≠ steht auf den Titeln (→ umfasst die Titel 1–4); explodes into ≠ bricht in … aus (→ entlädt sich in …); anxious ≠ ängstlich (→ unruhig); glory ≠ Ruhm (→ Glanz, Herrlichkeit); grander ≠ größer (→ breiter, gewichtiger); shuddering ≠ schaudernd (→ bebend); a run (race) ≠ Lauf (that is a scale run; → Schlussspurt); pull against ≠ gegen … ziehen (→ sich gegen … stemmen).
- **Syntax:** no trailing participles („…, von der Kritik verrissen“ → „; die Kritik verriss sie“) and no fronted adjective groups („Zuerst leise …, sammelt …“). A colon before a direct quotation after verbs of saying or singing („singt der Chor: „…““).
- **Variety:** „Melodie“ and „kehrt zurück“ are defaults, not fixed equations; vary with Thema, Weise, Gesang, Linie; erklingt erneut, Wiederkehr, ist wieder da.
- **People:** collective or neutral nouns first: Publikum (listeners, audience), Fachleute / die Forschung (musicologists, scholars), Solostimme / Solo (soloist; never a masculine for a female singer). „Hörerinnen und Hörer“ only where no neutral noun fits.
- **Quotations of German speakers** (letters, Beethoven, Schumann, Ries, Brahms) are quoted in their original wording from a cited source, never back-translated from the English; if the source can't be found, paraphrase without quotation marks.
- **Ordinals:** digits in prose (`die 1. Sinfonie`, `das 2. Klavierkonzert`); a capitalised word only when the noun is dropped (`Beethovens Neunte`); movements stay in words (`im zweiten Satz`). **Portrait credits:** "Unknown photographer" = `Fotograf unbekannt`. **Pronoun `Sie` at a sentence start** (it, she, they) reads as the formal address: name the noun instead. Plural voice parts: `die Altstimmen`, never „die Alte“. **Portrait titles:** follow the English; "Portrait of X" = `Bildnis` + genitive (`Bildnis Franz Schuberts`), the art-history term, never „Porträt“. Verbs with a pejorative ring (`zerfällt`) are avoided for neutral structure (`gliedert sich in zwei Hälften`). **Old Style dates** (Bach, Händel, Russian composers): `nach julianischem Kalender`. **Quotations from German-language sources** are given in the source wording only where it was checked; a phrase that could not be verified is paraphrased without quotation marks. Quotes from other languages (Russian, Czech, English, French) are translated faithfully into German and never presented as an original; a foreign-language original is quoted only when checked in a source. Volkov's *Testimony* = *Die Memoiren des Dmitri Schostakowitsch* (1979); Serenades for strings = `Serenade für Streichorchester`. Bach titles carry no BWV (it sits in `catalogue`); `Collegium musicum` lower-case m; French/Italian movement headings stay as Bach wrote them, prose uses the German terms.
- **Homonyms:** Kadenz (cadenza; a harmonic cadence is `Schlusswendung` in prose), Satz (movement; use `Phrase` for a musical phrase).
- Section label **Things to notice = `Hörtipps`**.

**Composer sheets** (`composers.yaml`, a `de:` beside every `{en, tr}`; plain strings get none). `nationality.de`: lower-case adjective (`deutsch`, `russisch`, `deutsch-britisch`, `österreichisch, später amerikanisch`), never `Deutscher`/`Deutsch`. Works in prose: `die 5. Sinfonie`, `das 2. Klavierkonzert` (not italic, as the English); titles the English italicises keep italics with their German title (`*Ein deutsches Requiem*`, `*Sinfonische Tänze*`). `facts.symphonies`: number word (`Neun`). `birthday_line`: participle sentence without subject, `An diesem Tag im Jahr 1833 in Hamburg geboren.` / `… getauft.` Places in German (`Gouvernement Nowgorod`, `Vierwaldstättersee`); Russian names in German transliteration (`Swerew`, `Natalja`, `Bolschoi-Theater`). Measures converted where the English uses feet or miles. Reference: `content/research/de-composers-sample-1.md`.

**Paintings.** `painting.title`: the German title where the work has an established one (German-speaking museums, German painters), otherwise a faithful German translation. `painting.collection`: museum name in its original language or established German form, city in German (Wien, München, Moskau, Sankt Petersburg, Florenz, Venedig, Mailand, Rom, Prag, Warschau, Den Haag): `Staatliche Tretjakow-Galerie, Moskau`, `Musée du Louvre, Paris`, `National Gallery, London`. `painting.year`: `um 1709` for c., `1894–1895`.

**Typography and numbers.** German quotes „…“ (nested ‚…‘), written directly in the file. Decimal comma, thousands with a dot (`1.200`). Dates `27. Januar 1756`; centuries `im 18. Jahrhundert`. En dash for ranges and in the `## Komponist – Titel` heading.

**Glossary.** Always `[[english key|deutsche Form]]`, with the case and number the sentence needs (`[[recapitulation|Reprise]]`, `[[development|Durchführung]]`, `[[cadenza|Kadenz]]`). Table `| Key | Begriff | Kurz | Definition |`; **Kurz** ≤ ~60 characters, a phrase, no full stop. Fixed terms: movement = Satz; theme = Thema; exposition = Exposition; development = Durchführung; recapitulation = Reprise; coda = Coda; sonata form = Sonatensatzform; cadenza = Kadenz; pedal note = Orgelpunkt; muted = mit Dämpfer; pizzicato = Pizzicato ("gezupft" in plain description); unison = Unisono; tutti = Tutti; hemiola = Hemiole; fugue = Fuge; variation = Variation. Woodwinds = Holzbläser, brass = Blechbläser, strings = Streicher, timpani = Pauken, horn = Horn, cor anglais = Englischhorn.

**Yaml.** Keys stay English. Translate `title`, `catalogue` (as above; stored per language in `piece_localizations.catalogue`, so `KV 467` shows in German), `key`, `hook`, `painting.title`, `painting.year`, `painting.collection`, `painting.pairing_note`; add `composer_display` (= `names.de.name`). Copy `reference_recording`, `also_recommended` and `painting.artist` unchanged: they are read from the English file only (artists stay as in English, e.g. Isaac Levitan). Comments in the yaml may be dropped.

**App copy.** Apple's German terms: Einstellungen, Mitteilungen (notifications), Widget, Teilen, Abbrechen, Fertig. Buttons in the infinitive or as a noun ("Erinnerung einrichten"). German runs ~30% longer than English: keep UI strings as short as the English allows.

### 6.8 New composer

Entry in `content/composers.yaml` (format at the top of the file): names EN/TR/DE, nationality, facts, three-paragraph bio in all three languages, public-domain or CC portrait with credit (or `null`). Sources in `content/research/composers-sources.md`.

### 6.9 Checklist (from `backend/`)

1. `npm run content:build`: no `!` warnings.
2. Painting in `content/paintings.yaml`, then `npm run images -- --only <id>` and `npm run images:widget` (new composer: `--only <composer id>`).
3. `python3 ../content/research/spotify-tracks.py` (after `content:build`): writes the Spotify track of every movement to `backend/data/spotify-tracks.json`, which the panel's Timings tab links to. Run it for every new piece and every changed reference recording, resolve its CHECK lines by hand and commit the file; `npm test` fails while a piece is missing. Nothing else has to be refreshed for Timings: pieces, stops and dates come from the published content.
4. `npm run fixtures`; check the piece in all three languages (`npm run db:seed` on dev, or `DC_USE_API=1`): every term opens, the movement switcher jumps correctly, the Spotify button opens the album.
5. `npm test` (not only `content:build`), then merge to `main`: content-publish publishes it. It appears only on its `schedule.yaml` day.

### 6.10 App copy

The app is about works, not only symphonies: "work"/"piece" (TR "eser") in interface strings, App Store text and emails, unless the sentence is about a specific symphony.

### 6.11 Running a content batch with agents

- Give each agent a group of ~3 pieces, the ids, fixed choices (product owner's favourite recordings), §6 and the hard limits above.
- Agents write only: `content/drafts/{en,tr,de}/<id>.md`; `content/research/<id>.md` (verification note: recording check with URLs, exact track durations from the embed, every fact with its source, painting rights, a "Re-time" section); `content/research/<id>.shared.md` (paintings.yaml entry for the first-choice painting + two alternatives, new glossary rows EN and TR, new composers' full yaml entries with sources). They do not edit shared files, run npm/git, or touch the image pipeline.
- Every stop is `≈` (agents cannot listen).
- Merge: resolve painting clashes (`python3 content/research/swap-painting.py spec.json`), then `python3 content/research/merge-drafts.py <id> …` (paintings, composers, glossary, retime rows into `content_status.md`, moves drafts into `pieces/`), then images, `content:build`, `python3 content/research/spotify-tracks.py` (track links for the panel's Timings tab), `fixtures`, commit. After the merge the `.shared.md` notes can be deleted.

## 7. Mağazalar

### 7.1 App Store

- **Kayıt:** Apple ID (App Store kimliği) `6820556910`, Name DailyClassical, SKU `dailyclassical-ios`, birincil dil İngilizce; TR ve DE yerelleştirmeleri. Kategori Music / Education. Yaş 4+. Content Rights: "contains third-party content and I have the rights" (kamu malı tablolar, Spotify bağlantıları).
- **URL'ler:** Privacy `https://www.dailyclassical.co/privacy`, Support `https://www.dailyclassical.co/support`.
- **Satın almalar:** §1'deki iki ürün; yerelleştirmeler EN `Premium, lifetime` / `Premium, monthly`, TR `Premium, ömür boyu` / `Premium, aylık`; grup yerelleştirmesi `DailyClassical Premium`. Review screenshot'ları `design/app-store/review/premium-*.png` (1320×2868), promosyon görselleri `design/app-store/promo/*-1024.png`. RevenueCat'e In-App Purchase Key, App Store Connect API Key ve sunucu bildirimleri (V2) bağlı.
- **App Privacy** (19 Aralık'ta güncellendi): veri toplanıyor; takip için kullanılanlar ("Used to Track You") Product Interaction, Purchase History ve Device ID (Meta SDK, 1.8'den beri yalnız izleme izniyle). Etiketler `PrivacyInfo.xcprivacy` ile aynı tutulur. Kullanıcıya bağlı: Email Address, User ID, Other User Content (favoriler), Purchase History, Product Interaction, Device ID; amaçlar App Functionality, Analytics ve (Meta SDK için) Developer's Advertising. Bağlı değil: Crash Data, Performance Data.
- **İnceleme notları:** test hesabı `premium-test@dailyclassical.co` (hediye Premium). Not metni: bugünün eseri ücretsiz; Premium geçmiş eserleri, aramayı ve duvar kâğıdını (Fotoğraflar'a yalnızca ekleme izni) açar; kayıtlar Spotify'da açılır, ses akışı yok; tablolar kamu malı (Ayarlar › Painting and recording sources); hesap Ayarlar › Account › Delete account ile silinir, Apple ile giriş iptal edilir. Sürüm yayını "Manually release".
- **İnceleme süresince** `schedule.yaml` ileri bir tarihe alınmaz (boş Bugün/Kitaplık red riski).

**Mağaza metinleri** (Almanca metinler App Store Connect'te)

| | English | Türkçe |
| --- | --- | --- |
| Subtitle | One classical work a day | Her gün bir klasik eser |
| Promotional text | Today's work, a guide you read while it plays, and a painting to look at. New every day. | Günün eseri, çalarken okuyacağınız bir rehber ve bakacağınız bir tablo. Her gün yenisi. |
| Keywords | classical,music,symphony,concerto,listening guide,orchestra,composer,piano,beethoven,mozart | klasik müzik,senfoni,konçerto,dinleme rehberi,orkestra,besteci,piyano,beethoven,mozart |

Açıklama (EN): "One classical work a day, with a guide you read while it plays." ardından: her gün bir senfoni, konçerto ya da sonat, bölüm bölüm ne dinleneceği, büyük bir kayda göre zamanlanmış; dinleyiciler için yazılmış, terimlere dokununca kısa tanım; aynı dünyadan kamu malı bir tablo (Friedrich'ten Kuindzhi'ye); madde listesi (bugünün eseri ücretsiz, Spotify'da açılan kayda göre zamanlanmış duraklar, sözlük, besteci portreleri, desteklenen diller, widget'lar); Premium paragrafı (kütüphane ve arama; ömür boyu ya da 3 gün denemeli aylık); Terms/Privacy bağlantıları. TR açıklama aynı yapıda ("zamansız bir kayda göre zamanlanmış"). Tam metin App Store Connect'te.

**Görseller:** App Store Connect'te yalnız 6,3 inç yuvası dolu: `design/app-store/out-6.3/<dil>/` (1206×2622); 6,9 inç yuvası bilerek boş (`backlog.md` › Kararlar). Sıra Bugün, dinleme durakları, sözlük, Kitaplık, besteci, duvar kâğıdı. iPhone Duo görselleri `out-duo/` (`render-duo.sh`). Ham ekranlar `ios/scripts/app-store-shots.sh <simülatör-udid>` (Debug, `App/ScreenshotScene.swift` launch argümanları), çerçeve `design/app-store/frame.html` + `render.sh`. Creative assets: header 21:9 `header/header-vernet-3840x1646.jpg` (universal 16:9 PNG de var), search 3:2 `search/search-<dil>-3840x2560.jpg`.

### 7.2 Google Play

- **Kayıt:** paket `co.dailyclassical.app`, aynı ad ve aynı üç dil. Derecelendirme PEGI 3 / E10+. Mağaza görselleri `design/android/play/` (git'te yok).
- **Yol:** internal test → kapalı test (Alpha) → production. Production erişimi için 12 test kullanıcısının 14 gün kesintisiz katılımı gerekir.
- **İmza:** Play App Signing; yükleme anahtarı `android/keystore.properties` (git'te yok).
- Güncel durum ve production'dan önce bitmesi gerekenler `backlog.md` › Android ve Güvenlik denetimi'nde.

## 8. Tasarım

Uygulama tasarımı Claude Design'da; koddaki karşılıkları iOS'ta `ios/DailyClassical/DesignSystem/` (`Palette.swift`, `Typography.swift`, `Metrics.swift`), Android'de `ui/theme/` (`Palette.kt`, `Type.kt`, `Metrics.kt`). Ekranlar iOS'a göre anlatılır; Android aynı yapıyı izler, farkları §4.2'de. Kod ile bu bölüm ayrışırsa kod geçerli. Ayrıntılar İngilizce (spec dilinde).

### 8.1 Principles

- **Core moment:** the user presses play in Spotify, comes back and reads along; one hand, headphones on. No audio sync: the user scrolls by hand; the screen never dims while a piece page is open (`isIdleTimerDisabled`).
- Quiet museum wall label / concert programme: editorial, calm, generous space. The painting and the text are the product; the painting supplies the colour and the UI does not compete. No text or logos on paintings; album covers are never shown (so Spotify's artwork rules do not apply; rows are text, "Open in Spotify" deep-links to the album).
- Avoid: album-cover grids, player chrome (waveforms, progress bars), gamification (badges, points, leagues; the Daily Quiz's soft streak is the one exception), busy cards, emoji, SF Symbols.
- Never interrupt Today with a paywall. Locked Library rows stay fully visible (painting + title, small lock, no dimming).

### 8.2 Screens

System TabView: **Today · Library · Settings** + **Search** (`Tab(role: .search)`).
- **Search / Discover (Keşfet):** before anything is typed, two round tiles (Daily Quiz, Bestecinin Serüveni), then the plates Composers, Eras, Forms. Browsing is open to everyone; typing is Premium.
- **Daily Quiz:** full-screen cover. Intro → five questions with an explanation after each answer → result with streak and stats. Quiz copy says "sen" (DE "du").
- **Bestecinin Serüveni** (DE "Lebenswege"): home, one composer's moments, all myths; a moment opens in a full-screen story viewer (auto-advance 6 s, hold to pause, swipe down to close).
- **Listening Paths** (1.8): full-screen cover with its own ✕. All paths → one path (steps, progress dots) → a step (painting, why now, in this movement, stops, things to notice, "Dinledim") → end page. ‹ from a step always goes to the path page. A locked step opens a sheet, then the paywall.
- **Today:** full-bleed painting under the status bar; glass date chip (day numeral + WEEKDAY / MONTH YEAR) at safe top + 11; clear-glass "Start listening" on the painting's lower edge; caption with a 14 pt dash, composer link ›, title, italic hook, meta "1893 · About 46 minutes · 4 movements". Pages back through earlier days; pulling up opens the piece page.
- **Piece page** (no tab bar): painting → caption → header (composer ›, title, meta, hook) → The big picture → Movements table (rows jump) → per movement: summary, Main ideas, Listening stops, Things to notice, In this recording → Threads → Recommended recordings → Sources and credits. Nav: back | heart, expand. Once Movement I scrolls under the bar: back | movement switcher (I–VI) | glossary, and the floating "Open in Spotify" hides for good.
- **Sheets:** glossary term (small detent, "See all terms in Library ›"); Recordings (medium; first row = reference recording the stops follow); Composer (large: portrait, facts card, bio, "In DailyClassical"); sign-in prompt (medium); Create account / Sign in / Reset password / Check your email (large, solid).
- **Library:** large title, glass segmented All pieces | Favourites, filter chips (Form, Composer, Era menus; Glossary link). Glossary: A–Z list with index rail and search field.
- **Paywall:** full-screen cover, Friedrich *Wanderer above the Sea of Fog* on top, "More of this.", benefit lines (library, missed days, search, wallpaper, Listening Paths), two plan cards (Monthly with the trial preselected; "BEST VALUE" badge on Lifetime), solid CTA, Restore, Terms / Privacy.
- **Settings:** ACCOUNT · READING (Reminders: piece of the day, Daily Quiz and Listening Path, Theme, Language, Home Screen widget) · PREMIUM (status, Restore, Redeem a code) · PRIVACY (Ad measurement) · ABOUT (About and credits, Painting and recording sources); the Test section shows in Xcode builds, and in TestFlight after seven taps on the version row. Detail pages hide the tab bar. Account: Email, Change password | Sign out | Delete account (native alert).
- **Artwork viewer:** always black, aspect-fit, pinch / double-tap zoom to the tapped point, caption (artist, italic title + year, medium · collection · rights); wallpaper button (Premium).
- **States** on every data screen: loading (skeleton), empty, offline (only for `APIError.offline`; other errors "Something went wrong"), locked.

### 8.3 Tokens

**Colour** (light / dark):

| Token | Light | Dark | Use |
| --- | --- | --- | --- |
| bg | #F5F2EC (paper) | #111010 (ink) | screens, large sheets |
| surface | #FFFFFF | #1C1A18 | cards, grouped lists |
| ink | #1E1B17 | #F0EBE3 | primary text |
| ink2 | #5E5852 | #B3ABA1 | secondary, labels |
| ink3 | #8A837B | #7D766E | captions, faded stops, chevrons |
| rule | ink 12 % | ink 12 % | hairlines, 0.5 pt card rings |
| accent / tint | #6B4A2B (umber) | #D4AE84 (warm sand) | links, terms, stop times, solid buttons |
| onTint | #FFFFFF | #1E1B17 | text on tint |
| danger | #B3261E | #F28B82 | destructive |
| skeleton | ink 8 % | ink 8 % | loading |

Dark accent warmed so body contrast stays ≥ 4.5:1. Artwork viewer #000 with #F0EBE3 / #B3ABA1 captions. Selected tab capsule ink 12 %; current-stop halo accent 18 %; active term background accent 14 %; secondary buttons ink 8 %.

**Type:** Literata (bundled variable font, 400/500/600 + italic) for titles and reading; SF for labels, tables, buttons. Every size scales `relativeTo:` a text style.

| Role | Spec |
| --- | --- |
| Tab-root large titles | Literata 34/1.1, 500, −0.01em |
| Piece, sheet, onboarding titles | Literata 30/1.15, 500 |
| Paywall / prompt title | Literata 28/1.15 |
| Today title | Literata 30 (layout A) |
| Movement tempo, sheet titles | Literata 24/1.25 |
| Hook | Literata italic 19/1.45 (piece), 17/1.45 ink2 (Today) |
| Reading | Literata 17/1.6; measure 60–70 ch |
| Stop "What you hear" | Literata 17/1.4, 500 |
| "What is happening", secondary | SF 15/1.45 ink2 |
| Button | SF 17/600 |
| Meta / caption | SF 13–14 ink2 / SF 12 ink3 |
| Section label | SF 12/600, +0.1em, uppercase via `.textCase` |
| Stop time | SF 12/600, +0.04em, accent; untimed label Literata italic 12 ink2 |

Tabular figures for durations and the time picker.

**Spacing:** gutter 24; bar inset 16; floating bars at safe top + 11; section gaps 28–34 / 40–44; card padding 16 × 18; list rows ≥ 50; hit target ≥ 44; floating primary 40 from the bottom with a 150 pt page-colour fade. **Radii** (continuous): controls capsule; sheet 38; grouped list 22; card 16; thumbs 8 / 6.

### 8.4 Liquid Glass

- iOS only. Android draws the same controls as solid `ChromeSurface`.
- Glass only for bars and controls: tab bar, 44 pt nav circles, date chip, movement switcher, segmented control, filter chips, search field, toast, floating primary, partial sheets. Everything read is solid (stop cards, tables, plan cards, forms, lists, large sheets).
- Never glass on glass. Separate functions get separate glass (`GlassEffectContainer(spacing: 0)` so chips never merge).
- Glass is neutral, never tinted. The floating primary (clear glass, 54 pt, 32 pt side padding) stands out by size, position and shadow; solid umber 52 pt buttons on paper (paywall, sheets, onboarding).
- Reduce Transparency: glass becomes solid surface with a 1 pt outline. Text on glass: short labels only.

### 8.5 Listening stop

Rail (8 pt dot + 1 pt line, none after the last) + solid card (time / hear / happening). The stop nearest the centre of the area below the nav bar is "current" (ringed dot, card shadow); passed stops fade to ink3 with a 40 % dot, upcoming ones to ink3 with a hollow dot; summary, ideas and notes fade too, glossary terms stay accent. 200 ms ease-out, off under Reduce Motion. Glossary terms: accent text with a dotted accent underline.

### 8.6 Copy and voice

- Plain, short, warm; sentence case (uppercase is only a rendering style). Allow 30 % expansion for TR and DE.
- Typography used literally: ’ “ ” · ≈ – › …
- TR: buttons, links and nav titles short imperative ("Giriş yap"); body polite (-ın/-iniz). DE: "Sie". Only the quiz is informal (TR "sen", DE "du").
- No invented ratings, stats or numbers (app or site); no text baked into images; composer copy gender-neutral.

### 8.7 Icons

Custom SVG set in `Assets.xcassets/Icons/` (template, Preserve Vector Data): 24 pt grid, 1.75 stroke, round caps, outline only; the only filled glyph is `heart-fill`. Icons on glass are ink; the selected tab gets a 12 % ink capsule. Set: tab-today, tab-library, tab-settings, search, glossary-book, lock, expand, open-external, chevron-back, chevron-forward(-small), chevron-down, close, checkmark, reminder, share, wallpaper, offline, info, heart, heart-fill, eye, mail. No play/pause/waveform.

### 8.8 Onboarding (as built)

Over the live Today screen, swipeable, glass "Skip" to the reminder page: (1) "One classical work a day." + "Already have an account? Sign in"; (2) "Press play, then follow along." with a real current-stop card; (3) "Written for listeners." with a glossary fragment; (4) trial, only while eligible and not Premium: "The whole library, whenever you like.", the monthly price and a button that names it; the free trial appears only in the small terms (App Review 3.1.2(c)), with an equally easy "Continue with today’s piece"; (5) reminder: "When should today’s piece arrive?", 5-minute wheel (default 08:00), "Remind me at {time}" / "Not now"; (6) ad-measurement consent, only in the EU, EEA, UK and Switzerland. Paintings only, no illustrations.

### 8.9 Landing page (www.dailyclassical.co)

One page, one job: the App Store. Light/dark by system, EN/TR/DE by browser with a toggle. (1) Hero: icon + wordmark, "One classical work a day.", App Store badge, drifting paintings, a date chip advancing every 3.2 s (Vernet → Levitan → Monk); (2) pinned phone story in 3 steps (Today, listening stops with a moving highlight, glossary sheet), stacked on mobile; (3) slow paintings band with credits on hover; (4) "Today's piece is waiting.", badge + QR, no prices. Footer /support · /privacy · /terms · /imprint · /contact · language. A sticky glass capsule appears after the hero. No cookies, analytics or third-party fonts; Reduce Motion stops all motion; OG image 1200×630 (Vernet); Smart App Banner app id 6820556910.

## Eski dokümanlar

17 Ekim 2026'da silinenler (git'te `git show <commit>^:<yol>` ile okunur; commit mesajı "Docs: consolidate into project-knowledge"): `README.md` (kısaltıldı), `content/CONTENT_GUIDE.md`, `docs/BACKLOG.md`, `docs/CONTENT_STATUS.md`, `docs/APP_STORE.md` (RevenueCat ve App Store Connect adım adım kurulum rehberi), `content/research/retime-needed.md`, `content/research/BATCH-2026-10.md`, 50 `content/research/*.shared.md`, `design/SPEC.md` (ilk tam tasarım spec'i), `design/AUDIT.md`, `design/VISUAL-REVIEW.md`, `design/LANDING_BRIEF.md`, `design/ONBOARDING_BRIEF*.md`, `design/strings-en.md`, `design/icons/README.md`, `project-knowledge/DailyClassical – Design Brief.md`, `project-knowledge/dailyclassical-launch-content.md`.
