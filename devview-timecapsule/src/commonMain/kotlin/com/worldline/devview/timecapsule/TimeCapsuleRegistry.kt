@file:Suppress("UnusedReceiverParameter")

package com.worldline.devview.timecapsule

import androidx.compose.runtime.mutableStateListOf

private val activeCapsules = mutableStateListOf<ScreenCapsule<*>>()

/**
 * The capsule of the screen currently recording, or `null` if no screen is composed
 * with [TimeCapsuleEffect].
 *
 * When multiple screens are briefly composed at once during a host-app navigation
 * transition, this is the most recently registered one.
 */
internal val TimeCapsule.current: ScreenCapsule<*>? get() = activeCapsules.lastOrNull()

internal fun TimeCapsule.register(capsule: ScreenCapsule<*>) {
    activeCapsules += capsule
}

internal fun TimeCapsule.unregister(capsule: ScreenCapsule<*>) {
    activeCapsules -= capsule
}

/** Clears the history of the screen currently recording; backs the module's "Clear history" action. */
internal fun clearTimeCapsuleHistory() {
    TimeCapsule.current?.clear()
}
