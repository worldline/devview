package com.worldline.devview.consolelogger.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.luminance
import co.touchlab.kermit.Logger as KermitLogger

// ponytail: plain top-level flag, not thread-safe under concurrent first compositions.
// Guards a diagnostic log line, not app state — a rare duplicate warning is harmless.
private var hasWarnedMissingLogColorScheme = false

/**
 * Resolves the [LogColorScheme] to use: [LocalLogColorScheme] if provided, otherwise a
 * best-effort guess derived from the ambient `MaterialTheme`'s surface luminance.
 *
 * The luminance-based guess intentionally does not use `isSystemInDarkTheme()` — DevView
 * renders inside the host app's `MaterialTheme`, which may be driven by something other
 * than the system setting (e.g. a feature flag), so the theme actually in effect is the
 * only reliable signal.
 */
@Composable
@ReadOnlyComposable
internal fun rememberLogColorScheme(): LogColorScheme {
    val provided = LocalLogColorScheme.current
    if (provided != null) return provided

    if (!hasWarnedMissingLogColorScheme) {
        hasWarnedMissingLogColorScheme = true
        KermitLogger.w(tag = "DevViewConsole") {
            "LocalLogColorScheme was never provided; falling back to a palette guessed " +
                "from the current theme's surface luminance. Provide LocalLogColorScheme " +
                "at your app's MaterialTheme site to fix this — see the Theming guide."
        }
    }

    return if (MaterialTheme.colorScheme.surface.luminance() < 0.5f) {
        LogColorScheme.Dark
    } else {
        LogColorScheme.Light
    }
}
