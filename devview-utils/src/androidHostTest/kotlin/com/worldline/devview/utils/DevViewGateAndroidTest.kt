package com.worldline.devview.utils

import io.kotest.matchers.shouldBe
import kotlin.test.Test

class DevViewGateAndroidTest {
    @Test
    fun `detection fails closed without an application context`() {
        DevViewContext.application = null

        detectDebuggable() shouldBe false
    }
}
