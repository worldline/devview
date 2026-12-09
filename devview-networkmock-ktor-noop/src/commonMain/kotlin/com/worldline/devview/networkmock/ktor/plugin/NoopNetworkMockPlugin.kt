package com.worldline.devview.networkmock.ktor.plugin

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpClientPlugin
import io.ktor.util.AttributeKey

/**
 * Creates the inert [NetworkMockPlugin]: installing it adds no interceptor and resolves no
 * repository, so every request goes to the real network.
 */
internal fun createNetworkMockPlugin(): HttpClientPlugin<NetworkMockConfig, NetworkMockPluginConfig> =
    object : HttpClientPlugin<NetworkMockConfig, NetworkMockPluginConfig> {
        override val key: AttributeKey<NetworkMockPluginConfig> = AttributeKey(
            name = "NetworkMockPlugin"
        )

        override fun prepare(block: NetworkMockConfig.() -> Unit): NetworkMockPluginConfig =
            NetworkMockPluginConfig(config = NetworkMockConfig().apply(block = block))

        override fun install(plugin: NetworkMockPluginConfig, scope: HttpClient) {}
    }
