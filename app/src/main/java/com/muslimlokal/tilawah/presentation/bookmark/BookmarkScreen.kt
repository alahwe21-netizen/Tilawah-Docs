package com.muslimlokal.tilawah.presentation.bookmark

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.muslimlokal.tilawah.R
import com.muslimlokal.tilawah.core.designsystem.component.PlaceholderScreen

@Composable
fun BookmarkScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Bookmark dan catatan diisi pada Minggu 3.
    PlaceholderScreen(
        title = stringResource(R.string.bookmarks_title),
        onBack = onBack,
        modifier = modifier,
    )
}
