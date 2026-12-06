package com.learntelugu.features.auth

import com.learntelugu.core.account.AccountRepository
import com.learntelugu.core.account.UserDto
import com.learntelugu.core.common.auth.SignInResult
import com.learntelugu.core.common.result.AppError
import com.learntelugu.core.common.result.AppResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val auth = FakeAuthService()
    private val settings = inMemorySettingsStore()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private val account = AccountRepository(UnusedAccountApi, settings, auth) { "Asia/Kolkata" }

    private fun session(setupCompleted: Boolean) = SessionApi {
        val user = UserDto(id = "u1", displayName = "Asha", email = "asha@example.com", setupCompleted = setupCompleted)
        AppResult.Success(SessionDto(user, isNewUser = !setupCompleted))
    }

    @Test
    fun backendFailureSignsOutOfGoogleAndShowsError() = runTest(dispatcher) {
        val viewModel = LoginViewModel(auth, { AppResult.Failure(AppError.Network) }, settings, account)
        viewModel.onContinueWithGoogle()
        advanceUntilIdle()

        assertEquals(1, auth.signOutCalls)
        assertFalse(auth.signedIn)
        assertNull(settings.accountId())
        assertNotNull(viewModel.state.value.error)
    }

    @Test
    fun setupNotCompletedSavesSessionAndGoesToSetup() = runTest(dispatcher) {
        val viewModel = LoginViewModel(auth, session(setupCompleted = false), settings, account)
        viewModel.onContinueWithGoogle()

        assertEquals(LoginDestination.Setup, viewModel.events.first())
        assertEquals("u1", settings.accountId())
        assertEquals(0, auth.signOutCalls)
    }

    @Test
    fun setupCompletedGoesHomeWithServerSettingsAndName() = runTest(dispatcher) {
        val viewModel = LoginViewModel(auth, session(setupCompleted = true), settings, account)
        viewModel.onContinueWithGoogle()

        assertEquals(LoginDestination.Home, viewModel.events.first())
        assertTrue(settings.isSetupDone())
        assertEquals("Asha", account.profile.first().displayName)
    }

    @Test
    fun cancellingThePickerIsNotAnError() = runTest(dispatcher) {
        auth.nextSignIn = SignInResult.Cancelled
        val viewModel = LoginViewModel(auth, session(setupCompleted = false), settings, account)
        viewModel.onContinueWithGoogle()
        advanceUntilIdle()

        assertEquals(LoginUiState(), viewModel.state.value)
        assertEquals(0, auth.signOutCalls)
    }

    @Test
    fun alwaysShowsAccountPickerEvenWhenGoogleIsSignedIn() = runTest(dispatcher) {
        auth.signedIn = true
        auth.nextSignIn = SignInResult.Cancelled
        val viewModel = LoginViewModel(auth, session(setupCompleted = false), settings, account)
        viewModel.onContinueWithGoogle()
        advanceUntilIdle()

        // Cancelled came from the picker, so the picker was shown.
        assertNull(settings.accountId())
    }
}
