package com.worldline.devview.timecapsule

import com.worldline.devview.core.Section
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlin.test.Test

class NoopTimeCapsuleTest {
    @Test
    fun `module keeps its metadata and the clear action is inert`() {
        TimeCapsule.section shouldBe Section.LOGGING
        TimeCapsule.moduleName shouldBe "Time Capsule"

        val metadata = TimeCapsule.destinations[TimeCapsuleDestination.Main::class].shouldNotBeNull()

        metadata.actions shouldHaveSize 1
        metadata.actions.single().action(TimeCapsuleDestination.Main)
    }
}
