package com.learntelugu.features.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learntelugu.core.progress.Progress
import com.learntelugu.core.progress.ProgressRepository
import com.learntelugu.core.ui.state.UiState
import com.learntelugu.core.ui.state.toUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal class ProgressViewModel(private val repository: ProgressRepository) : ViewModel() {

    private val _state = MutableStateFlow<UiState<Progress>>(UiState.Loading)
    val state: StateFlow<UiState<Progress>> = _state.asStateFlow()

    /** Called each time the tab is shown. Keeps showing the last numbers while it reloads. */
    fun refresh() {
        viewModelScope.launch {
            if (_state.value !is UiState.Success) _state.value = UiState.Loading
            val result = repository.load().toUiState()
            // A failed background reload keeps the numbers already on screen.
            if (result is UiState.Success || _state.value !is UiState.Success) _state.value = result
        }
    }
}
