package com.worldline.devview.consolelogger.model

import androidx.compose.runtime.Immutable
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * Represents a single captured console log line.
 *
 * Instances are produced either by the platform-native capture layer (logcat on Android,
 * a stdout/stderr redirect on iOS) or manually via
 * [com.worldline.devview.consolelogger.ConsoleLogger.log].
 *
 * @property level The severity of this log line.
 * @property tag The originating tag, e.g. an Android log tag. Empty when the source has no
 *           concept of a tag (such as a raw stdout line on iOS).
 * @property message The log message text.
 * @property timestamp Unix timestamp in milliseconds representing when the line was captured.
 *
 * @see LogLevel
 * @see com.worldline.devview.consolelogger.ConsoleLogger
 */
@Immutable
public data class ConsoleLog(
    val level: LogLevel,
    val tag: String,
    val message: String,
    val timestamp: Long
) {
    // Occurrence identity stays outside data-class equality and copy arguments. It is assigned on
    // first read, not on construction, so building a log stays cheap; the recorder reads it before storing.
    private var occurrenceId: String? = null

    @OptIn(ExperimentalUuidApi::class)
    internal val id: String
        get() = occurrenceId ?: Uuid.random().toString().also { occurrenceId = it }
}
