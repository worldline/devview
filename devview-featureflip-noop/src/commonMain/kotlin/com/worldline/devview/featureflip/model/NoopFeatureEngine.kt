package com.worldline.devview.featureflip.model

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences

@Suppress("UNUSED_PARAMETER")
internal fun createFeatureEngine(
    dataStore: DataStore<Preferences>,
    initialFeatures: List<Feature>
): FeatureEngine = PassThroughFeatureEngine(initialFeatures = initialFeatures)

@Composable
internal fun rememberFeatureHandlerImpl(features: List<Feature>): FeatureHandler = remember {
    FeatureHandler(engine = PassThroughFeatureEngine(initialFeatures = features))
}
