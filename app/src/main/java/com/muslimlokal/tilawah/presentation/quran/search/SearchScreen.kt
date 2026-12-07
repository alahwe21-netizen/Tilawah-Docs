package com.muslimlokal.tilawah.presentation.quran.search

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.muslimlokal.tilawah.R
import com.muslimlokal.tilawah.core.designsystem.component.PlaceholderScreen

@Composable
fun SearchScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Pencarian FTS diisi pada Minggu 3.
    PlaceholderScreen(
        title = stringResource(R.string.search_title),
        onBack = onBack,
        modifier = modifier,
    )
}
