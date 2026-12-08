package com.worldline.devview.timecapsule

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey

/** Registers the timeline screen; [TimeCapsule.registerContent] delegates here. */
internal fun EntryProviderScope<NavKey>.registerTimeCapsuleContent(bottomPadding: Dp) {
    entry<TimeCapsuleDestination.Main> {
        TimeCapsuleScreen(
            modifier = Modifier.fillMaxSize(),
            bottomPadding = bottomPadding
        )
    }
}
