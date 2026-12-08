package com.worldline.devview.core

import io.kotest.matchers.collections.shouldBeEmpty
import kotlin.test.Test
import kotlin.test.assertFalse

class NoopModuleRegistryTest {

    @Test
    fun `buildModules returns an empty list without running the registration block`() {
        var blockRan = false

        val modules = buildModules { blockRan = true }

        modules.shouldBeEmpty()
        assertFalse(actual = blockRan)
    }
}
