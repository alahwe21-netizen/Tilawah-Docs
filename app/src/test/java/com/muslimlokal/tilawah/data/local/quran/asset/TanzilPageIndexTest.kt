package com.muslimlokal.tilawah.data.local.quran.asset

import com.muslimlokal.tilawah.domain.model.quran.QuranVerseReference
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class TanzilPageIndexTest {
    private val quranAssetsDir: File by lazy {
        val fromApp = File("src/main/assets/quran")
        if (fromApp.isDirectory) fromApp else File("app/src/main/assets/quran")
    }

    private val pageIndex: TanzilPageIndex by lazy {
        File(quranAssetsDir, "quran-data.xml").inputStream().use { input ->
            TanzilPageIndex.fromXml(input, expectedPageCount = 604, expectedVerseCount = 6236)
        }
    }

    private val quranVerses: List<QuranAyahAsset> by lazy {
        Json
            .decodeFromString<List<QuranAyahAsset>>(
                File(quranAssetsDir, "quran-uthmani.json").readText(Charsets.UTF_8),
            ).sortedWith(compareBy(QuranAyahAsset::s, QuranAyahAsset::a))
    }

    @Test
    fun `metadata Tanzil berisi tepat 604 halaman dengan nomor dan batas awal naik ketat`() {
        assertEquals(604, pageIndex.pageCount)
        assertEquals(6236, pageIndex.verseCount)
        val starts =
            (1..pageIndex.pageCount).map { page ->
                requireNotNull(pageIndex.getRangeOfPage(page)).also { assertEquals(page, it.page) }.start
            }
        assertEquals(QuranVerseReference(sura = 1, aya = 1), starts.first())
        for ((previous, current) in starts.zipWithNext()) {
            assertTrue(
                "Page starts are not strictly increasing: $previous then $current",
                current.sura > previous.sura || (current.sura == previous.sura && current.aya > previous.aya),
            )
        }
    }

    @Test
    fun `setiap satu dari 6236 ayat masuk tepat satu halaman`() {
        assertEquals(6236, quranVerses.size)
        val ordinalByVerse =
            quranVerses.withIndex().associate { (ordinal, verse) ->
                QuranVerseReference(sura = verse.s, aya = verse.a) to ordinal
            }
        val coverage = IntArray(quranVerses.size)
        for (page in 1..pageIndex.pageCount) {
            val range = requireNotNull(pageIndex.getRangeOfPage(page))
            val start = requireNotNull(ordinalByVerse[range.start])
            val end = requireNotNull(ordinalByVerse[range.end])
            assertTrue("Invalid range for page $page", start <= end)
            for (ordinal in start..end) {
                coverage[ordinal] += 1
                val verse = quranVerses[ordinal]
                assertEquals(page, pageIndex.getPageOf(verse.s, verse.a))
            }
        }
        assertTrue("Ayah coverage contains a gap or overlap", coverage.all { it == 1 })
        assertEquals(6236, coverage.sum())
    }

    @Test
    fun `batas halaman Madinah yang diminta sesuai metadata Tanzil`() {
        assertEquals(
            QuranVerseReference(sura = 1, aya = 1),
            requireNotNull(pageIndex.getRangeOfPage(1)).start,
        )
        assertEquals(
            QuranVerseReference(sura = 2, aya = 1),
            requireNotNull(pageIndex.getRangeOfPage(2)).start,
        )
        assertEquals(
            QuranVerseReference(sura = 2, aya = 164),
            requireNotNull(pageIndex.getRangeOfPage(25)).start,
        )
        assertEquals(
            QuranVerseReference(sura = 2, aya = 169),
            requireNotNull(pageIndex.getRangeOfPage(25)).end,
        )
        assertEquals(
            QuranVerseReference(sura = 2, aya = 170),
            requireNotNull(pageIndex.getRangeOfPage(26)).start,
        )
        assertEquals(25, pageIndex.getPageOf(sura = 2, aya = 169))
        assertEquals(26, pageIndex.getPageOf(sura = 2, aya = 170))
        assertNull(pageIndex.getPageOf(sura = 0, aya = 1))
        assertNull(pageIndex.getRangeOfPage(605))
        assertNotNull(pageIndex.getRangeOfPage(604))
    }
}
