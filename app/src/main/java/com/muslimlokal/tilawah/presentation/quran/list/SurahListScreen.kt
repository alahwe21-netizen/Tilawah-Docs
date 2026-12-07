package com.muslimlokal.tilawah.presentation.quran.list

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.muslimlokal.tilawah.R
import com.muslimlokal.tilawah.core.designsystem.component.PlaceholderScreen

@Suppress("UnusedParameter") // Kontrak navigasi; callback dipakai saat daftar surah diisi Minggu 3.
@Composable
fun SurahListScreen(
    onSurahClick: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Daftar 114 surah diisi pada Minggu 3; untuk sekarang hanya rute kosong.
    PlaceholderScreen(
        title = stringResource(R.string.surah_list_title),
        onBack = onBack,
        modifier = modifier,
    )
}
