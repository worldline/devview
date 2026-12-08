package com.worldline.devview.utils

import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.net.Uri
import androidx.annotation.VisibleForTesting

/**
 * Holder for the application context, filled in by [DevViewContextProvider] before
 * `Application.onCreate`.
 */
internal object DevViewContext {
    @Volatile
    var application: Context? = null
        @VisibleForTesting set
}

/**
 * Captures the application context at process start so that [DevViewGate] can read the
 * debuggable flag without the host app passing a context in.
 *
 * It is declared in this library's manifest and holds no data: every operation is a no-op.
 */
internal class DevViewContextProvider : ContentProvider() {
    override fun onCreate(): Boolean {
        DevViewContext.application = context?.applicationContext
        return true
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor? = null

    override fun getType(uri: Uri): String? = null

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int = 0
}
