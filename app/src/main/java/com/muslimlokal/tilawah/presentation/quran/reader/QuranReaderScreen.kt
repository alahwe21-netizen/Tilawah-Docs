package com.muslimlokal.tilawah.presentation.quran.reader

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.muslimlokal.tilawah.R
import com.muslimlokal.tilawah.core.designsystem.component.PlaceholderScreen

@Composable
fun QuranReaderScreen(
    surahNumber: Int,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Isi mushaf diisi pada Minggu 2-3; untuk sekarang hanya rute kosong.
    PlaceholderScreen(
        title = stringResource(R.string.reader_title, surahNumber),
        onBack = onBack,
        modifier = modifier,
    )
}
