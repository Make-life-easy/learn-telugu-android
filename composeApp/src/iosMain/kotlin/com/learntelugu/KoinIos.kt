package com.learntelugu

import com.learntelugu.di.appConfig
import com.learntelugu.di.initKoin
import kotlin.experimental.ExperimentalNativeApi

/** Called once from iOSApp.init(). */
@OptIn(ExperimentalNativeApi::class)
@Suppress("unused")
fun startKoinIos() {
    initKoin(config = appConfig(isDebug = Platform.isDebugBinary))
}
