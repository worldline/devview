package com.worldline.devview.utils

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import platform.Foundation.NSBundle
import platform.Foundation.NSData
import platform.Foundation.dataWithContentsOfFile
import platform.posix.memcpy

@OptIn(ExperimentalForeignApi::class)
@InternalDevViewApi
public actual suspend fun readBundledResource(path: String): ByteArray {
    val root = checkNotNull(NSBundle.mainBundle.resourcePath) {
        "The main bundle has no resource path; bundled resources are unavailable."
    }
    return withContext(context = Dispatchers.Default) {
        val data = checkNotNull(NSData.dataWithContentsOfFile(path = "$root/$path")) {
            "Bundled resource not found in the main bundle: $path"
        }
        ByteArray(size = data.length.toInt()).also { bytes ->
            if (bytes.isNotEmpty()) {
                bytes.usePinned { memcpy(it.addressOf(0), data.bytes, data.length) }
            }
        }
    }
}
