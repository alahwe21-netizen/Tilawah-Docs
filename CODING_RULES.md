# CODING_RULES.md — Tilawah

> Aturan ini mengikat manusia **dan** AI yang menulis kode di repo ini. Rujuk `ARCHITECTURE.md` untuk struktur dan alur. Jika ragu, ikuti dokumen ini.
> Kata kunci: **WAJIB** = tidak boleh dilanggar. **DILARANG** = tidak boleh dilakukan. **SEBAIKNYA** = default, boleh dilanggar dengan alasan di komentar PR.

---

## 1. Naming Convention

### 1.1 File & Class

| Jenis | Aturan | Contoh |
|-------|--------|--------|
| Screen Compose | `<Nama>Screen.kt` | `QuranReaderScreen.kt` |
| ViewModel | `<Nama>ViewModel.kt` | `QuranReaderViewModel.kt` |
| UiState | `<Nama>UiState.kt` (sealed interface) | `QuranReaderUiState.kt` |
| Event sekali jalan | `<Nama>Event` | `QuranReaderEvent` |
| UseCase | `<KataKerja><Objek>UseCase` | `GetAyahsBySurahUseCase` |
| Repository (interface) | `<Nama>Repository` di `domain/repository` | `QuranRepository` |
| Repository (impl) | `<Nama>RepositoryImpl` di `data/repository` | `QuranRepositoryImpl` |
| Entity Room | `<Nama>Entity` | `AyahEntity` |
| DTO jaringan | `<Nama>Dto` | `TadabburResponseDto` |
| Domain model | Kata benda polos, tanpa suffix | `Ayah`, `Surah`, `Bookmark` |
| Model khusus UI | `<Nama>Ui` | `AyahUi` |
| Mapper | `<Sumber>To<Tujuan>` sebagai extension | `AyahEntity.toDomain()` |
| Hilt module | `<Area>Module` | `DatabaseModule` |
| Composable komponen | PascalCase, kata benda | `AyahItem`, `ReaderToolbar` |
| Test | `<KelasYangDiuji>Test` | `QuranReaderViewModelTest` |

### 1.2 Function & Variable

- Function: `camelCase`, diawali kata kerja (`loadAyahs`, `toggleBookmark`).
- Composable: `PascalCase`, kata benda (bukan kata kerja).
- Boolean: awalan `is`, `has`, `should`, `can` (`isBookmarked`, `canRetry`).
- `StateFlow` publik: kata benda (`uiState`); backing field privat: `_uiState`.
- Handler event dari UI: `on<Aksi>` (`onAyahClick`, `onRetryClick`).
- Konstanta: `SCREAMING_SNAKE_CASE` di `companion object`/top-level `const val`.
- Test: backtick dalam Bahasa Indonesia yang menjelaskan perilaku: `` `saat ayat sudah dibookmark, toggle menghapus bookmark` ``.

### 1.3 Resource

| Jenis | Aturan | Contoh |
|-------|--------|--------|
| String | `<fitur>_<elemen>_<deskripsi>` | `reader_toolbar_title`, `ai_disclaimer` |
| Pesan error | `error_<AppError>` | `error_network`, `error_data_corrupt` |
| Drawable | `ic_<nama>` / `img_<nama>` | `ic_bookmark_filled` |
| Dimensi | Dipakai lewat objek `Spacing` Compose, bukan XML | `Spacing.md` |
| Font | `amiri_quran` | — |
| Notification channel ID | konstanta di kode | `CHANNEL_DAILY_REMINDER` |

---

## 2. Aturan Compose

### 2.1 Stateless vs Stateful (pola dua lapis)

Setiap screen punya **dua** composable:

1. **Stateful wrapper** (`<Nama>Screen`): mengambil ViewModel via `hiltViewModel()`, mengumpulkan state, menangani event/navigasi.
2. **Stateless content** (`<Nama>Content`): menerima state + lambda, **tanpa** ViewModel, **tanpa** side effect. Inilah yang di-preview dan diuji.

Aturan:

- **WAJIB** `collectAsStateWithLifecycle()`, bukan `collectAsState()`.
- Composable komponen (`AyahItem`, dst.) **WAJIB** stateless. State lokal kecil (expand/collapse, teks sementara) boleh `remember`/`rememberSaveable`.
- ViewModel **DILARANG** diteruskan ke composable anak. Teruskan state dan lambda.
- Lambda event diteruskan sebagai parameter bernama, bukan satu `ViewModel` atau `Function`.
- Hanya `ArabicText` yang merender teks Arab Quran (bagian 8).

### 2.2 Preview Wajib

- Setiap `<Nama>Content` dan komponen publik **WAJIB** punya `@Preview`.
- Minimal preview: state **Loading**, **Success**, **Error**; untuk komponen berteks: preview font scale besar dan dark theme.
- Gunakan anotasi multi-preview kustom `@TilawahPreviews` (light, dark, font scale 1.5x).
- Data preview di file `<Nama>PreviewData.kt` (boleh berisi ayat contoh **hanya di folder `debug`/preview**, lihat bagian 8 aturan pengecualian).

### 2.3 Urutan Modifier

1. Setiap composable publik **WAJIB** menerima `modifier: Modifier = Modifier` sebagai parameter opsional **pertama** setelah parameter wajib.
2. Modifier dari pemanggil dipasang **paling awal** pada rantai: `modifier.fillMaxWidth()...`
3. Urutan dalam rantai (luar → dalam):

```
size/layout (fillMaxWidth, height, weight)
→ semantics/testTag
→ clip / background / border
→ clickable / toggleable / pointerInput
→ padding (padding dalam)
```

Contoh: `modifier.fillMaxWidth().clip(shape).background(color).clickable(onClick = onClick).padding(Spacing.md)`

4. Jangan memakai `padding` luar yang bergantung konteks pemanggil di dalam komponen; biarkan pemanggil mengatur jarak luar.
5. Area sentuh minimum 48dp untuk elemen yang bisa diklik.

### 2.4 Hal lain

- Tidak ada logika bisnis di composable (filter, hitung, format tanggal kompleks) — pindah ke ViewModel/UseCase/mapper.
- `LazyColumn`/`LazyRow` **WAJIB** memakai `key` stabil (mis. `ayah.key.toString()`).
- Hindari alokasi di dalam composable; angkat lambda/objek mahal dengan `remember`.
- `LaunchedEffect` hanya untuk side effect yang terikat key jelas; jangan `LaunchedEffect(Unit)` untuk logika yang seharusnya di ViewModel.
- Aksesibilitas: setiap ikon interaktif punya `contentDescription` dari string resource; ukuran teks mengikuti `sp`.

---

## 3. Aturan ViewModel

1. `@HiltViewModel` + `@Inject constructor`.
2. Expose **satu** `StateFlow<UiState>` (`val uiState: StateFlow<...>`) dan event lewat `Flow` dari `Channel` (`receiveAsFlow()`).
3. **DILARANG** menyimpan atau menerima `Context`, `Activity`, `Resources`, `View` (termasuk `@ApplicationContext`). Butuh string? Kirim `UiText`/`@StringRes` dan resolve di UI.
4. **DILARANG** mengakses Room (DAO/Database), DataStore, Retrofit/Firebase, atau BillingClient langsung. Hanya UseCase (atau Repository interface bila memang tak ada UseCase, lihat ARCHITECTURE bagian 4.2).
5. **DILARANG** mengimpor apa pun dari package `data`.
6. Coroutine hanya di `viewModelScope`; dispatcher tidak di-hardcode (`DispatcherProvider` bila perlu pindah thread, biasanya UseCase/Repository yang pindah).
7. State dibangun dari `combine`/`map` + `stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initial)`.
8. Satu fungsi publik per aksi UI: `onXxx(...)`. UI tidak memanggil fungsi internal.
9. Menangani error: ubah `AppResult.Failure` → `UiState.Error`/event Snackbar. **Tidak** ada `try/catch` mentah (gunakan `runCatchingApp` di lapisan data).
10. `SavedStateHandle` boleh untuk argument navigasi (mis. `surahId`).

---

## 4. Aturan Repository

1. Repository (interface di `domain`) adalah **single source of truth** untuk satu agregat data; semua akses ke data melewatinya.
2. Entity/DTO **tidak keluar** dari `data`; mapper ke domain model dilakukan di RepositoryImpl.
3. Signature standar:

| Kebutuhan | Signature |
|-----------|-----------|
| Observasi data berubah | `fun observeXxx(...): Flow<T>` |
| Baca sekali | `suspend fun getXxx(...): AppResult<T>` |
| Tulis/ubah | `suspend fun saveXxx(...): AppResult<Unit>` |
| Hapus | `suspend fun deleteXxx(...): AppResult<Unit>` |
| Operasi remote | `suspend fun requestXxx(...): AppResult<T>` |

4. Semua fungsi `suspend` memindahkan dirinya ke dispatcher yang tepat (`withContext(dispatchers.io)`) — pemanggil tidak perlu tahu.
5. `Flow` repository **tidak boleh** menerbitkan exception ke kolektor; gunakan `.catch` atau `Flow<AppResult<T>>` untuk aliran yang realistis gagal (remote).
6. Interface tidak menyebut tipe teknis (`Cursor`, `Uri`, `DocumentSnapshot`).
7. Repository tidak berisi logika UI (format teks tampilan).

---

## 5. Aturan Error

1. **DILARANG** melempar exception ke UI. Batas: setiap fungsi `suspend` publik di Repository dan UseCase mengembalikan `AppResult`.
2. **WAJIB** memakai `runCatchingApp { }` untuk membungkus kode yang bisa throw (I/O, Room, jaringan, Firebase, parsing).
3. **DILARANG** menelan `CancellationException` (`runCatchingApp` sudah menjalankan ulang; jangan memakai `runCatching` bawaan Kotlin di coroutine).
4. **DILARANG** `catch (e: Exception) { }` kosong atau yang hanya `log`. Jika menangkap, ubah menjadi `AppError` atau tangani nyata.
5. Pesan ke user **WAJIB** berasal dari `strings.xml` (pemetaan di ARCHITECTURE 7.3), bukan `e.message`.
6. Pesan error teknis boleh ke Crashlytics (non-fatal) **tanpa** data pribadi (tanpa teks catatan, input "kondisi hati", atau email).
7. `AppError.DataCorrupt` **WAJIB** memblokir fitur baca dan tidak boleh di-downgrade menjadi pesan biasa.
8. Gunakan `error()`/`check()`/`require()` hanya untuk menegakkan invariant internal di dalam blok `runCatchingApp`.

---

## 6. Aturan Test

### 6.1 Alat

JUnit4 (atau JUnit5 bila diseragamkan), MockK, Turbine, `kotlinx-coroutines-test`, Robolectric (seperlunya), Compose UI test. Semua ViewModel memakai `MainDispatcherRule`. Waktu memakai `FakeClock`, bukan `System.currentTimeMillis()`.

### 6.2 Minimal per ViewModel

Setiap ViewModel **WAJIB** punya test yang mencakup:

1. State awal = `Loading`.
2. Jalur sukses → `Success` dengan data yang tepat.
3. Jalur gagal → `Error` dengan pesan/aksi yang tepat (tiap `AppError` yang relevan).
4. Setiap fungsi `onXxx` publik: efek ke state atau event.
5. Event sekali jalan (Snackbar/navigasi) terkirim tepat satu kali.
6. Target cakupan: **≥ 80% baris** per ViewModel; 100% pada ViewModel yang menyentuh streak/target dan AI.

### 6.3 Yang wajib diuji (di luar ViewModel)

| Area | Isi test |
|------|----------|
| `CalculateStreakUseCase` | Hari berurutan, lompat hari, zona waktu & pergantian tengah malam, hari ini belum membaca (streak belum putus sampai hari berakhir) |
| `RecordReadingUseCase` | Tidak menghitung ganda ayat sama di hari sama; durasi akumulatif |
| `ValidateAiResponseUseCase` | Referensi ayat tidak ada → ditolak; pola fatwa/hukum → ditolak; panjang berlebih → ditolak; respons valid → lolos |
| `QuranIntegrityVerifier` | Hash cocok, hash beda, jumlah salah |
| Asset Quran | `QuranAssetIntegrityTest` (ARCHITECTURE 9.5) berjalan di CI |
| Mapper | Entity ↔ domain, tanpa kehilangan karakter Arab (assert string sama persis, termasuk harakat) |
| Repository | Dengan Room in-memory: query, urutan ayat, pencarian |
| Arsitektur | `ArchitectureTest` (ARCHITECTURE 5) |
| Compose | Banner disclaimer AI selalu ada pada layar AI; `ArabicText` RTL |

### 6.4 Gaya test

- Pola Given/When/Then dengan komentar singkat.
- Tidak ada `Thread.sleep`; gunakan `advanceUntilIdle()`/Turbine.
- Satu perilaku per test.
- Fake lebih disukai daripada mock untuk Repository sederhana.

---

## 7. Larangan Eksplisit

| # | Larangan | Gantinya |
|---|----------|----------|
| 1 | **DILARANG** `!!` | `?:`, `?.let`, `requireNotNull(x) { "alasan" }` di dalam `runCatchingApp`, atau `checkNotNull` |
| 2 | **DILARANG** `GlobalScope` | `viewModelScope`, `lifecycleScope`, `CoroutineScope` injeksi dengan `SupervisorJob` |
| 3 | **DILARANG** hardcode string yang tampil ke user | `stringResource(R.string.xxx)` / `UiText` |
| 4 | **DILARANG** hardcode warna (`Color(0xFF...)`, `Color.Red`) di composable | Token `MaterialTheme.colorScheme.*` atau token di `Color.kt` |
| 5 | **DILARANG** hardcode dimensi magic number berulang | Objek `Spacing`/`Dimens` |
| 6 | **DILARANG** `runBlocking` di kode produksi | `suspend` |
| 7 | **DILARANG** `Dispatchers.IO` hardcode | `DispatcherProvider` |
| 8 | **DILARANG** `println`/`Log.d` berisi data pengguna | Timber di debug, tanpa data sensitif |
| 9 | **DILARANG** `lateinit` untuk dependensi non-DI | Constructor injection |
| 10 | **DILARANG** `SimpleDateFormat`/`Date` lama | `java.time` (desugaring aktif) |
| 11 | **DILARANG** mengunci fitur ibadah dasar di balik Pro | Lihat bagian 8.6 |
| 12 | **DILARANG** mengimpor `data` dari `presentation` | UseCase/Repository interface |
| 13 | **DILARANG** menyimpan secret/API key LLM di APK atau repo | Secret Manager di Cloud Functions |
| 14 | **DILARANG** `@Suppress` tanpa komentar alasan | — |

Aktifkan: detekt/ktlint di CI, `allWarningsAsErrors = true` untuk modul sendiri, Android Lint `abortOnError = true` untuk `HardcodedText`.

---

## 8. Aturan Konten Agama

> Typo satu huruf pada ayat Quran = **fatal**. Aturan di bagian ini lebih tinggi daripada preferensi gaya mana pun.

1. **DILARANG** menulis ayat Quran (Arab) di kode Kotlin, XML, JSON selain di `assets/quran/` hasil konversi Tanzil, string resource, test, atau komentar. Tidak ada "ayat contoh" di UI produksi.
   - **Pengecualian terbatas:** data preview/test boleh memakai **referensi** (`AyahKey(1, 1)`) dan model dengan teks placeholder jelas seperti `"[teks ayat]"`. Test integritas membaca dari asset yang sama, tidak menyalin teks.
2. **WAJIB** memuat teks Quran dari `QuranDatabase` yang diisi dari `assets/quran/` dan lolos verifikasi checksum (ARCHITECTURE 9).
3. **DILARANG** memodifikasi teks Quran: tidak ada `trim()`, `replace`, `normalize`, `lowercase`, `take`, `substring`, perubahan urutan karakter, atau pembersihan harakat pada teks **yang ditampilkan**. Normalisasi hanya untuk **query pencarian** dan teks `simple-clean` internal.
4. **DILARANG** AI (LLM maupun asisten kode) menghasilkan teks Arab Quran. Output LLM hanya referensi `surah:ayah` yang divalidasi.
5. **DILARANG** menampilkan potongan ayat (terpotong dengan "…", `maxLines`, `ellipsis`) di tempat yang bisa dibaca sebagai teks Quran utuh. Jika ringkasan diperlukan, tampilkan referensi + terjemahan lengkap, atau teks Arab penuh.
6. **DILARANG** menaruh fitur ibadah dasar di balik Pro: mushaf, tracker, target, streak, pengingat, bookmark, catatan, pencarian, statistik dasar. Setiap PR yang menyentuh `EntitlementCheck` wajib menyatakan fitur apa yang di-gate; reviewer menolak jika termasuk daftar ini.
7. Teks Arab hanya dirender lewat `ArabicText` (RTL, font Amiri Quran, tanpa `letterSpacing`, tanpa `TextAlign.Justify` yang merusak sambungan huruf, tanpa `fontSynthesis` tebal buatan).
8. Terjemahan **WAJIB** disertai atribusi sumber di `AboutScreen`; Tanzil wajib diatribusikan dengan tautan.
9. Layar yang menampilkan output AI **WAJIB** menampilkan `AiDisclaimerBanner` permanen: *"Renungan ini bantuan AI, bukan tafsir. Rujuk ulama untuk pemahaman."* Ada UI test.
10. Nada UI dan copy: tenang, tidak menghakimi. **DILARANG** copy yang membuat bersalah ("Kamu gagal!", "Streakmu hilang!"). Contoh pengganti: "Hari ini belum sempat? Tidak apa-apa, mulai lagi kapan pun siap."
11. Output AI **DILARANG** berisi: penetapan hukum (halal/haram/wajib/sunnah/bid'ah sebagai vonis), fatwa, penghakiman terhadap user, klaim otoritas agama ("menurut ulama…" tanpa sumber), tebakan asbabun nuzul. Filter ada di server **dan** klien.
12. Setiap perubahan pada prompt sistem AI **WAJIB** diuji ulang dengan template "review konten agama" (PROMPTS.md) dan hasilnya dilampirkan di PR.
13. Setiap kali asset Quran berubah (versi Tanzil naik), manifest, hash, dan test integritas diperbarui **dalam PR yang sama**, dan diverifikasi manual pada sampel (minimal Al-Fatihah, Ayat Kursi, Al-Ikhlas, Al-Falaq, An-Nas, dan 3 ayat acak).

---

## 9. Contoh Kode: BENAR vs SALAH

### 9.1 Screen + ViewModel + state (stateful/stateless, tanpa Context)

**❌ SALAH**

```kotlin
@Composable
fun QuranReaderScreen(viewModel: QuranReaderViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val ayahs = viewModel.ayahs.collectAsState().value        // tidak lifecycle-aware
    LazyColumn {
        items(ayahs) { ayah ->                                // tanpa key
            Text(
                text = ayah.text,
                color = Color(0xFF1B5E20),                    // warna hardcode
                letterSpacing = 2.sp,                         // merusak huruf Arab
                maxLines = 2,                                 // memotong ayat
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
    Button(onClick = { viewModel.save(context) }) {           // Context ke ViewModel
        Text("Simpan")                                        // string hardcode
    }
}

class QuranReaderViewModel @Inject constructor(
    private val db: QuranDatabase,                            // akses Room langsung
) : ViewModel() {
    val ayahs = MutableStateFlow<List<AyahEntity>>(emptyList()) // MutableStateFlow publik + Entity bocor
    fun save(context: Context) {
        GlobalScope.launch {                                  // GlobalScope
            try { db.ayahDao().insert(...) } catch (e: Exception) { }  // catch kosong
        }
    }
}
```

**✅ BENAR**

```kotlin
// presentation/quran/reader/QuranReaderScreen.kt
@Composable
fun QuranReaderScreen(
    onNavigateBack: () -> Unit,
    onOpenPaywall: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: QuranReaderViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is QuranReaderEvent.ShowSnackbar ->
                    snackbarHostState.showSnackbar(event.message.asString(context))
                is QuranReaderEvent.OpenPaywall -> onOpenPaywall()
                is QuranReaderEvent.OpenTadabbur -> { /* navigasi */ }
            }
        }
    }

    QuranReaderContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onBackClick = onNavigateBack,
        onAyahClick = viewModel::onAyahClick,
        onBookmarkClick = viewModel::onBookmarkClick,
        onRetryClick = viewModel::onRetryClick,
        modifier = modifier,
    )
}

@Composable
internal fun QuranReaderContent(
    uiState: QuranReaderUiState,
    snackbarHostState: SnackbarHostState,
    onBackClick: () -> Unit,
    onAyahClick: (AyahKey) -> Unit,
    onBookmarkClick: (AyahKey) -> Unit,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        when (uiState) {
            QuranReaderUiState.Loading -> LoadingState(Modifier.padding(padding))
            is QuranReaderUiState.Error -> ErrorState(
                message = uiState.message,
                onRetryClick = onRetryClick.takeIf { uiState.canRetry },
                modifier = Modifier.padding(padding),
            )
            is QuranReaderUiState.Success -> LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.lg),
            ) {
                items(items = uiState.ayahs, key = { it.key.toString() }) { ayah ->
                    AyahItem(
                        ayah = ayah,
                        isBookmarked = ayah.key in uiState.bookmarkedKeys,
                        showTranslation = uiState.showTranslation,
                        onClick = { onAyahClick(ayah.key) },
                        onBookmarkClick = { onBookmarkClick(ayah.key) },
                    )
                }
            }
        }
    }
}

@TilawahPreviews
@Composable
private fun QuranReaderContentLoadingPreview() {
    TilawahTheme {
        QuranReaderContent(
            uiState = QuranReaderUiState.Loading,
            snackbarHostState = remember { SnackbarHostState() },
            onBackClick = {}, onAyahClick = {}, onBookmarkClick = {}, onRetryClick = {},
        )
    }
}
```

```kotlin
// presentation/quran/reader/QuranReaderViewModel.kt
@HiltViewModel
class QuranReaderViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getAyahsBySurah: GetAyahsBySurahUseCase,
    private val observeBookmarks: ObserveBookmarksUseCase,
    private val toggleBookmark: ToggleBookmarkUseCase,
    private val recordReading: RecordReadingUseCase,
) : ViewModel() {

    private val surahNumber: Int = checkNotNull(savedStateHandle[ARG_SURAH]) // dilempar saat konstruksi: bug developer, bukan runtime user
    private val reload = MutableStateFlow(0)

    val uiState: StateFlow<QuranReaderUiState> =
        reload.flatMapLatest {
            combine(
                flow { emit(getAyahsBySurah(surahNumber)) },
                observeBookmarks(surahNumber),
            ) { ayahsResult, bookmarks ->
                ayahsResult.fold(
                    onSuccess = { ayahs -> ayahs.toSuccessState(bookmarks) },
                    onFailure = { error -> error.toErrorState() },
                )
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), QuranReaderUiState.Loading)

    private val _events = Channel<QuranReaderEvent>(Channel.BUFFERED)
    val events: Flow<QuranReaderEvent> = _events.receiveAsFlow()

    fun onRetryClick() { reload.update { it + 1 } }

    fun onBookmarkClick(key: AyahKey) {
        viewModelScope.launch {
            toggleBookmark(key).fold(
                onSuccess = { },
                onFailure = { _events.send(QuranReaderEvent.ShowSnackbar(it.toUiText())) },
            )
        }
    }

    fun onAyahClick(key: AyahKey) {
        viewModelScope.launch { _events.send(QuranReaderEvent.OpenTadabbur(key)) }
    }

    companion object { const val ARG_SURAH = "surah" }
}
```

> Catatan: `checkNotNull` pada `SavedStateHandle` adalah invariant navigasi (bug developer), bukan error runtime pengguna; ini pengecualian yang diizinkan karena terjadi saat konstruksi, bukan di jalur data.

### 9.2 Repository dengan `AppResult`

**❌ SALAH**

```kotlin
class QuranRepositoryImpl @Inject constructor(private val dao: AyahDao) {
    // mengembalikan Entity, melempar exception, tidak ada pemindahan dispatcher
    suspend fun getAyahs(surah: Int): List<AyahEntity> = dao.getBySurah(surah)

    fun text(surah: Int, ayah: Int): String =
        dao.find(surah, ayah)!!.textUthmani.trim()      // !! dan trim() pada teks Quran
}
```

**✅ BENAR**

```kotlin
// domain/repository/QuranRepository.kt
interface QuranRepository {
    suspend fun getAyahsBySurah(surah: Int): AppResult<List<Ayah>>
    suspend fun getAyah(key: AyahKey): AppResult<Ayah>
    fun observeSurahList(): Flow<List<Surah>>
}

// data/repository/QuranRepositoryImpl.kt
class QuranRepositoryImpl @Inject constructor(
    private val ayahDao: AyahDao,
    private val translationDao: TranslationDao,
    private val dispatchers: DispatcherProvider,
) : QuranRepository {

    override suspend fun getAyahsBySurah(surah: Int): AppResult<List<Ayah>> =
        withContext(dispatchers.io) {
            runCatchingApp {
                val rows = ayahDao.getBySurah(surah)
                check(rows.isNotEmpty()) { "surah $surah kosong" }
                val translations = translationDao.getBySurah(surah).associateBy { it.ayah }
                rows.map { it.toDomain(translations[it.ayah]) } // mapper TIDAK mengubah teks Arab
            }
        }

    override suspend fun getAyah(key: AyahKey): AppResult<Ayah> =
        withContext(dispatchers.io) {
            runCatchingApp {
                val row = ayahDao.find(key.surah, key.ayah)
                    ?: return@runCatchingApp null
                row.toDomain(translationDao.find(key.surah, key.ayah))
            }.flatMap { ayah ->
                ayah?.let { AppResult.Success(it) } ?: AppResult.Failure(AppError.NotFound)
            }
        }

    override fun observeSurahList(): Flow<List<Surah>> =
        ayahDao.observeSurahList().map { list -> list.map { it.toDomain() } }.flowOn(dispatchers.io)
}

// data/mapper/QuranMappers.kt
fun AyahEntity.toDomain(translation: TranslationEntity?): Ayah = Ayah(
    key = AyahKey(surah, ayah),
    textArabic = textUthmani,           // apa adanya; tidak ada trim/normalize
    translationId = translation?.text,
)
```

### 9.3 Konten agama & string/warna (tanpa hardcode)

**❌ SALAH**

```kotlin
@Composable
fun AyatKursiCard() {
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F8E9))) {
        Text("اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ")   // ayat hardcode, dan terpotong
        Text("Kamu sudah 3 hari tidak membaca. Jangan malas!")        // menghakimi + hardcode
    }
}
```

**✅ BENAR**

```kotlin
@Composable
fun FeaturedAyahCard(
    ayah: AyahUi,                       // berasal dari QuranDatabase lewat ViewModel
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Column(Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            ArabicText(text = ayah.textArabic)                          // satu-satunya jalur render Arab
            ayah.translation?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
fun GentleReturnMessage(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.home_gentle_return),            // "Hari ini belum sempat? Tidak apa-apa, mulai lagi kapan pun siap."
        style = MaterialTheme.typography.bodyLarge,
        modifier = modifier,
    )
}
```

```kotlin
// core/designsystem/component/ArabicText.kt
@Composable
fun ArabicText(
    text: String,
    modifier: Modifier = Modifier,
    fontScale: Float = 1f,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Text(
            text = text,                        // TIDAK diubah
            modifier = modifier.fillMaxWidth(),
            style = TilawahTypography.quranArabic.let {
                it.copy(fontSize = it.fontSize * fontScale, lineHeight = it.lineHeight * fontScale)
            },
            textAlign = TextAlign.Start,        // Start di RTL = kanan; hindari Justify
            // TANPA letterSpacing, TANPA maxLines, TANPA overflow
        )
    }
}
```

---

## 10. Checklist PR (copy ke deskripsi PR)

- [ ] Tidak ada `!!`, `GlobalScope`, string/warna hardcode
- [ ] Tidak ada import `data` dari `presentation`; test arsitektur hijau
- [ ] ViewModel punya test sukses + gagal + event
- [ ] Preview ada (Loading/Success/Error)
- [ ] Tidak ada teks Quran di kode; render lewat `ArabicText`
- [ ] Tidak ada fitur ibadah dasar yang di-gate Pro
- [ ] Layar AI menampilkan `AiDisclaimerBanner`
- [ ] Copy UI tenang, tidak menghakimi
- [ ] Jika menyentuh asset/prompt AI: bukti verifikasi dilampirkan

---

## 11. Asumsi

1. Menggunakan `kotlinx.collections.immutable` (`ImmutableList`/`ImmutableSet`) di UiState; jika tidak mau, ganti dengan `List`/`Set` dan aktifkan Compose strong skipping (default di Kotlin 2.x terbaru).
2. `UiText`, `Spacing`, `TilawahPreviews`, `TilawahTypography.quranArabic` didefinisikan di `core/` (Minggu 1-2 di ROADMAP).
3. Contoh `ViewModel` menyederhanakan pembuatan `toSuccessState`/`toErrorState`/`toUiText` sebagai extension di file yang sama atau `*Mappers.kt` presentation.
4. Detekt, ktlint, dan Konsist dipakai; konfigurasi lengkapnya ditambahkan di Minggu 1.
5. Pengecualian `checkNotNull(savedStateHandle[...])` diterima karena merupakan kesalahan programmer di titik konstruksi, bukan jalur data pengguna.
