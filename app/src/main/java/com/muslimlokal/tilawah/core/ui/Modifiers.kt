package com.muslimlokal.tilawah.core.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import com.muslimlokal.tilawah.core.designsystem.theme.Spacing

/**
 * Padding horizontal standar untuk konten layar.
 */
fun Modifier.screenPadding(): Modifier = padding(horizontal = Spacing.md, vertical = Spacing.sm)
