package com.muslimlokal.tilawah.data.local.quran.asset

import com.muslimlokal.tilawah.domain.model.quran.PageIndex
import com.muslimlokal.tilawah.domain.model.quran.QuranPageRange
import com.muslimlokal.tilawah.domain.model.quran.QuranVerseReference
import org.w3c.dom.Element
import java.io.InputStream
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory

class TanzilPageIndex private constructor(
    private val verses: List<QuranVerseReference>,
    private val pageStartOrdinals: List<Int>,
) : PageIndex {
    private val ordinalByVerse = verses.withIndex().associate { (ordinal, verse) -> verse to ordinal }

    override val pageCount: Int
        get() = pageStartOrdinals.size

    override val verseCount: Int
        get() = verses.size

    override fun getPageOf(
        sura: Int,
        aya: Int,
    ): Int? {
        val ordinal = ordinalByVerse[QuranVerseReference(sura, aya)] ?: return null
        var low = 0
        var high = pageStartOrdinals.lastIndex
        var found = -1
        while (low <= high) {
            val middle = (low + high) ushr 1
            if (pageStartOrdinals[middle] <= ordinal) {
                found = middle
                low = middle + 1
            } else {
                high = middle - 1
            }
        }
        return (found + 1).takeIf { found >= 0 }
    }

    override fun getRangeOfPage(page: Int): QuranPageRange? {
        val startOrdinal = pageStartOrdinals.getOrNull(page - 1) ?: return null
        val endOrdinal = pageStartOrdinals.getOrNull(page)?.minus(1) ?: verses.lastIndex
        return QuranPageRange(
            page = page,
            start = verses[startOrdinal],
            end = verses[endOrdinal],
        )
    }

    companion object {
        fun fromXml(
            input: InputStream,
            expectedPageCount: Int,
            expectedVerseCount: Int,
        ): TanzilPageIndex {
            val factory =
                DocumentBuilderFactory.newInstance().apply {
                    setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true)
                    setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
                    setFeature("http://xml.org/sax/features/external-general-entities", false)
                    setFeature("http://xml.org/sax/features/external-parameter-entities", false)
                    isXIncludeAware = false
                    isExpandEntityReferences = false
                }
            val document = factory.newDocumentBuilder().parse(input)
            val surahNodes = document.getElementsByTagName("sura")
            require(surahNodes.length == 114) { "Tanzil metadata must contain 114 surah records" }

            val verses =
                buildList {
                    for (surahIndex in 0 until surahNodes.length) {
                        val surahElement = surahNodes.item(surahIndex) as Element
                        val sura = surahElement.requiredInt("index")
                        require(sura == surahIndex + 1) { "Unexpected surah order at $sura" }
                        require(surahElement.requiredInt("start") == size) { "Invalid cumulative offset for surah $sura" }
                        val ayahCount = surahElement.requiredInt("ayas")
                        require(ayahCount > 0) { "Surah $sura has no ayahs" }
                        for (aya in 1..ayahCount) {
                            add(QuranVerseReference(sura = sura, aya = aya))
                        }
                    }
                }
            require(verses.size == expectedVerseCount) {
                "Expected $expectedVerseCount ayahs, found ${verses.size}"
            }

            val ordinalByVerse = verses.withIndex().associate { (ordinal, verse) -> verse to ordinal }
            val pageNodes = document.getElementsByTagName("page")
            require(pageNodes.length == expectedPageCount) {
                "Expected $expectedPageCount pages, found ${pageNodes.length}"
            }
            val pageStarts =
                buildList<Int> {
                    for (pageIndex in 0 until pageNodes.length) {
                        val pageElement = pageNodes.item(pageIndex) as Element
                        val pageNumber = pageElement.requiredInt("index")
                        require(pageNumber == pageIndex + 1) { "Page indices must be consecutive from 1" }
                        val reference =
                            QuranVerseReference(
                                sura = pageElement.requiredInt("sura"),
                                aya = pageElement.requiredInt("aya"),
                            )
                        val ordinal =
                            ordinalByVerse[reference]
                                ?: error(
                                    "Page $pageNumber starts at an unknown ayah: ${reference.sura}:${reference.aya}",
                                )
                        val previousOrdinal = lastOrNull()
                        require(previousOrdinal == null || ordinal > previousOrdinal) {
                            "Page starts must be strictly increasing"
                        }
                        add(ordinal)
                    }
                }
            require(pageStarts.firstOrNull() == 0) { "Page 1 must start at 1:1" }
            return TanzilPageIndex(verses = verses, pageStartOrdinals = pageStarts)
        }

        private fun Element.requiredInt(attribute: String): Int =
            getAttribute(attribute).toIntOrNull() ?: error("Missing or invalid '$attribute' attribute")
    }
}
