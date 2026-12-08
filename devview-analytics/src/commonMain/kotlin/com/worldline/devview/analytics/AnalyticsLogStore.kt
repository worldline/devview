package com.worldline.devview.analytics

import androidx.compose.runtime.mutableStateListOf
import com.worldline.devview.analytics.model.AnalyticsLog
import com.worldline.devview.utils.DevViewGate
import kotlinx.collections.immutable.toPersistentMap

// Snapshot-state storage supports calls from different threads and notifies observing UI.
private val analyticsLogs = mutableStateListOf<AnalyticsLog>()

/** Backs [AnalyticsLogger.log]: stores a copy of [log] with an immutable parameter map. */
internal fun recordAnalyticsLog(log: AnalyticsLog) {
    if (!DevViewGate.isEnabled) return
    val stored = log.copy(params = log.params.toPersistentMap())
    // Assign the occurrence ID on this thread, before the record becomes visible to the UI.
    stored.id
    analyticsLogs.add(element = stored)
}

/** Backs [AnalyticsLogger.clear]. */
internal fun clearAnalyticsLogs() {
    analyticsLogs.clear()
}

/** Backs [AnalyticsLogger.logs]. */
internal fun analyticsLogHistory(): List<AnalyticsLog> = analyticsLogs.toList()

/** Backs [AnalyticsLogger.hasLogs]. */
internal fun hasAnalyticsLogHistory(): Boolean = analyticsLogs.isNotEmpty()
