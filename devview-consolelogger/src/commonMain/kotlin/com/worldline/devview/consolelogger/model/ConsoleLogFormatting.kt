package com.worldline.devview.consolelogger.model

import kotlin.time.Instant
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.char
import kotlinx.datetime.toLocalDateTime

/**
 * Returns the timestamp formatted as HH:mm:ss in the current system timezone.
 *
 * This property is used internally by the console UI to display line times in a
 * human-readable format.
 *
 * @return A string representing the time in 24-hour format (e.g., "14:35:22").
 */
internal val ConsoleLog.formattedTimestamp: String
    get() = Instant
        .fromEpochMilliseconds(epochMilliseconds = timestamp)
        .toLocalDateTime(timeZone = TimeZone.currentSystemDefault())
        .time
        .format(
            format = LocalTime.Format {
                hour()
                char(value = ':')
                minute()
                char(value = ':')
                second()
            }
        )
