@file:Suppress("ModifierWithoutDefault")

package com.worldline.devview

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventHandler
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.rememberNavigationEventDispatcherOwner
import androidx.savedstate.serialization.SavedStateConfiguration
import com.worldline.devview.core.Module
import com.worldline.devview.internal.DESTINATION_METADATA_KEY
import com.worldline.devview.internal.INTERACTIONS_ENABLED_METADATA_KEY
import com.worldline.devview.internal.LocalEntryBottomPadding
import com.worldline.devview.internal.destinationScaffoldDecorator
import com.worldline.devview.utils.DevViewGate
import kotlinx.collections.immutable.ImmutableList
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

/**
 * Implementation of [DevView]; the public facade delegates here.
 *
 * Emits nothing when [DevViewGate.isEnabled] is `false`.
 */
@Composable
internal fun DevViewHost(
    devViewIsOpen: Boolean,
    closeDevView: () -> Unit,
    modules: ImmutableList<Module>,
    modifier: Modifier
) {
    // The gate is constant for the process, so this early return never changes between recompositions.
    if (!DevViewGate.isEnabled) return

    val backstack = rememberNavBackStack(
        configuration = SavedStateConfiguration {
            serializersModule = SerializersModule {
                polymorphic(baseClass = NavKey::class) {
                    subclass(subclass = Home::class, serializer = Home.serializer())
                    // Register all module destination serializers
                    modules.forEach { module ->
                        module.registerSerializers(this)
                    }
                }
            }
        },
        Home
    )

    val registeredBackstack = if (backstack.any { destination ->
            destination != Home && modules.none { destination::class in it.destinations }
        }
    ) {
        listOf(elements = arrayOf(Home))
    } else {
        backstack.toList()
    }
    SideEffect {
        backstack.removeAll { destination -> destination !in registeredBackstack }
    }

    val overlayNavigationOwner = rememberNavigationEventDispatcherOwner()
    SideEffect { overlayNavigationOwner.navigationEventDispatcher.isEnabled = devViewIsOpen }
    OverlayBackHandler(
        dispatcher = overlayNavigationOwner.navigationEventDispatcher,
        isEnabled = devViewIsOpen && backstack.size == 1,
        onBack = closeDevView
    )

    val currentModules by rememberUpdatedState(newValue = modules)
    var activeInteractionGuard by remember { mutableStateOf<() -> Boolean>(value = { true }) }
    val onNavigateBack: () -> Unit = {
        if (activeInteractionGuard() && backstack.size > 1) backstack.removeLastOrNull()
    }
    val entries = rememberDecoratedNavEntries(
        backStack = registeredBackstack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
            destinationScaffoldDecorator(
                modules = modules,
                activeDestination = registeredBackstack.last(),
                onNavigateBack = onNavigateBack,
                closeDevView = closeDevView
            )
        ),
        entryProvider = { destination ->
            if (destination == Home) {
                NavEntry(
                    key = destination,
                    metadata = mapOf(
                        pairs = arrayOf(DESTINATION_METADATA_KEY to destination)
                    )
                ) {
                    HomeScreen(
                        modules = currentModules,
                        openModule = { module ->
                            backstack.add(
                                element = module.entryDestination
                            )
                        }
                    )
                }
            } else {
                fun moduleProvider(bottomPadding: Dp): (NavKey) -> NavEntry<NavKey> =
                    entryProvider(builder = {
                        with(
                            receiver = currentModules.first {
                                destination::class in
                                    it.destinations
                            }
                        ) {
                            registerContent(
                                onNavigateBack = onNavigateBack,
                                onNavigate = {
                                    if (backstack.lastOrNull() == destination &&
                                        activeInteractionGuard()
                                    ) {
                                        backstack.add(element = it)
                                    }
                                },
                                bottomPadding = bottomPadding
                            )
                        }
                    })
                val template = moduleProvider(bottomPadding = 0.dp)(destination)
                NavEntry(
                    key = destination,
                    contentKey = template.contentKey,
                    metadata = template.metadata + (DESTINATION_METADATA_KEY to destination)
                ) { key ->
                    // NavDisplay may still render the outgoing entry after its module is removed.
                    if (currentModules.any { key::class in it.destinations }) {
                        moduleProvider(
                            bottomPadding = LocalEntryBottomPadding.current
                        )(key).Content()
                    }
                }
            }
        }
    )

    @Suppress("UNCHECKED_CAST")
    val interactionGuard = entries.last().metadata[INTERACTIONS_ENABLED_METADATA_KEY]
        as? (() -> Boolean) ?: { true }
    SideEffect { activeInteractionGuard = interactionGuard }

    AnimatedVisibility(visible = devViewIsOpen) {
        CompositionLocalProvider(
            value = LocalNavigationEventDispatcherOwner provides overlayNavigationOwner
        ) {
            NavDisplay(modifier = modifier, entries = entries, onBack = onNavigateBack)
        }
    }
}

@Composable
private fun OverlayBackHandler(
    dispatcher: NavigationEventDispatcher,
    isEnabled: Boolean,
    onBack: () -> Unit
) {
    val currentOnBack by rememberUpdatedState(newValue = onBack)
    val handler = remember {
        object : NavigationEventHandler<NavigationEventInfo>(
            initialInfo = NavigationEventInfo.None,
            isBackEnabled = false
        ) {
            override fun onBackCompleted() {
                currentOnBack()
            }
        }
    }

    SideEffect {
        handler.isBackEnabled = isEnabled
    }

    DisposableEffect(key1 = dispatcher, key2 = handler) {
        dispatcher.addHandler(
            handler = handler,
            priority = NavigationEventDispatcher.PRIORITY_OVERLAY
        )
        onDispose { handler.remove() }
    }
}
