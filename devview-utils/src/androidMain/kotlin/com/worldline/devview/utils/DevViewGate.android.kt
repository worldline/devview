package com.worldline.devview.utils

import android.content.pm.ApplicationInfo

internal actual fun detectDebuggable(): Boolean {
    val context = DevViewContext.application ?: return false
    return context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
}
