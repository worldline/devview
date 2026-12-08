package com.worldline.devview.consolelogger

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import co.touchlab.kermit.Logger
import com.worldline.devview.utils.DataStoreDelegate
import com.worldline.devview.utils.DevViewGate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retryWhen
import okio.IOException

/** Registers the console screen; [Console.registerContent] delegates here. */
internal fun EntryProviderScope<NavKey>.registerConsoleContent(
    defaultExcludedPatterns: List<String>,
    dataStoreDelegate: DataStoreDelegate,
    bottomPadding: Dp
) {
    entry<ConsoleDestination.Main> {
        ConsoleScreen(
            modifier = Modifier.fillMaxSize(),
            bottomPadding = bottomPadding,
            defaults = defaultExcludedPatterns,
            dataStore = dataStoreDelegate.get()
        )
    }
}

/** Starts native capture and draining; [Console.initModule] delegates here. */
@Composable
internal fun ConsoleInitializer(
    maxEntries: Int,
    captureNativeConsole: Boolean,
    defaultExcludedPatterns: List<String>,
    dataStoreDelegate: DataStoreDelegate
) {
    // The gate is constant for the process, so this early return never changes between recompositions.
    if (!DevViewGate.isEnabled) return

    val dataStore = dataStoreDelegate.get()
    val patterns = remember(key1 = dataStore, key2 = defaultExcludedPatterns) {
        ConsoleNoiseRepository(
            dataStore = dataStore,
            defaults = defaultExcludedPatterns
        ).overrides
            .map { it.enabledPatterns(defaults = defaultExcludedPatterns) }
            .retryWhen { cause, _ ->
                if (cause is IOException) {
                    delay(timeMillis = 1_000)
                    true
                } else {
                    false
                }
            }
    }
    LaunchedEffect(key1 = maxEntries, key2 = captureNativeConsole, key3 = patterns) {
        ConsoleLogStore.collectInto(maxEntries = maxEntries, excludedPatterns = patterns) {
            if (captureNativeConsole) {
                @Suppress("TooGenericExceptionCaught")
                try {
                    tailNativeConsole()
                } catch (cancellation: CancellationException) {
                    throw cancellation
                } catch (throwable: Throwable) {
                    Logger.w(throwable = throwable, tag = "DevViewConsole") {
                        "Native console capture stopped unexpectedly"
                    }
                }
            }
        }
    }
}
