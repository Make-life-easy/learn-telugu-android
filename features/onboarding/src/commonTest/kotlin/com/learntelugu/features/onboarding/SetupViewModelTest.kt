package com.learntelugu.features.onboarding

import com.learntelugu.core.datastore.settings.TeluguLevel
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
class SetupViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun startLearningSavesToServerThenFinishes() = runTest(dispatcher) {
        val t = TestAccount()
        val viewModel = SetupViewModel(t.repository)
        viewModel.onLevelSelect(TeluguLevel.Some)

        viewModel.onStartLearning(notificationsAllowed = false)
        viewModel.done.first()

        assertEquals("some", t.api.saved?.teluguLevel)
        assertFalse(t.api.saved!!.remindersEnabled)
        assertTrue(t.store.isSetupDone())
    }

    @Test
    fun failedSaveShowsErrorAndRetryWorks() = runTest(dispatcher) {
        val t = TestAccount(api = FakeAccountApi(failing = true))
        val viewModel = SetupViewModel(t.repository)

        viewModel.onStartLearning(notificationsAllowed = true)
        advanceUntilIdle()
        assertNotNull(viewModel.state.value.error)
        assertFalse(viewModel.state.value.saving)
        assertFalse(t.store.isSetupDone())

        t.api.failing = false
        viewModel.onStartLearning(notificationsAllowed = true)
        viewModel.done.first()
        assertNull(viewModel.state.value.error)
        assertTrue(t.store.isSetupDone())
    }
}
