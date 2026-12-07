package com.muslimlokal.tilawah.data.local.quran

import com.muslimlokal.tilawah.data.local.quran.entity.AyahEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class QuranIntegrityVerifierTest {
    @Test
    fun `format hash kanonik stabil untuk baris berurutan`() {
        // Given
        val rows =
            listOf(
                AyahEntity(1, 1, "[teks ayat]", "[teks pencarian]"),
                AyahEntity(1, 2, "[teks ayat berikutnya]", "[teks pencarian berikutnya]"),
            )

        // When
        val actual = QuranCanonicalHash.of(rows)

        // Then
        assertEquals("8b666610efb05a802297bb18534e348ce5aaff408844bb83a7521e573715651d", actual)
    }

    @Test
    fun `perubahan teks mengubah content hash`() {
        // Given
        val original = listOf(AyahEntity(1, 1, "[teks ayat]", "[teks pencarian]"))
        val changed = listOf(AyahEntity(1, 1, "[teks ayat berubah]", "[teks pencarian]"))

        // Then
        assertNotEquals(QuranCanonicalHash.of(original), QuranCanonicalHash.of(changed))
    }

    @Test
    fun `urutan baris memengaruhi hash kanonik`() {
        // Given
        val first = AyahEntity(1, 1, "[teks ayat pertama]", "[teks pencarian]")
        val second = AyahEntity(1, 2, "[teks ayat kedua]", "[teks pencarian]")

        // Then
        assertNotEquals(QuranCanonicalHash.of(listOf(first, second)), QuranCanonicalHash.of(listOf(second, first)))
    }
}
