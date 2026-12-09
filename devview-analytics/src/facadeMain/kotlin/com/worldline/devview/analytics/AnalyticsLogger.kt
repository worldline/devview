package com.worldline.devview.analytics

import com.worldline.devview.analytics.model.AnalyticsLog

/**
 * In-memory analytics recorder with observable, read-only history.
 *
 * Each [log] call records a distinct occurrence and snapshots its parameters. History belongs
 * to this logger; consumers cannot insert or remove records through [logs]. Read [logs] inside
 * composition to observe updates, rather than remembering a returned snapshot.
 *
 * A no-op build of this declaration is published as `devview-analytics-noop`.
 *
 * @see Analytics
 * @sample com.worldline.devview.analytics.samples.AnalyticsLoggerSamples.logSample
 */
public object AnalyticsLogger {
    /**
     * Records [log] with a fresh internal occurrence ID and an immutable copy of its parameters.
     * Snapshot-state storage supports calls from different threads and notifies observing UI.
     *
     * Does nothing while [DevViewGate.isEnabled][com.worldline.devview.utils.DevViewGate.isEnabled]
     * is `false` (the default in non-debuggable builds), so no event is retained.
     *
     * @param log Event to record. Never include secrets or personal data in its parameters.
     * @sample com.worldline.devview.analytics.samples.AnalyticsLoggerSamples.logSample
     */
    public fun log(log: AnalyticsLog) {
        recordAnalyticsLog(log = log)
    }

    /** Removes all recorded events after the developer confirms the clear-history action. */
    internal fun clear() {
        clearAnalyticsLogs()
    }

    /**
     * Immutable history snapshot in recording order. Previously returned snapshots never change.
     * Read the property again to obtain new events; reading in composition observes changes.
     */
    public val logs: List<AnalyticsLog>
        get() = analyticsLogHistory()

    /** Whether the history currently contains at least one event. */
    public val hasLogs: Boolean
        get() = hasAnalyticsLogHistory()
}
