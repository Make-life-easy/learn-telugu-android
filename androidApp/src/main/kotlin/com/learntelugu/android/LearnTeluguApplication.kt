package com.learntelugu.android

import android.app.Application
import com.learntelugu.android.auth.authModule
import com.learntelugu.android.telemetry.telemetryModule
import com.learntelugu.di.appConfig
import com.learntelugu.di.initKoin
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.logger.Level

class LearnTeluguApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Registration only — no dependency is constructed here.
        initKoin(
            config = appConfig(isDebug = BuildConfig.DEBUG),
            platformModules = listOf(androidAppModule(CurrentActivity(this)), telemetryModule(), authModule()),
        ) {
            androidContext(this@LearnTeluguApplication)
            if (BuildConfig.DEBUG) androidLogger(Level.INFO)
        }
    }
}
