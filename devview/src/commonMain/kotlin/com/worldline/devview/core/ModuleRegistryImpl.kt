package com.worldline.devview.core

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.rememberViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.rememberViewModelStoreProvider
import com.worldline.devview.utils.DevViewGate
import com.worldline.devview.utils.RequiresDataStore
import kotlin.random.Random
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/** Implementation of [buildModules]; the public facade delegates here. */
internal fun buildModulesImpl(block: ModuleRegistry.() -> Unit): ImmutableList<Module> =
    ModuleRegistry().apply(block = block).build()

/**
 * Implementation of [rememberModules]; the public facade delegates here.
 *
 * Returns an empty list when [DevViewGate.isEnabled] is `false`.
 */
@Composable
internal fun rememberModulesImpl(block: ModuleRegistry.() -> Unit): ImmutableList<Module> {
    // The gate is constant for the process, so this early return never changes between recompositions.
    if (!DevViewGate.isEnabled) return remember { persistentListOf() }

    val modules = remember { buildModulesImpl(block = block) }
    val initializedModules = remember { mutableSetOf<Module>() }
    val registryId = rememberSaveable { "devview-modules-${Random.nextLong()}" }
    val moduleStores = rememberViewModelStoreProvider(key = registryId)

    modules.forEach { module ->
        key(module) {
            if (initializedModules.add(element = module) && module is RequiresDataStore) {
                module.initDataStore()
            }
            val moduleOwner = rememberViewModelStoreOwner(
                key = module.entryDestination::class,
                provider = moduleStores
            )
            CompositionLocalProvider(
                values = arrayOf(LocalViewModelStoreOwner provides moduleOwner)
            ) {
                module.initModule()
            }
        }
    }

    return modules
}
