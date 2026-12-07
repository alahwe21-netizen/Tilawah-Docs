package com.muslimlokal.tilawah.presentation.startup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muslimlokal.tilawah.R
import com.muslimlokal.tilawah.core.designsystem.theme.Spacing
import com.muslimlokal.tilawah.presentation.integrity.DataIntegrityErrorScreen

@Composable
fun StartupScreen(
    onReady: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: StartupViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    when (state) {
        StartupUiState.Loading -> {
            Column(modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                CircularProgressIndicator()
                Text(stringResource(R.string.startup_preparing_mushaf), modifier = Modifier.padding(top = Spacing.md))
            }
        }

        StartupUiState.Ready -> {
            androidx.compose.runtime.LaunchedEffect(Unit) { onReady() }
        }

        StartupUiState.IntegrityError -> {
            DataIntegrityErrorScreen(onRetry = viewModel::onRetry, modifier = modifier)
        }
    }
}
