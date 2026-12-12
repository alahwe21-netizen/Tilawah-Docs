package com.muslimlokal.tilawah.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muslimlokal.tilawah.BuildConfig
import com.muslimlokal.tilawah.R
import com.muslimlokal.tilawah.core.designsystem.TilawahPreviews
import com.muslimlokal.tilawah.core.designsystem.theme.Spacing
import com.muslimlokal.tilawah.core.designsystem.theme.TilawahTheme
import com.muslimlokal.tilawah.domain.model.quran.QuranDebugStatus
import com.muslimlokal.tilawah.presentation.debug.quran.QuranDebugStatusUiState
import com.muslimlokal.tilawah.presentation.debug.quran.QuranDebugStatusViewModel

@Composable
fun HomeScreen(
    onOpenSurahList: () -> Unit,
    onOpenJuzList: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenQuranDebug: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: QuranDebugStatusViewModel = hiltViewModel(),
) {
    val status by viewModel.uiState.collectAsStateWithLifecycle()
    HomeContent(
        status = status,
        onOpenSurahList = onOpenSurahList,
        onOpenJuzList = onOpenJuzList,
        onOpenSearch = onOpenSearch,
        onOpenBookmarks = onOpenBookmarks,
        onOpenSettings = onOpenSettings,
        onOpenQuranDebug = onOpenQuranDebug,
        modifier = modifier,
    )
}

@Composable
internal fun HomeContent(
    status: QuranDebugStatusUiState,
    onOpenSurahList: () -> Unit,
    onOpenJuzList: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenQuranDebug: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = Spacing.lg, vertical = Spacing.xl),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(stringResource(R.string.app_tagline), style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Start)
            Spacer(modifier = Modifier.height(Spacing.sm))
            Text(
                stringResource(R.string.home_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (BuildConfig.DEBUG) {
                Spacer(modifier = Modifier.height(Spacing.lg))
                QuranStatusCard(status = status, onOpenQuranDebug = onOpenQuranDebug)
            }
            Spacer(modifier = Modifier.height(Spacing.xl))
            Button(onClick = onOpenSurahList, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.home_open_surah_list)) }
            Spacer(modifier = Modifier.height(Spacing.sm))
            OutlinedButton(onClick = onOpenJuzList, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.home_open_juz_list)) }
            Spacer(modifier = Modifier.height(Spacing.sm))
            OutlinedButton(onClick = onOpenSearch, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.home_open_search)) }
            Spacer(modifier = Modifier.height(Spacing.sm))
            OutlinedButton(
                onClick = onOpenBookmarks,
                modifier = Modifier.fillMaxWidth(),
            ) { Text(stringResource(R.string.home_open_bookmarks)) }
            Spacer(modifier = Modifier.height(Spacing.sm))
            OutlinedButton(
                onClick = onOpenSettings,
                modifier = Modifier.fillMaxWidth(),
            ) { Text(stringResource(R.string.home_open_settings)) }
        }
    }
}

@Composable
private fun QuranStatusCard(
    status: QuranDebugStatusUiState,
    onOpenQuranDebug: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Text(stringResource(R.string.home_quran_status_title), style = MaterialTheme.typography.titleMedium)
            when (status) {
                QuranDebugStatusUiState.Loading -> {
                    Text(stringResource(R.string.home_quran_status_loading))
                }

                QuranDebugStatusUiState.Error -> {
                    Text(stringResource(R.string.home_quran_status_error))
                }

                is QuranDebugStatusUiState.Success -> {
                    val data = status.status
                    Text(stringResource(R.string.home_quran_status_counts, data.surahCount, data.ayahCount))
                    Text(stringResource(R.string.home_quran_status_expected, data.expectedSurahCount, data.expectedAyahCount))
                    Text(stringResource(R.string.home_quran_status_version, data.schemaVersion))
                    val integrityText =
                        if (data.isIntegrityPassed) {
                            R.string.home_quran_status_passed
                        } else {
                            R.string.home_quran_status_failed
                        }
                    Text(stringResource(integrityText))
                }
            }
            OutlinedButton(onClick = onOpenQuranDebug, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.home_open_quran_debug))
            }
        }
    }
}

@TilawahPreviews
@Composable
private fun HomeContentPreview() {
    TilawahTheme {
        HomeContent(
            status =
                QuranDebugStatusUiState.Success(
                    QuranDebugStatus(
                        surahCount = 114,
                        ayahCount = 6236,
                        expectedSurahCount = 114,
                        expectedAyahCount = 6236,
                        schemaVersion = 1,
                        isIntegrityPassed = true,
                    ),
                ),
            onOpenSurahList = {},
            onOpenJuzList = {},
            onOpenSearch = {},
            onOpenBookmarks = {},
            onOpenSettings = {},
            onOpenQuranDebug = {},
        )
    }
}
