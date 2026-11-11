package com.learntelugu.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.learntelugu.App

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // To hold the splash while required state loads: splash.setKeepOnScreenCondition { !ready }
        val splash = installSplashScreen()
        // The app's first screen draws the same wizard in the same place, so swap instantly instead of
        // the default fade (which dims the wizard before the app's copy shows).
        splash.setOnExitAnimationListener { it.remove() }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { App() }
    }
}
