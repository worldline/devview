package com.worldline.devview.utils

import io.kotest.matchers.shouldBe
import kotlin.test.AfterTest
import kotlin.test.Test

class DevViewGateTest {
    @AfterTest
    fun resetGate() {
        DevViewGate.override(enabled = null)
    }

    @Test
    fun `override true wins over detection`() {
        DevViewGate.override(enabled = true)

        DevViewGate.isEnabled shouldBe true
    }

    @Test
    fun `override false wins over detection`() {
        DevViewGate.override(enabled = false)

        DevViewGate.isEnabled shouldBe false
    }

    @Test
    fun `null override restores detection`() {
        DevViewGate.override(enabled = !detectDebuggable())
        DevViewGate.override(enabled = null)

        DevViewGate.isEnabled shouldBe detectDebuggable()
    }
}
