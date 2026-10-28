package com.learntelugu.core.network

import com.learntelugu.core.common.config.AppConfig
import com.learntelugu.core.common.di.commonModule
import com.learntelugu.core.network.di.networkModule
import io.ktor.client.HttpClient
import org.koin.dsl.koinApplication
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertSame

class NetworkModuleTest {

    private val config = AppConfig(baseUrl = "https://example.test/", environment = "test", isDebug = true)

    @Test
    fun httpClientResolvesFromKoinGraphAsSingleton() {
        val koin = koinApplication { modules(commonModule(config), networkModule) }.koin
        val client = koin.get<HttpClient>()
        assertNotNull(client)
        assertSame(client, koin.get<HttpClient>())
        client.close()
    }
}
