package com.muslimlokal.tilawah.presentation.quran

private const val SPACE_CODE_POINT = 0x20

private val WAQAF_CODE_POINTS =
    setOf(
        0x06D6,
        0x06D7,
        0x06D8,
        0x06D9,
        0x06DA,
        0x06DB,
        0x06DC,
        0x06E2,
    )

internal fun removeWaqafPrecedingSpacesForDisplay(text: String): String {
    val result = StringBuilder(text.length)
    var index = 0
    while (index < text.length) {
        val codePoint = Character.codePointAt(text, index)
        val nextIndex = index + Character.charCount(codePoint)
        val nextCodePoint =
            if (nextIndex < text.length) {
                Character.codePointAt(text, nextIndex)
            } else {
                null
            }
        val shouldRemove =
            codePoint == SPACE_CODE_POINT &&
                nextCodePoint != null &&
                WAQAF_CODE_POINTS.contains(nextCodePoint)
        if (!shouldRemove) {
            result.appendCodePoint(codePoint)
        }
        index = nextIndex
    }
    return result.toString()
}
