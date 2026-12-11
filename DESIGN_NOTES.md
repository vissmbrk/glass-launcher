# Penyesuaian Desain — iOS Launcher vs ios-launcher-design.pdf (11 halaman)

Perubahan dilakukan pada source code aplikasi (Kotlin/Jetpack Compose) agar tampilannya
sesuai dengan screenshot desain pada PDF. Tidak ada perubahan nama paket/prinsip aplikasi.

## Halaman 1 & 11 — Home Screen
- Tata letak menjadi **grid 4 kolom sejati**: ikon bisa duduk di samping widget 2×2.
  Urutan awal halaman 1 persis PDF: Suggestions (4×2), Foto, Lite, Battery (2×2),
  Home, Google, Storage (2×2). Fungsi baru `placeItemsIntoGrid()`.
- Widget Suggestions: tombol bundar ke-8 dihapus (di PDF hanya 7 ikon, slot ke-8 kosong),
  ikon diperbesar ke 62dp.
- Widget Battery: cincin di atas-tengah, angka `%` besar rata kiri di bawah, label "Battery" dihapus.
- Widget Storage: cincin merah rata kiri di atas, teks `120GB /128GB` besar-kecil di bawah, label dihapus.
- Material kaca baru `CLEAR_DARK`: kontainer widget/dock transparan gelap, wallpaper terlihat
  menembus seperti PDF. Dock, pil Search, dan kartu folder App Library memakainya.
- Pil Search di atas dock gelap; mode edit menampilkan pil titik halaman (sudah ada).
- Tombol mode edit (kuas / centang) menjadi kapsul lebar 92dp seperti PDF.

## Halaman 2 — Spotlight
- Judul "Suggestions" diperbesar (20sp), strip ikon & pil pencarian bawah memakai kaca gelap transparan.
- Latar memakai blur wallpaper yang sudah ada (34dp), overlay hitam dikurangi.

## Halaman 3 — App Library (grid kategori)
- Pil pencarian "App Library" gelap transparan, teks putih terang di tengah.
- Kartu kategori: radius 34dp, kaca gelap transparan, padding lebih kecil, label di bawah
  kartu diberi bayangan teks agar terbaca.

## Halaman 4 — App Library A–Z
- **Urutan indeks tepi diperbaiki**: A di atas … Z, lalu `#` di bawah (sebelumnya `#` di atas).
- Header bagian huruf abu-abu 16sp (sebelumnya putih tebal), ikon baris 52dp,
  tombol "Cancel" menjadi teks putih polos di samping pil pencarian.

## Halaman 5 — Mode Edit (jiggle)
- Lencana minus, tombol kapsul atas, dan pil titik halaman disesuaikan; ikon/widget
  tampil dalam grid yang sama dengan halaman 11.

## Halaman 6 — Menu Edit
- Urutan baris diperbaiki: **ikon di kiri, teks di kanan** (sebelumnya terbalik),
  pemisah antar-baris dihapus, menu lebih lebar (250dp) dan sudut lebih membulat.

## Halaman 7 — Sheet Widgets
- Item widget sekarang hanya pratinjau besar + label nama di bawahnya (persis PDF);
  baris judul/subtitle dan tombol "Add" biru dihapus — ketuk pratinjau untuk menambahkan.
- Pratinjau Suggestions menjadi kartu putih; latar sheet & pil pencarian disamakan (#F8F8FA).

## Halaman 8 — Edit Pages
- Kartu halaman 172×348dp sehingga **dua halaman terlihat berdampingan** seperti PDF,
  pratinjau mini kini memakai grid asli (ikon & wajah widget mini, bukan kotak teks),
  tombol X hapus halaman diperbesar (42dp, koral frosted), bingkai halaman aktif dihapus.

## Halaman 9 — Customize
- Sheet menjadi **kartu melayang** (margin semua sisi, sudut 32dp) di atas Home yang tetap terlihat.
- Ikon header (matahari / ukuran) polos tanpa latar lingkaran.
- Sampel gaya ikon memakai glyph Cuaca (PDF memakai ikon Weather) untuk kelima mode.
- Kontrol tambahan (Border Shape, Glass Rim, iOS Symbols) berada di balik tombol "More"
  agar tampilan awal persis PDF; swatch warna tetap muncul saat mode Tinted dipilih.

## Halaman 10 — Wallpaper Editor
- Pratinjau: jam "9:41" rata kiri, widget Kalender lebih tinggi, ikon pratinjau 2×2 dengan label.
- Tombol Cancel/Apply menjadi kapsul gelap; lingkaran toolbar diperbesar (56dp) dan
  lingkaran "Photo" menampilkan thumbnail wallpaper terpilih.

## Halaman 1/7 — Widget Weather & Calendar
- Weather: strip kaca daftar jam dihapus (jam langsung di atas gradasi biru),
  suhu diperbesar 44sp, gradasi biru diperdalam ke arah bawah seperti PDF.
- Calendar: angka tanggal tipis besar (44sp), teks izin "No Calendar permission. Click to grant!"
  polos tanpa kotak latar, angka grid bulan diperbesar.

## Catatan migrasi
- Kunci penyimpanan preferensi dinaikkan ke `launcher_state_json_v2` karena model tata letak
  berubah menjadi grid sejati; layout tersimpan lama dibangun ulang dari layout awal yang
  sesuai PDF. Pengaturan gaya ikon/wallpaper pengguna ikut ter-reset pada pembaruan ini.

---

## Round 2 — Clear Mode ala iOS 26 + perbaikan dari screenshot pengguna

- **Clear mode dipertahankan** (pilihan pengguna) dan dipoles seperti iOS 26 Clear Icons:
  glyph digambar dua lapis — bayangan dalam hitam lembut bergeser 1.5dp di belakang glyph
  putih beku — sehingga ikon terasa tertanam di dalam kaca, bukan stiker putih flat.
  Berlaku untuk glyph vektor (spec) maupun mask bitmap ikon asli.
- Backing clear diberi band spekular diagonal + inner shade bawah; rim kaca diperterang.
- Warna spec ikon diperbaiki ke warna iOS asli: Safari putih-biru, Camera terang dengan
  glyph gelap, Clock putih-hitam, Files putih-biru, Settings abu dengan gear terang.
  WhatsApp, Spotify, YouTube, ZArchiver, Instagram, Photos/Gallery kini memakai ikon
  aslinya yang memang sudah penuh warna dan sesuai PDF (hanya diglass-kan di clear mode).
- Dark mode: ikon spec kini tetap memakai warna iOS-nya (sebelumnya semua jadi arang).
- Layout dari screenshot: tinggi sel grid 84→92dp (label tidak lagi ketimpa widget),
  lebar tile ikon = lebar kolom sel, padding internal tile dikencangkan.
- Storage: teks menjadi satu baris annotated (`109GB /116GB`) — tidak pecah baris lagi;
  ring baterai/storage 72dp dengan stroke 5dp; persentase baterai 32sp medium.
- Permukaan kaca widget: specular diagonal + inner shadow bawah ditambahkan di
  `LiquidGlassSurface` agar tidak terlihat seperti tint flat.

Catatan repo SF Symbols yang dirujuk (andrewtavis/sf-symbols-online): repo tersebut hanya
menyediakan render PNG ±40px per glyph, terlalu kecil untuk ikon 58–62dp di layar
berdensitas tinggi (akan buram). Aplikasi memakai glyph yang sama dalam bentuk vektor
(`SfSymbols.kt`) yang tajam di semua ukuran — bentuk glyph-nya identik dengan SF Symbols.

---

## Round 3 — Halaman swipe-kiri seperti foto (PDF Page 1)

- Page 2 bawaan (swipe kiri dari Home) sekarang persis foto: widget **Suggestions**
  (4×2) di atas, widget **Weather** lebar (4×2) di bawahnya, sisanya ruang kosong.
  Widget Calendar berpindah ke page 3 bersama aplikasi berikutnya.
- Pil Search dan Dock disembunyikan khusus di halaman foto ini (persis fotonya);
  jika halaman diedit isinya, chrome muncul kembali.
- Weather tanpa data kini menampilkan placeholder `--` seperti di foto
  (lokasi, kondisi, H/L, dan 6 kolom hourly) sampai data cuaca asli termuat.
- Kunci prefs dinaikkan ke v3 agar layout lama dibangun ulang dengan page foto ini.

---

## Round 4 — AppWidget pihak ketiga + widget bawaan baru ala iOS

### Add Widgets seperti foto referensi
- Widget bawaan tampil dalam grid 2 kolom (widget kecil) dan baris lebar (Weather,
  Calendar, Suggestions, Now Playing), label di bawah pratinjau — ketuk untuk menambah.
- Di bawahnya divider lalu **daftar aplikasi yang memiliki AppWidget** (ikon aplikasi,
  nama, chevron) dari `AppWidgetManager.installedProviders`, bisa dicari lewat kotak Search.
- Ketuk aplikasi membuka picker ala foto kedua: header ikon aplikasi + nama, halaman-pager
  per provider (nama widget besar, pratinjau dari `loadPreviewImage` sistem atau placeholder
  seukuran grid, keterangan ukuran "3 × 1"), titik indikator halaman, dan tombol hijau
  penuh **Add Widget**.
- Penambahan widget asli memakai alur standar Android: `AppWidgetHost.allocateAppWidgetId`
  + `bindAppWidgetIdIfAllowed`; bila perlu konfirmasi sistem, aplikasi meluncurkan
  `ACTION_APPWIDGET_BIND` dan hanya memasang widget setelah pengguna menyetujui.
  Widget terpasang di-render dengan `AppWidgetHostView`, ukurannya mengikuti sel grid,
  ID-nya persisten, dan dihapus dari host (`deleteAppWidgetId`) saat item dihapus
  dari Home atau halamannya dihapus. Item yang binding-nya sudah tidak ada dibersihkan
  otomatis saat aplikasi dibuka.

### Widget bawaan baru (identik gaya iOS)
- **Alarm** — kartu gelap, header alarm oranye; menampilkan alarm berikutnya dari
  `AlarmManager.nextAlarmClock` atau "No Alarms"; ketuk membuka aplikasi Alarm.
- **Sunrise & Sunset** — gradasi biru, header SUNRISE; tanpa izin lokasi menampilkan
  `--` + "No Location permission." (persis foto), dengan lokasi menghitung waktu
  matahari terbit/benam untuk hari ini (algoritma NOAA).
- **World Clock** — 3 kota (lokal, Tokyo, London) dengan jam analog hidup (jarum detik
  oranye) dan waktu digital.
- **Photos** — foto full-bleed; ketuk membuka aplikasi galeri/foto.
- **Now Playing** — strip hitam 4×1 ala widget musik iOS: artwork, judul/artis dari
  media session aktif, tombol previous/play-pause/next yang berfungsi. Memerlukan
  akses sesi media: service `GlassNotificationListenerService` dideklarasikan di
  manifest (tidak pernah aktif otomatis — pengguna mengaktifkannya sendiri lewat
  Settings → Notification access; tanpa itu widget menampilkan keadaan "Not Playing").

### Catatan
- Beberapa widget Android lama tidak menyediakan pratinjau (`loadPreviewImage`), untuk
  itu picker menampilkan placeholder seukuran sel grid berisi ikon aplikasi.
- Ukuran span widget pihak ketiga dihitung dari `minWidth/minHeight` provider
  (≈82dp per sel), dibulatkan ke 1–4 kolom dan 1–6 baris.

---

## Round 5 — Library Liquid Glass (Kyant Backdrop) + ukuran widget

- Library liquid glass dari GitHub dengan star tertinggi dipakai sungguhan:
  **Kyant0/AndroidLiquidGlass** (`io.github.kyant0:backdrop:2.0.2`, ±5.000★, Maven Central).
  `LiquidGlassSurface` kini merender backdrop asli wallpaper dengan
  `Modifier.drawBackdrop` library tersebut: vibrancy → blur → lens refraction
  (tinggi refraksi menyesuaikan radius sudut), plus highlight rim dan shadow bawaan library.
  Efek hanya aktif di Android 12+ (lens Android 13+); di bawahnya otomatis memakai
  gradasi kaca lama sebagai fallback. Menu popover tetap gradasi opak seperti iOS.
- Wallpaper diroot di-capture sebagai satu `LayerBackdrop` bersama
  (`rememberLayerBackdrop` + `Modifier.layerBackdrop`) dan dibagikan lewat
  `LocalGlassBackdrop`, sehingga semua widget/dock/pil mengikuti konteks visual yang sama.
- Di sheet Add Widgets (latar putih) dan Wallpaper Editor (backdrop draft), sampling
  dimatikan lokal dan kembali ke gradasi agar pratinjau tidak salah latar.
- Ukuran widget dirapikan: pitch grid diperpendek (sel 78dp, gap 10dp) sehingga widget
  2 baris ≈166dp seperti proporsi iOS (sebelumnya 196dp, kepanjangan). Ikon grid
  54dp dan ikon Suggestions 56dp. Halaman pertama kini muat penuh di layar termasuk
  saat mode edit (hanya menyisakan scroll untuk halaman yang sangat panjang).

---

## Round 6 — Latar di belakang menu ikut ter-blur (bukan gelap saja)

- Sebelumnya blur latar hanya berlaku pada wallpaper; ikon/widget Home di belakang
  menu tetap tajam sehingga tampil bentrok — paling terlihat di pencarian App Library
  (belakangnya gelap polos tanpa blur).
- Sekarang wallpaper + seluruh konten Home berada di layer sendiri yang di-blur
  (radius dianimasikan dengan spring) setiap kali menu yang menutupi layar dibuka:
  Spotlight 28dp, pencarian App Library 28dp, folder diperluas 24dp,
  Edit Pages 22dp, sheet Add Widgets 18dp.
- Blur khusus wallpaper (`extraBlur`) kini hanya untuk halaman App Library itu sendiri.
- Layer kegelapan overlay dikurangi (folder 0.42→0.28, Edit Pages 0.28→0.16,
  sheet Widgets 0.35→0.20) agar tidak dobel gelap di atas blur.
- Customize dan Wallpaper Editor sengaja **tidak** mem-blur latar: keduanya memakai
  pratinjau live yang harus tetap tajam; mode edit/jiggle juga tetap tajam.
  Di Android < 12 `Modifier.blur` tidak tersedia, overlay tetap memberi lapisan
  peredup sebagai fallback.

---

## Round 7 — Panel aksi long-press + glyph SF Symbols asli

- Long-press ikon aplikasi (slot Home, Dock, dan ikon di widget Suggestions) membuka
  panel aksi kaca ala iOS, berjangkar di ikon yang ditekan:
  - **Lock app** — app dikunci: ikonnya berbadge gembok kecil, ketuk untuk membuka wajib
    konfirmasi screen-lock perangkat (PIN/pola/password/biometrik sistem), dan app
    terkunci tidak bisa dihapus dari Home maupun di-swap di mode edit. Daftar kunci
    tersimpan persisten. Jika perangkat belum memakai screen-lock, penguncian ditolak.
    Baris berubah menjadi "Unlock app" saat app sudah terkunci.
  - **Edit screen** — masuk mode edit Home (jiggle).
  - **App info** — membuka halaman Application details Android untuk app tersebut.
  - **Delete** — uninstall lewat dialog sistem Android; slot/dock app yang terhapus
    dibersihkan otomatis setelah uninstall berhasil.
  Latar di belakang panel ikut ter-blur seperti menu lain (20dp).
- Ikon chrome kini memakai glyph SF Symbols asli dari repo
  andrewtavis/sf-symbols-online yang dibundel sebagai drawable
  (`res/drawable-nodpi/sf_*.png`, dirender lewat `SfSymbolImage`): paintbrush,
  checkmark, magnifyingglass, mic, xmark, minus/plus, house, photo, lock, pencil,
  info, trash, sun, sparkles, clock, chevron, play/pause/backward/forward, bolt,
  square.grid. Repo tersebut hanya menyediakan render PNG ±40px, jadi glyph PNG hanya
  dipakai untuk ikon kecil ≤22dp; glyph besar pada ikon aplikasi tetap vektor
  (`SfSymbols.kt`) agar tajam. Repo juga tidak memiliki glyph baru seperti
  `paintbrush.pointed.fill`/`gearshape`/`iphone`/`drop.fill` — untuk itu tetap vektor.

---

## Round 8 — Tidak ada pergeseran layout saat masuk mode edit

- Bar tombol edit (paintbrush / centang) sebelumnya berada di dalam Column layout,
  sehingga saat mode edit aktif seluruh halaman terdorong turun ±62dp dan viewport
  pager mengecil (baris bawah bisa terpotong). Di iOS tombol edit melayang (overlay).
- Bar edit kini menjadi overlay di atas pager (`Modifier.align(TopCenter)` di root Box),
  sama seperti posisi popover menu edit. Konten Home tidak bergerak sama sekali.
- Padding atas halaman disamakan di kedua mode (26dp; sebelumnya 14dp normal / 4dp edit
  yang menambah lompatan 10dp). Jarak ini juga memberi ruang bagi tombol melayang
  tanpa menimpa baris pertama — sama seperti referensi iOS.
- Morf pil Search ↔ titik halaman sudah berada di kotak tetap 36dp, badge minus dan
  efek jiggle memakai overlay/graphicsLayer, jadi tidak ada lagi sumber geser lain
  saat beralih mode.

---

## Round 9 — Panel aksi: app terpilih tetap tajam, sisanya ter-blur

- Sebelumnya panel long-press mem-blur seluruh Home termasuk ikon yang dipilih.
- Sekarang Home (wallpaper + pager) direkam sebagai backdrop layer kedua
  (`homeBackdrop`). Saat panel terbuka, overlay full-screen menggambar lapisan itu
  dengan blur 20dp + peredup tipis, lalu ikon app yang dipilih digambar ulang tajam
  di atasnya pada posisi persisnya dengan skala 1.12 (efek "terangkat" seperti iOS).
- Panel aksi kini diposisikan horizontal di tengah ikon yang dipilih (dibatasi tepi layar).
- Blur subtree untuk modal lain (Spotlight, pencarian, folder, Edit Pages, sheet
  Widgets) tidak berubah.

---

## Round 10 — Presisi pill Search & halaman list (App Library)

Diukur ulang dari foto PDF (skala 450pt → lebar layar) dan disamakan:
- Pil Search Home: tinggi 32dp, padding horizontal 16dp, ikon 16dp, teks 12.5sp,
  jarak ke Dock 10dp.
- Pil pencarian Spotlight: tinggi 56dp, inset ikon 20dp, kaca pembesar 21dp,
  placeholder 17sp abu lebih lembut, mic 22dp.
- Pil pencarian App Library (grid & A–Z): tinggi 48dp, ikon 20dp.
- Kartu kategori App Library: radius 30dp (sebelumnya 34dp), gap antar-kartu 18dp,
  label kategori 13.5sp.
- Daftar A–Z: ikon baris 54dp, padding vertikal baris 10dp, divider mulai 72dp
  (tepat di bawah awal teks), judul seksi dengan jarak atas/bawah lebih lega.

---

## Round 11 — Gesture swipe ke bawah (Home → Spotlight, Library → Library Search)

- Home: detektor drag vertikal lama diganti `NestedScrollConnection` pada scroll
  konten halaman. Swipe ke bawah yang tidak bisa dikonsumsi scroll karena sudah
  mentok di atas (`available.y > 0` pada onPostScroll) diakumulasi dan membuka
  Spotlight melewati ambang ±70dp — andal juga saat mulai dari widget/ikon, dan
  tidak aktif di mode edit.
- App Library (grid): pola yang sama pada `LazyVerticalGrid`. Swipe ke bawah saat
  grid sudah di posisi paling atas (indeks item pertama 0, offset 0) membuka
  pencarian Library (daftar A–Z). Saat grid masih ter-scroll ke bawah, gesture yang
  sama hanya menggulung grid kembali ke atas terlebih dahulu.

---

## Round 12 — Halaman Settings (Search, Default Launcher, Appearance, Wallpaper)

- Entry point baru: menu edit (tombol kuas) → **Settings** (ikon gear vektor karena
  glycer repo belum menyediakan gearshape).
- Halaman utama ala iOS Settings: header dengan tombol tutup, **search bar** yang
  memfilter baris di bawahnya, kartu "Set as default launcher" (ikon house biru;
  tulisan "Default" saat sudah menjadi launcher utama; ketuk membuka pemilih peran
  Home Android), dan kartu navigasi **Appearance** / **Wallpaper**.
- Sub-halaman **Appearance** (sesuai foto): pilihan Light/Dark dengan pratinjau HP mini
  dan indikator centang biru (memetakan ke gaya ikon Default/Dark — memilih manual
  mematikan Automatic), switch **Automatic** yang benar-benar mengambang antara
  Default/Dark berdasarkan waktu sunrise/sunset terhitung, baris **Liquid Glass**
  (nilai dari kekuatan rim kaca; ketuk membuka Customize), caption aslinya,
  **Text Size** (Default/Large = ikon besar), **Bold Text** (menebalkan label ikon
  Home, tersimpan), dan **Display Zoom** (siklus bentuk sudut ikon).
- Sub-halaman **Wallpaper** (sesuai foto): kartu CURRENT dengan pratinjau gaya lock
  screen (jam besar di atas wallpaper) dan home screen (placeholder widget/ikon),
  masing-masing tombol pill **Customize**, titik indikator, tombol biru
  **+ Add New Wallpaper** — ketiganya membuka editor wallpaper yang sudah ada, dan
  setelah Apply/Cancel pengguna kembali ke halaman Wallpaper ini. Kartu info bawah
  diadaptasi teksnya untuk launcher (tidak ada lock screen).
- Selama di Settings, Back sistem dari sub-halaman kembali ke daftar utama;
  dari daftar utama menutup Settings.

---

## Round 13 — Settings → Appearance → Icon + iOS icon pack

- Pack ikon iOS dari ZIP terlampir dibundel ke `res/drawable-nodpi/` (WebP 256px):
  59 ikon katalog Apple full-color (ios_*) + 14 extras brand (iosx_*).
- Halaman baru **Settings → Appearance → Icon** (baris "Icon" di Appearance,
  nilai System/iOS style):
  - **Preview** — tile hidup aplikasi saran dalam pack/ukuran/tema saat ini.
  - **Icon** — pilihan **System** (ikon asli) atau **Default (iOS style)**.
    Mode iOS memetakan aplikasi yang cocok (Phone, Safari, Camera, Photos, Settings,
    Clock, Messages, Mail, Music, Files, Maps, dsb. dari katalog; WhatsApp, Instagram,
    Spotify, Chrome, Facebook, Gmail, YouTube, Telegram, Discord, TikTok, X, Netflix,
    Notion, Zoom dari extras). Extras transparan dirender sebagai glyph di atas
    background brand-nya (mis. glyph putih di hijau WhatsApp / gradasi Instagram,
    atau warna asli di atas putih/hitam untuk Facebook/Spotify/Chrome).
    Aplikasi yang tidak cocok tetap memakai ikon aslinya.
  - **Size** — slider "Icon besar … Icon kecil" 80%–130% (tersimpan), diterapkan
    ke semua tile ikon di Home/Dock.
  - **Theme** — chips Default/Dark/Clear/Bubble/Tinted (gaya ikon yang ada).
    Pack iOS berlaku di Default/Dark/Bubble; Clear/Tinted tetap glyph kaca.
- Pilihan pack & ukuran tersimpan persisten di prefs.
- Catatan lisensi dari paket: katalog Apple App Icons adalah resource pihak ketiga
  dan logo extras adalah merek dagang pemiliknya — cek ketentuan sebelum distribusi
  publik/komersial.

---

## Round 14 — Layout PDF-proportional (PdfMetrics) + batas maksimal 6×4

- Sistem ukuran dari ZIP "updated" diadopsi: **PdfMetrics** — 1 unit = 1/705 lebar
  layar, nilai terukur dari PDF halaman 11:
  margin grid 20, sel 166.25×180, ikon 108 (inset atas 11), inset widget 16×21,
  radius widget 54, grid-top 129, dock 178 (radius 58), pill 146×46, gap pill-dock 21,
  bar edit 156×65 margin 47.
- Grid Home kini memakai unit PDF: kolom berdampingan (jarak diciptakan inset widget),
  ikon rata atas di selnya dengan inset PDF, widget (termasuk AppWidget) di-inset
  16×21 unit dari span selnya, radius kartu widget 54 unit di semua widget bawaan,
  dock/pill/bar edit berukuran PDF. Semua tetap proporsional di lebar layar mana pun.
- Menu edit Home: baris **"Set as Default Home" dihapus** (tetap tersedia di
  Settings → Set as default launcher).
- **Batas maksimal grid bisa diatur di Settings → Appearance → Max Rows**
  (nilai "N × 4", ketuk untuk siklus 4→5→6→7→8→4; default **6 baris × 4 kolom**):
  - Menambah widget bawaan / AppWidget yang membuat halaman melebihi batas ditolak
    dengan toast "Home screen is full (max N rows)" (AppWidget yang sudah ter-bind
    dibatalkan agar tidak tercecer).
  - Saat render, `placeItemsIntoGrid(maxRows=…)` tidak menempatkan item yang
    melebihi batas — berlaku juga di pratinjau Edit Pages. Menurunkan batas tidak
    menghapus item, hanya menyembunyikan yang melewati batas sampai batas dinaikkan
    atau item dihapus.

---

## Round 15 — Drag & drop untuk memindahkan app di mode edit

- Sebelumnya hanya ada tap-untuk-pilih lalu tap item lain untuk swap. Kini di mode
  edit (jiggle), **tahan-tekan lalu seret** item grid (ikon app, widget, AppWidget)
  — item mengikuti jari (skala terangkat via zIndex+offset, layout lain diam),
  dan saat dilepas menukar posisi dengan item yang menempati sel tujuan
  (memakai mekanisme swap yang sama, termasuk guard app terkunci).
- Dock bisa digeser kiri/kanan dengan cara yang sama untuk mengurutkan ulang;
  pergeseran dihitung per langkah lebar slot dock.
- Tap-select/tap-swap lama tetap berfungsi. Gesture memakai
  `detectDragGesturesAfterLongPress` agar tidak bentrok dengan scroll halaman
  dan long-press menu konteks di mode normal.
