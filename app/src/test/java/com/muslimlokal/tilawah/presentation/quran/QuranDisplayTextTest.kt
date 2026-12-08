package com.muslimlokal.tilawah.presentation.quran

import org.junit.Assert.assertEquals
import org.junit.Test

class QuranDisplayTextTest {
    @Test
    fun `spasi sebelum tanda waqaf dihapus`() {
        val source = codePointString(0x0628, 0x0020, 0x06D6, 0x0020, 0x062A)

        val result = removeWaqafPrecedingSpacesForDisplay(source)

        assertEquals(
            listOf(0x0628, 0x06D6, 0x0020, 0x062A),
            result.toCodePoints(),
        )
    }

    @Test
    fun `code point selain spasi target tetap sama dan berurutan`() {
        val waqafCodePoints = (0x06D6..0x06DC).toList() + 0x06E2
        val sourceCodePoints =
            buildList {
                add(0x0628)
                waqafCodePoints.forEach { codePoint ->
                    add(0x0020)
                    add(codePoint)
                }
                add(0x0020)
                add(0x062A)
            }
        val source = codePointString(sourceCodePoints)
        val expected = listOf(0x0628) + waqafCodePoints + listOf(0x0020, 0x062A)

        assertEquals(expected, removeWaqafPrecedingSpacesForDisplay(source).toCodePoints())
    }

    @Test
    fun `string asal tidak berubah`() {
        val source = codePointString(0x0628, 0x0020, 0x06E2, 0x062A)
        val original = source

        removeWaqafPrecedingSpacesForDisplay(source)

        assertEquals(original, source)
    }

    private fun codePointString(vararg codePoints: Int): String = codePointString(codePoints.toList())

    private fun codePointString(codePoints: List<Int>): String =
        buildString {
            codePoints.forEach(::appendCodePoint)
        }

    private fun String.toCodePoints(): List<Int> = map(Char::code)
}
