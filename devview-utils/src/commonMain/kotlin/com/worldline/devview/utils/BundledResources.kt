package com.worldline.devview.utils

/**
 * Reads a file bundled with the host app as a native platform resource.
 *
 * - **Android**: an asset, i.e. a file under `assets/`.
 * - **iOS**: a file inside the main bundle's resource directory.
 *
 * Unlike Compose resources, these folders are plain platform folders, so a host app can include
 * them in debug builds only.
 *
 * @param path Path relative to the assets folder (Android) or the main bundle (iOS)
 * @return The file contents
 * @throws IllegalStateException If the file is missing or cannot be read
 */
@InternalDevViewApi
public expect suspend fun readBundledResource(path: String): ByteArray
