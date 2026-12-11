package com.muslimlokal.tilawah.domain.model.quran

interface PageIndex {
    val pageCount: Int

    val verseCount: Int

    fun getPageOf(
        sura: Int,
        aya: Int,
    ): Int?

    fun getRangeOfPage(page: Int): QuranPageRange?
}

data class QuranVerseReference(
    val sura: Int,
    val aya: Int,
)

data class QuranPageRange(
    val page: Int,
    val start: QuranVerseReference,
    val end: QuranVerseReference,
)
