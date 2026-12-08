package com.muslimlokal.tilawah.domain.model.quran

data class QuranDebugStatus(
    val surahCount: Int,
    val ayahCount: Int,
    val expectedSurahCount: Int,
    val expectedAyahCount: Int,
    val schemaVersion: Int,
    val isIntegrityPassed: Boolean,
)
