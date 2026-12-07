package com.muslimlokal.tilawah.data.local.quran.asset

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.security.MessageDigest

class QuranAssetIntegrityTest {
    private val json = Json { ignoreUnknownKeys = false }

    private val quranAssetsDir: File by lazy {
        val fromApp = File("src/main/assets/quran")
        if (fromApp.isDirectory) fromApp else File("app/src/main/assets/quran")
    }

    private val manifest: QuranManifest by lazy {
        val file = File(quranAssetsDir, "manifest.json")
        require(file.isFile) { "manifest.json tidak ditemukan di ${file.absolutePath}" }
        json.decodeFromString(QuranManifest.serializer(), file.readText(Charsets.UTF_8))
    }

    @Test
    fun `jumlah surah 114 dan ayat 6236`() {
        val surahs = decodeSurahs()
        val uthmani = decodeAyahs("quran-uthmani.json")
        val simpleClean = decodeAyahs("quran-simple-clean.json")
        val translation = decodeAyahs("id.indonesian.json")

        assertEquals(114, manifest.counts.surah)
        assertEquals(6236, manifest.counts.ayah)
        assertEquals(114, surahs.size)
        assertEquals(6236, uthmani.size)
        assertEquals(6236, simpleClean.size)
        assertEquals(6236, translation.size)
    }

    @Test
    fun `sha256 tiap file sama dengan manifest`() {
        manifest.files.forEach { entry ->
            val assetFile = File(quranAssetsDir, entry.name)
            assertTrue("Asset ${entry.name} tidak ada", assetFile.isFile)
            val actualHash = sha256Hex(assetFile.readBytes())
            assertEquals("SHA-256 tidak cocok untuk ${entry.name}", entry.sha256, actualHash)
        }
    }

    @Test
    fun `contentHash kanonik cocok dengan manifest`() {
        val uthmani = decodeAyahs("quran-uthmani.json")
        val digest = MessageDigest.getInstance("SHA-256")
        uthmani.forEach { row ->
            val line = "${row.s}:${row.a}|${row.t}\n"
            digest.update(line.toByteArray(Charsets.UTF_8))
        }
        val actual = digest.digest().joinToString("") { "%02x".format(it) }
        assertEquals(manifest.contentHash, actual)
    }

    @Test
    fun `tidak ada ayat kosong`() {
        listOf("quran-uthmani.json", "quran-simple-clean.json", "id.indonesian.json").forEach { name ->
            val rows = decodeAyahs(name)
            rows.forEach { row ->
                assertTrue("$name ${row.s}:${row.a} kosong", row.t.isNotBlank())
            }
        }
    }

    @Test
    fun `urutan ayat berurutan tanpa lubang per surah`() {
        val uthmani = decodeAyahs("quran-uthmani.json")
        val grouped = uthmani.groupBy { it.s }
        assertEquals((1..114).toSet(), grouped.keys)

        for (surah in 1..114) {
            val ayahs = requireNotNull(grouped[surah]) { "Surah $surah tidak ada" }
            assertEquals((1..ayahs.size).toList(), ayahs.map { it.a })
        }
    }

    @Test
    fun `jumlah ayat per surah sama dengan metadata Tanzil`() {
        val surahs = decodeSurahs()
        assertEquals(OFFICIAL_SURAH_AYAH_COUNTS, surahs.map { it.ayahCount })

        val uthmaniCounts =
            decodeAyahs("quran-uthmani.json")
                .groupBy { it.s }
                .toSortedMap()
                .values
                .map { it.size }
        assertEquals(OFFICIAL_SURAH_AYAH_COUNTS, uthmaniCounts)
    }

    @Test
    fun `terjemahan punya entri untuk setiap ayat`() {
        val uthmaniKeys = decodeAyahs("quran-uthmani.json").map { it.s to it.a }
        val translationKeys = decodeAyahs("id.indonesian.json").map { it.s to it.a }
        assertEquals(uthmaniKeys, translationKeys)
    }

    @Test
    fun `bismillah terpisah dan hanya di ayat 1 surah 2 sampai 114 kecuali surah 9`() {
        val uthmani = decodeAyahs("quran-uthmani.json")
        uthmani.forEach { row ->
            val shouldHaveBismillah = row.a == 1 && row.s != 1 && row.s != 9
            if (shouldHaveBismillah) {
                assertTrue("Surah ${row.s}:1 wajib punya bismillah terpisah", !row.b.isNullOrBlank())
            } else {
                assertNull("Surah ${row.s}:${row.a} tidak boleh punya bismillah terpisah", row.b)
            }
        }
    }

    @Test
    fun `teks Arab tidak mengandung karakter di luar blok Arab dan spasi`() {
        listOf("quran-uthmani.json", "quran-simple-clean.json").forEach { name ->
            decodeAyahs(name).forEach { row ->
                assertOnlyArabicAndSpace("$name ${row.s}:${row.a}", row.t)
                row.b?.let { bismillah ->
                    assertOnlyArabicAndSpace("$name ${row.s}:${row.a} bismillah", bismillah)
                }
            }
        }
    }

    private fun decodeAyahs(filename: String): List<QuranAyahAsset> {
        val file = File(quranAssetsDir, filename)
        require(file.isFile) { "$filename tidak ditemukan" }
        return json.decodeFromString(file.readText(Charsets.UTF_8))
    }

    private fun decodeSurahs(): List<SurahAsset> {
        val file = File(quranAssetsDir, "surahs.json")
        require(file.isFile) { "surahs.json tidak ditemukan" }
        return json.decodeFromString(file.readText(Charsets.UTF_8))
    }

    private fun sha256Hex(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    private fun assertOnlyArabicAndSpace(
        label: String,
        text: String,
    ) {
        text.forEach { ch ->
            val code = ch.code
            val allowed = code == 0x0020 || code in 0x0600..0x06FF
            assertTrue("$label mengandung karakter non-Arab U+${code.toString(16)}", allowed)
        }
    }

    private companion object {
        private const val OFFICIAL_COUNTS_CSV =
            "7,286,200,176,120,165,206,75,129,109," +
                "123,111,43,52,99,128,111,110,98,135," +
                "112,78,118,64,77,227,93,88,69,60," +
                "34,30,73,54,45,83,182,88,75,85," +
                "54,53,89,59,37,35,38,29,18,45," +
                "60,49,62,55,78,96,29,22,24,13," +
                "14,11,11,18,12,12,30,52,52,44," +
                "28,28,20,56,40,31,50,40,46,42," +
                "29,19,36,25,22,17,19,26,30,20," +
                "15,21,11,8,8,19,5,8,8,11," +
                "11,8,3,9,5,4,7,3,6,3," +
                "5,4,5,6"

        val OFFICIAL_SURAH_AYAH_COUNTS = OFFICIAL_COUNTS_CSV.split(",").map(String::toInt)
    }
}
