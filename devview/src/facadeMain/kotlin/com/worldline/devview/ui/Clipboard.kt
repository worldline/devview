package com.worldline.devview.ui

import androidx.compose.runtime.Composable

/**
 * Remembers a callback that copies plain text to the system clipboard asynchronously.
 * Pending copies are cancelled when the calling composition leaves the screen.
 *
 * A no-op build of this declaration is published as `devview-noop`.
 *
 * @return Callback accepting the text to copy.
 */
@Composable
public fun rememberCopyToClipboard(): (String) -> Unit = rememberClipboardCopier()
