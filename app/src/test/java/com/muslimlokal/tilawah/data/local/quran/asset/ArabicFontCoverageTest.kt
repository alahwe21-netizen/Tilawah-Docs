package com.muslimlokal.tilawah.data.local.quran.asset

import kotlinx.serialization.json.Json
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

class ArabicFontCoverageTest {
    private val json = Json { ignoreUnknownKeys = false }

    private val quranAssetsDir: File by lazy {
        val fromApp = File("src/main/assets/quran")
        if (fromApp.isDirectory) fromApp else File("app/src/main/assets/quran")
    }

    private val fontFile: File by lazy {
        val fromApp = File("src/main/res/font/amiri_quran.ttf")
        if (fromApp.isFile) fromApp else File("app/src/main/res/font/amiri_quran.ttf")
    }

    @Test
    fun `setiap titik kode Quran tercakup cmap font`() {
        val rows = decodeAyahs()
        val coverage = CmapCoverage.from(fontFile.readBytes())
        val codePoints =
            rows
                .flatMap { row ->
                    buildList {
                        addAll(codePoints(row.t))
                        row.b?.let { addAll(codePoints(it)) }
                    }
                }
                .toSet()
        val missing = codePoints.filterNot(coverage::contains).sorted()
        val details =
            missing.joinToString { codePoint ->
                val examples =
                    rows
                        .asSequence()
                        .filter { row ->
                            row.t.codePoints().anyMatch { it == codePoint }
                        }
                        .take(3)
                        .map { row -> "${row.s}:${row.a}" }
                        .joinToString()
                "U+${codePoint.toString(16).uppercase().padStart(4, '0')} (contoh: $examples)"
            }

        assertTrue("Kode Unicode tidak tercakup cmap: $details", missing.isEmpty())
    }

    private fun decodeAyahs(): List<QuranAyahAsset> {
        val file = File(quranAssetsDir, "quran-uthmani.json")
        require(file.isFile) { "quran-uthmani.json tidak ditemukan" }
        return json.decodeFromString(file.readText(Charsets.UTF_8))
    }

    private fun codePoints(text: String): List<Int> = text.codePoints().toArray().asList()

    private class CmapCoverage(
        private val ranges: List<IntRange>,
    ) {
        fun contains(codePoint: Int): Boolean = ranges.any { codePoint in it }

        companion object {
            fun from(bytes: ByteArray): CmapCoverage {
                val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN)
                val cmapOffset = findTableOffset(buffer, "cmap")
                val subtableOffsets = findSubtableOffsets(buffer, cmapOffset)
                val ranges =
                    subtableOffsets.flatMap { offset ->
                        when (buffer.getU16(offset)) {
                            4 -> parseFormat4(buffer, offset)
                            12 -> parseFormat12(buffer, offset)
                            else -> emptyList()
                        }
                    }
                require(ranges.isNotEmpty()) { "cmap font tidak memiliki format 4 atau 12" }
                return CmapCoverage(ranges)
            }

            private fun findTableOffset(
                buffer: ByteBuffer,
                tag: String,
            ): Int {
                val tableCount = buffer.getU16(4)
                for (index in 0 until tableCount) {
                    val entry = 12 + index * 16
                    if (readTag(buffer, entry) == tag) return buffer.getU32(entry + 8).toInt()
                }
                error("Tabel $tag tidak ditemukan")
            }

            private fun findSubtableOffsets(
                buffer: ByteBuffer,
                cmapOffset: Int,
            ): List<Int> {
                val recordCount = buffer.getU16(cmapOffset + 2)
                return (0 until recordCount).map { index ->
                    cmapOffset + buffer.getU32(cmapOffset + 4 + index * 8 + 4).toInt()
                }
            }

            private fun parseFormat4(
                buffer: ByteBuffer,
                offset: Int,
            ): List<IntRange> {
                val segmentCount = buffer.getU16(offset + 6) / 2
                val endCountOffset = offset + 14
                val startCountOffset = endCountOffset + segmentCount * 2 + 2
                return (0 until segmentCount).mapNotNull { index ->
                    val start = buffer.getU16(startCountOffset + index * 2)
                    val end = buffer.getU16(endCountOffset + index * 2)
                    if (start == 0xFFFF || end == 0xFFFF) null else start..end
                }
            }

            private fun parseFormat12(
                buffer: ByteBuffer,
                offset: Int,
            ): List<IntRange> {
                val groupCount = buffer.getU32(offset + 12).toInt()
                return (0 until groupCount).map { index ->
                    val group = offset + 16 + index * 12
                    buffer.getU32(group).toInt()..buffer.getU32(group + 4).toInt()
                }
            }

            private fun readTag(
                buffer: ByteBuffer,
                offset: Int,
            ): String =
                buildString {
                    repeat(4) { append(buffer.get(offset + it).toInt().toChar()) }
                }

            private fun ByteBuffer.getU16(offset: Int): Int =
                getShort(offset).toInt() and 0xFFFF

            private fun ByteBuffer.getU32(offset: Int): Long =
                getInt(offset).toLong() and 0xFFFFFFFFL
        }
    }
}
