package dev.cankolay.pocketdictionary.android.data.network.client

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.HttpTimeoutConfig
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class KtorClient @Inject constructor() {
    private val client = HttpClient(engineFactory = OkHttp) {
        install(plugin = HttpTimeout) {
            // The dictionary download is large and can be slow; rely on connect/socket timeouts
            // instead of a total request timeout.
            requestTimeoutMillis = HttpTimeoutConfig.INFINITE_TIMEOUT_MS
            connectTimeoutMillis = 15_000L
            socketTimeoutMillis = 30_000L
        }
    }

    operator fun invoke(): HttpClient = client
}
