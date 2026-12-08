package com.worldline.devview.featureflip.model

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import kotlin.test.Test
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest

class NoopFeatureHandlerTest {
    private val local = Feature.LocalFeature(name = "dark_mode", description = null, isEnabled = true)
    private val remote = Feature.RemoteFeature(
        name = "new_checkout",
        description = null,
        defaultRemoteValue = true,
        state = FeatureState.LOCAL_OFF
    )

    @Test
    fun `features resolve to their declared defaults`() = runTest {
        val handler = FeatureHandler(engine = PassThroughFeatureEngine(initialFeatures = emptyList()))

        handler.addFeatures(featuresToAdd = listOf(local, remote))

        handler.isFeatureEnabledFlow(featureName = "dark_mode").first() shouldBe true
        handler.isFeatureEnabledFlow(featureName = "new_checkout").first() shouldBe true
    }

    @Test
    fun `unknown feature name fails from the flow`() = runTest {
        val handler = FeatureHandler(engine = PassThroughFeatureEngine(initialFeatures = listOf(local, remote)))

        val failure = shouldThrow<IllegalArgumentException> {
            handler.isFeatureEnabledFlow(featureName = "missing").first()
        }

        failure.message shouldBe "Feature with name missing not found"
    }
}
