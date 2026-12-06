package com.learntelugu.core.progress.di

import com.learntelugu.core.progress.KtorProgressApi
import com.learntelugu.core.progress.ProgressApi
import com.learntelugu.core.progress.ProgressRepository
import org.koin.core.module.Module
import org.koin.dsl.module

val progressModule: Module = module {
    single<ProgressApi> { KtorProgressApi(get()) }
    single { ProgressRepository(get()) }
}
