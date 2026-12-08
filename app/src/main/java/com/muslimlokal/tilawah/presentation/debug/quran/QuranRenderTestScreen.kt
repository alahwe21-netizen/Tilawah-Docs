package com.muslimlokal.tilawah.presentation.debug.quran

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.muslimlokal.tilawah.BuildConfig
import com.muslimlokal.tilawah.R
import com.muslimlokal.tilawah.core.common.AppResult
import com.muslimlokal.tilawah.core.designsystem.component.ArabicText
import com.muslimlokal.tilawah.core.designsystem.theme.Spacing
import com.muslimlokal.tilawah.core.designsystem.theme.TilawahTheme
import com.muslimlokal.tilawah.core.designsystem.theme.TilawahThemeMode
import com.muslimlokal.tilawah.domain.model.quran.DebugAyah
import com.muslimlokal.tilawah.domain.repository.QuranDebugRepository
import com.muslimlokal.tilawah.presentation.quran.removeWaqafPrecedingSpacesForDisplay
import com.muslimlokal.tilawah.presentation.quran.reader.ArabicFontDiagnosticsPanel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

private val DEBUG_REFERENCES = listOf(1 to 1, 1 to 7, 2 to 255, 112 to 1, 113 to 1, 114 to 1, 2 to 282)

@HiltViewModel
class QuranRenderTestViewModel
    @Inject
    constructor(
        repository: QuranDebugRepository,
    ) : ViewModel() {
        private val _ayahs = MutableStateFlow<List<DebugAyah>>(emptyList())
        val ayahs: StateFlow<List<DebugAyah>> = _ayahs

        init {
            viewModelScope.launch {
                when (val result = repository.getAyahs(DEBUG_REFERENCES)) {
                    is AppResult.Success -> {
                        _ayahs.value =
                            result.data
                    }

                    is AppResult.Failure -> {
                        Unit
                    }
                }
            }
        }
    }

@Composable
fun QuranRenderTestScreen(
    modifier: Modifier = Modifier,
    viewModel: QuranRenderTestViewModel = hiltViewModel(),
) {
    val ayahs by viewModel.ayahs.collectAsStateWithLifecycle()
    var scale by remember { mutableFloatStateOf(1f) }
    var theme by remember { mutableStateOf(TilawahThemeMode.Light) }
    TilawahTheme(themeMode = theme) {
        Column(modifier.fillMaxSize().statusBarsPadding().padding(Spacing.md)) {
            Text(stringResource(R.string.quran_debug_title), style = MaterialTheme.typography.titleLarge)
            Text(
                text = stringResource(R.string.quran_debug_font_label),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm), modifier = Modifier.padding(vertical = Spacing.sm)) {
                listOf(1f, 1.5f, 2f).forEach { option ->
                    FilterChip(selected = scale == option, onClick = { scale = option }, label = { Text(option.toString()) })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                TilawahThemeMode.entries.forEach { option ->
                    FilterChip(selected = theme == option, onClick = { theme = option }, label = { Text(option.name) })
                }
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
                if (false) {
                    // Panel dinonaktifkan sementara karena force close.
                    item {
                        ArabicFontDiagnosticsPanel(modifier = Modifier.fillMaxWidth())
                    }
                }
                items(ayahs, key = { "${it.surah}:${it.ayah}" }) { item ->
                    Text(stringResource(R.string.quran_debug_reference, item.surah, item.ayah), style = MaterialTheme.typography.labelLarge)
                    val displayText =
                        if (item.surah == 2 && item.ayah == 282) {
                            removeWaqafPrecedingSpacesForDisplay(item.textArabic)
                        } else {
                            item.textArabic
                        }
                    ArabicText(text = displayText, fontScale = scale)
                }
            }
        }
    }
}
