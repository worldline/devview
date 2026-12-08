package com.worldline.devview.utils

import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@InternalDevViewApi
@Suppress("InjectDispatcher") // platform actual: no DI framework to inject a test dispatcher into
public actual suspend fun readBundledResource(path: String): ByteArray {
    val context = checkNotNull(value = DevViewContext.application) {
        "DevView has no application context yet; bundled resources are unavailable."
    }
    return withContext(context = Dispatchers.IO) {
        try {
            context.assets.open(path).use { it.readBytes() }
        } catch (e: IOException) {
            throw IllegalStateException("Bundled resource not found in assets: $path", e)
        }
    }
}
