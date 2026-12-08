package com.worldline.devview.analytics

import com.worldline.devview.analytics.model.AnalyticsLog
import com.worldline.devview.analytics.model.AnalyticsLogCategory
import com.worldline.devview.core.Section
import com.worldline.devview.utils.DevViewGate
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlin.test.AfterTest
import kotlin.test.Test

class NoopAnalyticsTest {
    @AfterTest
    fun tearDown() {
        DevViewGate.override(enabled = null)
    }

    @Test
    fun `logger drops every event even when the gate is enabled`() {
        DevViewGate.override(enabled = true)

        AnalyticsLogger.log(
            log = AnalyticsLog(
                tag = "tap",
                screenClass = "HomeScreen",
                timestamp = 1_700_000_000_000,
                type = AnalyticsLogCategory.Action.Click
            )
        )

        AnalyticsLogger.hasLogs shouldBe false
        AnalyticsLogger.logs.shouldBeEmpty()
    }

    @Test
    fun `module keeps its metadata and the clear action is inert`() {
        val module = Analytics()

        module.section shouldBe Section.LOGGING
        module.moduleName shouldBe "Analytics"

        val metadata = module.destinations[AnalyticsDestination.Main::class].shouldNotBeNull()

        metadata.actions shouldHaveSize 1
        metadata.actions.single().action(AnalyticsDestination.Main)
    }
}
