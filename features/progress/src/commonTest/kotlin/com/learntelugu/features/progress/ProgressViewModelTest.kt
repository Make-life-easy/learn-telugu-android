package com.learntelugu.features.progress

import com.learntelugu.core.common.result.AppError
import com.learntelugu.core.common.result.AppResult
import com.learntelugu.core.progress.ProgressDto
import com.learntelugu.core.progress.ProgressRepository
import com.learntelugu.core.ui.state.UiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

@OptIn(ExperimentalCoroutinesApi::class)
class ProgressViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val dto = ProgressDto(wordsLearned = 42, today = "2026-10-11", month = "2026-10")
    private var online = true
    private val repository = ProgressRepository {
        if (online) AppResult.Success(dto) else AppResult.Failure(AppError.Network)
    }

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun loadsProgress() = runTest(dispatcher) {
        val viewModel = ProgressViewModel(repository)
        assertIs<UiState.Loading>(viewModel.state.value)

        viewModel.refresh()
        advanceUntilIdle()

        assertEquals(42, (viewModel.state.value as UiState.Success).data.wordsLearned)
    }

    @Test
    fun errorThenRetrySucceeds() = runTest(dispatcher) {
        online = false
        val viewModel = ProgressViewModel(repository)
        viewModel.refresh()
        advanceUntilIdle()
        assertIs<UiState.Error>(viewModel.state.value)

        online = true
        viewModel.refresh()
        advanceUntilIdle()
        assertIs<UiState.Success<*>>(viewModel.state.value)
    }

    @Test
    fun failedReloadKeepsShownNumbers() = runTest(dispatcher) {
        val viewModel = ProgressViewModel(repository)
        viewModel.refresh()
        advanceUntilIdle()

        online = false
        viewModel.refresh()
        advanceUntilIdle()

        assertIs<UiState.Success<*>>(viewModel.state.value)
    }
}
