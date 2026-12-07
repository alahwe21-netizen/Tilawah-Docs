# Setup Firebase Tilawah

Dokumen ini menjelaskan konfigurasi Firebase untuk aplikasi Android Tilawah. `google-services.json` dan secret terkait tidak disimpan di repository.

## Fingerprint debug

Keystore debug repository berada di `app/debug.keystore` dengan konfigurasi:

- Alias: `androiddebugkey`
- Store/key password: `android`
- Tipe kunci: RSA 2048
- Validitas: 10.000 hari
- Subject: `CN=Android Debug`

Hasil `./gradlew signingReport` untuk varian `debug`:

```text
SHA1: 89:3A:92:9E:65:40:DC:15:6F:91:73:BB:D6:A9:65:46:BA:C3:DD:40
SHA-256: B4:B6:46:A5:80:46:91:86:9F:EA:20:35:82:C4:35:1B:F0:37:3D:5A:FE:81:12:4B:29:B2:47:2C:2A:AF:9E:41
```

Tambahkan kedua fingerprint tersebut pada Firebase Console:

1. Buka **Project settings**.
2. Pilih aplikasi Android dengan package `com.muslimlokal.tilawah`.
3. Tambahkan fingerprint SHA-1 di bagian **SHA certificate fingerprints**.
4. Tambahkan fingerprint SHA-256 pada bagian yang sama.
5. Simpan perubahan.

Fingerprint di atas hanya untuk debug build repository ini. Untuk release, gunakan fingerprint dari release keystore yang dikelola secara terpisah; release keystore tidak boleh dimasukkan ke repository.

## Mengaktifkan produk Firebase

Pada Firebase Console, aktifkan produk yang diperlukan oleh aplikasi:

- Authentication
- Cloud Firestore
- Cloud Functions
- Crashlytics
- App Check

Untuk App Check Android, daftarkan aplikasi dengan provider **Play Integrity**. Ikuti langkah registrasi dan pengaitan project Google Cloud yang ditampilkan Firebase Console. Build debug lokal tanpa konfigurasi Firebase tetap dapat dibuat, tetapi validasi App Check produksi perlu dilakukan setelah aplikasi terdaftar dan konfigurasi Firebase tersedia.

## Mengunduh konfigurasi Firebase

1. Pada Firebase Console, buka **Project settings**.
2. Di kartu aplikasi Android, pastikan package name adalah `com.muslimlokal.tilawah`.
3. Unduh ulang `google-services.json` setelah fingerprint dan produk Firebase dikonfigurasi.
4. Jangan commit file tersebut ke Git.
5. Untuk build lokal yang memakai plugin Google Services, simpan sementara sebagai `app/google-services.json`. File ini sudah dikecualikan oleh `.gitignore`.

Plugin `com.google.gms.google-services` dan `com.google.firebase.crashlytics` hanya diterapkan bila `app/google-services.json` ada. Karena itu, `assembleDebug`, test, lint, Detekt, dan Ktlint tetap dapat dijalankan tanpa file konfigurasi tersebut.

## Menambahkan secret GitHub Actions

Simpan isi mentah file `google-services.json` sebagai repository secret bernama `GOOGLE_SERVICES_JSON`:

1. Buka repository GitHub.
2. Pilih **Settings → Secrets and variables → Actions**.
3. Pilih **New repository secret**.
4. Isi nama dengan `GOOGLE_SERVICES_JSON`.
5. Tempel seluruh isi `google-services.json` sebagai nilai secret.
6. Simpan.

Workflow CI menulis secret hanya bila nilainya tidak kosong:

```sh
printf '%s' "$GOOGLE_SERVICES_JSON" > app/google-services.json
```

Isi secret tidak dicetak ke log. Jika secret belum dibuat, workflow menampilkan pesan bahwa konfigurasi dilewati dan melanjutkan build tanpa Firebase configuration.

## Mengunduh APK debug dari GitHub Actions

1. Buka tab **Actions** pada repository.
2. Pilih workflow **CI**.
3. Buka run yang statusnya berhasil.
4. Pada bagian **Artifacts**, unduh `tilawah-debug-apk`.
5. Extract ZIP artifact untuk mendapatkan `app-debug.apk`.

Artifact APK dipertahankan selama 14 hari. APK tersebut adalah debug build dan ditandatangani dengan `app/debug.keystore` pada repository ini.

## Memasang APK di HP Android

1. Unduh dan extract artifact `tilawah-debug-apk` di HP atau komputer.
2. Jika memakai komputer, kirim `app-debug.apk` ke HP.
3. Buka file APK pada HP.
4. Jika Android meminta izin, izinkan aplikasi sumber tersebut memasang aplikasi tidak dikenal.
5. Lanjutkan instalasi.
6. Jika versi lama sudah terpasang dengan signature berbeda, hapus versi lama terlebih dahulu lalu instal APK debug ini.

APK debug tidak dimaksudkan untuk distribusi Play Store. Jangan gunakan release keystore untuk verifikasi debug ini.
