@file:Suppress("EmptyFunctionBlock", "UnusedPrivateProperty", "UNUSED_PARAMETER")

package com.worldline.devview.networkmock

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.worldline.devview.networkmock.core.NetworkMockResourceLoader
import com.worldline.devview.utils.DataStoreDelegate

/**
 * Inert counterpart of the real `NetworkMockRuntime`: it never loads specs, never touches the
 * DataStore or the mock engine and registers no screens.
 */
internal class NetworkMockRuntime(
    resourceLoader: NetworkMockResourceLoader,
    specPaths: List<String>
) {
    val dataStoreDelegate: DataStoreDelegate = DataStoreDelegate()

    fun requestReload() {}

    fun resetAll() {}

    @Composable
    fun Initialize() {}

    fun registerContent(
        scope: EntryProviderScope<NavKey>,
        onNavigateBack: () -> Unit,
        onNavigate: (NavKey) -> Unit,
        bottomPadding: Dp
    ) {}
}
