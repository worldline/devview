@file:Suppress(
    "EmptyFunctionBlock",
    "FunctionOnlyReturningConstant",
    "UnusedReceiverParameter",
    "UNUSED_PARAMETER"
)

package com.worldline.devview.consolelogger

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import co.touchlab.kermit.Severity
import com.worldline.devview.consolelogger.model.ConsoleLog
import com.worldline.devview.utils.DataStoreDelegate

internal fun EntryProviderScope<NavKey>.registerConsoleContent(
    defaultExcludedPatterns: List<String>,
    dataStoreDelegate: DataStoreDelegate,
    bottomPadding: Dp
) {}

@Composable
internal fun ConsoleInitializer(
    maxEntries: Int,
    captureNativeConsole: Boolean,
    defaultExcludedPatterns: List<String>,
    dataStoreDelegate: DataStoreDelegate
) {}

internal fun normalizeConsolePatterns(patterns: List<String>): List<String> = patterns

internal fun recordConsoleLog(log: ConsoleLog) {}

internal fun clearConsoleLogs() {}

internal fun consoleLogHistory(): List<ConsoleLog> = emptyList()

internal fun hasConsoleLogHistory(): Boolean = false

internal fun writeToConsole(
    severity: Severity,
    message: String,
    tag: String,
    throwable: Throwable?
) {}
