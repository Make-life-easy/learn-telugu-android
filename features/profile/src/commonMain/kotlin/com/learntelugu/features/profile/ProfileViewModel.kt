package com.learntelugu.features.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learntelugu.core.account.AccountRepository
import com.learntelugu.core.common.result.AppResult
import com.learntelugu.core.common.result.onSuccess
import com.learntelugu.core.datastore.settings.LanguageMode
import com.learntelugu.core.datastore.settings.LearningSettings
import com.learntelugu.core.datastore.settings.ReminderTime
import com.learntelugu.core.datastore.settings.TeluguLevel
import com.learntelugu.core.datastore.settings.VoiceSpeed
import com.learntelugu.core.progress.ProgressRepository
import com.learntelugu.core.ui.state.userMessage
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val displayName: String = "",
    val email: String = "",
    val settings: LearningSettings = LearningSettings.Default,
    val voiceSpeed: VoiceSpeed = VoiceSpeed.Normal,
    /** A short message to show once, e.g. when a setting could not be saved. */
    val message: String? = null,
    /** Level / Day / Streak chips; null until progress loads (or if it can't), so the row is hidden. */
    val badges: Badges? = null,
)

data class Badges(val level: Int, val day: Int, val streak: Int)

internal class ProfileViewModel(
    private val account: AccountRepository,
    private val progress: ProgressRepository,
) : ViewModel() {

    /** A change shown right away while it is being saved; cleared when the save finishes either way. */
    private val pending = MutableStateFlow<LearningSettings?>(null)
    private val message = MutableStateFlow<String?>(null)
    private val badges = MutableStateFlow<Badges?>(null)

    val state: StateFlow<ProfileUiState> = combine(account.profile, pending, message, badges) { profile, pending, message, badges ->
        ProfileUiState(
            displayName = profile.displayName,
            email = profile.email,
            settings = pending ?: profile.settings,
            voiceSpeed = profile.voiceSpeed,
            message = message,
            badges = badges,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), ProfileUiState())

    private val _signedOut = Channel<Unit>(Channel.BUFFERED)
    val signedOut: Flow<Unit> = _signedOut.receiveAsFlow()

    init {
        // Name, email and settings from the server. Offline, the copy on the phone is shown.
        viewModelScope.launch { account.refresh() }
    }

    /** Called each time Profile is shown. A failure keeps the last badges (or none). */
    fun refreshBadges() {
        viewModelScope.launch {
            progress.load().onSuccess { badges.value = Badges(it.level, it.currentDay, it.streak) }
        }
    }

    fun onLanguageSelect(mode: LanguageMode) = save { it.copy(languageMode = mode) }

    fun onLevelSelect(level: TeluguLevel) = save { it.copy(teluguLevel = level) }

    fun onReminderChange(time: ReminderTime) = save { it.copy(reminderTime = time) }

    fun onRemindersChange(enabled: Boolean) = save { it.copy(remindersEnabled = enabled) }

    fun onVoiceSpeedSelect(speed: VoiceSpeed) {
        viewModelScope.launch { account.setVoiceSpeed(speed) }
    }

    fun onMessageShown() {
        message.value = null
    }

    fun onSignOut() {
        viewModelScope.launch {
            account.signOut()
            _signedOut.send(Unit)
        }
    }

    /** Shows the change immediately; if the server refuses, the old value comes back with a message. */
    private fun save(change: (LearningSettings) -> LearningSettings) {
        val updated = change(state.value.settings)
        pending.value = updated
        viewModelScope.launch {
            val result = account.saveSettings(updated)
            if (result is AppResult.Failure) message.value = "Couldn't save. ${result.error.userMessage()}"
            pending.value = null
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
