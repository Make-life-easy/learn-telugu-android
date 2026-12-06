package com.learntelugu.core.datastore

import com.learntelugu.core.datastore.settings.LearningSettings
import com.learntelugu.core.datastore.settings.UserSettingsStore
import kotlinx.coroutines.test.runTest
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class UserSettingsStoreTest {

    private fun newStore(): UserSettingsStore {
        val file = File.createTempFile("prefs", ".preferences_pb").apply { delete() }
        return UserSettingsStore(AppPreferences(createPreferencesDataStore(file.absolutePath)))
    }

    @Test
    fun sameAccountKeepsSetup() = runTest {
        val store = newStore()
        store.startSession("u1")
        store.completeSetup(LearningSettings.Default)
        store.startSession("u1")
        assertTrue(store.isSetupDone())
    }

    @Test
    fun differentAccountStartsFresh() = runTest {
        val store = newStore()
        store.startSession("u1")
        store.completeSetup(LearningSettings.Default)
        store.startSession("u2")
        assertEquals("u2", store.accountId())
        assertFalse(store.isSetupDone())
    }

    @Test
    fun clearAccountSignsOutButKeepsWelcomeSeen() = runTest {
        val store = newStore()
        store.setWelcomeSeen()
        store.startSession("u1")
        store.clearAccount()
        assertNull(store.accountId())
        assertTrue(store.isWelcomeSeen())
    }
}
