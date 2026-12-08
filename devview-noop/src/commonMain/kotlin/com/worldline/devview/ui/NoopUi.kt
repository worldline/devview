@file:Suppress(
    "EmptyFunctionBlock",
    "ComposableParamOrder",
    "ModifierWithoutDefault",
    "LongParameterList",
    "UNUSED_PARAMETER"
)

package com.worldline.devview.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp

@Composable
internal fun rememberClipboardCopier(): (String) -> Unit = NoopClipboardCopier

private val NoopClipboardCopier: (String) -> Unit = {}

@Composable
internal fun DevViewEmptyStateContent(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier,
    action: (@Composable () -> Unit)?
) {}

@Composable
internal fun DevViewFilterBarContent(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    activeFilterCount: Int,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onClearFilters: () -> Unit,
    modifier: Modifier,
    bottomPadding: Dp,
    clearFiltersEnabled: Boolean,
    panel: @Composable () -> Unit
) {}

@Composable
internal fun Modifier.devViewGroupedItemShape(index: Int, count: Int): Modifier = this

@Composable
internal fun DevViewGroupedDividerContent(modifier: Modifier) {}

@Composable
internal fun DevViewSectionHeaderContent(text: String, modifier: Modifier) {}
