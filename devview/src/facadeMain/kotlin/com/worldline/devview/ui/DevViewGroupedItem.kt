package com.worldline.devview.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Clips and fills an item in a connected group using the host theme's large outer corners.
 * Apply outside the item's click or selection modifier so its indication is clipped.
 *
 * A no-op build of this declaration is published as `devview-noop`.
 *
 * @param index Zero-based position in the group.
 * @param count Number of items in the group; must be positive and include [index].
 * @return Modifier with the grouped shape and surface container background.
 */
@Composable
public fun Modifier.devViewGroupedItem(index: Int, count: Int): Modifier =
    devViewGroupedItemShape(index = index, count = count)

/**
 * Divider between grouped items. Use [modifier] padding to align it with the group's text.
 *
 * A no-op build of this declaration is published as `devview-noop`.
 *
 * @param modifier Modifier applied to the divider.
 */
@Composable
public fun DevViewGroupedDivider(modifier: Modifier = Modifier) {
    DevViewGroupedDividerContent(modifier = modifier)
}
