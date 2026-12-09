package com.worldline.devview.utils

import kotlin.concurrent.Volatile

/**
 * Process-wide switch that decides whether DevView does anything at all.
 *
 * When [isEnabled] is `false`, every public DevView entry point is inert: `DevView` renders
 * nothing, `rememberModules` initialises nothing, FeatureFlip serves the declared defaults,
 * the Ktor network-mock plugin passes requests straight through, and the analytics, console and
 * time-capsule recorders store nothing.
 *
 * ## Default
 * - **Android:** enabled when the host app is debuggable
 *   (`ApplicationInfo.FLAG_DEBUGGABLE`). It is disabled when the application context is not yet
 *   known, so the gate fails closed.
 * - **iOS:** enabled when the binary was compiled in debug mode
 *   (`kotlin.native.Platform.isDebugBinary`).
 *
 * ## Overriding
 * Call [override] once, before any other DevView API is used (`Application.onCreate` on
 * Android, app initialisation on iOS), to force DevView on or off. Use it for QA or TestFlight
 * builds that are not debuggable but still need DevView:
 *
 * ```kotlin
 * class MyApplication : Application() {
 *     override fun onCreate() {
 *         super.onCreate()
 *         DevViewGate.override(enabled = BuildConfig.ENABLE_DEVVIEW)
 *     }
 * }
 * ```
 *
 * The value is read on every call and is expected to stay constant for the lifetime of the
 * process; changing it while DevView content is on screen is not supported.
 */
public object DevViewGate {
    @Volatile
    private var forced: Boolean? = null

    /**
     * Whether DevView is enabled in this process.
     *
     * Returns the value passed to [override] if there is one, otherwise the platform default
     * described in [DevViewGate].
     */
    public val isEnabled: Boolean
        get() = forced ?: detectDebuggable()

    /**
     * Forces DevView on or off, or restores the platform default.
     *
     * Call this before any other DevView API is used.
     *
     * @param enabled `true` to force DevView on, `false` to force it off, `null` to go back to
     * the platform default
     */
    public fun override(enabled: Boolean?) {
        forced = enabled
    }
}

/**
 * Platform check behind the default value of [DevViewGate.isEnabled].
 *
 * @return `true` when the host app or binary is a debug build
 */
internal expect fun detectDebuggable(): Boolean
