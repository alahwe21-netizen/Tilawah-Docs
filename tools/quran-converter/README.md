# Quran Converter (`tools/quran-converter`)

Script deterministik untuk mengonversi file XML mentah Tanzil di `source/` menjadi aset JSON di `app/src/main/assets/quran/` beserta `manifest.json` dan `contentHash`.

## Sumber Data di `source/`

- `quran-uthmani.xml`: Tanzil Quran Text (Uthmani, Version 1.1) — teks tampil utama.
- `quran-simple-clean.xml`: Tanzil Quran Text (Simple Clean, Version 1.1) — khusus indeks pencarian.
- `id.indonesian.xml`: Terjemahan Bahasa Indonesia (Indonesian Ministry of Religious Affairs via Tanzil.net, Last Update: June 4, 2010).

## Cara Menjalankan

```sh
python3 tools/quran-converter/convert_tanzil.py
```

Script tidak melakukan normalisasi Unicode maupun trim karakter, memisahkan atribut `bismillah` ke field `b` pada ayat pertama (surah 2..114 kecuali 9), memvalidasi 114 surah / 6.236 ayat terhadap jumlah ayat resmi Tanzil, dan menghasilkan output byte-identik setiap kali dijalankan.
