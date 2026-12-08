package com.worldline.devview.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * A pinned search field with a collapsible filter panel and visible active-filter count.
 * The caller owns query and filter state and handles IME insets around this bar.
 *
 * A no-op build of this declaration is published as `devview-noop`.
 *
 * @param query Current search text.
 * @param onQueryChange Receives edited search text.
 * @param placeholder Search hint, also used as the field's accessible name.
 * @param activeFilterCount Active non-search filters; must not be negative.
 * @param expanded Whether the panel is visible.
 * @param onExpandedChange Receives the requested panel visibility.
 * @param onClearFilters Resets the panel's filters.
 * @param modifier Modifier applied to the bar.
 * @param bottomPadding Bottom system inset from Module.registerContent.
 * @param clearFiltersEnabled Whether the caller can currently reset all panel filters.
 * @param panel Module-specific filter controls. The bar supplies the Clear filters action.
 */
@Composable
public fun DevViewFilterBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    activeFilterCount: Int,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier,
    bottomPadding: Dp = 0.dp,
    clearFiltersEnabled: Boolean = true,
    panel: @Composable () -> Unit
) {
    DevViewFilterBarContent(
        query = query,
        onQueryChange = onQueryChange,
        placeholder = placeholder,
        activeFilterCount = activeFilterCount,
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        onClearFilters = onClearFilters,
        modifier = modifier,
        bottomPadding = bottomPadding,
        clearFiltersEnabled = clearFiltersEnabled,
        panel = panel
    )
}
