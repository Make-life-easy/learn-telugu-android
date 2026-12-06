package com.learntelugu.features.splash

import kotlin.test.Test
import kotlin.test.assertEquals

class StartDestinationTest {

    @Test
    fun firstLaunchShowsWelcome() {
        assertEquals(SplashDestination.Welcome, startDestination(signedIn = false, welcomeSeen = false, setupDone = false))
    }

    @Test
    fun signedOutAfterWelcomeShowsLogin() {
        assertEquals(SplashDestination.Login, startDestination(signedIn = false, welcomeSeen = true, setupDone = false))
    }

    @Test
    fun signedInWithoutSetupShowsSetup() {
        assertEquals(SplashDestination.Setup, startDestination(signedIn = true, welcomeSeen = true, setupDone = false))
    }

    @Test
    fun signedInWithSetupGoesHome() {
        assertEquals(SplashDestination.Home, startDestination(signedIn = true, welcomeSeen = true, setupDone = true))
    }
}
