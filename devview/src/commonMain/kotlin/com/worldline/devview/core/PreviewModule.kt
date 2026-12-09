package com.worldline.devview.core

import androidx.compose.ui.unit.Dp
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import kotlin.reflect.KClass
import kotlinx.collections.immutable.PersistentMap
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.serialization.modules.PolymorphicModuleBuilder

/**
 * Helper function for creating preview modules for UI previews and testing.
 *
 * This internal function creates a minimal [Module] implementation suitable for
 * Compose previews and testing scenarios. The created module has no actual
 * destinations or content registration.
 *
 * ## Usage in Previews
 * ```kotlin
 * @Preview
 * @Composable
 * fun ModuleListPreview() {
 *     HomeScreen(
 *         modules = listOf(
 *             previewModule(name = "FeatureFlip", section = Section.FEATURES),
 *             previewModule(name = "Analytics", section = Section.LOGGING),
 *             previewModule(name = "Settings", section = Section.SETTINGS)
 *         ),
 *         openModule = {}
 *     )
 * }
 * ```
 *
 * ## Note
 * This is an internal function and should not be used in production code.
 * For production, implement the [Module] interface properly.
 *
 * @param name The display name for the preview module.
 * @param section The section to assign the preview module to.
 * @return A minimal [Module] implementation for preview/testing purposes.
 *
 * @see Module
 * @see Section
 */
internal fun previewModule(
    name: String = "PreviewModule",
    section: Section = Section.CUSTOM
): Module = object : Module {
    override val section: Section = section
    override val moduleName: String = name
    override val destinations: PersistentMap<KClass<out NavKey>, DestinationMetadata> = persistentMapOf()
    override val entryDestination: NavKey get() = error(
        message = "previewModule has no destinations"
    )
    override val registerSerializers: PolymorphicModuleBuilder<NavKey>.() -> Unit = {}

    override fun EntryProviderScope<NavKey>.registerContent(
        onNavigateBack: () -> Unit,
        onNavigate: (NavKey) -> Unit,
        bottomPadding: Dp
    ) {
    }
}
