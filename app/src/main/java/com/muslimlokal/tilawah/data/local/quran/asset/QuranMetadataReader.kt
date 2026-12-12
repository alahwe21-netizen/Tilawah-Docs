package com.muslimlokal.tilawah.data.local.quran.asset

import android.util.Xml
import org.xmlpull.v1.XmlPullParser
import java.io.InputStream

class QuranMetadataReader {
    fun read(input: InputStream): QuranMetadata {
        val parser = Xml.newPullParser().apply {
            setInput(input, Charsets.UTF_8.name())
        }
        val surahStarts = mutableMapOf<Int, Int>()
        val juzStarts = mutableListOf<QuranBoundary>()
        val pageStarts = mutableListOf<QuranBoundary>()
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG) {
                when (parser.name) {
                    "sura" -> {
                        val index = parser.intAttribute("index")
                        val start = parser.intAttribute("start")
                        surahStarts[index] = start
                    }
                    "juz" -> juzStarts += parser.boundary("index")
                    "page" -> pageStarts += parser.boundary("index")
                }
            }
            event = parser.next()
        }
        check(surahStarts.size == 114) { "metadata Tanzil: surah tidak lengkap" }
        check(juzStarts.map { it.value }.sorted() == (1..30).toList()) {
            "metadata Tanzil: harus ada 30 batas juz"
        }
        check(pageStarts.size == 604) { "metadata Tanzil: harus ada 604 batas halaman" }
        return QuranMetadata(
            surahStarts = surahStarts,
            juzStarts = juzStarts.sortedBy { it.value },
            pageStarts = pageStarts.sortedBy { it.value },
        )
    }

    private fun XmlPullParser.boundary(valueAttribute: String): QuranBoundary =
        QuranBoundary(
            value = intAttribute(valueAttribute),
            surah = intAttribute("sura"),
            ayah = intAttribute("aya"),
        )

    private fun XmlPullParser.intAttribute(name: String): Int =
        getAttributeValue(null, name)?.toIntOrNull()
            ?: error("metadata Tanzil: atribut $name tidak valid pada <$this>")
}

data class QuranMetadata(
    val surahStarts: Map<Int, Int>,
    val juzStarts: List<QuranBoundary>,
    val pageStarts: List<QuranBoundary>,
) {
    fun location(surah: Int, ayah: Int): QuranAyahLocation {
        val ordinal = (surahStarts[surah] ?: error("surah $surah tidak ada")) + ayah - 1
        val juz = juzStarts.lastOrNull { ordinal >= it.ordinal(surahStarts) }?.value
            ?: error("juz tidak ditemukan untuk $surah:$ayah")
        val page = pageStarts.lastOrNull { ordinal >= it.ordinal(surahStarts) }?.value
            ?: error("halaman tidak ditemukan untuk $surah:$ayah")
        return QuranAyahLocation(juz = juz, halaman = page)
    }
}

data class QuranBoundary(
    val value: Int,
    val surah: Int,
    val ayah: Int,
) {
    fun ordinal(surahStarts: Map<Int, Int>): Int =
        (surahStarts[surah] ?: error("surah $surah tidak ada")) + ayah - 1
}

data class QuranAyahLocation(
    val juz: Int,
    val halaman: Int,
)
