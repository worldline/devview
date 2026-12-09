@file:Suppress("DocumentationOverPrivateFunction", "DocumentationOverPrivateProperty")

package com.worldline.devview.featureflip.model

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.worldline.devview.featureflip.FeatureFlip
import com.worldline.devview.utils.DevViewGate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import okio.IOException

/**
 * Backs [rememberFeatureHandler]: a DataStore-backed handler when DevView is enabled, otherwise
 * a pass-through one that touches no storage.
 */
@Composable
internal fun rememberFeatureHandlerImpl(features: List<Feature>): FeatureHandler {
    if (!DevViewGate.isEnabled) {
        return remember {
            FeatureHandler(engine = PassThroughFeatureEngine(initialFeatures = features))
        }
    }

    val dataStore = FeatureFlip.dataStoreDelegate.get()

    return remember(key1 = dataStore) {
        FeatureHandler(
            dataStore = dataStore,
            initialFeatures = features
        )
    }
}

/** Creates the DataStore-backed engine behind the public [FeatureHandler] constructor. */
internal fun createFeatureEngine(
    dataStore: DataStore<Preferences>,
    initialFeatures: List<Feature>
): FeatureEngine = DataStoreFeatureEngine(dataStore = dataStore, initialFeatures = initialFeatures)

/**
 * [FeatureEngine] that persists the state of every feature in a [DataStore].
 *
 * @param dataStore The DataStore instance used for persistence.
 * @param initialFeatures The initial list of features to register and manage.
 */
internal class DataStoreFeatureEngine(
    private val dataStore: DataStore<Preferences>,
    initialFeatures: List<Feature>
) : FeatureEngine {
    /**
     * Internal registry mapping each [Feature] to its corresponding DataStore preference key.
     *
     * Local features use `booleanPreferencesKey` and remote features use `intPreferencesKey` to
     * store their state ordinal values.
     */
    private val featureRegistry: MutableMap<Feature, Preferences.Key<*>> =
        initialFeatures
            .associate { feature ->
                val preferenceKey = when (feature) {
                    is Feature.LocalFeature -> booleanPreferencesKey(name = feature.name)
                    is Feature.RemoteFeature -> intPreferencesKey(name = feature.name)
                }
                feature to preferenceKey
            }.toMutableMap()

    override fun isFeatureEnabledFlow(featureName: String): Flow<Boolean> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(value = emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            val entry = featureRegistry.entries.firstOrNull { it.key.name == featureName }
                ?: throw IllegalArgumentException("Feature with name $featureName not found")

            when (val feature = entry.key) {
                is Feature.LocalFeature -> {
                    @Suppress("UNCHECKED_CAST")
                    val preferenceKey = entry.value as Preferences.Key<Boolean>
                    preferences[preferenceKey] ?: feature.isEnabled
                }
                is Feature.RemoteFeature -> {
                    @Suppress("UNCHECKED_CAST")
                    val preferenceKey = entry.value as Preferences.Key<Int>
                    val state = FeatureState.fromOrdinal(
                        ordinal = preferences[preferenceKey] ?: FeatureState.REMOTE.ordinal
                    )
                    when (state) {
                        FeatureState.REMOTE -> feature.defaultRemoteValue
                        FeatureState.LOCAL_OFF -> false
                        FeatureState.LOCAL_ON -> true
                    }
                }
            }
        }.distinctUntilChanged()

    @Composable
    override fun isFeatureEnabled(featureName: String): State<Boolean> =
        isFeatureEnabledFlow(featureName = featureName)
            .collectAsStateWithLifecycle(
                initialValue = featureRegistry.keys
                    .firstOrNull { it.name == featureName }
                    ?.isEnabled ?: false
            )

    override suspend fun setFeatureState(featureName: String, state: FeatureState) {
        dataStore.edit { preferences ->
            val entry = featureRegistry.entries.firstOrNull { it.key.name == featureName }
                ?: throw IllegalArgumentException("Feature with name $featureName not found")

            when (entry.key) {
                is Feature.LocalFeature -> {
                    @Suppress("UNCHECKED_CAST")
                    val preferenceKey = entry.value as Preferences.Key<Boolean>
                    when (state) {
                        FeatureState.REMOTE -> throw IllegalArgumentException(
                            "Cannot set remote state for local feature"
                        )
                        FeatureState.LOCAL_OFF -> preferences[preferenceKey] = false
                        FeatureState.LOCAL_ON -> preferences[preferenceKey] = true
                    }
                }
                is Feature.RemoteFeature -> {
                    @Suppress("UNCHECKED_CAST")
                    val preferenceKey = entry.value as Preferences.Key<Int>
                    preferences[preferenceKey] = state.ordinal
                }
            }
        }
    }

    override suspend fun addFeatures(featuresToAdd: List<Feature>) {
        featuresToAdd.forEach { feature ->
            val preferenceKey = when (feature) {
                is Feature.LocalFeature -> booleanPreferencesKey(name = feature.name)
                is Feature.RemoteFeature -> intPreferencesKey(name = feature.name)
            }

            // Register if not already present — map guarantees uniqueness by Feature key
            featureRegistry.getOrPut(key = feature) { preferenceKey }

            dataStore.edit { preferences ->
                when (feature) {
                    is Feature.LocalFeature -> {
                        @Suppress("UNCHECKED_CAST")
                        val castPreferenceKey = preferenceKey as Preferences.Key<Boolean>
                        preferences[castPreferenceKey] = feature.isEnabled
                    }
                    is Feature.RemoteFeature -> {
                        @Suppress("UNCHECKED_CAST")
                        val castPreferenceKey = preferenceKey as Preferences.Key<Int>
                        preferences[castPreferenceKey] = feature.state.ordinal
                    }
                }
            }
        }
    }

    /**
     * Retrieves all registered features with their current persisted state.
     *
     * @return A Flow emitting the list of all registered features with current state
     */
    private fun getFeatures(): Flow<List<Feature>> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(value = emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            featureRegistry.entries.map { (feature, preferenceKey) ->
                when (feature) {
                    is Feature.LocalFeature -> {
                        @Suppress("UNCHECKED_CAST")
                        val castPreferenceKey = preferenceKey as Preferences.Key<Boolean>
                        feature.copy(
                            isEnabled = preferences[castPreferenceKey] ?: feature.isEnabled
                        )
                    }
                    is Feature.RemoteFeature -> {
                        @Suppress("UNCHECKED_CAST")
                        val castPreferenceKey = preferenceKey as Preferences.Key<Int>
                        val state = FeatureState.fromOrdinal(
                            ordinal = preferences[castPreferenceKey] ?: feature.state.ordinal
                        )
                        feature.copy(state = state)
                    }
                }
            }
        }.distinctUntilChanged()

    private val featuresFlow: Flow<List<Feature>> = getFeatures()

    override val features: State<List<Feature>>
        @Composable get() = featuresFlow
            .collectAsStateWithLifecycle(
                initialValue = featureRegistry.keys.toList()
            )
}
