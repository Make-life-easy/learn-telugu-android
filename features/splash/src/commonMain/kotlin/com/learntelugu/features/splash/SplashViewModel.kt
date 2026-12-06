package com.learntelugu.features.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learntelugu.core.common.auth.AuthService
import com.learntelugu.core.datastore.settings.UserSettingsStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeSource

enum class SplashDestination { Welcome, Login, Setup, Home }

/** Reads only local state, so the decision never waits for the network. */
internal fun startDestination(signedIn: Boolean, welcomeSeen: Boolean, setupDone: Boolean): SplashDestination = when {
    !signedIn && !welcomeSeen -> SplashDestination.Welcome
    !signedIn -> SplashDestination.Login
    setupDone -> SplashDestination.Home
    else -> SplashDestination.Setup
}

class SplashViewModel(
    private val auth: AuthService,
    private val settings: UserSettingsStore,
) : ViewModel() {

    private val _destination = MutableStateFlow<SplashDestination?>(null)
    val destination: StateFlow<SplashDestination?> = _destination.asStateFlow()

    init {
        viewModelScope.launch {
            val started = TimeSource.Monotonic.markNow()
            val next = startDestination(
                signedIn = resolveSignedIn(),
                welcomeSeen = settings.isWelcomeSeen(),
                setupDone = settings.isSetupDone(),
            )
            // Short minimum so the brand screen doesn't just flash.
            delay(MIN_VISIBLE - started.elapsedNow())
            _destination.value = next
        }
    }

    /**
     * Signed in means both Google (Firebase) and the backend session succeeded. A login left half done
     * (app closed during the backend call, or the Google session ended) is cleaned up so Login starts over.
     */
    private suspend fun resolveSignedIn(): Boolean {
        val googleSignedIn = auth.isSignedIn()
        val hasAccount = settings.accountId() != null
        when {
            googleSignedIn && !hasAccount -> auth.signOut()
            !googleSignedIn && hasAccount -> settings.clearAccount()
        }
        return googleSignedIn && hasAccount
    }

    private companion object {
        val MIN_VISIBLE = 800.milliseconds
    }
}
