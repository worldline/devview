package com.worldline.devview.utils

import io.kotest.matchers.shouldBe
import kotlin.test.Test

class DevViewGateIosTest {
    @Test
    fun `test binaries are detected as debug`() {
        detectDebuggable() shouldBe true
    }
}
