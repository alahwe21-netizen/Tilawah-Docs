package com.muslimlokal.tilawah.presentation.startup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muslimlokal.tilawah.core.common.AppResult
import com.muslimlokal.tilawah.domain.usecase.quran.StartupQuranResult
import com.muslimlokal.tilawah.domain.usecase.quran.StartupQuranUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface StartupUiState {
    data object Loading : StartupUiState

    data object Ready : StartupUiState

    data object IntegrityError : StartupUiState
}

@HiltViewModel
class StartupViewModel
    @Inject
    constructor(
        private val startup: StartupQuranUseCase,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow<StartupUiState>(StartupUiState.Loading)
        val uiState: StateFlow<StartupUiState> = _uiState.asStateFlow()

        init {
            runStartup()
        }

        fun onRetry() {
            _uiState.value = StartupUiState.Loading
            runStartup()
        }

        private fun runStartup() {
            viewModelScope.launch {
                _uiState.value =
                    when (val result = startup()) {
                        is AppResult.Failure -> {
                            StartupUiState.IntegrityError
                        }

                        is AppResult.Success -> {
                            when (result.data) {
                                StartupQuranResult.Ready -> StartupUiState.Ready
                                is StartupQuranResult.IntegrityError -> StartupUiState.IntegrityError
                            }
                        }
                    }
            }
        }
    }
