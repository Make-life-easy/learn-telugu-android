package com.learntelugu.features.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learntelugu.core.datastore.settings.LanguageMode
import com.learntelugu.core.datastore.settings.LearningSettings
import com.learntelugu.core.datastore.settings.ReminderTime
import com.learntelugu.core.datastore.settings.TeluguLevel
import com.learntelugu.core.datastore.settings.UserSettingsStore
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class SetupViewModel(private val store: UserSettingsStore) : ViewModel() {

    private val _settings = MutableStateFlow(LearningSettings.Default)
    val settings: StateFlow<LearningSettings> = _settings.asStateFlow()

    private val _done = Channel<Unit>(Channel.BUFFERED)
    val done: Flow<Unit> = _done.receiveAsFlow()

    fun onLanguageSelect(mode: LanguageMode) = _settings.update { it.copy(languageMode = mode) }

    fun onLevelSelect(level: TeluguLevel) = _settings.update { it.copy(teluguLevel = level) }

    fun onReminderChange(time: ReminderTime) = _settings.update { it.copy(reminderTime = time) }

    /** Saved on the phone for now; `PUT /v1/settings` goes here once the backend has it. */
    fun onStartLearning() {
        viewModelScope.launch {
            store.completeSetup(_settings.value)
            _done.send(Unit)
        }
    }
}
