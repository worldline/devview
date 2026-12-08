@file:Suppress(
    "EmptyFunctionBlock",
    "FunctionOnlyReturningConstant",
    "UnusedReceiverParameter",
    "UNUSED_PARAMETER"
)

package com.worldline.devview.analytics

import androidx.compose.ui.unit.Dp
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.worldline.devview.analytics.model.AnalyticsLog
import com.worldline.devview.analytics.model.AnalyticsLogType

internal fun EntryProviderScope<NavKey>.registerAnalyticsContent(
    highlightedLogTypes: List<AnalyticsLogType>,
    onNavigate: (NavKey) -> Unit,
    bottomPadding: Dp
) {}

internal fun recordAnalyticsLog(log: AnalyticsLog) {}

internal fun clearAnalyticsLogs() {}

internal fun analyticsLogHistory(): List<AnalyticsLog> = emptyList()

internal fun hasAnalyticsLogHistory(): Boolean = false
