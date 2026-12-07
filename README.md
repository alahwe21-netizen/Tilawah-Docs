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

Urutan prioritas jika terjadi konflik: **CODING_RULES.md > ARCHITECTURE.md > ROADMAP.md**.

Aturan keras untuk asisten kode diringkas di [CLAUDE.md](CLAUDE.md).

## Persyaratan

- JDK 21
- Android SDK Platform 37.0 + Build Tools 37.0.0 (`ANDROID_HOME` menunjuk ke SDK)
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
4. Saat dependensi Firebase mulai dipakai (Minggu 5), tambahkan plugin `com.google.gms.google-services` di `app/build.gradle.kts`. Jangan tambahkan plugin sebelum file JSON tersedia, karena build akan gagal.
5. Verifikasi: `git status` tidak boleh menampilkan `google-services.json`, dan `git ls-files | grep -Ei "google-services|\.jks|\.keystore|\.env"` harus kosong.
