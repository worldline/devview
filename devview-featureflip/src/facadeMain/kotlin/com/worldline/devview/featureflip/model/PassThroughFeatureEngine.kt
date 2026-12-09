package com.worldline.devview.featureflip.model

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * [FeatureEngine] used while DevView is disabled: serves each feature's declared default and
 * touches no storage.
 *
 * - [Feature.LocalFeature] resolves to [Feature.LocalFeature.isEnabled]
 * - [Feature.RemoteFeature] resolves to [Feature.RemoteFeature.defaultRemoteValue]
 *
 * @param initialFeatures The features to serve.
 */
internal class PassThroughFeatureEngine(initialFeatures: List<Feature>) : FeatureEngine {
    private val registry: MutableList<Feature> = initialFeatures.toMutableList()

    private fun find(featureName: String): Feature? =
        registry.firstOrNull { it.name == featureName }

    private fun Feature.declaredDefault(): Boolean = when (this) {
        is Feature.LocalFeature -> isEnabled
        is Feature.RemoteFeature -> defaultRemoteValue
    }

    override fun isFeatureEnabledFlow(featureName: String): Flow<Boolean> = flow {
        val feature = find(featureName = featureName)
            ?: throw IllegalArgumentException("Feature with name $featureName not found")
        emit(value = feature.declaredDefault())
    }

    @Composable
    override fun isFeatureEnabled(featureName: String): State<Boolean> =
        remember(key1 = featureName) {
            mutableStateOf(value = find(featureName = featureName)?.declaredDefault() ?: false)
        }

    override suspend fun addFeatures(featuresToAdd: List<Feature>) {
        featuresToAdd.forEach { feature ->
            if (find(featureName = feature.name) == null) registry.add(element = feature)
        }
    }

    /** Nothing to change: the declared defaults are the only state while DevView is disabled. */
    override suspend fun setFeatureState(featureName: String, state: FeatureState) = Unit

    override val features: State<List<Feature>>
        @Composable get() = remember { mutableStateOf(value = registry.toList()) }
}
