package com.learntelugu.core.account.di

import com.learntelugu.core.account.AccountApi
import com.learntelugu.core.account.AccountRepository
import com.learntelugu.core.account.KtorAccountApi
import org.koin.core.module.Module
import org.koin.dsl.module

val accountModule: Module = module {
    single<AccountApi> { KtorAccountApi(get()) }
    single { AccountRepository(get(), get(), get(), AccountRepository::systemTimeZoneId) }
}
