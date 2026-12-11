package com.muslimlokal.tilawah.data.local.quran

import com.muslimlokal.tilawah.core.common.AppError
import com.muslimlokal.tilawah.core.common.AppResult
import com.muslimlokal.tilawah.core.common.DispatcherProvider
import com.muslimlokal.tilawah.data.local.quran.asset.QuranCounts
import com.muslimlokal.tilawah.data.local.quran.asset.QuranManifest
import com.muslimlokal.tilawah.data.local.quran.asset.QuranManifestProvider
import com.muslimlokal.tilawah.data.local.quran.asset.QuranPageIndexSource
import com.muslimlokal.tilawah.data.local.quran.asset.QuranTextSource
import com.muslimlokal.tilawah.data.local.quran.asset.TranslationSource
import com.muslimlokal.tilawah.data.local.quran.dao.AyahDao
import com.muslimlokal.tilawah.data.local.quran.dao.SurahDao
import com.muslimlokal.tilawah.data.local.quran.entity.AyahEntity
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuranIntegrityVerifierTest {
    @Test
    fun `format hash kanonik stabil untuk baris berurutan`() {
        val rows =
            listOf(
                AyahEntity(1, 1, "[teks ayat]", "[teks pencarian]"),
                AyahEntity(1, 2, "[teks ayat berikutnya]", "[teks pencarian berikutnya]"),
            )

        val actual = QuranCanonicalHash.of(rows)

        assertEquals("8b666610efb05a802297bb18534e348ce5aaff408844bb83a7521e573715651d", actual)
    }

    @Test
    fun `perubahan teks mengubah content hash`() {
        val original = listOf(AyahEntity(1, 1, "[teks ayat]", "[teks pencarian]"))
        val changed = listOf(AyahEntity(1, 1, "[teks ayat berubah]", "[teks pencarian]"))

        assertNotEquals(QuranCanonicalHash.of(original), QuranCanonicalHash.of(changed))
    }

    @Test
    fun `urutan baris memengaruhi hash kanonik`() {
        val first = AyahEntity(1, 1, "[teks ayat pertama]", "[teks pencarian]")
        val second = AyahEntity(1, 2, "[teks ayat kedua]", "[teks pencarian]")

        assertNotEquals(QuranCanonicalHash.of(listOf(first, second)), QuranCanonicalHash.of(listOf(second, first)))
    }

    @Test
    fun `verify mengembalikan Success saat jumlah dan contentHash cocok`() =
        runTest {
            val rows = listOf(AyahEntity(1, 1, "[teks ayat]", "[teks pencarian]"))
            val verifier =
                createVerifier(
                    rows = rows,
                    surahCount = 1,
                    ayahCount = 1,
                    expectedHash = QuranCanonicalHash.of(rows),
                    dispatcher = StandardTestDispatcher(testScheduler),
                )

            val result = verifier.verify()

            assertEquals(AppResult.Success(Unit), result)
        }

    @Test
    fun `verify mengembalikan DataCorrupt saat jumlah ayat tidak cocok`() =
        runTest {
            val rows = listOf(AyahEntity(1, 1, "[teks ayat]", "[teks pencarian]"))
            val verifier =
                createVerifier(
                    rows = rows,
                    surahCount = 1,
                    ayahCount = 2,
                    expectedHash = QuranCanonicalHash.of(rows),
                    dispatcher = StandardTestDispatcher(testScheduler),
                )

            val result = verifier.verify()

            assertTrue(result is AppResult.Failure)
            assertTrue((result as AppResult.Failure).error is AppError.DataCorrupt)
        }

    @Test
    fun `verify mengembalikan DataCorrupt saat contentHash tidak cocok`() =
        runTest {
            val rows = listOf(AyahEntity(1, 1, "[teks ayat]", "[teks pencarian]"))
            val verifier =
                createVerifier(
                    rows = rows,
                    surahCount = 1,
                    ayahCount = 1,
                    expectedHash = "0000",
                    dispatcher = StandardTestDispatcher(testScheduler),
                )

            val result = verifier.verify()

            assertTrue(result is AppResult.Failure)
            assertTrue((result as AppResult.Failure).error is AppError.DataCorrupt)
        }

    private fun createVerifier(
        rows: List<AyahEntity>,
        surahCount: Int,
        ayahCount: Int,
        expectedHash: String,
        dispatcher: CoroutineDispatcher,
    ): QuranIntegrityVerifier {
        val ayahDao = mockk<AyahDao>()
        val surahDao = mockk<SurahDao>()
        val manifestProvider = mockk<QuranManifestProvider>()
        val dispatchers =
            object : DispatcherProvider {
                override val io: CoroutineDispatcher = dispatcher
                override val default: CoroutineDispatcher = dispatcher
                override val main: CoroutineDispatcher = dispatcher
            }
        coEvery { surahDao.count() } returns surahCount
        coEvery { ayahDao.count() } returns ayahCount
        coEvery { ayahDao.getAllOrderedForHash() } returns rows
        every { manifestProvider.get() } returns
            QuranManifest(
                schemaVersion = 1,
                quranText = QuranTextSource("Tanzil.net", "quran-uthmani", "1.1", "2026-12-07", "https://tanzil.net/download/"),
                translation = TranslationSource("id.indonesian", "Tanzil", "Tanzil"),
                pageIndex =
                    QuranPageIndexSource(
                        source = "Tanzil.net",
                        sourceVersion = "1.0",
                        copyright = "(C) 2008-2009 Tanzil.info",
                        license = "cc-by",
                        url = "https://tanzil.net/res/text/metadata/quran-data.xml",
                        attribution = "Tanzil",
                        fileName = "quran-data.xml",
                        pageCount = 604,
                        manualContent = "TODO",
                    ),
                counts = QuranCounts(surah = 1, ayah = 1),
                files = emptyList(),
                contentHash = expectedHash,
            )
        return QuranIntegrityVerifier(ayahDao, surahDao, manifestProvider, dispatchers)
    }
}
