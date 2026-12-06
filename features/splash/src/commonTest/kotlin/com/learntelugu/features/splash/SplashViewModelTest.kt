package com.learntelugu.features.splash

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
import kotlin.test.assertFalse
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class SplashViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val auth = FakeAuthService()
    private val settings = inMemorySettingsStore()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun googleSignedInWithoutBackendSessionGoesToLoginAndSignsOut() = runTest(dispatcher) {
        settings.setWelcomeSeen()
        auth.signedIn = true

        val viewModel = SplashViewModel(auth, settings)
        advanceUntilIdle()

        assertEquals(SplashDestination.Login, viewModel.destination.value)
        assertEquals(1, auth.signOutCalls)
        assertFalse(auth.signedIn)
    }

    @Test
    fun savedSessionWithoutGoogleIsCleared() = runTest(dispatcher) {
        settings.setWelcomeSeen()
        settings.startSession("u1")

        val viewModel = SplashViewModel(auth, settings)
        advanceUntilIdle()

        assertEquals(SplashDestination.Login, viewModel.destination.value)
        assertNull(settings.accountId())
    }

    @Test
    fun bothStepsDoneWithoutSetupGoesToSetup() = runTest(dispatcher) {
        auth.signedIn = true
        settings.startSession("u1")

        val viewModel = SplashViewModel(auth, settings)
        advanceUntilIdle()

        assertEquals(SplashDestination.Setup, viewModel.destination.value)
        assertEquals(0, auth.signOutCalls)
    }
}
