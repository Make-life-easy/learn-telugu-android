package com.learntelugu.android.auth

import com.learntelugu.core.common.auth.AuthService
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

/** Overrides the debug test account from composeApp with real Google sign-in. */
internal fun authModule(): Module = module {
    single<AuthService> { FirebaseAuthService(androidContext(), get()) }
}
