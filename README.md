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
- Android SDK Platform 36 + Build Tools 36.0.0 (`ANDROID_HOME` menunjuk ke SDK)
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

