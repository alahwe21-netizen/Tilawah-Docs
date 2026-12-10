# ARCHITECTURE.md — Tilawah

> "Baca, pahami, dekat." — Quran tracker + AI tadabbur untuk muslim Indonesia.
> Dokumen ini adalah sumber kebenaran arsitektur. Jika kode bertentangan dengan dokumen ini, dokumen ini yang menang, kecuali ADR di bagian 11 diperbarui.

---

## 1. Prinsip Utama

1. **Teks Quran adalah data, bukan kode.** Tidak pernah di-generate, tidak pernah di-hardcode, tidak pernah dimodifikasi. Sumber tunggal: Tanzil.net.
2. **Offline-first.** Semua fitur FREE harus berjalan penuh tanpa internet, tanpa login.
3. **Fitur ibadah dasar tidak pernah di-lock.** Mushaf, tracker, target, streak, pengingat, bookmark, catatan, pencarian, statistik dasar = FREE selamanya.
4. **AI tidak pernah menulis teks Arab.** AI hanya mengembalikan *referensi* (`surah:ayat`). Teks Arab selalu dirender dari database lokal yang sudah terverifikasi.
5. **Sederhana untuk solo developer.** Single Gradle module, layer dipisah dengan package + aturan dependency yang ditegakkan lewat test.
6. **Nada tenang.** Streak dan notifikasi tidak boleh membuat user merasa bersalah.

---

## 2. Gambaran Layer

Tiga layer: **presentation**, **domain**, **data**. Domain tidak bergantung pada siapa pun.

```
┌──────────────────────────────────────────────────────────────────┐
│                        PRESENTATION                              │
│  Compose Screen ──► ViewModel (StateFlow<UiState>, Channel<Event>)│
│  (stateless UI)      │                                           │
└──────────────────────┼───────────────────────────────────────────┘
                       │ memanggil
                       ▼
┌──────────────────────────────────────────────────────────────────┐
│                          DOMAIN                                  │
│  UseCase  ──►  Repository (INTERFACE)   ◄── Model (pure Kotlin)  │
│  (1 aksi bisnis)   (kontrak)                                     │
└──────────────────────▲───────────────────────────────────────────┘
                       │ mengimplementasi
┌──────────────────────┴───────────────────────────────────────────┐
│                            DATA                                  │
│  RepositoryImpl ──► DataSource                                   │
│                      ├─ Local: QuranDatabase (Room, read-only*)  │
│                      ├─ Local: UserDatabase (Room)               │
│                      ├─ Local: DataStore (preferences)           │
│                      ├─ Remote: Firestore (sync, Pro)            │
│                      ├─ Remote: AI Cloud Function (Pro)          │
│                      └─ Billing: Play Billing                    │
│  Mapper: Entity/DTO ◄──► Domain Model                            │
└──────────────────────────────────────────────────────────────────┘

* "read-only" secara kontrak: hanya QuranImporter yang boleh menulis.

Aset bundled (APK):
  assets/quran/quran-uthmani.json      ← dikonversi dari Tanzil
  assets/quran/quran-simple-clean.json ← untuk pencarian saja
  assets/quran/id.indonesian.json      ← terjemahan
  assets/quran/manifest.json           ← checksum + jumlah + atribusi
  assets/fonts/uthmanic_hafs.ttf  ← lisensi KFGQPC Uthmanic HAFS
```

---

## 3. Struktur Package

Single module `:app`. Package root: `com.muslimlokal.tilawah`.

```
app/src/main/
├── AndroidManifest.xml
├── assets/
│   ├── quran/
│   │   ├── quran-uthmani.json
│   │   ├── quran-simple-clean.json
│   │   ├── id.indonesian.json
│   │   └── manifest.json
│   └── licenses/
│       ├── TANZIL_LICENSE.txt
│       ├── TERJEMAHAN_SOURCE.txt
│       └── KFGQPC_UTHMANIC_HAFS.txt
├── res/
│   ├── font/uthmanic_hafs.ttf
│   ├── values/strings.xml            (default: Indonesia)
│   ├── values-en/strings.xml         (opsional, pasca MVP)
│   ├── values/colors.xml             (hanya warna dasar untuk theme XML/splash)
│   └── drawable/, mipmap-*/, xml/
└── java/com/muslimlokal/tilawah/
    ├── TilawahApp.kt                 (@HiltAndroidApp, init Crashlytics, WorkManager config)
    ├── MainActivity.kt               (@AndroidEntryPoint, setContent { TilawahApp() })
    │
    ├── core/
    │   ├── common/
    │   │   ├── AppResult.kt          (sealed Result + map/flatMap/fold)
    │   │   ├── AppError.kt           (sealed error domain)
    │   │   ├── ErrorMapper.kt        (Throwable → AppError)
    │   │   ├── RunCatchingApp.kt     (runCatchingApp { })
    │   │   ├── DispatcherProvider.kt
    │   │   └── Clock.kt              (abstraksi waktu untuk test streak)
    │   ├── designsystem/
    │   │   ├── theme/
    │   │   │   ├── Color.kt          (token warna, light + dark + sepia)
    │   │   │   ├── Type.kt           (typography Latin + QuranTextStyle)
    │   │   │   ├── Shape.kt
    │   │   │   ├── Spacing.kt
    │   │   │   └── TilawahTheme.kt
    │   │   └── component/
    │   │       ├── ArabicText.kt     (SATU-SATUNYA composable render teks Arab)
    │   │       ├── AiDisclaimerBanner.kt
    │   │       ├── LoadingState.kt, ErrorState.kt, EmptyState.kt
    │   │       └── TilawahTopBar.kt, TilawahButton.kt, dst.
    │   └── ui/
    │       ├── UiText.kt             (wrapper string resource / dynamic)
    │       └── Modifiers.kt
    │
    ├── domain/
    │   ├── model/
    │   │   ├── quran/   Surah.kt, Ayah.kt, AyahKey.kt, Juz.kt, Translation.kt
    │   │   ├── tracker/ ReadingSession.kt, DailyGoal.kt, Streak.kt, ReadingStats.kt
    │   │   ├── user/    Bookmark.kt, Note.kt, ReminderConfig.kt, UserSettings.kt
    │   │   ├── ai/      Tadabbur.kt, RelevantAyahSuggestion.kt, AiQuota.kt
    │   │   └── billing/ Entitlement.kt, ProProduct.kt
    │   ├── repository/
    │   │   ├── QuranRepository.kt
    │   │   ├── TrackerRepository.kt
    │   │   ├── BookmarkRepository.kt
    │   │   ├── ReminderRepository.kt
    │   │   ├── SettingsRepository.kt
    │   │   ├── AiRepository.kt
    │   │   ├── BillingRepository.kt
    │   │   └── AuthRepository.kt
    │   └── usecase/
    │       ├── quran/    GetSurahListUseCase, GetAyahsBySurahUseCase, SearchAyahUseCase,
    │       │             VerifyQuranIntegrityUseCase, GetLastReadPositionUseCase
    │       ├── tracker/  RecordReadingUseCase, GetTodayProgressUseCase,
    │       │             CalculateStreakUseCase, GetBasicStatsUseCase, SetDailyGoalUseCase
    │       ├── bookmark/ ToggleBookmarkUseCase, SaveNoteUseCase, ObserveBookmarksUseCase
    │       ├── reminder/ ScheduleReminderUseCase, CancelReminderUseCase
    │       ├── ai/       RequestTadabburUseCase, RequestRelevantAyahUseCase,
    │       │             ValidateAiResponseUseCase
    │       └── billing/  ObserveEntitlementUseCase, LaunchPurchaseUseCase
    │
    ├── data/
    │   ├── local/
    │   │   ├── quran/
    │   │   │   ├── QuranDatabase.kt
    │   │   │   ├── dao/       SurahDao.kt, AyahDao.kt, TranslationDao.kt, AyahFtsDao.kt
    │   │   │   ├── entity/    SurahEntity.kt, AyahEntity.kt, TranslationEntity.kt,
    │   │   │   │              AyahFtsEntity.kt
    │   │   │   ├── asset/     QuranAssetReader.kt, QuranManifest.kt
    │   │   │   ├── QuranImporter.kt
    │   │   │   └── QuranIntegrityVerifier.kt
    │   │   ├── user/
    │   │   │   ├── UserDatabase.kt
    │   │   │   ├── dao/       ReadingSessionDao.kt, BookmarkDao.kt, NoteDao.kt
    │   │   │   └── entity/    ReadingSessionEntity.kt, BookmarkEntity.kt, NoteEntity.kt
    │   │   └── datastore/     SettingsDataStore.kt, ReminderDataStore.kt, ProtoSerializers.kt
    │   ├── remote/
    │   │   ├── ai/            AiRemoteDataSource.kt, AiApi.kt (Firebase Functions callable),
    │   │   │                  dto/ TadabburRequestDto.kt, TadabburResponseDto.kt
    │   │   └── firestore/     SyncRemoteDataSource.kt  (Pro, pasca-MVP)
    │   ├── billing/           BillingClientWrapper.kt, EntitlementCache.kt
    │   ├── repository/        QuranRepositoryImpl.kt, TrackerRepositoryImpl.kt, ... (Impl)
    │   ├── mapper/            QuranMappers.kt, TrackerMappers.kt, AiMappers.kt
    │   └── worker/            ReminderWorker.kt, QuranImportWorker.kt (opsional)
    │
    ├── di/
    │   ├── DatabaseModule.kt
    │   ├── DataStoreModule.kt
    │   ├── RepositoryModule.kt   (@Binds Impl → interface)
    │   ├── FirebaseModule.kt
    │   ├── BillingModule.kt
    │   └── DispatcherModule.kt
    │
    └── presentation/
        ├── navigation/   TilawahNavHost.kt, Routes.kt (type-safe @Serializable routes)
        ├── onboarding/   OnboardingScreen.kt, OnboardingViewModel.kt, OnboardingUiState.kt
        ├── home/         HomeScreen.kt, HomeViewModel.kt, HomeUiState.kt
        ├── quran/
        │   ├── list/     SurahListScreen.kt, SurahListViewModel.kt, SurahListUiState.kt
        │   ├── reader/   QuranReaderScreen.kt, QuranReaderViewModel.kt,
        │   │             QuranReaderUiState.kt, component/ AyahItem.kt, ReaderToolbar.kt
        │   └── search/   SearchScreen.kt, SearchViewModel.kt, SearchUiState.kt
        ├── tracker/      TrackerScreen.kt, TrackerViewModel.kt, GoalSheet.kt
        ├── stats/        StatsScreen.kt, StatsViewModel.kt
        ├── bookmark/     BookmarkScreen.kt, BookmarkViewModel.kt, NoteEditorSheet.kt
        ├── reminder/     ReminderScreen.kt, ReminderViewModel.kt
        ├── ai/
        │   ├── tadabbur/ TadabburSheet.kt, TadabburViewModel.kt, TadabburUiState.kt
        │   └── relevant/ RelevantAyahScreen.kt, RelevantAyahViewModel.kt
        ├── paywall/      PaywallScreen.kt, PaywallViewModel.kt
        ├── settings/     SettingsScreen.kt, SettingsViewModel.kt, AboutScreen.kt (atribusi sumber!)
        └── integrity/    DataIntegrityErrorScreen.kt (layar jika verifikasi Quran gagal)

app/src/test/        → unit test (mirror struktur package)
app/src/androidTest/ → test Room, import Quran, integritas data, UI kritikal
tools/
└── quran-converter/ → script konversi Tanzil XML → JSON (+ hitung checksum)
    ├── convert_tanzil.py
    ├── README.md
    └── source/      (file mentah Tanzil, di-commit agar bisa diaudit)

functions/           → Firebase Cloud Functions (TypeScript)
├── src/
│   ├── index.ts              (export callable)
│   ├── tadabbur.ts
│   ├── relevantAyah.ts
│   ├── prompts/              (system prompt, versi terkontrol)
│   ├── guard/                (auth, appcheck, entitlement, rateLimit, outputFilter)
│   └── llm/                  (client LLM, schema output)
└── package.json
```

---

## 4. Alur Data

### 4.1 Alur standar (satu arah)

```
 User tap
    │
    ▼
 Screen ── onEvent(UiEvent) ──► ViewModel
                                   │ viewModelScope.launch
                                   ▼
                               UseCase  (operator fun invoke)
                                   │
                                   ▼
                          Repository (interface, domain)
                                   │
                                   ▼
                          RepositoryImpl (data)
                                   │
                  ┌────────────────┼─────────────────┐
                  ▼                ▼                 ▼
              Room DAO         DataStore          Remote
                  │                │                 │
                  └──── Entity/DTO ┴──── mapper ─────┘
                                   │
                                   ▼
                      AppResult<DomainModel> / Flow<DomainModel>
                                   │
    UiState (StateFlow) ◄── ViewModel memetakan ke UiState
        │
        ▼
    Screen recompose
```

### 4.2 Aturan alur

- Data **ke atas** sebagai `Flow<T>` (observasi, mis. bookmark, progress) atau `AppResult<T>` (aksi sekali jalan, mis. simpan, minta AI).
- Event **ke bawah** sebagai pemanggilan fungsi: Screen → ViewModel → UseCase.
- UseCase boleh ada **tanpa logika** (pass-through) hanya jika konsisten dengan fitur sekitarnya. Jika sebuah operasi murni baca satu repository, ViewModel boleh memanggil UseCase tipis; jangan melewati UseCase dan memanggil Repository langsung dari ViewModel.
- Satu UseCase = satu aksi bisnis, satu `operator fun invoke`.

### 4.3 Alur khusus: membaca ayat + mencatat bacaan

```
QuranReaderScreen (scroll berhenti di ayat N selama ≥ 2 detik)
  → ViewModel.onAyahViewed(key)
  → RecordReadingUseCase(key, now)
  → TrackerRepository.upsertProgress(...)      (Room UserDatabase)
  → TrackerRepository.observeTodayProgress()   (Flow) → HomeViewModel → HomeUiState
```

Pencatatan bacaan **tidak menghalangi UI**: dilakukan debounce di ViewModel, dieksekusi di `DispatcherProvider.io`.

### 4.4 Alur khusus: AI Tadabbur

```
TadabburSheet → TadabburViewModel.onRequest(ayahKey)
  → RequestTadabburUseCase
       1. cek Entitlement Pro (BillingRepository)     → gagal: AppError.ProRequired
       2. ambil teks ayat + terjemahan dari QuranRepository (lokal)
       3. AiRepository.requestTadabbur(key, terjemahan)
            → Cloud Function (auth + App Check + entitlement + rate limit)
            → LLM → JSON terstruktur
       4. ValidateAiResponseUseCase:
            - semua referensi ayat ada di database lokal
            - tidak ada pola fatwa/hukum (filter sisi klien sebagai lapis kedua)
            - panjang dalam batas
       5. kembalikan Tadabbur (domain)
  → UiState.Success; AiDisclaimerBanner SELALU tampil
```

---

## 5. Aturan Dependency Antar Layer

Matriks "baris boleh import kolom":

| Dari \ Ke            | core.common | core.designsystem | domain | data | presentation | android.* / Compose |
|----------------------|:-----------:|:-----------------:|:------:|:----:|:------------:|:-------------------:|
| `domain`             | ✅          | ❌                | ✅     | ❌   | ❌           | ❌ (pure Kotlin)    |
| `data`               | ✅          | ❌                | ✅     | ✅   | ❌           | ✅ (Context, Room…) |
| `presentation`       | ✅          | ✅                | ✅     | ❌   | ✅           | ✅                  |
| `di`                 | ✅          | ❌                | ✅     | ✅   | ❌*          | ✅                  |
| `core.designsystem`  | ✅          | ✅                | ❌     | ❌   | ❌           | ✅                  |

\* Hilt otomatis menyuntik ViewModel; `di` tidak mengimpor class presentation.

Aturan tambahan:

1. `presentation` **tidak boleh** mengimpor apa pun dari `data`. Nol pengecualian (termasuk Entity, DTO, DAO).
2. `domain` **tidak boleh** mengimpor `android.*`, `androidx.*`, Room, Firebase, Hilt (kecuali `javax.inject.Inject` untuk constructor UseCase — diizinkan).
3. Entity Room dan DTO **tidak boleh bocor** keluar dari `data`. Selalu lewat mapper ke domain model.
4. Feature package di `presentation` tidak saling mengimpor ViewModel/UiState. Komunikasi lewat navigation argument atau UseCase/Repository bersama.
5. Hanya `ArabicText` yang boleh merender teks Arab Quran (lihat CODING_RULES bagian 8).

**Penegakan:** tambahkan test Konsist (atau ArchUnit-style) di `app/src/test/.../ArchitectureTest.kt`:

```kotlin
class ArchitectureTest {
    @Test
    fun `domain tidak boleh bergantung pada android`() {
        Konsist.scopeFromProject()
            .files
            .filter { it.packagee?.name?.contains(".domain.") == true }
            .assertTrue { file ->
                file.imports.none { it.name.startsWith("android.") || it.name.startsWith("androidx.") }
            }
    }

    @Test
    fun `presentation tidak boleh import data`() {
        Konsist.scopeFromProject()
            .files
            .filter { it.packagee?.name?.contains(".presentation.") == true }
            .assertTrue { file -> file.imports.none { it.name.contains(".data.") } }
    }
}
```

---

## 6. Strategi Offline-First

### 6.1 Pembagian data

| Data                          | Lokasi                     | Sumber kebenaran     | Butuh internet? |
|-------------------------------|----------------------------|----------------------|:---------------:|
| Teks Quran (Arab)             | `assets/quran/*.json` → `QuranDatabase` | Tanzil.net (bundled) | Tidak |
| Terjemahan Indonesia          | `assets/quran/id.indonesian.json` → `QuranDatabase` | Sumber bersertifikat lisensi | Tidak |
| Metadata surah/juz            | `QuranDatabase`            | Tanzil metadata      | Tidak |
| Sesi bacaan, target, streak   | `UserDatabase` (Room)      | Perangkat            | Tidak |
| Bookmark & catatan            | `UserDatabase` (Room)      | Perangkat (+ sync Pro) | Tidak |
| Pengaturan & pengingat        | DataStore                  | Perangkat            | Tidak |
| Entitlement Pro               | Play Billing + cache DataStore | Google Play      | Cek awal saja; cache untuk offline |
| Tadabbur / Ayat Relevan       | Cloud Function             | Server               | Ya (Pro)        |
| Sync antar device             | Firestore                  | Firestore (pasca-MVP) | Ya (Pro)       |

### 6.2 Aturan

1. Seluruh FREE harus lolos "mode pesawat test": instal bersih, matikan jaringan, semua fitur FREE berfungsi.
2. Room adalah **single source of truth** untuk data user. Firestore (jika aktif) hanya replika; konflik diselesaikan dengan `updatedAt` terbaru (last-write-wins) untuk bookmark/catatan.
3. Entitlement Pro di-cache dengan masa berlaku (mis. 7 hari). Saat offline dan cache masih valid, fitur Pro non-jaringan (tema premium, audio yang sudah terunduh) tetap jalan. AI memang butuh jaringan; tampilkan pesan tenang, bukan error teknis.
4. Tidak ada layar FREE yang menampilkan spinner menunggu jaringan.
5. Login **tidak diwajibkan** untuk FREE. Firebase Auth hanya dipakai saat user ingin Pro/sync/AI (anonymous auth boleh dipakai agar entitlement terikat ke akun Play).

---

## 7. Strategi Error Handling

### 7.1 Tipe inti

```kotlin
// core/common/AppResult.kt
sealed interface AppResult<out T> {
    data class Success<out T>(val data: T) : AppResult<T>
    data class Failure(val error: AppError) : AppResult<Nothing>
}

inline fun <T, R> AppResult<T>.map(transform: (T) -> R): AppResult<R> = when (this) {
    is AppResult.Success -> AppResult.Success(transform(data))
    is AppResult.Failure -> this
}

inline fun <T, R> AppResult<T>.flatMap(transform: (T) -> AppResult<R>): AppResult<R> = when (this) {
    is AppResult.Success -> transform(data)
    is AppResult.Failure -> this
}

inline fun <T, R> AppResult<T>.fold(
    onSuccess: (T) -> R,
    onFailure: (AppError) -> R,
): R = when (this) {
    is AppResult.Success -> onSuccess(data)
    is AppResult.Failure -> onFailure(error)
}
```

```kotlin
// core/common/AppError.kt
sealed interface AppError {
    data object NotFound : AppError
    data object Network : AppError
    data object Timeout : AppError
    data object Unauthorized : AppError
    data object ProRequired : AppError
    data object RateLimited : AppError
    data class Storage(val cause: Throwable? = null) : AppError
    /** Teks Quran tidak lolos verifikasi. FATAL untuk fitur baca. */
    data class DataCorrupt(val detail: String) : AppError
    data class Billing(val responseCode: Int) : AppError
    data class Ai(val reason: AiFailure) : AppError
    data class Unknown(val cause: Throwable) : AppError
}

enum class AiFailure {
    InvalidResponse,      // JSON tidak sesuai skema
    UnknownAyahReference, // AI menyebut ayat yang tidak ada
    ContentRejected,      // lolos filter output → ditolak (pola fatwa/hukum)
    QuotaExceeded,
    Unavailable,
}
```

```kotlin
// core/common/RunCatchingApp.kt
import kotlinx.coroutines.CancellationException

inline fun <T> runCatchingApp(block: () -> T): AppResult<T> =
    try {
        AppResult.Success(block())
    } catch (e: CancellationException) {
        throw e // JANGAN telan cancellation
    } catch (e: Throwable) {
        AppResult.Failure(ErrorMapper.map(e))
    }
```

```kotlin
// core/common/ErrorMapper.kt
object ErrorMapper {
    fun map(t: Throwable): AppError = when (t) {
        is java.net.UnknownHostException,
        is java.net.ConnectException -> AppError.Network
        is java.net.SocketTimeoutException -> AppError.Timeout
        is android.database.sqlite.SQLiteException -> AppError.Storage(t)
        is java.io.IOException -> AppError.Storage(t)
        is com.google.firebase.functions.FirebaseFunctionsException -> when (t.code) {
            FirebaseFunctionsException.Code.UNAUTHENTICATED -> AppError.Unauthorized
            FirebaseFunctionsException.Code.PERMISSION_DENIED -> AppError.ProRequired
            FirebaseFunctionsException.Code.RESOURCE_EXHAUSTED -> AppError.RateLimited
            FirebaseFunctionsException.Code.DEADLINE_EXCEEDED -> AppError.Timeout
            else -> AppError.Unknown(t)
        }
        else -> AppError.Unknown(t)
    }
}
```

### 7.2 Aturan error per layer

| Layer          | Aturan |
|----------------|--------|
| DataSource     | Boleh throw. Dibungkus `runCatchingApp` di RepositoryImpl. |
| RepositoryImpl | Mengembalikan `AppResult<T>`; `Flow` memakai `.catch { emit(...) }` atau `Flow<AppResult<T>>` untuk aliran yang bisa gagal. Tidak ada exception keluar dari Repository. |
| UseCase        | Meneruskan `AppResult`; boleh menambah error domain (mis. `ProRequired`). |
| ViewModel      | Mengubah `AppError` → `UiState.Error(UiText)` / event. **Tidak ada** try/catch kecuali `runCatchingApp`. |
| UI             | Hanya menampilkan. Tidak tahu `Throwable`. |

### 7.3 Pemetaan AppError → pesan UI (nada tenang)

| AppError        | Pesan (strings.xml) | Aksi |
|-----------------|---------------------|------|
| Network         | "Sepertinya tidak ada koneksi. Bacaanmu tetap aman, coba lagi nanti ya." | Coba lagi |
| Timeout         | "Butuh waktu lebih lama dari biasanya. Coba lagi sebentar lagi." | Coba lagi |
| ProRequired     | "Fitur ini tersedia di Tilawah Pro." | Buka paywall |
| RateLimited     | "Renungan hari ini sudah banyak. Istirahat sejenak, lanjut besok ya." | — |
| DataCorrupt     | "Data Quran di perangkat ini tidak lolos pemeriksaan. Mohon instal ulang aplikasi dari Google Play." | Layar integritas (blokir baca) |
| Storage         | "Tidak bisa menyimpan. Periksa ruang penyimpanan perangkat." | — |
| Ai(*)           | "Renungan belum bisa disusun saat ini. Coba lagi nanti." | Coba lagi |
| Unknown         | "Terjadi kendala. Kami sudah mencatatnya." | Crashlytics `recordException` (non-fatal, tanpa data pribadi) |

⚠️ `DataCorrupt` adalah satu-satunya error yang **memblokir** layar baca. Lebih baik user tidak bisa membaca daripada membaca teks yang salah.

---

## 8. Strategi State

### 8.1 Satu `UiState` sealed per screen

```kotlin
// presentation/quran/reader/QuranReaderUiState.kt
sealed interface QuranReaderUiState {
    data object Loading : QuranReaderUiState

    data class Success(
        val surah: SurahHeaderUi,
        val ayahs: ImmutableList<AyahUi>,
        val showTranslation: Boolean,
        val arabicFontScale: Float,
        val bookmarkedKeys: ImmutableSet<AyahKey>,
        val scrollToIndex: Int?,
    ) : QuranReaderUiState

    data class Error(
        val message: UiText,
        val canRetry: Boolean,
        val isIntegrityFailure: Boolean = false,
    ) : QuranReaderUiState
}
```

### 8.2 One-off event lewat `Channel`

Snackbar, navigasi, haptic = event, bukan state.

```kotlin
sealed interface QuranReaderEvent {
    data class ShowSnackbar(val message: UiText) : QuranReaderEvent
    data class OpenPaywall(val source: PaywallSource) : QuranReaderEvent
    data class OpenTadabbur(val key: AyahKey) : QuranReaderEvent
}
```

```kotlin
private val _events = Channel<QuranReaderEvent>(Channel.BUFFERED)
val events: Flow<QuranReaderEvent> = _events.receiveAsFlow()
```

### 8.3 Aturan state

1. `StateFlow<UiState>` dengan `stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Loading)`.
2. UI mengumpulkan dengan `collectAsStateWithLifecycle()`.
3. State bersifat immutable; list memakai `kotlinx.collections.immutable`.
4. `UiState.Success` tidak menyimpan `Throwable`, `Context`, atau entity Room.
5. Input form (mis. catatan) boleh punya state lokal Compose (`rememberSaveable`) sampai disimpan; hasil akhir lewat ViewModel.

---

## 9. Data Quran (Bagian Kritikal)

### 9.1 Sumber & lisensi

- **Teks Arab:** Tanzil.net — unduh dari https://tanzil.net/download/ . Gunakan dua varian:
  - `quran-uthmani` → **untuk ditampilkan** (dengan tanda baca dan harakat lengkap).
  - `quran-simple-clean` → **hanya untuk pencarian** (tanpa harakat). Tidak pernah ditampilkan sebagai teks Quran.
- **Terjemahan Indonesia:** file terjemahan Indonesia dari Tanzil (turunan terjemahan Kemenag) atau langsung dari Kemenag/LPMQ. Lihat ⚠️ PERHATIAN di bagian 12 tentang lisensi.
- Lisensi Tanzil mengharuskan: teks **tidak boleh diubah**, atribusi ke Tanzil.net, dan menyertakan tautan balik. Wajib ditampilkan di `AboutScreen` dan disimpan di `assets/licenses/`.

### 9.2 Pipeline (dikerjakan sekali, hasilnya di-commit)

```
Tanzil XML (mentah, di-commit di tools/quran-converter/source/)
      │  tools/quran-converter/convert_tanzil.py
      ▼
assets/quran/quran-uthmani.json       [{ "s":1, "a":1, "t":"..." }, ...]
assets/quran/quran-simple-clean.json
assets/quran/id.indonesian.json
assets/quran/manifest.json            ← SHA-256 tiap file + contentHash + jumlah
```

Aturan script konverter:

1. **Tidak boleh** melakukan normalisasi Unicode (NFC/NFD), trim karakter dalam teks, atau mengganti karakter. Hanya membaca XML dan menulis ulang apa adanya (UTF-8, tanpa BOM).
2. Menangani atribut `bismillah` pada ayat pertama tiap surah (kecuali Al-Fatihah dan At-Taubah): bismillah disimpan **terpisah** (kolom/field `bismillah`), bukan digabung ke teks ayat 1.
3. Mencetak ringkasan: jumlah surah, jumlah ayat per surah, SHA-256 tiap file.
4. Berjalan deterministik: menjalankan dua kali menghasilkan byte yang identik.

Format `manifest.json`:

```json
{
  "schemaVersion": 1,
  "quranText": {
    "source": "Tanzil.net",
    "variant": "quran-uthmani",
    "sourceVersion": "ISI_DARI_HALAMAN_UNDUH_TANZIL_SAAT_DOWNLOAD",
    "downloadedOn": "ISI_TANGGAL_DOWNLOAD",
    "url": "https://tanzil.net/download/"
  },
  "translation": {
    "id": "id.indonesian",
    "source": "ISI_SUMBER_DAN_LISENSI_YANG_ANDA_VERIFIKASI",
    "attribution": "ISI_TEKS_ATRIBUSI"
  },
  "counts": { "surah": 114, "ayah": 6236 },
  "files": [
    { "name": "quran-uthmani.json",       "sha256": "ISI_HASIL_SCRIPT" },
    { "name": "quran-simple-clean.json",  "sha256": "ISI_HASIL_SCRIPT" },
    { "name": "id.indonesian.json",       "sha256": "ISI_HASIL_SCRIPT" }
  ],
  "contentHash": "ISI_HASIL_SCRIPT"
}
```

> Nilai `ISI_...` diisi dari output script dan halaman unduh Tanzil, bukan dikarang. Setelah terisi, nilai ini **dibekukan**: perubahan apa pun pada diff `manifest.json` harus di-review manual.

### 9.3 Memuat dari assets ke Room (first launch + saat versi data naik)

```
App start
  └─ SplashViewModel / StartupUseCase
       1. baca DataStore: quranImportedVersion
       2. jika == manifest.schemaVersion dan DB non-kosong → lanjut ke step 5
       3. QuranAssetReader: baca tiap file asset, hitung SHA-256,
          bandingkan dengan manifest.files[].sha256
             ├─ beda → AppError.DataCorrupt("checksum asset <nama>") → STOP
             └─ sama → lanjut
       4. QuranImporter: satu transaksi Room (hapus isi lama → insert 114 surah,
          6.236 ayat, terjemahan, FTS). Gagal di tengah = rollback otomatis.
          Sukses → tulis quranImportedVersion di DataStore
       5. QuranIntegrityVerifier.verify() (lihat 9.4)
             ├─ gagal → DataCorrupt → DataIntegrityErrorScreen
             └─ lolos → masuk Home
```

Import ±6.236 baris dalam satu transaksi pada perangkat menengah umumnya hitungan detik; tampilkan layar splash tenang ("Menyiapkan mushaf…") hanya pada peluncuran pertama.

### 9.4 Verifikasi checksum konten (di database, bukan hanya di file)

Memverifikasi file asset saja tidak cukup (DB bisa korup/rusak). Verifier menghitung hash dari isi DB dan membandingkan dengan `contentHash`.

```kotlin
// data/local/quran/QuranIntegrityVerifier.kt
class QuranIntegrityVerifier @Inject constructor(
    private val ayahDao: AyahDao,
    private val surahDao: SurahDao,
    private val manifestProvider: QuranManifestProvider,
    private val dispatchers: DispatcherProvider,
) {
    suspend fun verify(): AppResult<Unit> = withContext(dispatchers.io) {
        runCatchingApp {
            val manifest = manifestProvider.get()

            val surahCount = surahDao.count()
            val ayahCount = ayahDao.count()
            check(surahCount == manifest.counts.surah) { "jumlah surah $surahCount" }
            check(ayahCount == manifest.counts.ayah) { "jumlah ayat $ayahCount" }

            val digest = MessageDigest.getInstance("SHA-256")
            ayahDao.getAllOrderedForHash().forEach { row ->
                // Format kanonik: HARUS sama dengan yang dipakai convert_tanzil.py
                val line = "${row.surah}:${row.ayah}|${row.textUthmani}\n"
                digest.update(line.toByteArray(Charsets.UTF_8))
            }
            val actual = digest.digest().joinToString("") { "%02x".format(it) }
            check(actual == manifest.contentHash) { "contentHash tidak cocok" }
        }.let { result ->
            when (result) {
                is AppResult.Success -> result
                is AppResult.Failure -> AppResult.Failure(
                    AppError.DataCorrupt(result.error.toString())
                )
            }
        }
    }
}
```

Kapan verifikasi dijalankan:

| Momen | Jenis |
|-------|-------|
| Setelah import | Penuh (jumlah + contentHash) |
| Tiap cold start | Ringan: hanya jumlah surah/ayat + cek `quranImportedVersion` |
| Tiap update aplikasi (`versionCode` naik) | Penuh |
| CI (tiap PR) | Test `QuranDataIntegrityTest` (lihat bawah) |

### 9.5 Test integritas wajib (androidTest + unit untuk asset)

```kotlin
class QuranAssetIntegrityTest {
    @Test fun `jumlah surah 114 dan ayat 6236`() { /* baca JSON asset, assert */ }
    @Test fun `sha256 tiap file sama dengan manifest`() { /* ... */ }
    @Test fun `tidak ada ayat kosong`() { /* semua teks non-blank */ }
    @Test fun `urutan ayat berurutan tanpa lubang per surah`() { /* 1..n */ }
    @Test fun `jumlah ayat per surah sama dengan metadata Tanzil`() {
        // Bandingkan dengan tabel metadata resmi Tanzil (quran-data.js/XML metadata),
        // bukan angka dari ingatan. Contoh spot-check: Al-Fatihah 7, Al-Baqarah 286,
        // Ali Imran 200, Al-Ikhlas 4, An-Nas 6.
    }
    @Test fun `terjemahan punya entri untuk setiap ayat`() { /* 6236 */ }
    @Test fun `teks Arab tidak mengandung karakter di luar blok Arab dan spasi`() {
        // Allowlist rentang Unicode yang dipakai Tanzil (Arabic, Arabic Supplement,
        // Arabic Extended-A, Arabic Presentation Forms-A bila ada) + spasi.
        // Daftar rentang final ditetapkan setelah analisis file nyata di Minggu 2.
    }
}
```

### 9.6 Caching & performa

1. Daftar surah (114 baris) → di-cache di memori (`StateFlow` di `QuranRepositoryImpl`, di-load sekali).
2. Ayat per surah → query Room per surah; Compose memakai `LazyColumn` dengan `key = { ayah.key }`. Surah panjang (Al-Baqarah, 286 ayat) aman dengan `LazyColumn`.
3. Tidak ada cache teks Arab di luar Room/memori proses. **Tidak** ada salinan di SharedPreferences, file cache, atau Firestore.
4. Pencarian: FTS4 pada `quran-simple-clean` (Arab, tanpa harakat) dan terjemahan Indonesia. Query pengguna dinormalisasi (hapus harakat, samakan alif/ya/ta marbutah) **hanya untuk query**, bukan untuk data tampilan. Hasil pencarian tetap menampilkan teks uthmani asli.

### 9.7 Rendering Arab

- Font: **KFGQPC Uthmanic HAFS** (lisensi SIL OFL) di `res/font/uthmanic_hafs.ttf`. Alternatif: KFGQPC Uthmanic Hafs — **hanya** jika lisensinya sudah Anda verifikasi untuk distribusi di aplikasi.
- `ArabicText` composable memaksa `LayoutDirection.Rtl`, `lineHeight` longgar, **tanpa** `letterSpacing` (merusak penyambungan huruf Arab), tanpa `maxLines`/ellipsis di reader.
- Ini hal yang diverifikasi **visual** di Minggu 2 (lihat ROADMAP).

---

## 10. Arsitektur AI (Pro)

### 10.1 Prinsip desain keamanan

1. **Teks Arab tidak pernah dari AI.** Respons AI berisi `relatedAyah: [{surah, ayah}]`. Klien memvalidasi tiap referensi terhadap `QuranDatabase`, lalu merender teks Arab/terjemahan dari database lokal.
2. **Prompt sistem hanya di server** (Cloud Function), versi dikontrol di repo `functions/src/prompts/`. Tidak ada prompt sistem di APK.
3. **Output terstruktur** (JSON schema), bukan teks bebas, supaya bisa divalidasi.
4. **Dua lapis filter**: server (output filter) + klien (`ValidateAiResponseUseCase`).
5. **Tidak menyimpan input sensitif.** Curhat hati user ("kondisi hati") adalah data sensitif. Server tidak menulisnya ke log; tidak disimpan setelah respons dikembalikan (kecuali user menyimpan sendiri sebagai catatan lokal).

### 10.2 Skema respons

```json
{
  "reflection": "string, 60-150 kata, nada menemani, tanpa hukum",
  "questions": ["string", "string"],
  "relatedAyah": [{ "surah": 94, "ayah": 5 }],
  "gentleAction": "string, satu ajakan amal kecil dan konkret"
}
```

Untuk **Ayat Relevan**, skema berbeda: `suggestions: [{surah, ayah, whyRelevant}]` (maks 3), dan `asbabunNuzul` **hanya** boleh terisi jika server punya data sumber tepercaya; default `null`. Jika tidak ada sumber, UI menampilkan tanpa asbabun nuzul. Jangan pernah menebak.

### 10.3 Guard di Cloud Function (berurutan)

```
Request → [1] Firebase Auth valid
        → [2] App Check valid (Play Integrity)
        → [3] Entitlement Pro valid (diverifikasi server-side via Google Play Developer API,
              disimpan di Firestore `entitlements/{uid}`)
        → [4] Rate limit per uid (mis. 20 request/hari; angka final ditetapkan di Minggu 6)
        → [5] Validasi input (panjang, bahasa; tolak injeksi prompt sederhana)
        → [6] Panggil LLM dengan system prompt + schema
        → [7] Output filter (pola hukum/fatwa/penghakiman/klaim otoritas → tolak/regenerate sekali)
        → [8] Validasi referensi ayat (surah 1-114, ayat dalam rentang)
        → [9] Kembalikan JSON
```

Penanganan krisis: jika input user menunjukkan niat menyakiti diri, respons **tidak** berupa tadabbur; kembalikan pesan empatik singkat yang menganjurkan menghubungi orang tepercaya/tenaga profesional. ⚠️ Cantumkan nomor layanan krisis resmi yang berlaku di Indonesia setelah Anda verifikasi sendiri sebelum rilis.

### 10.4 Disclaimer permanen

`AiDisclaimerBanner` tampil **di setiap layar/sheet yang menampilkan output AI**, tidak bisa ditutup, tidak bisa di-scroll-out (sticky):

> "Renungan ini bantuan AI, bukan tafsir. Rujuk ulama untuk pemahaman."

Teks diambil dari `strings.xml` (`ai_disclaimer`), dan ada UI test yang memastikan banner ada di semua layar AI.

---

## 11. Keputusan yang Sudah Final (ADR Ringkas)

| # | Keputusan | Alasan | Konsekuensi |
|---|-----------|--------|-------------|
| ADR-1 | **Single module `:app`**, pemisahan layer lewat package + test arsitektur | Solo dev, 8 minggu; multi-module menambah overhead build & boilerplate | Jika tim bertambah, ekstrak `:domain`/`:data` nanti; aturan dependency sudah siap |
| ADR-2 | **Quran data: JSON asset → import ke Room saat first launch**, bukan prepackaged DB | Menghindari masalah identity hash Room pada DB prepackaged; asset JSON bisa diaudit dan di-checksum | Ada proses import sekali (detik); wajib verifikasi `contentHash` |
| ADR-3 | **Dua database Room terpisah**: `QuranDatabase` (konten) dan `UserDatabase` (data user) | Migrasi/reimport konten tidak boleh menyentuh data user | Dua set DAO/Module Hilt |
| ADR-4 | **AI mengembalikan referensi ayat, bukan teks Arab** | Mencegah halusinasi/typo pada teks suci | Perlu `ValidateAiResponseUseCase`; UI merender dari DB lokal |
| ADR-5 | **Entitlement Pro diverifikasi server-side**; klien hanya cache | Mencegah bypass; Cloud Function wajib cek sebelum memanggil LLM | Perlu Play Developer API + service account (secret, tidak di repo) |
| ADR-6 | **Fitur ibadah dasar tidak boleh di-lock Pro** (mushaf, tracker, target, streak, pengingat, bookmark, catatan, pencarian, statistik dasar) | Nilai produk dan etika | Pro hanya: AI, audio, PDF, sync, tema premium. Review PR: tolak gating fitur FREE |
| ADR-7 | **MVVM + UseCase + sealed `AppResult`/`UiState`**; tidak ada exception ke UI | Konsistensi & testabilitas | Boilerplate lebih banyak; dikompensasi template di PROMPTS.md |
| ADR-8 | **Login opsional**; Firebase Auth hanya untuk Pro/sync/AI | FREE harus berjalan offline tanpa akun | Anonymous auth + link ke akun Google saat upgrade |

---

## 12. ⚠️ PERHATIAN (Risiko Agama & Hukum)

1. **⚠️ Lisensi terjemahan.** Terjemahan Kemenag sering disebut "public domain", tetapi status hukum untuk **penggunaan komersial dalam aplikasi berbayar/freemium** tidak sejelas itu, dan versi distribusi pihak ketiga (termasuk berkas terjemahan di Tanzil) punya syarat sendiri. Sebelum rilis: baca syarat lisensi berkas yang benar-benar Anda pakai, simpan salinannya di `assets/licenses/`, dan bila ragu minta izin tertulis dari Kemenag/LPMQ. Jangan klaim "public domain" di aplikasi kecuali sudah terverifikasi.
2. **⚠️ Audio murattal.** Rekaman qari memiliki hak cipta (qari/label/penerbit). "Banyak beredar gratis" bukan lisensi. Dapatkan lisensi tertulis untuk distribusi di aplikasi dengan model berbayar. Ini juga alasan audio ditaruh pasca-MVP di ROADMAP.
3. **⚠️ Data sensitif.** Kondisi hati/keluh kesah user terkait keyakinan dan kondisi psikologis termasuk data pribadi sensitif menurut UU PDP No. 27/2022. Wajib: persetujuan eksplisit sebelum mengirim ke server, kebijakan privasi yang jelas, tidak ada logging input, dan Data Safety form Google Play yang jujur. Konsultasikan ke ahli hukum sebelum rilis komersial.
4. **⚠️ Output AI.** Risiko halusinasi (ayat salah, asbabun nuzul karangan, nada menghukumi). Mitigasi ada di bagian 10; tetap wajib uji manual dengan template "review konten agama" di PROMPTS.md sebelum rilis dan setiap kali prompt/model diganti.
5. **⚠️ Kebijakan Google Play.** Aplikasi keagamaan dan fitur AI generatif punya kebijakan khusus (konten AI harus punya mekanisme pelaporan konten bermasalah). Sediakan tombol "Laporkan renungan ini" yang mengirim laporan tanpa data pribadi.
6. **⚠️ Tanzil: teks tidak boleh diubah.** Setiap normalisasi/rapikan teks di pipeline melanggar lisensi dan berisiko merusak teks suci.

---

## 13. Asumsi

1. Package name final: `com.muslimlokal.tilawah` (tidak bisa diganti setelah rilis di Play Store; cek ketersediaan sebelum rilis).
2. Format asset JSON hasil konversi (`{s, a, t}`) adalah usulan; boleh diubah selama script konverter, `QuranAssetReader`, dan verifier memakai format kanonik hash yang sama.
3. Tanzil tidak saya asumsikan menerbitkan checksum resmi. Karena itu checksum "emas" dibuat dari file yang Anda unduh, lalu dibekukan di repo. Lakukan **verifikasi silang** sampel ayat dengan mushaf cetak/sumber kedua di Minggu 2.
4. Angka rate limit, durasi cache entitlement, dan batas panjang renungan adalah nilai awal; finalisasi saat implementasi.
5. Audio, laporan PDF, sync, dan tema premium diasumsikan **pasca-MVP** (lihat ROADMAP); arsitektur sudah menyiapkan tempatnya (`data/remote/firestore`, `data/billing`) tetapi tidak dibangun di 8 minggu.
6. Kotlin 2.x + Compose BOM 2025.x + Hilt + Room 2.6+ + Navigation Compose type-safe routes.
7. Library `kotlinx.collections.immutable` dan Konsist dipakai; keduanya opsional tetapi direkomendasikan.
