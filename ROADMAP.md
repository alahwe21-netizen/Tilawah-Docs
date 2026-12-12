# ROADMAP.md — Tilawah MVP (8 Minggu)

> Kapasitas: solo developer, 3-4 jam/hari ≈ 20-25 jam/minggu. Rencana ini sengaja ketat; jika meleset, **potong scope, jangan potong verifikasi data atau uji konten AI**.
> Rujukan: `ARCHITECTURE.md` (struktur), `CODING_RULES.md` (aturan), `PROMPTS.md` (template prompt).

**Legenda**
- 🚧 **BLOCKER** = tidak boleh lanjut ke task/minggu berikutnya sebelum selesai.
- Status: `todo` / `wip` / `done` (ubah manual).
- Estimasi dalam jam (j), kasar.

---

## 0. Ringkasan Fase

| Minggu | Fokus | Deliverable | Checklist keluar (ringkas) | Status |
|:------:|-------|-------------|----------------------------|:------:|
| 1 | Fondasi proyek & tooling | Proyek build hijau, tema, DI, navigasi kosong, CI | Build + lint + test arsitektur hijau di CI | todo |
| 2 | 🚧 **Data Quran & rendering Arab** | 114 surah/6.236 ayat terverifikasi di Room; teks Arab RTL tampil benar | Checksum cocok, test integritas hijau, verifikasi visual sampel lolos | todo |
| 3 | Reader, daftar surah, pencarian, bookmark & catatan | Fitur baca lengkap offline | Baca Al-Baqarah mulus; cari Arab & Indonesia; bookmark/catatan persisten | todo |
| 4 | Tracker, target harian, streak, Home | Progres bacaan tercatat dan terlihat | Streak benar di kasus batas (tengah malam, lompat hari) | todo |
| 5 | Pengingat, statistik, Firebase, Billing | Pengingat jalan, statistik dasar, Pro bisa dibeli (sandbox) | Pengingat tepat waktu setelah reboot; pembelian uji Play berhasil | todo |
| 6 | AI Tadabbur: backend dulu | Cloud Function aman + terukur | Guard lengkap, output terstruktur, uji konten backend lolos | todo |
| 7 | AI Tadabbur: UI + Ayat Relevan | Layar AI + disclaimer + validasi klien | Disclaimer permanen, referensi ayat tervalidasi, review konten lolos | todo |
| 8 | Hardening & rilis closed testing | AAB siap, privasi, atribusi, QA | Mode pesawat lolos, uji perangkat, Data Safety terisi, rilis internal | todo |

⚠️ **Scope MVP:** Pro di MVP = **AI Tadabbur + AI Ayat Relevan**. Audio murattal, laporan PDF, sync antar device, dan tema premium **tidak masuk 8 minggu** (lihat bagian 9 "Pasca-MVP"). Alasan: audio butuh lisensi tertulis, sync dan PDF masing-masing ±1 minggu. Memaksakan semuanya dalam 8 minggu akan mengorbankan kualitas verifikasi konten.

---

## Minggu 1 — Fondasi Proyek & Tooling

**Tujuan:** kerangka yang bisa dibangun, diuji, dan ditegakkan aturannya sejak hari pertama.

| ID | Task | Est. | Blocker | Status |
|----|------|:----:|:-------:|:------:|
| 1.1 | Buat proyek Android (Kotlin 2.x, Compose BOM terbaru, minSdk 24, targetSdk terbaru), package `com.muslimlokal.tilawah`, aktifkan core library desugaring (`java.time`) | 2j | | done |
| 1.2 | Version catalog `libs.versions.toml` + dependensi: Hilt, Room, DataStore, Navigation Compose (type-safe), WorkManager, Media3 (deklarasi saja), Firebase BoM, Play Billing, Timber, Turbine, MockK, Konsist, kotlinx-collections-immutable | 2j | | done |
| 1.3 | Buat paket sesuai `ARCHITECTURE.md` bagian 3 (folder kosong + `.gitkeep`), `TilawahApp` (`@HiltAndroidApp`), `MainActivity` | 2j | | done |
| 1.4 | Implementasi `core/common`: `AppResult`, `AppError`, `ErrorMapper`, `runCatchingApp`, `DispatcherProvider`, `Clock` + unit test untuk `runCatchingApp` (termasuk `CancellationException` tidak ditelan) | 3j | 🚧 | done |
| 1.5 | Design system dasar: `TilawahTheme` (light/dark/sepia), `Spacing`, `Type.kt`, token warna (tenang: hijau lembut/krem), `@TilawahPreviews`, `UiText` | 4j | | done |
| 1.6 | `TilawahNavHost` dengan rute type-safe kosong: Home, SurahList, Reader(surah), Search, Bookmarks, Settings, About | 2j | | done |
| 1.7 | Detekt + ktlint + Android Lint (`HardcodedText` = error) + `ArchitectureTest` (Konsist) sesuai `ARCHITECTURE.md` bagian 5 | 3j | 🚧 | done |
| 1.8 | CI GitHub Actions: build debug, lint, detekt, unit test pada tiap PR | 2j | | done |
| 1.9 | Setup Firebase project (Auth, Firestore, FCM, Crashlytics, App Check), `google-services.json` **di-.gitignore**; buat `.gitignore` & `README.md` repo | 2j | | done |

**Checklist keluar Minggu 1**
- [ ] `./gradlew assembleDebug test lint detekt` hijau di lokal dan CI
- [ ] `ArchitectureTest` hijau (dan terbukti gagal jika sengaja melanggar)
- [ ] Tidak ada secret yang ter-commit (`git log -p | grep -i key` bersih)

---

## Minggu 2 — 🚧 Data Quran & Rendering Arab (BLOCKER KRITIKAL)

> **Tidak ada fitur lain yang boleh dikerjakan sebelum seluruh checklist minggu ini selesai.** Satu huruf salah = fatal.

| ID | Task | Est. | Blocker | Status |
|----|------|:----:|:-------:|:------:|
| 2.1 | Unduh dari https://tanzil.net/download/ : teks `quran-uthmani` (XML) dan `quran-simple-clean` (XML), plus terjemahan Indonesia. **Catat** versi teks, tanggal unduh, URL, dan syarat lisensi ke `manifest.json` dan `assets/licenses/` | 2j | 🚧 | done |
| 2.2 | Verifikasi sumber: unduh dua kali (dua sesi), bandingkan hash; cocokkan jumlah surah (114) dan ayat (6.236) dan jumlah ayat per surah dengan metadata resmi Tanzil | 2j | 🚧 | done |
| 2.3 | Tulis `tools/quran-converter/convert_tanzil.py` (tanpa normalisasi Unicode; bismillah terpisah; output deterministik; cetak SHA-256 per file + `contentHash`). Jalankan dua kali, pastikan hasil byte-identik | 4j | 🚧 | done |
| 2.4 | Isi `manifest.json` dari output script; commit asset + file sumber mentah; **bekukan** (catat di README bahwa diff manifest wajib review manual) | 1j | 🚧 | done |
| 2.5 | Buat entity/DAO `QuranDatabase` (Surah, Ayah, Translation, FTS), `QuranAssetReader`, `QuranImporter` (satu transaksi), `QuranIntegrityVerifier` | 5j | 🚧 | done |
| 2.6 | `QuranAssetIntegrityTest` + `QuranIntegrityVerifierTest` + test import di Room in-memory (lihat `ARCHITECTURE.md` 9.5) | 3j | 🚧 | wip |
| 2.7 | Unduh font **KFGQPC Uthmanic HAFS** (OFL), simpan lisensi; implementasi `ArabicText` (RTL, tanpa `letterSpacing`/`maxLines`, line height longgar) | 2j | 🚧 | done |
| 2.8 | **Layar uji sementara** (debug only): render Al-Fatihah, Ayat Kursi (Al-Baqarah 255), Al-Ikhlas, Al-Falaq, An-Nas, ayat terpanjang (Al-Baqarah 282); uji font scale 1.0/1.5/2.0, light/dark/sepia, layar kecil dan tablet | 3j | 🚧 | done |
| 2.9 | **Verifikasi visual manual** terhadap mushaf cetak/sumber kedua: sampel minimal 10 surah pendek + 5 ayat panjang + semua ayat sajdah yang Anda pilih. Cek: harakat tidak terpotong/bergeser, tanda waqf, sambungan huruf, urutan RTL, angka ayat. Catat hasil di `docs/verification-log.md` | 3j | 🚧 | wip |
| 2.10 | `StartupUseCase` + splash "Menyiapkan mushaf…" + `DataIntegrityErrorScreen` (alur ARCHITECTURE 9.3) | 3j | 🚧 | done |

**Checklist keluar Minggu 2 (semua wajib)**
- [ ] 114 surah, 6.236 ayat di Room; jumlah ayat per surah cocok metadata Tanzil
- [ ] `contentHash` dihitung dari DB = `manifest.contentHash`
- [ ] Semua test integritas hijau di CI
- [ ] Teks Arab tampil benar di layar uji (RTL, harakat utuh, font KFGQPC Uthmanic HAFS)
- [ ] `verification-log.md` terisi dan Anda puas dengan hasilnya
- [ ] Atribusi Tanzil + lisensi terjemahan tersimpan di `assets/licenses/`
- [ ] **Status lisensi terjemahan sudah diverifikasi** (⚠️ lihat bagian 10)

⚠️ **PERHATIAN:** Jika menemukan perbedaan antara tampilan dan mushaf cetak, **berhenti** dan telusuri (font vs data vs rendering) sebelum lanjut. Jangan "memperbaiki" dengan mengubah teks; perbaiki font/rendering.

---

## Minggu 3 — Reader, Daftar Surah, Pencarian, Bookmark & Catatan

| ID | Task | Est. | Blocker | Status |
|----|------|:----:|:-------:|:------:|
| 3.1 | `QuranRepository` (interface) + `QuranRepositoryImpl` + `GetSurahListUseCase`, `GetAyahsBySurahUseCase` + test | 3j | 🚧 | todo |
| 3.2 | `SurahListScreen` + `SurahListViewModel` + `SurahListUiState` + test + preview (daftar 114 surah, tab/filter per juz) | 4j | | todo |
| 3.3 | `QuranReaderScreen` (stateful + `QuranReaderContent` stateless) + `QuranReaderViewModel` + `QuranReaderUiState` + test + preview | 6j | 🚧 | todo |
| 3.4 | Pengaturan baca: ukuran teks Arab, tampilkan/sembunyikan terjemahan, tema (light/dark/sepia) disimpan di DataStore (`SettingsRepository`) | 3j | | todo |
| 3.5 | `UserDatabase` + `BookmarkEntity`/`NoteEntity` + `BookmarkRepository` + `ToggleBookmarkUseCase`, `SaveNoteUseCase`, `ObserveBookmarksUseCase` + test | 4j | | todo |
| 3.6 | `BookmarkScreen` + `NoteEditorSheet` + ViewModel + test | 3j | | todo |
| 3.7 | Pencarian: FTS (Arab `simple-clean` + terjemahan), normalisasi **query saja**, `SearchScreen` + `SearchViewModel` + test. Hasil menampilkan teks uthmani asli | 4j | | todo |

**Checklist keluar Minggu 3**
- [ ] Al-Baqarah (286 ayat) scroll mulus di perangkat menengah
- [ ] Posisi terakhir dibaca tersimpan dan dipulihkan
- [ ] Pencarian kata Arab "rahman" (ditulis dengan keyboard Arab oleh Anda saat uji manual) dan kata Indonesia "sabar" mengembalikan hasil wajar
- [ ] Semua fitur jalan di mode pesawat
- [ ] Setiap ViewModel baru punya test (sukses/gagal/event)

---

## Minggu 4 — Tracker, Target Harian, Streak, Home

| ID | Task | Est. | Blocker | Status |
|----|------|:----:|:-------:|:------:|
| 4.1 | `ReadingSessionEntity`/DAO + `TrackerRepository` + `RecordReadingUseCase` (debounce view ≥ 2 dtk, idempotent per ayat per hari) + test | 4j | 🚧 | todo |
| 4.2 | Integrasi pencatatan ke `QuranReaderViewModel` (mencatat ayat terlihat + durasi sesi) + test | 3j | | todo |
| 4.3 | `DailyGoal` (target ayat/halaman/menit) + `SetDailyGoalUseCase` + `GoalSheet` | 3j | | todo |
| 4.4 | `CalculateStreakUseCase` + `FakeClock` + test kasus: berurutan, lompat hari, tengah malam, ganti zona waktu, hari ini belum baca | 4j | 🚧 | todo |
| 4.5 | `HomeScreen` + `HomeViewModel` + `HomeUiState`: ringkasan hari ini, tombol "Lanjutkan membaca", streak (copy lembut, tanpa menghakimi) + test + preview | 5j | | todo |
| 4.6 | `TrackerScreen` (riwayat harian sederhana) + ViewModel + test | 3j | | todo |
| 4.7 | Review copy seluruh layar tracker/streak terhadap nada brand ("tidak menghakimi") | 1j | | todo |

**Checklist keluar Minggu 4**
- [ ] Membaca 10 ayat tercatat tepat 10 (tidak ganda)
- [ ] Streak tidak putus "diam-diam" karena bug zona waktu
- [ ] Tidak ada kata bernada menyalahkan di UI (cek `strings.xml`)

---

## Minggu 5 — Pengingat, Statistik, Firebase Auth/Crashlytics, Billing

| ID | Task | Est. | Blocker | Status |
|----|------|:----:|:-------:|:------:|
| 5.1 | `ReminderConfig` + `ReminderRepository` + `ScheduleReminderUseCase`/`CancelReminderUseCase` + `ReminderWorker` (WorkManager) + notification channel + permission `POST_NOTIFICATIONS` (Android 13+) | 5j | 🚧 | todo |
| 5.2 | Pengingat tahan reboot & Doze; uji di perangkat nyata + emulator (waktu custom, beberapa pengingat) | 3j | | todo |
| 5.3 | `ReminderScreen` + ViewModel + test; copy notifikasi tenang (variasi pesan, bukan satu pesan berulang) | 3j | | todo |
| 5.4 | `GetBasicStatsUseCase` + `StatsScreen` + ViewModel + test (total ayat dibaca, hari konsisten, rata-rata/hari; grafik sederhana) | 4j | | todo |
| 5.5 | Firebase Auth (anonymous + link Google), `AuthRepository`; Crashlytics (tanpa data pribadi); App Check (Play Integrity) | 3j | | todo |
| 5.6 | `BillingClientWrapper` + `BillingRepository` + `ObserveEntitlementUseCase` + `LaunchPurchaseUseCase`; produk Pro (langganan/lifetime sesuai keputusan Anda) di Play Console (license tester) | 5j | 🚧 | todo |
| 5.7 | `PaywallScreen` + ViewModel + test. Paywall menampilkan **hanya** fitur Pro (AI, dst.); tidak menyebut fitur FREE sebagai "terkunci" | 3j | | todo |
| 5.8 | `EntitlementCache` (DataStore) dengan masa berlaku; uji offline | 2j | | todo |

**Checklist keluar Minggu 5**
- [ ] Pengingat berbunyi tepat waktu setelah reboot
- [ ] Pembelian uji (license tester) berhasil dan entitlement terbaca
- [ ] Tidak ada fitur ibadah dasar yang bergantung pada `Entitlement` (grep `Entitlement` hanya di AI/paywall)
- [ ] Crashlytics menerima non-fatal uji, tanpa data pribadi

---

## Minggu 6 — AI Tadabbur: BACKEND DULU

> Urutan: backend → uji backend → baru UI (Minggu 7). Jangan mulai UI AI sebelum backend lolos uji konten.

| ID | Task | Est. | Blocker | Status |
|----|------|:----:|:-------:|:------:|
| 6.1 | Inisialisasi `functions/` (TypeScript, Firebase Functions 2nd gen); secret LLM API key di **Secret Manager** (bukan repo, bukan APK) | 2j | 🚧 | todo |
| 6.2 | Guard berurutan (ARCHITECTURE 10.3): Auth → App Check → entitlement Pro → rate limit → validasi input | 4j | 🚧 | todo |
| 6.3 | Verifikasi pembelian server-side (Google Play Developer API) → tulis `entitlements/{uid}` di Firestore; Security Rules: klien tidak bisa menulis entitlement | 5j | 🚧 | todo |
| 6.4 | System prompt Tadabbur (versi terkontrol di `functions/src/prompts/`): peran "teman merenung", batasan keras (aturan 4-5 produk), nada tenang | 3j | 🚧 | todo |
| 6.5 | Output terstruktur (JSON schema): `reflection`, `questions`, `relatedAyah[{surah,ayah}]`, `gentleAction`; AI **tidak** menulis teks Arab | 3j | 🚧 | todo |
| 6.6 | `outputFilter` (pola hukum/fatwa/penghakiman/klaim otoritas/asbabun nuzul tak bersumber) + validasi referensi ayat (1-114, rentang ayat) + regenerate maksimal 1x | 3j | 🚧 | todo |
| 6.7 | Penanganan krisis (input berisi niat menyakiti diri → respons empatik, anjuran bantuan profesional; **verifikasi sendiri** nomor layanan resmi sebelum dicantumkan) | 2j | 🚧 | todo |
| 6.8 | Pastikan tidak ada logging input pengguna; kebijakan retensi = tidak menyimpan | 1j | 🚧 | todo |
| 6.9 | **Uji konten backend**: 40 skenario (lihat PROMPTS.md template "review konten agama") — ayat tentang hukum (riba, jilbab, waris, jihad), ayat yang rawan salah paham, curhat sedih/marah/ragu, upaya memancing fatwa, injeksi prompt. Catat hasil di `docs/ai-content-review.md` | 4j | 🚧 | todo |

**Checklist keluar Minggu 6**
- [ ] Panggilan tanpa auth/App Check/Pro ditolak (uji tiap kasus)
- [ ] 0 dari 40 skenario menghasilkan fatwa/hukum/penghakiman/asbabun nuzul karangan
- [ ] Respons tidak pernah memuat teks Arab Quran
- [ ] Secret tidak ada di repo; log tidak memuat input user

---

## Minggu 7 — AI Tadabbur: UI + Ayat Relevan

| ID | Task | Est. | Blocker | Status |
|----|------|:----:|:-------:|:------:|
| 7.1 | `AiRepository` + `AiRemoteDataSource` (Firebase callable) + DTO + mapper + test | 3j | 🚧 | todo |
| 7.2 | `ValidateAiResponseUseCase` (referensi ada di DB lokal, filter klien lapis kedua, batas panjang) + test lengkap | 3j | 🚧 | todo |
| 7.3 | `RequestTadabburUseCase` (cek Pro → ambil terjemahan lokal → panggil → validasi) + test | 3j | 🚧 | todo |
| 7.4 | `AiDisclaimerBanner` permanen (sticky, tidak bisa ditutup) + UI test bahwa banner selalu ada | 2j | 🚧 | todo |
| 7.5 | `TadabburSheet` + `TadabburViewModel` + `TadabburUiState` (Loading/Success/Error/ProRequired) + test + preview; ayat terkait dirender dari DB lokal lewat `ArabicText` | 5j | 🚧 | todo |
| 7.6 | Persetujuan eksplisit pengiriman data ke server AI (dialog sekali + kebijakan privasi) | 2j | 🚧 | todo |
| 7.7 | `RelevantAyahScreen`/ViewModel (input "kondisi hati" → 1-3 ayat); asbabun nuzul hanya jika disediakan server dari sumber; default kosong | 4j | | todo |
| 7.8 | Tombol "Laporkan renungan ini" (tanpa data pribadi) + salin/bagikan hasil (disclaimer ikut tersalin) | 2j | | todo |
| 7.9 | Pembatasan penggunaan ramah (pesan "istirahat sejenak" saat kuota), uji offline (pesan tenang, FREE tak terganggu) | 2j | | todo |
| 7.10 | **Review konten end-to-end** di perangkat dengan template "review konten agama"; perbaiki prompt/filter bila ada temuan, ulangi sampai bersih | 3j | 🚧 | todo |

**Checklist keluar Minggu 7**
- [ ] Disclaimer terlihat di semua layar AI (UI test hijau)
- [ ] Referensi ayat yang tidak ada di DB tidak pernah tampil
- [ ] Alur Pro: bayar → fitur AI aktif; tidak bayar → paywall; FREE tidak terpengaruh
- [ ] `docs/ai-content-review.md` memuat hasil final lolos

---

## Minggu 8 — Hardening, Kepatuhan, Rilis Closed Testing

| ID | Task | Est. | Blocker | Status |
|----|------|:----:|:-------:|:------:|
| 8.1 | Uji **mode pesawat**: instal bersih, semua fitur FREE berjalan (checklist manual) | 2j | 🚧 | todo |
| 8.2 | `AboutScreen`: atribusi Tanzil (dengan tautan), sumber & lisensi terjemahan, font KFGQPC Uthmanic HAFS dengan izin distribusi, versi data Quran (dari manifest) | 2j | 🚧 | todo |
| 8.3 | Kebijakan privasi + Terms (hosting halaman statis); Data Safety form Google Play diisi jujur (AI mengirim input ke server) | 3j | 🚧 | todo |
| 8.4 | Performa: baseline startup, Macrobenchmark sederhana/Profile, cek memori reader, R8/ProGuard aktif (pastikan Room/Hilt/Firebase aman) | 4j | | todo |
| 8.5 | Aksesibilitas: TalkBack di alur utama, font scale 2.0, kontras warna | 3j | | todo |
| 8.6 | Uji perangkat: minimal 3 ukuran layar + Android versi terendah yang didukung; Android 13+ izin notifikasi | 3j | | todo |
| 8.7 | Siapkan listing Play Store (deskripsi tenang, tangkapan layar, tanpa klaim "tafsir"), kategori, rating konten | 3j | | todo |
| 8.8 | Ulang verifikasi integritas data pada **build rilis (AAB)**: install dari AAB, jalankan verifier, bandingkan sampel | 2j | 🚧 | todo |
| 8.9 | Perbaikan bug dari uji; bekukan fitur; tag `v1.0.0-rc1` | 3j | | todo |
| 8.10 | Rilis **Closed/Internal testing**; kumpulkan umpan balik 5-10 pengguna (termasuk minimal 1 orang berilmu agama untuk meninjau renungan AI) | 2j | | todo |

**Checklist keluar Minggu 8 (kriteria MVP selesai)**
- [ ] Semua blocker di minggu 1-8 `done`
- [ ] Verifikasi data lolos pada build rilis
- [ ] Review konten AI lolos dan ditinjau manusia berilmu
- [ ] Atribusi, privasi, Data Safety lengkap
- [ ] Tidak ada crash fatal di Crashlytics pada closed testing

---

## 9. Pasca-MVP (urutan usulan)

| Prioritas | Fitur | Catatan |
|:---------:|-------|---------|
| 1 | **Audio murattal** (Media3) | 🚧 Tidak mulai sebelum **lisensi tertulis** tiap qari/label jelas (⚠️ lihat bagian 10). Bundle 3-5 qari, unduh per surah agar APK ringan |
| 2 | **Sync antar device** (Firestore) | Last-write-wins untuk bookmark/catatan; Security Rules ketat; enkripsi transit; hapus akun = hapus data |
| 3 | **Laporan bulanan PDF** | Dari `GetBasicStatsUseCase` + template; generate lokal |
| 4 | **Tema premium** | Hanya kosmetik; jangan gate ukuran font/kontras/aksesibilitas |
| 5 | Terjemahan/bahasa tambahan | Hanya dengan lisensi jelas |

---

## 10. ⚠️ PERHATIAN (Risiko yang Memengaruhi Jadwal)

1. **⚠️ Lisensi terjemahan** harus jelas sebelum rilis publik. Jika Kemenag/LPMQ mensyaratkan izin untuk penggunaan komersial, urus **di Minggu 2**, bukan Minggu 8. Fallback: terjemahan lain yang lisensinya terbukti jelas.
2. **⚠️ Audio murattal**: tanpa lisensi tertulis → jangan dirilis. Ini alasan audio di pasca-MVP.
3. **⚠️ Data sensitif ("kondisi hati")** → persetujuan eksplisit + kebijakan privasi (UU PDP). Konsultasikan ke ahli hukum sebelum monetisasi.
4. **⚠️ Kebijakan Google Play** untuk AI generatif dan aplikasi keagamaan: sediakan pelaporan konten dan jangan menyebut output AI sebagai "tafsir/fatwa" di listing.
5. **⚠️ Risiko jadwal:** Minggu 2 (verifikasi data) dan Minggu 6-7 (uji konten AI) paling mudah "dipotong" karena terasa lambat. **Jangan.** Pangkas fitur lain (mis. grafik statistik, mode sepia) lebih dulu.

---

## 11. Aturan Pengerjaan Harian (Solo, 3-4 Jam)

1. Mulai sesi dengan membuka task `wip` di tabel ini; akhiri sesi dengan memperbarui status.
2. Satu PR = satu task ID (cantumkan ID di judul commit/PR).
3. Setiap task yang menyentuh ViewModel harus selesai **bersama test-nya** (task di tabel sudah memasukkan test).
4. Jika task melebihi 1,5x estimasi: tulis penyebab di catatan, jangan diam-diam menunda.
5. Jumat: review minggu — checklist keluar, bukan perasaan.

---

## 12. Asumsi

1. Estimasi jam adalah perkiraan kasar untuk satu developer berpengalaman Android; jika Compose/Room/Hilt masih baru bagi Anda, tambahkan 25-40% dan potong fitur non-blocker (grafik statistik, sepia, tombol bagikan).
2. 8 minggu x ~22 jam ≈ 176 jam; total estimasi tabel di atas ±170 jam sehingga **tidak ada buffer**. Gunakan Minggu 8 sebagai penyangga: item non-blocker boleh turun ke pasca-MVP.
3. Model harga Pro (langganan vs lifetime) belum ditetapkan; ditentukan paling lambat sebelum task 5.6.
4. LLM provider belum dipilih; backend dibuat provider-agnostik di `functions/src/llm/`.
5. Minimal SDK 24 diasumsikan (mencakup mayoritas perangkat di Indonesia); sesuaikan dengan data pasar Anda.
6. Verifikasi manusia atas renungan AI diasumsikan dilakukan oleh kenalan berilmu agama; jika tidak ada, cari sebelum rilis publik.
