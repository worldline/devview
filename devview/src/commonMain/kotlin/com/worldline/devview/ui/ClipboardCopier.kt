package com.worldline.devview.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import kotlinx.coroutines.launch

@Composable
internal fun rememberClipboardCopier(): (String) -> Unit {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    return remember<(String) -> Unit>(key1 = clipboard, key2 = scope) {
        { text ->
            scope.launch {
                clipboard.setClipEntry(
                    clipEntry = createPlainTextClipEntry(text = text)
                )
            }
        }
    }
}

internal expect fun createPlainTextClipEntry(text: String): ClipEntry
