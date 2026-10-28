package com.learntelugu.core.database.di

import com.learntelugu.core.common.log.AppLogger
import com.learntelugu.core.database.AppDatabase
import com.learntelugu.core.database.buildAppDatabase
import org.koin.core.module.Module
import org.koin.dsl.module

/** Provides the platform `RoomDatabase.Builder<AppDatabase>`. */
internal expect val platformDatabaseModule: Module

val databaseModule: Module = module {
    includes(platformDatabaseModule)
    single<AppDatabase> {
        AppLogger.lazyInit("AppDatabase")
        buildAppDatabase(get())
    }
    single { get<AppDatabase>().cacheDao() }
}
