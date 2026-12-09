package com.worldline.devview.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * An empty or filtered-out state with a heading, explanation and optional recovery control.
 *
 * A no-op build of this declaration is published as `devview-noop`.
 *
 * @param icon Decorative icon; the text carries its meaning.
 * @param title Short description of the state.
 * @param message Explanation or recovery guidance.
 * @param modifier Modifier applied to the containing column.
 * @param action Optional composable control, for example a Clear filters button.
 */
@Composable
public fun DevViewEmptyState(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null
) {
    DevViewEmptyStateContent(
        icon = icon,
        title = title,
        message = message,
        modifier = modifier,
        action = action
    )
}
