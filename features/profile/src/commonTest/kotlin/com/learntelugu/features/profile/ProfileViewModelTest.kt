package com.learntelugu.features.profile

import com.learntelugu.core.datastore.settings.LanguageMode
import com.learntelugu.core.datastore.settings.VoiceSpeed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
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

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun showsNameFromServer() = runTest(dispatcher) {
        val t = TestAccount()
        val viewModel = ProfileViewModel(t.repository, t.progress)
        backgroundScope.launch { viewModel.state.collect {} }
        advanceUntilIdle()

        assertEquals("Asha", viewModel.state.value.displayName)
        assertEquals("asha@example.com", viewModel.state.value.email)
    }

    @Test
    fun savedChangeStays() = runTest(dispatcher) {
        val t = TestAccount()
        val viewModel = ProfileViewModel(t.repository, t.progress)
        backgroundScope.launch { viewModel.state.collect {} }
        advanceUntilIdle()

        viewModel.onLanguageSelect(LanguageMode.English)
        advanceUntilIdle()

        assertEquals(LanguageMode.English, viewModel.state.value.settings.languageMode)
        assertEquals("english", t.api.saved?.languageMode)
        assertNull(viewModel.state.value.message)
    }

    @Test
    fun failedSaveRevertsAndShowsMessage() = runTest(dispatcher) {
        val t = TestAccount()
        val viewModel = ProfileViewModel(t.repository, t.progress)
        backgroundScope.launch { viewModel.state.collect {} }
        advanceUntilIdle()
        t.api.failing = true

        viewModel.onRemindersChange(false)
        advanceUntilIdle()

        assertEquals(true, viewModel.state.value.settings.remindersEnabled)
        assertNotNull(viewModel.state.value.message)
        viewModel.onMessageShown()
        advanceUntilIdle()
        assertNull(viewModel.state.value.message)
    }

    @Test
    fun voiceSpeedIsSavedOnThePhoneOnly() = runTest(dispatcher) {
        val t = TestAccount()
        val viewModel = ProfileViewModel(t.repository, t.progress)
        backgroundScope.launch { viewModel.state.collect {} }

        viewModel.onVoiceSpeedSelect(VoiceSpeed.Fast)
        advanceUntilIdle()

        assertEquals(VoiceSpeed.Fast, viewModel.state.value.voiceSpeed)
        assertNull(t.api.saved)
    }

    @Test
    fun signOutSignsOutAndReportsIt() = runTest(dispatcher) {
        val t = TestAccount()
        val viewModel = ProfileViewModel(t.repository, t.progress)

        viewModel.onSignOut()
        viewModel.signedOut.first()

        assertFalse(t.auth.signedIn)
    }

    @Test
    fun badgesComeFromProgress() = runTest(dispatcher) {
        val t = TestAccount(progressDto = sampleProgress(day = 8, streak = 6))
        val viewModel = ProfileViewModel(t.repository, t.progress)
        backgroundScope.launch { viewModel.state.collect {} }

        viewModel.refreshBadges()
        advanceUntilIdle()

        assertEquals(Badges(level = 1, day = 8, streak = 6), viewModel.state.value.badges)
    }

    @Test
    fun failedProgressHidesBadgesButKeepsSettings() = runTest(dispatcher) {
        val t = TestAccount(progressDto = null)
        val viewModel = ProfileViewModel(t.repository, t.progress)
        backgroundScope.launch { viewModel.state.collect {} }

        viewModel.refreshBadges()
        advanceUntilIdle()

        assertNull(viewModel.state.value.badges)
        assertEquals("Asha", viewModel.state.value.displayName)
    }
}
