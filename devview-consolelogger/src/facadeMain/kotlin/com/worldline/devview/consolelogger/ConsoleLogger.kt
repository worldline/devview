package com.worldline.devview.consolelogger

import com.worldline.devview.consolelogger.model.ConsoleLog

/**
 * Central sink for native console capture, manual entries and [DevViewLogWriter].
 *
 * [log] enqueues into a bounded, drop-oldest channel from any thread. A single collector
 * owned by [Console] drains that queue into bounded, observable history. Entries submitted
 * before initialization or between collector lifetimes remain buffered within the limit.
 *
 * A no-op build of this declaration is published as `devview-consolelogger-noop`.
 *
 * @see ConsoleLog
 */
public object ConsoleLogger {
    /** Queue capacity before a [Console] module supplies its retained-history limit. */
    internal const val DEFAULT_MAX_ENTRIES: Int = 1_000

    /**
     * Records an entry with a fresh internal occurrence ID, even when submitted repeatedly.
     *
     * Safe from any thread. Enabled noise exclusions discard matching entries before
     * buffering; disabling a rule cannot recover them. If the pending queue is full, its
     * oldest accepted entry is dropped. Does nothing while
     * [DevViewGate.isEnabled][com.worldline.devview.utils.DevViewGate.isEnabled] is `false`.
     *
     * @param log The console entry to record.
     */
    public fun log(log: ConsoleLog) {
        recordConsoleLog(log = log)
    }

    /** Clears retained, pending and previously received entries; subsequent logs still arrive. */
    internal fun clear() {
        clearConsoleLogs()
    }

    /**
     * Read-only snapshot of retained entries, oldest first.
     *
     * Reading this property in composition observes history changes. Do not remember the
     * returned snapshot: read it again to obtain new entries. Record through [log] instead
     * of mutating history.
     */
    public val logs: List<ConsoleLog>
        get() = consoleLogHistory()

    /** Whether retained history contains any entries. */
    public val hasLogs: Boolean
        get() = hasConsoleLogHistory()
}
