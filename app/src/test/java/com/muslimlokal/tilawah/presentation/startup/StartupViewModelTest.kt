package com.muslimlokal.tilawah.presentation.startup

import app.cash.turbine.test
import com.muslimlokal.tilawah.core.common.AppError
import com.muslimlokal.tilawah.core.common.AppResult
import com.muslimlokal.tilawah.domain.usecase.quran.StartupQuranResult
import com.muslimlokal.tilawah.domain.usecase.quran.StartupQuranUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class StartupViewModelTest {
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `startup sukses mengubah state ke Ready`() =
        runTest {
            val useCase = mockk<StartupQuranUseCase>()
            coEvery { useCase.invoke() } returns AppResult.Success(StartupQuranResult.Ready)

            val viewModel = StartupViewModel(useCase)
            viewModel.uiState.test {
                assertEquals(StartupUiState.Loading, awaitItem())
                assertEquals(StartupUiState.Ready, awaitItem())
            }
        }

    @Test
    fun `startup gagal mengubah state ke IntegrityError lalu pulih saat retry`() =
        runTest {
            val useCase = mockk<StartupQuranUseCase>()
            coEvery { useCase.invoke() } returnsMany
                listOf(
                    AppResult.Success(StartupQuranResult.IntegrityError(AppError.DataCorrupt("rusak"))),
                    AppResult.Success(StartupQuranResult.Ready),
                )

            val viewModel = StartupViewModel(useCase)
            advanceUntilIdle()
            assertEquals(StartupUiState.IntegrityError, viewModel.uiState.value)

            viewModel.onRetry()
            assertEquals(StartupUiState.Loading, viewModel.uiState.value)
            advanceUntilIdle()
            assertEquals(StartupUiState.Ready, viewModel.uiState.value)
        }
}
