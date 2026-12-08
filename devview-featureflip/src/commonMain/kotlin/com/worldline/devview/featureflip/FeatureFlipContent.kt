package com.worldline.devview.featureflip

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey

/** Registers the feature-flag screen; [FeatureFlip.registerContent] delegates here. */
internal fun EntryProviderScope<NavKey>.registerFeatureFlipContent(bottomPadding: Dp) {
    entry<FeatureFlipDestination.Main> {
        FeatureFlipScreen(
            modifier = Modifier
                .fillMaxSize(),
            bottomPadding = bottomPadding
        )
    }
}
