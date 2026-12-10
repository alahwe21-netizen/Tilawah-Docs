# CLAUDE.md — Aturan Keras Proyek Tilawah

> Ringkasan wajib dari `CODING_RULES.md` bagian 7 (Larangan Eksplisit) dan bagian 8 (Aturan Konten Agama).
> Dokumen lengkap: [CODING_RULES.md](CODING_RULES.md). Jika ringkasan ini bertentangan dengan dokumen lengkap, **CODING_RULES.md yang menang**.

## Konten agama (lebih tinggi dari preferensi gaya apa pun)

1. **DILARANG** menulis, mengetik, atau men-generate ayat Quran/teks Arab Quran di kode, XML, JSON (selain `assets/quran/` hasil konversi Tanzil), string resource, test, komentar, README, atau prompt. Placeholder yang diizinkan: `"[teks ayat]"` atau referensi `AyahKey(1, 1)`.
2. **WAJIB** memuat teks Quran dari `QuranDatabase` yang diisi dari `assets/quran/` dan lolos verifikasi checksum.
3. **DILARANG** memodifikasi teks Quran yang ditampilkan (`trim`, `replace`, `normalize`, `lowercase`, `take`, `substring`, hapus harakat). Normalisasi hanya untuk query pencarian.
4. **DILARANG** AI/LLM menghasilkan teks Arab Quran; output hanya referensi `surah:ayah` yang divalidasi terhadap DB lokal.
5. **DILARANG** menampilkan potongan ayat (`…`, `maxLines`, `ellipsis`) yang bisa dibaca sebagai ayat utuh.
6. **DILARANG** mengunci fitur ibadah dasar di balik Pro: mushaf, tracker, target, streak, pengingat, bookmark, catatan, pencarian, statistik dasar.
7. Teks Arab hanya dirender lewat `ArabicText` (RTL, font KFGQPC Uthmanic HAFS, tanpa `letterSpacing`, tanpa `TextAlign.Justify`, tanpa bold sintetis).
8. Terjemahan **WAJIB** disertai atribusi sumber di `AboutScreen`; Tanzil wajib diatribusikan dengan tautan.
9. Layar output AI **WAJIB** menampilkan `AiDisclaimerBanner` permanen: "Renungan ini bantuan AI, bukan tafsir. Rujuk ulama untuk pemahaman." Ada UI test.
10. Nada UI tenang, tidak menghakimi. **DILARANG** copy yang membuat bersalah ("Kamu gagal!", "Streakmu hilang!").
11. Output AI **DILARANG** berisi fatwa, penetapan hukum, penghakiman, klaim otoritas tanpa sumber, atau tebakan asbabun nuzul.
12. Perubahan prompt sistem AI **WAJIB** diuji ulang dengan template "review konten agama" (PROMPTS.md) dan hasilnya dilampirkan di PR.
13. Perubahan asset Quran **WAJIB** memperbarui manifest, hash, dan test integritas dalam PR yang sama.

## Larangan kode

| # | Larangan | Gantinya |
|---|----------|----------|
| 1 | `!!` | `?:`, `?.let`, `requireNotNull(x) { "alasan" }` di dalam `runCatchingApp`, `checkNotNull` |
| 2 | `GlobalScope` | `viewModelScope`, `lifecycleScope`, `CoroutineScope` injeksi + `SupervisorJob` |
| 3 | Hardcode string yang tampil ke user | `stringResource(R.string.xxx)` / `UiText` |
| 4 | Hardcode warna di composable | `MaterialTheme.colorScheme.*` atau token di `Color.kt` |
| 5 | Hardcode dimensi magic number berulang | objek `Spacing`/`Dimens` |
| 6 | `runBlocking` di kode produksi | `suspend` |
| 7 | `Dispatchers.IO` hardcode | `DispatcherProvider` |
| 8 | `println`/`Log.d` berisi data pengguna | Timber di debug, tanpa data sensitif |
| 9 | `lateinit` untuk dependensi non-DI | constructor injection |
| 10 | `SimpleDateFormat`/`Date` lama | `java.time` (desugaring aktif) |
| 11 | Mengunci fitur ibadah dasar di balik Pro | lihat bagian konten agama #6 |
| 12 | Mengimpor `data` dari `presentation` | UseCase/Repository interface |
| 13 | Menyimpan secret/API key LLM di APK atau repo | Secret Manager di Cloud Functions |
| 14 | `@Suppress` tanpa komentar alasan | selalu sertakan alasan |

## Penegakan otomatis

- Detekt, ktlint, dan Android Lint (`HardcodedText` = error) berjalan di CI.
- `ArchitectureTest` (Konsist) menegakkan aturan dependency antar layer.
- Pemeriksaan secret: `git ls-files | grep -Ei "google-services|\\.jks|\\.keystore|\\.env"` harus kosong.
