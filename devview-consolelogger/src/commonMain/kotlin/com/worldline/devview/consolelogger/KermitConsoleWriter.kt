package com.worldline.devview.consolelogger

import co.touchlab.kermit.Severity
import com.worldline.devview.consolelogger.model.ConsoleLog
import com.worldline.devview.consolelogger.model.LogLevel
import com.worldline.devview.utils.DevViewGate
import kotlin.time.Clock

/** Backs [DevViewLogWriter.log]. */
internal fun writeToConsole(
    severity: Severity,
    message: String,
    tag: String,
    throwable: Throwable?
) {
    if (!DevViewGate.isEnabled) return
    ConsoleLogger.log(
        log = ConsoleLog(
            level = severity.toLogLevel(),
            tag = tag,
            message = if (throwable != null) {
                "$message\n${throwable.stackTraceToString()}"
            } else {
                message
            },
            timestamp = Clock.System.now().toEpochMilliseconds()
        )
    )
}

private fun Severity.toLogLevel(): LogLevel = when (this) {
    Severity.Verbose -> LogLevel.VERBOSE
    Severity.Debug -> LogLevel.DEBUG
    Severity.Info -> LogLevel.INFO
    Severity.Warn -> LogLevel.WARNING
    Severity.Error -> LogLevel.ERROR
    Severity.Assert -> LogLevel.ASSERT
}
