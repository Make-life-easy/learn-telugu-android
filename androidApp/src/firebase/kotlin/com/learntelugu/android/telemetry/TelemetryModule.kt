package com.learntelugu.android.telemetry

import com.learntelugu.core.common.telemetry.AnalyticsTracker
import com.learntelugu.core.common.telemetry.CrashReporter
import com.learntelugu.core.common.telemetry.PushTokenProvider
import com.learntelugu.core.common.telemetry.RemoteConfig
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

/** Overrides the no-op telemetry from core:common. Each Firebase SDK instance is created on first use. */
internal fun telemetryModule() = module {
    single<CrashReporter> { FirebaseCrashReporter() }
    single<AnalyticsTracker> { FirebaseAnalyticsTracker(androidContext()) }
    single<RemoteConfig> { FirebaseRemoteConfigSource() }
    single<PushTokenProvider> { FirebasePushTokenProvider() }
}
