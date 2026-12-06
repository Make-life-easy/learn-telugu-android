package com.learntelugu.di

import com.learntelugu.auth.DevAuthService
import com.learntelugu.auth.UnavailableAuthService
import com.learntelugu.config.BuildKonfig
import com.learntelugu.core.account.di.accountModule
import com.learntelugu.core.progress.di.progressModule
import com.learntelugu.core.common.auth.AuthService
import com.learntelugu.core.common.config.AppConfig
import com.learntelugu.core.common.di.commonModule
import com.learntelugu.core.common.log.AppLogger
import com.learntelugu.core.database.di.databaseModule
import com.learntelugu.core.datastore.di.dataStoreModule
import com.learntelugu.core.network.AuthTokenProvider
import com.learntelugu.core.network.di.networkModule
import com.learntelugu.features.auth.authModule
import com.learntelugu.features.onboarding.onboardingModule
import com.learntelugu.features.profile.profileModule
import com.learntelugu.features.progress.progressScreenModule
import com.learntelugu.features.splash.splashModule
import org.koin.core.lazyModules
import org.koin.core.module.LazyModule
import org.koin.core.module.Module
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module
import org.koin.core.context.startKoin

fun appConfig(isDebug: Boolean) = AppConfig(
    baseUrl = BuildKonfig.BASE_URL,
    environment = BuildKonfig.ENVIRONMENT,
    isDebug = isDebug,
)

/**
 * Feature DI modules, e.g. `lazyModule { viewModelOf(::HomeViewModel) }`.
 * They are loaded on a background thread after startKoin returns, so they never block the first frame.
 */
private val featureModules: List<LazyModule> = listOf(splashModule, authModule, onboardingModule, profileModule, progressScreenModule)

/**
 * Sign-in: a debug account until Firebase is configured. The Android app's Firebase module, loaded after
 * this one, replaces [AuthService] with Google sign-in.
 */
private fun authBindingModule(config: AppConfig) = module {
    single<AuthService> { if (config.isDebug) DevAuthService(get()) else UnavailableAuthService }
    single<AuthTokenProvider> { AuthTokenProvider { get<AuthService>().idToken() } }
}

/**
 * Registers definitions only. Every `single {}` is created on first `get()`, so nothing heavy
 * (HttpClient, Room, DataStore) is built during startup.
 *
 * @param platformModules loaded after the core modules so they can override defaults
 *        (e.g. Firebase-backed telemetry on Android).
 */
fun initKoin(
    config: AppConfig,
    platformModules: List<Module> = emptyList(),
    platformDeclaration: KoinAppDeclaration = {},
) {
    AppLogger.init(config.isDebug)
    startKoin {
        platformDeclaration()
        modules(
            listOf(
                commonModule(config),
                networkModule,
                databaseModule,
                dataStoreModule,
                accountModule,
                progressModule,
                authBindingModule(config),
            ) +
                platformModules,
        )
        lazyModules(featureModules)
    }
}
