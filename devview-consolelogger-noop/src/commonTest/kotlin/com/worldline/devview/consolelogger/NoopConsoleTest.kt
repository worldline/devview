package com.worldline.devview.consolelogger

import co.touchlab.kermit.Severity
import com.worldline.devview.consolelogger.model.ConsoleLog
import com.worldline.devview.consolelogger.model.LogLevel
import com.worldline.devview.core.Section
import com.worldline.devview.utils.DevViewGate
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlin.test.AfterTest
import kotlin.test.Test

class NoopConsoleTest {
    @AfterTest
    fun tearDown() {
        DevViewGate.override(enabled = null)
    }

    @Test
    fun `logger and kermit writer drop every entry even when the gate is enabled`() {
        DevViewGate.override(enabled = true)

        ConsoleLogger.log(
            log = ConsoleLog(
                level = LogLevel.INFO,
                tag = "Test",
                message = "dropped",
                timestamp = 1_700_000_000_000
            )
        )
        DevViewLogWriter.log(
            severity = Severity.Error,
            message = "dropped",
            tag = "Test",
            throwable = IllegalStateException("boom")
        )

        ConsoleLogger.hasLogs shouldBe false
        ConsoleLogger.logs.shouldBeEmpty()
    }

    @Test
    fun `module keeps its metadata and the clear action is inert`() {
        val module = Console(captureNativeConsole = true)

        module.section shouldBe Section.LOGGING
        module.moduleName shouldBe "Console"
        module.maxEntries shouldBe ConsoleLogger.DEFAULT_MAX_ENTRIES
        module.defaultExcludedPatterns shouldBe Console.DEFAULT_EXCLUDED_PATTERNS

        val metadata = module.destinations[ConsoleDestination.Main::class].shouldNotBeNull()

        metadata.actions shouldHaveSize 1
        metadata.actions.single().action(ConsoleDestination.Main)
    }
}
