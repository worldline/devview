package com.worldline.devview

import com.worldline.devview.core.Module
import com.worldline.devview.internal.HasTitle
import kotlinx.serialization.Serializable

/**
 * Navigation destination representing the DevView home screen.
 *
 * This is the root destination of the DevView navigation graph. It displays
 * a list of all registered modules grouped by their sections.
 *
 * ## Navigation
 * - This is always the first item in the DevView backstack
 * - Navigating back from this screen closes DevView
 * - Tapping a module navigates to that module's first destination
 *
 * ## Serialization
 * This object is serializable to support navigation state persistence
 * across process death and configuration changes.
 *
 * @see com.worldline.devview.DevView
 * @see Module
 */
@Serializable
public data object Home : HasTitle {
    override val title: String
        get() = "DevView"
}
