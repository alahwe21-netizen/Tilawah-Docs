package com.muslimlokal.tilawah.core.designsystem.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import com.muslimlokal.tilawah.core.designsystem.theme.QuranArabicTextStyle

@Composable
fun ArabicText(
    text: String,
    modifier: Modifier = Modifier,
    fontScale: Float = 1f,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Text(
            text = text,
            modifier = modifier.fillMaxWidth(),
            style =
                QuranArabicTextStyle.copy(
                    fontSize = QuranArabicTextStyle.fontSize * fontScale,
                    lineHeight = QuranArabicTextStyle.lineHeight * fontScale,
                ),
            textAlign = TextAlign.Start,
        )
    }
}
