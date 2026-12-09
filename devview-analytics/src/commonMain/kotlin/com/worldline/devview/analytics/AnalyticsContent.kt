package com.worldline.devview.analytics

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.worldline.devview.analytics.model.AnalyticsLogType
import kotlinx.collections.immutable.toPersistentList

/** Registers the list and detail screens; [Analytics.registerContent] delegates here. */
internal fun EntryProviderScope<NavKey>.registerAnalyticsContent(
    highlightedLogTypes: List<AnalyticsLogType>,
    onNavigate: (NavKey) -> Unit,
    bottomPadding: Dp
) {
    entry<AnalyticsDestination.Main> {
        AnalyticsScreen(
            onEventClick = { event -> onNavigate(AnalyticsDestination.Detail(id = event.id)) },
            modifier = Modifier
                .fillMaxSize(),
            highlightedAnalyticsLogTypes = highlightedLogTypes.toPersistentList(),
            bottomPadding = bottomPadding
        )
    }
    entry<AnalyticsDestination.Detail> { destination ->
        AnalyticsDetailScreen(
            log = AnalyticsLogger.logs.firstOrNull { it.id == destination.id },
            bottomPadding = bottomPadding
        )
    }
}
