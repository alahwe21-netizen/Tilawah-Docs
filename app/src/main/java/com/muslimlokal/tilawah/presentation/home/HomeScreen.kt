package com.muslimlokal.tilawah.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.muslimlokal.tilawah.R
import com.muslimlokal.tilawah.core.designsystem.TilawahPreviews
import com.muslimlokal.tilawah.core.designsystem.theme.Spacing
import com.muslimlokal.tilawah.core.designsystem.theme.TilawahTheme

@Composable
fun HomeScreen(
    onOpenSurahList: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    HomeContent(
        onOpenSurahList = onOpenSurahList,
        onOpenSearch = onOpenSearch,
        onOpenBookmarks = onOpenBookmarks,
        onOpenSettings = onOpenSettings,
        modifier = modifier,
    )
}

@Composable
internal fun HomeContent(
    onOpenSurahList: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = Spacing.lg, vertical = Spacing.xl),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(R.string.app_tagline),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Start,
            )
            Spacer(modifier = Modifier.height(Spacing.sm))
            Text(
                text = stringResource(R.string.home_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(Spacing.xl))
            Button(
                onClick = onOpenSurahList,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = stringResource(R.string.home_open_surah_list))
            }
            Spacer(modifier = Modifier.height(Spacing.sm))
            OutlinedButton(
                onClick = onOpenSearch,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = stringResource(R.string.home_open_search))
            }
            Spacer(modifier = Modifier.height(Spacing.sm))
            OutlinedButton(
                onClick = onOpenBookmarks,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = stringResource(R.string.home_open_bookmarks))
            }
            Spacer(modifier = Modifier.height(Spacing.sm))
            OutlinedButton(
                onClick = onOpenSettings,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = stringResource(R.string.home_open_settings))
            }
        }
    }
}

@TilawahPreviews
@Composable
private fun HomeContentPreview() {
    TilawahTheme {
        HomeContent(
            onOpenSurahList = {},
            onOpenSearch = {},
            onOpenBookmarks = {},
            onOpenSettings = {},
        )
    }
}
