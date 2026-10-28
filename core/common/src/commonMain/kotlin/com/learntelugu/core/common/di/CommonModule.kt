package com.learntelugu.core.common.di

import com.learntelugu.core.common.config.AppConfig
import com.learntelugu.core.common.dispatcher.AppDispatchers
import com.learntelugu.core.common.dispatcher.DefaultAppDispatchers
import com.learntelugu.core.common.telemetry.AnalyticsTracker
import com.learntelugu.core.common.telemetry.CrashReporter
import com.learntelugu.core.common.telemetry.NoOpAnalyticsTracker
import com.learntelugu.core.common.telemetry.NoOpCrashReporter
import com.learntelugu.core.common.telemetry.NoOpPushTokenProvider
import com.learntelugu.core.common.telemetry.NoOpRemoteConfig
import com.learntelugu.core.common.telemetry.PushTokenProvider
import com.learntelugu.core.common.telemetry.RemoteConfig
import org.koin.dsl.module

/** Telemetry defaults to no-ops; a platform module loaded later overrides them (e.g. Firebase on Android). */
fun commonModule(config: AppConfig) = module {
    single { config }
    single<AppDispatchers> { DefaultAppDispatchers }
    single<CrashReporter> { NoOpCrashReporter }
    single<AnalyticsTracker> { NoOpAnalyticsTracker }
    single<RemoteConfig> { NoOpRemoteConfig }
    single<PushTokenProvider> { NoOpPushTokenProvider }
}
