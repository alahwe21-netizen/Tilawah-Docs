package com.muslimlokal.tilawah.presentation.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.muslimlokal.tilawah.R
import com.muslimlokal.tilawah.core.designsystem.component.PlaceholderScreen

@Composable
fun AboutScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Atribusi Tanzil, lisensi terjemahan, dan lisensi font dilengkapi pada Minggu 8.
    PlaceholderScreen(
        title = stringResource(R.string.about_title),
        onBack = onBack,
        modifier = modifier,
    )
}
