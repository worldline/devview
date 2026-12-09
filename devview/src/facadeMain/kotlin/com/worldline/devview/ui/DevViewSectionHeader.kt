package com.worldline.devview.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * A sentence-case heading for a group of DevView controls or list items.
 *
 * A no-op build of this declaration is published as `devview-noop`.
 *
 * @param text Human-readable group name, such as "Available responses".
 * @param modifier Modifier applied to the heading.
 */
@Composable
public fun DevViewSectionHeader(text: String, modifier: Modifier = Modifier) {
    DevViewSectionHeaderContent(text = text, modifier = modifier)
}
