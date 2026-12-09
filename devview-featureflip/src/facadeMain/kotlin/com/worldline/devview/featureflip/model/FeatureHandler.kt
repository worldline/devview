package com.worldline.devview.featureflip.model

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.State
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.flow.Flow

/**
 * Behaviour behind [FeatureHandler].
 *
 * The full module persists state in a DataStore; [PassThroughFeatureEngine] serves the declared
 * defaults while DevView is disabled and in the `devview-featureflip-noop` artifact.
 */
internal interface FeatureEngine {
    fun isFeatureEnabledFlow(featureName: String): Flow<Boolean>

    @Composable
    fun isFeatureEnabled(featureName: String): State<Boolean>

    suspend fun addFeatures(featuresToAdd: List<Feature>)

    suspend fun setFeatureState(featureName: String, state: FeatureState)

    val features: State<List<Feature>>
        @Composable get
}

/**
 * Handler for managing feature flag state persistence and retrieval.
 *
 * This class provides the core functionality for the FeatureFlip module, handling:
 * - Registration of feature flags
 * - Persistent storage using DataStore
 * - State queries (both Flow and Compose State)
 * - State updates with validation
 *
 * ## Architecture
 * The handler maintains an internal registry mapping each [Feature] to its corresponding
 * DataStore preference key:
 * - [Feature.LocalFeature] uses `booleanPreferencesKey` to store the enabled state
 * - [Feature.RemoteFeature] uses `intPreferencesKey` to store the state ordinal
 *
 * ## Usage
 *
 * ### Creating a Handler
 * ```kotlin
 * @Composable
 * fun MyApp() {
 *     val features = remember {
 *         listOf(
 *             Feature.LocalFeature(
 *                 name = "dark_mode",
 *                 description = "Enable dark theme",
 *                 isEnabled = false
 *             ),
 *             Feature.RemoteFeature(
 *                 name = "new_feature",
 *                 description = "Experimental feature",
 *                 defaultRemoteValue = true,
 *                 state = FeatureState.REMOTE
 *             )
 *         )
 *     }
 *
 *     val featureHandler = rememberFeatureHandler(features)
 *
 *     CompositionLocalProvider(LocalFeatureHandler provides featureHandler) {
 *         Content()
 *     }
 * }
 * ```
 *
 * ### Checking Feature State in Composables
 * ```kotlin
 * @Composable
 * fun MyScreen() {
 *     val featureHandler = LocalFeatureHandler.current
 *     val isDarkMode by featureHandler.isFeatureEnabled("dark_mode")
 *
 *     if (isDarkMode) {
 *         DarkThemeContent()
 *     } else {
 *         LightThemeContent()
 *     }
 * }
 * ```
 *
 * ### Checking Feature State with Flow
 * ```kotlin
 * class MyViewModel(private val featureHandler: FeatureHandler) : ViewModel() {
 *     val isDarkModeEnabled: Flow<Boolean> =
 *         featureHandler.isFeatureEnabledFlow("dark_mode")
 * }
 * ```
 *
 * ### Updating Feature State
 * ```kotlin
 * viewModelScope.launch {
 *     featureHandler.setFeatureState("new_feature", FeatureState.LOCAL_ON)
 * }
 * ```
 *
 * ## Thread Safety
 * All operations are thread-safe. DataStore handles concurrent access internally,
 * and the handler's internal state is protected.
 *
 * A no-op build of this declaration is published as `devview-featureflip-noop`.
 *
 * @see Feature
 * @see FeatureState
 * @see rememberFeatureHandler
 * @see LocalFeatureHandler
 */
public class FeatureHandler internal constructor(internal val engine: FeatureEngine) {
    /**
     * Creates a handler that persists feature state in [dataStore].
     *
     * @param dataStore The DataStore instance used for persistence.
     * @param initialFeatures The initial list of features to register and manage.
     */
    public constructor(
        dataStore: DataStore<Preferences>,
        initialFeatures: List<Feature>
    ) : this(
        engine = createFeatureEngine(dataStore = dataStore, initialFeatures = initialFeatures)
    )

    /**
     * Checks whether a feature is currently enabled.
     *
     * For [Feature.LocalFeature], returns the stored boolean value.
     * For [Feature.RemoteFeature], resolves the enabled state based on the current [FeatureState]:
     * - [FeatureState.REMOTE]: Returns the default remote value
     * - [FeatureState.LOCAL_ON]: Returns true
     * - [FeatureState.LOCAL_OFF]: Returns false
     *
     * @param featureName The name of the feature to check
     * @return A Flow emitting the current enabled state of the feature
     * @throws IllegalArgumentException if no feature with the given name is registered
     */
    public fun isFeatureEnabledFlow(featureName: String): Flow<Boolean> =
        engine.isFeatureEnabledFlow(featureName = featureName)

    /**
     * Checks whether a feature is currently enabled as a Compose [State].
     *
     * This composable function returns a State that automatically updates when the
     * feature's enabled status changes. It uses [isFeatureEnabledFlow] internally
     * and collects it as lifecycle-aware state.
     *
     * The initial value is determined from the registered feature's default state,
     * or false if the feature is not found.
     *
     * @param featureName The name of the feature to check
     * @return A [State] object emitting the current enabled state of the feature
     */
    @Composable
    public fun isFeatureEnabled(featureName: String): State<Boolean> =
        engine.isFeatureEnabled(featureName = featureName)

    /**
     * Updates the state of a feature flag.
     *
     * For [Feature.LocalFeature], sets the enabled boolean:
     * - [FeatureState.LOCAL_ON] sets to true
     * - [FeatureState.LOCAL_OFF] sets to false
     * - [FeatureState.REMOTE] throws an exception (not applicable to local features)
     *
     * For [Feature.RemoteFeature], sets the state ordinal to control the feature.
     *
     * @param featureName The name of the feature to update
     * @param state The new state to set
     * @throws IllegalArgumentException if no feature with the given name is registered,
     *         or if trying to set REMOTE state for a local feature
     */
    internal suspend fun setFeatureState(featureName: String, state: FeatureState) {
        engine.setFeatureState(featureName = featureName, state = state)
    }

    /**
     * Registers and persists a list of features.
     *
     * This method adds the features to the internal registry (if not already present)
     * and stores their initial state in DataStore. Features with the same name will
     * not be added twice.
     *
     * @param featuresToAdd The list of features to register and persist
     */
    public suspend fun addFeatures(featuresToAdd: List<Feature>) {
        engine.addFeatures(featuresToAdd = featuresToAdd)
    }

    /**
     * Provides access to all registered features as a Compose [State].
     *
     * This property returns a lifecycle-aware State containing the current list of all
     * registered features with their persisted state values. The State automatically
     * updates when any feature's state changes in DataStore.
     *
     * This is an internal property used primarily for feature management UI components.
     *
     * @return A [State] containing the list of all features with their current state
     */
    internal val features: State<List<Feature>>
        @Composable get() = engine.features
}

/**
 * Remembers and returns a [FeatureHandler] instance for the current composition.
 *
 * This composable creates a FeatureHandler backed by a platform-specific DataStore
 * and automatically initializes it with the provided features. The instance is
 * remembered across recompositions and tied to the composition lifecycle.
 *
 * ## Platform-Specific Storage
 * - **Android**: Stored in `{appFilesDir}/feature_flip_datastore.preferences_pb`
 * - **iOS**: Stored in `{documentDirectory}/feature_flip_datastore.preferences_pb`
 *
 * ## Usage
 *
 * ### Basic Setup
 * ```kotlin
 * @Composable
 * fun App() {
 *     val features = remember {
 *         listOf(
 *             Feature.LocalFeature(
 *                 name = "dark_mode",
 *                 description = "Enable dark theme",
 *                 isEnabled = false
 *             ),
 *             Feature.RemoteFeature(
 *                 name = "new_checkout",
 *                 description = "New checkout flow",
 *                 defaultRemoteValue = true,
 *                 state = FeatureState.REMOTE
 *             )
 *         )
 *     }
 *
 *     val featureHandler = rememberFeatureHandler(features)
 *
 *     CompositionLocalProvider(LocalFeatureHandler provides featureHandler) {
 *         NavigationHost()
 *     }
 * }
 * ```
 *
 * ### With Dynamic Features
 * ```kotlin
 * @Composable
 * fun App(remoteConfig: RemoteConfig) {
 *     val features = remember(remoteConfig) {
 *         buildList {
 *             add(Feature.LocalFeature("dark_mode", null, false))
 *
 *             // Add remote features based on remote config
 *             remoteConfig.getAllKeys().forEach { key ->
 *                 add(Feature.RemoteFeature(
 *                     name = key,
 *                     description = null,
 *                     defaultRemoteValue = remoteConfig.getBoolean(key),
 *                     state = FeatureState.REMOTE
 *                 ))
 *             }
 *         }
 *     }
 *
 *     val handler = rememberFeatureHandler(features)
 *     // Use handler...
 * }
 * ```
 *
 * ## Disabled Builds
 * When [DevViewGate.isEnabled][com.worldline.devview.utils.DevViewGate.isEnabled] is `false`
 * (the default in non-debuggable builds), the returned handler touches no DataStore and does
 * not require [FeatureFlip][com.worldline.devview.featureflip.FeatureFlip] to be registered.
 * Features resolve to their declared defaults:
 * - [Feature.LocalFeature]: [Feature.LocalFeature.isEnabled]
 * - [Feature.RemoteFeature]: [Feature.RemoteFeature.defaultRemoteValue]
 *
 * A no-op build of this declaration is published as `devview-featureflip-noop`.
 *
 * @param features The list of features to initialize the handler with.
 *                 These features will be registered and their initial state persisted.
 * @return A remembered [FeatureHandler] instance bound to the composition lifecycle.
 *
 * @see FeatureHandler
 * @see LocalFeatureHandler
 */
@Composable
public fun rememberFeatureHandler(features: List<Feature>): FeatureHandler =
    rememberFeatureHandlerImpl(features = features)

/**
 * CompositionLocal providing access to the current [FeatureHandler].
 *
 * This allows components deep in the composition tree to access the FeatureHandler
 * instance for checking and managing feature flags without explicit parameter passing.
 *
 * ## Usage
 *
 * ### Providing the Handler
 * ```kotlin
 * @Composable
 * fun App() {
 *     val features = remember { /* your features */ }
 *     val featureHandler = rememberFeatureHandler(features)
 *
 *     CompositionLocalProvider(LocalFeatureHandler provides featureHandler) {
 *         Content()
 *     }
 * }
 * ```
 *
 * ### Consuming the Handler
 * ```kotlin
 * @Composable
 * fun MyScreen() {
 *     val featureHandler = LocalFeatureHandler.current
 *     val isDarkMode by featureHandler.isFeatureEnabled("dark_mode")
 *
 *     // Use the feature state...
 * }
 * ```
 *
 * ### In ViewModels (via dependency injection)
 * ```kotlin
 * class MyViewModel(
 *     private val featureHandler: FeatureHandler
 * ) : ViewModel() {
 *     val newFeatureEnabled = featureHandler
 *         .isFeatureEnabledFlow("new_feature")
 *         .stateIn(viewModelScope, SharingStarted.Eagerly, false)
 * }
 * ```
 *
 * @throws IllegalStateException if accessed without being provided in the composition tree.
 *
 * @see FeatureHandler
 * @see rememberFeatureHandler
 */
public val LocalFeatureHandler: ProvidableCompositionLocal<FeatureHandler> =
    staticCompositionLocalOf {
        error(message = "No FeatureHandler provided")
    }
