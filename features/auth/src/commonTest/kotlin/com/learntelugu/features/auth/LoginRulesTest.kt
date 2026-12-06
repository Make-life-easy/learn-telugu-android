package com.learntelugu.features.auth

import com.learntelugu.core.account.UserDto
import com.learntelugu.core.account.toSettings
import com.learntelugu.core.datastore.settings.LanguageMode
import com.learntelugu.core.datastore.settings.ReminderTime
import com.learntelugu.core.datastore.settings.TeluguLevel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class LoginRulesTest {

    @Test
    fun setupNotCompletedOnServerGoesToSetup() {
        assertEquals(LoginDestination.Setup, destinationAfterSignIn(setupCompleted = false))
    }

    @Test
    fun setupCompletedOnServerGoesHome() {
        assertEquals(LoginDestination.Home, destinationAfterSignIn(setupCompleted = true))
    }

    @Test
    fun serverSettingsMapToLocalSettings() {
        val settings = UserDto(
            id = "u1",
            languageMode = "hindi",
            teluguLevel = "some",
            reminderTime = "07:30",
            remindersEnabled = false,
        ).toSettings()
        assertEquals(LanguageMode.Hindi, settings.languageMode)
        assertEquals(TeluguLevel.Some, settings.teluguLevel)
        assertEquals(ReminderTime(hour = 7, minute = 30), settings.reminderTime)
        assertFalse(settings.remindersEnabled)
    }
}
