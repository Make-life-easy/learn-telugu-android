package com.learntelugu.features.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learntelugu.core.account.AccountRepository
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
 * The backend decides: Setup until the account has saved settings once. A reinstall or a second phone
 * skips Setup, and someone who quit during Setup sees it again.
 */
internal fun destinationAfterSignIn(setupCompleted: Boolean): LoginDestination =
    if (setupCompleted) LoginDestination.Home else LoginDestination.Setup

internal class LoginViewModel(
    private val auth: AuthService,
    private val api: SessionApi,
    private val settings: UserSettingsStore,
    private val account: AccountRepository,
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
                    val user = session.data.user
                    settings.startSession(user.id)
                    // Name and email, plus the server's settings when Setup was already done.
                    account.applyServerUser(user)
                    _events.send(destinationAfterSignIn(user.setupCompleted))
                }
            }
        }
    }

    private fun showError(error: AppError) {
        _state.value = LoginUiState(error = error.userMessage())
    }
}
