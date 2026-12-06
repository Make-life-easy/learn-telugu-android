package com.learntelugu.features.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learntelugu.core.common.auth.AuthService
import com.learntelugu.core.common.auth.SignInResult
import com.learntelugu.core.common.result.AppError
import com.learntelugu.core.common.result.AppResult
import com.learntelugu.core.datastore.settings.UserSettingsStore
import com.learntelugu.core.ui.state.userMessage
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class LoginDestination { Setup, Home }

/**
 * Setup is shown only to new accounts. An existing account (e.g. after a reinstall) keeps its server
 * settings. Replace with the backend's setup-completed flag once it exists.
 */
internal fun destinationAfterSignIn(setupDoneLocally: Boolean, isNewUser: Boolean): LoginDestination =
    if (setupDoneLocally || !isNewUser) LoginDestination.Home else LoginDestination.Setup

internal class LoginViewModel(
    private val auth: AuthService,
    private val api: SessionApi,
    private val settings: UserSettingsStore,
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    private val _events = Channel<LoginDestination>(Channel.BUFFERED)
    val events: Flow<LoginDestination> = _events.receiveAsFlow()

    fun onContinueWithGoogle() {
        if (_state.value.loading) return
        _state.value = LoginUiState(loading = true)
        viewModelScope.launch {
            when (val result = auth.signIn()) {
                SignInResult.Cancelled -> return@launch _state.update { it.copy(loading = false) }
                is SignInResult.Failed -> return@launch showError(result.error)
                SignInResult.Success -> Unit
            }
            // Signed in only once both Google and the backend succeed. Otherwise undo the Google part,
            // so the next try shows the account picker again.
            when (val session = api.createSession()) {
                is AppResult.Failure -> {
                    auth.signOut()
                    showError(session.error)
                }
                is AppResult.Success -> {
                    settings.startSession(session.data.user.id)
                    val destination = destinationAfterSignIn(settings.isSetupDone(), session.data.isNewUser)
                    if (destination == LoginDestination.Home && !settings.isSetupDone()) {
                        settings.completeSetup(session.data.user.toSettings())
                    }
                    _events.send(destination)
                }
            }
        }
    }

    private fun showError(error: AppError) {
        _state.value = LoginUiState(error = error.userMessage())
    }
}
