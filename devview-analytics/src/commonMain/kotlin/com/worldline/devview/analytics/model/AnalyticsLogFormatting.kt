package com.worldline.devview.analytics.model

import kotlin.time.Instant
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.char
import kotlinx.datetime.toLocalDateTime

private val hourMinuteSecond = LocalTime.Format {
    hour()
    char(value = ':')
    minute()
    char(value = ':')
    second()
}

internal val AnalyticsLog.detailedTimestamp: String
    get() {
        val zone = TimeZone.currentSystemDefault()
        val dateTime = Instant
            .fromEpochMilliseconds(epochMilliseconds = timestamp)
            .toLocalDateTime(timeZone = zone)
        val time = dateTime.time.format(format = hourMinuteSecond)
        val millis = (dateTime.nanosecond / 1_000_000).toString().padStart(
            length = 3,
            padChar = '0'
        )
        return "${dateTime.date} $time.$millis (${zone.id})"
    }

/**
 * Returns the timestamp formatted as HH:mm:ss in the current system timezone.
 *
 * This property is used internally by the analytics UI to display event times
 * in a human-readable format.
 *
 * @return A string representing the time in 24-hour format (e.g., "14:35:22").
 */
internal val AnalyticsLog.formattedTimestamp: String
    get() = Instant
        .fromEpochMilliseconds(epochMilliseconds = timestamp)
        .toLocalDateTime(timeZone = TimeZone.currentSystemDefault())
        .time
        .format(format = hourMinuteSecond)
