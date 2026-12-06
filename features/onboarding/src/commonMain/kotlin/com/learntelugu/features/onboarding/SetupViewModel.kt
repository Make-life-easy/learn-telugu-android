package com.learntelugu.features.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learntelugu.core.account.AccountRepository
import com.learntelugu.core.common.result.AppResult
import com.learntelugu.core.datastore.settings.LanguageMode
import com.learntelugu.core.datastore.settings.LearningSettings
import com.learntelugu.core.datastore.settings.ReminderTime
import com.learntelugu.core.datastore.settings.TeluguLevel
import com.learntelugu.core.ui.state.userMessage
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SetupUiState(
    val settings: LearningSettings = LearningSettings.Default,
    val saving: Boolean = false,
    val error: String? = null,
)

internal class SetupViewModel(private val account: AccountRepository) : ViewModel() {

    private val _state = MutableStateFlow(SetupUiState())
    val state: StateFlow<SetupUiState> = _state.asStateFlow()

    private val _done = Channel<Unit>(Channel.BUFFERED)
    val done: Flow<Unit> = _done.receiveAsFlow()

    fun onLanguageSelect(mode: LanguageMode) = updateSettings { it.copy(languageMode = mode) }

    fun onLevelSelect(level: TeluguLevel) = updateSettings { it.copy(teluguLevel = level) }

    fun onReminderChange(time: ReminderTime) = updateSettings { it.copy(reminderTime = time) }

    /**
     * Saves to the backend (which also marks Setup as done), then on the phone. Reminders start on only
     * if notifications are allowed; Profile can change that later.
     */
    fun onStartLearning(notificationsAllowed: Boolean) {
        if (_state.value.saving) return
        val settings = _state.value.settings.copy(remindersEnabled = notificationsAllowed)
        _state.update { it.copy(saving = true, error = null) }
        viewModelScope.launch {
            when (val result = account.saveSettings(settings)) {
                is AppResult.Success -> _done.send(Unit)
                is AppResult.Failure -> _state.update { it.copy(saving = false, error = result.error.userMessage()) }
            }
        }
    }

    private fun updateSettings(change: (LearningSettings) -> LearningSettings) =
        _state.update { it.copy(settings = change(it.settings), error = null) }
}
