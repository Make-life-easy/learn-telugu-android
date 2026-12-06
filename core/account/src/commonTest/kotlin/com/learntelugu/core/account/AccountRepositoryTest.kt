package com.learntelugu.core.account

import com.learntelugu.core.common.result.AppResult
import com.learntelugu.core.datastore.settings.LanguageMode
import com.learntelugu.core.datastore.settings.LearningSettings
import com.learntelugu.core.datastore.settings.ReminderTime
import com.learntelugu.core.datastore.settings.VoiceSpeed
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AccountRepositoryTest {

    @Test
    fun saveSendsServerFormatAndStoresResult() = runTest {
        val t = TestAccount()
        val settings = LearningSettings.Default.copy(
            languageMode = LanguageMode.Hindi,
            reminderTime = ReminderTime(hour = 7, minute = 5),
            remindersEnabled = false,
        )

        assertIs<AppResult.Success<Unit>>(t.repository.saveSettings(settings))

        val sent = t.api.saved!!
        assertEquals("hindi", sent.languageMode)
        assertEquals("zero", sent.teluguLevel)
        assertEquals("07:05", sent.reminderTime)
        assertEquals("Asia/Kolkata", sent.timeZone)
        assertFalse(sent.remindersEnabled)
        assertEquals(settings, t.repository.profile.first().settings)
        assertTrue(t.store.isSetupDone())
    }

    @Test
    fun failedSaveChangesNothingOnThePhone() = runTest {
        val t = TestAccount(api = FakeAccountApi(failing = true))

        val result = t.repository.saveSettings(LearningSettings.Default.copy(languageMode = LanguageMode.English))

        assertIs<AppResult.Failure>(result)
        assertEquals(LearningSettings.Default, t.repository.profile.first().settings)
        assertFalse(t.store.isSetupDone())
    }

    @Test
    fun refreshStoresNameAndServerSettingsOnceSetupIsDone() = runTest {
        val t = TestAccount()
        t.api.user = t.api.user.copy(languageMode = "english", setupCompleted = true)

        t.repository.refresh()

        val profile = t.repository.profile.first()
        assertEquals("Asha", profile.displayName)
        assertEquals("asha@example.com", profile.email)
        assertEquals(LanguageMode.English, profile.settings.languageMode)
    }

    @Test
    fun refreshKeepsPhoneSettingsWhileServerHasNoSetup() = runTest {
        val t = TestAccount()
        t.store.completeSetup(LearningSettings.Default.copy(languageMode = LanguageMode.Hindi))
        t.api.user = t.api.user.copy(languageMode = "english", setupCompleted = false)

        t.repository.refresh()

        assertEquals(LanguageMode.Hindi, t.repository.profile.first().settings.languageMode)
    }

    @Test
    fun signOutForgetsAccountButKeepsVoiceSpeed() = runTest {
        val t = TestAccount()
        t.store.startSession("u1")
        t.repository.refresh()
        t.repository.setVoiceSpeed(VoiceSpeed.Slow)

        t.repository.signOut()

        assertFalse(t.auth.signedIn)
        assertNull(t.store.accountId())
        assertEquals("", t.repository.profile.first().displayName)
        assertEquals(VoiceSpeed.Slow, t.repository.profile.first().voiceSpeed)
    }
}
