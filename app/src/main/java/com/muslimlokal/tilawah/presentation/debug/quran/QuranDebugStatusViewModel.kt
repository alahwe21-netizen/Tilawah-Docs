package com.muslimlokal.tilawah.presentation.debug.quran

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muslimlokal.tilawah.core.common.AppResult
import com.muslimlokal.tilawah.domain.model.quran.QuranDebugStatus
import com.muslimlokal.tilawah.domain.usecase.quran.GetQuranDebugStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface QuranDebugStatusUiState {
    data object Loading : QuranDebugStatusUiState

    data class Success(
        val status: QuranDebugStatus,
    ) : QuranDebugStatusUiState

    data object Error : QuranDebugStatusUiState
}

@HiltViewModel
class QuranDebugStatusViewModel
    @Inject
    constructor(
        private val getStatus: GetQuranDebugStatusUseCase,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow<QuranDebugStatusUiState>(QuranDebugStatusUiState.Loading)
        val uiState: StateFlow<QuranDebugStatusUiState> = _uiState

        init {
            viewModelScope.launch {
                _uiState.value =
                    when (val result = getStatus()) {
                        is AppResult.Success -> QuranDebugStatusUiState.Success(result.data)
                        is AppResult.Failure -> QuranDebugStatusUiState.Error
                    }
            }
        }
    }
