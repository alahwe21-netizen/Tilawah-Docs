package com.muslimlokal.tilawah.core.designsystem.theme

import androidx.compose.ui.unit.dp

/**
 * Token jarak. Jangan menulis angka dp berulang di composable.
 */
object Spacing {
    val none = 0.dp
    val xxs = 2.dp
    val xs = 4.dp
    val sm = 8.dp
    val md = 16.dp
    val lg = 24.dp
    val xl = 32.dp
    val xxl = 48.dp

    /** Ukuran area sentuh minimum yang diwajibkan aksesibilitas. */
    val minTouchTarget = 48.dp
}
