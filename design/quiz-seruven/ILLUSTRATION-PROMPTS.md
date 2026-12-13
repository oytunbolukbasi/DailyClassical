# Serüven ve maskot: görsel üretim istemleri (Higgsfield, Nano Banana 3)

12 Aralık 2026 · Tur 2. Karar: Serüven kanca illüstrasyonları ve maskot pozları görsel modelle üretilecek; SVG ile çizilmeyecek.
Bu dosya `design/quiz-seruven/tools/prompts.py` içinden üretilir; canvas’taki “İllüstrasyon istemleri” panoları aynı metni taşır.
Sahne tarifleri: `content/drafts/quiz-seruven-pilot/seruven-beethoven.md` (A1, B1, C1, D1).

## 1. Stil rehberi (Yön A: mürekkep ve suluboya)

| Renk | Hex | Kullanım |
|---|---|---|
| Mürekkep | `#2A2420` | Çizgi; koyular umber + mürekkep karışımı |
| Umber | `#6B5443` | Ceket, gölge, gece yıkaması |
| Kum | `#D9BE96` | Duvar, ahşap, mum ışığı |
| Ten | `#E8C7A6` | Yüz ve eller |
| Atkı kırmızısı | `#B4382A` | Her görselde tek bir yerde |
| Kâğıt | `#F4EDDF` | Zemin; her yerde alttan görünür |

- **Çizgi:** sıcak siyah mürekkep, hafif düzensiz, iki ucu incelen divit çizgisi. Dış kontur daha dolgun, iç ayrıntı kıl inceliğinde. Yüz ve eller birkaç kararlı çizgiyle.
- **Yıkama:** saydam suluboya, bir ya da iki kat; çizgiden hafifçe kaçık; kenarda temiz birikme; bol boş kâğıt. Gri ve çamurlu yıkama yok (Tur 1’deki ceket hatası). Koyular umber + mürekkep karışımı tek düz kat.
- **Palet:** beş renk ve kâğıt. Kırmızı her görselde tek bir yerde (aşağıda sahne başına yazılı).
- **Kâğıt:** sıcak krem, ince dokulu suluboya kâğıdı; vinyet, çerçeve, yırtık kenar yok.
- **Işık:** tek kaynak (mum, pencere, sahne ışığı, fener). Işık boş kâğıt ve kum yıkamasıyla; karanlık tek düz koyu katla verilir.
- **Kadraj:** dikey 9:16. Üst %30 sakin (başlık uygulamada oraya yazılır; görselin içine yazı gömülmez, §8.6). Özne alt yarıda. Telefonda 9:19,5’e kırpıldığı için sağ ve sol %10’da önemli ayrıntı olmaz. Alt yarıdaki orta kare, Keşfet kartı (1:1) ve şerit kartı (3:4) kırpımıdır.
- **Başlık rengi:** üst bölge koyuysa başlık kâğıt rengi, açıksa mürekkep rengi yazılır; her görselin künyesinde `titleTone` olarak tutulur.
- **Tek sürüm:** karanlık mod varyantı yok; görseller tablo gibi tek sürüm.
- **Çıktı:** en az 1440 × 2560 px, PNG ya da yüksek kalite JPEG; dosya adı madde kimliğiyle.

### Stil bloğu (her sahne isteminin başına eklenir)

```
Editorial ink-and-wash illustration, like a page from a mid-century magazine cartoonist’s sketchbook. LINE: confident dip-pen line in warm black ink (#2A2420), slightly irregular, tapered at both ends, drawn once and only occasionally restated; heavier on outer contours, hair-thin for interior detail; faces and hands built from a few decisive lines. WASH: transparent watercolour in one or two glazes, laid slightly off-register from the line, with clean pooled edges and a lot of untouched paper; washes stay luminous and warm, never grey, never muddy, never airbrushed, never opaque. Darks are built from umber plus ink in an even glaze, not from black fill. PALETTE, strictly five colours: ink #2A2420, umber #6B5443, sand #D9BE96, skin #E8C7A6, and one single small accent of red #B4382A used in exactly one place in the image. No other hues. PAPER: warm cream cold-press watercolour paper (#F4EDDF) with fine visible grain showing through everywhere; no vignette, no border, no torn edges. SPACE: shallow, flat, like a stage set; simple shapes; period detail (Vienna, early 19th century) suggested with few objects. TONE: adult, quiet, museum-like, with dry humour at most; never cute.
```

### Kadraj bloğu (her sahne isteminin sonuna eklenir)

```
FRAMING: vertical 9:16 story card. Keep the top 30% of the image calm and almost empty (one even wash or bare paper; no objects, no faces, no strong contrast): a title is set there in the app. Main subject in the lower half. Keep important detail out of the outer 10% on the left and right (the card is cropped to 9:19.5 on the phone) and inside a central square in the lower half (used for square and 3:4 thumbnails). No text, letters, numbers, legible handwriting or legible music notation anywhere; no signature, watermark, logo or frame.
```

### Negatif istem (bütün sahneler)

```
text, letters, words, numbers, captions, legible handwriting, signature, watermark, logo, frame, border, vignette, photorealism, photograph, 3D render, plastic, glossy, digital airbrush, soft gradient shading, heavy black fill, muddy grey wash, neutral grey, blue, green, purple, saturated colour, more than one red element, paper cut-out, layered paper collage, flat vector art, thick uniform outline, sticker, chibi, big-eyed cartoon, Duolingo-style mascot, anime, manga, Disney, Pixar, tears, melodrama, clutching the head, ear trumpet used as a joke, modern objects, electric light, wristwatch, extra fingers, deformed hands, detailed faces in a crowd
```

### Üretim sırası

1. Önce A sahnesi, 4 deneme. En iyisi “stil çapası” olur ve sonraki bütün üretimlere stil referansı olarak eklenir (Tur 1 görselinin yerine).
2. B, C, D aynı çapa ile üretilir; dört görsel yan yana karşılaştırılır (çizgi kalınlığı, yıkama saydamlığı, kırmızının tekliği, üst %30).
3. Onaydan sonra seri üretim: her madde için yalnız SCENE–RED bölümü yazılır; stil, kadraj ve negatif bloklar sabit kalır.

## 2. Pilot sahneler

### A · Heiligenstadt Vasiyeti, 1802

- **Dosya:** `seruven-beethoven-heiligenstadt-1802.png` · **Oran:** 9:16 · **Başlık rengi:** Başlık açık renk (kâğıt #F4EDDF) – üst bölge koyu · **Kırmızı:** Boyun atkısı
- **Eklenecek referans görseller:**
  - design/quiz-seruven/assets/ill/a-mascot.png (Tur 1, Yön A): çizgi karakteri ve palet için. Ceketteki gri, çamurlu yıkamayı örnek ALMA; istem bunu açıkça yasaklıyor.
  - Christian Horneman, minyatür, 1803: https://commons.wikimedia.org/wiki/File:Beethoven_Hornemann.jpg (31 yaşındaki yüz: koyu, dağınık saç, favori, yüksek yaka)
  - Joseph Willibrord Mähler, y. 1804–05: https://commons.wikimedia.org/wiki/File:M%C3%A4hler_-_Ludwig_van_Beethoven,_um_1804-1805.png (aynı dönem, saç ve yüz hattı)
  - Stieler 1820 portresini EKLEME: yanlış dönem, kır saç.

**İstem**

```
Editorial ink-and-wash illustration, like a page from a mid-century magazine cartoonist’s sketchbook. LINE: confident dip-pen line in warm black ink (#2A2420), slightly irregular, tapered at both ends, drawn once and only occasionally restated; heavier on outer contours, hair-thin for interior detail; faces and hands built from a few decisive lines. WASH: transparent watercolour in one or two glazes, laid slightly off-register from the line, with clean pooled edges and a lot of untouched paper; washes stay luminous and warm, never grey, never muddy, never airbrushed, never opaque. Darks are built from umber plus ink in an even glaze, not from black fill. PALETTE, strictly five colours: ink #2A2420, umber #6B5443, sand #D9BE96, skin #E8C7A6, and one single small accent of red #B4382A used in exactly one place in the image. No other hues. PAPER: warm cream cold-press watercolour paper (#F4EDDF) with fine visible grain showing through everywhere; no vignette, no border, no torn edges. SPACE: shallow, flat, like a stage set; simple shapes; period detail (Vienna, early 19th century) suggested with few objects. TONE: adult, quiet, museum-like, with dry humour at most; never cute.

SCENE: night, late autumn 1802, a low-ceilinged room in a village house outside Vienna. A man of thirty-one with dark, unruly hair and sideburns, high shirt collar, plain dark coat, sits side-on (strict profile, facing left) at a plain wooden table. One candle stands on the table in front of him. His pen is lifted just above a sheet of paper; he is not writing, he is looking past the candle. Through a small window on the left wall: dark vine rows on a hillside and a church tower, no lights. MOOD: stillness and isolation, no melodrama, no tears, hands calm. LIGHT: the candle is the only light. A small halo of bare paper around the flame; warm sand wash on the table top, the sheet, his face in profile and his hand; everything else under one even, deep umber-and-ink glaze, darkest at the top. His back dissolves into the dark. COMPOSITION: figure and candle in the lower right third; the upper half is dark wall, left empty for the title; the window sits small at mid-left, below the title zone. RED: the only red is his neckcloth, a small note at the collar.

FRAMING: vertical 9:16 story card. Keep the top 30% of the image calm and almost empty (one even wash or bare paper; no objects, no faces, no strong contrast): a title is set there in the app. Main subject in the lower half. Keep important detail out of the outer 10% on the left and right (the card is cropped to 9:19.5 on the phone) and inside a central square in the lower half (used for square and 3:4 thumbnails). No text, letters, numbers, legible handwriting or legible music notation anywhere; no signature, watermark, logo or frame.
```

**Negatif istem**

```
text, letters, words, numbers, captions, legible handwriting, signature, watermark, logo, frame, border, vignette, photorealism, photograph, 3D render, plastic, glossy, digital airbrush, soft gradient shading, heavy black fill, muddy grey wash, neutral grey, blue, green, purple, saturated colour, more than one red element, paper cut-out, layered paper collage, flat vector art, thick uniform outline, sticker, chibi, big-eyed cartoon, Duolingo-style mascot, anime, manga, Disney, Pixar, tears, melodrama, clutching the head, ear trumpet used as a joke, modern objects, electric light, wristwatch, extra fingers, deformed hands, detailed faces in a crowd
```

### B · Eroica ve Napolyon, 1804

- **Dosya:** `seruven-beethoven-eroica-1804.png` · **Oran:** 9:16 · **Başlık rengi:** Başlık koyu (mürekkep #1E1B17) – üst bölge açık duvar · **Kırmızı:** Gazete başlığındaki tek şerit
- **Eklenecek referans görseller:**
  - design/quiz-seruven/assets/ill/a-mascot.png (Tur 1, Yön A): çizgi karakteri ve palet için. Ceketteki gri, çamurlu yıkamayı örnek ALMA; istem bunu açıkça yasaklıyor.
  - Joseph Willibrord Mähler, y. 1804–05: https://commons.wikimedia.org/wiki/File:M%C3%A4hler_-_Ludwig_van_Beethoven,_um_1804-1805.png (1804–05: tam bu yılların yüzü ve kıyafeti)
  - Christian Horneman, minyatür, 1803: https://commons.wikimedia.org/wiki/File:Beethoven_Hornemann.jpg
  - İsteğe bağlı nesne referansı: https://commons.wikimedia.org/wiki/File:Eroica_Beethoven_title.jpg (başlık sayfasının oranı; yazı okunmayacak)

**İstem**

```
Editorial ink-and-wash illustration, like a page from a mid-century magazine cartoonist’s sketchbook. LINE: confident dip-pen line in warm black ink (#2A2420), slightly irregular, tapered at both ends, drawn once and only occasionally restated; heavier on outer contours, hair-thin for interior detail; faces and hands built from a few decisive lines. WASH: transparent watercolour in one or two glazes, laid slightly off-register from the line, with clean pooled edges and a lot of untouched paper; washes stay luminous and warm, never grey, never muddy, never airbrushed, never opaque. Darks are built from umber plus ink in an even glaze, not from black fill. PALETTE, strictly five colours: ink #2A2420, umber #6B5443, sand #D9BE96, skin #E8C7A6, and one single small accent of red #B4382A used in exactly one place in the image. No other hues. PAPER: warm cream cold-press watercolour paper (#F4EDDF) with fine visible grain showing through everywhere; no vignette, no border, no torn edges. SPACE: shallow, flat, like a stage set; simple shapes; period detail (Vienna, early 19th century) suggested with few objects. TONE: adult, quiet, museum-like, with dry humour at most; never cute.

SCENE: a composer’s lodging in Vienna, spring 1804, daylight from a tall window on the right. A cluttered table: a large manuscript score open at its title page, a quill, an inkwell, a folded newspaper. A man in his early thirties, dark unruly hair, stands at the table with his back half-turned to us (three-quarter back view; we see the cheek and the line of the jaw, not the full face). One hand lies flat on the title page; the other grips the folded newspaper. MOOD: the second before anger; a held breath. Nothing is torn yet. LIGHT: a strong diagonal of window light falls from upper right to lower left across bare plastered wall and table, left as untouched paper; the rest of the wall in a pale sand wash; the figure in umber. COMPOSITION: table and figure along the bottom third; the upper left half is bare wall for the title. RED: the only red is one small stripe on the newspaper’s masthead (a tricolour hint drawn as ink, bare paper and red). The writing on the score and the newspaper is illegible scribble.

FRAMING: vertical 9:16 story card. Keep the top 30% of the image calm and almost empty (one even wash or bare paper; no objects, no faces, no strong contrast): a title is set there in the app. Main subject in the lower half. Keep important detail out of the outer 10% on the left and right (the card is cropped to 9:19.5 on the phone) and inside a central square in the lower half (used for square and 3:4 thumbnails). No text, letters, numbers, legible handwriting or legible music notation anywhere; no signature, watermark, logo or frame.
```

**Negatif istem**

```
text, letters, words, numbers, captions, legible handwriting, signature, watermark, logo, frame, border, vignette, photorealism, photograph, 3D render, plastic, glossy, digital airbrush, soft gradient shading, heavy black fill, muddy grey wash, neutral grey, blue, green, purple, saturated colour, more than one red element, paper cut-out, layered paper collage, flat vector art, thick uniform outline, sticker, chibi, big-eyed cartoon, Duolingo-style mascot, anime, manga, Disney, Pixar, tears, melodrama, clutching the head, ear trumpet used as a joke, modern objects, electric light, wristwatch, extra fingers, deformed hands, detailed faces in a crowd
```

### C · 9. Senfoni’nin prömiyeri, 1824

- **Dosya:** `seruven-beethoven-ninth-1824.png` · **Oran:** 9:16 · **Başlık rengi:** Başlık açık renk (kâğıt #F4EDDF) – üst bölge koyu sahne üstü · **Kırmızı:** Beethoven’ın boyun atkısı
- **Eklenecek referans görseller:**
  - design/quiz-seruven/assets/ill/a-mascot.png (Tur 1, Yön A): çizgi karakteri ve palet için. Ceketteki gri, çamurlu yıkamayı örnek ALMA; istem bunu açıkça yasaklıyor.
  - Ferdinand Georg Waldmüller, 1823: Commons’ta “Beethoven Waldmüller 1823” araması (dosya adı doğrulanmadı; yüklemeden önce lisans satırını kontrol et) (53 yaş: kır, kabarık saç, tıknaz yapı)
  - Joseph Karl Stieler, 1820: https://commons.wikimedia.org/wiki/File:Joseph_Karl_Stieler%27s_Beethoven_mit_dem_Manuskript_der_Missa_solemnis.jpg (saç kütlesi ve kırmızı atkı)

**İstem**

```
Editorial ink-and-wash illustration, like a page from a mid-century magazine cartoonist’s sketchbook. LINE: confident dip-pen line in warm black ink (#2A2420), slightly irregular, tapered at both ends, drawn once and only occasionally restated; heavier on outer contours, hair-thin for interior detail; faces and hands built from a few decisive lines. WASH: transparent watercolour in one or two glazes, laid slightly off-register from the line, with clean pooled edges and a lot of untouched paper; washes stay luminous and warm, never grey, never muddy, never airbrushed, never opaque. Darks are built from umber plus ink in an even glaze, not from black fill. PALETTE, strictly five colours: ink #2A2420, umber #6B5443, sand #D9BE96, skin #E8C7A6, and one single small accent of red #B4382A used in exactly one place in the image. No other hues. PAPER: warm cream cold-press watercolour paper (#F4EDDF) with fine visible grain showing through everywhere; no vignette, no border, no torn edges. SPACE: shallow, flat, like a stage set; simple shapes; period detail (Vienna, early 19th century) suggested with few objects. TONE: adult, quiet, museum-like, with dry humour at most; never cute.

SCENE: Kärntnertortheater, Vienna, 7 May 1824, seen from the wings of a candle-lit stage. A crowded orchestra and chorus in full sound: bows at many angles, open mouths, music stands with candles; the musicians are small simple figures, faces reduced to a few marks. HISTORICAL ACCURACY: Beethoven did NOT conduct this premiere. The official conductor, Michael Umlauf (a slim man in a dark tailcoat, neat hair, baton in hand), stands at the conductor’s desk in front of the orchestra and leads it. Beside him, a little to one side and slightly apart, stands Beethoven: a stocky man of fifty-three with wild grey hair and a dark coat, seen three-quarters from behind, head bowed over an open score on a music stand, one hand lifted, beating time for himself from the score, absorbed and alone in it; he holds no baton and the players watch Umlauf, not him. Beyond them, out of focus, the audience as soft sand-coloured dots in boxes. Nobody touches Beethoven and nobody is turning him round. MOOD: overwhelming sound drawn as silence; one man alone inside it, following music he cannot hear. LIGHT: warm footlight glow from below in sand and bare paper on the players, on Umlauf’s baton and on Beethoven’s lifted hand and score; above them the fly space and the proscenium in one even deep umber-and-ink glaze. COMPOSITION: musicians, Umlauf and Beethoven in the lower half, Beethoven the larger and nearer figure; the upper half is the dark space above the stage, left empty for the title; a dark wing flat may close the left edge. RED: the only red is his neckcloth, so the eye finds him in the crowd.

FRAMING: vertical 9:16 story card. Keep the top 30% of the image calm and almost empty (one even wash or bare paper; no objects, no faces, no strong contrast): a title is set there in the app. Main subject in the lower half. Keep important detail out of the outer 10% on the left and right (the card is cropped to 9:19.5 on the phone) and inside a central square in the lower half (used for square and 3:4 thumbnails). No text, letters, numbers, legible handwriting or legible music notation anywhere; no signature, watermark, logo or frame.
```

**Negatif istem**

```
text, letters, words, numbers, captions, legible handwriting, signature, watermark, logo, frame, border, vignette, photorealism, photograph, 3D render, plastic, glossy, digital airbrush, soft gradient shading, heavy black fill, muddy grey wash, neutral grey, blue, green, purple, saturated colour, more than one red element, paper cut-out, layered paper collage, flat vector art, thick uniform outline, sticker, chibi, big-eyed cartoon, Duolingo-style mascot, anime, manga, Disney, Pixar, tears, melodrama, clutching the head, ear trumpet used as a joke, modern objects, electric light, wristwatch, extra fingers, deformed hands, detailed faces in a crowd
```

### D · Efsane mi, gerçek mi? “Kader kapıyı çalıyor”

- **Dosya:** `seruven-myth-fate-knocks.png` · **Oran:** 9:16 · **Başlık rengi:** Başlık açık renk (kâğıt #F4EDDF) – üst bölge koyu sıva · **Kırmızı:** Kapının yanındaki zil ipinin püskülü
- **Eklenecek referans görseller:**
  - design/quiz-seruven/assets/ill/a-mascot.png (Tur 1, Yön A): çizgi karakteri ve palet için. Ceketteki gri, çamurlu yıkamayı örnek ALMA; istem bunu açıkça yasaklıyor.
  - Yüz referansı yok: sahnede figür yok.

**İstem**

```
Editorial ink-and-wash illustration, like a page from a mid-century magazine cartoonist’s sketchbook. LINE: confident dip-pen line in warm black ink (#2A2420), slightly irregular, tapered at both ends, drawn once and only occasionally restated; heavier on outer contours, hair-thin for interior detail; faces and hands built from a few decisive lines. WASH: transparent watercolour in one or two glazes, laid slightly off-register from the line, with clean pooled edges and a lot of untouched paper; washes stay luminous and warm, never grey, never muddy, never airbrushed, never opaque. Darks are built from umber plus ink in an even glaze, not from black fill. PALETTE, strictly five colours: ink #2A2420, umber #6B5443, sand #D9BE96, skin #E8C7A6, and one single small accent of red #B4382A used in exactly one place in the image. No other hues. PAPER: warm cream cold-press watercolour paper (#F4EDDF) with fine visible grain showing through everywhere; no vignette, no border, no torn edges. SPACE: shallow, flat, like a stage set; simple shapes; period detail (Vienna, early 19th century) suggested with few objects. TONE: adult, quiet, museum-like, with dry humour at most; never cute.

SCENE: a heavy wooden door in a dim Viennese stairwell, early 19th century, lit from below by a lantern standing on the stone floor at lower left. No figure. On the door, four strong cast shadows of a knocking fist in a row at knocker height: three short, compact shadows and a fourth, longer one (short, short, short, long). Plank joints, iron hinges and a ring handle drawn with a few lines. MOOD: a story told in a low voice; a little theatrical, a little dry. LIGHT: lantern glow as bare paper and sand low on the door and floor, fading upward; the plaster wall above the door in one even deep umber-and-ink glaze. COMPOSITION: the door fills the lower 60%, centred; the upper 30% is dark plaster, empty for the title. RED: the only red is the small tassel of a bell-pull hanging beside the door.

FRAMING: vertical 9:16 story card. Keep the top 30% of the image calm and almost empty (one even wash or bare paper; no objects, no faces, no strong contrast): a title is set there in the app. Main subject in the lower half. Keep important detail out of the outer 10% on the left and right (the card is cropped to 9:19.5 on the phone) and inside a central square in the lower half (used for square and 3:4 thumbnails). No text, letters, numbers, legible handwriting or legible music notation anywhere; no signature, watermark, logo or frame.
```

**Negatif istem**

```
text, letters, words, numbers, captions, legible handwriting, signature, watermark, logo, frame, border, vignette, photorealism, photograph, 3D render, plastic, glossy, digital airbrush, soft gradient shading, heavy black fill, muddy grey wash, neutral grey, blue, green, purple, saturated colour, more than one red element, paper cut-out, layered paper collage, flat vector art, thick uniform outline, sticker, chibi, big-eyed cartoon, Duolingo-style mascot, anime, manga, Disney, Pixar, tears, melodrama, clutching the head, ear trumpet used as a joke, modern objects, electric light, wristwatch, extra fingers, deformed hands, detailed faces in a crowd
```

## 3. Maskot: 6 poz + 3 statik poz

Her poz tek kare. Hareket uygulamada basit dönüşümlerle verilir (nefes, hafif yaylanma, küçük dönüşler); kare kare animasyon yok. Ayrıntı: canvas’ta “Maskot pozları ve hareket” panosu.

- **Oran:** 5:6 (yoksa 4:5 üretip kırp); S1 için 1:1. **Zemin:** düz beyaz; üretimden sonra zemin silinir, 720 × 864 px (@3x; 240 × 288 pt) saydam PNG olarak dışa aktarılır. Bütün pozlarda figür aynı ölçekte ve aynı çapa noktasında (alt orta).
- **Referans görseller (her poz için aynı):**
  - design/quiz-seruven/assets/ill/a-mascot.png (Tur 1, Yön A): çizgi karakteri ve palet için. Ceketteki gri, çamurlu yıkamayı örnek ALMA; istem bunu açıkça yasaklıyor.
  - Joseph Karl Stieler, 1820: https://commons.wikimedia.org/wiki/File:Joseph_Karl_Stieler%27s_Beethoven_mit_dem_Manuskript_der_Missa_solemnis.jpg (yüz, saç, kırmızı atkı)
  - M1 onaylandıktan sonra M1’in kendisi: diğer bütün pozlara “karakter referansı” olarak eklenir.
- **Karanlık mod:** önce aynı kare kâğıt rengi yuvarlak zemin üzerinde denenir; yetmezse onaylı pozdan “çizgiler krem, yıkamalar aynı” varyantı üretilir (açık soru).
- **44 pt ve altı:** yıkamasız, yalnız çizgili baş. Onaylı M1’den vektör olarak çizilir (model üretimi değil).

### Karakter bloğu

```
CHARACTER (identical in every image): bust of Ludwig van Beethoven as a mature editorial caricature, about fifty years old. Large head, wild swept-back grey-brown hair as one big mass with a few drawn locks, heavy dark brows, small sharp eyes, broad nose, wide firm mouth, strong cleft chin. High white shirt-collar points, red neckcloth (the only red in the image), dark umber coat with wide lapels. Humour: famously grumpy but secretly pleased; the joke is in the face, never in his deafness. FRAMING: one figure, three-quarter front view, cropped at mid-chest, centred, same scale and same position in every image: top of the hair 6% below the top edge, the bust running off the bottom edge. Aspect ratio 5:6 (4:5 if 5:6 is not offered). Plain flat pure white background (#FFFFFF), no paper texture behind the figure, no ground shadow, no props other than those named. The background is removed afterwards.
```

### M1 · Bekliyor

- **Dosya:** `mascot-idle.png`

```
Editorial ink-and-wash illustration, like a page from a mid-century magazine cartoonist’s sketchbook. LINE: confident dip-pen line in warm black ink (#2A2420), slightly irregular, tapered at both ends, drawn once and only occasionally restated; heavier on outer contours, hair-thin for interior detail; faces and hands built from a few decisive lines. WASH: transparent watercolour in one or two glazes, laid slightly off-register from the line, with clean pooled edges and a lot of untouched paper; washes stay luminous and warm, never grey, never muddy, never airbrushed, never opaque. Darks are built from umber plus ink in an even glaze, not from black fill. PALETTE, strictly five colours: ink #2A2420, umber #6B5443, sand #D9BE96, skin #E8C7A6, and one single small accent of red #B4382A used in exactly one place in the image. No other hues. PAPER: warm cream cold-press watercolour paper (#F4EDDF) with fine visible grain showing through everywhere; no vignette, no border, no torn edges. SPACE: shallow, flat, like a stage set; simple shapes; period detail (Vienna, early 19th century) suggested with few objects. TONE: adult, quiet, museum-like, with dry humour at most; never cute.

CHARACTER (identical in every image): bust of Ludwig van Beethoven as a mature editorial caricature, about fifty years old. Large head, wild swept-back grey-brown hair as one big mass with a few drawn locks, heavy dark brows, small sharp eyes, broad nose, wide firm mouth, strong cleft chin. High white shirt-collar points, red neckcloth (the only red in the image), dark umber coat with wide lapels. Humour: famously grumpy but secretly pleased; the joke is in the face, never in his deafness. FRAMING: one figure, three-quarter front view, cropped at mid-chest, centred, same scale and same position in every image: top of the hair 6% below the top edge, the bust running off the bottom edge. Aspect ratio 5:6 (4:5 if 5:6 is not offered). Plain flat pure white background (#FFFFFF), no paper texture behind the figure, no ground shadow, no props other than those named. The background is removed afterwards.

POSE: Arms crossed, a quill held upright in his right hand. Eyes glance sideways toward the viewer; one corner of the mouth is very slightly lifted. Waiting, mildly impatient.
```

### M2 · Düşünüyor

- **Dosya:** `mascot-thinking.png`

```
Editorial ink-and-wash illustration, like a page from a mid-century magazine cartoonist’s sketchbook. LINE: confident dip-pen line in warm black ink (#2A2420), slightly irregular, tapered at both ends, drawn once and only occasionally restated; heavier on outer contours, hair-thin for interior detail; faces and hands built from a few decisive lines. WASH: transparent watercolour in one or two glazes, laid slightly off-register from the line, with clean pooled edges and a lot of untouched paper; washes stay luminous and warm, never grey, never muddy, never airbrushed, never opaque. Darks are built from umber plus ink in an even glaze, not from black fill. PALETTE, strictly five colours: ink #2A2420, umber #6B5443, sand #D9BE96, skin #E8C7A6, and one single small accent of red #B4382A used in exactly one place in the image. No other hues. PAPER: warm cream cold-press watercolour paper (#F4EDDF) with fine visible grain showing through everywhere; no vignette, no border, no torn edges. SPACE: shallow, flat, like a stage set; simple shapes; period detail (Vienna, early 19th century) suggested with few objects. TONE: adult, quiet, museum-like, with dry humour at most; never cute.

CHARACTER (identical in every image): bust of Ludwig van Beethoven as a mature editorial caricature, about fifty years old. Large head, wild swept-back grey-brown hair as one big mass with a few drawn locks, heavy dark brows, small sharp eyes, broad nose, wide firm mouth, strong cleft chin. High white shirt-collar points, red neckcloth (the only red in the image), dark umber coat with wide lapels. Humour: famously grumpy but secretly pleased; the joke is in the face, never in his deafness. FRAMING: one figure, three-quarter front view, cropped at mid-chest, centred, same scale and same position in every image: top of the hair 6% below the top edge, the bust running off the bottom edge. Aspect ratio 5:6 (4:5 if 5:6 is not offered). Plain flat pure white background (#FFFFFF), no paper texture behind the figure, no ground shadow, no props other than those named. The background is removed afterwards.

POSE: The feather tip of the quill rests against his chin; the other arm stays folded. Eyes look up and to one side; one brow raised. Weighing an answer.
```

### M3 · Doğru

- **Dosya:** `mascot-correct.png`

```
Editorial ink-and-wash illustration, like a page from a mid-century magazine cartoonist’s sketchbook. LINE: confident dip-pen line in warm black ink (#2A2420), slightly irregular, tapered at both ends, drawn once and only occasionally restated; heavier on outer contours, hair-thin for interior detail; faces and hands built from a few decisive lines. WASH: transparent watercolour in one or two glazes, laid slightly off-register from the line, with clean pooled edges and a lot of untouched paper; washes stay luminous and warm, never grey, never muddy, never airbrushed, never opaque. Darks are built from umber plus ink in an even glaze, not from black fill. PALETTE, strictly five colours: ink #2A2420, umber #6B5443, sand #D9BE96, skin #E8C7A6, and one single small accent of red #B4382A used in exactly one place in the image. No other hues. PAPER: warm cream cold-press watercolour paper (#F4EDDF) with fine visible grain showing through everywhere; no vignette, no border, no torn edges. SPACE: shallow, flat, like a stage set; simple shapes; period detail (Vienna, early 19th century) suggested with few objects. TONE: adult, quiet, museum-like, with dry humour at most; never cute.

CHARACTER (identical in every image): bust of Ludwig van Beethoven as a mature editorial caricature, about fifty years old. Large head, wild swept-back grey-brown hair as one big mass with a few drawn locks, heavy dark brows, small sharp eyes, broad nose, wide firm mouth, strong cleft chin. High white shirt-collar points, red neckcloth (the only red in the image), dark umber coat with wide lapels. Humour: famously grumpy but secretly pleased; the joke is in the face, never in his deafness. FRAMING: one figure, three-quarter front view, cropped at mid-chest, centred, same scale and same position in every image: top of the hair 6% below the top edge, the bust running off the bottom edge. Aspect ratio 5:6 (4:5 if 5:6 is not offered). Plain flat pure white background (#FFFFFF), no paper texture behind the figure, no ground shadow, no props other than those named. The background is removed afterwards.

POSE: Arms crossed. He is caught trying not to smile: lips pressed together, one corner escaping upward, brows lifting, eyes straight at the viewer.
```

### M4 · Yanlış

- **Dosya:** `mascot-wrong.png`

```
Editorial ink-and-wash illustration, like a page from a mid-century magazine cartoonist’s sketchbook. LINE: confident dip-pen line in warm black ink (#2A2420), slightly irregular, tapered at both ends, drawn once and only occasionally restated; heavier on outer contours, hair-thin for interior detail; faces and hands built from a few decisive lines. WASH: transparent watercolour in one or two glazes, laid slightly off-register from the line, with clean pooled edges and a lot of untouched paper; washes stay luminous and warm, never grey, never muddy, never airbrushed, never opaque. Darks are built from umber plus ink in an even glaze, not from black fill. PALETTE, strictly five colours: ink #2A2420, umber #6B5443, sand #D9BE96, skin #E8C7A6, and one single small accent of red #B4382A used in exactly one place in the image. No other hues. PAPER: warm cream cold-press watercolour paper (#F4EDDF) with fine visible grain showing through everywhere; no vignette, no border, no torn edges. SPACE: shallow, flat, like a stage set; simple shapes; period detail (Vienna, early 19th century) suggested with few objects. TONE: adult, quiet, museum-like, with dry humour at most; never cute.

CHARACTER (identical in every image): bust of Ludwig van Beethoven as a mature editorial caricature, about fifty years old. Large head, wild swept-back grey-brown hair as one big mass with a few drawn locks, heavy dark brows, small sharp eyes, broad nose, wide firm mouth, strong cleft chin. High white shirt-collar points, red neckcloth (the only red in the image), dark umber coat with wide lapels. Humour: famously grumpy but secretly pleased; the joke is in the face, never in his deafness. FRAMING: one figure, three-quarter front view, cropped at mid-chest, centred, same scale and same position in every image: top of the hair 6% below the top edge, the bust running off the bottom edge. Aspect ratio 5:6 (4:5 if 5:6 is not offered). Plain flat pure white background (#FFFFFF), no paper texture behind the figure, no ground shadow, no props other than those named. The background is removed afterwards.

POSE: Affectionately disappointed, not angry: eyes closed, inner ends of the brows tilted up, head tipped slightly to one side, one open hand raised a little as if to say “never mind”.
```

### M5 · 5/5 kutlaması

- **Dosya:** `mascot-perfect.png`

```
Editorial ink-and-wash illustration, like a page from a mid-century magazine cartoonist’s sketchbook. LINE: confident dip-pen line in warm black ink (#2A2420), slightly irregular, tapered at both ends, drawn once and only occasionally restated; heavier on outer contours, hair-thin for interior detail; faces and hands built from a few decisive lines. WASH: transparent watercolour in one or two glazes, laid slightly off-register from the line, with clean pooled edges and a lot of untouched paper; washes stay luminous and warm, never grey, never muddy, never airbrushed, never opaque. Darks are built from umber plus ink in an even glaze, not from black fill. PALETTE, strictly five colours: ink #2A2420, umber #6B5443, sand #D9BE96, skin #E8C7A6, and one single small accent of red #B4382A used in exactly one place in the image. No other hues. PAPER: warm cream cold-press watercolour paper (#F4EDDF) with fine visible grain showing through everywhere; no vignette, no border, no torn edges. SPACE: shallow, flat, like a stage set; simple shapes; period detail (Vienna, early 19th century) suggested with few objects. TONE: adult, quiet, museum-like, with dry humour at most; never cute.

CHARACTER (identical in every image): bust of Ludwig van Beethoven as a mature editorial caricature, about fifty years old. Large head, wild swept-back grey-brown hair as one big mass with a few drawn locks, heavy dark brows, small sharp eyes, broad nose, wide firm mouth, strong cleft chin. High white shirt-collar points, red neckcloth (the only red in the image), dark umber coat with wide lapels. Humour: famously grumpy but secretly pleased; the joke is in the face, never in his deafness. FRAMING: one figure, three-quarter front view, cropped at mid-chest, centred, same scale and same position in every image: top of the hair 6% below the top edge, the bust running off the bottom edge. Aspect ratio 5:6 (4:5 if 5:6 is not offered). Plain flat pure white background (#FFFFFF), no paper texture behind the figure, no ground shadow, no props other than those named. The background is removed afterwards.

POSE: Conducting in triumph: both arms raised high, a thin baton in the right hand, head thrown back, open-mouthed grin, hair flying outward. Hands may touch the side edges of the frame.
```

### M6 · Yarın gel

- **Dosya:** `mascot-tomorrow.png`

```
Editorial ink-and-wash illustration, like a page from a mid-century magazine cartoonist’s sketchbook. LINE: confident dip-pen line in warm black ink (#2A2420), slightly irregular, tapered at both ends, drawn once and only occasionally restated; heavier on outer contours, hair-thin for interior detail; faces and hands built from a few decisive lines. WASH: transparent watercolour in one or two glazes, laid slightly off-register from the line, with clean pooled edges and a lot of untouched paper; washes stay luminous and warm, never grey, never muddy, never airbrushed, never opaque. Darks are built from umber plus ink in an even glaze, not from black fill. PALETTE, strictly five colours: ink #2A2420, umber #6B5443, sand #D9BE96, skin #E8C7A6, and one single small accent of red #B4382A used in exactly one place in the image. No other hues. PAPER: warm cream cold-press watercolour paper (#F4EDDF) with fine visible grain showing through everywhere; no vignette, no border, no torn edges. SPACE: shallow, flat, like a stage set; simple shapes; period detail (Vienna, early 19th century) suggested with few objects. TONE: adult, quiet, museum-like, with dry humour at most; never cute.

CHARACTER (identical in every image): bust of Ludwig van Beethoven as a mature editorial caricature, about fifty years old. Large head, wild swept-back grey-brown hair as one big mass with a few drawn locks, heavy dark brows, small sharp eyes, broad nose, wide firm mouth, strong cleft chin. High white shirt-collar points, red neckcloth (the only red in the image), dark umber coat with wide lapels. Humour: famously grumpy but secretly pleased; the joke is in the face, never in his deafness. FRAMING: one figure, three-quarter front view, cropped at mid-chest, centred, same scale and same position in every image: top of the hair 6% below the top edge, the bust running off the bottom edge. Aspect ratio 5:6 (4:5 if 5:6 is not offered). Plain flat pure white background (#FFFFFF), no paper texture behind the figure, no ground shadow, no props other than those named. The background is removed afterwards.

POSE: Asleep over his work: cheek resting on his folded arms on a table edge that runs along the bottom of the frame, a few blank music sheets under the arms, the quill slipping from his fingers. Eyes closed, face peaceful.
```

### S1 · Statik · bildirim

- **Dosya:** `mascot-static-notification.png`

```
Editorial ink-and-wash illustration, like a page from a mid-century magazine cartoonist’s sketchbook. LINE: confident dip-pen line in warm black ink (#2A2420), slightly irregular, tapered at both ends, drawn once and only occasionally restated; heavier on outer contours, hair-thin for interior detail; faces and hands built from a few decisive lines. WASH: transparent watercolour in one or two glazes, laid slightly off-register from the line, with clean pooled edges and a lot of untouched paper; washes stay luminous and warm, never grey, never muddy, never airbrushed, never opaque. Darks are built from umber plus ink in an even glaze, not from black fill. PALETTE, strictly five colours: ink #2A2420, umber #6B5443, sand #D9BE96, skin #E8C7A6, and one single small accent of red #B4382A used in exactly one place in the image. No other hues. PAPER: warm cream cold-press watercolour paper (#F4EDDF) with fine visible grain showing through everywhere; no vignette, no border, no torn edges. SPACE: shallow, flat, like a stage set; simple shapes; period detail (Vienna, early 19th century) suggested with few objects. TONE: adult, quiet, museum-like, with dry humour at most; never cute.

CHARACTER (identical in every image): bust of Ludwig van Beethoven as a mature editorial caricature, about fifty years old. Large head, wild swept-back grey-brown hair as one big mass with a few drawn locks, heavy dark brows, small sharp eyes, broad nose, wide firm mouth, strong cleft chin. High white shirt-collar points, red neckcloth (the only red in the image), dark umber coat with wide lapels. Humour: famously grumpy but secretly pleased; the joke is in the face, never in his deafness. FRAMING: one figure, three-quarter front view, cropped at mid-chest, centred, same scale and same position in every image: top of the hair 6% below the top edge, the bust running off the bottom edge. Aspect ratio 5:6 (4:5 if 5:6 is not offered). Plain flat pure white background (#FFFFFF), no paper texture behind the figure, no ground shadow, no props other than those named. The background is removed afterwards.

POSE: Head and shoulders only, facing the viewer directly, quill raised beside his face like a pointing finger; one brow up, expectant. Tighter crop than the others (square 1:1).
```

### S2 · Statik · paylaşım

- **Dosya:** `mascot-static-share.png`

```
Editorial ink-and-wash illustration, like a page from a mid-century magazine cartoonist’s sketchbook. LINE: confident dip-pen line in warm black ink (#2A2420), slightly irregular, tapered at both ends, drawn once and only occasionally restated; heavier on outer contours, hair-thin for interior detail; faces and hands built from a few decisive lines. WASH: transparent watercolour in one or two glazes, laid slightly off-register from the line, with clean pooled edges and a lot of untouched paper; washes stay luminous and warm, never grey, never muddy, never airbrushed, never opaque. Darks are built from umber plus ink in an even glaze, not from black fill. PALETTE, strictly five colours: ink #2A2420, umber #6B5443, sand #D9BE96, skin #E8C7A6, and one single small accent of red #B4382A used in exactly one place in the image. No other hues. PAPER: warm cream cold-press watercolour paper (#F4EDDF) with fine visible grain showing through everywhere; no vignette, no border, no torn edges. SPACE: shallow, flat, like a stage set; simple shapes; period detail (Vienna, early 19th century) suggested with few objects. TONE: adult, quiet, museum-like, with dry humour at most; never cute.

CHARACTER (identical in every image): bust of Ludwig van Beethoven as a mature editorial caricature, about fifty years old. Large head, wild swept-back grey-brown hair as one big mass with a few drawn locks, heavy dark brows, small sharp eyes, broad nose, wide firm mouth, strong cleft chin. High white shirt-collar points, red neckcloth (the only red in the image), dark umber coat with wide lapels. Humour: famously grumpy but secretly pleased; the joke is in the face, never in his deafness. FRAMING: one figure, three-quarter front view, cropped at mid-chest, centred, same scale and same position in every image: top of the hair 6% below the top edge, the bust running off the bottom edge. Aspect ratio 5:6 (4:5 if 5:6 is not offered). Plain flat pure white background (#FFFFFF), no paper texture behind the figure, no ground shadow, no props other than those named. The background is removed afterwards.

POSE: He holds a blank card up beside his shoulder with one hand and looks at the viewer with restrained pride; the card is empty bare paper (the app sets the score on it).
```

### S3 · Statik · kahve (boş durum, Premium kilidi)

- **Dosya:** `mascot-static-coffee.png`

```
Editorial ink-and-wash illustration, like a page from a mid-century magazine cartoonist’s sketchbook. LINE: confident dip-pen line in warm black ink (#2A2420), slightly irregular, tapered at both ends, drawn once and only occasionally restated; heavier on outer contours, hair-thin for interior detail; faces and hands built from a few decisive lines. WASH: transparent watercolour in one or two glazes, laid slightly off-register from the line, with clean pooled edges and a lot of untouched paper; washes stay luminous and warm, never grey, never muddy, never airbrushed, never opaque. Darks are built from umber plus ink in an even glaze, not from black fill. PALETTE, strictly five colours: ink #2A2420, umber #6B5443, sand #D9BE96, skin #E8C7A6, and one single small accent of red #B4382A used in exactly one place in the image. No other hues. PAPER: warm cream cold-press watercolour paper (#F4EDDF) with fine visible grain showing through everywhere; no vignette, no border, no torn edges. SPACE: shallow, flat, like a stage set; simple shapes; period detail (Vienna, early 19th century) suggested with few objects. TONE: adult, quiet, museum-like, with dry humour at most; never cute.

CHARACTER (identical in every image): bust of Ludwig van Beethoven as a mature editorial caricature, about fifty years old. Large head, wild swept-back grey-brown hair as one big mass with a few drawn locks, heavy dark brows, small sharp eyes, broad nose, wide firm mouth, strong cleft chin. High white shirt-collar points, red neckcloth (the only red in the image), dark umber coat with wide lapels. Humour: famously grumpy but secretly pleased; the joke is in the face, never in his deafness. FRAMING: one figure, three-quarter front view, cropped at mid-chest, centred, same scale and same position in every image: top of the hair 6% below the top edge, the bust running off the bottom edge. Aspect ratio 5:6 (4:5 if 5:6 is not offered). Plain flat pure white background (#FFFFFF), no paper texture behind the figure, no ground shadow, no props other than those named. The background is removed afterwards.

POSE: He holds a small coffee cup in one hand and, with the other, a single coffee bean between thumb and forefinger, counting; eyes on the bean, concentrated.
```

### Negatif istem (maskot)

```
text, letters, words, numbers, captions, legible handwriting, signature, watermark, logo, frame, border, vignette, photorealism, photograph, 3D render, plastic, glossy, digital airbrush, soft gradient shading, heavy black fill, muddy grey wash, neutral grey, blue, green, purple, saturated colour, more than one red element, paper cut-out, layered paper collage, flat vector art, thick uniform outline, sticker, chibi, big-eyed cartoon, Duolingo-style mascot, anime, manga, Disney, Pixar, tears, melodrama, clutching the head, ear trumpet used as a joke, modern objects, electric light, wristwatch, extra fingers, deformed hands, detailed faces in a crowd, background scene, furniture, floor, cast shadow, second figure, full body, cropped head, paper texture background, speech bubble, musical notes floating as text
```
