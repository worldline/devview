package com.worldline.devview.utils

/**
 * Marks DevView APIs that exist only so that sibling DevView modules can share platform code.
 *
 * They are not part of the supported public surface and may change or disappear in any release.
 */
@RequiresOptIn(
    level = RequiresOptIn.Level.ERROR,
    message = "This is an internal DevView API that may change or be removed without notice."
)
@Retention(AnnotationRetention.BINARY)
public annotation class InternalDevViewApi
