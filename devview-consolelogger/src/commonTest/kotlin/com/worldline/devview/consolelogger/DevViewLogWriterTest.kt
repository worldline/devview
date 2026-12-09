package com.worldline.devview.consolelogger

import co.touchlab.kermit.Severity
import com.worldline.devview.consolelogger.model.LogLevel
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import com.worldline.devview.utils.DevViewGate
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest

class DevViewLogWriterTest {

    @BeforeTest
    fun enableDevView() {
        DevViewGate.override(enabled = true)
    }

    @AfterTest
    fun tearDown() {
        DevViewGate.override(enabled = null)
        ConsoleLogger.clear()
        ConsoleLogStore.configure(maxEntries = ConsoleLogger.DEFAULT_MAX_ENTRIES)
    }

    @Test
    fun `disabled gate forwards nothing`() = runTest {
        DevViewGate.override(enabled = false)
        ConsoleLogStore.configure(maxEntries = 10)
        val job = launch { ConsoleLogStore.collectInto() }

        DevViewLogWriter.log(severity = Severity.Info, message = "ignored", tag = "Tag", throwable = null)
        advanceUntilIdle()

        ConsoleLogger.hasLogs shouldBe false
        job.cancelAndJoin()
    }

    @Test
    fun `every Severity maps to its LogLevel`() = runTest {
        ConsoleLogStore.configure(maxEntries = 10)
        val job = launch { ConsoleLogStore.collectInto() }

        val expected = mapOf(
            Severity.Verbose to LogLevel.VERBOSE,
            Severity.Debug to LogLevel.DEBUG,
            Severity.Info to LogLevel.INFO,
            Severity.Warn to LogLevel.WARNING,
            Severity.Error to LogLevel.ERROR,
            Severity.Assert to LogLevel.ASSERT
        )

        expected.forEach { (severity, _) ->
            DevViewLogWriter.log(severity = severity, message = "message", tag = "MyTag", throwable = null)
        }
        advanceUntilIdle()

        ConsoleLogger.logs.map { it.level } shouldBe expected.values.toList()

        job.cancelAndJoin()
    }

    @Test
    fun `message without a throwable is forwarded unchanged`() = runTest {
        ConsoleLogStore.configure(maxEntries = 10)
        val job = launch { ConsoleLogStore.collectInto() }

        DevViewLogWriter.log(severity = Severity.Info, message = "plain message", tag = "Tag", throwable = null)
        advanceUntilIdle()

        val log = ConsoleLogger.logs.single()
        log.message shouldBe "plain message"
        log.tag shouldBe "Tag"
        log.message.shouldNotContain("\n")

        job.cancelAndJoin()
    }

    @Test
    fun `throwable stack trace is appended to the message`() = runTest {
        ConsoleLogStore.configure(maxEntries = 10)
        val job = launch { ConsoleLogStore.collectInto() }
        val throwable = IllegalStateException("boom")

        DevViewLogWriter.log(severity = Severity.Error, message = "failed", tag = "Tag", throwable = throwable)
        advanceUntilIdle()

        val log = ConsoleLogger.logs.single()
        log.message.shouldContain("failed")
        log.message.shouldContain("IllegalStateException")
        log.message.shouldContain("boom")

        job.cancelAndJoin()
    }
}
