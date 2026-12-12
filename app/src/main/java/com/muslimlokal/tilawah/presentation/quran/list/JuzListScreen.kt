package com.muslimlokal.tilawah.presentation.quran.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.muslimlokal.tilawah.R
import com.muslimlokal.tilawah.core.designsystem.component.PlaceholderScreen
import com.muslimlokal.tilawah.core.designsystem.theme.Spacing
import com.muslimlokal.tilawah.domain.repository.QuranJuzRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class JuzListViewModel @Inject constructor(repository: QuranJuzRepository) : ViewModel() {
    private val _juz = MutableStateFlow<List<Int>>(emptyList())
    val juz: StateFlow<List<Int>> = _juz.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeJuzList().collect { values ->
                _juz.value = values
            }
        }
    }
}

@Composable
fun JuzListScreen(
    onJuzClick: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: JuzListViewModel = hiltViewModel(),
) {
    val juz by viewModel.juz.collectAsStateWithLifecycle()
    if (juz.isEmpty()) {
        PlaceholderScreen(
            title = stringResource(R.string.juz_list_title),
            onBack = onBack,
            modifier = modifier,
        )
    } else {
        Column(modifier = modifier.fillMaxSize().padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Text(stringResource(R.string.juz_list_title), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.juz_list_count, juz.size), style = MaterialTheme.typography.bodyMedium)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                items(juz, key = { it }) { juzId ->
                    Button(onClick = { onJuzClick(juzId) }, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.juz_item, juzId))
                    }
                }
            }
        }
    }
}
