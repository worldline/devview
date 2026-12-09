package com.worldline.devview.networkmock.ktor.plugin

/**
 * Plugin configuration wrapper.
 *
 * Wraps [NetworkMockConfig] to provide the plugin installation context.
 * Used internally by [NetworkMockPlugin] during the prepare phase.
 *
 * @property config The network mock configuration
 */
public data class NetworkMockPluginConfig(internal val config: NetworkMockConfig)
