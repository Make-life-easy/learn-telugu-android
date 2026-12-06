package com.learntelugu.features.auth

import com.learntelugu.core.datastore.settings.LanguageMode
import com.learntelugu.core.datastore.settings.ReminderTime
import com.learntelugu.core.datastore.settings.TeluguLevel
import kotlin.test.Test
import kotlin.test.assertEquals

class LoginRulesTest {

    @Test
    fun newAccountGoesToSetup() {
        assertEquals(LoginDestination.Setup, destinationAfterSignIn(setupDoneLocally = false, isNewUser = true))
    }

    @Test
    fun existingAccountSkipsSetup() {
        assertEquals(LoginDestination.Home, destinationAfterSignIn(setupDoneLocally = false, isNewUser = false))
    }

    @Test
    fun setupDoneOnThisPhoneGoesHome() {
        assertEquals(LoginDestination.Home, destinationAfterSignIn(setupDoneLocally = true, isNewUser = true))
    }

    @Test
    fun serverSettingsMapToLocalSettings() {
        val settings = UserDto(id = "u1", languageMode = "hindi", teluguLevel = "some", reminderTime = "07:30").toSettings()
        assertEquals(LanguageMode.Hindi, settings.languageMode)
        assertEquals(TeluguLevel.Some, settings.teluguLevel)
        assertEquals(ReminderTime(hour = 7, minute = 30), settings.reminderTime)
    }
}
