package com.muslimlokal.tilawah.data.local.quran.asset

import kotlinx.serialization.Serializable

@Serializable
data class QuranManifest(
    val schemaVersion: Int,
    val quranText: QuranTextSource,
    val translation: TranslationSource,
    val pageIndex: QuranPageIndexSource,
    val counts: QuranCounts,
    val files: List<QuranAssetFile>,
    val contentHash: String,
)

@Serializable
data class QuranTextSource(
    val source: String,
    val variant: String,
    val sourceVersion: String,
    val downloadedOn: String,
    val url: String,
)

@Serializable
data class TranslationSource(
    val id: String,
    val source: String,
    val attribution: String,
)

@Serializable
data class QuranPageIndexSource(
    val source: String,
    val sourceVersion: String,
    val copyright: String,
    val license: String,
    val url: String,
    val attribution: String,
    val fileName: String,
    val pageCount: Int,
    val manualContent: String,
)

@Serializable
data class QuranCounts(
    val surah: Int,
    val ayah: Int,
)

@Serializable
data class QuranAssetFile(
    val name: String,
    val sha256: String,
)

@Serializable
data class QuranAyahAsset(
    val s: Int,
    val a: Int,
    val t: String,
    val b: String? = null,
)

@Serializable
data class SurahAsset(
    val id: Int,
    val nameArabic: String,
    val ayahCount: Int,
)
