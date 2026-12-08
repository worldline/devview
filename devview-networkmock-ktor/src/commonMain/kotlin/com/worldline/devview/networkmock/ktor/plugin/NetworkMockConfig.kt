package com.worldline.devview.networkmock.ktor.plugin

import com.worldline.devview.networkmock.core.NetworkMockInitializer
import com.worldline.devview.networkmock.core.repository.MockConfigRepository
import com.worldline.devview.networkmock.core.repository.MockStateRepository
import kotlin.random.Random

/**
 * Configuration class for the [NetworkMockPlugin].
 *
 * Holds optional overrides for the repositories used by the plugin. When not
 * explicitly set, both repositories are resolved automatically from
 * [NetworkMockInitializer] — which is initialised by `devview-networkmock`
 * when `NetworkMock` is registered via `rememberModules { }`.
 *
 * While [com.worldline.devview.utils.DevViewGate.isEnabled] is `false` the plugin is not
 * installed at all, so neither the resolved nor the explicitly injected repositories are used.
 *
 * ## Default usage — zero configuration needed
 * When `NetworkMock` is registered via `rememberModules`, [NetworkMockInitializer]
 * is populated automatically. The plugin can then be installed with no configuration:
 * ```kotlin
 * val client = HttpClient(OkHttp) {
 *     install(NetworkMockPlugin)
 * }
 * ```
 *
 * ## Custom usage — explicit repository injection
 * For testing or advanced scenarios, repositories can be provided explicitly,
 * bypassing [NetworkMockInitializer] entirely:
 * ```kotlin
 * val client = HttpClient(OkHttp) {
 *     install(NetworkMockPlugin) {
 *         mockRepository = myMockConfigRepository
 *         stateRepository = myMockStateRepository
 *     }
 * }
 * ```
 *
 * @see NetworkMockPlugin
 * @see NetworkMockInitializer
 * @see MockConfigRepository
 * @see MockStateRepository
 */
public class NetworkMockConfig {
    /**
     * Optional override for the mock configuration repository.
     *
     * When `null` (the default), the repository is resolved from
     * [NetworkMockInitializer.requireConfigRepository]. Set this explicitly
     * for testing or when not using `rememberModules`.
     */
    public var mockRepository: MockConfigRepository? = null

    /**
     * Optional override for the mock state repository.
     *
     * When `null` (the default), the repository is resolved from
     * [NetworkMockInitializer.requireStateRepository]. Set this explicitly
     * for testing or when not using `rememberModules`.
     */
    public var stateRepository: MockStateRepository? = null

    /**
     * The random source used to roll against an operation's declared `x-devview.failureRate`
     * (see [com.worldline.devview.networkmock.core.model.Operation.failureRate]).
     *
     * Overridable so tests can pin the outcome deterministically — a fake source that always
     * "hits" or always "misses" — rather than relying on [Random.Default]'s real randomness.
     */
    public var random: Random = Random.Default

    /**
     * Resolves the [MockConfigRepository] to use, falling back to
     * [NetworkMockInitializer.requireConfigRepository] if not explicitly set.
     */
    internal fun resolvedMockRepository(): MockConfigRepository =
        mockRepository ?: NetworkMockInitializer.requireConfigRepository()

    /**
     * Resolves the [MockStateRepository] to use, falling back to
     * [NetworkMockInitializer.requireStateRepository] if not explicitly set.
     */
    internal fun resolvedStateRepository(): MockStateRepository =
        stateRepository ?: NetworkMockInitializer.requireStateRepository()
}
