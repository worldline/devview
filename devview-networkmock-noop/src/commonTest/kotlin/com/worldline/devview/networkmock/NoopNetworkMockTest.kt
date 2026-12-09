package com.worldline.devview.networkmock

import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import com.worldline.devview.core.Section
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlin.test.Test

class NoopNetworkMockTest {
    private var resourcesLoaded = false

    private val module = NetworkMock(
        resourceLoader = {
            resourcesLoaded = true
            ByteArray(size = 0)
        },
        specPaths = listOf("specs/example.json")
    )

    @Test
    fun `module keeps its metadata and the toolbar actions are inert`() {
        module.section shouldBe Section.NETWORK
        module.moduleName shouldBe "Network Mock"
        module.entryDestination shouldBe NetworkMockDestination.Main

        val metadata = module.destinations[NetworkMockDestination.Main::class].shouldNotBeNull()

        metadata.actions shouldHaveSize 2
        metadata.actions.forEach { it.action(NetworkMockDestination.Main) }
        resourcesLoaded shouldBe false
    }

    @Test
    fun `module registers no screens`() {
        val provider = entryProvider<NavKey>(
            fallback = { throw IllegalStateException("not registered") },
            builder = {
                with(module) {
                    registerContent(
                        onNavigateBack = {},
                        onNavigate = {},
                        bottomPadding = 0.dp
                    )
                }
            }
        )

        shouldThrow<IllegalStateException> { provider(NetworkMockDestination.Main) }
            .message shouldBe "not registered"
    }
}
