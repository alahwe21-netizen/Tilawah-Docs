# Tilawah

**Baca, pahami, dekat.**

Tilawah adalah Quran tracker + AI tadabbur untuk muslim Indonesia. Fokusnya sederhana: membantu kebiasaan membaca Al-Quran yang tenang, offline-first, tanpa membuat pengguna merasa bersalah.

> Status: **Minggu 1 — Fondasi proyek & tooling**. Fitur baca, data Quran, tracker, dan AI belum diimplementasikan (lihat roadmap).

## Dokumen acuan

| Dokumen | Isi |
|---------|-----|
| [ARCHITECTURE.md](ARCHITECTURE.md) | Struktur, layer, alur data, aturan dependency |
| [CODING_RULES.md](CODING_RULES.md) | Aturan kode, larangan, aturan konten agama |
| [ROADMAP.md](ROADMAP.md) | Rencana 8 minggu |
| [PROMPTS.md](PROMPTS.md) | Template prompt kerja |
| [docs/firebase-setup.md](docs/firebase-setup.md) | Setup Firebase, fingerprint debug, secret CI, dan APK debug |

Urutan prioritas jika terjadi konflik: **CODING_RULES.md > ARCHITECTURE.md > ROADMAP.md**.

Aturan keras untuk asisten kode diringkas di [CLAUDE.md](CLAUDE.md).

## Persyaratan

- JDK 21
- Android SDK Platform 37.2 + Build Tools 37.0.0 (`ANDROID_HOME` menunjuk ke SDK)
- Gradle dibungkus wrapper (tidak perlu instal Gradle manual)

## Cara build

```sh
./gradlew assembleDebug
```

Pasang APK debug ke perangkat/emulator:

```sh
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Verifikasi

Perintah yang sama dengan CI:

```sh
./gradlew assembleDebug test lint detekt ktlintCheck
```

- `test` — unit test, termasuk `RunCatchingAppTest` dan `ArchitectureTest` (Konsist).
- `lint` — Android Lint; `HardcodedText` diperlakukan sebagai error.
- `detekt` — analisis statis Kotlin.
- `ktlintCheck` — format & gaya kode.

## Struktur singkat

```
app/src/main/java/com/muslimlokal/tilawah/
├── TilawahApp.kt            # @HiltAndroidApp
├── MainActivity.kt          # @AndroidEntryPoint
├── core/
│   ├── common/              # AppResult, AppError, ErrorMapper, runCatchingApp, dispatcher, clock
│   ├── designsystem/        # tema light/dark/sepia, token warna, spacing, tipografi
│   └── ui/                  # UiText, Modifiers
├── presentation/
│   └── navigation/          # rute type-safe + NavHost
├── domain/                  # (placeholder Minggu 2-4)
├── data/                    # (placeholder Minggu 2-5)
└── di/                      # modul Hilt
```

Single module `:app`. Aturan dependency antar layer ditegakkan `ArchitectureTest`.

## Keamanan

File berikut **tidak boleh** di-commit dan sudah masuk `.gitignore`:

`google-services.json`, `*.jks`, `*.keystore`, `.env`, `local.properties`, `functions/.env*`, `serviceAccount*.json`.

Satu-satunya pengecualian adalah `app/debug.keystore`, yaitu kunci debug tetap untuk APK debug repository ini.


## Setup Firebase (manual — belum diotomasi)

Task 1.9 hanya menyiapkan dokumentasi. **Tidak ada** project Firebase yang dibuat otomatis dan **tidak ada** `google-services.json` di repo.

Langkah manual yang perlu dilakukan pemilik proyek:

1. Buat project di [Firebase Console](https://console.firebase.google.com/) (mis. `tilawah-app`), lalu tambahkan aplikasi Android dengan package `com.muslimlokal.tilawah`.
2. Aktifkan produk yang dibutuhkan roadmap:
   - **Authentication** — anonymous + Google Sign-In (dipakai untuk Pro/sync/AI, bukan fitur FREE).
   - **Cloud Firestore** — sinkronisasi Pro pasca-MVP; Security Rules ditulis di Minggu 5-6.
   - **Cloud Messaging (FCM)** — pengingat, jika diperlukan setelah WorkManager.
   - **Crashlytics** — non-fatal tanpa data pribadi.
   - **App Check** — provider Play Integrity untuk melindungi Cloud Functions.
3. Unduh `google-services.json` dan letakkan di `app/google-services.json`. File ini **tidak** di-commit (sudah ada di `.gitignore`).
4. Plugin `com.google.gms.google-services` dan `com.google.firebase.crashlytics` hanya diterapkan jika `app/google-services.json` tersedia; tanpa file itu build tetap dapat berjalan.
5. Untuk CI dan fingerprint debug, ikuti [docs/firebase-setup.md](docs/firebase-setup.md).
6. Verifikasi: `git status` tidak boleh menampilkan `google-services.json`, dan `git ls-files | grep -Ei "google-services|\.jks|\.keystore|\.env"` hanya boleh menampilkan `app/debug.keystore`.

## Data Quran & Manifest (Dibekukan)

Aset data Quran di `app/src/main/assets/quran/` dihasilkan secara deterministik oleh `tools/quran-converter/convert_tanzil.py` dari file XML mentah Tanzil di `tools/quran-converter/source/`.

- Nilai di `app/src/main/assets/quran/manifest.json` telah **dibekukan** setelah verifikasi jumlah (114 surah / 6.236 ayat), SHA-256 per file, dan `contentHash`.
- **Setiap perubahan atau diff pada `app/src/main/assets/quran/manifest.json` maupun file aset Quran wajib direview manual** dan disertai pembaruan hash serta `QuranAssetIntegrityTest` dalam PR yang sama.

