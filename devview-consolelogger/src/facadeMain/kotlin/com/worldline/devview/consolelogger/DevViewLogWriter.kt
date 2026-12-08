package com.worldline.devview.consolelogger

import co.touchlab.kermit.LogWriter
import co.touchlab.kermit.Severity

/**
 * Optional [LogWriter] that forwards Kermit log calls to [ConsoleLogger].
 *
 * Native console capture (see [Console.captureNativeConsole]) cannot see `NSLog`/`os_log`/Swift
 * `Logger` output on an iOS device with no debugger attached. Routing your app's logging
 * through Kermit and registering this writer closes that gap on both platforms, since it
 * runs in-process and does not depend on a debugger being attached:
 *
 * ```kotlin
 * Logger.addLogWriter(DevViewLogWriter)
 * ```
 *
 * ## Caveat
 * On Android, if you *also* use Kermit's own `LogcatWriter`, entries logged through Kermit
 * will appear twice in the Console module — once via this writer, once via the native
 * logcat tail picking up what `LogcatWriter` already wrote. Use one or the other for a given
 * log call, or accept the duplication.
 *
 * A no-op build of this declaration is published as `devview-consolelogger-noop`.
 *
 * @see ConsoleLogger
 */
public object DevViewLogWriter : LogWriter() {
    override fun log(severity: Severity, message: String, tag: String, throwable: Throwable?) {
        writeToConsole(severity = severity, message = message, tag = tag, throwable = throwable)
    }
}
