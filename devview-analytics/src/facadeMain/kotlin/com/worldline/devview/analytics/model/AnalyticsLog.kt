package com.worldline.devview.analytics.model

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * Represents a single analytics event log entry.
 *
 * This data class captures all essential information about an analytics event,
 * including what happened ([tag]), where it happened ([screenClass]), when it happened
 * ([timestamp]), and what type of event it was ([type]).
 *
 * The class automatically handles timestamp formatting for display purposes through
 * the [formattedTimestamp] property.
 *
 * @property tag The name or identifier of the analytics event (e.g., "user_login", "HomeScreen").
 * @property screenClass The fully qualified class name or identifier of the screen/component
 *           where the event occurred (e.g., "com.example.ui.HomeScreen").
 * @property timestamp Unix timestamp in milliseconds representing when the event occurred.
 * @property type The category of this analytics event.
 * @property params Optional event parameters. Do not record secrets or personal data.
 *        The logger takes a defensive copy when recording the event; later changes to the
 *        supplied map do not modify recorded history.
 *
 * @see AnalyticsLogType
 * @see AnalyticsLogCategory
 * @see com.worldline.devview.analytics.AnalyticsLogger
 *
 * @sample com.worldline.devview.analytics.samples.AnalyticsLogSamples.screenLogSample
 */
public data class AnalyticsLog(
    val tag: String,
    val screenClass: String,
    val timestamp: Long,
    val type: AnalyticsLogType,
    val params: Map<String, String> = emptyMap()
) {
    // Occurrence identity deliberately stays outside data-class equality and copy arguments. It is assigned on
    // first read, not on construction, so building a log stays cheap; the recorder reads it before storing.
    private var occurrenceId: String? = null

    @OptIn(ExperimentalUuidApi::class)
    internal val id: String
        get() = occurrenceId ?: Uuid.random().toString().also { occurrenceId = it }
}
