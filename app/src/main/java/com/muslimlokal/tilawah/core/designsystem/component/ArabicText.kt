package com.muslimlokal.tilawah.core.designsystem.component

import android.view.View
import android.widget.TextView
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.res.ResourcesCompat
import com.muslimlokal.tilawah.R

@Composable
fun ArabicText(
    text: String,
    modifier: Modifier = Modifier,
    fontScale: Float = 1f,
) {
    AndroidView(
        factory = { context ->
            TextView(context).apply {
                // 1. Set Font Uthmani
                val typeface = ResourcesCompat.getFont(context, R.font.uthmanic_hafs)
                setTypeface(typeface)

                // 2. Set Ukuran & Spasi (Gunakan multiplier untuk line spacing)
                textSize = 24f * fontScale // Ukuran dasar 24sp
                setLineSpacing(0f, 2.0f * fontScale) // Spasi baris 2x lipat

                // 3. Paksa RTL dan Rata Kanan
                textDirection = View.TEXT_DIRECTION_RTL
                textAlignment = View.TEXT_ALIGNMENT_VIEW_START

                // 4. Matikan padding bawaan yang sering merusak layout Arab
                includeFontPadding = false
            }
        },
        update = { textView ->
            // Update teks jika ada perubahan state
            textView.text = text
        },
        modifier = modifier.fillMaxWidth(),
    )
}
