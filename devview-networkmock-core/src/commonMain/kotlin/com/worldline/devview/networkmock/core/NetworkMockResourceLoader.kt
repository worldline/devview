package com.worldline.devview.networkmock.core

import com.worldline.devview.utils.InternalDevViewApi
import com.worldline.devview.utils.readBundledResource

/**
 * Functional interface for loading resource bytes from a path.
 *
 * Prefer [bundled]: it reads mock files from a native platform folder that you can include in
 * debug builds only, so they never ship in release.
 *
 * To read from your own storage instead, implement this interface:
 * ```kotlin
 * NetworkMock(resourceLoader = NetworkMockResourceLoader { path -> myStorage.read(path) })
 * ```
 *
 * With a DI framework, register an implementation in the module that owns the mock files and
 * inject it where `NetworkMock` is constructed:
 * ```kotlin
 * // In your data module's DI setup:
 * single<NetworkMockResourceLoader> { NetworkMockResourceLoader.bundled() }
 *
 * // In your presentation module:
 * val loader = koinInject<NetworkMockResourceLoader>()
 * NetworkMock(resourceLoader = loader)
 * ```
 */
public fun interface NetworkMockResourceLoader {
    public suspend fun load(path: String): ByteArray

    public companion object {
        /**
         * Default folder, relative to the platform resource root, that holds the mock files.
         */
        public const val DEFAULT_ROOT: String = "devview-networkmock"

        /**
         * Creates a loader that reads mock files from a native platform folder.
         *
         * Paths passed to [load] (spec paths and `externalValue` references) are resolved
         * against [root]:
         * - **Android**: `assets/<root>/` of the app, for example `src/debug/assets/devview-networkmock/`
         * - **iOS**: `<root>/` inside the app bundle
         *
         * Because the folder is a plain platform folder rather than a Compose resource, you can add
         * it to debug builds only. If it is absent, loading fails with an `IllegalStateException`
         * that names the missing file.
         *
         * @param root Folder under the platform resource root, defaults to [DEFAULT_ROOT]
         * @return A loader reading from the bundled folder
         */
        public fun bundled(root: String = DEFAULT_ROOT): NetworkMockResourceLoader =
            NetworkMockResourceLoader { path ->
                @OptIn(InternalDevViewApi::class)
                readBundledResource(path = bundledResourcePath(root = root, path = path))
            }
    }
}

/**
 * Joins [root] and [path] into one platform-relative path, ignoring stray leading or trailing
 * slashes.
 */
internal fun bundledResourcePath(root: String, path: String): String =
    listOf(root.trim('/'), path.trim('/')).filter { it.isNotEmpty() }.joinToString(separator = "/")
